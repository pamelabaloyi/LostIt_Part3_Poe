package com.example.foundit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.models.Case
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OwnerHomeViewModel : ViewModel() {
    private val caseRepo = CaseRepository()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    private val _claimedCases = MutableStateFlow<List<Case>>(emptyList())
    val claimedCases: StateFlow<List<Case>> = _claimedCases

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadClaimedCases()
    }

    fun loadClaimedCases() {
        viewModelScope.launch {
            _isLoading.value = true
            val allCases = caseRepo.getAllCases()
            _claimedCases.value = allCases.filter { it.isClaimed }
            _isLoading.value = false
        }
    }
}