package com.example.chitieu.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Database SQLite được tạo từ 2 file trong assets/database/:
 *  - schema.sql : cấu trúc bảng
 *  - seed.sql   : dữ liệu cứng
 */
class AppDatabase private constructor(private val appContext: Context) :
    SQLiteOpenHelper(appContext, DB_NAME, null, DB_VERSION) {

    // Tăng lên mỗi khi dữ liệu đổi, Repository lắng nghe để giao diện tự cập nhật
    private val _changes = MutableStateFlow(0)
    val changes: StateFlow<Int> = _changes

    fun notifyChanged() {
        _changes.update { it + 1 }
    }

    override fun onCreate(db: SQLiteDatabase) {
        SqlScriptRunner.runAsset(appContext, db, SCHEMA_FILE)
        SqlScriptRunner.runAsset(appContext, db, SEED_FILE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Đang phát triển: đổi cấu trúc thì tạo lại từ đầu (schema.sql có DROP TABLE IF EXISTS)
        onCreate(db)
    }

    /** Xóa giao dịch, ngân sách, danh mục rồi nạp lại seed.sql. Tài khoản đăng nhập được giữ nguyên. */
    fun resetToDefault() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM transactions")
            db.execSQL("DELETE FROM budgets")
            db.execSQL("DELETE FROM categories")
            SqlScriptRunner.runAsset(appContext, db, SEED_FILE)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        notifyChanged()
    }

    companion object {
        private const val DB_NAME = "chitieu_app.db"
        private const val DB_VERSION = 1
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
