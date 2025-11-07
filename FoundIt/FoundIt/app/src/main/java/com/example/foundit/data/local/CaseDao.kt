package com.example.foundit.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface CaseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(case: CaseEntity)

    @Query("SELECT * FROM cases WHERE syncStatus = 'PENDING'")
    suspend fun getPending(): List<CaseEntity>

    @Update
    suspend fun update(case: CaseEntity)
}