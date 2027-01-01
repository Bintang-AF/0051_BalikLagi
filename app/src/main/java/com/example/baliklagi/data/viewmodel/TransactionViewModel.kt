package com.example.baliklagi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baliklagi.data.remote.*
import com.example.baliklagi.data.repository.MemberCardRepository
import com.example.baliklagi.data.repository.TransactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransactionUiState(
    val transactions: List<PointTransactionDto> = emptyList(),
    val members: List<MemberCardDto> = emptyList(), // For dropdown selection
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

class TransactionViewModel(
    private val transactionRepo: TransactionRepository,
    private val memberCardRepo: MemberCardRepository,
    private val isAdmin: Boolean
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()
    private var searchJob: Job? = null

    init {
        loadTransactions()
        if (isAdmin) {
            loadMembers()
        }
    }

    fun loadTransactions(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            transactionRepo.getTransactions(search = query)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, transactions = list) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal memuat transaksi")
                    }
                }
        }
    }

    private fun loadMembers() {
        viewModelScope.launch {
            memberCardRepo.getMemberCards() // Admin get all members from their stores
                .onSuccess { list ->
                    _uiState.update { it.copy(members = list.filter { it.status == "ACTIVE" }) }
                }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadTransactions(newQuery)
        }
    }

    fun createTransaction(memberCardId: Long, amount: Int, note: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = CreateTransactionRequest(memberCardId, amount, note?.trim()?.takeIf { it.isNotEmpty() })
            transactionRepo.createTransaction(req)
                .onSuccess { mutation ->
                    _uiState.update { 
                        it.copy(
                            isSubmitting = false, 
                            feedbackMessage = "Transaksi sukses! Mendapat ${mutation.transaction.pointsEarned} Poin. Saldo: ${mutation.newPointsBalance}"
                        ) 
                    }
                    onSuccess()
                    loadTransactions()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal mencatat transaksi") }
                }
        }
    }

    fun updateTransaction(id: Long, amount: Int, note: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            val req = UpdateTransactionRequest(amount, note?.trim()?.takeIf { it.isNotEmpty() })
            transactionRepo.updateTransaction(id, req)
                .onSuccess { mutation ->
                    _uiState.update { 
                        it.copy(
                            isSubmitting = false, 
                            feedbackMessage = "Transaksi diperbarui. Poin disesuaikan. Saldo terbaru: ${mutation.newPointsBalance}"
                        ) 
                    }
                    onSuccess()
                    loadTransactions()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal memperbarui transaksi") }
                }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            transactionRepo.deleteTransaction(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = msg) }
                    loadTransactions()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = err.message ?: "Gagal menghapus transaksi") }
                }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}

class TransactionViewModelFactory(
    private val context: Context,
    private val isAdmin: Boolean
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val api = RetrofitClient.getApiService(context)
        val transactionRepo = TransactionRepository(api)
        val memberRepo = MemberCardRepository(api)
        return TransactionViewModel(transactionRepo, memberRepo, isAdmin) as T
    }
}