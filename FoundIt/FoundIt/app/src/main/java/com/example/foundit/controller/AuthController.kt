// controller/AuthController.kt
package com.example.foundit.controller

import android.app.Activity
import android.widget.Toast
import com.example.foundit.data.repositories.UserRepository
import com.example.foundit.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AuthController(
    private val activity: Activity,
    private val userRepo: UserRepository,
    private val coroutineScope: CoroutineScope
) {
    private val auth = FirebaseAuth.getInstance()

    suspend fun signIn(email: String, password: String): Boolean =
        suspendCancellableCoroutine { cont ->
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { cont.resume(true) }
                .addOnFailureListener {
                    Toast.makeText(activity, "Login failed: ${it.message}", Toast.LENGTH_SHORT).show()
                    cont.resume(false)
                }
        }

    fun signUp(email: String, password: String, name: String, contact: String, type: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val uid = it.user?.uid ?: return@addOnSuccessListener
                val user = User(
                    uid = uid,
                    name = name,
                    contactNumber = contact,
                    email = email,
                    type = type
                )
                coroutineScope.launch {
                    userRepo.signUp(user)
                }
                Toast.makeText(activity, "Account created!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(activity, "Signup failed: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    fun signOut() = auth.signOut()

    // --------------------------------------------------------------
    //  ADD THIS FUNCTION INSIDE AuthController
    // --------------------------------------------------------------
    fun signInWithGoogle(idToken: String, onResult: (Boolean) -> Unit) {
        // Guard against empty token
        if (idToken.isBlank()) {
            Toast.makeText(activity, "Invalid Google token", Toast.LENGTH_SHORT).show()
            onResult(false)
            return
        }

        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { authResult ->
                val firebaseUser = authResult.user ?: run {
                    onResult(false)
                    return@addOnSuccessListener
                }

                // Build the User model – use safe defaults
                val user = User(
                    uid = firebaseUser.uid,
                    name = firebaseUser.displayName ?: "User",
                    email = firebaseUser.email ?: "",
                    contactNumber = firebaseUser.phoneNumber ?: "",
                    type = "owner"          // you can make this configurable if needed
                )

                // Persist to your repository on the provided coroutine scope
                coroutineScope.launch {
                    userRepo.signUp(user)
                    onResult(true)
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(activity, "Google Sign-In failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                onResult(false)
            }
    }
}