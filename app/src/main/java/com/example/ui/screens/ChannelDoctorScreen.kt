package com.example.ui.screens

import android.accounts.AccountManager
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.auth.DeviceGoogleSignInHelper
import com.example.data.local.ChannelSnapshotEntity
import com.example.data.local.ConnectedYouTubeState
import com.example.data.local.UserEntity
import com.example.data.youtube.YouTubeAuthManager
import com.example.data.youtube.YouTubeAuthStep
import com.example.domain.ChannelDoctorEngine
import com.example.domain.ChannelHealthReport
import com.example.model.AppLanguage
import com.example.model.LocalizedStrings
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalStudioColors
import java.text.DateFormat
import java.util.Date

@Composable
fun ChannelDoctorScreen(
    user: UserEntity,
    language: AppLanguage,
    strings: LocalizedStrings,
    connectedYouTube: ConnectedYouTubeState,
    deviceGoogleEmail: String,
    dailyQuotaUsed: Int,
    isYouTubeSyncing: Boolean,
    youtubeError: String?,
    snapshots: List<ChannelSnapshotEntity>,
    latestReport: ChannelHealthReport?,
    onSelectDeviceEmail: (String) -> Unit,
    onYouTubeTokenReady: (String) -> Unit,
    onYouTubeError: (String?) -> Unit,
    onDisconnectYouTube: () -> Unit,
    onSaveSnapshot: (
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
    ) -> Unit,
    onDeleteSnapshot: (Long) -> Unit,
    onClearAllData: () -> Unit,
) {
    val isHindi = language == AppLanguage.HINDI
    val studio = LocalStudioColors.current
    val context = LocalContext.current
    val authManager = remember { YouTubeAuthManager() }

    // 0 = Report, 1 = Input, 2 = History
    var activeTab by remember { mutableIntStateOf(if (snapshots.isEmpty()) 0 else 0) }
    var showClearDialog by remember { mutableStateOf(false) }

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { activityResult ->
        when (val step = authManager.handleConsentActivityResult(context, activityResult.data)) {
            is YouTubeAuthStep.TokenReady -> {
                onYouTubeTokenReady(step.accessToken)
                activeTab = 0
            }
            is YouTubeAuthStep.Failed -> {
                onYouTubeError(step.message)
            }
            is YouTubeAuthStep.NeedsConsent -> Unit
        }
    }

    val startOAuthConnect: (String?) -> Unit = { targetEmail ->
        onYouTubeError(null)
        val activity = context.findActivity()
        if (activity == null) {
            onYouTubeError("Unable to open Google authorization screen.")
        } else {
            authManager.requestReadOnlyAuthorization(
                activity = activity,
                accountEmail = targetEmail?.ifBlank { null },
            ) { step ->
                when (step) {
                    is YouTubeAuthStep.TokenReady -> {
                        onYouTubeTokenReady(step.accessToken)
                        activeTab = 0
                    }
                    is YouTubeAuthStep.NeedsConsent -> {
                        consentLauncher.launch(step.intentSenderRequest)
                    }
                    is YouTubeAuthStep.Failed -> {
                        onYouTubeError(step.message)
                    }
                }
            }
        }
    }

    val switchAccountLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME).orEmpty()
            if (email.isNotBlank()) {
                onSelectDeviceEmail(email)
                startOAuthConnect(email)
            }
        }
    }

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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.docTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = strings.docSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Read-Only YouTube OAuth Connection & Quota Monitor Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (connectedYouTube.isConnected) studio.success.copy(alpha = 0.45f) else studio.info.copy(alpha = 0.4f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPill(
                                text = if (connectedYouTube.isConnected) strings.oauthConnectedBadge else strings.oauthReadyBadge,
                                containerColor = if (connectedYouTube.isConnected) studio.successContainer else studio.infoContainer,
                                contentColor = if (connectedYouTube.isConnected) studio.success else studio.info,
                                icon = if (connectedYouTube.isConnected) Icons.Rounded.CheckCircle else Icons.Rounded.Shield,
                            )
                        }

                        if (connectedYouTube.isConnected) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = connectedYouTube.channelTitle +
                                        if (connectedYouTube.channelHandle.isNotBlank()) " (${connectedYouTube.channelHandle})" else "",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (connectedYouTube.lastSyncedAtMillis > 0L) {
                                    Text(
                                        text = "Last sync: ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(connectedYouTube.lastSyncedAtMillis))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = strings.oauthReadyBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (deviceGoogleEmail.isNotBlank()) {
                            Text(
                                text = "${strings.oauthDeviceAccountHint} $deviceGoogleEmail",
                                style = MaterialTheme.typography.labelSmall,
                                color = studio.info,
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                tint = studio.success,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${strings.oauthQuotaPrefix} $dailyQuotaUsed / 10,000 units (₹0)",
                                style = MaterialTheme.typography.labelSmall,
                                color = studio.success,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        if (isYouTubeSyncing) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = strings.oauthSyncingLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        if (!youtubeError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = youtubeError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { startOAuthConnect(deviceGoogleEmail) },
                                enabled = !isYouTubeSyncing,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("doctor_oauth_connect_button"),
                            ) {
                                Icon(
                                    imageVector = if (connectedYouTube.isConnected) Icons.Rounded.CloudSync else Icons.Rounded.Link,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (connectedYouTube.isConnected) strings.oauthSyncNowButton else strings.oauthConnectButton,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    try {
                                        switchAccountLauncher.launch(
                                            DeviceGoogleSignInHelper.createGoogleAccountChooserIntent(),
                                        )
                                    } catch (e: Exception) {
                                        onYouTubeError(e.localizedMessage ?: "Account chooser unavailable.")
                                    }
                                },
                                enabled = !isYouTubeSyncing,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("doctor_switch_account_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwitchAccount,
                                    contentDescription = strings.oauthSwitchAccountBtn,
                                    modifier = Modifier.size(18.dp),
                                )
                            }

                            if (connectedYouTube.isConnected) {
                                OutlinedButton(
                                    onClick = {
                                        authManager.clearCachedToken(context) {
                                            onDisconnectYouTube()
                                        }
                                    },
                                    enabled = !isYouTubeSyncing,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("doctor_oauth_disconnect_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LinkOff,
                                        contentDescription = strings.oauthDisconnectButton,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Report / Input / History switch
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, studio.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        DoctorTabChip(
                            label = strings.docTabReport,
                            selected = activeTab == 0,
                            testTag = "doctor_tab_report",
                            modifier = Modifier.weight(1f),
                            onClick = { activeTab = 0 },
                        )
                        DoctorTabChip(
                            label = strings.docTabInput,
                            selected = activeTab == 1,
                            testTag = "doctor_tab_input",
                            modifier = Modifier.weight(1f),
                            onClick = { activeTab = 1 },
                        )
                        DoctorTabChip(
                            label = "${strings.docTabHistory} (${snapshots.size})",
                            selected = activeTab == 2,
                            testTag = "doctor_tab_history",
                            modifier = Modifier.weight(1f),
                            onClick = { activeTab = 2 },
                        )
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    val latest = snapshots.firstOrNull()
                    if (latest == null || latestReport == null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, studio.subtleBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MedicalServices,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp),
                                    )
                                    Text(
                                        text = strings.docEmptyTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = strings.docEmptyBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    OutlinedButton(
                                        onClick = { activeTab = 1 },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Icon(Icons.Rounded.AddChart, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.docEmptyCta)
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            ChannelDoctorReportContent(
                                snapshot = latest,
                                report = latestReport,
                                isHindi = isHindi,
                                strings = strings,
                            )
                        }
                    }
                }

                1 -> {
                    item {
                        ChannelDoctorInputForm(
                            user = user,
                            latestSnapshot = snapshots.firstOrNull(),
                            isHindi = isHindi,
                            strings = strings,
                            onSubmit = { name, handle, catId, subs, tViews, tVids, v28, wh, impr, ctr, avgSec, likes, comments, uploads, titles ->
                                onSaveSnapshot(
                                    name,
                                    handle,
                                    catId,
                                    subs,
                                    tViews,
                                    tVids,
                                    v28,
                                    wh,
                                    impr,
                                    ctr,
                                    avgSec,
                                    likes,
                                    comments,
                                    uploads,
                                    titles,
                                )
                                activeTab = 0
                            },
                        )
                    }
                }

                2 -> {
                    if (snapshots.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, studio.subtleBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = strings.docHistoryEmpty,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(20.dp),
                                )
                            }
                        }
                    } else {
                        itemsIndexed(snapshots, key = { _, item -> item.id }) { index, snap ->
                            val older = snapshots.getOrNull(index + 1)
                            val deltaScore = older?.let { snap.healthScore - it.healthScore }
                            val deltaViews = older?.let { snap.views28d - it.views28d }
                            val isApi = snap.dataSource == ChannelSnapshotEntity.SOURCE_YOUTUBE_API

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, studio.subtleBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = snap.channelName,
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                            StatusPill(
                                                text = if (isApi) strings.oauthApiSourceShort else strings.docManualBadgeShort,
                                                containerColor = if (isApi) studio.successContainer else studio.infoContainer,
                                                contentColor = if (isApi) studio.success else studio.info,
                                            )
                                            StatusPill(
                                                text = "${snap.healthScore}/100",
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurface,
                                            )
                                            if (deltaScore != null) {
                                                val sign = if (deltaScore >= 0) "+" else ""
                                                StatusPill(
                                                    text = "$sign$deltaScore",
                                                    containerColor = if (deltaScore >= 0) studio.infoContainer else MaterialTheme.colorScheme.primaryContainer,
                                                    contentColor = if (deltaScore >= 0) studio.info else MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${ChannelDoctorEngine.formatCompact(snap.subscribers)} subs • ${ChannelDoctorEngine.formatCompact(snap.views28d)} views (28d)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (deltaViews != null) {
                                            val sign = if (deltaViews >= 0) "+" else ""
                                            Text(
                                                text = "Δ ${strings.dashMetricViews}: $sign${ChannelDoctorEngine.formatCompact(deltaViews)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (deltaViews >= 0) studio.success else MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        Text(
                                            text = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(snap.createdAtMillis)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteSnapshot(snap.id) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete snapshot",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            OutlinedButton(
                                onClick = { showClearDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("doctor_clear_all_button"),
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.docClearAllButton)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(strings.docClearDialogTitle) },
            text = { Text(strings.docClearDialogBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(strings.docClearConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(strings.profileCancelButton)
                }
            },
        )
    }
}

@Composable
private fun DoctorTabChip(
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
