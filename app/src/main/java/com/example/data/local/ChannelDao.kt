package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channel_snapshots WHERE ownerUserId = :userId ORDER BY createdAtMillis DESC")
    fun observeSnapshotsForUser(userId: Long): Flow<List<ChannelSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: ChannelSnapshotEntity): Long

    @Query("DELETE FROM channel_snapshots WHERE id = :snapshotId AND ownerUserId = :userId")
    suspend fun deleteSnapshotById(snapshotId: Long, userId: Long)

    @Query("DELETE FROM channel_snapshots WHERE ownerUserId = :userId")
    suspend fun deleteAllSnapshotsForUser(userId: Long)
}
