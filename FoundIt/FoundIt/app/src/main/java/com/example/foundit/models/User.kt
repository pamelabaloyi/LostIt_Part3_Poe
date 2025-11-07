package com.example.foundit.models

data class User(
    val uid: String = "",
    val name: String = "",
    val contactNumber: String = "",
    val email: String = "",
    val type: String = ""           // "reporter" | "owner"
)