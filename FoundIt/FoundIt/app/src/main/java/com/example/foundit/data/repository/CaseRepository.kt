package com.example.foundit.data.repositories

import com.example.foundit.models.Case
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val casesRef = db.collection("cases")

    // ---------- CREATE ----------
    suspend fun createCase(case: Case): String {
        val docRef = casesRef.add(case).await()
        return docRef.id
    }

    // ---------- READ ----------
    suspend fun getAllCases(): List<Case> = try {
        val snap = casesRef.get().await()
        snap.toObjects(Case::class.java)
    } catch (e: Exception) { emptyList() }

    suspend fun getMyCases(uid: String): List<Case> = try {
        val snap = casesRef.whereEqualTo("reporter", uid).get().await()
        snap.toObjects(Case::class.java)
    } catch (e: Exception) { emptyList() }

    /** NEW – needed by UpdateCaseViewModel */
    suspend fun getCaseById(id: String): Case? = try {
        val doc = casesRef.document(id).get().await()
        doc.toObject(Case::class.java)
    } catch (e: Exception) { null }

    // ---------- UPDATE ----------
    suspend fun updateCase(case: Case) {
        if (case.id.isNotEmpty()) {
            casesRef.document(case.id).set(case).await()
        }
    }

    // ---------- CLAIM ----------
    suspend fun claimCase(caseId: String, claimant: String) {
        casesRef.document(caseId).update(
            mapOf(
                "isClaimed" to true,
                "claimant" to claimant
            )
        ).await()
    }
}