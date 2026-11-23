package com.example.chitieu.data.repository

import com.example.chitieu.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Đặt lại dữ liệu mẫu (chạy lại seed.sql). */
class DataRepository(
    private val database: AppDatabase,
    private val scope: CoroutineScope
) {
    fun resetToDefaultData() {
        scope.launch { database.resetToDefault() }
    }
}
