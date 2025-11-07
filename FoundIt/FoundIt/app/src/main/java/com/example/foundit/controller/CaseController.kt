package com.example.foundit.controller

import android.content.Context
import android.net.Uri
import com.example.foundit.data.repositories.CaseRepository
import com.example.foundit.models.Case
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.*

class CaseController(private val repo: CaseRepository) {
    private val storage = FirebaseStorage.getInstance()

    suspend fun create(case: Case) = repo.createCase(case)

    suspend fun claim(caseId: String, claimantId: String) {
        repo.claimCase(caseId, claimantId)
    }

    suspend fun uploadImage(uri: Uri, context: Context): String {
        val fileName = "${UUID.randomUUID()}.jpg"
        val ref = storage.reference.child("images/$fileName")
        ref.putFile(uri).await()
        return fileName
    }
}