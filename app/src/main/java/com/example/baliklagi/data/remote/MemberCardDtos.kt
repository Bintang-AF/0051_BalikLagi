package com.example.baliklagi.data.remote

import com.google.gson.annotations.SerializedName

data class MemberCustomerDto(
    val id: Long,
    @SerializedName("full_name") val fullName: String,
    val email: String? = null,
    @SerializedName("phone_number") val phoneNumber: String? = null
)

data class MemberCardDto(
    val id: Long,
    @SerializedName("customer_id") val customerId: Long,
    @SerializedName("store_id") val storeId: Long,
    @SerializedName("member_code") val memberCode: String,
    @SerializedName("points_balance") val pointsBalance: Int,
    val status: String,
    val notes: String?,
    @SerializedName("joined_at") val joinedAt: String?,
    val customer: MemberCustomerDto? = null,
    val store: StoreMiniDto? = null
)

data class CreateMemberCardRequest(
    @SerializedName("store_id") val storeId: Long,
    @SerializedName("phone_number") val phoneNumber: String? = null,
    val notes: String? = null
)

data class UpdateMemberCardRequest(
    val status: String,
    val notes: String? = null
)
