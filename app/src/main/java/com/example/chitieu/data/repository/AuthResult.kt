package com.example.chitieu.data.repository

import com.example.chitieu.data.local.entity.UserEntity

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}
