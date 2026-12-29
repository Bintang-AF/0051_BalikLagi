package com.example.baliklagi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baliklagi.data.remote.ApiResponse
import com.example.baliklagi.data.remote.BalikLagiApiService
import com.example.baliklagi.data.remote.CreateRedemptionRequest
import com.example.baliklagi.data.remote.CreateRewardRequest
import com.example.baliklagi.data.remote.RetrofitClient
import com.example.baliklagi.data.remote.RewardDto
import com.example.baliklagi.data.remote.UpdateRewardRequest
import com.example.baliklagi.data.repository.RewardRepository
import com.google.gson.Gson
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RewardUiState(
    val rewards: List<RewardDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class RewardViewModel(
    private val repository: RewardRepository,
    private val storeId: Long,
    private val activeOnly: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(RewardUiState())
    val uiState: StateFlow<RewardUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadRewards()
    }

    fun loadRewards(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getRewards(storeId = storeId, search = query, activeOnly = activeOnly)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, rewards = list) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat katalog reward")
                    }
                }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadRewards(newQuery)
        }
    }

    fun createReward(
        title: String,
        description: String?,
        pointsRequired: Int,
        stock: Int,
        isActive: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = CreateRewardRequest(
                storeId = storeId,
                title = title.trim(),
                description = description?.trim()?.takeIf { it.isNotEmpty() },
                pointsRequired = pointsRequired,
                stock = stock,
                isActive = isActive
            )
            repository.createReward(req)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = "Reward berhasil ditambahkan")
                    }
                    onSuccess()
                    loadRewards()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal menambah reward")
                    }
                }
        }
    }

    fun updateReward(
        id: Long,
        title: String,
        description: String?,
        pointsRequired: Int,
        stock: Int,
        isActive: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = UpdateRewardRequest(
                title = title.trim(),
                description = description?.trim()?.takeIf { it.isNotEmpty() },
                pointsRequired = pointsRequired,
                stock = stock,
                isActive = isActive
            )
            repository.updateReward(id, req)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = "Reward berhasil diperbarui")
                    }
                    onSuccess()
                    loadRewards()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal memperbarui reward")
                    }
                }
        }
    }

    fun deleteReward(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            repository.deleteReward(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = msg) }
                    loadRewards()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal menghapus reward")
                    }
                }
        }
    }

    fun redeemReward(rewardId: Long, apiService: BalikLagiApiService, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            try {
                val req = CreateRedemptionRequest(rewardId)
                val response = apiService.createRedemption(req)
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = "Berhasil ditukar! Kode tiket: ${body.data.redeemCode}") }
                    onSuccess()
                    loadRewards() // Refresh to reflect deducted stock
                } else {
                    val fallback = "Gagal menukar reward"
                    val errorMsg = runCatching {
                        Gson().fromJson(response.errorBody()?.string(), ApiResponse::class.java).message ?: fallback
                    }.getOrDefault(fallback)
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, feedbackMessage = "Gagal terhubung ke server: ${e.localizedMessage}") }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}

class RewardViewModelFactory(
    private val context: Context,
    private val storeId: Long,
    private val activeOnly: Boolean
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = RewardRepository(RetrofitClient.getApiService(context))
        return RewardViewModel(repo, storeId, activeOnly) as T
    }
}