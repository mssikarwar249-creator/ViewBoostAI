package com.example.data.local

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
class LiveIntelRepository(
    private val liveIntelDao: LiveIntelDao,
    private val sessionManager: SessionManager,
) {
    val itemsForCurrentUser: Flow<List<LiveIntelItemEntity>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else liveIntelDao.observeItems(userId)
        }

    val trackedFeedsForCurrentUser: Flow<List<TrackedFeedEntity>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else liveIntelDao.observeTrackedFeeds(userId)
        }

    suspend fun replaceScopeItems(
        userId: Long,
        regionCode: String,
        categoryId: String,
        items: List<LiveIntelItemEntity>,
    ) {
        liveIntelDao.clearScope(userId, regionCode, categoryId)
        if (items.isNotEmpty()) {
            liveIntelDao.insertItems(items)
        }
    }

    suspend fun addTrackedFeed(userId: Long, label: String, feedUrl: String): Long =
        liveIntelDao.insertTrackedFeed(
            TrackedFeedEntity(
                ownerUserId = userId,
                label = label.trim().ifBlank { "Public Feed" },
                feedUrl = feedUrl.trim(),
            ),
        )

    suspend fun deleteTrackedFeed(id: Long, userId: Long) {
        liveIntelDao.deleteTrackedFeed(id, userId)
    }

    suspend fun clearAllForUser(userId: Long) {
        liveIntelDao.clearAllItemsForUser(userId)
        liveIntelDao.clearTrackedFeedsForUser(userId)
    }
}
