package com.example.chitieu.data.local.dao

import com.example.chitieu.data.local.AppDatabase
import com.example.chitieu.data.local.entity.UserEntity

class UserDao(private val database: AppDatabase) {

    fun findByEmail(email: String): UserEntity? {
        val sql = "SELECT id, fullName, email, passwordHash, salt, createdAtMillis FROM users WHERE email = ? LIMIT 1"
        return database.readableDatabase.rawQuery(sql, arrayOf(email)).use { c ->
            if (c.moveToFirst()) {
                UserEntity(
                    id = c.getString(0),
                    fullName = c.getString(1),
                    email = c.getString(2),
                    passwordHash = c.getString(3),
                    salt = c.getString(4),
                    createdAtMillis = c.getLong(5)
                )
            } else {
                null
            }
        }
    }

    fun insert(user: UserEntity) {
        database.writableDatabase.execSQL(
            "INSERT INTO users (id, fullName, email, passwordHash, salt, createdAtMillis) VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(user.id, user.fullName, user.email, user.passwordHash, user.salt, user.createdAtMillis)
        )
    }
}
