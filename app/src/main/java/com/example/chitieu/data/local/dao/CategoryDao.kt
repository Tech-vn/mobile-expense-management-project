package com.example.chitieu.data.local.dao

import android.database.Cursor
import com.example.chitieu.data.local.AppDatabase
import com.example.chitieu.data.local.entity.CategoryEntity
import com.example.chitieu.data.local.entity.TransactionType

class CategoryDao(private val database: AppDatabase) {

    fun getAll(): List<CategoryEntity> {
        val sql = "SELECT id, name, type, iconName, colorHex, isDefault FROM categories ORDER BY rowid"
        return database.readableDatabase.rawQuery(sql, null).use { c ->
            val result = ArrayList<CategoryEntity>()
            while (c.moveToNext()) result.add(c.toCategory())
            result
        }
    }

    fun insert(category: CategoryEntity) {
        database.writableDatabase.execSQL(
            "INSERT OR IGNORE INTO categories (id, name, type, iconName, colorHex, isDefault) VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(
                category.id, category.name, category.type.name,
                category.iconName, category.colorHex, if (category.isDefault) 1 else 0
            )
        )
        database.notifyChanged()
    }

    fun update(category: CategoryEntity) {
        database.writableDatabase.execSQL(
            "UPDATE categories SET name = ?, type = ?, iconName = ?, colorHex = ?, isDefault = ? WHERE id = ?",
            arrayOf<Any?>(
                category.name, category.type.name, category.iconName,
                category.colorHex, if (category.isDefault) 1 else 0, category.id
            )
        )
        database.notifyChanged()
    }

    fun deleteById(id: String) {
        database.writableDatabase.execSQL("DELETE FROM categories WHERE id = ?", arrayOf<Any?>(id))
        database.notifyChanged()
    }

    private fun Cursor.toCategory() = CategoryEntity(
        id = getString(0),
        name = getString(1),
        type = TransactionType.valueOf(getString(2)),
        iconName = getString(3),
        colorHex = getString(4),
        isDefault = getInt(5) == 1
    )
}
