package com.example.chitieu.data.repository

import com.example.chitieu.data.local.entity.UserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

class UserRepository(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {

    fun currentUser(): UserEntity? = auth.currentUser?.toEntity()

    fun currentUserId(): String = auth.currentUser?.uid.orEmpty()

    fun logout() {
        auth.signOut()
    }

    suspend fun register(fullName: String, email: String, password: String): AuthResult =
        try {
            val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
                ?: return AuthResult.Error("Không thể tạo tài khoản")
            val profile = UserProfileChangeRequest.Builder()
                .setDisplayName(fullName.trim())
                .build()
            user.updateProfile(profile).await()
            AuthResult.Success(user.toEntity(fullName.trim()))
        } catch (e: FirebaseAuthUserCollisionException) {
            AuthResult.Error("Email này đã được đăng ký")
        } catch (e: FirebaseAuthWeakPasswordException) {
            AuthResult.Error("Mật khẩu quá yếu, cần tối thiểu 6 ký tự")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("Email không hợp lệ")
        } catch (e: Exception) {
            AuthResult.Error("Không thể đăng ký, hãy kiểm tra kết nối mạng")
        }

    suspend fun login(email: String, password: String): AuthResult =
        try {
            val user = auth.signInWithEmailAndPassword(email.trim(), password).await().user
                ?: return AuthResult.Error("Email hoặc mật khẩu không đúng")
            AuthResult.Success(user.toEntity())
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            AuthResult.Error("Email hoặc mật khẩu không đúng")
        } catch (e: FirebaseAuthInvalidUserException) {
            AuthResult.Error("Email hoặc mật khẩu không đúng")
        } catch (e: Exception) {
            AuthResult.Error("Không thể đăng nhập, hãy kiểm tra kết nối mạng")
        }

    suspend fun loginWithGoogle(idToken: String): AuthResult =
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val user = auth.signInWithCredential(credential).await().user
                ?: return AuthResult.Error("Không thể đăng nhập bằng Google")
            AuthResult.Success(user.toEntity())
        } catch (e: Exception) {
            AuthResult.Error("Không thể đăng nhập bằng Google, hãy kiểm tra kết nối mạng")
        }

    private fun FirebaseUser.toEntity(name: String? = null) = UserEntity(
        id = uid,
        fullName = name ?: displayName.orEmpty(),
        email = email.orEmpty(),
        passwordHash = "",
        salt = "",
        createdAtMillis = metadata?.creationTimestamp ?: System.currentTimeMillis()
    )
}
