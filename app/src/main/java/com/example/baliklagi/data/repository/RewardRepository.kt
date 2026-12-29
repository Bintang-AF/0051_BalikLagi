package com.example.baliklagi.data.repository

import com.example.baliklagi.data.remote.ApiResponse
import com.example.baliklagi.data.remote.BalikLagiApiService
import com.example.baliklagi.data.remote.CreateRewardRequest
import com.example.baliklagi.data.remote.RewardDto
import com.example.baliklagi.data.remote.UpdateRewardRequest
import com.google.gson.Gson

class RewardRepository(private val api: BalikLagiApiService) {
    private val gson = Gson()

    suspend fun getRewards(
        storeId: Long,
        search: String? = null,
        activeOnly: Boolean = false
    ): Result<List<RewardDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val activeParam = if (activeOnly) true else null
            val response = api.getRewards(storeId = storeId, search = query, isActive = activeParam)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat katalog reward")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun createReward(request: CreateRewardRequest): Result<RewardDto> {
        return try {
            val response = api.createReward(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambah reward")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun updateReward(id: Long, request: UpdateRewardRequest): Result<RewardDto> {
        return try {
            val response = api.updateReward(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui reward")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteReward(id: Long): Result<String> {
        return try {
            val response = api.deleteReward(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Reward berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus reward")))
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