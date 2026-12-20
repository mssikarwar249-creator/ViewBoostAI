package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AbExperimentDao {
    @Query("SELECT * FROM ab_experiments WHERE ownerUserId = :userId ORDER BY createdAtMillis DESC")
    fun observeForUser(userId: Long): Flow<List<AbExperimentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: AbExperimentEntity): Long

    @Query("UPDATE ab_experiments SET status = :status WHERE id = :id AND ownerUserId = :userId")
    suspend fun updateStatus(id: Long, userId: Long, status: String)

    @Query("UPDATE ab_experiments SET ctrA = :ctrA, ctrB = :ctrB, status = :status WHERE id = :id AND ownerUserId = :userId")
    suspend fun updateResults(id: Long, userId: Long, ctrA: Double?, ctrB: Double?, status: String)

    @Query("DELETE FROM ab_experiments WHERE id = :id AND ownerUserId = :userId")
    suspend fun deleteById(id: Long, userId: Long)

    @Query("DELETE FROM ab_experiments WHERE ownerUserId = :userId")
    suspend fun deleteAllForUser(userId: Long)
}
