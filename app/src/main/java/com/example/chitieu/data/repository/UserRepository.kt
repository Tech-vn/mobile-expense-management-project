package com.example.chitieu.data.repository

import android.util.Patterns
import com.example.chitieu.data.local.dao.UserDao
import com.example.chitieu.data.local.entity.UserEntity
import com.example.chitieu.util.PasswordHasher
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepository(private val dao: UserDao) {

    suspend fun register(fullName: String, email: String, password: String): AuthResult =
        withContext(Dispatchers.IO) {
            val normalizedEmail = email.trim().lowercase()
            if (!Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches()) {
                return@withContext AuthResult.Error("Email không hợp lệ")
            }
            if (dao.findByEmail(normalizedEmail) != null) {
                return@withContext AuthResult.Error("Email này đã được đăng ký")
            }
            val salt = PasswordHasher.newSalt()
            val user = UserEntity(
                id = "user_" + UUID.randomUUID().toString().take(8),
                fullName = fullName.trim(),
                email = normalizedEmail,
                passwordHash = PasswordHasher.hash(password, salt),
                salt = salt,
                createdAtMillis = System.currentTimeMillis()
            )
            dao.insert(user)
            AuthResult.Success(user)
        }

    suspend fun login(email: String, password: String): AuthResult =
        withContext(Dispatchers.IO) {
            val user = dao.findByEmail(email.trim().lowercase())
            if (user == null || user.passwordHash != PasswordHasher.hash(password, user.salt)) {
                AuthResult.Error("Email hoặc mật khẩu không đúng")
            } else {
                AuthResult.Success(user)
            }
        }
}
