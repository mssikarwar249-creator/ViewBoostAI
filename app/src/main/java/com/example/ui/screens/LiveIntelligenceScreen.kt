package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomCategoryEntity
import com.example.data.local.LiveIntelItemEntity
import com.example.data.local.TrackedFeedEntity
import com.example.domain.FreshnessBucket
import com.example.domain.LiveIntelligenceUtils
import com.example.domain.LiveRegion
import com.example.model.AppLanguage
import com.example.model.Phase1Catalog
import com.example.ui.components.StatusPill
import com.example.ui.state.LiveFeedFilter
import com.example.ui.state.LiveIntelUiState
import com.example.ui.theme.LocalStudioColors
import java.text.DateFormat
import java.util.Date

@Composable
fun LiveIntelligenceScreen(
    language: AppLanguage,
    customCategories: List<CustomCategoryEntity>,
    liveState: LiveIntelUiState,
    onBackClick: () -> Unit,
    onSelectRegion: (LiveRegion) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectFilter: (LiveFeedFilter) -> Unit,
    onRefresh: (customLabel: String?) -> Unit,
    onAddCompetitorFeed: (label: String, channelOrUrl: String) -> Unit,
    onDeleteCompetitorFeed: (Long) -> Unit,
    onTurnIntoVideoIdea: (headline: String) -> Unit,
    onConsumeToast: () -> Unit,
) {
    val isHindi = language == AppLanguage.HINDI
    val studio = LocalStudioColors.current
    val context = LocalContext.current
    var showFeedDialog by remember { mutableStateOf(false) }

    LaunchedEffect(liveState.toastMessage) {
        val msg = liveState.toastMessage
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onConsumeToast()
        }
    }

    val allCategoryOptions = remember(customCategories, isHindi) {
        buildList {
            Phase1Catalog.categories.forEach { cat ->
                add(Triple(cat.id, if (isHindi) cat.nameHi else cat.nameEn, null as String?))
            }
            customCategories.forEach { cc ->
                add(Triple("custom_${cc.id}", cc.name, cc.name))
            }
        }
    }

    val activeCustomLabel = allCategoryOptions
        .firstOrNull { it.first == liveState.selectedCategoryId }
        ?.third

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("live_intel_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isHindi) "वापस" else "Back",
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHindi) "लाइव इंटेलिजेंस सेंटर" else "Live Intelligence Center",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (isHindi) {
                                "फ्री RSS, Google Trends और पब्लिक चैनल फ़ीड"
                            } else {
                                "Free official RSS, Google Trends & public feeds"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill(
                        text = if (isHindi) "Phase 4" else "Phase 4",
                        containerColor = studio.successContainer,
                        contentColor = studio.success,
                        icon = Icons.Rounded.TrendingUp,
                    )
                }
            }

            // Control card: Refresh + Last Checked + Tracked Feeds button
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = studio.info,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (isHindi) {
                                    "हर आइटम के साथ स्रोत, प्रकाशन तारीख़ और ताज़गी दिखती है। पुराना डेटा लाइव बताकर नहीं दिखाया जाता।"
                                } else {
                                    "Every item shows real source, publish date & freshness. Old data is never labeled live."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onRefresh(activeCustomLabel) },
                                enabled = !liveState.isRefreshing,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("live_intel_refresh_button"),
                            ) {
                                if (liveState.isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isHindi) "ताज़ा डेटा आ रहा है..." else "Fetching live...")
                                } else {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isHindi) "अभी रिफ्रेश करें" else "Refresh Live")
                                }
                            }
                            OutlinedButton(
                                onClick = { showFeedDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("live_intel_manage_feeds_button"),
                            ) {
                                Icon(Icons.Rounded.RssFeed, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${liveState.trackedFeeds.size}")
                            }
                        }

                        if (liveState.lastCheckedMillis != null) {
                            val checkedStr = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                .format(Date(liveState.lastCheckedMillis))
                            val dedupePart = if (liveState.duplicatesRemovedCount > 0) {
                                if (isHindi) " • ${liveState.duplicatesRemovedCount} डुप्लीकेट हटाए"
                                else " • ${liveState.duplicatesRemovedCount} duplicates removed"
                            } else {
                                ""
                            }
                            Text(
                                text = (if (isHindi) "अंतिम जाँच: $checkedStr" else "Last checked: $checkedStr") + dedupePart,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Region selector
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LiveRegion.entries.forEach { region ->
                        val selected = liveState.selectedRegion == region
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else studio.subtleBorder,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .clickable { onSelectRegion(region) }
                                .testTag("live_region_${region.code.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (isHindi) region.labelHi else region.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            // 35+ & Custom Category strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isHindi) "कैटेगरी (${allCategoryOptions.size})" else "Category (${allCategoryOptions.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        allCategoryOptions.forEach { (id, label, _) ->
                            val selected = liveState.selectedCategoryId == id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) studio.infoContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) studio.info else studio.subtleBorder,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectCategory(id) },
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) studio.info else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Feed Type Filter chips
            item {
                val filters = listOf(
                    LiveFeedFilter.ALL to (if (isHindi) "सभी" else "All"),
                    LiveFeedFilter.TRENDS to (if (isHindi) "ट्रेंड्स" else "Trends"),
                    LiveFeedFilter.NEWS to (if (isHindi) "न्यूज़" else "News"),
                    LiveFeedFilter.YOUTUBE to "YouTube",
                    LiveFeedFilter.COMPETITORS to (if (isHindi) "कॉम्पिटिटर" else "Competitors"),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    filters.forEach { (filter, label) ->
                        val selected = liveState.selectedFilter == filter
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .clickable { onSelectFilter(filter) }
                                .testTag("live_filter_${filter.name.lowercase()}"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            // Partial or full feed failures shown honestly
            if (liveState.failedSources.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = studio.warningContainer.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, studio.warning.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = studio.warning, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (isHindi) "कुछ स्रोत अभी लोड नहीं हुए" else "Some feeds could not be reached",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            liveState.failedSources.forEach { err ->
                                Text("• $err", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            val visible = liveState.visibleItems
            if (visible.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, studio.subtleBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RssFeed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = if (isHindi) {
                                    "अभी इस फ़िल्टर में कोई लाइव आइटम नहीं है"
                                } else {
                                    "No live items cached for this filter yet"
                                },
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = if (isHindi) {
                                    "हम कभी नकली ट्रेंड नहीं दिखाते। असली RSS/Trends लाने के लिए ऊपर 'अभी रिफ्रेश करें' दबाएँ।"
                                } else {
                                    "We never invent fake trends. Tap 'Refresh Live' above to pull verified public RSS feeds."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(visible, key = { it.id }) { item ->
                    LiveIntelCard(
                        item = item,
                        isHindi = isHindi,
                        onOpenLink = { url ->
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    if (isHindi) "लिंक खोलने के लिए ब्राउज़र नहीं मिला।" else "No browser available to open link.",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        },
                        onTurnIntoVideoIdea = { onTurnIntoVideoIdea(item.title) },
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showFeedDialog) {
        TrackedFeedsDialog(
            isHindi = isHindi,
            feeds = liveState.trackedFeeds,
            onDismiss = { showFeedDialog = false },
            onAdd = { label, url ->
                onAddCompetitorFeed(label, url)
            },
            onDelete = onDeleteCompetitorFeed,
        )
    }
}

@Composable
private fun LiveIntelCard(
    item: LiveIntelItemEntity,
    isHindi: Boolean,
    onOpenLink: (String) -> Unit,
    onTurnIntoVideoIdea: () -> Unit,
) {
    val studio = LocalStudioColors.current
    val freshness = LiveIntelligenceUtils.classifyFreshness(item.publishedAtMillis)
    val (freshLabel, freshBg, freshFg) = when (freshness) {
        FreshnessBucket.LIVE -> Triple(if (isHindi) "लाइव <6h" else "Live <6h", studio.successContainer, studio.success)
        FreshnessBucket.TODAY -> Triple(if (isHindi) "आज" else "Today", studio.infoContainer, studio.info)
        FreshnessBucket.RECENT -> Triple(if (isHindi) "हालिया" else "Recent", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
        FreshnessBucket.OLDER -> Triple(if (isHindi) "पुराना" else "Older", studio.warningContainer, studio.warning)
        FreshnessBucket.UNKNOWN -> Triple(if (isHindi) "तारीख़ अज्ञात" else "Date unknown", studio.warningContainer, studio.warning)
    }

    val pubDateStr = item.publishedAtMillis?.let {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it))
    } ?: (if (isHindi) "प्रकाशन तिथि उपलब्ध नहीं" else "Publication date unavailable")

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, studio.subtleBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    StatusPill(
                        text = freshLabel,
                        containerColor = freshBg,
                        contentColor = freshFg,
                    )
                    if (item.approxTraffic.isNotBlank()) {
                        StatusPill(
                            text = item.approxTraffic,
                            containerColor = studio.warningContainer,
                            contentColor = studio.warning,
                        )
                    }
                }
                Text(
                    text = item.sourceName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (item.summary.isNotBlank()) {
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = pubDateStr,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onOpenLink(item.articleUrl) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isHindi) "स्रोत खोलें" else "Source", maxLines = 1)
                }
                Button(
                    onClick = onTurnIntoVideoIdea,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "वीडियो आइडिया बनाएँ" else "Turn into Video Idea", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun TrackedFeedsDialog(
    isHindi: Boolean,
    feeds: List<TrackedFeedEntity>,
    onDismiss: () -> Unit,
    onAdd: (label: String, channelOrUrl: String) -> Unit,
    onDelete: (Long) -> Unit,
) {
    var label by rememberSaveable { mutableStateOf("") }
    var input by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isHindi) "पब्लिक कॉम्पिटिटर / RSS फ़ीड" else "Public Competitor / RSS Feeds")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isHindi) {
                        "किसी पब्लिक YouTube चैनल का ID (UC...) या HTTPS RSS URL जोड़ें। कोई API कोटा नहीं लगता।"
                    } else {
                        "Add a public YouTube channel ID (UC...) or HTTPS RSS URL. Zero API quota used."
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(if (isHindi) "नाम (वैकल्पिक)" else "Label (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text(if (isHindi) "UC... चैनल ID या RSS URL" else "UC... Channel ID or RSS URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        onAdd(label, input)
                        label = ""
                        input = ""
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "फ़ीड जोड़ें" else "Add Feed")
                }

                if (feeds.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    feeds.forEach { feed ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(feed.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    feed.feedUrl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(onClick = { onDelete(feed.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove feed",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "बंद करें" else "Done")
            }
        },
    )
}
