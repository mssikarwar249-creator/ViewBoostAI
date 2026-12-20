package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.live.FeedFetchOutcome
import com.example.data.live.LiveRssClient
import com.example.data.local.LiveIntelItemEntity
import com.example.data.local.LiveIntelRepository
import com.example.data.local.TrackedFeedEntity
import com.example.domain.LiveIntelligenceUtils
import com.example.domain.LiveRegion
import com.example.model.AppLanguage
import com.example.model.Phase1Catalog
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LiveFeedFilter {
    ALL,
    TRENDS,
    NEWS,
    YOUTUBE,
    COMPETITORS,
}

data class LiveIntelUiState(
    val selectedRegion: LiveRegion = LiveRegion.INDIA,
    val selectedCategoryId: String = "technology",
    val selectedFilter: LiveFeedFilter = LiveFeedFilter.ALL,
    val cachedItems: List<LiveIntelItemEntity> = emptyList(),
    val trackedFeeds: List<TrackedFeedEntity> = emptyList(),
    val isRefreshing: Boolean = false,
    val lastCheckedMillis: Long? = null,
    val duplicatesRemovedCount: Int = 0,
    val failedSources: List<String> = emptyList(),
    val toastMessage: String? = null,
) {
    val visibleItems: List<LiveIntelItemEntity>
        get() = cachedItems.filter { item ->
            val scopeMatches = item.regionCode == selectedRegion.code &&
                (item.categoryId == selectedCategoryId ||
                    item.feedType == LiveIntelItemEntity.TYPE_TRENDS ||
                    item.feedType == LiveIntelItemEntity.TYPE_YOUTUBE ||
                    item.feedType == LiveIntelItemEntity.TYPE_COMPETITOR)
            val filterMatches = when (selectedFilter) {
                LiveFeedFilter.ALL -> true
                LiveFeedFilter.TRENDS -> item.feedType == LiveIntelItemEntity.TYPE_TRENDS
                LiveFeedFilter.NEWS -> item.feedType == LiveIntelItemEntity.TYPE_NEWS
                LiveFeedFilter.YOUTUBE -> item.feedType == LiveIntelItemEntity.TYPE_YOUTUBE
                LiveFeedFilter.COMPETITORS -> item.feedType == LiveIntelItemEntity.TYPE_COMPETITOR
            }
            scopeMatches && filterMatches
        }
}

private data class LiveTransientState(
    val selectedRegion: LiveRegion = LiveRegion.INDIA,
    val selectedCategoryId: String = "technology",
    val selectedFilter: LiveFeedFilter = LiveFeedFilter.ALL,
    val categoryInitialized: Boolean = false,
    val isRefreshing: Boolean = false,
    val lastCheckedMillis: Long? = null,
    val duplicatesRemovedCount: Int = 0,
    val failedSources: List<String> = emptyList(),
    val toastMessage: String? = null,
)

class LiveIntelViewModel(
    private val repository: LiveIntelRepository,
    private val rssClient: LiveRssClient = LiveRssClient(),
) : ViewModel() {

    private val transientState = MutableStateFlow(LiveTransientState())

    val uiState: StateFlow<LiveIntelUiState> = combine(
        repository.itemsForCurrentUser,
        repository.trackedFeedsForCurrentUser,
        transientState,
    ) { items, feeds, transient ->
        val newestFetched = items.maxOfOrNull { it.fetchedAtMillis }
        LiveIntelUiState(
            selectedRegion = transient.selectedRegion,
            selectedCategoryId = transient.selectedCategoryId,
            selectedFilter = transient.selectedFilter,
            cachedItems = items,
            trackedFeeds = feeds,
            isRefreshing = transient.isRefreshing,
            lastCheckedMillis = transient.lastCheckedMillis ?: newestFetched,
            duplicatesRemovedCount = transient.duplicatesRemovedCount,
            failedSources = transient.failedSources,
            toastMessage = transient.toastMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LiveIntelUiState(),
    )

    fun initializeDefaultCategory(categoryId: String) {
        if (!transientState.value.categoryInitialized && categoryId.isNotBlank()) {
            transientState.update {
                it.copy(selectedCategoryId = categoryId, categoryInitialized = true)
            }
        }
    }

    fun selectRegion(region: LiveRegion) {
        transientState.update { it.copy(selectedRegion = region) }
    }

    fun selectCategory(categoryId: String) {
        transientState.update { it.copy(selectedCategoryId = categoryId, categoryInitialized = true) }
    }

    fun selectFilter(filter: LiveFeedFilter) {
        transientState.update { it.copy(selectedFilter = filter) }
    }

    fun consumeToast() {
        transientState.update { it.copy(toastMessage = null) }
    }

    fun refreshLiveIntel(
        userId: Long,
        language: AppLanguage,
        customCategoryLabel: String? = null,
        refreshedToast: String,
    ) {
        if (transientState.value.isRefreshing) return
        val region = transientState.value.selectedRegion
        val categoryId = transientState.value.selectedCategoryId
        val categoryQuery = customCategoryLabel?.takeIf { it.isNotBlank() }
            ?: Phase1Catalog.findCategoryName(categoryId, isHindi = false)
        val trackedFeeds = uiState.value.trackedFeeds

        viewModelScope.launch {
            transientState.update { it.copy(isRefreshing = true, failedSources = emptyList()) }
            val now = System.currentTimeMillis()
            val outcomes: List<FeedFetchOutcome> = coroutineScope {
                val jobs = buildList {
                    add(
                        async {
                            rssClient.fetchFeed(
                                sourceLabel = "Google Trends (${region.code})",
                                feedUrl = rssClient.buildGoogleTrendsUrl(region),
                                feedType = LiveIntelItemEntity.TYPE_TRENDS,
                                maxItems = 12,
                            )
                        },
                    )
                    add(
                        async {
                            rssClient.fetchFeed(
                                sourceLabel = "Google News ($categoryQuery)",
                                feedUrl = rssClient.buildGoogleNewsCategoryUrl(categoryQuery, region, language.code),
                                feedType = LiveIntelItemEntity.TYPE_NEWS,
                                maxItems = 12,
                            )
                        },
                    )
                    add(
                        async {
                            rssClient.fetchFeed(
                                sourceLabel = "YouTube Official Blog",
                                feedUrl = rssClient.buildYouTubeOfficialBlogUrl(),
                                feedType = LiveIntelItemEntity.TYPE_YOUTUBE,
                                maxItems = 8,
                            )
                        },
                    )
                    trackedFeeds.forEach { feed ->
                        add(
                            async {
                                rssClient.fetchFeed(
                                    sourceLabel = feed.label,
                                    feedUrl = feed.feedUrl,
                                    feedType = LiveIntelItemEntity.TYPE_COMPETITOR,
                                    maxItems = 8,
                                )
                            },
                        )
                    }
                }
                jobs.awaitAll()
            }

            val failed = outcomes.filter { it.errorMessage != null }
                .map { "${it.sourceLabel}: ${it.errorMessage}" }

            val allRaw = outcomes.flatMap { it.items }
            val seenKeys = mutableSetOf<String>()
            var duplicates = 0
            val dedupedEntities = buildList {
                allRaw
                    .sortedByDescending { it.publishedAtMillis ?: 0L }
                    .forEach { item ->
                        val key = LiveIntelligenceUtils.normalizeDedupeKey(item.title, item.articleUrl)
                        if (seenKeys.add(key)) {
                            add(
                                LiveIntelItemEntity(
                                    ownerUserId = userId,
                                    regionCode = region.code,
                                    categoryId = categoryId,
                                    feedType = item.feedType,
                                    title = item.title,
                                    summary = item.summary,
                                    articleUrl = item.articleUrl,
                                    sourceName = item.sourceName,
                                    sourceUrl = item.sourceUrl,
                                    approxTraffic = item.approxTraffic,
                                    publishedAtMillis = item.publishedAtMillis,
                                    fetchedAtMillis = now,
                                    dedupeKey = key,
                                ),
                            )
                        } else {
                            duplicates++
                        }
                    }
            }

            if (dedupedEntities.isNotEmpty()) {
                repository.replaceScopeItems(
                    userId = userId,
                    regionCode = region.code,
                    categoryId = categoryId,
                    items = dedupedEntities,
                )
            }

            transientState.update {
                it.copy(
                    isRefreshing = false,
                    lastCheckedMillis = now,
                    duplicatesRemovedCount = duplicates,
                    failedSources = failed,
                    toastMessage = if (dedupedEntities.isNotEmpty()) refreshedToast else null,
                )
            }
        }
    }

    fun addTrackedFeed(
        userId: Long,
        label: String,
        rawChannelOrUrl: String,
        invalidToast: String,
        addedToast: String,
    ) {
        val resolved = LiveIntelligenceUtils.resolveCompetitorFeedUrl(rawChannelOrUrl)
        if (resolved == null) {
            transientState.update { it.copy(toastMessage = invalidToast) }
            return
        }
        viewModelScope.launch {
            repository.addTrackedFeed(
                userId = userId,
                label = label.trim().ifBlank { "Public YouTube Feed" },
                feedUrl = resolved,
            )
            transientState.update { it.copy(toastMessage = addedToast) }
        }
    }

    fun deleteTrackedFeed(id: Long, userId: Long) {
        viewModelScope.launch {
            repository.deleteTrackedFeed(id, userId)
        }
    }

    fun clearAllData(userId: Long) {
        viewModelScope.launch {
            repository.clearAllForUser(userId)
            transientState.update {
                it.copy(
                    lastCheckedMillis = null,
                    duplicatesRemovedCount = 0,
                    failedSources = emptyList(),
                )
            }
        }
    }

    companion object {
        fun factory(repository: LiveIntelRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LiveIntelViewModel(repository) as T
                }
            }
    }
}
