package com.example.baliklagi.data.remote

import com.google.gson.annotations.SerializedName

data class PointTransactionDto(
    val id: Long,
    @SerializedName("member_card_id") val memberCardId: Long,
    @SerializedName("store_id") val storeId: Long,
    @SerializedName("receipt_note") val receiptNote: String?,
    @SerializedName("transaction_amount") val transactionAmount: Int,
    @SerializedName("points_earned") val pointsEarned: Int,
    @SerializedName("created_at") val createdAt: String?,
    val store: StoreMiniDto? = null,
    val memberCard: MemberCardDto? = null
)

data class TransactionMutationDataDto(
    val transaction: PointTransactionDto,
    @SerializedName("new_points_balance") val newPointsBalance: Int
)

data class CreateTransactionRequest(
    @SerializedName("member_card_id") val memberCardId: Long,
    @SerializedName("transaction_amount") val transactionAmount: Int,
    @SerializedName("receipt_note") val receiptNote: String? = null
)

data class UpdateTransactionRequest(
    @SerializedName("transaction_amount") val transactionAmount: Int,
    @SerializedName("receipt_note") val receiptNote: String? = null
)
