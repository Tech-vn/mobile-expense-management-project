package com.example.chitieu.di

import android.content.Context
import com.example.chitieu.smartentry.CategoryModelStore
import com.example.chitieu.smartentry.SmartEntryParser
import com.example.chitieu.data.local.AppDatabase
import com.example.chitieu.data.local.dao.BudgetDao
import com.example.chitieu.data.local.dao.CategoryDao
import com.example.chitieu.data.local.dao.TransactionDao
import com.example.chitieu.data.repository.BudgetRepository
import com.example.chitieu.data.repository.CategoryRepository
import com.example.chitieu.data.repository.DataRepository
import com.example.chitieu.data.repository.TransactionRepository
import com.example.chitieu.data.repository.UserRepository
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher

/** Nơi duy nhất tạo Database, DAO và các Repository (khởi tạo thủ công, không dùng Hilt). */
object AppModule {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    // Một luồng duy nhất cho mọi thao tác ghi => các lệnh ghi chạy đúng thứ tự gọi
    private val ioScope = CoroutineScope(
        SupervisorJob() + Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    )

    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(requireNotNull(appContext) { "Chưa gọi AppModule.init() trong ChiTieuApp" })
    }

    val userRepository: UserRepository by lazy { UserRepository() }

    private val currentUserId: () -> String = { userRepository.currentUserId() }

    val categoryRepository: CategoryRepository by lazy {
        CategoryRepository(database, CategoryDao(database, currentUserId), BudgetDao(database, currentUserId), ioScope)
    }

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(database, TransactionDao(database, currentUserId), ioScope)
    }

    val budgetRepository: BudgetRepository by lazy {
        BudgetRepository(
            database,
            BudgetDao(database, currentUserId),
            CategoryDao(database, currentUserId),
            TransactionDao(database, currentUserId),
            ioScope
        )
    }

    val dataRepository: DataRepository by lazy { DataRepository(database, currentUserId, ioScope) }

    val categoryModel: CategoryModelStore by lazy {
        CategoryModelStore(requireNotNull(appContext) { "Chưa gọi AppModule.init() trong ChiTieuApp" }, ioScope)
    }

    val smartEntryParser: SmartEntryParser by lazy { SmartEntryParser(categoryModel.classifier) }
}
