package com.example.foundit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.models.Case
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ViewItemViewModel(private val caseId: String) : ViewModel() {
    private val repo = CaseRepository()

    private val _case = MutableStateFlow<Case?>(null)
    val case: StateFlow<Case?> = _case

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadCase()
    }

    private fun loadCase() {
        viewModelScope.launch {
            _isLoading.value = true
            _case.value = repo.getCaseById(caseId)
            _isLoading.value = false
        }
    }

    class Factory(private val caseId: String) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ViewItemViewModel(caseId) as T
        }
    }
}