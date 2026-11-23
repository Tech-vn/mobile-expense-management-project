package com.example.chitieu.data.local.entity

data class UserEntity(
    val id: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val createdAtMillis: Long
)
