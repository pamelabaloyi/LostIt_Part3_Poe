package com.example.foundit.data.repositories

import com.example.foundit.models.Claims
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ClaimsRepository {
    private val db = FirebaseFirestore.getInstance()
    private val claimsRef = db.collection("claims")

    suspend fun createClaim(claim: Claims) {
        val doc = claimsRef.document()
        claimsRef.document(doc.id).set(claim.copy(id = doc.id)).await()
    }

    suspend fun getClaimsForCase(caseId: String): List<Claims> {
        return try {
            val snap = claimsRef.whereEqualTo("caseId", caseId).get().await()
            snap.toObjects(Claims::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun deleteClaim(claimId: String) {
        claimsRef.document(claimId).delete().await()
    }

    suspend fun deleteAllClaimsForCase(caseId: String) {
        val claims = getClaimsForCase(caseId)
        claims.forEach { deleteClaim(it.id) }
    }
}