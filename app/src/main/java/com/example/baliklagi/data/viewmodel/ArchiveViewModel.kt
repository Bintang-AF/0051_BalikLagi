package com.example.baliklagi.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baliklagi.data.local.LocalArchiveItem
import com.example.baliklagi.data.local.LocalArchiveManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArchiveUiState(
    val files: List<LocalArchiveItem> = emptyList(),
    val isLoading: Boolean = false,
    val fileContent: String? = null,
    val feedbackMessage: String? = null
)

class ArchiveViewModel(
    private val archiveManager: LocalArchiveManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArchiveUiState())
    val uiState: StateFlow<ArchiveUiState> = _uiState.asStateFlow()

    init {
        loadFiles()
    }

    fun loadFiles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            archiveManager.listArchiveFiles()
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, files = list) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, feedbackMessage = err.message ?: "Gagal memuat arsip file lokal")
                    }
                }
        }
    }

    fun openFile(fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            archiveManager.readArchiveFile(fileName)
                .onSuccess { content ->
                    _uiState.update { it.copy(isLoading = false, fileContent = content) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, feedbackMessage = err.message ?: "Gagal membaca isi file")
                    }
                }
        }
    }

    fun closeFile() {
        _uiState.update { it.copy(fileContent = null) }
    }

    fun deleteFile(fileName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            archiveManager.deleteArchiveFile(fileName)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, feedbackMessage = "File berhasil dihapus") }
                    closeFile()
                    loadFiles()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, feedbackMessage = err.message ?: "Gagal menghapus file")
                    }
                }
        }
    }

    fun saveFile(fileName: String, content: String) {
        viewModelScope.launch {
            archiveManager.saveTextFile(fileName, content)
                .onSuccess {
                    _uiState.update { it.copy(feedbackMessage = "Tersimpan ke arsip lokal: $fileName") }
                    loadFiles()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(feedbackMessage = "Gagal menyimpan file: ${err.message}") }
                }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }
}

class ArchiveViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ArchiveViewModel(LocalArchiveManager(context)) as T
    }
}
