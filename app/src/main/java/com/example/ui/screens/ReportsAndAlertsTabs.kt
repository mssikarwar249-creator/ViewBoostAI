package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AiHistoryEntity
import com.example.data.local.ChannelSnapshotEntity
import com.example.data.local.ContentCalendarEntity
import com.example.data.notifications.GrowthNotifier
import com.example.domain.ChannelDoctorEngine
import com.example.domain.GrowthHubUtils
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalStudioColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsHubTab(
    isHindi: Boolean,
    channelSnapshots: List<ChannelSnapshotEntity>,
    aiReports: List<AiHistoryEntity>,
    onCopyReport: (String) -> Unit,
    onShareReport: (String) -> Unit,
    onOpenAiReport: (AiHistoryEntity) -> Unit,
) {
    val studio = LocalStudioColors.current
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.US) }
    val shareSummary = remember(channelSnapshots, aiReports, isHindi) {
        GrowthHubUtils.formatShareableReport(
            channelSnapshot = channelSnapshots.firstOrNull(),
            aiReports = aiReports,
            isHindi = isHindi,
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.info.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHindi) "शेयर करने योग्य ग्रोथ समरी" else "Shareable Growth Summary",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = shareSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onShareReport(shareSummary) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("report_share_button"),
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "शेयर करें" else "Share")
                        }
                        OutlinedButton(
                            onClick = { onCopyReport(shareSummary) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("report_copy_button"),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "कॉपी करें" else "Copy")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = if (isHindi) "चैनल डॉक्टर रिपोर्ट्स (${channelSnapshots.size})" else "Channel Doctor Reports (${channelSnapshots.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        if (channelSnapshots.isEmpty()) {
            item {
                Text(
                    text = if (isHindi) "अभी कोई चैनल रिपोर्ट सेव नहीं है।" else "No channel snapshots saved yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(channelSnapshots.take(6), key = { "snap_${it.id}" }) { snap ->
                val isApi = snap.dataSource == ChannelSnapshotEntity.SOURCE_YOUTUBE_API
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.MedicalServices, contentDescription = null, tint = studio.success)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(snap.channelName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${ChannelDoctorEngine.formatCompact(snap.subscribers)} subs • ${dateFmt.format(Date(snap.createdAtMillis))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusPill(
                            text = "${snap.healthScore}/100 • ${if (isApi) "API" else if (isHindi) "मैनुअल" else "Manual"}",
                            containerColor = studio.successContainer,
                            contentColor = studio.success,
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = if (isHindi) "सेव्ड AI रिपोर्ट्स (${aiReports.size})" else "Saved AI Reports (${aiReports.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
        }
        if (aiReports.isEmpty()) {
            item {
                Text(
                    text = if (isHindi) "अभी कोई AI रिपोर्ट सेव नहीं है।" else "No AI reports saved yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(aiReports, key = { "ai_${it.id}" }) { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.subtleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAiReport(item) }
                        .testTag("hub_open_ai_report_${item.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = studio.info)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = dateFmt.format(Date(item.createdAtMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusPill(
                            text = if (item.recordType == AiHistoryEntity.TYPE_VIDEO_DOCTOR) {
                                if (isHindi) "वीडियो" else "Audit"
                            } else {
                                if (isHindi) "प्लान" else "Plan"
                            },
                            containerColor = studio.infoContainer,
                            contentColor = studio.info,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlertsHubTab(
    isHindi: Boolean,
    uploadRemindersEnabled: Boolean,
    weeklyReviewEnabled: Boolean,
    calendarEntries: List<ContentCalendarEntity>,
    onToggleUploadReminders: (Boolean) -> Unit,
    onToggleWeeklyReview: (Boolean) -> Unit,
    onShowToast: (String) -> Unit,
) {
    val context = LocalContext.current
    val studio = LocalStudioColors.current
    var hasPermission by remember { mutableStateOf(GrowthNotifier.hasNotificationPermission(context)) }
    val upcomingCount = remember(calendarEntries) {
        calendarEntries.count { it.status != ContentCalendarEntity.STATUS_PUBLISHED }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (!granted) {
            onShowToast(
                if (isHindi) "नोटिफ़िकेशन अनुमति नहीं मिली। आप बाद में चालू कर सकते हैं।"
                else "Notification permission denied. You can enable it anytime.",
            )
        }
    }

    fun requestIfNeededThen(action: () -> Unit) {
        if (GrowthNotifier.hasNotificationPermission(context)) {
            hasPermission = true
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onShowToast(
                if (isHindi) "सिस्टम सेटिंग्स में नोटिफ़िकेशन चालू करें।" else "Enable notifications in system settings.",
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (hasPermission) studio.success.copy(alpha = 0.45f) else studio.warning.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = if (hasPermission) studio.success else studio.warning,
                            )
                            Text(
                                text = if (isHindi) "नोटिफ़िकेशन स्थिति" else "Notification Status",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        StatusPill(
                            text = if (hasPermission) {
                                if (isHindi) "अनुमति चालू" else "Enabled"
                            } else {
                                if (isHindi) "बंद" else "Not Enabled"
                            },
                            containerColor = if (hasPermission) studio.successContainer else studio.warningContainer,
                            contentColor = if (hasPermission) studio.success else studio.warning,
                        )
                    }
                    Text(
                        text = if (isHindi) {
                            "आपके कैलेंडर में अभी $upcomingCount आगामी वीडियो हैं।"
                        } else {
                            "You currently have $upcomingCount upcoming videos in your Content Calendar."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        OutlinedButton(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("alerts_enable_permission_btn"),
                        ) {
                            Text(if (isHindi) "नोटिफ़िकेशन अनुमति दें" else "Grant Notification Permission")
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AlertToggleRow(
                        title = if (isHindi) "अपलोड कैलेंडर रिमाइंडर" else "Upload Calendar Reminders",
                        subtitle = if (isHindi) "शेड्यूल की गई वीडियो चेकलिस्ट के लिए अलर्ट।" else "Opt-in reminders for your scheduled uploads.",
                        checked = uploadRemindersEnabled,
                        testTag = "alerts_toggle_upload",
                        onCheckedChange = { enable ->
                            if (enable) {
                                requestIfNeededThen { onToggleUploadReminders(true) }
                            } else {
                                onToggleUploadReminders(false)
                            }
                        },
                    )
                    AlertToggleRow(
                        title = if (isHindi) "साप्ताहिक ग्रोथ रिव्यू" else "Weekly Growth Review",
                        subtitle = if (isHindi) "हर हफ्ते चैनल डॉक्टर और A/B टेस्ट जाँचने की याद।" else "Prompt to review Channel Doctor & A/B tests weekly.",
                        checked = weeklyReviewEnabled,
                        testTag = "alerts_toggle_weekly",
                        onCheckedChange = { enable ->
                            if (enable) {
                                requestIfNeededThen { onToggleWeeklyReview(true) }
                            } else {
                                onToggleWeeklyReview(false)
                            }
                        },
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    requestIfNeededThen {
                        val sent = GrowthNotifier.sendReminderNotification(
                            context = context,
                            title = if (isHindi) "ViewBoost AI रिमाइंडर" else "ViewBoost AI Reminder",
                            body = if (isHindi) {
                                "कैलेंडर में $upcomingCount वीडियो बाकी हैं। आज एक छोटा कदम बढ़ाएँ!"
                            } else {
                                "$upcomingCount upcoming videos in your Content Calendar. Keep your momentum!"
                            },
                            isTest = true,
                        )
                        onShowToast(
                            if (sent) {
                                if (isHindi) "टेस्ट नोटिफ़िकेशन भेज दिया गया!" else "Test notification sent!"
                            } else {
                                if (isHindi) "नोटिफ़िकेशन नहीं भेजा जा सका।" else "Could not send notification."
                            },
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("alerts_send_test_btn"),
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isHindi) "टेस्ट नोटिफ़िकेशन अभी भेजें" else "Send Test Notification Now")
            }
        }
    }
}

@Composable
private fun AlertToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
