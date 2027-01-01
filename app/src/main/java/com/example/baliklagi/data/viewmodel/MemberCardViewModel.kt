package com.example.baliklagi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baliklagi.data.remote.CreateMemberCardRequest
import com.example.baliklagi.data.remote.MemberCardDto
import com.example.baliklagi.data.remote.RetrofitClient
import com.example.baliklagi.data.remote.StoreDto
import com.example.baliklagi.data.remote.UpdateMemberCardRequest
import com.example.baliklagi.data.repository.MemberCardRepository
import com.example.baliklagi.data.repository.StoreRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MemberCardUiState(
    val cards: List<MemberCardDto> = emptyList(),
    val ownedStores: List<StoreDto> = emptyList(), // Untuk dropdown di Admin
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class MemberCardViewModel(
    private val memberCardRepo: MemberCardRepository,
    private val storeRepo: StoreRepository,
    private val isAdmin: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemberCardUiState())
    val uiState: StateFlow<MemberCardUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCards()
        if (isAdmin) {
            loadOwnedStores()
        }
    }

    fun loadCards(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            memberCardRepo.getMemberCards(search = query)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, cards = list) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat kartu member")
                    }
                }
        }
    }
    
    private fun loadOwnedStores() {
        viewModelScope.launch {
            storeRepo.getStores(mineOnly = true)
                .onSuccess { stores ->
                    _uiState.update { it.copy(ownedStores = stores) }
                }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadCards(newQuery)
        }
    }

    fun createMemberCard(storeId: Long, phone: String?, notes: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = CreateMemberCardRequest(
                storeId = storeId,
                phoneNumber = phone?.trim()?.takeIf { it.isNotEmpty() },
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            memberCardRepo.createMemberCard(req)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = "Member berhasil ditambahkan") }
                    onSuccess()
                    loadCards()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal menambah member") }
                }
        }
    }

    fun updateMemberCard(id: Long, status: String, notes: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = UpdateMemberCardRequest(
                status = status,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            memberCardRepo.updateMemberCard(id, req)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = "Status member diperbarui") }
                    onSuccess()
                    loadCards()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal memperbarui member") }
                }
        }
    }

    fun deleteMemberCard(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            memberCardRepo.deleteMemberCard(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = msg) }
                    loadCards()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal menghapus kartu member") }
                }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}

class MemberCardViewModelFactory(
    private val context: Context,
    private val isAdmin: Boolean
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val api = RetrofitClient.getApiService(context)
        val memberRepo = MemberCardRepository(api)
        val storeRepo = StoreRepository(api)
        return MemberCardViewModel(memberRepo, storeRepo, isAdmin) as T
    }
}
