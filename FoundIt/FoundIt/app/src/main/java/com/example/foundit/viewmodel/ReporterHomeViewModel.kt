package com.example.foundit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.models.Case
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReporterHomeViewModel : ViewModel() {
    private val caseRepo = CaseRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _myCases = MutableStateFlow<List<Case>>(emptyList())
    val myCases: StateFlow<List<Case>> = _myCases.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadMyCases() {
        val uid = auth.currentUser?.uid ?: return
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val cases = caseRepo.getMyCases(uid)
                _myCases.value = cases
            } catch (e: Exception) {
                // Handle error silently or log
            } finally {
                _isLoading.value = false
            }
        }
    }
}