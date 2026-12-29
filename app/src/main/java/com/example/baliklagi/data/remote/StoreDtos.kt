package com.example.baliklagi.data.remote

import com.google.gson.annotations.SerializedName

data class OwnerSummaryDto(
    val id: Long,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("phone_number") val phoneNumber: String? = null
)

data class StoreDto(
    val id: Long,
    @SerializedName("owner_id") val ownerId: Long,
    val name: String,
    val category: String,
    val address: String,
    val description: String? = null,
    @SerializedName("min_spend_amount") val minSpendAmount: Int,
    @SerializedName("points_per_spend") val pointsPerSpend: Int,
    @SerializedName("created_at") val createdAt: String? = null,
    val owner: OwnerSummaryDto? = null
)

data class StoreRequest(
    val name: String,
    val category: String,
    val address: String,
    val description: String? = null,
    @SerializedName("min_spend_amount") val minSpendAmount: Int,
    @SerializedName("points_per_spend") val pointsPerSpend: Int
)