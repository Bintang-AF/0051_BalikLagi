package com.example.baliklagi.data.repository

import com.example.baliklagi.data.local.TokenManager
import com.example.baliklagi.data.remote.ApiResponse
import com.example.baliklagi.data.remote.BalikLagiApiService
import com.example.baliklagi.data.remote.LoginDataDto
import com.example.baliklagi.data.remote.LoginRequest
import com.example.baliklagi.data.remote.RefreshTokenRequest
import com.example.baliklagi.data.remote.RegisterRequest
import com.example.baliklagi.data.remote.UserDto
import com.google.gson.Gson

class AuthRepository(
    private val api: BalikLagiApiService,
    private val tokenManager: TokenManager
) {
    private val gson = Gson()

    suspend fun login(identifier: String, password: String): Result<LoginDataDto> {
        return try {
            val response = api.login(LoginRequest(identifier, password))
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                val data = body.data
                tokenManager.saveSession(
                    accessToken = data.accessToken,
                    refreshToken = data.refreshToken,
                    userId = data.user.id,
                    fullName = data.user.fullName,
                    email = data.user.email,
                    phoneNumber = data.user.phoneNumber,
                    role = data.user.role
                )
                Result.success(data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Login gagal")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun register(
        fullName: String,
        phone: String,
        email: String,
        password: String,
        role: String
    ): Result<UserDto> {
        return try {
            val response = api.register(
                RegisterRequest(
                    fullName = fullName,
                    email = email,
                    phoneNumber = phone,
                    password = password,
                    role = role
                )
            )
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Registrasi gagal")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        val refresh = tokenManager.getRefreshToken()
        if (!refresh.isNullOrBlank()) {
            runCatching { api.logout(RefreshTokenRequest(refresh)) }
        }
        tokenManager.clearSession()
    }

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    fun getSavedRole(): String? = tokenManager.getRole()

    private fun parseError(rawJson: String?, fallback: String): String {
        if (rawJson.isNullOrBlank()) return fallback
        return runCatching {
            gson.fromJson(rawJson, ApiResponse::class.java).message ?: fallback
        }.getOrDefault(fallback)
    }
}