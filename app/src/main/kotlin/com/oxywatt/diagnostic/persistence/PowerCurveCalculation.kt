package com.oxywatt.diagnostic.persistence

import com.oxywatt.core.collection.*
import com.oxywatt.core.power.*
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CancellationException
import org.json.JSONObject

/** Frozen terminal for an exact storage retry; no second result store or background scheduler. */
data class PreparedPowerCompletion(val generation: Long, val terminal: AnalysisTerminal)

class PowerCurveCalculation(
    private val inputs: InputRepository,
    private val analyses: AnalysisRepository,
) {
    internal var timing: CurveTiming? = null
    private var pending: Job? = null
    val hasPreparedRequest
        get() = pending?.awaitingRequest == true

    companion object {
        const val REAL = "REAL_KAROO_DIAGNOSTIC:v1"

        internal fun supportsRealProvenance(session: SessionSnapshot): Boolean =
            session.source.adapterId == "karoo" &&
                session.source.adapterVersion == "1.1.9" &&
                session.normalizationVersion == "karoo-normalization-v1" &&
                session.policy == LifecyclePolicy("karoo-diagnostic-silence-v1", 5_000_000_000)

        fun slot(id: UUID) =
            AnalysisSlot(id, "observed-power-curve", "synthetic-canonical-power-hold-v1-budget-v1")

        fun realSlot(id: UUID) =
            AnalysisSlot(id, "observed-power-curve", "real-karoo-diagnostic-power-hold-v1-work-v2")
    }

    fun beginReal(id: UUID, codeVersion: String, cancelled: () -> Boolean = { false }): Job =
        Job(id, REAL, codeVersion, true, cancelled)

    internal fun beginAutomatic(
        intent: AutomaticCurveRequest,
        codeVersion: String,
        cancelled: () -> Boolean,
    ): Job = Job(intent.session, REAL, codeVersion, true, cancelled, automatic = intent)

    internal fun prepareFit(id: UUID, codeVersion: String): PreparedPowerCompletion {
        val job = Job(id, FitSource.MANIFEST, codeVersion, false, { false }, true)
        while (job.completion == null) job.step()
        return job.completion!!
    }

    fun prepareReal(id: UUID, codeVersion: String): PreparedPowerCompletion {
        val job = beginReal(id, codeVersion)
        while (job.completion == null) job.step()
        return job.completion!!
    }

    fun prepare(
        id: UUID,
        manifest: String,
        codeVersion: String,
        cancelled: () -> Boolean = { false },
    ): PreparedPowerCompletion {
        require(manifest.startsWith("SYNTHETIC:"))
        val job =
            pending?.also {
                require(it.id == id && it.manifest == manifest && it.codeVersion == codeVersion)
            } ?: Job(id, manifest, codeVersion, false, cancelled).also { pending = it }
        try {
            while (job.completion == null) job.step()
        } catch (failure: Exception) {
            // Only an allocated-or-uncertain request needs its frozen identity on retry.
            // A cancelled hash pass must not retain the previous cancellation callback.
            if (!job.awaitingRequest) pending = null
            throw failure
        }
        pending = null
        return job.completion!!
    }

    /**
     * One effect per step; at most one 256-effect page retained across both frozen-revision passes.
     */
    inner class Job
    internal constructor(
        val id: UUID,
        val manifest: String,
        val codeVersion: String,
        val live: Boolean,
        private val cancelled: () -> Boolean,
        private val fit: Boolean = false,
        private val automatic: AutomaticCurveRequest? = null,
    ) {
        val revision = automatic?.revision ?: inputs.state().revision
        private var session: SessionSnapshot? = null
        private var first = 0L
        private var last = 0L
        private var count = 0L
        private val hash = PowerReplayHash()
        private val profile = PowerReplayHash()
        private var inputHash = ""
        private var acquisition: String? = null
        private var acquisitionHash: String? = null
        private var provenance: AnalysisProvenance? = null
        private val requestId = automatic?.request ?: UUID.randomUUID()
        private var generation: Long? = null
        private var phase = 0
        private var cursor = Cursor()
        private val engine =
            BudgetedPowerCurve(
                id,
                cancelled = cancelled,
                coverageOrigin =
                    if (fit) FitSource.COVERAGE
                    else if (live) "committed-real-karoo-diagnostic-effects-v1"
                    else "committed-synthetic-effects-v1",
            )
        private val replay =
            CanonicalPowerReplay(id) { part ->
                if (cancelled()) throw CancellationException()
                engine.accept(part)
            }
        var completion: PreparedPowerCompletion? = null
            private set

        val awaitingRequest
            get() = phase == 1

        val allocatedGeneration
            get() = generation

        internal val retainedPageSize
            get() = cursor.page.size

        init {
            hash.token(id.toString())
            hash.token(
                "canonical-power-hold-v1:power-range-means-v2:power-replay-work-v2:16384:100000000"
            )
            hash.token(manifest)
        }

        private inner class Cursor {
            var page = emptyList<CommittedEffect>()
            private var offset = 0
            private var afterRevision = 0L
            private var index = -1
            var exhausted = false
                private set

            fun next(): CommittedEffect? {
                if (offset == page.size) {
                    if (cancelled()) throw CancellationException()
                    val pageBucket = if (phase == 0) CurveWork.HASH_PAGE else CurveWork.REPLAY_PAGE
                    timing?.count(
                        if (phase == 0) CurveCount.HASH_PAGES else CurveCount.REPLAY_PAGES
                    )
                    page =
                        timed(pageBucket) {
                            if (live) {
                                val window = inputs.replayWindow(id, revision, afterRevision, index)
                                afterRevision = window.lastRevision
                                index = window.lastIndex
                                exhausted = window.candidates == 0
                                timing?.count(
                                    if (phase == 0) CurveCount.HASH_SCANNED
                                    else CurveCount.REPLAY_SCANNED,
                                    window.candidates.toLong(),
                                )
                                window.effects
                            } else {
                                inputs.replay(revision, afterRevision, index).also {
                                    exhausted = it.isEmpty()
                                }
                            }
                        }
                    offset = 0
                    if (page.isEmpty()) return null
                }
                return page[offset++].also {
                    if (!live) {
                        afterRevision = it.revision
                        index = it.index
                    }
                }
            }
        }

        fun step() {
            if (completion != null) return
            timing?.count(CurveCount.STEPS)
            val bucket =
                when (phase) {
                    0 -> CurveWork.HASH
                    1 -> CurveWork.REQUEST
                    else -> CurveWork.REPLAY
                }
            timed(bucket) { stepInternal() }
            timing?.count(CurveCount.COMPLETED_STEPS)
        }

        private fun stepInternal() {
            when (phase) {
                0 -> {
                    if (live && cancelled()) throw CancellationException()
                    val row = cursor.next()
                    if (row != null) {
                        timing?.count(CurveCount.HASH_DECODED)
                        if (!live) timing?.count(CurveCount.HASH_SCANNED)
                        if (relevant(row.update, id)) {
                            timing?.count(CurveCount.HASH_SELECTED)
                            row.update.sessionChanges
                                .singleOrNull { it.id == id }
                                ?.let { session = it }
                            if (first == 0L) first = row.revision
                            last = row.revision
                            count++
                            hash.document(selectedDocument(row, id))
                            if (live || fit) {
                                val text =
                                    requireNotNull(row.metadata.acquisition) {
                                        "Missing acquisition provenance"
                                    }
                                val j = JSONObject(text)
                                if (fit) FitSource.validate(j)
                                else CollectorCodec.validateLivePowerAcquisition(j)
                                require(
                                    j.getString("origin") ==
                                        if (fit) FitSource.ORIGIN else "real-karoo-diagnostic"
                                )
                                require(row.metadata.policy == AdmissionPolicy())
                                require(
                                    j.getString("epoch") ==
                                        (session ?: row.update.checkpoint.latestSession)!!
                                            .epochId
                                            .toString()
                                )
                                val digest = PowerReplayHash().also { it.document(j) }.finish()
                                require(acquisitionHash == null || acquisitionHash == digest) {
                                    "Mixed acquisition provenance"
                                }
                                acquisition = text
                                acquisitionHash = digest
                                hash.document(j)
                            }
                            if (!live && !fit) {
                                require(row.metadata.acquisition == null) {
                                    "Real acquisition cannot use a synthetic calculation"
                                }
                            }
                            row.update.checkpoint.profileObservation?.let {
                                profile.document(CollectorCodec.observation(it))
                            }
                        }
                    } else if (cursor.exhausted) {
                        val s = checkNotNull(session) { "No committed session" }
                        require(
                            s.phase in setOf(SessionPhase.ENDED_LOCALLY, SessionPhase.INTERRUPTED)
                        ) {
                            "Session is still active"
                        }
                        if (live) {
                            require(
                                s.phase == SessionPhase.ENDED_LOCALLY &&
                                    s.origin == SessionOrigin.OBSERVED_START &&
                                    s.ambiguityGroupId == null
                            )
                            require(supportsRealProvenance(s))
                        }
                        if (fit) FitSource.requireSession(s)
                        inputHash = hash.finish()
                        val original =
                            automatic?.let(analyses::automaticRun)?.provenance?.let(::JSONObject)
                        provenance =
                            AnalysisProvenance(
                                inputHash,
                                "${s.source.adapterId}:${s.source.adapterVersion}:${s.normalizationVersion}",
                                profile.finish(),
                                "power-range-means-v2",
                                "canonical-power-hold-v1",
                                "power-replay-work-v2:16384:100000000:${s.policy.version}:${s.policy.channelSilenceNanos}",
                                "not-applicable-v1",
                                "not-applicable-v1",
                                original?.let { Instant.parse(it.getString("requestedAt")) }
                                    ?: Instant.now(),
                                original?.getString("codeVersion") ?: codeVersion,
                            )
                        cursor = Cursor()
                        timing?.mark(CurveMark.HASHED)
                        phase = 1
                    }
                }
                1 -> {
                    if (live && cancelled()) throw CancellationException()
                    generation =
                        analyses.request(
                            if (fit) FitSource.slot(id) else if (live) realSlot(id) else slot(id),
                            requestId,
                            provenance!!,
                        )
                    timing?.mark(CurveMark.REQUESTED)
                    phase = 2
                }
                2 ->
                    try {
                        if (live && cancelled()) throw CancellationException()
                        val row = cursor.next()
                        if (row != null) {
                            timing?.count(CurveCount.REPLAY_DECODED)
                            if (!live) timing?.count(CurveCount.REPLAY_SCANNED)
                            if (relevant(row.update, id)) {
                                timing?.count(CurveCount.REPLAY_SELECTED)
                                require(row.metadata.policy.version == "admission-v1") {
                                    "Unsupported admission policy"
                                }
                                if (!live && !fit)
                                    require(session!!.policy.version == "preview-silence-v1") {
                                        "Real policy cannot use a synthetic calculation"
                                    }
                                replay.accept(row.update, row.metadata.loss)
                            }
                        } else if (cursor.exhausted) {
                            check(replay.session == session)
                            val snapshot = engine.snapshot()
                            if (
                                automatic != null && snapshot.durations.none { it.record != null }
                            ) {
                                finish(
                                    AnalysisTerminal(
                                        AnalysisStatus.UNAVAILABLE,
                                        Instant.now(),
                                        reason = "INSUFFICIENT_POWER_COVERAGE",
                                    )
                                )
                                return
                            }
                            finish(
                                AnalysisTerminal(
                                    AnalysisStatus.AVAILABLE,
                                    Instant.now(),
                                    curve =
                                        StoredPowerCurve(
                                            session!!,
                                            snapshot,
                                            revision,
                                            first,
                                            last,
                                            inputHash,
                                            manifest,
                                            engine.reserved,
                                            engine.limited,
                                            count,
                                            engine.intervalCount,
                                            acquisition,
                                        ),
                                )
                            )
                        }
                    } catch (failure: Exception) {
                        if (
                            automatic != null &&
                                (failure is CancellationException ||
                                    failure is android.database.sqlite.SQLiteException)
                        )
                            throw failure
                        fail(
                            if (failure is CancellationException) "CANCELLED"
                            else "INVALID_OR_UNSUPPORTED_POWER_REPLAY"
                        )
                    }
            }
        }

        fun cancel(replacePrepared: Boolean = false): PreparedPowerCompletion? {
            if (
                (completion == null || replacePrepared) &&
                    generation != null &&
                    completion?.terminal?.reason != "CANCELLED"
            )
                fail("CANCELLED")
            return completion
        }

        private fun fail(reason: String) =
            finish(AnalysisTerminal(AnalysisStatus.FAILED, Instant.now(), reason = reason))

        private fun finish(terminal: AnalysisTerminal) {
            if (terminal.status == AnalysisStatus.AVAILABLE) timing?.mark(CurveMark.REPLAYED)
            completion = PreparedPowerCompletion(checkNotNull(generation), terminal)
            cursor = Cursor()
            phase = 3
        }
    }

    private fun <T> timed(bucket: CurveWork, action: () -> T): T = timing.let {
        if (it == null) action() else it.measure(bucket, action)
    }

    private fun relevant(u: LifecycleUpdate, id: UUID) =
        u.envelope?.sessionId == id ||
            u.sessionChanges.any { it.id == id } ||
            u.coverageBreaks.any { it.sessionId == id }

    private fun selectedDocument(row: CommittedEffect, id: UUID): JSONObject {
        val u = row.update
        val selected =
            u.copy(
                envelope = u.envelope?.takeIf { it.sessionId == id },
                sessionChanges = u.sessionChanges.filter { it.id == id },
                coverageBreaks = u.coverageBreaks.filter { it.sessionId == id },
            )
        // Full checkpoint can name another session during recovery. Hash only selected facts.
        val j = CollectorCodec.update(selected)
        j.remove("checkpoint")
        j.put("checkpointSchema", u.checkpoint.schemaVersion)
        j.put(
            "profile",
            u.checkpoint.profileObservation?.let(CollectorCodec::observation) ?: JSONObject.NULL,
        )
        if (
            u.checkpoint.epochId ==
                (u.sessionChanges.firstOrNull { it.id == id }?.epochId
                    ?: u.envelope?.stamp?.epochId)
        ) {
            j.put("horizonReceipt", u.checkpoint.lastReceipt?.elapsedNanos ?: JSONObject.NULL)
        }
        val session =
            u.sessionChanges.firstOrNull { it.id == id }
                ?: u.checkpoint.latestSession?.takeIf { it.id == id }
        val loss =
            row.metadata.loss?.takeIf { loss ->
                session != null &&
                    loss.first.epochId == session.epochId &&
                    loss.last.ingestSequence >= session.firstReceipt.ingestSequence &&
                    (loss.first.ingestSequence <= session.lastReceipt.ingestSequence ||
                        session.interruptionReason == InterruptionReason.TRANSPORT_LOSS)
            }
        val terminal = row.metadata.terminal?.takeIf { session?.interruptionReason == it }
        j.put("metadata", CollectorCodec.metadata(row.metadata.policy, loss, terminal))
        return j
    }
}

internal enum class CurveWork {
    CONTROL,
    HASH_PAGE,
    HASH,
    REQUEST,
    REPLAY_PAGE,
    REPLAY,
    COMPLETE,
    READBACK,
    CANONICAL,
    WAIT,
    BACKOFF,
}

internal enum class CurveCount {
    STEPS,
    COMPLETED_STEPS,
    HASH_SCANNED,
    HASH_DECODED,
    HASH_SELECTED,
    HASH_PAGES,
    REPLAY_SCANNED,
    REPLAY_DECODED,
    REPLAY_SELECTED,
    REPLAY_PAGES,
    WAITS,
    RETRIES,
}

internal enum class CurveMark {
    FIRST_WORKER,
    HASHED,
    REQUESTED,
    REPLAYED,
    PUBLISHED,
}

internal enum class CurveOutcome {
    RUNNING,
    SAVED,
    FAILED,
    CANCELLED,
    DISCARDED,
    STOPPED,
}

internal data class CurveTimingSnapshot(
    val work: Map<CurveWork, Long>,
    val counts: Map<CurveCount, Long>,
    val marks: Map<CurveMark, Long>,
    val elapsedNanos: Long,
    val residualNanos: Long,
    val outcome: CurveOutcome,
    val incomplete: Boolean,
    val pacingPolicy: String,
    val maximumTurnsBetweenWaits: Int,
)

/** Fixed-size execution accounting; never part of canonical time or persisted result identity. */
internal class CurveTiming(
    private val clock: () -> Long = System::nanoTime,
    private val pacingPolicy: String = "single-effect-wait-v1",
    private val maximumTurnsBetweenWaits: Int = 1,
) {
    private val work = LongArray(CurveWork.entries.size)
    private val counts = LongArray(CurveCount.entries.size)
    private val marks = arrayOfNulls<Long>(CurveMark.entries.size)
    private var incomplete = false
    private var outcome = CurveOutcome.RUNNING
    private var bucket: CurveWork? = null
    private val start = readClock() ?: 0L
    private var last = start

    private fun readClock(): Long? =
        try {
            clock()
        } catch (_: Exception) {
            incomplete = true
            null
        }

    private fun tick() {
        if (incomplete || outcome != CurveOutcome.RUNNING) return
        val now = readClock() ?: return
        try {
            val delta = Math.subtractExact(now, last)
            check(delta >= 0)
            // Validate the total before changing any exclusive bucket.
            Math.subtractExact(now, start)
            bucket?.let { work[it.ordinal] = Math.addExact(work[it.ordinal], delta) }
            last = now
        } catch (_: Exception) {
            incomplete = true
        }
    }

    fun <T> measure(bucket: CurveWork, action: () -> T): T {
        val previous =
            synchronized(this) {
                tick()
                this.bucket.also { this.bucket = bucket }
            }
        try {
            return action()
        } finally {
            synchronized(this) {
                tick()
                this.bucket = previous
            }
        }
    }

    @Synchronized
    fun count(counter: CurveCount, increment: Long = 1) {
        if (outcome == CurveOutcome.RUNNING) {
            val current = counts[counter.ordinal]
            counts[counter.ordinal] = current + minOf(increment, Long.MAX_VALUE - current)
        }
    }

    @Synchronized
    fun mark(marker: CurveMark) {
        if (outcome != CurveOutcome.RUNNING) return
        tick()
        if (!incomplete && marks[marker.ordinal] == null) marks[marker.ordinal] = last - start
    }

    @Synchronized
    fun finish(outcome: CurveOutcome) {
        if (this.outcome != CurveOutcome.RUNNING) return
        tick()
        this.outcome = outcome
        if (outcome == CurveOutcome.STOPPED) incomplete = true
    }

    @Synchronized
    fun snapshot(): CurveTimingSnapshot {
        val elapsed = last - start
        return CurveTimingSnapshot(
            java.util.Collections.unmodifiableMap(
                CurveWork.entries.associateWith { work[it.ordinal] }
            ),
            java.util.Collections.unmodifiableMap(
                CurveCount.entries.associateWith { counts[it.ordinal] }
            ),
            java.util.Collections.unmodifiableMap(
                CurveMark.entries
                    .mapNotNull { key -> marks[key.ordinal]?.let { key to it } }
                    .toMap()
            ),
            elapsed,
            elapsed - work.sum(),
            outcome,
            incomplete,
            pacingPolicy,
            maximumTurnsBetweenWaits,
        )
    }
}
