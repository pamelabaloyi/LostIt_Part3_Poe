package com.example.foundit.models

data class Claims(
    val id: String = "",
    val caseId: String = "",
    val userId: String = "",         // Added: claimant's UID
    val description: String = "",
    val contactNumber: String = "",
    val address: String = ""
)