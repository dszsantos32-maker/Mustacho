package com.example.mustacho

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class WeightDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_ENTRIES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_WEIGHT_KG REAL NOT NULL,
                $COL_TIMESTAMP_MS INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX idx_entries_timestamp
            ON $TABLE_ENTRIES ($COL_TIMESTAMP_MS DESC)
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABLE_PROFILE (
                $COL_PROFILE_ID INTEGER PRIMARY KEY CHECK ($COL_PROFILE_ID = 1),
                $COL_HEIGHT_CM REAL NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABLE_PROFILE (
                    $COL_PROFILE_ID INTEGER PRIMARY KEY CHECK ($COL_PROFILE_ID = 1),
                    $COL_HEIGHT_CM REAL NOT NULL
                )
                """.trimIndent()
            )
        }
    }

    fun insertEntry(weightKg: Double, timestampMillis: Long = System.currentTimeMillis()): Long {
        val values = ContentValues().apply {
            put(COL_WEIGHT_KG, weightKg)
            put(COL_TIMESTAMP_MS, timestampMillis)
        }
        return writableDatabase.insert(TABLE_ENTRIES, null, values)
    }

    fun updateEntry(entry: WeightEntry): Int {
        val values = ContentValues().apply {
            put(COL_WEIGHT_KG, entry.weightKg)
            put(COL_TIMESTAMP_MS, entry.timestampMillis)
        }
        return writableDatabase.update(
            TABLE_ENTRIES,
            values,
            "$COL_ID = ?",
            arrayOf(entry.id.toString())
        )
    }

    fun deleteEntry(id: Long): Int {
        return writableDatabase.delete(
            TABLE_ENTRIES,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun getAllEntriesDesc(): List<WeightEntry> {
        val result = mutableListOf<WeightEntry>()
        readableDatabase.query(
            TABLE_ENTRIES,
            arrayOf(COL_ID, COL_WEIGHT_KG, COL_TIMESTAMP_MS),
            null,
            null,
            null,
            null,
            "$COL_TIMESTAMP_MS DESC, $COL_ID DESC"
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(COL_ID)
            val weightIdx = cursor.getColumnIndexOrThrow(COL_WEIGHT_KG)
            val timeIdx = cursor.getColumnIndexOrThrow(COL_TIMESTAMP_MS)
            while (cursor.moveToNext()) {
                result.add(
                    WeightEntry(
                        id = cursor.getLong(idIdx),
                        weightKg = cursor.getDouble(weightIdx),
                        timestampMillis = cursor.getLong(timeIdx)
                    )
                )
            }
        }
        return result
    }

    fun saveFixedHeightCm(heightCm: Double): Long {
        val values = ContentValues().apply {
            put(COL_PROFILE_ID, 1)
            put(COL_HEIGHT_CM, heightCm)
        }
        return writableDatabase.insertWithOnConflict(
            TABLE_PROFILE,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun getFixedHeightCm(): Double? {
        readableDatabase.query(
            TABLE_PROFILE,
            arrayOf(COL_HEIGHT_CM),
            "$COL_PROFILE_ID = ?",
            arrayOf("1"),
            null,
            null,
            null
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HEIGHT_CM))
            }
        }
        return null
    }

    companion object {
        private const val DATABASE_NAME = "mustacho_weight.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_ENTRIES = "weight_entries"
        private const val COL_ID = "id"
        private const val COL_WEIGHT_KG = "weight_kg"
        private const val COL_TIMESTAMP_MS = "timestamp_ms"

        private const val TABLE_PROFILE = "user_profile"
        private const val COL_PROFILE_ID = "id"
        private const val COL_HEIGHT_CM = "height_cm"
    }
}
