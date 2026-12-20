package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AbExperimentEntity
import com.example.data.local.AiHistoryEntity
import com.example.data.local.ChannelSnapshotEntity
import com.example.data.local.ContentCalendarEntity
import com.example.data.local.LiveIntelItemEntity
import com.example.data.local.TrackedFeedEntity
import com.example.model.AppLanguage
import com.example.ui.components.StatusPill
import com.example.ui.state.GrowthHubSubTab
import com.example.ui.state.GrowthHubUiState
import com.example.ui.theme.LocalStudioColors

@Composable
fun GrowthHubScreen(
    language: AppLanguage,
    hubState: GrowthHubUiState,
    channelSnapshots: List<ChannelSnapshotEntity>,
    aiReports: List<AiHistoryEntity>,
    trackedFeeds: List<TrackedFeedEntity>,
    cachedIntelItems: List<LiveIntelItemEntity>,
    calendarEntries: List<ContentCalendarEntity>,
    onBackClick: () -> Unit,
    onSelectSubTab: (GrowthHubSubTab) -> Unit,
    onCreateExperiment: (title: String, type: String, variantA: String, variantB: String, hypothesis: String) -> Unit,
    onCycleExperimentStatus: (AbExperimentEntity) -> Unit,
    onSaveExperimentResults: (AbExperimentEntity, Double?, Double?) -> Unit,
    onDeleteExperiment: (Long) -> Unit,
    onAddCompetitorFeed: (label: String, channelOrUrl: String) -> Unit,
    onDeleteCompetitorFeed: (Long) -> Unit,
    onOpenLiveIntel: () -> Unit,
    onTurnIntoVideoIdea: (String) -> Unit,
    onOpenSavedAiReport: (AiHistoryEntity) -> Unit,
    onToggleUploadReminders: (Boolean) -> Unit,
    onToggleWeeklyReview: (Boolean) -> Unit,
    onShowToast: (String) -> Unit,
    onConsumeToast: () -> Unit,
) {
    val isHindi = language == AppLanguage.HINDI
    val studio = LocalStudioColors.current
    val context = LocalContext.current

    LaunchedEffect(hubState.toastMessage) {
        val msg = hubState.toastMessage
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onConsumeToast()
        }
    }

    val copyHelper: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ViewBoost Report", text))
        onShowToast(if (isHindi) "रिपोर्ट कॉपी हो गई!" else "Report copied!")
    }

    val shareHelper: (String) -> Unit = { text ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ViewBoost AI Growth Report")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(
                sendIntent,
                if (isHindi) "रिपोर्ट शेयर करें" else "Share Growth Report",
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("growth_hub_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isHindi) "वापस" else "Back",
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "ग्रोथ हब (Phase 6)" else "Growth Hub (Phase 6)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isHindi) {
                            "A/B टेस्ट, पब्लिक कॉम्पिटिटर्स, रिपोर्ट्स व अलर्ट्स"
                        } else {
                            "A/B Tests, Public Competitors, Reports & Alerts"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusPill(
                    text = if (isHindi) "लाइव" else "Live",
                    containerColor = studio.infoContainer,
                    contentColor = studio.info,
                )
            }

            // Honesty strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
                            "कॉम्पिटिटर्स का सिर्फ़ पब्लिक फ़ीड डेटा। A/B परिणाम आपके असली CTR% पर आधारित और नोटिफ़िकेशन आपकी अनुमति से ही।"
                        } else {
                            "Public competitor feeds only. A/B outcomes use your real CTR% inputs & alerts are strictly opt-in."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 4 sub-tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HubSubTabChip(
                    label = if (isHindi) "A/B टेस्ट" else "A/B",
                    icon = Icons.Rounded.CompareArrows,
                    selected = hubState.activeSubTab == GrowthHubSubTab.AB_TEST,
                    testTag = "hub_tab_ab",
                    onClick = { onSelectSubTab(GrowthHubSubTab.AB_TEST) },
                    modifier = Modifier.weight(1f),
                )
                HubSubTabChip(
                    label = if (isHindi) "कॉम्पिटिटर" else "Rivals",
                    icon = Icons.Rounded.Groups,
                    selected = hubState.activeSubTab == GrowthHubSubTab.COMPETITORS,
                    testTag = "hub_tab_competitors",
                    onClick = { onSelectSubTab(GrowthHubSubTab.COMPETITORS) },
                    modifier = Modifier.weight(1f),
                )
                HubSubTabChip(
                    label = if (isHindi) "रिपोर्ट्स" else "Reports",
                    icon = Icons.Rounded.Summarize,
                    selected = hubState.activeSubTab == GrowthHubSubTab.REPORTS,
                    testTag = "hub_tab_reports",
                    onClick = { onSelectSubTab(GrowthHubSubTab.REPORTS) },
                    modifier = Modifier.weight(1f),
                )
                HubSubTabChip(
                    label = if (isHindi) "अलर्ट्स" else "Alerts",
                    icon = Icons.Rounded.NotificationsActive,
                    selected = hubState.activeSubTab == GrowthHubSubTab.ALERTS,
                    testTag = "hub_tab_alerts",
                    onClick = { onSelectSubTab(GrowthHubSubTab.ALERTS) },
                    modifier = Modifier.weight(1f),
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (hubState.activeSubTab) {
                    GrowthHubSubTab.AB_TEST -> AbTestingTab(
                        isHindi = isHindi,
                        experiments = hubState.experiments,
                        onCreateExperiment = onCreateExperiment,
                        onCycleStatus = onCycleExperimentStatus,
                        onSaveResults = onSaveExperimentResults,
                        onDeleteExperiment = onDeleteExperiment,
                    )

                    GrowthHubSubTab.COMPETITORS -> CompetitorsHubTab(
                        isHindi = isHindi,
                        trackedFeeds = trackedFeeds,
                        cachedItems = cachedIntelItems,
                        onAddFeed = onAddCompetitorFeed,
                        onDeleteFeed = onDeleteCompetitorFeed,
                        onOpenLiveIntel = onOpenLiveIntel,
                        onTurnIntoIdea = onTurnIntoVideoIdea,
                    )

                    GrowthHubSubTab.REPORTS -> ReportsHubTab(
                        isHindi = isHindi,
                        channelSnapshots = channelSnapshots,
                        aiReports = aiReports,
                        onCopyReport = copyHelper,
                        onShareReport = shareHelper,
                        onOpenAiReport = onOpenSavedAiReport,
                    )

                    GrowthHubSubTab.ALERTS -> AlertsHubTab(
                        isHindi = isHindi,
                        uploadRemindersEnabled = hubState.uploadRemindersEnabled,
                        weeklyReviewEnabled = hubState.weeklyReviewEnabled,
                        calendarEntries = calendarEntries,
                        onToggleUploadReminders = onToggleUploadReminders,
                        onToggleWeeklyReview = onToggleWeeklyReview,
                        onShowToast = onShowToast,
                    )
                }
            }
        }
    }
}

@Composable
private fun HubSubTabChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) MaterialTheme.colorScheme.primary else LocalStudioColors.current.subtleBorder

    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
