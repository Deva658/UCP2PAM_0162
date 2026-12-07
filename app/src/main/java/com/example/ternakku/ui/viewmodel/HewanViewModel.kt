package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HewanUiState(
    val allHewan: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val selectedHewan: Hewan? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null
) {
    val filteredHewan: List<Hewan>
        get() = if (searchQuery.isBlank()) {
            allHewan
        } else {
            allHewan.filter {
                it.nama.contains(searchQuery, ignoreCase = true) ||
                        it.jenis.contains(searchQuery, ignoreCase = true) ||
                        it.status.contains(searchQuery, ignoreCase = true)
            }
        }
}

class HewanViewModel(private val repository: TernakRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAllHewan()
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, allHewan = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, selectedHewan = null, errorMessage = null) }
            repository.getHewanById(id)
                .onSuccess { hewan ->
                    _uiState.update { it.copy(isLoading = false, selectedHewan = hewan) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    fun saveHewan(
        id: Int?,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.update { it.copy(errorMessage = "Nama, jenis, dan harga valid wajib diisi") }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            harga = harga,
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (id == null) {
                repository.createHewan(request)
            } else {
                repository.updateHewan(id, request)
            }

            result.onSuccess { msg ->
                _uiState.update { it.copy(isLoading = false, actionMessage = msg) }
                loadHewan()
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.deleteHewan(id)
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = msg) }
                    loadHewan()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, actionMessage = null) }
    }
}

class HewanViewModelFactory(
    private val repository: TernakRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return HewanViewModel(repository) as T
    }
}