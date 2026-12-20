package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.stringsFor
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.AdminWorkspaceStats
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChannelDoctorScreen
import com.example.ui.screens.CreatorStudioScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GrowthHubScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.LiveIntelligenceScreen
import com.example.ui.screens.ModulesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.state.AiStudioUiState
import com.example.ui.state.AiStudioViewModel
import com.example.ui.state.AuthMode
import com.example.ui.state.CreatorStudioUiState
import com.example.ui.state.CreatorStudioViewModel
import com.example.ui.state.GrowthHubUiState
import com.example.ui.state.GrowthHubViewModel
import com.example.ui.state.LiveIntelUiState
import com.example.ui.state.LiveIntelViewModel
import com.example.ui.state.MainTab
import com.example.ui.state.RootDestination
import com.example.ui.state.ViewBoostUiState
import com.example.ui.state.ViewBoostViewModel
import com.example.ui.theme.ViewBoostTheme

private data class NavDestination(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun ViewBoostApp(
    state: ViewBoostUiState,
    aiState: AiStudioUiState,
    liveState: LiveIntelUiState,
    studioState: CreatorStudioUiState,
    hubState: GrowthHubUiState,
    viewModel: ViewBoostViewModel,
    aiViewModel: AiStudioViewModel,
    liveViewModel: LiveIntelViewModel,
    studioViewModel: CreatorStudioViewModel,
    hubViewModel: GrowthHubViewModel,
) {
    val isHindi = state.language.code == "hi"
    val strings = stringsFor(state.language)

    ViewBoostTheme(
        darkTheme = state.isDarkTheme,
        isHindi = isHindi,
    ) {
        when (state.rootDestination) {
            RootDestination.LANDING -> {
                LandingScreen(
                    language = state.language,
                    strings = strings,
                    onLanguageSelected = viewModel::setLanguage,
                    onGetStartedClick = { viewModel.openAuth(AuthMode.REGISTER) },
                    onSignInClick = { viewModel.openAuth(AuthMode.LOGIN) },
                )
            }

            RootDestination.AUTH -> {
                AuthScreen(
                    language = state.language,
                    strings = strings,
                    authMode = state.authMode,
                    isLoading = state.isAuthLoading,
                    authError = state.authError,
                    onLanguageSelected = viewModel::setLanguage,
                    onBackClick = viewModel::navigateBackToLanding,
                    onModeChange = viewModel::switchAuthMode,
                    onClearError = viewModel::clearAuthError,
                    onDeviceGoogleSignedIn = viewModel::signInWithDeviceGoogleAccount,
                    onLoginSubmit = viewModel::login,
                    onRegisterSubmit = viewModel::register,
                )
            }

            RootDestination.APP -> {
                val user = state.currentUser
                if (user == null) {
                    LandingScreen(
                        language = state.language,
                        strings = strings,
                        onLanguageSelected = viewModel::setLanguage,
                        onGetStartedClick = { viewModel.openAuth(AuthMode.REGISTER) },
                        onSignInClick = { viewModel.openAuth(AuthMode.LOGIN) },
                    )
                } else {
                    if (state.activeTab != MainTab.DASHBOARD) {
                        BackHandler { viewModel.selectTab(MainTab.DASHBOARD) }
                    }

                    val snackbarHostState = remember { SnackbarHostState() }
                    LaunchedEffect(state.statusMessage) {
                        val msg = state.statusMessage
                        if (msg != null) {
                            snackbarHostState.showSnackbar(msg)
                            viewModel.clearStatusMessage()
                        }
                    }

                    val destinations = listOf(
                        NavDestination(
                            tab = MainTab.DASHBOARD,
                            label = if (isHindi) "होम" else "Home",
                            selectedIcon = Icons.Rounded.Dashboard,
                            unselectedIcon = Icons.Outlined.Dashboard,
                            testTag = "nav_dashboard",
                        ),
                        NavDestination(
                            tab = MainTab.DOCTOR,
                            label = strings.navDoctor,
                            selectedIcon = Icons.Rounded.MedicalServices,
                            unselectedIcon = Icons.Outlined.MedicalServices,
                            testTag = "nav_doctor",
                        ),
                        NavDestination(
                            tab = MainTab.AI_STUDIO,
                            label = if (isHindi) "AI" else "AI",
                            selectedIcon = Icons.Rounded.AutoAwesome,
                            unselectedIcon = Icons.Outlined.AutoAwesome,
                            testTag = "nav_ai_studio",
                        ),
                        NavDestination(
                            tab = MainTab.MODULES,
                            label = if (isHindi) "टूल्स" else "Tools",
                            selectedIcon = Icons.Rounded.Explore,
                            unselectedIcon = Icons.Outlined.Explore,
                            testTag = "nav_modules",
                        ),
                        NavDestination(
                            tab = MainTab.PROFILE,
                            label = strings.navProfile,
                            selectedIcon = Icons.Rounded.Person,
                            unselectedIcon = Icons.Outlined.Person,
                            testTag = "nav_profile",
                        ),
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 640.dp
                        if (useRail) {
                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                            ) { innerPadding ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                ) {
                                    NavigationRail(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.fillMaxHeight(),
                                    ) {
                                        Spacer(modifier = Modifier.weight(1f))
                                        destinations.forEach { dest ->
                                            val selected = state.activeTab == dest.tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { viewModel.selectTab(dest.tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label,
                                                    )
                                                },
                                                label = { Text(dest.label, maxLines = 1) },
                                                modifier = Modifier.testTag(dest.testTag),
                                            )
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        MainTabContent(
                                            state = state,
                                            aiState = aiState,
                                            liveState = liveState,
                                            studioState = studioState,
                                            hubState = hubState,
                                            user = user,
                                            strings = strings,
                                            viewModel = viewModel,
                                            aiViewModel = aiViewModel,
                                            liveViewModel = liveViewModel,
                                            studioViewModel = studioViewModel,
                                            hubViewModel = hubViewModel,
                                        )
                                    }
                                }
                            }
                        } else {
                            Scaffold(
                                containerColor = MaterialTheme.colorScheme.background,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        windowInsets = WindowInsets.navigationBars,
                                    ) {
                                        destinations.forEach { dest ->
                                            val selected = state.activeTab == dest.tab
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { viewModel.selectTab(dest.tab) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label,
                                                    )
                                                },
                                                label = { Text(dest.label, maxLines = 1) },
                                                modifier = Modifier.testTag(dest.testTag),
                                            )
                                        }
                                    }
                                },
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                ) {
                                    MainTabContent(
                                        state = state,
                                        aiState = aiState,
                                        liveState = liveState,
                                        studioState = studioState,
                                        hubState = hubState,
                                        user = user,
                                        strings = strings,
                                        viewModel = viewModel,
                                        aiViewModel = aiViewModel,
                                        liveViewModel = liveViewModel,
                                        studioViewModel = studioViewModel,
                                        hubViewModel = hubViewModel,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    state: ViewBoostUiState,
    aiState: AiStudioUiState,
    liveState: LiveIntelUiState,
    studioState: CreatorStudioUiState,
    hubState: GrowthHubUiState,
    user: com.example.data.local.UserEntity,
    strings: com.example.model.LocalizedStrings,
    viewModel: ViewBoostViewModel,
    aiViewModel: AiStudioViewModel,
    liveViewModel: LiveIntelViewModel,
    studioViewModel: CreatorStudioViewModel,
    hubViewModel: GrowthHubViewModel,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isHindi = state.language.code == "hi"
    LaunchedEffect(user.primaryCategoryId) {
        liveViewModel.initializeDefaultCategory(user.primaryCategoryId)
    }
    when (state.activeTab) {
        MainTab.DASHBOARD -> DashboardScreen(
            user = user,
            latestSnapshot = state.latestSnapshot,
            language = state.language,
            strings = strings,
            onLanguageSelected = viewModel::setLanguage,
            onOpenAiStudioClick = { viewModel.selectTab(MainTab.AI_STUDIO) },
            onOpenLiveIntelClick = { viewModel.selectTab(MainTab.LIVE_INTEL) },
            onOpenCreatorStudioClick = { viewModel.selectTab(MainTab.CREATOR_STUDIO) },
            onOpenGrowthHubClick = { viewModel.selectTab(MainTab.GROWTH_HUB) },
            onOpenAdminClick = { viewModel.selectTab(MainTab.ADMIN_CONSOLE) },
            onOpenDoctorClick = { viewModel.selectTab(MainTab.DOCTOR) },
            onOpenRoadmapClick = { viewModel.selectTab(MainTab.ROADMAP) },
            onOpenModulesClick = { viewModel.selectTab(MainTab.MODULES) },
        )

        MainTab.DOCTOR -> ChannelDoctorScreen(
            user = user,
            language = state.language,
            strings = strings,
            connectedYouTube = state.connectedYouTube,
            deviceGoogleEmail = state.deviceGoogleEmail,
            dailyQuotaUsed = state.dailyQuotaUsed,
            isYouTubeSyncing = state.isYouTubeSyncing,
            youtubeError = state.youtubeError,
            snapshots = state.channelSnapshots,
            latestReport = state.latestReport,
            onSelectDeviceEmail = viewModel::selectDeviceGoogleEmail,
            onYouTubeTokenReady = { token ->
                viewModel.syncYouTubeWithToken(
                    accessToken = token,
                    successToast = strings.oauthSyncedToast,
                    noChannelMsg = strings.oauthErrNoChannel,
                    unauthorizedMsg = strings.oauthErrUnauthorized,
                )
            },
            onYouTubeError = viewModel::setYouTubeError,
            onDisconnectYouTube = {
                viewModel.disconnectYouTube(strings.oauthDisconnectedToast)
            },
            onSaveSnapshot = { name, handle, catId, subs, tViews, tVids, v28, wh, impr, ctr, avgSec, likes, comments, uploads, titles ->
                viewModel.saveChannelSnapshot(
                    channelName = name,
                    channelHandle = handle,
                    categoryId = catId,
                    subscribers = subs,
                    totalViews = tViews,
                    totalVideos = tVids,
                    views28d = v28,
                    watchHours28d = wh,
                    impressions28d = impr,
                    ctrPercent = ctr,
                    avgViewDurationSec = avgSec,
                    likes28d = likes,
                    comments28d = comments,
                    uploads28d = uploads,
                    recentTitlesRaw = titles,
                    successText = strings.docSnapshotSavedToast,
                )
            },
            onDeleteSnapshot = viewModel::deleteChannelSnapshot,
            onClearAllData = {
                viewModel.clearAllChannelData(strings.docDataClearedToast)
            },
        )

        MainTab.AI_STUDIO -> AiStudioScreen(
            user = user,
            latestSnapshot = state.latestSnapshot,
            language = state.language,
            strings = strings,
            aiState = aiState,
            onSelectSubTab = aiViewModel::selectSubTab,
            onSendChat = { msg ->
                aiViewModel.sendChatMessage(
                    userId = user.id,
                    message = msg,
                    categoryId = user.primaryCategoryId,
                    snapshot = state.latestSnapshot,
                    language = state.language,
                    timeoutErrorText = strings.aiTimeoutError,
                )
            },
            onClearChat = {
                aiViewModel.clearChat(user.id, strings.aiChatClearedToast)
            },
            onAttachThumbnail = { uri ->
                aiViewModel.attachThumbnailFromUri(context, uri, strings.aiImageReadError)
            },
            onRemoveThumbnail = aiViewModel::clearThumbnail,
            onRunVideoAudit = { title, desc, script, tags ->
                aiViewModel.analyzeVideoDraft(
                    userId = user.id,
                    title = title,
                    description = desc,
                    scriptOrTranscript = script,
                    tags = tags,
                    categoryId = user.primaryCategoryId,
                    language = state.language,
                    timeoutErrorText = strings.aiTimeoutError,
                )
            },
            onRunStrategy = { topic, goal, format ->
                aiViewModel.generateGrowthStrategy(
                    userId = user.id,
                    topic = topic,
                    goal = goal,
                    targetFormat = format,
                    categoryId = user.primaryCategoryId,
                    snapshot = state.latestSnapshot,
                    language = state.language,
                    timeoutErrorText = strings.aiTimeoutError,
                )
            },
            onOpenSavedReport = { item ->
                aiViewModel.openSavedReport(item, strings.aiParseError)
            },
            onDeleteSavedItem = { id ->
                aiViewModel.deleteSavedItem(id, user.id)
            },
            onConsumePendingStrategyTopic = aiViewModel::consumePendingStrategyTopic,
            onConsumeToast = aiViewModel::consumeToast,
        )

        MainTab.LIVE_INTEL -> LiveIntelligenceScreen(
            language = state.language,
            customCategories = state.customCategories,
            liveState = liveState,
            onBackClick = { viewModel.selectTab(MainTab.DASHBOARD) },
            onSelectRegion = liveViewModel::selectRegion,
            onSelectCategory = liveViewModel::selectCategory,
            onSelectFilter = liveViewModel::selectFilter,
            onRefresh = { customLabel ->
                liveViewModel.refreshLiveIntel(
                    userId = user.id,
                    language = state.language,
                    customCategoryLabel = customLabel,
                    refreshedToast = if (isHindi) "लाइव फ़ीड अपडेट हो गए!" else "Live feeds refreshed!",
                )
            },
            onAddCompetitorFeed = { label, url ->
                liveViewModel.addTrackedFeed(
                    userId = user.id,
                    label = label,
                    rawChannelOrUrl = url,
                    invalidToast = if (isHindi) "सही UC... चैनल ID या HTTPS RSS URL डालें।" else "Enter a valid UC... channel ID or HTTPS RSS URL.",
                    addedToast = if (isHindi) "पब्लिक फ़ीड जुड़ गया! अब रिफ्रेश दबाएँ।" else "Public feed added! Tap Refresh.",
                )
            },
            onDeleteCompetitorFeed = { feedId ->
                liveViewModel.deleteTrackedFeed(feedId, user.id)
            },
            onTurnIntoVideoIdea = { headline ->
                aiViewModel.openStrategyWithTopic(headline)
                viewModel.selectTab(MainTab.AI_STUDIO)
            },
            onConsumeToast = liveViewModel::consumeToast,
        )

        MainTab.CREATOR_STUDIO -> CreatorStudioScreen(
            language = state.language,
            studioState = studioState,
            onBackClick = { viewModel.selectTab(MainTab.DASHBOARD) },
            onSelectSubTab = studioViewModel::selectSubTab,
            onGenerateSeo = { topic, audience, format ->
                studioViewModel.generateSeoPack(
                    topic = topic,
                    targetAudience = audience,
                    format = format,
                    categoryId = user.primaryCategoryId,
                    language = state.language,
                    timeoutErrorText = strings.aiTimeoutError,
                )
            },
            onAnalyzeScript = { script, format ->
                studioViewModel.analyzeScript(
                    scriptText = script,
                    format = format,
                    categoryId = user.primaryCategoryId,
                    language = state.language,
                    timeoutErrorText = strings.aiTimeoutError,
                )
            },
            onGenerateThumbnails = { title, mood ->
                studioViewModel.generateThumbnailConcepts(
                    videoTitle = title,
                    mood = mood,
                    categoryId = user.primaryCategoryId,
                    language = state.language,
                    timeoutErrorText = strings.aiTimeoutError,
                )
            },
            onAddCalendarEntry = { title, format, dateIso, notes ->
                studioViewModel.addCalendarEntry(
                    userId = user.id,
                    title = title,
                    format = format,
                    targetDateIso = dateIso,
                    notes = notes,
                    categoryId = user.primaryCategoryId,
                    addedToast = if (isHindi) "कैलेंडर में जुड़ गया!" else "Added to Content Calendar!",
                )
            },
            onCycleCalendarStatus = studioViewModel::cycleCalendarStatus,
            onDeleteCalendarEntry = { entryId ->
                studioViewModel.deleteCalendarEntry(entryId, user.id)
            },
            onConsumeToast = studioViewModel::consumeToast,
        )

        MainTab.GROWTH_HUB -> GrowthHubScreen(
            language = state.language,
            hubState = hubState,
            channelSnapshots = state.channelSnapshots,
            aiReports = aiState.savedReports,
            trackedFeeds = liveState.trackedFeeds,
            cachedIntelItems = liveState.cachedItems,
            calendarEntries = studioState.calendarEntries,
            onBackClick = { viewModel.selectTab(MainTab.DASHBOARD) },
            onSelectSubTab = hubViewModel::selectSubTab,
            onCreateExperiment = { title, type, varA, varB, hypothesis ->
                hubViewModel.createExperiment(
                    userId = user.id,
                    videoTitle = title,
                    experimentType = type,
                    variantA = varA,
                    variantB = varB,
                    hypothesis = hypothesis,
                    createdToast = if (isHindi) "A/B टेस्ट सेव हो गया!" else "A/B experiment saved!",
                )
            },
            onCycleExperimentStatus = hubViewModel::cycleExperimentStatus,
            onSaveExperimentResults = { exp, ctrA, ctrB ->
                hubViewModel.saveExperimentResults(
                    experiment = exp,
                    ctrA = ctrA,
                    ctrB = ctrB,
                    savedToast = if (isHindi) "CTR% परिणाम सेव हो गए!" else "CTR% results saved!",
                )
            },
            onDeleteExperiment = { id ->
                hubViewModel.deleteExperiment(id, user.id)
            },
            onAddCompetitorFeed = { label, url ->
                liveViewModel.addTrackedFeed(
                    userId = user.id,
                    label = label,
                    rawChannelOrUrl = url,
                    invalidToast = if (isHindi) "सही UC... चैनल ID या HTTPS RSS URL डालें।" else "Enter a valid UC... channel ID or HTTPS RSS URL.",
                    addedToast = if (isHindi) "पब्लिक फ़ीड जुड़ गया! अब रिफ्रेश दबाएँ।" else "Public feed added! Tap Refresh.",
                )
            },
            onDeleteCompetitorFeed = { feedId ->
                liveViewModel.deleteTrackedFeed(feedId, user.id)
            },
            onOpenLiveIntel = { viewModel.selectTab(MainTab.LIVE_INTEL) },
            onTurnIntoVideoIdea = { headline ->
                aiViewModel.openStrategyWithTopic(headline)
                viewModel.selectTab(MainTab.AI_STUDIO)
            },
            onOpenSavedAiReport = { item ->
                aiViewModel.openSavedReport(item, strings.aiParseError)
                viewModel.selectTab(MainTab.AI_STUDIO)
            },
            onToggleUploadReminders = hubViewModel::setUploadRemindersEnabled,
            onToggleWeeklyReview = hubViewModel::setWeeklyReviewEnabled,
            onShowToast = hubViewModel::showToast,
            onConsumeToast = hubViewModel::consumeToast,
        )

        MainTab.ADMIN_CONSOLE -> AdminConsoleScreen(
            language = state.language,
            connectedYouTube = state.connectedYouTube,
            stats = AdminWorkspaceStats(
                channelSnapshotsCount = state.channelSnapshots.size,
                aiItemsCount = aiState.savedReports.size + aiState.chatMessages.size,
                calendarItemsCount = studioState.calendarEntries.size,
                abExperimentsCount = hubState.experiments.size,
                trackedFeedsCount = liveState.trackedFeeds.size,
                dailyQuotaUsed = state.dailyQuotaUsed,
            ),
            agencyLabel = state.agencyWorkspaceName,
            completedLaunchIds = state.completedLaunchIds,
            onSaveAgencyLabel = { label ->
                viewModel.setAgencyWorkspaceName(
                    label,
                    if (isHindi) "वर्कस्पेस नाम सेव हो गया!" else "Workspace label saved!",
                )
            },
            onToggleLaunchItem = viewModel::toggleLaunchCheckItem,
            onBackClick = { viewModel.selectTab(MainTab.DASHBOARD) },
        )

        MainTab.MODULES -> ModulesScreen(
            language = state.language,
            strings = strings,
            customCategories = state.customCategories,
            onAddCustomCategory = viewModel::addCustomCategory,
            onDeleteCustomCategory = viewModel::deleteCustomCategory,
        )

        MainTab.ROADMAP -> RoadmapScreen(
            language = state.language,
            strings = strings,
        )

        MainTab.PROFILE -> ProfileScreen(
            user = user,
            language = state.language,
            isDarkTheme = state.isDarkTheme,
            strings = strings,
            onLanguageSelected = viewModel::setLanguage,
            onThemeChanged = viewModel::setDarkTheme,
            onSaveProfile = { name, handle, catId ->
                viewModel.updateProfile(
                    fullName = name,
                    channelHandle = handle,
                    primaryCategoryId = catId,
                    successText = strings.profileSavedToast,
                )
            },
            onClearChannelData = {
                viewModel.clearAllChannelData(strings.docDataClearedToast)
            },
            onSignOut = viewModel::signOut,
            onDeleteAccount = {
                aiViewModel.clearAllAiHistory(user.id, strings.aiClearAllToast)
                liveViewModel.clearAllData(user.id)
                studioViewModel.clearAllCalendar(user.id)
                hubViewModel.clearAllExperiments(user.id)
                viewModel.deleteAccount()
            },
        )
    }
}
