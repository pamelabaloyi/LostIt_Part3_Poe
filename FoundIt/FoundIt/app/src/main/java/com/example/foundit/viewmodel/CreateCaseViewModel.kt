// viewmodel/CreateCaseViewModel.kt
package com.example.foundit.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.foundit.data.local.AppDatabase
import com.example.foundit.data.local.CaseEntity
import com.example.foundit.data.local.SyncStatus
import com.example.foundit.models.Case
import com.example.foundit.worker.SyncWorker
import kotlinx.coroutines.launch

class CreateCaseViewModel(
    private val context: Context
) : ViewModel() {

    private val dao = AppDatabase.getInstance(context).caseDao()

    fun saveCaseOffline(
        case: Case,
        onSuccess: () -> Unit,
        onFail: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                val entity = CaseEntity(
                    id = case.id,
                    name = case.name,
                    type = case.type,
                    image = case.image,
                    address = case.address,
                    reporter = case.reporter,
                    reporterContact = case.reporterContact,
                    isClaimed = case.isClaimed,
                    claimant = case.claimant,
                    syncStatus = SyncStatus.PENDING
                )
                dao.insert(entity)

                // Auto-sync when online
                val request = OneTimeWorkRequestBuilder<SyncWorker>().build()
                WorkManager.getInstance(context).enqueue(request)

                onSuccess()
            } catch (e: Exception) {
                onFail()
            }
        }
    }
}