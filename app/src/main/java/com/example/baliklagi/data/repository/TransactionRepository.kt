package com.example.baliklagi.data.repository

import com.example.baliklagi.data.remote.*
import com.google.gson.Gson

class TransactionRepository(private val api: BalikLagiApiService) {
    private val gson = Gson()

    suspend fun getTransactions(search: String? = null, storeId: Long? = null): Result<List<PointTransactionDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getTransactions(search = query, storeId = storeId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat transaksi")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung: ${e.localizedMessage}"))
        }
    }

    suspend fun createTransaction(request: CreateTransactionRequest): Result<TransactionMutationDataDto> {
        return try {
            val response = api.createTransaction(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal mencatat transaksi")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung: ${e.localizedMessage}"))
        }
    }

    suspend fun updateTransaction(id: Long, request: UpdateTransactionRequest): Result<TransactionMutationDataDto> {
        return try {
            val response = api.updateTransaction(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui transaksi")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteTransaction(id: Long): Result<String> {
        return try {
            val response = api.deleteTransaction(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Transaksi berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus transaksi")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung: ${e.localizedMessage}"))
        }
    }

    private fun parseError(rawJson: String?, fallback: String): String {
        if (rawJson.isNullOrBlank()) return fallback
        return runCatching {
            gson.fromJson(rawJson, ApiResponse::class.java).message ?: fallback
        }.getOrDefault(fallback)
    }
}