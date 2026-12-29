package com.example.baliklagi.data.remote

import com.google.gson.annotations.SerializedName

data class RedemptionDto(
    val id: Long,
    @SerializedName("member_card_id") val memberCardId: Long,
    @SerializedName("reward_id") val rewardId: Long,
    @SerializedName("redeem_code") val redeemCode: String,
    @SerializedName("points_used") val pointsUsed: Int,
    val status: String,
    @SerializedName("redeemed_at") val redeemedAt: String?,
    @SerializedName("verified_at") val verifiedAt: String?,
    val reward: RewardDto? = null,
    val memberCard: MemberCardDto? = null
)

data class CreateRedemptionRequest(
    @SerializedName("reward_id") val rewardId: Long
)

data class UpdateRedemptionStatusRequest(
    val status: String
)
