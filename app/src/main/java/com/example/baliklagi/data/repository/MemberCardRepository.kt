package com.example.baliklagi.data.repository

import com.example.baliklagi.data.remote.ApiResponse
import com.example.baliklagi.data.remote.BalikLagiApiService
import com.example.baliklagi.data.remote.CreateMemberCardRequest
import com.example.baliklagi.data.remote.MemberCardDto
import com.example.baliklagi.data.remote.UpdateMemberCardRequest
import com.google.gson.Gson

class MemberCardRepository(private val api: BalikLagiApiService) {
    private val gson = Gson()

    suspend fun getMemberCards(
        search: String? = null,
        storeId: Long? = null
    ): Result<List<MemberCardDto>> {
        return try {
            val query = search?.trim()?.takeIf { it.isNotEmpty() }
            val response = api.getMemberCards(search = query, storeId = storeId)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memuat daftar kartu member")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun createMemberCard(request: CreateMemberCardRequest): Result<MemberCardDto> {
        return try {
            val response = api.createMemberCard(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menambah member")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun updateMemberCard(id: Long, request: UpdateMemberCardRequest): Result<MemberCardDto> {
        return try {
            val response = api.updateMemberCard(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui member")))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal terhubung ke server: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteMemberCard(id: Long): Result<String> {
        return try {
            val response = api.deleteMemberCard(id)
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Kartu member berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response.errorBody()?.string(), "Gagal menghapus kartu member")))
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
