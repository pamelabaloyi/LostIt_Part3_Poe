package com.example.foundit.models

import com.google.firebase.firestore.GeoPoint

data class Case(
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val image: String = "",          // file name in Firebase Storage
    val reporter: String = "",
    val reporterContact: String = "",
    val address: String = "",
    val location: GeoPoint? = null,
    val isClaimed: Boolean = false,
    val claimant: String = ""        // Added to track claimant
)