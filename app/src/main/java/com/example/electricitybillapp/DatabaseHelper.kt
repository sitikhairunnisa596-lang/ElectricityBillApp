package com.example.electricitybillapp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "electricity.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_NAME = "electricity"
        const val COL_ID = "id"
        const val COL_MONTH = "month"
        const val COL_UNIT = "unit"
        const val COL_TOTAL = "total_cost"
        const val COL_REBATE = "rebate"
        const val COL_FINAL = "final_cost"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_MONTH TEXT,
                $COL_UNIT REAL,
                $COL_TOTAL REAL,
                $COL_REBATE REAL,
                $COL_FINAL REAL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertData(
        month: String,
        unit: Double,
        total: Double,
        rebate: Double,
        finalCost: Double
    ): Boolean {

        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_MONTH, month)
            put(COL_UNIT, unit)
            put(COL_TOTAL, total)
            put(COL_REBATE, rebate)
            put(COL_FINAL, finalCost)
        }

        val result = db.insert(TABLE_NAME, null, values)
        return result != -1L
    }

    fun getAllData(): Cursor {
        val db = readableDatabase
        return db.rawQuery(
            "SELECT * FROM $TABLE_NAME ORDER BY $COL_ID DESC",
            null
        )
    }
}