package com.example.baliklagi.data.repository

import com.example.baliklagi.data.remote.ApiResponse
import com.example.baliklagi.data.remote.BalikLagiApiService
import com.example.baliklagi.data.remote.StoreDto
import com.example.baliklagi.data.remote.StoreRequest
import com.google.gson.Gson

class StoreRepository(private val api: BalikLagiApiService) {
    private val gson = Gson()

    suspend fun getStores(search: String? = null, mineOnly: Boolean = false): Result<List<StoreDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val mineParam = if (mineOnly) true else null
            val response = api.getStores(search = query, mine = mineParam)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat daftar toko")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun createStore(request: StoreRequest): Result<StoreDto> {
        return try {
            val response = api.createStore(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambah toko")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun updateStore(id: Long, request: StoreRequest): Result<StoreDto> {
        return try {
            val response = api.updateStore(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui toko")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteStore(id: Long): Result<String> {
        return try {
            val response = api.deleteStore(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Toko berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus toko")))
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