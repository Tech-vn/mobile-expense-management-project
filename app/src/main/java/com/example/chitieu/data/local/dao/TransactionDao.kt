package com.example.chitieu.data.local.dao

import android.database.Cursor
import com.example.chitieu.data.local.AppDatabase
import com.example.chitieu.data.local.entity.CategoryTotalRow
import com.example.chitieu.data.local.entity.TransactionEntity
import com.example.chitieu.data.local.entity.TransactionType

class TransactionDao(
    private val database: AppDatabase,
    private val userId: () -> String
) {

    private val columns = "id, title, amount, type, categoryId, categoryName, dateMillis, note"

    fun getAll(): List<TransactionEntity> =
        query("SELECT $columns FROM transactions WHERE userId = ? ORDER BY dateMillis DESC", arrayOf(userId()))

    fun getRecent(limit: Int): List<TransactionEntity> =
        query(
            "SELECT $columns FROM transactions WHERE userId = ? ORDER BY dateMillis DESC LIMIT $limit",
            arrayOf(userId())
        )

    fun getByType(type: TransactionType): List<TransactionEntity> =
        query("SELECT $columns FROM transactions WHERE userId = ? AND type = ?", arrayOf(userId(), type.name))

    fun sumByType(type: TransactionType, fromMillis: Long? = null, toMillis: Long? = null): Double {
        val sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE userId = ? AND type = ?" +
            rangeSql("dateMillis", fromMillis, toMillis)
        return database.readableDatabase.rawQuery(sql, arrayOf(userId(), type.name)).use { c ->
            if (c.moveToFirst()) c.getDouble(0) else 0.0
        }
    }

    fun getCategoryTotals(
        type: TransactionType,
        fromMillis: Long? = null,
        toMillis: Long? = null
    ): List<CategoryTotalRow> {
        val sql = "SELECT t.categoryId, " +
            "COALESCE(c.name, MAX(t.categoryName)), " +
            "COALESCE(c.iconName, 'AttachMoney'), " +
            "COALESCE(c.colorHex, '#9E9E9E'), " +
            "SUM(t.amount) AS totalAmount " +
            "FROM transactions t " +
            "LEFT JOIN categories c ON c.id = t.categoryId AND c.userId = t.userId " +
            "WHERE t.userId = ? AND t.type = ?" + rangeSql("t.dateMillis", fromMillis, toMillis) + " " +
            "GROUP BY t.categoryId " +
            "ORDER BY totalAmount DESC"
        return database.readableDatabase.rawQuery(sql, arrayOf(userId(), type.name)).use { c ->
            val result = ArrayList<CategoryTotalRow>()
            while (c.moveToNext()) {
                result.add(
                    CategoryTotalRow(
                        categoryId = c.getString(0),
                        categoryName = c.getString(1),
                        iconName = c.getString(2),
                        colorHex = c.getString(3),
                        totalAmount = c.getDouble(4)
                    )
                )
            }
            result
        }
    }

    fun insert(tx: TransactionEntity) {
        database.writableDatabase.execSQL(
            "INSERT OR IGNORE INTO transactions (userId, $columns) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(
                userId(), tx.id, tx.title, tx.amount, tx.type.name,
                tx.categoryId, tx.categoryName, tx.dateMillis, tx.note
            )
        )
        database.notifyChanged()
    }

    fun update(tx: TransactionEntity) {
        database.writableDatabase.execSQL(
            "UPDATE transactions SET title = ?, amount = ?, type = ?, categoryId = ?, " +
                "categoryName = ?, dateMillis = ?, note = ? WHERE id = ? AND userId = ?",
            arrayOf<Any?>(
                tx.title, tx.amount, tx.type.name, tx.categoryId,
                tx.categoryName, tx.dateMillis, tx.note, tx.id, userId()
            )
        )
        database.notifyChanged()
    }

    fun deleteById(id: String) {
        database.writableDatabase.execSQL(
            "DELETE FROM transactions WHERE id = ? AND userId = ?",
            arrayOf<Any?>(id, userId())
        )
        database.notifyChanged()
    }

    private fun rangeSql(column: String, fromMillis: Long?, toMillis: Long?): String =
        if (fromMillis != null && toMillis != null) " AND $column >= $fromMillis AND $column < $toMillis" else ""

    private fun query(sql: String, args: Array<String>?): List<TransactionEntity> {
        return database.readableDatabase.rawQuery(sql, args).use { c ->
            val result = ArrayList<TransactionEntity>()
            while (c.moveToNext()) result.add(c.toTransaction())
            result
        }
    }

    private fun Cursor.toTransaction() = TransactionEntity(
        id = getString(0),
        title = getString(1),
        amount = getDouble(2),
        type = TransactionType.valueOf(getString(3)),
        categoryId = getString(4),
        categoryName = getString(5),
        dateMillis = getLong(6),
        note = getString(7)
    )
}
