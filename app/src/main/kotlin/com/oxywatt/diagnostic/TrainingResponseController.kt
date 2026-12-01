package com.oxywatt.diagnostic

import com.oxywatt.core.collection.InputPayload
import com.oxywatt.core.collection.Metric
import com.oxywatt.core.collection.SessionSnapshot
import com.oxywatt.core.collection.SourceTimeMeaning
import com.oxywatt.core.power.TrainingResponse
import com.oxywatt.diagnostic.persistence.*
import java.time.Instant
import java.util.UUID
import org.json.JSONObject

internal data class TrainingResponseRow(val session: SessionSnapshot, val saved: StoredAnalysis?)

internal data class TrainingResponseSnapshot(
    val rows: List<TrainingResponseRow> = emptyList(),
    val group: String = "",
    val busy: Boolean = false,
    val failed: Boolean = false,
)

internal class TrainingResponseController(
    private val inputs: InputRepository,
    private val analyses: AnalysisRepository,
    private val canAnalyze: () -> Boolean,
) {
    private data class Command(val group: String, val session: UUID?)

    @Volatile private var view = TrainingResponseSnapshot()
    @Volatile private var command: Command? = Command("", null)
    private var work: Work? = null

    fun snapshot() = view

    @Synchronized
    fun request(group: String, session: UUID?) {
        if (view.busy || command?.session != null) return
        command = Command(group.trim().take(64), session)
    }

    private fun slot(id: UUID, group: String) =
        AnalysisSlot(id, "training-response-hr", "fit-indoor-150w-v1:$group")

    private fun refresh(group: String) {
        val rows =
            inputs
                .recentSessions()
                .sessions
                .filter { runCatching { FitSource.requireSession(it) }.isSuccess }
                .sortedWith(compareBy({ it.firstReceipt.utc }, { it.id }))
                .map {
                    TrainingResponseRow(
                        it,
                        if (group.isEmpty()) null else analyses.newest(slot(it.id, group)),
                    )
                }
        view = TrainingResponseSnapshot(rows, group)
    }

    val hasWork: Boolean
        get() = canAnalyze() && (work != null || command != null)

    fun pump() {
        if (!canAnalyze()) return
        try {
            val current = work
            if (current != null) {
                if (current.step()) {
                    work = null
                    refresh(current.group)
                }
                return
            }
            val next = synchronized(this) { command.also { command = null } } ?: return
            if (next.session == null || next.group.isEmpty()) {
                refresh(next.group)
                return
            }
            view = view.copy(busy = true, failed = false)
            val session = requireNotNull(inputs.session(next.session))
            FitSource.requireSession(session)
            val acquisition = requireNotNull(inputs.sessionAcquisition(session.id))
            FitSource.validate(acquisition)
            require(acquisition.getString("epoch") == session.epochId.toString())
            work =
                Work(
                    session,
                    next.group,
                    acquisition.getString("sourceHash"),
                    inputs.state().revision,
                )
        } catch (_: Exception) {
            work = null
            view =
                view.copy(
                    rows = view.rows.map { it.copy(saved = null) },
                    busy = false,
                    failed = true,
                )
        }
    }

    private inner class Work(
        private val session: SessionSnapshot,
        val group: String,
        private val sourceHash: String,
        private val revision: Long,
    ) {
        private var position = 0L
        private var count = 0
        private var second: Long? = null
        private var segment = 0L
        private var watts: Double? = null
        private var bpm: Double? = null
        private val screen = TrainingResponse()
        private val oversized =
            session.lastReceipt.elapsedNanos - session.firstReceipt.elapsedNanos >
                21_600_000_000_000L

        private fun flush() {
            second?.let { screen.accept(segment, it, watts, bpm) }
        }

        fun step(): Boolean {
            if (oversized) screen.limit()
            val page =
                if (oversized) emptyList()
                else inputs.observations(position, sessionId = session.id)
            for (row in page) {
                position = row.position
                if (++count > 150_000) {
                    screen.limit()
                    break
                }
                val recordingSegment = row.segment ?: continue
                val metric = row.observation.payload as? InputPayload.MetricReading ?: continue
                if (metric.metric == Metric.CADENCE_RPM) continue
                val time =
                    metric.sourceTime?.takeIf { it.meaning == SourceTimeMeaning.FILE_RECORD }
                        ?: continue
                val bin = time.utc.epochSecond
                if (second != bin || segment != recordingSegment) {
                    flush()
                    require(second?.let { bin >= it } != false)
                    second = bin
                    segment = recordingSegment
                    watts = null
                    bpm = null
                }
                if (metric.metric == Metric.POWER_W) watts = metric.value else bpm = metric.value
            }
            if (page.size == 256 && count <= 150_000) return false
            flush()
            if (count > 150_000) screen.limit()
            val now = Instant.now()
            val result = screen.result
            val terminal =
                if (result == null) {
                    AnalysisTerminal(AnalysisStatus.UNAVAILABLE, now, reason = screen.reason.name)
                } else {
                    val quality = JSONObject().put("version", 1).put("watts", result.watts)
                    AnalysisTerminal(
                        AnalysisStatus.AVAILABLE,
                        now,
                        result.bpm,
                        "bpm",
                        quality.toString(),
                    )
                }
            val provenance =
                AnalysisProvenance(
                    sourceHash,
                    FitSource.MANIFEST,
                    "not-applicable",
                    "training-response-v1",
                    FitSource.NORMALIZATION,
                    "150w-first-eligible-v1",
                    "declared-indoor:$group",
                    "saved-line-v1",
                    now,
                    BuildConfig.CODE_REVISION,
                    inputRevision = revision,
                )
            val generation =
                analyses.request(slot(session.id, group), UUID.randomUUID(), provenance)
            analyses.complete(generation, terminal)
            return true
        }
    }
}
