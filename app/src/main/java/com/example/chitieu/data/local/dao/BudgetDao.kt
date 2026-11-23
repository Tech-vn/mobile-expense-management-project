package com.example.chitieu.data.local.dao

import android.database.Cursor
import com.example.chitieu.data.local.AppDatabase
import com.example.chitieu.data.local.entity.BudgetEntity

class BudgetDao(private val database: AppDatabase) {

    private val columns = "id, categoryId, limitAmount, monthYear"

    fun getByMonth(monthYear: String): List<BudgetEntity> {
        val sql = "SELECT $columns FROM budgets WHERE monthYear = ? ORDER BY rowid"
        return database.readableDatabase.rawQuery(sql, arrayOf(monthYear)).use { c ->
            val result = ArrayList<BudgetEntity>()
            while (c.moveToNext()) result.add(c.toBudget())
            result
        }
    }

    /** categoryId = null nghĩa là ngân sách tổng của tháng. */
    fun find(categoryId: String?, monthYear: String): BudgetEntity? {
        val sql: String
        val args: Array<String>
        if (categoryId == null) {
            sql = "SELECT $columns FROM budgets WHERE categoryId IS NULL AND monthYear = ? LIMIT 1"
            args = arrayOf(monthYear)
        } else {
            sql = "SELECT $columns FROM budgets WHERE categoryId = ? AND monthYear = ? LIMIT 1"
            args = arrayOf(categoryId, monthYear)
        }
        return database.readableDatabase.rawQuery(sql, args).use { c ->
            if (c.moveToFirst()) c.toBudget() else null
        }
    }

    fun insert(budget: BudgetEntity) {
        database.writableDatabase.execSQL(
            "INSERT OR IGNORE INTO budgets ($columns) VALUES (?, ?, ?, ?)",
            arrayOf<Any?>(budget.id, budget.categoryId, budget.limitAmount, budget.monthYear)
        )
        database.notifyChanged()
    }

    fun updateLimit(id: String, limitAmount: Double) {
        database.writableDatabase.execSQL(
            "UPDATE budgets SET limitAmount = ? WHERE id = ?",
            arrayOf<Any?>(limitAmount, id)
        )
        database.notifyChanged()
    }

    fun deleteById(id: String) {
        database.writableDatabase.execSQL("DELETE FROM budgets WHERE id = ?", arrayOf<Any?>(id))
        database.notifyChanged()
    }

    fun deleteByCategoryId(categoryId: String) {
        database.writableDatabase.execSQL("DELETE FROM budgets WHERE categoryId = ?", arrayOf<Any?>(categoryId))
        database.notifyChanged()
    }

    private fun Cursor.toBudget() = BudgetEntity(
        id = getString(0),
        categoryId = if (isNull(1)) null else getString(1),
        limitAmount = getDouble(2),
        monthYear = getString(3)
    )
}
