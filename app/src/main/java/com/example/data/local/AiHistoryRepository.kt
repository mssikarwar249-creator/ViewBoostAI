package com.example.data.local

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
class AiHistoryRepository(
    private val aiHistoryDao: AiHistoryDao,
    private val sessionManager: SessionManager,
) {
    val chatMessagesForCurrentUser: Flow<List<AiHistoryEntity>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else aiHistoryDao.observeChat(userId)
        }

    val reportsForCurrentUser: Flow<List<AiHistoryEntity>> =
        sessionManager.activeUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else aiHistoryDao.observeReports(userId)
        }

    suspend fun saveChatTurn(userId: Long, isUser: Boolean, text: String, languageCode: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        aiHistoryDao.insert(
            AiHistoryEntity(
                ownerUserId = userId,
                recordType = if (isUser) AiHistoryEntity.TYPE_CHAT_USER else AiHistoryEntity.TYPE_CHAT_MODEL,
                title = clean.take(64),
                payloadJson = clean,
                languageCode = languageCode,
            ),
        )
    }

    suspend fun saveReport(
        userId: Long,
        recordType: String,
        title: String,
        payloadJson: String,
        usedVisualInput: Boolean,
        languageCode: String,
    ): Long = aiHistoryDao.insert(
        AiHistoryEntity(
            ownerUserId = userId,
            recordType = recordType,
            title = title.trim().take(120),
            payloadJson = payloadJson,
            usedVisualInput = usedVisualInput,
            languageCode = languageCode,
        ),
    )

    suspend fun deleteItem(id: Long, userId: Long) {
        aiHistoryDao.deleteById(id, userId)
    }

    suspend fun clearChat(userId: Long) {
        aiHistoryDao.clearChat(userId)
    }

    suspend fun clearAllForUser(userId: Long) {
        aiHistoryDao.clearAllForUser(userId)
    }
}
