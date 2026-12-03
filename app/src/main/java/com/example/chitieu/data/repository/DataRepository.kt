package com.example.chitieu.data.repository

import com.example.chitieu.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class DataRepository(
    private val database: AppDatabase,
    private val userId: () -> String,
    private val scope: CoroutineScope
) {
    fun ensureUserData(uid: String) {
        scope.launch { database.seedDefaultsIfNeeded(uid) }
    }

    fun resetToDefaultData() {
        val uid = userId()
        if (uid.isEmpty()) return
        scope.launch { database.resetUserData(uid) }
    }
}
