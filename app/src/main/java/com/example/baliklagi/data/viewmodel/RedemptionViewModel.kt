package com.example.baliklagi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baliklagi.data.remote.RedemptionDto
import com.example.baliklagi.data.remote.RetrofitClient
import com.example.baliklagi.data.remote.UpdateRedemptionStatusRequest
import com.example.baliklagi.data.repository.RedemptionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RedemptionUiState(
    val redemptions: List<RedemptionDto> = emptyList(),
    val searchQuery: String = "",
    val statusFilter: String = "ALL", // ALL, PENDING, COMPLETED, REJECTED
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class RedemptionViewModel(
    private val repository: RedemptionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RedemptionUiState())
    val uiState: StateFlow<RedemptionUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadRedemptions()
    }

    fun loadRedemptions(query: String = _uiState.value.searchQuery, status: String = _uiState.value.statusFilter) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getRedemptions(search = query, status = status)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, redemptions = list) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat data penukaran")
                    }
                }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadRedemptions(query = newQuery)
        }
    }

    fun onStatusFilterChange(newStatus: String) {
        _uiState.update { it.copy(statusFilter = newStatus) }
        loadRedemptions(status = newStatus)
    }

    fun updateStatus(id: Long, status: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            repository.updateRedemptionStatus(id, UpdateRedemptionStatusRequest(status))
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = "Status tiket berhasil diubah menjadi $status") }
                    loadRedemptions()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal memperbarui status") }
                }
        }
    }

    fun deleteRedemption(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            repository.deleteRedemption(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = msg) }
                    loadRedemptions()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal membatalkan tiket") }
                }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}

class RedemptionViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = RedemptionRepository(RetrofitClient.getApiService(context))
        return RedemptionViewModel(repo) as T
    }
}