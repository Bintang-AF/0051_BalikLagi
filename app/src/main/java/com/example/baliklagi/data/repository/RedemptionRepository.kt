package com.example.baliklagi.data.repository

import com.example.baliklagi.data.remote.*
import com.google.gson.Gson

class RedemptionRepository(private val api: BalikLagiApiService) {
    private val gson = Gson()

    suspend fun getRedemptions(search: String? = null, status: String? = null): Result<List<RedemptionDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val statusQuery = status?.takeIf { it != "ALL" }
            val response = api.getRedemptions(search = query, status = statusQuery)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat daftar penukaran reward")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun createRedemption(request: CreateRedemptionRequest): Result<RedemptionDto> {
        return try {
            val response = api.createRedemption(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menukar reward")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun updateRedemptionStatus(id: Long, request: UpdateRedemptionStatusRequest): Result<RedemptionDto> {
        return try {
            val response = api.updateRedemptionStatus(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui status penukaran")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteRedemption(id: Long): Result<String> {
        return try {
            val response = api.deleteRedemption(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Tiket penukaran berhasil dibatalkan")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal membatalkan tiket")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    private fun parseError(rawJson: String?, fallback: String): String {
        if (rawJson.isNullOrBlank()) return fallback
        return runCatching {
            gson.fromJson(rawJson, ApiResponse::class.java).message ?: fallback
        }.getOrDefault(fallback)
    }
}