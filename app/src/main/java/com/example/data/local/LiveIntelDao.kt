package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LiveIntelDao {
    @Query(
        """
        SELECT * FROM live_intel_items
        WHERE ownerUserId = :userId
        ORDER BY COALESCE(publishedAtMillis, 0) DESC, fetchedAtMillis DESC
        """,
    )
    fun observeItems(userId: Long): Flow<List<LiveIntelItemEntity>>

    @Query("DELETE FROM live_intel_items WHERE ownerUserId = :userId AND regionCode = :regionCode AND categoryId = :categoryId")
    suspend fun clearScope(userId: Long, regionCode: String, categoryId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<LiveIntelItemEntity>)

    @Query("DELETE FROM live_intel_items WHERE ownerUserId = :userId")
    suspend fun clearAllItemsForUser(userId: Long)

    @Query("SELECT * FROM tracked_feeds WHERE ownerUserId = :userId ORDER BY createdAtMillis DESC")
    fun observeTrackedFeeds(userId: Long): Flow<List<TrackedFeedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrackedFeed(feed: TrackedFeedEntity): Long

    @Query("DELETE FROM tracked_feeds WHERE id = :id AND ownerUserId = :userId")
    suspend fun deleteTrackedFeed(id: Long, userId: Long)

    @Query("DELETE FROM tracked_feeds WHERE ownerUserId = :userId")
    suspend fun clearTrackedFeedsForUser(userId: Long)
}
