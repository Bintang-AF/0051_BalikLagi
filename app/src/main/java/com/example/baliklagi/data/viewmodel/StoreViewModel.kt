package com.example.baliklagi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baliklagi.data.remote.ApiResponse
import com.example.baliklagi.data.remote.BalikLagiApiService
import com.example.baliklagi.data.remote.CreateMemberCardRequest
import com.example.baliklagi.data.remote.RetrofitClient
import com.example.baliklagi.data.remote.StoreDto
import com.example.baliklagi.data.remote.StoreRequest
import com.example.baliklagi.data.repository.StoreRepository
import com.google.gson.Gson
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreUiState(
    val stores: List<StoreDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class StoreViewModel(
    private val repository: StoreRepository,
    private val mineOnly: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoreUiState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadStores()
    }

    fun loadStores(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getStores(search = query, mineOnly = mineOnly)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, stores = list) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat data toko")
                    }
                }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400) // Debounce agar API tidak dipanggil di setiap huruf
            loadStores(newQuery)
        }
    }

    fun createStore(
        name: String,
        category: String,
        address: String,
        description: String?,
        minSpend: Int,
        pointsPerSpend: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = StoreRequest(
                name = name.trim(),
                category = category.trim(),
                address = address.trim(),
                description = description?.trim()?.takeIf { it.isNotEmpty() },
                minSpendAmount = minSpend,
                pointsPerSpend = pointsPerSpend
            )
            repository.createStore(req)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = "Toko berhasil ditambahkan")
                    }
                    onSuccess()
                    loadStores()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal menambah toko")
                    }
                }
        }
    }

    fun updateStore(
        id: Long,
        name: String,
        category: String,
        address: String,
        description: String?,
        minSpend: Int,
        pointsPerSpend: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = StoreRequest(
                name = name.trim(),
                category = category.trim(),
                address = address.trim(),
                description = description?.trim()?.takeIf { it.isNotEmpty() },
                minSpendAmount = minSpend,
                pointsPerSpend = pointsPerSpend
            )
            repository.updateStore(id, req)
                .onSuccess {
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = "Toko berhasil diperbarui")
                    }
                    onSuccess()
                    loadStores()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal memperbarui toko")
                    }
                }
        }
    }

    fun deleteStore(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            repository.deleteStore(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = msg) }
                    loadStores()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal menghapus toko")
                    }
                }
        }
    }

    fun joinMember(storeId: Long, apiService: BalikLagiApiService) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            try {
                val req = CreateMemberCardRequest(storeId = storeId)
                val response = apiService.createMemberCard(req)
                val body = response.body()
                if (response.isSuccessful && body?.data != null) {
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = "Berhasil bergabung sebagai member!") }
                } else {
                    val fallback = "Gagal mendaftar member"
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

class StoreViewModelFactory(
    private val context: Context,
    private val mineOnly: Boolean
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repo = StoreRepository(RetrofitClient.getApiService(context))
        return StoreViewModel(repo, mineOnly) as T
    }
}