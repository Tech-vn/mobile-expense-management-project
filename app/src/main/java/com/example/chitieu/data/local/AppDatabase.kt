package com.example.chitieu.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class AppDatabase private constructor(private val appContext: Context) :
    SQLiteOpenHelper(appContext, DB_NAME, null, DB_VERSION) {

    private val _changes = MutableStateFlow(0)
    val changes: StateFlow<Int> = _changes

    fun notifyChanged() {
        _changes.update { it + 1 }
    }

    override fun onCreate(db: SQLiteDatabase) {
        SqlScriptRunner.runAsset(appContext, db, SCHEMA_FILE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            SqlScriptRunner.runAsset(appContext, db, SCHEMA_FILE)
        }
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun seedDefaultsIfNeeded(userId: String) {
        if (userId.isEmpty()) return
        val db = writableDatabase
        val seeded = db.rawQuery("SELECT 1 FROM seeded_users WHERE userId = ?", arrayOf(userId))
            .use { it.moveToFirst() }
        if (seeded) return
        db.beginTransaction()
        try {
            SqlScriptRunner.runAsset(appContext, db, SEED_FILE, mapOf("uid" to userId))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        notifyChanged()
    }

    fun resetUserData(userId: String) {
        if (userId.isEmpty()) return
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM transactions WHERE userId = ?", arrayOf<Any>(userId))
            db.execSQL("DELETE FROM budgets WHERE userId = ?", arrayOf<Any>(userId))
            db.execSQL("DELETE FROM categories WHERE userId = ?", arrayOf<Any>(userId))
            db.execSQL("DELETE FROM seeded_users WHERE userId = ?", arrayOf<Any>(userId))
            SqlScriptRunner.runAsset(appContext, db, SEED_FILE, mapOf("uid" to userId))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        notifyChanged()
    }

    companion object {
        private const val DB_NAME = "chitieu_app.db"
        private const val DB_VERSION = 2
        private const val SCHEMA_FILE = "database/schema.sql"
        private const val SEED_FILE = "database/seed.sql"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
