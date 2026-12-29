package com.example.baliklagi.data.remote

import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface BalikLagiApiService {

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginDataDto>>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<ApiResponse<Unit>>

    @GET("auth/me")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    // Dipakai secara sinkron oleh TokenAuthenticator saat respons HTTP 401
    @POST("auth/refresh-token")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<ApiResponse<RefreshDataDto>>
}