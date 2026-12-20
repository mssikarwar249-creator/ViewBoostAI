package com.example.ui.state

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiGrowthService
import com.example.data.local.AiHistoryEntity
import com.example.data.local.AiHistoryRepository
import com.example.data.local.ChannelSnapshotEntity
import com.example.domain.AiJsonParser
import com.example.domain.GrowthStrategyPlan
import com.example.domain.VideoAuditReport
import com.example.model.AppLanguage
import com.example.model.Phase1Catalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "AiStudioViewModel"
private const val MAX_THUMBNAIL_EDGE_PX = 1024

sealed interface AiChatUiState {
    data object Idle : AiChatUiState
    data object Loading : AiChatUiState
    data class Streaming(val partialText: String) : AiChatUiState
    data class Error(val message: String) : AiChatUiState
}

sealed interface VideoDoctorUiState {
    data object Idle : VideoDoctorUiState
    data object Loading : VideoDoctorUiState
    data class Success(val report: VideoAuditReport) : VideoDoctorUiState
    data class Error(val message: String) : VideoDoctorUiState
}

sealed interface GrowthStrategyUiState {
    data object Idle : GrowthStrategyUiState
    data object Loading : GrowthStrategyUiState
    data class Success(val plan: GrowthStrategyPlan) : GrowthStrategyUiState
    data class Error(val message: String) : GrowthStrategyUiState
}

enum class AiStudioSubTab {
    CHAT,
    VIDEO_DOCTOR,
    STRATEGY,
    SAVED,
}

data class AiStudioUiState(
    val activeSubTab: AiStudioSubTab = AiStudioSubTab.CHAT,
    val chatMessages: List<AiHistoryEntity> = emptyList(),
    val savedReports: List<AiHistoryEntity> = emptyList(),
    val chatState: AiChatUiState = AiChatUiState.Idle,
    val videoDoctorState: VideoDoctorUiState = VideoDoctorUiState.Idle,
    val strategyState: GrowthStrategyUiState = GrowthStrategyUiState.Idle,
    val selectedThumbnail: Bitmap? = null,
    val toastMessage: String? = null,
    val pendingStrategyTopic: String? = null,
)

private data class AiTransientState(
    val activeSubTab: AiStudioSubTab = AiStudioSubTab.CHAT,
    val chatState: AiChatUiState = AiChatUiState.Idle,
    val videoDoctorState: VideoDoctorUiState = VideoDoctorUiState.Idle,
    val strategyState: GrowthStrategyUiState = GrowthStrategyUiState.Idle,
    val selectedThumbnail: Bitmap? = null,
    val toastMessage: String? = null,
    val pendingStrategyTopic: String? = null,
)

class AiStudioViewModel(
    private val aiHistoryRepository: AiHistoryRepository,
    private val geminiService: GeminiGrowthService = GeminiGrowthService(),
) : ViewModel() {

    private val transientState = MutableStateFlow(AiTransientState())

    val uiState: StateFlow<AiStudioUiState> = combine(
        aiHistoryRepository.chatMessagesForCurrentUser,
        aiHistoryRepository.reportsForCurrentUser,
        transientState,
    ) { chat, reports, transient ->
        AiStudioUiState(
            activeSubTab = transient.activeSubTab,
            chatMessages = chat,
            savedReports = reports,
            chatState = transient.chatState,
            videoDoctorState = transient.videoDoctorState,
            strategyState = transient.strategyState,
            selectedThumbnail = transient.selectedThumbnail,
            toastMessage = transient.toastMessage,
            pendingStrategyTopic = transient.pendingStrategyTopic,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AiStudioUiState(),
    )

    fun selectSubTab(tab: AiStudioSubTab) {
        transientState.update { it.copy(activeSubTab = tab) }
    }

    fun openStrategyWithTopic(headline: String) {
        transientState.update {
            it.copy(
                activeSubTab = AiStudioSubTab.STRATEGY,
                pendingStrategyTopic = headline.trim(),
            )
        }
    }

    fun consumePendingStrategyTopic() {
        transientState.update { it.copy(pendingStrategyTopic = null) }
    }

    fun consumeToast() {
        transientState.update { it.copy(toastMessage = null) }
    }

    fun clearThumbnail() {
        transientState.update { it.copy(selectedThumbnail = null) }
    }

    fun attachThumbnailFromUri(context: Context, uri: Uri, errorText: String) {
        viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) { decodeScaledBitmap(context, uri) }
                if (bitmap != null) {
                    transientState.update { it.copy(selectedThumbnail = bitmap) }
                } else {
                    transientState.update { it.copy(toastMessage = errorText) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to decode thumbnail image", e)
                transientState.update { it.copy(toastMessage = errorText) }
            }
        }
    }

    private fun buildChannelContext(snapshot: ChannelSnapshotEntity?, categoryId: String, language: AppLanguage): String {
        val catName = Phase1Catalog.findCategoryName(categoryId, language == AppLanguage.HINDI)
        if (snapshot == null) {
            return "Category: $catName. No channel metrics snapshot saved yet."
        }
        val sourceLabel = if (snapshot.dataSource == ChannelSnapshotEntity.SOURCE_YOUTUBE_API) {
            "Official YouTube API"
        } else {
            "Manual YouTube Studio Input"
        }
        return buildString {
            append("Channel: ${snapshot.channelName} (${snapshot.channelHandle}), Category: $catName, Source: $sourceLabel. ")
            append("Subscribers: ${snapshot.subscribers}, Total Views: ${snapshot.totalViews}, Total Videos: ${snapshot.totalVideos}. ")
            append("Last 28d -> Views: ${snapshot.views28d}, Watch Hours: ${snapshot.watchHours28d}, ")
            append("Avg Duration: ${snapshot.avgViewDurationSec}s, Likes: ${snapshot.likes28d}, Comments: ${snapshot.comments28d}, Uploads: ${snapshot.uploads28d}. ")
            if (snapshot.impressions28d > 0L || snapshot.ctrPercent > 0.0) {
                append("Impressions: ${snapshot.impressions28d}, CTR: ${snapshot.ctrPercent}%. ")
            } else {
                append("Impressions/CTR: not available. ")
            }
            append("Health Score (rule-based estimate): ${snapshot.healthScore}/100.")
        }
    }

    fun sendChatMessage(
        userId: Long,
        message: String,
        categoryId: String,
        snapshot: ChannelSnapshotEntity?,
        language: AppLanguage,
        timeoutErrorText: String,
    ) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        if (transientState.value.chatState is AiChatUiState.Loading ||
            transientState.value.chatState is AiChatUiState.Streaming
        ) {
            return
        }

        val previousTurns = uiState.value.chatMessages.map {
            (it.recordType == AiHistoryEntity.TYPE_CHAT_USER) to it.payloadJson
        }
        val contextBlock = buildChannelContext(snapshot, categoryId, language)

        viewModelScope.launch {
            transientState.update { it.copy(chatState = AiChatUiState.Loading) }
            try {
                aiHistoryRepository.saveChatTurn(userId, isUser = true, text = clean, languageCode = language.code)
                val fullReply = geminiService.streamChatReply(
                    historyTurns = previousTurns,
                    userMessage = clean,
                    contextBlock = contextBlock,
                    languageCode = language.code,
                    onPartialText = { partial ->
                        transientState.update { it.copy(chatState = AiChatUiState.Streaming(partial)) }
                    },
                )
                if (fullReply.isNotBlank()) {
                    aiHistoryRepository.saveChatTurn(userId, isUser = false, text = fullReply, languageCode = language.code)
                    transientState.update { it.copy(chatState = AiChatUiState.Idle) }
                } else {
                    transientState.update {
                        it.copy(chatState = AiChatUiState.Error("Gemini returned an empty reply. Please try again."))
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out after fallback", e)
                transientState.update { it.copy(chatState = AiChatUiState.Error(timeoutErrorText)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat streaming failed", e)
                transientState.update {
                    it.copy(chatState = AiChatUiState.Error(e.localizedMessage ?: "AI request failed."))
                }
            }
        }
    }

    fun analyzeVideoDraft(
        userId: Long,
        title: String,
        description: String,
        scriptOrTranscript: String,
        tags: String,
        categoryId: String,
        language: AppLanguage,
        timeoutErrorText: String,
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val thumbnail = transientState.value.selectedThumbnail
        val hasThumbnail = thumbnail != null
        val catName = Phase1Catalog.findCategoryName(categoryId, language == AppLanguage.HINDI)

        viewModelScope.launch {
            transientState.update { it.copy(videoDoctorState = VideoDoctorUiState.Loading) }
            try {
                val rawJson = geminiService.generateVideoAuditJson(
                    title = cleanTitle,
                    description = description,
                    scriptOrTranscript = scriptOrTranscript,
                    tags = tags,
                    thumbnailBitmap = thumbnail,
                    categoryName = catName,
                    languageCode = language.code,
                )
                if (rawJson.isBlank()) {
                    transientState.update {
                        it.copy(videoDoctorState = VideoDoctorUiState.Error("Model returned empty JSON."))
                    }
                    return@launch
                }
                val report = AiJsonParser.parseVideoAudit(rawJson, usedThumbnailImage = hasThumbnail)
                aiHistoryRepository.saveReport(
                    userId = userId,
                    recordType = AiHistoryEntity.TYPE_VIDEO_DOCTOR,
                    title = cleanTitle,
                    payloadJson = rawJson,
                    usedVisualInput = hasThumbnail,
                    languageCode = language.code,
                )
                transientState.update { it.copy(videoDoctorState = VideoDoctorUiState.Success(report)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Video Doctor timed out", e)
                transientState.update { it.copy(videoDoctorState = VideoDoctorUiState.Error(timeoutErrorText)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Video Doctor failed", e)
                transientState.update {
                    it.copy(videoDoctorState = VideoDoctorUiState.Error(e.localizedMessage ?: "Video Doctor failed."))
                }
            }
        }
    }

    fun generateGrowthStrategy(
        userId: Long,
        topic: String,
        goal: String,
        targetFormat: String,
        categoryId: String,
        snapshot: ChannelSnapshotEntity?,
        language: AppLanguage,
        timeoutErrorText: String,
    ) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) return
        val catName = Phase1Catalog.findCategoryName(categoryId, language == AppLanguage.HINDI)
        val context = buildChannelContext(snapshot, categoryId, language)

        viewModelScope.launch {
            transientState.update { it.copy(strategyState = GrowthStrategyUiState.Loading) }
            try {
                val rawJson = geminiService.generateGrowthStrategyJson(
                    topic = cleanTopic,
                    goal = goal,
                    targetFormat = targetFormat,
                    categoryName = catName,
                    channelContext = context,
                    languageCode = language.code,
                )
                if (rawJson.isBlank()) {
                    transientState.update {
                        it.copy(strategyState = GrowthStrategyUiState.Error("Model returned empty JSON."))
                    }
                    return@launch
                }
                val plan = AiJsonParser.parseGrowthStrategy(rawJson, topic = cleanTopic)
                aiHistoryRepository.saveReport(
                    userId = userId,
                    recordType = AiHistoryEntity.TYPE_GROWTH_STRATEGY,
                    title = cleanTopic,
                    payloadJson = rawJson,
                    usedVisualInput = false,
                    languageCode = language.code,
                )
                transientState.update { it.copy(strategyState = GrowthStrategyUiState.Success(plan)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Growth Strategy timed out", e)
                transientState.update { it.copy(strategyState = GrowthStrategyUiState.Error(timeoutErrorText)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Growth Strategy failed", e)
                transientState.update {
                    it.copy(strategyState = GrowthStrategyUiState.Error(e.localizedMessage ?: "Strategy generation failed."))
                }
            }
        }
    }

    fun openSavedReport(item: AiHistoryEntity, parseErrorText: String) {
        try {
            when (item.recordType) {
                AiHistoryEntity.TYPE_VIDEO_DOCTOR -> {
                    val report = AiJsonParser.parseVideoAudit(item.payloadJson, item.usedVisualInput)
                    transientState.update {
                        it.copy(
                            activeSubTab = AiStudioSubTab.VIDEO_DOCTOR,
                            videoDoctorState = VideoDoctorUiState.Success(report),
                        )
                    }
                }
                AiHistoryEntity.TYPE_GROWTH_STRATEGY -> {
                    val plan = AiJsonParser.parseGrowthStrategy(item.payloadJson, item.title)
                    transientState.update {
                        it.copy(
                            activeSubTab = AiStudioSubTab.STRATEGY,
                            strategyState = GrowthStrategyUiState.Success(plan),
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse saved report ${item.id}", e)
            transientState.update { it.copy(toastMessage = parseErrorText) }
        }
    }

    fun deleteSavedItem(itemId: Long, userId: Long) {
        viewModelScope.launch {
            aiHistoryRepository.deleteItem(itemId, userId)
        }
    }

    fun clearChat(userId: Long, toastText: String) {
        viewModelScope.launch {
            aiHistoryRepository.clearChat(userId)
            transientState.update { it.copy(chatState = AiChatUiState.Idle, toastMessage = toastText) }
        }
    }

    fun clearAllAiHistory(userId: Long, toastText: String) {
        viewModelScope.launch {
            aiHistoryRepository.clearAllForUser(userId)
            transientState.update {
                it.copy(
                    chatState = AiChatUiState.Idle,
                    videoDoctorState = VideoDoctorUiState.Idle,
                    strategyState = GrowthStrategyUiState.Idle,
                    toastMessage = toastText,
                )
            }
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (bounds.outWidth / sample > MAX_THUMBNAIL_EDGE_PX ||
            bounds.outHeight / sample > MAX_THUMBNAIL_EDGE_PX
        ) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }

    companion object {
        fun factory(repository: AiHistoryRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AiStudioViewModel(repository) as T
                }
            }
    }
}
