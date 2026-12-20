package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SmartDisplay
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
import com.example.data.local.AiHistoryEntity
import com.example.data.local.ChannelSnapshotEntity
import com.example.data.local.UserEntity
import com.example.model.AppLanguage
import com.example.model.LocalizedStrings
import com.example.ui.components.StatusPill
import com.example.ui.state.AiStudioSubTab
import com.example.ui.state.AiStudioUiState
import com.example.ui.theme.LocalStudioColors
import java.text.DateFormat
import java.util.Date

@Composable
fun AiStudioScreen(
    user: UserEntity,
    latestSnapshot: ChannelSnapshotEntity?,
    language: AppLanguage,
    strings: LocalizedStrings,
    aiState: AiStudioUiState,
    onSelectSubTab: (AiStudioSubTab) -> Unit,
    onSendChat: (String) -> Unit,
    onClearChat: () -> Unit,
    onAttachThumbnail: (Uri) -> Unit,
    onRemoveThumbnail: () -> Unit,
    onRunVideoAudit: (title: String, desc: String, script: String, tags: String) -> Unit,
    onRunStrategy: (topic: String, goal: String, format: String) -> Unit,
    onOpenSavedReport: (AiHistoryEntity) -> Unit,
    onDeleteSavedItem: (Long) -> Unit,
    onConsumePendingStrategyTopic: () -> Unit,
    onConsumeToast: () -> Unit,
) {
    val context = LocalContext.current
    val studio = LocalStudioColors.current

    LaunchedEffect(aiState.toastMessage) {
        val msg = aiState.toastMessage
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onConsumeToast()
        }
    }

    val copyHelper: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ViewBoost AI", text))
        Toast.makeText(context, strings.aiCopiedToast, Toast.LENGTH_SHORT).show()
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = strings.aiTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = strings.aiSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(
                    text = strings.aiLiveBadge,
                    containerColor = studio.successContainer,
                    contentColor = studio.success,
                    icon = Icons.Rounded.AutoAwesome,
                )
            }

            // Compact honesty notice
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
                        text = strings.aiHonestyBanner,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Sub-tab segmented row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AiSubTabChip(
                    label = strings.aiTabChat,
                    icon = Icons.Rounded.Forum,
                    selected = aiState.activeSubTab == AiStudioSubTab.CHAT,
                    testTag = "ai_tab_chat",
                    onClick = { onSelectSubTab(AiStudioSubTab.CHAT) },
                    modifier = Modifier.weight(1f),
                )
                AiSubTabChip(
                    label = strings.aiTabVideo,
                    icon = Icons.Rounded.SmartDisplay,
                    selected = aiState.activeSubTab == AiStudioSubTab.VIDEO_DOCTOR,
                    testTag = "ai_tab_video",
                    onClick = { onSelectSubTab(AiStudioSubTab.VIDEO_DOCTOR) },
                    modifier = Modifier.weight(1f),
                )
                AiSubTabChip(
                    label = strings.aiTabStrategy,
                    icon = Icons.Rounded.RocketLaunch,
                    selected = aiState.activeSubTab == AiStudioSubTab.STRATEGY,
                    testTag = "ai_tab_strategy",
                    onClick = { onSelectSubTab(AiStudioSubTab.STRATEGY) },
                    modifier = Modifier.weight(1f),
                )
                AiSubTabChip(
                    label = strings.aiTabSaved,
                    icon = Icons.Rounded.BookmarkBorder,
                    selected = aiState.activeSubTab == AiStudioSubTab.SAVED,
                    testTag = "ai_tab_saved",
                    onClick = { onSelectSubTab(AiStudioSubTab.SAVED) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (aiState.activeSubTab) {
                    AiStudioSubTab.CHAT -> AiChatTab(
                        language = language,
                        strings = strings,
                        hasChannelSnapshot = latestSnapshot != null,
                        messages = aiState.chatMessages,
                        chatState = aiState.chatState,
                        onSendMessage = onSendChat,
                        onClearChat = onClearChat,
                        onCopy = copyHelper,
                    )

                    AiStudioSubTab.VIDEO_DOCTOR -> VideoDoctorTab(
                        language = language,
                        strings = strings,
                        videoState = aiState.videoDoctorState,
                        selectedThumbnail = aiState.selectedThumbnail,
                        onAttachThumbnail = onAttachThumbnail,
                        onRemoveThumbnail = onRemoveThumbnail,
                        onRunAudit = onRunVideoAudit,
                        onCopy = copyHelper,
                    )

                    AiStudioSubTab.STRATEGY -> GrowthStrategyTab(
                        language = language,
                        strings = strings,
                        strategyState = aiState.strategyState,
                        prefillTopic = aiState.pendingStrategyTopic,
                        onConsumePrefillTopic = onConsumePendingStrategyTopic,
                        onGenerate = onRunStrategy,
                        onCopy = copyHelper,
                    )

                    AiStudioSubTab.SAVED -> AiSavedHistoryTab(
                        strings = strings,
                        reports = aiState.savedReports,
                        onOpen = onOpenSavedReport,
                        onDelete = { onDeleteSavedItem(it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun AiSubTabChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fg = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else LocalStudioColors.current.subtleBorder

    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp),
            )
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

@Composable
private fun AiSavedHistoryTab(
    strings: LocalizedStrings,
    reports: List<AiHistoryEntity>,
    onOpen: (AiHistoryEntity) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val studio = LocalStudioColors.current
    if (reports.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.BookmarkBorder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(40.dp),
                )
                Text(
                    text = strings.aiSavedEmpty,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(reports, key = { it.id }) { item ->
            val isVideo = item.recordType == AiHistoryEntity.TYPE_VIDEO_DOCTOR
            val dateText = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(Date(item.createdAtMillis))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpen(item) }
                    .testTag("ai_saved_item_${item.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isVideo) studio.infoContainer else studio.successContainer,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isVideo) Icons.Rounded.SmartDisplay else Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            tint = if (isVideo) studio.info else studio.success,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${if (isVideo) strings.aiTabVideo else strings.aiTabStrategy} • $dateText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = { onDelete(item.id) },
                        modifier = Modifier.testTag("ai_saved_delete_${item.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete report",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
