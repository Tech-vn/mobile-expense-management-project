package com.example.chitieu.data.local.dao

import android.database.Cursor
import com.example.chitieu.data.local.AppDatabase
import com.example.chitieu.data.local.entity.BudgetEntity

class BudgetDao(
    private val database: AppDatabase,
    private val userId: () -> String
) {

    private val columns = "id, categoryId, limitAmount, monthYear"

    fun getByMonth(monthYear: String): List<BudgetEntity> {
        val sql = "SELECT $columns FROM budgets WHERE userId = ? AND monthYear = ? ORDER BY rowid"
        return database.readableDatabase.rawQuery(sql, arrayOf(userId(), monthYear)).use { c ->
            val result = ArrayList<BudgetEntity>()
            while (c.moveToNext()) result.add(c.toBudget())
            result
        }
    }

    fun find(categoryId: String?, monthYear: String): BudgetEntity? {
        val sql: String
        val args: Array<String>
        if (categoryId == null) {
            sql = "SELECT $columns FROM budgets WHERE userId = ? AND categoryId IS NULL AND monthYear = ? LIMIT 1"
            args = arrayOf(userId(), monthYear)
        } else {
            sql = "SELECT $columns FROM budgets WHERE userId = ? AND categoryId = ? AND monthYear = ? LIMIT 1"
            args = arrayOf(userId(), categoryId, monthYear)
        }
        return database.readableDatabase.rawQuery(sql, args).use { c ->
            if (c.moveToFirst()) c.toBudget() else null
        }
    }

    fun insert(budget: BudgetEntity) {
        database.writableDatabase.execSQL(
            "INSERT OR IGNORE INTO budgets (userId, $columns) VALUES (?, ?, ?, ?, ?)",
            arrayOf<Any?>(userId(), budget.id, budget.categoryId, budget.limitAmount, budget.monthYear)
        )
        database.notifyChanged()
    }

    fun updateLimit(id: String, limitAmount: Double) {
        database.writableDatabase.execSQL(
            "UPDATE budgets SET limitAmount = ? WHERE id = ? AND userId = ?",
            arrayOf<Any?>(limitAmount, id, userId())
        )
        database.notifyChanged()
    }

    fun deleteById(id: String) {
        database.writableDatabase.execSQL(
            "DELETE FROM budgets WHERE id = ? AND userId = ?",
            arrayOf<Any?>(id, userId())
        )
        database.notifyChanged()
    }

    fun deleteByCategoryId(categoryId: String) {
        database.writableDatabase.execSQL(
            "DELETE FROM budgets WHERE categoryId = ? AND userId = ?",
            arrayOf<Any?>(categoryId, userId())
        )
        database.notifyChanged()
    }

    private fun Cursor.toBudget() = BudgetEntity(
        id = getString(0),
        categoryId = if (isNull(1)) null else getString(1),
        limitAmount = getDouble(2),
        monthYear = getString(3)
    )
}
