package com.oxywatt.diagnostic

import com.oxywatt.core.collection.*
import com.oxywatt.diagnostic.persistence.*
import java.util.UUID
import java.util.concurrent.CancellationException
import org.json.JSONObject

internal enum class LiveCurveStatus {
    UNAVAILABLE,
    LOADING,
    READY,
    QUEUED,
    CALCULATING,
    SAVED,
    PENDING,
    FAILED,
    RETRYING,
    DEFERRED,
}

internal enum class LiveCurveReason {
    NO_ENDED_SESSION,
    SOURCE_NOT_IDLE,
    STORAGE_BLOCKED,
    CANCELLED,
    ANALYSIS_ERROR,
    SELECT_SESSION,
    ACTIVE_SESSION,
    INTERRUPTED_SESSION,
    COLD_SESSION,
    AMBIGUOUS_SESSION,
    LAST_RIDE_CHANGED,
    BUSY,
    INSUFFICIENT_COVERAGE,
}

internal data class LiveCurveSnapshot(
    val status: LiveCurveStatus = LiveCurveStatus.UNAVAILABLE,
    val reason: LiveCurveReason? = LiveCurveReason.SELECT_SESSION,
    val saved: StoredAnalysis? = null,
    val canCalculate: Boolean = false,
    val session: SessionSnapshot? = null,
)

internal data class LocalSessionCard(
    val session: SessionSnapshot,
    val loading: Boolean = true,
    val status: AnalysisStatus? = null,
    val availableDurations: Int? = null,
    val error: Boolean = false,
    val lastRideResult: StoredAnalysis? = null,
    val automaticPending: Boolean = false,
    val automaticFailed: Boolean = false,
)

internal data class LocalSessionsSnapshot(
    val cards: List<LocalSessionCard> = emptyList(),
    val revision: Long = 0,
    val loading: Boolean = false,
    val truncated: Boolean = false,
    val error: Boolean = false,
    val unavailable: Boolean = true,
    val canChange: Boolean = false,
    val dirty: Boolean = false,
)

internal data class LastRideTarget(val id: UUID, val revision: Long)

internal data class LastRideSnapshot(
    val target: LastRideTarget? = null,
    val curve: LiveCurveSnapshot = LiveCurveSnapshot(),
    val emptyText: Int = R.string.local_sessions_unavailable,
    val notice: LiveCurveReason? = null,
)

private fun latestLocalRide(sessions: Sequence<SessionSnapshot>): SessionSnapshot? =
    sessions
        .filter { it.phase == SessionPhase.ENDED_LOCALLY && it.source.adapterId == "karoo" }
        .maxWithOrNull(compareBy({ it.lastReceipt.utc }, { it.id }))

/** All SQL and work are confined to the canonical worker. UI actions coalesce under one gate. */
internal class LiveCurveController(
    private val inputs: InputRepository,
    private val analyses: AnalysisRepository,
    private val owner: LiveDiagnosticCoordinator,
    private val codeVersion: String,
    private val elapsed: () -> Long,
    private val executionClock: (() -> Long)? = System::nanoTime,
    private val pacing: AnalysisPacing = AnalysisPacing(),
) {
    @Volatile private var timing: CurveTiming? = null

    fun timingSnapshot(): CurveTimingSnapshot? = timing?.snapshot()

    private var analysisProgressed = false

    /** Worker-only: list reads and retry/fault/cancellation turns cannot consume a burst. */
    fun shouldWaitAfterTurn(): Boolean =
        pacing.shouldWait(
            analysisProgressed &&
                busy &&
                (job != null || automatic != null) &&
                healthy() &&
                elapsed() >= retryAt &&
                !owner.analysisMustCancel() &&
                (completion == null || completion?.terminal?.status == AnalysisStatus.AVAILABLE)
        )

    fun <T> measureWorker(bucket: CurveWork, action: () -> T): T {
        val t = timing
        return if (t == null) action() else t.measure(bucket, action)
    }

    fun waitForWorker(action: () -> Unit) {
        val t = timing
        t?.count(CurveCount.WAITS)
        val bucket = if (elapsed() < retryAt) CurveWork.BACKOFF else CurveWork.WAIT
        measureWorker(bucket, action)
    }

    fun stopped() {
        pacing.shouldWait(false)
        timing?.finish(CurveOutcome.STOPPED)
    }

    private val actionGate = Any()
    private var requested: UUID? = null
    private var selection: UUID? = null
    private var lastRideRequest: LastRideTarget? = null
    private var lastRideNotice: LiveCurveReason? = null
    private var refresh = true
    private var refreshSelection = false
    @Volatile private var busy = false
    @Volatile private var view = LiveCurveSnapshot()
    @Volatile private var list = LocalSessionsSnapshot(loading = true, unavailable = false)
    private var enrich = 0
    private var pageAttemptRevision = -1L
    private var latestRide: SessionSnapshot? = null

    private class AutomaticWork(
        val intent: AutomaticCurveRequest,
        val job: PowerCurveCalculation.Job,
        var failure: AnalysisTerminal? = null,
    )

    private var automatic: AutomaticWork? = null
    private var automaticCheckedRevision = -1L
    @Volatile private var automaticStatus: Pair<UUID, LiveCurveStatus>? = null
    var completedAutomatic: StoredAnalysis? = null
        private set

    fun activeAutomaticSession(): UUID? = automatic?.intent?.session

    fun snapshot(): LiveCurveSnapshot {
        val current = view
        val sourceReady = owner.canAnalyze()
        val running = automaticStatus
        val selected = current.session?.id
        return current.copy(
            status =
                when {
                    running != null && running.first == selected -> running.second
                    current.status == LiveCurveStatus.READY && !sourceReady ->
                        LiveCurveStatus.UNAVAILABLE
                    else -> current.status
                },
            reason =
                when {
                    running?.second == LiveCurveStatus.RETRYING && running.first == selected ->
                        LiveCurveReason.STORAGE_BLOCKED
                    !sourceReady && selected != null && current.reason == null ->
                        LiveCurveReason.SOURCE_NOT_IDLE
                    busy && running != null && selected != null && running.first != selected ->
                        LiveCurveReason.BUSY
                    else -> current.reason
                },
            canCalculate =
                current.canCalculate &&
                    !busy &&
                    sourceReady &&
                    synchronized(actionGate) { selection == null && lastRideRequest == null },
        )
    }

    fun sessions(): LocalSessionsSnapshot =
        list.copy(
            canChange = !busy && healthy(),
            dirty = owner.snapshot().revision != list.revision,
        )

    fun lastRide(): LastRideSnapshot {
        val page = list
        val latest = latestLocalRide(page.cards.asSequence().map { it.session })
        val card = page.cards.firstOrNull { it.session == latest }
        val (pending, notice, actionPending) =
            synchronized(actionGate) {
                Triple(lastRideRequest, lastRideNotice, selection != null || requested != null)
            }
        if (card == null || page.error) {
            val message =
                when {
                    page.error -> R.string.local_sessions_error
                    page.unavailable -> R.string.local_sessions_unavailable
                    page.loading -> R.string.local_sessions_loading
                    page.truncated -> R.string.last_ride_truncated
                    else -> R.string.last_ride_empty
                }
            return LastRideSnapshot(
                emptyText = message,
                notice = if (storageBlocked()) LiveCurveReason.STORAGE_BLOCKED else notice,
            )
        }
        val identity = LastRideTarget(card.session.id, page.revision)
        val selected = snapshot().takeIf { it.session == card.session }
        val saved =
            if (
                selected == null ||
                    selected.reason == LiveCurveReason.STORAGE_BLOCKED &&
                        selected.status == LiveCurveStatus.UNAVAILABLE
            )
                card.lastRideResult
            else selected.saved
        val auto = automaticStatus?.takeIf { it.first == identity.id }?.second
        val waiting = card.automaticPending || auto != null
        val blocked = !healthy() || auto == LiveCurveStatus.RETRYING
        val noCoverage = saved?.terminal?.reason == "INSUFFICIENT_POWER_COVERAGE"
        val invalid = refusal(card.session)
        val reason =
            invalid
                ?: if (blocked) LiveCurveReason.STORAGE_BLOCKED
                else if (noCoverage) LiveCurveReason.INSUFFICIENT_COVERAGE
                else if (card.automaticFailed) LiveCurveReason.ANALYSIS_ERROR
                else
                    selected?.reason
                        ?: if (!owner.canAnalyze()) LiveCurveReason.SOURCE_NOT_IDLE
                        else if (card.error) LiveCurveReason.ANALYSIS_ERROR else null
        val status =
            when {
                waiting && blocked -> LiveCurveStatus.RETRYING
                waiting && !owner.canAnalyze() -> LiveCurveStatus.DEFERRED
                auto != null -> auto
                waiting -> LiveCurveStatus.QUEUED
                noCoverage -> LiveCurveStatus.UNAVAILABLE
                pending == identity -> LiveCurveStatus.QUEUED
                card.automaticFailed -> LiveCurveStatus.FAILED
                selected != null -> selected.status
                reason == LiveCurveReason.ANALYSIS_ERROR -> LiveCurveStatus.FAILED
                reason != null -> LiveCurveStatus.UNAVAILABLE
                card.loading -> LiveCurveStatus.LOADING
                saved?.status == AnalysisStatus.AVAILABLE -> LiveCurveStatus.SAVED
                saved?.status == AnalysisStatus.PENDING -> LiveCurveStatus.PENDING
                saved != null -> LiveCurveStatus.FAILED
                else -> LiveCurveStatus.READY
            }
        return LastRideSnapshot(
            identity,
            LiveCurveSnapshot(
                status = status,
                reason = reason,
                saved = saved.takeIf { invalid == null },
                canCalculate =
                    !blocked &&
                        (!busy || auto != null) &&
                        !noCoverage &&
                        pending == null &&
                        !actionPending &&
                        !card.loading &&
                        owner.canAnalyze() &&
                        invalid == null &&
                        status != LiveCurveStatus.RETRYING &&
                        saved?.status != AnalysisStatus.AVAILABLE,
                session = card.session,
            ),
            notice = notice,
        )
    }

    fun requestLastRide(identity: LastRideTarget) {
        synchronized(actionGate) {
            if (busy) {
                if (automaticStatus?.first != identity.id) lastRideNotice = LiveCurveReason.BUSY
                return
            }
            if (lastRideRequest != null || selection != null || requested != null) return
            lastRideNotice = null
            lastRideRequest = identity
        }
    }

    fun select(id: UUID) =
        synchronized(actionGate) {
            if (!busy && lastRideRequest == null) {
                selection = id
                if (requested != null) timing?.finish(CurveOutcome.DISCARDED)
                requested = null
            }
        }

    fun refreshSessions() =
        synchronized(actionGate) {
            if (!busy) {
                refresh = true
                refreshSelection = true
            }
        }

    fun request() =
        synchronized(actionGate) {
            if (!busy && requested == null && selection == null && snapshot().canCalculate) {
                requested = view.session?.id
                // An acknowledged same-code result is read back, not a new attempt.
                if (
                    view.saved?.let {
                        JSONObject(it.provenance).getString("codeVersion") == codeVersion &&
                            it.status == AnalysisStatus.AVAILABLE
                    } != true
                )
                    startTiming()
            }
        }

    private var job: PowerCurveCalculation.Job? = null
    private var completion: PreparedPowerCompletion? = null
    private var target: UUID? = null
    private var session: SessionSnapshot? = null
    private var loaded = false
    private var retryAt = 0L
    private var retryFailed = false
    private var loadFailed = false
    private var completionAttempted = false
    private var problem: LiveCurveReason? = null
    private var stored: StoredAnalysis? = null

    private fun refusal(s: SessionSnapshot?): LiveCurveReason? =
        when {
            s == null -> LiveCurveReason.NO_ENDED_SESSION
            s.phase == SessionPhase.RECORDING || s.phase == SessionPhase.PAUSED ->
                LiveCurveReason.ACTIVE_SESSION
            s.origin == SessionOrigin.COLD_ATTACH -> LiveCurveReason.COLD_SESSION
            s.ambiguityGroupId != null -> LiveCurveReason.AMBIGUOUS_SESSION
            s.phase != SessionPhase.ENDED_LOCALLY -> LiveCurveReason.INTERRUPTED_SESSION
            s.origin != SessionOrigin.OBSERVED_START -> LiveCurveReason.AMBIGUOUS_SESSION
            !PowerCurveCalculation.supportsRealProvenance(s) -> LiveCurveReason.ANALYSIS_ERROR
            else -> null
        }

    private fun healthy() =
        owner.snapshot().status in setOf(LiveStorageStatus.SAVED, LiveStorageStatus.COLLECTING)

    private fun storageBlocked() =
        owner.snapshot().status in setOf(LiveStorageStatus.RETRYING, LiveStorageStatus.FATAL)

    val hasWork: Boolean
        get() =
            healthy() &&
                elapsed() >= retryAt &&
                (busy ||
                    (owner.canAnalyze() && automaticCheckedRevision != owner.snapshot().revision) ||
                    loadFailed ||
                    view.status == LiveCurveStatus.LOADING ||
                    synchronized(actionGate) {
                        requested != null || lastRideRequest != null || selection != null || refresh
                    } ||
                    enrich < list.cards.size)

    private fun publish() {
        val invalid = refusal(session)
        val cancelled = stored?.terminal?.reason == "CANCELLED"
        val reason =
            problem
                ?: if (cancelled) LiveCurveReason.CANCELLED
                else invalid ?: if (!owner.canAnalyze()) LiveCurveReason.SOURCE_NOT_IDLE else null
        val saved = if (problem == null && !cancelled && invalid == null) stored else null
        view =
            LiveCurveSnapshot(
                when {
                    problem != null || cancelled -> LiveCurveStatus.FAILED
                    invalid != null -> LiveCurveStatus.UNAVAILABLE
                    else ->
                        when (saved?.status) {
                            AnalysisStatus.AVAILABLE -> LiveCurveStatus.SAVED
                            AnalysisStatus.PENDING -> LiveCurveStatus.PENDING
                            AnalysisStatus.FAILED,
                            AnalysisStatus.UNAVAILABLE -> LiveCurveStatus.FAILED
                            null ->
                                if (owner.canAnalyze()) LiveCurveStatus.READY
                                else LiveCurveStatus.UNAVAILABLE
                        }
                },
                reason,
                saved,
                invalid == null && owner.canAnalyze(),
                session,
            )
    }

    private fun readSaved(selected: SessionSnapshot): StoredAnalysis? =
        readRealSavedCurve(analyses, selected)

    private fun updateCard(error: Boolean = problem != null, working: Boolean = false) {
        list =
            list.copy(
                cards =
                    java.util.Collections.unmodifiableList(
                        list.cards.map { card ->
                            if (card.session.id == target)
                                card.copy(
                                    loading = working,
                                    automaticPending =
                                        if (working) card.automaticPending else false,
                                    automaticFailed =
                                        if (working || stored != null) false
                                        else card.automaticFailed,
                                    status = if (error || working) null else stored?.status,
                                    availableDurations =
                                        if (error || working) null
                                        else
                                            stored?.terminal?.curve?.snapshot?.durations?.count {
                                                it.record != null
                                            },
                                    error = error,
                                    lastRideResult =
                                        stored.takeIf {
                                            !error && !working && card.session == latestRide
                                        },
                                )
                            else card
                        }
                    )
            )
    }

    /** One bounded page or one newest-result read per turn; never on render. */
    private fun pumpList(): Boolean {
        val (requestedRefresh, reloadSelection) =
            synchronized(actionGate) {
                Pair(refresh, refreshSelection).also {
                    refresh = false
                    refreshSelection = false
                }
            }
        val revision = owner.snapshot().revision
        if (requestedRefresh || (revision != pageAttemptRevision && enrich >= list.cards.size)) {
            pageAttemptRevision = revision
            try {
                val page = inputs.recentSessions()
                if (
                    !requestedRefresh &&
                        !list.error &&
                        page.sessions == list.cards.map { it.session }
                ) {
                    list = list.copy(revision = page.revision, truncated = page.truncated)
                } else {
                    latestRide = latestLocalRide(page.sessions.asSequence())
                    list =
                        LocalSessionsSnapshot(
                            java.util.Collections.unmodifiableList(
                                page.sessions.map(::LocalSessionCard)
                            ),
                            page.revision,
                            page.sessions.isNotEmpty(),
                            page.truncated,
                            unavailable = false,
                        )
                    enrich = 0
                }
                if (reloadSelection && target != null) {
                    view = LiveCurveSnapshot(LiveCurveStatus.LOADING, null, session = session)
                    session = null
                    stored = null
                    loaded = false
                    loadFailed = false
                    problem = null
                }
            } catch (_: Exception) {
                list = list.copy(loading = false, error = true)
                enrich = list.cards.size
            }
            return true
        }
        if (enrich >= list.cards.size) return false
        val index = enrich++
        val card = list.cards[index]
        val updated =
            if (card.session.id == target && problem != null) {
                card.copy(loading = false, status = null, availableDurations = null, error = true)
            } else
                try {
                    val result =
                        if (card.session.source.adapterId == "fit-file")
                            readRealSavedCurve(analyses, card.session, fit = true)
                        else readSaved(card.session)
                    card.copy(
                        loading = false,
                        status = result?.status,
                        automaticPending = analyses.pendingAutomatic(card.session.id) != null,
                        automaticFailed = analyses.automaticFailed(card.session.id),
                        lastRideResult = result.takeIf { card.session == latestRide },
                        availableDurations =
                            result?.terminal?.curve?.snapshot?.durations?.count {
                                it.record != null
                            },
                    )
                } catch (_: Exception) {
                    card.copy(loading = false, error = true)
                }
        list =
            list.copy(
                cards =
                    java.util.Collections.unmodifiableList(
                        list.cards.mapIndexed { i, v -> if (i == index) updated else v }
                    ),
                loading = enrich < list.cards.size,
            )
        return true
    }

    fun pump() {
        analysisProgressed = false
        completedAutomatic = null
        val t = timing
        if (t != null) {
            t.measure(CurveWork.CONTROL) { pumpInternal() }
            if (!busy && synchronized(actionGate) { requested == null }) {
                when {
                    view.status == LiveCurveStatus.SAVED -> {
                        t.mark(CurveMark.PUBLISHED)
                        t.finish(CurveOutcome.SAVED)
                    }
                    view.reason == LiveCurveReason.CANCELLED -> t.finish(CurveOutcome.CANCELLED)
                    view.status == LiveCurveStatus.FAILED -> t.finish(CurveOutcome.FAILED)
                    view.status == LiveCurveStatus.UNAVAILABLE -> t.finish(CurveOutcome.DISCARDED)
                }
            }
        } else pumpInternal()
    }

    private fun startAutomatic(intent: AutomaticCurveRequest): Boolean {
        val existing =
            try {
                readSaved(checkNotNull(inputs.session(intent.session)))
            } catch (failure: android.database.sqlite.SQLiteException) {
                automaticStatus = intent.session to LiveCurveStatus.RETRYING
                throw failure
            } catch (_: Exception) {
                analyses.closeAutomatic(intent, "INVALID_OR_UNSUPPORTED_POWER_REPLAY")
                automaticStatus = null
                refresh = true
                return true
            }
        val run = analyses.automaticRun(intent)
        if (
            existing?.status == AnalysisStatus.AVAILABLE ||
                run?.terminal != null ||
                (existing?.status == AnalysisStatus.PENDING &&
                    existing.generation != run?.generation)
        ) {
            analyses.closeAutomatic(intent)
            automaticStatus = null
            refresh = true
            return true
        }
        val armed =
            synchronized(actionGate) {
                if (selection != null || requested != null || !owner.armAnalysis()) false
                else {
                    busy = true
                    true
                }
            }
        if (!armed) return false
        automatic =
            AutomaticWork(
                intent,
                PowerCurveCalculation(inputs, analyses)
                    .beginAutomatic(intent, codeVersion, owner::analysisMustCancel),
            )
        automaticStatus = intent.session to LiveCurveStatus.CALCULATING
        return true
    }

    private fun stopAutomatic() {
        val id = checkNotNull(automatic).intent.session
        automatic = null
        automaticStatus = null
        synchronized(actionGate) {
            busy = false
            refresh = true
            if (target == id) refreshSelection = true
        }
    }

    private fun pumpAutomatic(work: AutomaticWork) {
        if (owner.analysisMustCancel()) {
            stopAutomatic()
            return
        }
        if (elapsed() < retryAt) return
        try {
            val prepared = work.job.completion
            val failure = work.failure
            if (failure != null) {
                val run = analyses.automaticRun(work.intent)
                if (run == null) analyses.closeAutomatic(work.intent, failure.reason)
                else analyses.complete(run.generation, run.terminal ?: failure, work.intent)
                stopAutomatic()
            } else if (prepared == null) {
                try {
                    work.job.step()
                    analysisProgressed = true
                    automaticStatus = work.intent.session to LiveCurveStatus.CALCULATING
                } catch (failure: android.database.sqlite.SQLiteException) {
                    throw failure
                } catch (failure: CancellationException) {
                    throw failure
                } catch (_: Exception) {
                    work.failure =
                        AnalysisTerminal(
                            AnalysisStatus.FAILED,
                            java.time.Instant.now(),
                            reason = "INVALID_OR_UNSUPPORTED_POWER_REPLAY",
                        )
                }
            } else {
                analyses.complete(prepared.generation, prepared.terminal, work.intent)
                completedAutomatic = analyses.run(prepared.generation)
                stopAutomatic()
            }
            retryAt = 0L
            retryFailed = false
        } catch (_: CancellationException) {
            stopAutomatic()
        } catch (_: android.database.sqlite.SQLiteException) {
            automaticStatus = work.intent.session to LiveCurveStatus.RETRYING
            retryAt = elapsed() + if (retryFailed) 5_000_000_000L else 1_000_000_000L
            retryFailed = true
        } catch (_: Exception) {
            // Terminal persistence can fail independently of replay. Preserve the request for
            // explicit recovery.
            work.failure =
                work.failure
                    ?: AnalysisTerminal(
                        AnalysisStatus.FAILED,
                        java.time.Instant.now(),
                        reason = "INVALID_OR_UNSUPPORTED_POWER_REPLAY",
                    )
            retryAt = elapsed() + 5_000_000_000L
        }
    }

    private fun pumpInternal() {
        automatic?.let {
            pumpAutomatic(it)
            return
        }
        if (job != null && owner.analysisMustCancel()) {
            completion = if (!completionAttempted) job!!.cancel(true) else completion
            if (completion == null) {
                job = null
                busy = false
                problem = LiveCurveReason.CANCELLED
                updateCard(error = true)
                view =
                    LiveCurveSnapshot(
                        LiveCurveStatus.FAILED,
                        problem,
                        canCalculate = refusal(session) == null && owner.canAnalyze(),
                        session = session,
                    )
            }
        }
        val shortcut = synchronized(actionGate) { lastRideRequest }
        if (!healthy()) {
            if (shortcut != null)
                synchronized(actionGate) {
                    lastRideNotice = LiveCurveReason.STORAGE_BLOCKED
                    lastRideRequest = null
                }
            view = LiveCurveSnapshot(reason = LiveCurveReason.STORAGE_BLOCKED, session = session)
            return
        }
        if (elapsed() < retryAt) return
        try {
            if (!busy) {
                if (shortcut != null) {
                    val page = inputs.recentSessions()
                    val invalid =
                        when {
                            page.revision != shortcut.revision ||
                                latestLocalRide(page.sessions.asSequence())?.id != shortcut.id ->
                                LiveCurveReason.LAST_RIDE_CHANGED
                            else ->
                                refusal(page.sessions.first { it.id == shortcut.id })
                                    ?: if (!owner.canAnalyze()) LiveCurveReason.SOURCE_NOT_IDLE
                                    else null
                        }
                    if (invalid != null) {
                        finishLastRide(invalid)
                        return
                    }
                }
                val chosen =
                    shortcut?.id ?: synchronized(actionGate) { selection.also { selection = null } }
                if (chosen != null) {
                    target = chosen
                    session = null
                    stored = null
                    loaded = false
                    loadFailed = false
                    problem = null
                }
                val click =
                    shortcut?.id ?: synchronized(actionGate) { requested.also { requested = null } }
                if (click != null && shortcut == null) timing?.mark(CurveMark.FIRST_WORKER)
                if (chosen == null && click == null && !loadFailed) {
                    if (target != null && loaded) publish()
                    if (pumpList()) return
                    val revision = owner.snapshot().revision
                    if (owner.canAnalyze() && automaticCheckedRevision != revision) {
                        val intent = analyses.pendingAutomatic()
                        if (intent != null) {
                            startAutomatic(intent)
                            return
                        }
                        automaticCheckedRevision = revision
                    }
                }
                if (target == null) {
                    view = LiveCurveSnapshot()
                    return
                }
                if (session == null || click == target || loadFailed) {
                    session = inputs.session(target!!)
                    loadFailed = false
                }
                if (refusal(session) != null) {
                    stored = null
                    publish()
                    return
                }
                if (problem != null && click == null && !loadFailed) {
                    publish()
                    return
                }
                if (!loaded || loadFailed || (click != null && problem != null)) {
                    problem = null
                    stored = null
                    loaded = false
                    stored = readSaved(session!!)
                    loaded = true
                    loadFailed = false
                }
                if (click == target && click != null && owner.canAnalyze()) {
                    val intent = analyses.pendingAutomatic(click)
                    if (intent != null && startAutomatic(intent)) return
                }
                val savedForCode =
                    stored?.let {
                        it.status == AnalysisStatus.AVAILABLE &&
                            JSONObject(it.provenance).getString("codeVersion") == codeVersion
                    } == true
                if (
                    click == target &&
                        !savedForCode &&
                        !(shortcut != null && stored?.status == AnalysisStatus.AVAILABLE)
                ) {
                    if (shortcut != null) {
                        startTiming()
                        timing?.mark(CurveMark.FIRST_WORKER)
                    }
                    val armed =
                        synchronized(actionGate) {
                            if (
                                selection == null &&
                                    lastRideRequest == shortcut &&
                                    owner.armAnalysis()
                            ) {
                                busy = true
                                requested = null
                                true
                            } else false
                        }
                    if (armed) {
                        updateCard(working = true)
                        job =
                            PowerCurveCalculation(inputs, analyses)
                                .also { it.timing = timing }
                                .beginReal(target!!, codeVersion, owner::analysisMustCancel)
                        completion = null
                        completionAttempted = false
                        problem = null
                        view =
                            LiveCurveSnapshot(LiveCurveStatus.CALCULATING, null, session = session)
                    } else {
                        if (shortcut != null)
                            finishLastRide(
                                if (healthy()) LiveCurveReason.SOURCE_NOT_IDLE
                                else LiveCurveReason.STORAGE_BLOCKED
                            )
                        timing?.finish(CurveOutcome.DISCARDED)
                    }
                }
                if (!busy) {
                    publish()
                    updateCard()
                    return
                }
            }
            if (completion == null) {
                job!!.step()
                completion = job!!.completion
                analysisProgressed = true
            } else {
                completionAttempted = true
                measureWorker(CurveWork.COMPLETE) {
                    analyses.complete(completion!!.generation, completion!!.terminal)
                }
                measureWorker(CurveWork.READBACK) {
                    stored = readSaved(session!!)
                    job = null
                    completion = null
                    busy = false
                    publish()
                    updateCard()
                }
            }
            retryAt = 0L
            retryFailed = false
        } catch (_: CancellationException) {
            completion = job?.cancel()
            if (completion == null) {
                job = null
                busy = false
            }
            problem = LiveCurveReason.CANCELLED
            updateCard(error = true)
            view =
                LiveCurveSnapshot(
                    LiveCurveStatus.FAILED,
                    problem,
                    canCalculate = refusal(session) == null && owner.canAnalyze(),
                    session = session,
                )
        } catch (_: android.database.sqlite.SQLiteException) {
            timing?.count(CurveCount.RETRIES)
            // No job/request exists if its initial frozen-revision read failed.
            if (busy && job == null)
                synchronized(actionGate) {
                    busy = false
                    if (shortcut == null && selection == null) requested = target
                }
            if (shortcut != null && job == null) finishLastRide(LiveCurveReason.STORAGE_BLOCKED)
            retryAt = elapsed() + if (retryFailed) 5_000_000_000L else 1_000_000_000L
            retryFailed = true
            loadFailed = !busy
            if (!busy) updateCard(error = true)
            view =
                LiveCurveSnapshot(
                    LiveCurveStatus.RETRYING,
                    LiveCurveReason.STORAGE_BLOCKED,
                    session = session,
                )
        } catch (_: Exception) {
            job = null
            completion = null
            busy = false
            loadFailed = false
            synchronized(actionGate) { requested = null }
            if (shortcut != null && session?.id != shortcut.id)
                finishLastRide(LiveCurveReason.ANALYSIS_ERROR)
            problem = LiveCurveReason.ANALYSIS_ERROR
            updateCard(error = true)
            view =
                LiveCurveSnapshot(
                    LiveCurveStatus.FAILED,
                    problem,
                    canCalculate = refusal(session) == null && owner.canAnalyze(),
                    session = session,
                )
        } finally {
            if (shortcut != null) synchronized(actionGate) { lastRideRequest = null }
        }
    }

    private fun finishLastRide(reason: LiveCurveReason) {
        synchronized(actionGate) {
            lastRideNotice = reason
            if (reason == LiveCurveReason.LAST_RIDE_CHANGED) refresh = true
        }
    }

    private fun startTiming() {
        timing = executionClock?.let { CurveTiming(it, pacing.policy, pacing.maximumTurns) }
    }
}

internal fun liveCurveText(
    context: android.content.Context,
    state: LiveCurveSnapshot,
    includeDetails: Boolean = true,
): String {
    fun text(id: Int) = context.getString(id)
    val status =
        when (state.status) {
            LiveCurveStatus.LOADING -> R.string.local_sessions_loading
            LiveCurveStatus.READY -> R.string.live_curve_ready
            LiveCurveStatus.QUEUED -> R.string.last_ride_queued
            LiveCurveStatus.CALCULATING -> R.string.live_curve_calculating
            LiveCurveStatus.SAVED -> R.string.live_curve_saved
            LiveCurveStatus.PENDING -> R.string.live_curve_pending
            LiveCurveStatus.FAILED -> R.string.live_curve_failed
            LiveCurveStatus.RETRYING -> R.string.live_curve_retrying
            LiveCurveStatus.DEFERRED -> R.string.last_ride_deferred
            LiveCurveStatus.UNAVAILABLE ->
                if (state.reason == LiveCurveReason.SELECT_SESSION) R.string.local_sessions_select
                else R.string.live_curve_no_session
        }
    val effectiveReason =
        state.reason
            ?: when (state.saved?.terminal?.reason) {
                "CANCELLED" -> LiveCurveReason.CANCELLED
                "INSUFFICIENT_POWER_COVERAGE" -> LiveCurveReason.INSUFFICIENT_COVERAGE
                "INVALID_OR_UNSUPPORTED_POWER_REPLAY" -> LiveCurveReason.ANALYSIS_ERROR
                else -> null
            }
    val reason = effectiveReason?.let { text(liveCurveReasonResource(it)) }
    val saved = state.saved
    val curve = saved?.terminal?.curve
    val details =
        if (saved == null || !includeDetails) ""
        else {
            val header =
                context.getString(R.string.live_curve_generation, saved.generation, text(status))
            if (curve == null) header
            else {
                val values =
                    curve.snapshot.durations.joinToString("\n") { d ->
                        context.getString(
                            R.string.live_curve_duration,
                            d.durationSeconds,
                            d.record?.let {
                                String.format(
                                    java.util.Locale.US,
                                    text(R.string.live_curve_watts),
                                    it.meanWatts,
                                )
                            }
                                ?: text(
                                    if (
                                        d.unavailableReason ==
                                            com.oxywatt.core.power.PowerUnavailableReason
                                                .RESOURCE_LIMIT
                                    )
                                        R.string.live_curve_duration_limited
                                    else R.string.live_curve_no_window
                                ),
                        )
                    }
                header +
                    "\n" +
                    context.getString(
                        R.string.live_curve_details,
                        curve.revision,
                        curve.inputHash,
                        text(
                            if (curve.snapshot.resourceLimited) R.string.live_curve_limited
                            else R.string.live_curve_complete
                        ),
                        values,
                    )
            }
        }
    return listOf(
            text(R.string.live_curve_scope).takeIf { includeDetails },
            state.session?.takeIf { includeDetails }?.let { sessionText(context, it) },
            text(status),
            reason,
            details,
        )
        .filterNotNull()
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString("\n")
}

internal fun liveCurveReasonResource(reason: LiveCurveReason): Int =
    when (reason) {
        LiveCurveReason.SELECT_SESSION -> R.string.local_sessions_select
        LiveCurveReason.ACTIVE_SESSION -> R.string.local_sessions_active
        LiveCurveReason.INTERRUPTED_SESSION -> R.string.canonical_interrupted
        LiveCurveReason.COLD_SESSION -> R.string.canonical_cold
        LiveCurveReason.AMBIGUOUS_SESSION -> R.string.local_sessions_ambiguous
        LiveCurveReason.NO_ENDED_SESSION -> R.string.live_curve_no_session
        LiveCurveReason.SOURCE_NOT_IDLE -> R.string.live_curve_not_idle
        LiveCurveReason.STORAGE_BLOCKED -> R.string.live_curve_storage
        LiveCurveReason.BUSY -> R.string.last_ride_busy
        LiveCurveReason.INSUFFICIENT_COVERAGE -> R.string.live_curve_no_window
        LiveCurveReason.CANCELLED -> R.string.live_curve_cancelled
        LiveCurveReason.ANALYSIS_ERROR -> R.string.live_curve_invalid
        LiveCurveReason.LAST_RIDE_CHANGED -> R.string.last_ride_changed
    }
