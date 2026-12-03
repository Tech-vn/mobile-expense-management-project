package com.example.chitieu.data.repository

import com.example.chitieu.data.local.AppDatabase
import com.example.chitieu.data.local.dao.TransactionDao
import com.example.chitieu.data.local.entity.CategoryTotal
import com.example.chitieu.data.local.entity.HomeSummary
import com.example.chitieu.data.local.entity.TransactionEntity
import com.example.chitieu.data.local.entity.TransactionType
import com.example.chitieu.di.AppModule
import com.example.chitieu.util.DateUtils
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TransactionRepository(
    private val database: AppDatabase,
    private val dao: TransactionDao,
    private val scope: CoroutineScope
) {
    val transactions: Flow<List<TransactionEntity>> =
        database.changes.map { dao.getAll() }.flowOn(Dispatchers.IO)

    suspend fun getTransactionList(): List<TransactionEntity> =
        withContext(Dispatchers.IO) { dao.getAll() }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        categoryId: String,
        categoryName: String,
        dateMillis: Long,
        note: String
    ) {
        val newTx = TransactionEntity(
            id = "tx_" + UUID.randomUUID().toString().take(8),
            title = title,
            amount = amount,
            type = type,
            categoryId = categoryId,
            categoryName = categoryName,
            dateMillis = dateMillis,
            note = note
        )
        scope.launch { dao.insert(newTx) }
    }

    fun updateTransaction(updated: TransactionEntity) {
        scope.launch { dao.update(updated) }
    }

    fun deleteTransaction(id: String) {
        scope.launch { dao.deleteById(id) }
    }

    fun getHomeSummary(): Flow<HomeSummary> {
        return database.changes.map {
            val income = dao.sumByType(TransactionType.INCOME)
            val expense = dao.sumByType(TransactionType.EXPENSE)
            HomeSummary(
                totalBalance = income - expense,
                totalIncome = income,
                totalExpense = expense,
                recentTransactions = dao.getRecent(5)
            )
        }.flowOn(Dispatchers.IO)
    }

    fun getMonthSummary(): Flow<HomeSummary> {
        return database.changes.map {
            val (from, to) = DateUtils.currentMonthRange()
            val income = dao.sumByType(TransactionType.INCOME, from, to)
            val expense = dao.sumByType(TransactionType.EXPENSE, from, to)
            HomeSummary(
                totalBalance = income - expense,
                totalIncome = income,
                totalExpense = expense,
                recentTransactions = emptyList()
            )
        }.flowOn(Dispatchers.IO)
    }

    fun getCategoryTotals(type: TransactionType, monthOnly: Boolean = false): Flow<List<CategoryTotal>> {
        return database.changes.map {
            val rows = if (monthOnly) {
                val (from, to) = DateUtils.currentMonthRange()
                dao.getCategoryTotals(type, from, to)
            } else {
                dao.getCategoryTotals(type)
            }
            val totalSum = rows.sumOf { it.totalAmount }
            if (totalSum == 0.0) {
                emptyList<CategoryTotal>()
            } else {
                rows.map { row ->
                    CategoryTotal(
                        categoryId = row.categoryId,
                        categoryName = row.categoryName,
                        iconName = row.iconName,
                        colorHex = row.colorHex,
                        totalAmount = row.totalAmount,
                        percentage = (row.totalAmount / totalSum * 100).toFloat()
                    )
                }
            }
        }.flowOn(Dispatchers.IO)
    }

    companion object {
        fun getInstance(): TransactionRepository = AppModule.transactionRepository
    }
}
