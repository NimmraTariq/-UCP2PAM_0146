package com.example.ucp2_ternakku.data.repository

import com.example.ucp2_ternakku.data.local.TokenManager
import com.example.ucp2_ternakku.data.remote.ApiService
import com.example.ucp2_ternakku.data.remote.model.LoginRequest
import com.example.ucp2_ternakku.data.remote.model.RegisterRequest
import com.example.ucp2_ternakku.data.remote.model.UserDto
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun getSavedToken(): String? = tokenManager.getToken()

    suspend fun login(email: String, password: String): Resource<UserDto> {
        return try {
            val response = apiService.login(LoginRequest(email = email.trim(), password = password))
            if (response.isSuccessful) {
                val body = response.body()
                val token = body?.token
                val user = body?.user
                if (token.isNullOrBlank() || user == null) {
                    Resource.Error("Respons login dari server tidak lengkap.")
                } else {
                    tokenManager.saveSession(
                        token = token,
                        userId = user.id,
                        username = user.username,
                        email = email.trim()
                    )
                    Resource.Success(data = user, message = body.message)
                }
            } else {
                ApiErrorParser.parseHttpError(response, isAuthEndpoint = true)
            }
        } catch (e: Exception) {
            ApiErrorParser.parseException(e)
        }
    }

    suspend fun register(username: String, email: String, password: String): Resource<UserDto> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val user = body?.data
                if (user == null) {
                    Resource.Error("Respons registrasi dari server tidak lengkap.")
                } else {
                    Resource.Success(data = user, message = body.message ?: "Registrasi berhasil")
                }
            } else {
                ApiErrorParser.parseHttpError(response, isAuthEndpoint = true)
            }
        } catch (e: Exception) {
            ApiErrorParser.parseException(e)
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}
