package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiStudioService
import com.example.data.local.ContentCalendarEntity
import com.example.data.local.ContentCalendarRepository
import com.example.domain.ScriptQualityReport
import com.example.domain.SeoPackResult
import com.example.domain.StudioJsonParser
import com.example.domain.ThumbnailConceptPack
import com.example.model.AppLanguage
import com.example.model.Phase1Catalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CreatorStudioVM"

enum class CreatorStudioSubTab {
    SEO,
    SCRIPT,
    THUMBNAIL,
    CALENDAR,
}

sealed interface SeoUiState {
    data object Idle : SeoUiState
    data object Loading : SeoUiState
    data class Success(val result: SeoPackResult) : SeoUiState
    data class Error(val message: String) : SeoUiState
}

sealed interface ScriptAuditUiState {
    data object Idle : ScriptAuditUiState
    data object Loading : ScriptAuditUiState
    data class Success(val report: ScriptQualityReport) : ScriptAuditUiState
    data class Error(val message: String) : ScriptAuditUiState
}

sealed interface ThumbnailStudioUiState {
    data object Idle : ThumbnailStudioUiState
    data object Loading : ThumbnailStudioUiState
    data class Success(val pack: ThumbnailConceptPack) : ThumbnailStudioUiState
    data class Error(val message: String) : ThumbnailStudioUiState
}

data class CreatorStudioUiState(
    val activeSubTab: CreatorStudioSubTab = CreatorStudioSubTab.SEO,
    val seoState: SeoUiState = SeoUiState.Idle,
    val scriptState: ScriptAuditUiState = ScriptAuditUiState.Idle,
    val thumbnailState: ThumbnailStudioUiState = ThumbnailStudioUiState.Idle,
    val calendarEntries: List<ContentCalendarEntity> = emptyList(),
    val toastMessage: String? = null,
)

private data class StudioTransientState(
    val activeSubTab: CreatorStudioSubTab = CreatorStudioSubTab.SEO,
    val seoState: SeoUiState = SeoUiState.Idle,
    val scriptState: ScriptAuditUiState = ScriptAuditUiState.Idle,
    val thumbnailState: ThumbnailStudioUiState = ThumbnailStudioUiState.Idle,
    val toastMessage: String? = null,
)

class CreatorStudioViewModel(
    private val calendarRepository: ContentCalendarRepository,
    private val geminiStudio: GeminiStudioService = GeminiStudioService(),
) : ViewModel() {

    private val transient = MutableStateFlow(StudioTransientState())

    val uiState: StateFlow<CreatorStudioUiState> = combine(
        calendarRepository.entriesForCurrentUser,
        transient,
    ) { entries, t ->
        CreatorStudioUiState(
            activeSubTab = t.activeSubTab,
            seoState = t.seoState,
            scriptState = t.scriptState,
            thumbnailState = t.thumbnailState,
            calendarEntries = entries,
            toastMessage = t.toastMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CreatorStudioUiState(),
    )

    fun selectSubTab(tab: CreatorStudioSubTab) {
        transient.update { it.copy(activeSubTab = tab) }
    }

    fun consumeToast() {
        transient.update { it.copy(toastMessage = null) }
    }

    fun generateSeoPack(
        topic: String,
        targetAudience: String,
        format: String,
        categoryId: String,
        language: AppLanguage,
        timeoutErrorText: String,
    ) {
        if (topic.trim().isEmpty()) return
        val catName = Phase1Catalog.findCategoryName(categoryId, language == AppLanguage.HINDI)
        viewModelScope.launch {
            transient.update { it.copy(seoState = SeoUiState.Loading) }
            try {
                val json = geminiStudio.generateSeoPackJson(
                    topic = topic,
                    targetAudience = targetAudience,
                    format = format,
                    categoryName = catName,
                    languageCode = language.code,
                )
                val parsed = StudioJsonParser.parseSeoPack(json, topic)
                transient.update { it.copy(seoState = SeoUiState.Success(parsed)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "SEO generation timed out", e)
                transient.update { it.copy(seoState = SeoUiState.Error(timeoutErrorText)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "SEO generation failed", e)
                transient.update { it.copy(seoState = SeoUiState.Error(e.localizedMessage ?: "SEO generation failed.")) }
            }
        }
    }

    fun analyzeScript(
        scriptText: String,
        format: String,
        categoryId: String,
        language: AppLanguage,
        timeoutErrorText: String,
    ) {
        if (scriptText.trim().isEmpty()) return
        val catName = Phase1Catalog.findCategoryName(categoryId, language == AppLanguage.HINDI)
        viewModelScope.launch {
            transient.update { it.copy(scriptState = ScriptAuditUiState.Loading) }
            try {
                val json = geminiStudio.generateScriptAuditJson(
                    scriptText = scriptText,
                    format = format,
                    categoryName = catName,
                    languageCode = language.code,
                )
                val report = StudioJsonParser.parseScriptReport(json, scriptText)
                transient.update { it.copy(scriptState = ScriptAuditUiState.Success(report)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Script audit timed out", e)
                transient.update { it.copy(scriptState = ScriptAuditUiState.Error(timeoutErrorText)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Script audit failed", e)
                transient.update { it.copy(scriptState = ScriptAuditUiState.Error(e.localizedMessage ?: "Script audit failed.")) }
            }
        }
    }

    fun generateThumbnailConcepts(
        videoTitle: String,
        mood: String,
        categoryId: String,
        language: AppLanguage,
        timeoutErrorText: String,
    ) {
        if (videoTitle.trim().isEmpty()) return
        val catName = Phase1Catalog.findCategoryName(categoryId, language == AppLanguage.HINDI)
        viewModelScope.launch {
            transient.update { it.copy(thumbnailState = ThumbnailStudioUiState.Loading) }
            try {
                val json = geminiStudio.generateThumbnailConceptsJson(
                    videoTitle = videoTitle,
                    mood = mood,
                    categoryName = catName,
                    languageCode = language.code,
                )
                val pack = StudioJsonParser.parseThumbnailPack(json, videoTitle)
                transient.update { it.copy(thumbnailState = ThumbnailStudioUiState.Success(pack)) }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Thumbnail concepts timed out", e)
                transient.update { it.copy(thumbnailState = ThumbnailStudioUiState.Error(timeoutErrorText)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Thumbnail concepts failed", e)
                transient.update { it.copy(thumbnailState = ThumbnailStudioUiState.Error(e.localizedMessage ?: "Concept generation failed.")) }
            }
        }
    }

    fun addCalendarEntry(
        userId: Long,
        title: String,
        format: String,
        targetDateIso: String,
        notes: String,
        categoryId: String,
        addedToast: String,
    ) {
        if (title.trim().isEmpty()) return
        viewModelScope.launch {
            calendarRepository.addEntry(
                userId = userId,
                title = title,
                format = format,
                targetDateIso = targetDateIso,
                notes = notes,
                categoryId = categoryId,
            )
            transient.update { it.copy(toastMessage = addedToast) }
        }
    }

    fun cycleCalendarStatus(entry: ContentCalendarEntity) {
        viewModelScope.launch {
            calendarRepository.cycleStatus(entry.id, entry.ownerUserId, entry.status)
        }
    }

    fun deleteCalendarEntry(id: Long, userId: Long) {
        viewModelScope.launch {
            calendarRepository.deleteEntry(id, userId)
        }
    }

    fun clearAllCalendar(userId: Long) {
        viewModelScope.launch {
            calendarRepository.clearAllForUser(userId)
        }
    }

    companion object {
        fun factory(repository: ContentCalendarRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CreatorStudioViewModel(repository) as T
                }
            }
    }
}
