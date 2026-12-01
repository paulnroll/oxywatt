package com.oxywatt.diagnostic.persistence

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.time.Instant
import java.util.UUID
import org.json.JSONObject

data class AnalysisSlot(val session: UUID, val metric: String, val cohort: String) {
    init {
        require(metric.isNotBlank() && cohort.isNotBlank())
    }
}

data class AnalysisProvenance(
    val inputHash: String,
    val sourceVersion: String,
    val profileHash: String,
    val modelVersion: String,
    val preprocessingVersion: String,
    val parameterHash: String,
    val riderSettingsHash: String,
    val trendVersion: String,
    val requestedAt: Instant,
    val codeVersion: String,
    val inputRevision: Long? = null,
) {
    internal fun encode(): String {
        val fields =
            listOf(
                inputHash,
                sourceVersion,
                profileHash,
                modelVersion,
                preprocessingVersion,
                parameterHash,
                riderSettingsHash,
                trendVersion,
            )
        require(fields.all { it.isNotBlank() } && codeVersion.isNotBlank())
        return JSONObject()
            .put("codec", 1)
            .put("codeVersion", codeVersion)
            .put("fields", org.json.JSONArray(fields))
            .put("requestedAt", requestedAt.toString())
            .apply { inputRevision?.let { put("inputRevision", it) } }
            .toString()
    }
}

internal data class AutomaticCurveRequest(val session: UUID, val request: UUID, val revision: Long)

enum class AnalysisStatus {
    PENDING,
    AVAILABLE,
    UNAVAILABLE,
    FAILED,
}

data class AnalysisTerminal(
    val status: AnalysisStatus,
    val calculatedAt: Instant,
    val value: Double? = null,
    val unit: String? = null,
    val quality: String? = null,
    val reason: String? = null,
    val curve: StoredPowerCurve? = null,
) {
    init {
        require(status != AnalysisStatus.PENDING)
        if (status == AnalysisStatus.AVAILABLE)
            require(
                reason == null &&
                    ((curve != null && value == null && unit == null && quality == null) ||
                        (curve == null &&
                            value != null &&
                            value.isFinite() &&
                            !unit.isNullOrBlank() &&
                            !quality.isNullOrBlank()))
            )
        else
            require(
                curve == null &&
                    value == null &&
                    unit == null &&
                    quality == null &&
                    !reason.isNullOrBlank()
            )
    }

    internal fun encode(): String =
        JSONObject()
            .put("codec", if (curve == null) 1 else 2)
            .put("curve", curve?.let(PowerCurveCodec::encode) ?: JSONObject.NULL)
            .put("status", status.name)
            .put("at", calculatedAt.toString())
            .put("value", value?.let(java.lang.Double::toHexString) ?: JSONObject.NULL)
            .put("unit", unit ?: JSONObject.NULL)
            .put("quality", quality ?: JSONObject.NULL)
            .put("reason", reason ?: JSONObject.NULL)
            .toString()

    companion object {
        internal fun decode(text: String): AnalysisTerminal {
            val j = JSONObject(text)
            require(j.getInt("codec") in 1..2)
            if (j.getInt("codec") == 2) require(!j.isNull("curve"))
            return AnalysisTerminal(
                AnalysisStatus.valueOf(j.getString("status")),
                Instant.parse(j.getString("at")),
                if (j.isNull("value")) null else j.getString("value").toDouble(),
                if (j.isNull("unit")) null else j.getString("unit"),
                if (j.isNull("quality")) null else j.getString("quality"),
                if (j.isNull("reason")) null else j.getString("reason"),
                if (j.getInt("codec") == 2) PowerCurveCodec.decode(j.getJSONObject("curve"))
                else null,
            )
        }
    }
}

data class StoredAnalysis(
    val generation: Long,
    val slot: AnalysisSlot,
    val provenance: String,
    val terminal: AnalysisTerminal?,
) {
    val status: AnalysisStatus
        get() = terminal?.status ?: AnalysisStatus.PENDING
}

/** Blocking storage port; call from an owner worker. No estimator or trend calculation. */
class AnalysisRepository(context: Context, name: String, maximumBytes: Long? = null) :
    AutoCloseable {
    private val helper = CollectorDatabase(context, name, maximumBytes)
    internal var beforeCommit: () -> Unit = {}
    internal var afterCommit: () -> Unit = {}

    internal fun maximumBytesForTest() = helper.writableDatabase.maximumSize

    internal fun limitStorageForTest(bytes: Long) = helper.writableDatabase.setMaximumSize(bytes)

    private fun <T> transaction(action: (SQLiteDatabase) -> T): T {
        val db = helper.writableDatabase
        db.beginTransaction()
        var failure: Throwable? = null
        try {
            val result = action(db)
            beforeCommit()
            db.setTransactionSuccessful()
            return result
        } catch (error: Throwable) {
            failure = error
            throw error
        } finally {
            try {
                db.endTransaction()
                if (failure == null) afterCommit()
            } catch (cleanup: Throwable) {
                if (failure != null) failure.addSuppressed(cleanup) else throw cleanup
            }
        }
    }

    internal fun pendingAutomatic(session: UUID? = null): AutomaticCurveRequest? {
        val filter = if (session == null) "" else " AND session=?"
        return helper.readableDatabase
            .rawQuery(
                "SELECT session,request,revision FROM automatic_curves WHERE closed=0$filter ORDER BY revision,session LIMIT 1",
                session?.let { arrayOf(it.toString()) },
            )
            .use {
                if (it.moveToFirst())
                    AutomaticCurveRequest(
                        UUID.fromString(it.getString(0)),
                        UUID.fromString(it.getString(1)),
                        it.getLong(2),
                    )
                else null
            }
    }

    internal fun automaticRun(intent: AutomaticCurveRequest): StoredAnalysis? =
        helper.readableDatabase
            .rawQuery(
                "SELECT generation FROM analysis_runs WHERE request=?",
                arrayOf(intent.request.toString()),
            )
            .use { if (it.moveToFirst()) run(it.getLong(0)) else null }

    internal fun automaticFailed(session: UUID): Boolean =
        helper.readableDatabase
            .rawQuery(
                "SELECT 1 FROM automatic_curves WHERE session=? AND failure IS NOT NULL",
                arrayOf(session.toString()),
            )
            .use { it.moveToFirst() }

    internal fun closeAutomatic(intent: AutomaticCurveRequest, failure: String? = null) =
        transaction { db ->
            db.execSQL(
                "UPDATE automatic_curves SET closed=1,failure=? WHERE request=? AND closed=0",
                arrayOf(failure, intent.request.toString()),
            )
        }

    fun request(slot: AnalysisSlot, requestId: UUID, provenance: AnalysisProvenance): Long =
        transaction { db ->
            val encoded = provenance.encode()
            db.rawQuery(
                    "SELECT generation,session,metric,cohort,provenance FROM analysis_runs WHERE request=?",
                    arrayOf(requestId.toString()),
                )
                .use {
                    if (it.moveToFirst()) {
                        check(
                            it.getString(1) == slot.session.toString() &&
                                it.getString(2) == slot.metric &&
                                it.getString(3) == slot.cohort &&
                                it.getString(4) == encoded
                        ) {
                            "Conflicting analysis request retry"
                        }
                        return@transaction it.getLong(0)
                    }
                }
            if (slot == PowerCurveCalculation.realSlot(slot.session)) {
                db.execSQL(
                    "UPDATE automatic_curves SET failure=NULL WHERE session=? AND failure IS NOT NULL",
                    arrayOf(slot.session.toString()),
                )
            }
            newest(slot)?.let { invalidate(db, it.generation) }
            db.execSQL(
                "INSERT INTO analysis_runs(request,session,metric,cohort,provenance) VALUES(?,?,?,?,?)",
                arrayOf(
                    requestId.toString(),
                    slot.session.toString(),
                    slot.metric,
                    slot.cohort,
                    encoded,
                ),
            )
            val generation =
                db.rawQuery("SELECT last_insert_rowid()", null).use {
                    it.moveToFirst()
                    it.getLong(0)
                }
            db.execSQL(
                "INSERT OR REPLACE INTO analysis_slots(session,metric,cohort,newest) VALUES(?,?,?,?)",
                arrayOf<Any>(slot.session.toString(), slot.metric, slot.cohort, generation),
            )
            generation
        }

    fun complete(generation: Long, terminal: AnalysisTerminal) =
        complete(generation, terminal, null)

    internal fun complete(
        generation: Long,
        terminal: AnalysisTerminal,
        intent: AutomaticCurveRequest?,
    ) = transaction { db ->
        val old = checkNotNull(run(generation)) { "Unknown generation" }
        terminal.curve?.let {
            check(it.session.id == old.slot.session) { "Curve session does not own generation" }
            val expected =
                if (it.acquisition == null) PowerCurveCalculation.slot(it.session.id)
                else if (JSONObject(it.acquisition).getString("origin") == FitSource.ORIGIN)
                    FitSource.slot(it.session.id)
                else PowerCurveCalculation.realSlot(it.session.id)
            check(old.slot == expected) { "Curve acquisition does not own result slot" }
        }
        if (old.terminal != null) check(old.terminal == terminal) { "Conflicting terminal retry" }
        else {
            db.execSQL(
                "UPDATE analysis_runs SET terminal=? WHERE generation=?",
                arrayOf<Any>(terminal.encode(), generation),
            )
            invalidate(db, generation)
        }
        if (intent != null) {
            check(automaticRun(intent)?.generation == generation)
            db.execSQL(
                "UPDATE automatic_curves SET closed=1 WHERE request=? AND closed=0",
                arrayOf(intent.request.toString()),
            )
        }
    }

    private fun invalidate(db: SQLiteDatabase, generation: Long) {
        db.execSQL(
            "DELETE FROM aggregate_members WHERE aggregate_id IN (SELECT aggregate_id FROM aggregate_members WHERE generation=?)",
            arrayOf(generation),
        )
    }

    fun run(generation: Long): StoredAnalysis? =
        helper.readableDatabase
            .rawQuery(
                "SELECT session,metric,cohort,provenance,terminal FROM analysis_runs WHERE generation=?",
                arrayOf(generation.toString()),
            )
            .use {
                if (!it.moveToFirst()) null
                else
                    StoredAnalysis(
                        generation,
                        AnalysisSlot(
                            UUID.fromString(it.getString(0)),
                            it.getString(1),
                            it.getString(2),
                        ),
                        it.getString(3),
                        if (it.isNull(4)) null else AnalysisTerminal.decode(it.getString(4)),
                    )
            }

    fun newest(slot: AnalysisSlot): StoredAnalysis? =
        helper.readableDatabase
            .rawQuery(
                "SELECT newest FROM analysis_slots WHERE session=? AND metric=? AND cohort=?",
                arrayOf(slot.session.toString(), slot.metric, slot.cohort),
            )
            .use { if (it.moveToFirst()) run(it.getLong(0)) else null }

    fun current(slot: AnalysisSlot): StoredAnalysis? =
        newest(slot)?.takeIf { it.status == AnalysisStatus.AVAILABLE }

    fun replaceMembership(aggregateId: String, generations: Set<Long>) = transaction { db ->
        require(aggregateId.isNotBlank() && generations.size <= 256)
        val runs = generations.map { checkNotNull(run(it)) }
        check(runs.map { it.slot }.distinct().size == runs.size)
        check(runs.map { it.slot.metric to it.slot.cohort }.distinct().size <= 1)
        runs.forEach { run ->
            check(current(run.slot)?.generation == run.generation)
            check(run.terminal?.curve == null) { "Diagnostic curves cannot enter aggregates" }
            db.rawQuery(
                    "SELECT snapshot FROM sessions WHERE id=?",
                    arrayOf(run.slot.session.toString()),
                )
                .use {
                    check(
                        it.moveToFirst() &&
                            CollectorCodec.session(JSONObject(it.getString(0))).trendEligible
                    )
                }
        }
        db.execSQL("DELETE FROM aggregate_members WHERE aggregate_id=?", arrayOf(aggregateId))
        generations.forEach {
            db.execSQL(
                "INSERT INTO aggregate_members(aggregate_id,generation) VALUES(?,?)",
                arrayOf<Any>(aggregateId, it),
            )
        }
    }

    fun membership(aggregateId: String): Set<Long> =
        helper.readableDatabase
            .rawQuery(
                "SELECT generation FROM aggregate_members WHERE aggregate_id=? ORDER BY generation",
                arrayOf(aggregateId),
            )
            .use { buildSet { while (it.moveToNext()) add(it.getLong(0)) } }

    override fun close() = helper.close()
}
