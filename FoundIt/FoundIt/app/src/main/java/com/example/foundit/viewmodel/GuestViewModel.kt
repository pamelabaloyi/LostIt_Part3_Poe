package com.example.foundit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.models.Case
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GuestViewModel : ViewModel() {
    private val caseRepo = CaseRepository()

    private val _cases = MutableStateFlow<List<Case>>(emptyList())
    val cases: StateFlow<List<Case>> = _cases

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadAllCases()
    }

    fun loadAllCases() {
        viewModelScope.launch {
            _isLoading.value = true
            _cases.value = caseRepo.getAllCases()
            _isLoading.value = false
        }
    }
}