package com.example.ui.state

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuthError
import com.example.data.local.AuthRepository
import com.example.data.local.AuthResult
import com.example.data.local.ChannelRepository
import com.example.data.local.ChannelSnapshotEntity
import com.example.data.local.ConnectedYouTubeState
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.SessionManager
import com.example.data.local.UserEntity
import com.example.data.youtube.YouTubeApiClient
import com.example.data.youtube.YouTubeApiResult
import com.example.domain.ChannelDoctorEngine
import com.example.domain.ChannelHealthReport
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RootDestination {
    LANDING,
    AUTH,
    APP,
}

enum class MainTab {
    DASHBOARD,
    DOCTOR,
    AI_STUDIO,
    CREATOR_STUDIO,
    GROWTH_HUB,
    ADMIN_CONSOLE,
    LIVE_INTEL,
    MODULES,
    ROADMAP,
    PROFILE,
}

enum class AuthMode {
    LOGIN,
    REGISTER,
}

data class ViewBoostUiState(
    val language: AppLanguage = AppLanguage.HINDI,
    val isDarkTheme: Boolean = true,
    val currentUser: UserEntity? = null,
    val customCategories: List<CustomCategoryEntity> = emptyList(),
    val channelSnapshots: List<ChannelSnapshotEntity> = emptyList(),
    val latestReport: ChannelHealthReport? = null,
    val connectedYouTube: ConnectedYouTubeState = ConnectedYouTubeState(),
    val deviceGoogleEmail: String = "",
    val dailyQuotaUsed: Int = 0,
    val agencyWorkspaceName: String = "",
    val completedLaunchIds: Set<String> = emptySet(),
    val isYouTubeSyncing: Boolean = false,
    val youtubeError: String? = null,
    val guestDestination: RootDestination = RootDestination.LANDING,
    val authMode: AuthMode = AuthMode.REGISTER,
    val activeTab: MainTab = MainTab.DASHBOARD,
    val isAuthLoading: Boolean = false,
    val authError: AuthFormError? = null,
    val statusMessage: String? = null,
) {
    val rootDestination: RootDestination
        get() = if (currentUser != null) RootDestination.APP else guestDestination

    val latestSnapshot: ChannelSnapshotEntity?
        get() = channelSnapshots.firstOrNull()
}

enum class AuthFormError {
    NAME_REQUIRED,
    EMAIL_INVALID,
    PASSWORD_SHORT,
    EMAIL_EXISTS,
    INVALID_CREDENTIALS,
    GENERIC,
}

private data class LocalNavState(
    val guestDestination: RootDestination = RootDestination.LANDING,
    val authMode: AuthMode = AuthMode.REGISTER,
    val activeTab: MainTab = MainTab.DASHBOARD,
    val isAuthLoading: Boolean = false,
    val authError: AuthFormError? = null,
    val statusMessage: String? = null,
    val isYouTubeSyncing: Boolean = false,
    val youtubeError: String? = null,
)

class ViewBoostViewModel(
    private val repository: AuthRepository,
    private val channelRepository: ChannelRepository,
    private val sessionManager: SessionManager,
    private val youTubeApiClient: YouTubeApiClient = YouTubeApiClient(),
) : ViewModel() {

    private val localState = MutableStateFlow(LocalNavState())

    private val sessionDataFlow = combine(
        repository.currentUser,
        repository.customCategories,
        channelRepository.snapshotsForCurrentUser,
    ) { user, customCats, snapshots ->
        Triple(user, customCats, snapshots)
    }

    private data class MetaSnapshot(
        val connected: ConnectedYouTubeState,
        val quota: Int,
        val deviceEmail: String,
        val agencyLabel: String,
        val launchIds: Set<String>,
    )

    private val metaFlow = combine(
        sessionManager.connectedYouTube,
        sessionManager.dailyQuotaUsed,
        sessionManager.deviceGoogleEmail,
        sessionManager.agencyWorkspaceName,
        sessionManager.completedLaunchIds,
    ) { connected, quota, deviceEmail, agencyLabel, launchIds ->
        MetaSnapshot(connected, quota, deviceEmail, agencyLabel, launchIds)
    }

    val uiState: StateFlow<ViewBoostUiState> = combine(
        sessionDataFlow,
        metaFlow,
        repository.guestLanguage,
        repository.isDarkTheme,
        localState,
    ) { (user, customCats, snapshots), meta, guestLang, darkTheme, nav ->
        val latest = snapshots.firstOrNull()
        val report = latest?.let { ChannelDoctorEngine.analyze(it) }
        ViewBoostUiState(
            language = AppLanguage.fromCode(user?.preferredLanguage ?: guestLang),
            isDarkTheme = user?.isDarkTheme ?: darkTheme,
            currentUser = user,
            customCategories = customCats,
            channelSnapshots = snapshots,
            latestReport = report,
            connectedYouTube = meta.connected,
            deviceGoogleEmail = meta.deviceEmail,
            dailyQuotaUsed = meta.quota,
            agencyWorkspaceName = meta.agencyLabel,
            completedLaunchIds = meta.launchIds,
            isYouTubeSyncing = nav.isYouTubeSyncing,
            youtubeError = nav.youtubeError,
            guestDestination = nav.guestDestination,
            authMode = nav.authMode,
            activeTab = nav.activeTab,
            isAuthLoading = nav.isAuthLoading,
            authError = nav.authError,
            statusMessage = nav.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ViewBoostUiState(),
    )

    fun openAuth(mode: AuthMode) {
        localState.update {
            it.copy(
                guestDestination = RootDestination.AUTH,
                authMode = mode,
                authError = null,
            )
        }
    }

    fun switchAuthMode(mode: AuthMode) {
        localState.update { it.copy(authMode = mode, authError = null) }
    }

    fun navigateBackToLanding() {
        localState.update {
            it.copy(
                guestDestination = RootDestination.LANDING,
                authError = null,
            )
        }
    }

    fun selectTab(tab: MainTab) {
        localState.update { it.copy(activeTab = tab) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateLanguage(language.code, uiState.value.currentUser)
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val next = !uiState.value.isDarkTheme
            repository.updateTheme(next, uiState.value.currentUser)
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch {
            repository.updateTheme(isDark, uiState.value.currentUser)
        }
    }

    fun setAgencyWorkspaceName(name: String, savedToast: String) {
        sessionManager.setAgencyWorkspaceName(name)
        localState.update { it.copy(statusMessage = savedToast) }
    }

    fun toggleLaunchCheckItem(id: String) {
        sessionManager.toggleLaunchCheckItem(id)
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        primaryCategoryId: String,
        channelHandle: String,
    ) {
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        if (trimmedName.isEmpty()) {
            localState.update { it.copy(authError = AuthFormError.NAME_REQUIRED) }
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            localState.update { it.copy(authError = AuthFormError.EMAIL_INVALID) }
            return
        }
        if (password.length < 6) {
            localState.update { it.copy(authError = AuthFormError.PASSWORD_SHORT) }
            return
        }

        viewModelScope.launch {
            localState.update { it.copy(isAuthLoading = true, authError = null) }
            val result = repository.register(
                fullName = trimmedName,
                email = trimmedEmail,
                password = password,
                primaryCategoryId = primaryCategoryId,
                channelHandle = channelHandle,
                preferredLanguage = uiState.value.language.code,
            )
            when (result) {
                is AuthResult.Success -> {
                    localState.update {
                        it.copy(
                            isAuthLoading = false,
                            authError = null,
                            activeTab = MainTab.DASHBOARD,
                        )
                    }
                }
                is AuthResult.Error -> {
                    val formError = when (result.error) {
                        AuthError.EmailAlreadyExists -> AuthFormError.EMAIL_EXISTS
                        AuthError.InvalidCredentials -> AuthFormError.INVALID_CREDENTIALS
                        AuthError.GenericFailure -> AuthFormError.GENERIC
                    }
                    localState.update { it.copy(isAuthLoading = false, authError = formError) }
                }
            }
        }
    }

    fun signInWithDeviceGoogleAccount(email: String, displayName: String) {
        viewModelScope.launch {
            localState.update { it.copy(isAuthLoading = true, authError = null, statusMessage = null) }
            when (
                repository.loginOrCreateDeviceGoogleUser(
                    email = email,
                    displayName = displayName,
                    preferredLanguage = uiState.value.language.code,
                )
            ) {
                is AuthResult.Success -> {
                    localState.update {
                        it.copy(
                            isAuthLoading = false,
                            authError = null,
                            activeTab = MainTab.DASHBOARD,
                        )
                    }
                }
                is AuthResult.Error -> {
                    localState.update { it.copy(isAuthLoading = false, authError = AuthFormError.GENERIC) }
                }
            }
        }
    }

    fun selectDeviceGoogleEmail(email: String) {
        sessionManager.setDeviceGoogleEmail(email)
    }

    fun showDeviceAuthMessage(message: String) {
        localState.update { it.copy(statusMessage = message, isAuthLoading = false) }
    }

    fun login(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            localState.update { it.copy(authError = AuthFormError.EMAIL_INVALID) }
            return
        }
        if (password.length < 6) {
            localState.update { it.copy(authError = AuthFormError.PASSWORD_SHORT) }
            return
        }

        viewModelScope.launch {
            localState.update { it.copy(isAuthLoading = true, authError = null) }
            when (val result = repository.login(trimmedEmail, password)) {
                is AuthResult.Success -> {
                    localState.update {
                        it.copy(
                            isAuthLoading = false,
                            authError = null,
                            activeTab = MainTab.DASHBOARD,
                        )
                    }
                }
                is AuthResult.Error -> {
                    val formError = when (result.error) {
                        AuthError.InvalidCredentials -> AuthFormError.INVALID_CREDENTIALS
                        AuthError.EmailAlreadyExists -> AuthFormError.EMAIL_EXISTS
                        AuthError.GenericFailure -> AuthFormError.GENERIC
                    }
                    localState.update { it.copy(isAuthLoading = false, authError = formError) }
                }
            }
        }
    }

    fun updateProfile(
        fullName: String,
        channelHandle: String,
        primaryCategoryId: String,
        successText: String,
    ) {
        val user = uiState.value.currentUser ?: return
        if (fullName.trim().isEmpty()) return
        viewModelScope.launch {
            repository.updateProfile(user, fullName, channelHandle, primaryCategoryId)
            localState.update { it.copy(statusMessage = successText) }
        }
    }

    fun addCustomCategory(name: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.addCustomCategory(user.id, name)
        }
    }

    fun deleteCustomCategory(categoryId: Long) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.removeCustomCategory(user.id, categoryId)
        }
    }

    fun clearStatusMessage() {
        localState.update { it.copy(statusMessage = null) }
    }

    fun clearAuthError() {
        localState.update { it.copy(authError = null) }
    }

    fun signOut() {
        repository.logout()
        localState.update {
            LocalNavState(
                guestDestination = RootDestination.LANDING,
                authMode = AuthMode.LOGIN,
                activeTab = MainTab.DASHBOARD,
            )
        }
    }

    fun saveChannelSnapshot(
        channelName: String,
        channelHandle: String,
        categoryId: String,
        subscribers: Long,
        totalViews: Long,
        totalVideos: Int,
        views28d: Long,
        watchHours28d: Double,
        impressions28d: Long,
        ctrPercent: Double,
        avgViewDurationSec: Int,
        likes28d: Long,
        comments28d: Long,
        uploads28d: Int,
        recentTitlesRaw: String,
        successText: String,
    ) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            val draft = ChannelSnapshotEntity(
                ownerUserId = user.id,
                channelName = channelName.trim(),
                channelHandle = channelHandle.trim(),
                categoryId = categoryId,
                subscribers = subscribers.coerceAtLeast(0L),
                totalViews = totalViews.coerceAtLeast(0L),
                totalVideos = totalVideos.coerceAtLeast(0),
                views28d = views28d.coerceAtLeast(0L),
                watchHours28d = watchHours28d.coerceAtLeast(0.0),
                impressions28d = impressions28d.coerceAtLeast(0L),
                ctrPercent = ctrPercent.coerceIn(0.0, 100.0),
                avgViewDurationSec = avgViewDurationSec.coerceAtLeast(0),
                likes28d = likes28d.coerceAtLeast(0L),
                comments28d = comments28d.coerceAtLeast(0L),
                uploads28d = uploads28d.coerceAtLeast(0),
                recentTitlesRaw = recentTitlesRaw.trim(),
                healthScore = 0,
                dataSource = ChannelSnapshotEntity.SOURCE_MANUAL,
            )
            val report = ChannelDoctorEngine.analyze(draft)
            channelRepository.saveSnapshot(draft.copy(healthScore = report.overallScore))
            localState.update { it.copy(statusMessage = successText) }
        }
    }

    fun deleteChannelSnapshot(snapshotId: Long) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            channelRepository.deleteSnapshot(snapshotId, user.id)
        }
    }

    fun clearAllChannelData(toastText: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            channelRepository.clearAllForUser(user.id)
            localState.update { it.copy(statusMessage = toastText) }
        }
    }

    fun setYouTubeError(message: String?) {
        localState.update { it.copy(youtubeError = message, isYouTubeSyncing = false) }
    }

    fun syncYouTubeWithToken(
        accessToken: String,
        successToast: String,
        noChannelMsg: String,
        unauthorizedMsg: String,
    ) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            localState.update { it.copy(isYouTubeSyncing = true, youtubeError = null) }
            when (val result = youTubeApiClient.fetchAuthorizedChannelSnapshot(accessToken)) {
                is YouTubeApiResult.Success -> {
                    val p = result.payload
                    sessionManager.recordQuotaUnits(p.quotaUnitsConsumed)
                    sessionManager.saveConnectedYouTube(
                        channelId = p.channelId,
                        channelTitle = p.channelTitle,
                        channelHandle = p.channelHandle,
                        syncedAtMillis = p.syncedAtMillis,
                    )
                    val draft = ChannelSnapshotEntity(
                        ownerUserId = user.id,
                        channelName = p.channelTitle,
                        channelHandle = p.channelHandle,
                        categoryId = user.primaryCategoryId,
                        subscribers = p.subscribers,
                        totalViews = p.totalViews,
                        totalVideos = p.totalVideos,
                        views28d = p.views28d,
                        watchHours28d = p.watchHours28d,
                        impressions28d = 0L, // Basic Analytics v2 API does not expose impressions
                        ctrPercent = 0.0, // Never fabricated — user may add manually if desired
                        avgViewDurationSec = p.avgViewDurationSec,
                        likes28d = p.likes28d,
                        comments28d = p.comments28d,
                        uploads28d = p.uploads28d,
                        recentTitlesRaw = p.recentTitles.joinToString("\n"),
                        healthScore = 0,
                        dataSource = ChannelSnapshotEntity.SOURCE_YOUTUBE_API,
                        createdAtMillis = p.syncedAtMillis,
                    )
                    val report = ChannelDoctorEngine.analyze(draft)
                    channelRepository.saveSnapshot(draft.copy(healthScore = report.overallScore))
                    localState.update {
                        it.copy(
                            isYouTubeSyncing = false,
                            youtubeError = null,
                            statusMessage = successToast,
                        )
                    }
                }
                YouTubeApiResult.NoChannelFound -> {
                    sessionManager.recordQuotaUnits(1)
                    localState.update { it.copy(isYouTubeSyncing = false, youtubeError = noChannelMsg) }
                }
                YouTubeApiResult.Unauthorized -> {
                    localState.update { it.copy(isYouTubeSyncing = false, youtubeError = unauthorizedMsg) }
                }
                is YouTubeApiResult.ApiError -> {
                    localState.update {
                        it.copy(
                            isYouTubeSyncing = false,
                            youtubeError = "API (${result.code}): ${result.message}",
                        )
                    }
                }
                is YouTubeApiResult.NetworkError -> {
                    localState.update { it.copy(isYouTubeSyncing = false, youtubeError = result.message) }
                }
            }
        }
    }

    fun disconnectYouTube(toastText: String) {
        sessionManager.clearConnectedYouTube()
        localState.update {
            it.copy(
                youtubeError = null,
                isYouTubeSyncing = false,
                statusMessage = toastText,
            )
        }
    }

    fun deleteAccount() {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            channelRepository.clearAllForUser(user.id)
            sessionManager.clearConnectedYouTube()
            repository.deleteAccountAndData(user.id)
            localState.update {
                LocalNavState(
                    guestDestination = RootDestination.LANDING,
                    authMode = AuthMode.REGISTER,
                    activeTab = MainTab.DASHBOARD,
                )
            }
        }
    }

    companion object {
        fun factory(
            repository: AuthRepository,
            channelRepository: ChannelRepository,
            sessionManager: SessionManager,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ViewBoostViewModel(repository, channelRepository, sessionManager) as T
                }
            }
    }
}
