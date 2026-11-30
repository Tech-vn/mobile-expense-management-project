package com.example.chitieu.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.chitieu.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

object GoogleSignInHelper {

    suspend fun getIdToken(context: Context): Result<String> {
        return try {
            val option = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(context.getString(R.string.default_web_client_id))
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()
            val credential = CredentialManager.create(context)
                .getCredential(context, request)
                .credential

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                Result.success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                Result.failure(Exception("Không nhận được tài khoản Google"))
            }
        } catch (e: GetCredentialCancellationException) {
            Result.failure(Exception("Bạn đã hủy đăng nhập Google"))
        } catch (e: NoCredentialException) {
            Result.failure(Exception("Máy chưa có tài khoản Google, hãy thêm tài khoản trong Cài đặt"))
        } catch (e: GetCredentialException) {
            Result.failure(Exception("Không thể đăng nhập Google, hãy thử lại"))
        }
    }
}
