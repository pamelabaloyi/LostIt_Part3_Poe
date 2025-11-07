package com.example.foundit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey var id: String = "",
    val name: String = "",
    val type: String = "",
    val image: String = "",
    val address: String = "",
    val reporter: String = "",
    val reporterContact: String = "",
    val isClaimed: Boolean = false,
    val claimant: String = "",
    val syncStatus: SyncStatus = SyncStatus.PENDING
)

enum class SyncStatus { PENDING, SYNCED, FAILED }