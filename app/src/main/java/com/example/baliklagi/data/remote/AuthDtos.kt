package com.example.baliklagi.data.remote

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val status: String,
    val message: String? = null,
    val count: Int? = null,
    val data: T? = null
)

data class RegisterRequest(
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("phone_number") val phoneNumber: String,
    val password: String,
    val role: String
)

data class LoginRequest(
    val identifier: String,
    val password: String
)

data class RefreshTokenRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class UserDto(
    val id: Long,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    @SerializedName("phone_number") val phoneNumber: String,
    val role: String,
    @SerializedName("created_at") val createdAt: String? = null
)

data class LoginDataDto(
    val user: UserDto,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

data class RefreshDataDto(
    @SerializedName("access_token") val accessToken: String
)