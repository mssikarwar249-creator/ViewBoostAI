package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentCalendarDao {
    @Query(
        """
        SELECT * FROM content_calendar
        WHERE ownerUserId = :userId
        ORDER BY targetDateIso ASC, createdAtMillis DESC
        """,
    )
    fun observeForUser(userId: Long): Flow<List<ContentCalendarEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ContentCalendarEntity): Long

    @Query("UPDATE content_calendar SET status = :status WHERE id = :id AND ownerUserId = :userId")
    suspend fun updateStatus(id: Long, userId: Long, status: String)

    @Query("DELETE FROM content_calendar WHERE id = :id AND ownerUserId = :userId")
    suspend fun deleteById(id: Long, userId: Long)

    @Query("DELETE FROM content_calendar WHERE ownerUserId = :userId")
    suspend fun clearAllForUser(userId: Long)
}
