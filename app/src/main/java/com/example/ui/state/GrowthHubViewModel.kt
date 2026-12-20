package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AbExperimentEntity
import com.example.data.local.AbExperimentRepository
import com.example.data.local.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GrowthHubSubTab {
    AB_TEST,
    COMPETITORS,
    REPORTS,
    ALERTS,
}

data class GrowthHubUiState(
    val activeSubTab: GrowthHubSubTab = GrowthHubSubTab.AB_TEST,
    val experiments: List<AbExperimentEntity> = emptyList(),
    val uploadRemindersEnabled: Boolean = false,
    val weeklyReviewEnabled: Boolean = false,
    val toastMessage: String? = null,
)

private data class GrowthHubTransientState(
    val activeSubTab: GrowthHubSubTab = GrowthHubSubTab.AB_TEST,
    val toastMessage: String? = null,
)

class GrowthHubViewModel(
    private val abRepository: AbExperimentRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val transient = MutableStateFlow(GrowthHubTransientState())

    val uiState: StateFlow<GrowthHubUiState> = combine(
        abRepository.experimentsForCurrentUser,
        sessionManager.uploadRemindersEnabled,
        sessionManager.weeklyReviewEnabled,
        transient,
    ) { experiments, uploadRem, weeklyRem, t ->
        GrowthHubUiState(
            activeSubTab = t.activeSubTab,
            experiments = experiments,
            uploadRemindersEnabled = uploadRem,
            weeklyReviewEnabled = weeklyRem,
            toastMessage = t.toastMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GrowthHubUiState(),
    )

    fun selectSubTab(tab: GrowthHubSubTab) {
        transient.update { it.copy(activeSubTab = tab) }
    }

    fun consumeToast() {
        transient.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        transient.update { it.copy(toastMessage = message) }
    }

    fun createExperiment(
        userId: Long,
        videoTitle: String,
        experimentType: String,
        variantA: String,
        variantB: String,
        hypothesis: String,
        createdToast: String,
    ) {
        if (videoTitle.isBlank() || variantA.isBlank() || variantB.isBlank()) return
        viewModelScope.launch {
            abRepository.createExperiment(
                userId = userId,
                videoTitle = videoTitle,
                experimentType = experimentType,
                variantA = variantA,
                variantB = variantB,
                hypothesis = hypothesis,
            )
            transient.update { it.copy(toastMessage = createdToast) }
        }
    }

    fun cycleExperimentStatus(experiment: AbExperimentEntity) {
        viewModelScope.launch {
            abRepository.cycleStatus(experiment.id, experiment.ownerUserId, experiment.status)
        }
    }

    fun saveExperimentResults(
        experiment: AbExperimentEntity,
        ctrA: Double?,
        ctrB: Double?,
        savedToast: String,
    ) {
        viewModelScope.launch {
            abRepository.saveResults(experiment.id, experiment.ownerUserId, ctrA, ctrB)
            transient.update { it.copy(toastMessage = savedToast) }
        }
    }

    fun deleteExperiment(id: Long, userId: Long) {
        viewModelScope.launch {
            abRepository.deleteExperiment(id, userId)
        }
    }

    fun clearAllExperiments(userId: Long) {
        viewModelScope.launch {
            abRepository.clearAllForUser(userId)
        }
    }

    fun setUploadRemindersEnabled(enabled: Boolean) {
        sessionManager.setUploadRemindersEnabled(enabled)
    }

    fun setWeeklyReviewEnabled(enabled: Boolean) {
        sessionManager.setWeeklyReviewEnabled(enabled)
    }

    companion object {
        fun factory(
            abRepository: AbExperimentRepository,
            sessionManager: SessionManager,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return GrowthHubViewModel(abRepository, sessionManager) as T
            }
        }
    }
}
