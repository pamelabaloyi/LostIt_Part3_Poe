package com.example.foundit.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.foundit.data.local.AppDatabase
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.data.local.SyncStatus
import com.example.foundit.models.Case
import com.google.firebase.auth.FirebaseAuth

class SyncWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    private val caseRepo = CaseRepository()
    private val dao = AppDatabase.getInstance(appContext).caseDao()

    override suspend fun doWork(): Result {
        val pending = dao.getPending()
        pending.forEach { entity ->
            try {
                val case = Case(
                    id = entity.id,
                    name = entity.name,
                    type = entity.type,
                    image = entity.image,
                    reporter = entity.reporter,
                    reporterContact = entity.reporterContact,
                    address = entity.address,
                    isClaimed = entity.isClaimed,
                    claimant = entity.claimant
                )
                val newId = if (entity.id.isEmpty()) caseRepo.createCase(case) else entity.id
                dao.update(entity.copy(id = newId, syncStatus = SyncStatus.SYNCED))
            } catch (e: Exception) {
                dao.update(entity.copy(syncStatus = SyncStatus.FAILED))
            }
        }
        return Result.success()
    }
}