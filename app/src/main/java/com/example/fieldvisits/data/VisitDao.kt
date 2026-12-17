package com.example.fieldvisits.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    fun observeToday(start: Long, end: Long): Flow<List<Visit>>

    @Query("SELECT * FROM visits WHERE id = :id")
    suspend fun getById(id: Long): Visit?

    @Insert
    suspend fun insert(visit: Visit): Long

    @Query("UPDATE visits SET synced = 1, syncError = NULL WHERE id = :id")
    suspend fun markSynced(id: Long)

    @Query("UPDATE visits SET syncAttempts = syncAttempts + 1, syncError = :error WHERE id = :id")
    suspend fun recordFailure(id: Long, error: String)
}
