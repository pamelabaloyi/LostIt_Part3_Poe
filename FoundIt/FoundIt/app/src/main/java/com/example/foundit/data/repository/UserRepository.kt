package com.example.foundit.data.repositories

import com.example.foundit.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val usersRef = db.collection("users")

    suspend fun signUp(user: User) {
        val uid = auth.currentUser?.uid ?: return
        usersRef.document(uid).set(user.copy(uid = uid)).await()
    }

    suspend fun getCurrentUser(): User? {
        val uid = auth.currentUser?.uid ?: return null
        return try { usersRef.document(uid).get().await().toObject(User::class.java) } catch (e: Exception) { null }
    }

    suspend fun updateUser(updated: User) {
        val uid = auth.currentUser?.uid ?: return
        usersRef.document(uid).set(updated).await()
    }
}