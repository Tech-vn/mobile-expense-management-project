package com.example.chitieu.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase

/** Đọc một file .sql trong thư mục assets rồi chạy từng câu lệnh. */
object SqlScriptRunner {

    fun runAsset(context: Context, db: SQLiteDatabase, assetPath: String) {
        val script = context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        splitStatements(script).forEach { db.execSQL(it) }
    }

    /** Bỏ các dòng chú thích bắt đầu bằng "--" rồi tách theo dấu ; */
    fun splitStatements(script: String): List<String> =
        script.lineSequence()
            .filterNot { it.trimStart().startsWith("--") }
            .joinToString("\n")
            .split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}
