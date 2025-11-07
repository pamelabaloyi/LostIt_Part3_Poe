package com.example.foundit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.foundit.data.repositories.ClaimsRepository
import com.example.foundit.models.Claims
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OwnerClaimsViewModel(private val caseId: String) : ViewModel() {
    private val claimsRepo = ClaimsRepository()

    private val _claims = MutableStateFlow<List<Claims>>(emptyList())
    val claims: StateFlow<List<Claims>> = _claims

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadClaims()
    }

    fun loadClaims() {
        viewModelScope.launch {
            _isLoading.value = true
            _claims.value = claimsRepo.getClaimsForCase(caseId)
            _isLoading.value = false
        }
    }

    class Factory(private val caseId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OwnerClaimsViewModel(caseId) as T
        }
    }
}