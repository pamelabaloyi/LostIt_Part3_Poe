package com.example.foundit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.models.Case
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UpdateCaseViewModel(private val caseId: String) : ViewModel() {
    private val repo = CaseRepository()

    private val _case = MutableStateFlow<Case?>(null)
    val case: StateFlow<Case?> = _case.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    fun loadCase() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = repo.getCaseById(caseId)
                _case.value = snapshot
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateCase(updated: Case) {
        viewModelScope.launch {
            _isUpdating.value = true
            try {
                repo.updateCase(updated)
            } finally {
                _isUpdating.value = false
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    class Factory(private val caseId: String) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            UpdateCaseViewModel(caseId) as T
    }
}