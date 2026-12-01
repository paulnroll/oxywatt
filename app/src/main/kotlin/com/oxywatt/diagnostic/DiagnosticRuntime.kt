package com.oxywatt.diagnostic

import android.content.Context
import android.os.SystemClock
import com.oxywatt.diagnostic.persistence.AnalysisRepository
import com.oxywatt.diagnostic.persistence.CurveTimingSnapshot
import com.oxywatt.diagnostic.persistence.CurveWork
import com.oxywatt.diagnostic.persistence.InputRepository
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.json.JSONObject

/** The extension owns subscriptions; Activity access never starts live acquisition. */
internal object DiagnosticRuntime {
    private var model: DiagnosticCapture? = null
    private var run: LiveRun? = null
    private var restartBlocked = false
    private var historySubscribers = 0

    @Synchronized
    fun trainingResponse(): TrainingResponseSnapshot =
        run?.takeUnless { it.finished }?.trainingResponseSnapshot() ?: TrainingResponseSnapshot()

    @Synchronized
    fun requestTrainingResponse(group: String, session: UUID?) {
        run?.requestTrainingResponse(group, session)
    }

    @Synchronized
    fun history(): HistorySnapshot =
        run?.let { live ->
            live.historySnapshot().let {
                if (live.finished) it.copy(status = HistoryStatus.NO_WORKER, entries = emptyList())
                else it
            }
        } ?: HistorySnapshot()

    @Synchronized
    fun refreshHistory(config: HistoryConfig? = null) {
        run?.refreshHistory(config)
    }

    @Synchronized
    fun subscribeHistory(): AutoCloseable {
        historySubscribers++
        return object : AutoCloseable {
            private var closed = false

            override fun close() =
                synchronized(this@DiagnosticRuntime) {
                    if (!closed) {
                        closed = true
                        historySubscribers--
                    }
                }
        }
    }

    @Synchronized private fun hasHistorySubscribers() = historySubscribers > 0

    private var fieldSubscribers = 0

    @Synchronized
    fun savedField(): SavedFieldSnapshot =
        run?.let { live ->
            val snapshot = live.fieldSnapshot()
            if (live.finished)
                snapshot.copy(status = SavedFieldStatus.NO_WORKER, points = emptyList())
            else snapshot
        } ?: SavedFieldSnapshot()

    @Synchronized
    fun bindSavedField(binding: SavedFieldBinding) {
        run?.bindField(binding)
    }

    @Synchronized
    fun clearSavedField() {
        run?.clearField()
    }

    /** View attachment observes the existing worker; it cannot start or retain a source. */
    @Synchronized
    fun subscribeSavedField(): AutoCloseable {
        fieldSubscribers++
        return object : AutoCloseable {
            private var closed = false

            override fun close() =
                synchronized(this@DiagnosticRuntime) {
                    if (!closed) {
                        closed = true
                        fieldSubscribers--
                    }
                }
        }
    }

    @Synchronized private fun hasFieldSubscribers() = fieldSubscribers > 0

    @Synchronized
    fun capture(context: Context): DiagnosticCapture {
        model?.let {
            return it
        }
        val capture =
            DiagnosticCapture(File(context.applicationContext.filesDir, "diagnostic-report.jsonl"))
        model = capture
        Executors.newSingleThreadScheduledExecutor { work ->
                Thread(work, "oxywatt-diagnostic-report").apply { isDaemon = true }
            }
            .scheduleWithFixedDelay({ capture.flush() }, 0, 1, TimeUnit.SECONDS)
        return capture
    }

    @Synchronized
    fun storage(): LiveStorageSnapshot =
        (run?.snapshot() ?: LiveStorageSnapshot()).copy(restartBlocked = restartBlocked)

    @Synchronized
    fun curve(): LiveCurveSnapshot =
        run?.let { live ->
            val snapshot = live.curveSnapshot()
            if (live.finished) snapshot.copy(canCalculate = false) else snapshot
        } ?: LiveCurveSnapshot()

    @Synchronized fun curveTiming(): CurveTimingSnapshot? = run?.timingSnapshot()

    @Synchronized
    fun calculateCurve() {
        run?.requestCurve()
    }

    @Synchronized
    fun lastRide(): LastRideSnapshot =
        run?.let { live ->
            when {
                live.snapshot().status == LiveStorageStatus.FATAL ->
                    live.lastRideSnapshot().let { snapshot ->
                        snapshot.copy(
                            curve = snapshot.curve.copy(canCalculate = false),
                            notice = LiveCurveReason.STORAGE_BLOCKED,
                        )
                    }
                live.finished -> LastRideSnapshot()
                else -> live.lastRideSnapshot()
            }
        } ?: LastRideSnapshot()

    @Synchronized
    fun calculateLastRide(identity: LastRideTarget) {
        run?.takeUnless { it.finished }?.requestLastRide(identity)
    }

    @Synchronized
    fun sessions(): LocalSessionsSnapshot =
        run?.let { live ->
            live.sessionSnapshot().let {
                if (live.finished) it.copy(unavailable = true, canChange = false) else it
            }
        } ?: LocalSessionsSnapshot()

    @Synchronized
    fun selectCurve(id: UUID) {
        run?.selectCurve(id)
    }

    @Synchronized
    fun refreshSessions() {
        run?.refreshSessions()
    }

    @Synchronized fun readyForSource(): Boolean = run == null || run!!.finished

    @Synchronized
    fun startLive(
        context: Context,
        source: (LiveDiagnosticCoordinator, DiagnosticCapture, Long, () -> Unit) -> AutoCloseable,
    ): AutoCloseable {
        if (!readyForSource()) {
            restartBlocked = true
            return AutoCloseable {}
        }
        restartBlocked = false
        return LiveRun(context.applicationContext, capture(context), source).also {
            run = it
            it.start()
        }
    }

    private class LiveRun(
        private val context: Context,
        private val capture: DiagnosticCapture,
        private val source:
            (LiveDiagnosticCoordinator, DiagnosticCapture, Long, () -> Unit) -> AutoCloseable,
    ) : AutoCloseable {
        private val wake = Object()
        @Volatile private var requestedStop = false
        @Volatile private var handle: AutoCloseable? = null
        @Volatile private var owner: LiveDiagnosticCoordinator? = null
        @Volatile private var failure: String? = null
        @Volatile private var curveController: LiveCurveController? = null
        @Volatile private var fieldController: SavedFieldController? = null

        @Volatile private var historyController: HistoryController? = null

        @Volatile private var trainingResponse: TrainingResponseController? = null

        fun trainingResponseSnapshot() = trainingResponse?.snapshot()

        fun requestTrainingResponse(group: String, session: UUID?) {
            trainingResponse?.request(group, session)
            signal()
        }

        fun historySnapshot() = historyController?.snapshot() ?: HistorySnapshot()

        fun refreshHistory(config: HistoryConfig?) {
            historyController?.refresh(config)
            signal()
        }

        fun fieldSnapshot() = fieldController?.snapshot() ?: SavedFieldSnapshot()

        fun bindField(binding: SavedFieldBinding) {
            fieldController?.bind(binding)
            signal()
        }

        fun clearField() {
            fieldController?.clear()
            signal()
        }

        fun timingSnapshot() = curveController?.timingSnapshot()

        fun curveSnapshot() = curveController?.snapshot() ?: LiveCurveSnapshot()

        fun requestCurve() {
            curveController?.request()
            signal()
        }

        fun lastRideSnapshot() = curveController?.lastRide() ?: LastRideSnapshot()

        fun requestLastRide(identity: LastRideTarget) {
            curveController?.requestLastRide(identity)
            signal()
        }

        fun sessionSnapshot() = curveController?.sessions() ?: LocalSessionsSnapshot()

        fun selectCurve(id: UUID) {
            curveController?.select(id)
            signal()
        }

        fun refreshSessions() {
            curveController?.refreshSessions()
            signal()
        }

        @Volatile
        var finished = false
            private set

        fun snapshot(): LiveStorageSnapshot =
            failure?.let { LiveStorageSnapshot(status = LiveStorageStatus.FATAL, error = it) }
                ?: owner?.snapshot()
                ?: LiveStorageSnapshot()

        private fun signal() = synchronized(wake) { wake.notifyAll() }

        fun start() {
            Thread({ execute() }, "oxywatt-live-input").apply {
                isDaemon = true
                start()
            }
        }

        private fun execute() {
            var repository: InputRepository? = null
            var analyses: AnalysisRepository? = null
            try {
                FitImportMaintenance.run(context)
                val epoch = UUID.randomUUID()
                val origin = SystemClock.elapsedRealtimeNanos()
                val metadata =
                    JSONObject()
                        .put("version", 1)
                        .put("origin", "real-karoo-diagnostic")
                        .put("appVersion", BuildConfig.VERSION_NAME)
                        .put("codeRevision", BuildConfig.CODE_REVISION)
                        .put("dirty", BuildConfig.CODE_DIRTY)
                        .put("epoch", epoch.toString())
                        .put("ordering", "karoo-diagnostic-order-v1")
                        .put("idleMetrics", "omit-while-received-idle-v1")
                        .put("retry", "karoo-diagnostic-retry-v1")
                        .put("firstRetryNanos", 1_000_000_000L)
                        .put("subsequentRetryNanos", 5_000_000_000L)
                        .put("storage", LiveDiagnosticStorage.POLICY)
                        .put("maximumBytes", LiveDiagnosticStorage.MAXIMUM_BYTES)
                        .put("silence", "karoo-diagnostic-silence-v1")
                        .put("silenceNanos", 5_000_000_000L)
                repository =
                    InputRepository(
                        context,
                        "oxywatt-live-diagnostic.db",
                        LiveDiagnosticStorage.MAXIMUM_BYTES,
                        metadata.toString(),
                        automaticCurves = true,
                    )
                val coordinator =
                    LiveDiagnosticCoordinator(
                        repository,
                        epoch,
                        { SystemClock.elapsedRealtimeNanos() - origin },
                    )
                owner = coordinator
                // Result storage failure must not prevent canonical acquisition.
                try {
                    analyses =
                        AnalysisRepository(
                            context,
                            "oxywatt-live-diagnostic.db",
                            LiveDiagnosticStorage.MAXIMUM_BYTES,
                        )
                    curveController =
                        LiveCurveController(
                            repository,
                            analyses,
                            coordinator,
                            BuildConfig.CODE_REVISION +
                                if (BuildConfig.CODE_DIRTY) "+local" else "",
                            SystemClock::elapsedRealtimeNanos,
                        )
                    fieldController =
                        SavedFieldController(
                            repository,
                            analyses,
                            SavedFieldSettings(context),
                            SystemClock::elapsedRealtimeNanos,
                        )
                    trainingResponse =
                        TrainingResponseController(repository, analyses, coordinator::canAnalyze)
                    historyController =
                        HistoryController(
                            repository,
                            analyses,
                            HistorySettings(context),
                            SystemClock::elapsedRealtimeNanos,
                        )
                } catch (_: Exception) {
                    analyses?.close()
                    analyses = null
                }
                var started = false
                while (true) {
                    if (requestedStop || coordinator.shouldStopSource) handle?.close()
                    val controller = curveController
                    if (controller == null) coordinator.pump()
                    else controller.measureWorker(CurveWork.CANONICAL) { coordinator.pump() }
                    if (!started && coordinator.ready && !requestedStop) {
                        started = true
                        handle = source(coordinator, capture, origin, ::signal)
                        if (requestedStop) handle?.close()
                    }
                    if (requestedStop && !started) coordinator.stopped()
                    if (coordinator.finished) break
                    curveController?.pump()
                    val curveState = controller?.snapshot()
                    val completedCurve = controller?.completedAutomatic ?: curveState?.saved
                    fieldController?.pump(hasFieldSubscribers(), completedCurve)
                    historyController?.pump(
                        hasHistorySubscribers(),
                        completedCurve,
                        controller?.activeAutomaticSession()
                            ?: curveState?.session?.id?.takeIf {
                                curveState.status in
                                    setOf(
                                        LiveCurveStatus.CALCULATING,
                                        LiveCurveStatus.PENDING,
                                        LiveCurveStatus.RETRYING,
                                    )
                            },
                    )
                    trainingResponse?.pump()
                    // Continue through the outer canonical/stop checks, never a Job-internal loop.
                    if (controller?.shouldWaitAfterTurn() == false) continue
                    // One reusable waiter; notifications never retain events or enqueue tasks.
                    val delay =
                        if (
                            curveController?.hasWork == true ||
                                historyController?.hasWork == true ||
                                trainingResponse?.hasWork == true
                        )
                            1L
                        else coordinator.waitMillis()
                    if (controller == null) synchronized(wake) { wake.wait(delay) }
                    else controller.waitForWorker { synchronized(wake) { wake.wait(delay) } }
                }
            } catch (error: Exception) {
                failure = error.javaClass.simpleName.take(80)
            } finally {
                curveController?.stopped()
                try {
                    handle?.close()
                } finally {
                    try {
                        try {
                            analyses?.close()
                        } finally {
                            repository?.close()
                        }
                    } finally {
                        finished = true
                    }
                }
            }
        }

        override fun close() {
            requestedStop = true
            handle?.close()
            signal()
        }
    }
}

/** Fixed operation-count pacing; canonical/stop checks still run before each analysis step. */
internal class AnalysisPacing(val maximumTurns: Int = 16) {
    init {
        require(maximumTurns == 1 || maximumTurns == 16)
    }

    val policy = if (maximumTurns == 1) "single-effect-wait-v1" else "diagnostic-analysis-pacing-v1"
    private var turns = 0

    fun shouldWait(immediateAnalysis: Boolean): Boolean {
        if (!immediateAnalysis) {
            turns = 0
            return true
        }
        turns++
        if (turns < maximumTurns) return false
        turns = 0
        return true
    }
}

/** Main-file capacity only; journal/temp overhead and retention are separate. */
internal object LiveDiagnosticStorage {
    const val POLICY = "karoo-diagnostic-storage-v3"
    const val MAXIMUM_BYTES = 512L * 1024 * 1024
}
