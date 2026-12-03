package com.example.chitieu.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase

object SqlScriptRunner {

    fun runAsset(
        context: Context,
        db: SQLiteDatabase,
        assetPath: String,
        params: Map<String, String> = emptyMap()
    ) {
        var script = context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
        params.forEach { (key, value) -> script = script.replace("{{$key}}", value.replace("'", "''")) }
        splitStatements(script).forEach { db.execSQL(it) }
    }

    fun splitStatements(script: String): List<String> =
        script.lineSequence()
            .filterNot { it.trimStart().startsWith("--") }
            .joinToString("\n")
            .split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}
