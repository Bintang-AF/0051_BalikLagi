package com.example.baliklagi.data.remote

import com.google.gson.annotations.SerializedName

data class StoreMiniDto(
    val id: Long,
    val name: String,
    val category: String? = null
)

data class RewardDto(
    val id: Long,
    @SerializedName("store_id") val storeId: Long,
    val title: String,
    val description: String? = null,
    @SerializedName("points_required") val pointsRequired: Int,
    val stock: Int,
    @SerializedName("is_active") val isActive: Boolean = true,
    @SerializedName("created_at") val createdAt: String? = null,
    val store: StoreMiniDto? = null
)

data class CreateRewardRequest(
    @SerializedName("store_id") val storeId: Long,
    val title: String,
    val description: String? = null,
    @SerializedName("points_required") val pointsRequired: Int,
    val stock: Int,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class UpdateRewardRequest(
    val title: String,
    val description: String? = null,
    @SerializedName("points_required") val pointsRequired: Int,
    val stock: Int,
    @SerializedName("is_active") val isActive: Boolean
)