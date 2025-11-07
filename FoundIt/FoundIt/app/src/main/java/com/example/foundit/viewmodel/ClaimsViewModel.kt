package com.example.foundit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.foundit.data.repositories.ClaimsRepository
import com.example.foundit.models.Claims
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClaimsViewModel(private val caseId: String) : ViewModel() {
    private val repo = ClaimsRepository()

    private val _claims = MutableStateFlow<List<Claims>>(emptyList())
    val claims: StateFlow<List<Claims>> = _claims.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadClaims()
    }

    fun loadClaims() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _claims.value = repo.getClaimsForCase(caseId)
            } finally {
                _isLoading.value = false
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    class Factory(private val caseId: String) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ClaimsViewModel(caseId) as T
    }
}