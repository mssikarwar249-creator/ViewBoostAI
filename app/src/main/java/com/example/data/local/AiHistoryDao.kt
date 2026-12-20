package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AiHistoryDao {
    @Query(
        """
        SELECT * FROM ai_history
        WHERE ownerUserId = :userId AND recordType IN ('chat_user', 'chat_model')
        ORDER BY createdAtMillis ASC, id ASC
        """,
    )
    fun observeChat(userId: Long): Flow<List<AiHistoryEntity>>

    @Query(
        """
        SELECT * FROM ai_history
        WHERE ownerUserId = :userId AND recordType IN ('video_doctor', 'growth_strategy')
        ORDER BY createdAtMillis DESC, id DESC
        """,
    )
    fun observeReports(userId: Long): Flow<List<AiHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AiHistoryEntity): Long

    @Query("DELETE FROM ai_history WHERE id = :id AND ownerUserId = :userId")
    suspend fun deleteById(id: Long, userId: Long)

    @Query("DELETE FROM ai_history WHERE ownerUserId = :userId AND recordType IN ('chat_user', 'chat_model')")
    suspend fun clearChat(userId: Long)

    @Query("DELETE FROM ai_history WHERE ownerUserId = :userId")
    suspend fun clearAllForUser(userId: Long)
}
