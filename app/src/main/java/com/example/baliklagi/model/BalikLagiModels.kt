package com.example.baliklagi.model

enum class UserRole {
    ADMIN_UMKM,
    CUSTOMER
}

enum class MemberStatus {
    ACTIVE,
    INACTIVE
}

enum class RedemptionStatus {
    PENDING,
    COMPLETED,
    REJECTED
}

// 1. Entitas Users (tanpa passwordHash karena hash hanya disimpan di server)
data class User(
    val id: Long,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: UserRole,
    val createdAt: String
)

// 2. Entitas UmkmStores
data class UmkmStore(
    val id: Long,
    val ownerId: Long,
    val name: String,
    val category: String,
    val address: String,
    val description: String? = null,
    val minSpendAmount: Int,
    val pointsPerSpend: Int,
    val createdAt: String
)

// 3. Entitas MemberCards (dompet poin terpisah per toko)
data class MemberCard(
    val id: Long,
    val customerId: Long,
    val storeId: Long,
    val memberCode: String,
    val pointsBalance: Int = 0,
    val status: MemberStatus = MemberStatus.ACTIVE,
    val notes: String? = null,
    val joinedAt: String
)

// 4. Entitas Rewards
data class Reward(
    val id: Long,
    val storeId: Long,
    val title: String,
    val description: String? = null,
    val pointsRequired: Int,
    val stock: Int = 0,
    val isActive: Boolean = true,
    val createdAt: String
)

// 5. Entitas PointTransactions
data class PointTransaction(
    val id: Long,
    val memberCardId: Long,
    val storeId: Long,
    val receiptNote: String? = null,
    val transactionAmount: Int,
    val pointsEarned: Int,
    val createdAt: String
)

// 6. Entitas RewardRedemptions
data class RewardRedemption(
    val id: Long,
    val memberCardId: Long,
    val rewardId: Long,
    val redeemCode: String,
    val pointsUsed: Int,
    val status: RedemptionStatus = RedemptionStatus.PENDING,
    val redeemedAt: String,
    val verifiedAt: String? = null
)