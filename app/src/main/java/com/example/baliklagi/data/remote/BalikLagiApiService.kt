package com.example.baliklagi.data.remote

import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface BalikLagiApiService {

    // --- AUTH ---
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginDataDto>>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<ApiResponse<Unit>>

    @GET("auth/me")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    @POST("auth/refresh-token")
    fun refreshTokenSync(@Body request: RefreshTokenRequest): Call<ApiResponse<RefreshDataDto>>

    // --- 1. STORES (CRUDS) ---
    @GET("stores")
    suspend fun getStores(
        @Query("search") search: String? = null,
        @Query("mine") mine: Boolean? = null
    ): Response<ApiResponse<List<StoreDto>>>

    @GET("stores/{id}")
    suspend fun getStoreById(@Path("id") id: Long): Response<ApiResponse<StoreDto>>

    @POST("stores")
    suspend fun createStore(@Body request: StoreRequest): Response<ApiResponse<StoreDto>>

    @PUT("stores/{id}")
    suspend fun updateStore(
        @Path("id") id: Long,
        @Body request: StoreRequest
    ): Response<ApiResponse<StoreDto>>

    @DELETE("stores/{id}")
    suspend fun deleteStore(@Path("id") id: Long): Response<ApiResponse<Unit>>

    // --- 2. REWARDS (CRUDS) ---
    @GET("rewards")
    suspend fun getRewards(
        @Query("store_id") storeId: Long? = null,
        @Query("search") search: String? = null,
        @Query("is_active") isActive: Boolean? = null
    ): Response<ApiResponse<List<RewardDto>>>

    @GET("rewards/{id}")
    suspend fun getRewardById(@Path("id") id: Long): Response<ApiResponse<RewardDto>>

    @POST("rewards")
    suspend fun createReward(@Body request: CreateRewardRequest): Response<ApiResponse<RewardDto>>

    @PUT("rewards/{id}")
    suspend fun updateReward(
        @Path("id") id: Long,
        @Body request: UpdateRewardRequest
    ): Response<ApiResponse<RewardDto>>

    @DELETE("rewards/{id}")
    suspend fun deleteReward(@Path("id") id: Long): Response<ApiResponse<Unit>>

    // --- 3. MEMBER CARDS (CRUDS) ---
    @GET("member-cards")
    suspend fun getMemberCards(
        @Query("search") search: String? = null,
        @Query("store_id") storeId: Long? = null
    ): Response<ApiResponse<List<MemberCardDto>>>

    @GET("member-cards/{id}")
    suspend fun getMemberCardById(@Path("id") id: Long): Response<ApiResponse<MemberCardDto>>

    @POST("member-cards")
    suspend fun createMemberCard(@Body request: CreateMemberCardRequest): Response<ApiResponse<MemberCardDto>>

    @PUT("member-cards/{id}")
    suspend fun updateMemberCard(
        @Path("id") id: Long,
        @Body request: UpdateMemberCardRequest
    ): Response<ApiResponse<MemberCardDto>>

    @DELETE("member-cards/{id}")
    suspend fun deleteMemberCard(@Path("id") id: Long): Response<ApiResponse<Unit>>

    // --- 4. TRANSACTIONS (CRUDS) ---
    @GET("transactions")
    suspend fun getTransactions(
        @Query("search") search: String? = null,
        @Query("store_id") storeId: Long? = null
    ): Response<ApiResponse<List<PointTransactionDto>>>

    @GET("transactions/{id}")
    suspend fun getTransactionById(@Path("id") id: Long): Response<ApiResponse<PointTransactionDto>>

    @POST("transactions")
    suspend fun createTransaction(@Body request: CreateTransactionRequest): Response<ApiResponse<TransactionMutationDataDto>>

    @PUT("transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Long,
        @Body request: UpdateTransactionRequest
    ): Response<ApiResponse<TransactionMutationDataDto>>

    @DELETE("transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Long): Response<ApiResponse<Unit>>

    // --- 5. REDEMPTIONS (CRUDS) ---
    @GET("redemptions")
    suspend fun getRedemptions(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<RedemptionDto>>>

    @GET("redemptions/{id}")
    suspend fun getRedemptionById(@Path("id") id: Long): Response<ApiResponse<RedemptionDto>>

    @POST("redemptions")
    suspend fun createRedemption(@Body request: CreateRedemptionRequest): Response<ApiResponse<RedemptionDto>>

    @PUT("redemptions/{id}")
    suspend fun updateRedemptionStatus(
        @Path("id") id: Long,
        @Body request: UpdateRedemptionStatusRequest
    ): Response<ApiResponse<RedemptionDto>>

    @DELETE("redemptions/{id}")
    suspend fun deleteRedemption(@Path("id") id: Long): Response<ApiResponse<Unit>>
}