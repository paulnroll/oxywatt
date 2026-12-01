package com.oxywatt.diagnostic.persistence

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

internal class CollectorDatabase(
    context: Context,
    name: String,
    private val maximumBytes: Long? = null,
) : SQLiteOpenHelper(context.applicationContext, name, null, 3) {
    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
        maximumBytes?.let { limit ->
            require(db.setMaximumSize(limit) == limit) { "Unexpected effective live cap" }
        }
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        maximumBytes?.let { limit ->
            val size =
                db.rawQuery("PRAGMA page_count", null).use {
                    it.moveToFirst()
                    it.getLong(0)
                } *
                    db.rawQuery("PRAGMA page_size", null).use {
                        it.moveToFirst()
                        it.getLong(0)
                    }
            require(size <= limit) { "Existing database exceeds live cap" }
            require(db.setMaximumSize(limit) == limit) { "Unexpected effective live cap" }
            db.rawQuery("SELECT document FROM batches", null).use { cursor ->
                while (cursor.moveToNext()) CollectorCodec.acquisition(
                    org.json.JSONObject(cursor.getString(0))
                )
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE batches (id TEXT PRIMARY KEY NOT NULL, digest TEXT NOT NULL, revision INTEGER NOT NULL UNIQUE, epoch TEXT NOT NULL, document TEXT NOT NULL)"
        )
        db.execSQL("CREATE TABLE sessions (id TEXT PRIMARY KEY NOT NULL, snapshot TEXT NOT NULL)")
        db.execSQL(
            "CREATE TABLE observations (position INTEGER PRIMARY KEY, epoch TEXT NOT NULL, sequence INTEGER NOT NULL, batch TEXT NOT NULL REFERENCES batches(id), session TEXT REFERENCES sessions(id), segment INTEGER, data TEXT NOT NULL, UNIQUE(epoch,sequence))"
        )
        db.execSQL("CREATE INDEX observations_session ON observations(session,position)")
        db.execSQL(
            "CREATE TABLE effects (batch TEXT NOT NULL REFERENCES batches(id), item INTEGER NOT NULL, data TEXT NOT NULL, PRIMARY KEY(batch,item))"
        )
        db.execSQL(
            "CREATE TABLE collector_state (id INTEGER PRIMARY KEY CHECK(id=1), revision INTEGER NOT NULL, checkpoint TEXT NOT NULL)"
        )
        createResults(db)
        createAutomaticCurves(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(oldVersion in 1..2 && newVersion == 3) { "Unsupported collector database migration" }
        if (oldVersion == 1) createResults(db)
        createAutomaticCurves(db)
    }

    private fun createAutomaticCurves(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE automatic_curves (session TEXT PRIMARY KEY NOT NULL REFERENCES sessions(id), request TEXT NOT NULL UNIQUE, revision INTEGER NOT NULL REFERENCES batches(revision), closed INTEGER NOT NULL DEFAULT 0, failure TEXT)"
        )
        db.execSQL(
            "CREATE INDEX automatic_curves_pending ON automatic_curves(revision,session) WHERE closed=0"
        )
    }

    private fun createResults(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE analysis_runs (generation INTEGER PRIMARY KEY AUTOINCREMENT, request TEXT NOT NULL UNIQUE, session TEXT NOT NULL REFERENCES sessions(id), metric TEXT NOT NULL, cohort TEXT NOT NULL, provenance TEXT NOT NULL, terminal TEXT)"
        )
        db.execSQL(
            "CREATE TABLE analysis_slots (session TEXT NOT NULL REFERENCES sessions(id), metric TEXT NOT NULL, cohort TEXT NOT NULL, newest INTEGER NOT NULL REFERENCES analysis_runs(generation), PRIMARY KEY(session,metric,cohort))"
        )
        db.execSQL(
            "CREATE TABLE aggregate_members (aggregate_id TEXT NOT NULL, generation INTEGER NOT NULL REFERENCES analysis_runs(generation), PRIMARY KEY(aggregate_id,generation))"
        )
    }
}
