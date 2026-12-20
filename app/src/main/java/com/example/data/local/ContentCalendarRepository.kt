package com.example.data.local

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
class ContentCalendarRepository(
    private val dao: ContentCalendarDao,
    private val sessionManager: SessionManager,
) {
    val entriesForCurrentUser: Flow<List<ContentCalendarEntity>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else dao.observeForUser(userId)
        }

    suspend fun addEntry(
        userId: Long,
        title: String,
        format: String,
        targetDateIso: String,
        notes: String,
        categoryId: String,
    ): Long = dao.insert(
        ContentCalendarEntity(
            ownerUserId = userId,
            title = title.trim(),
            format = format.trim().ifBlank { "Long-form" },
            status = ContentCalendarEntity.STATUS_IDEA,
            targetDateIso = targetDateIso.trim(),
            notes = notes.trim(),
            categoryId = categoryId,
        ),
    )

    suspend fun cycleStatus(id: Long, userId: Long, currentStatus: String) {
        val list = ContentCalendarEntity.orderedStatuses
        val idx = list.indexOf(currentStatus)
        val next = list[(idx + 1) % list.size]
        dao.updateStatus(id, userId, next)
    }

    suspend fun deleteEntry(id: Long, userId: Long) {
        dao.deleteById(id, userId)
    }

    suspend fun clearAllForUser(userId: Long) {
        dao.clearAllForUser(userId)
    }
}
