package com.example.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class ChannelRepository(
    private val channelDao: ChannelDao,
    private val sessionManager: SessionManager,
) {
    val snapshotsForCurrentUser: Flow<List<ChannelSnapshotEntity>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else channelDao.observeSnapshotsForUser(userId)
        }

    suspend fun saveSnapshot(snapshot: ChannelSnapshotEntity): Long = withContext(Dispatchers.IO) {
        channelDao.insertSnapshot(snapshot)
    }

    suspend fun deleteSnapshot(snapshotId: Long, userId: Long) = withContext(Dispatchers.IO) {
        channelDao.deleteSnapshotById(snapshotId, userId)
    }

    suspend fun clearAllForUser(userId: Long) = withContext(Dispatchers.IO) {
        channelDao.deleteAllSnapshotsForUser(userId)
    }
}
