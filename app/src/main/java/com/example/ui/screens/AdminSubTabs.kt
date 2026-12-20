package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ConnectedYouTubeState
import com.example.domain.AuditStatus
import com.example.domain.SecurityAuditEngine
import com.example.domain.SecurityCheckItem
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalStudioColors

@Composable
fun AdminOverviewTab(
    isHindi: Boolean,
    stats: AdminWorkspaceStats,
    connectedYouTube: ConnectedYouTubeState,
    agencyLabel: String,
) {
    val studio = LocalStudioColors.current
    val quotaFraction = (stats.dailyQuotaUsed.toFloat() / 10_000f).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (agencyLabel.isNotBlank()) {
            item {
                StatusPill(
                    text = if (isHindi) "एजेंसी / ब्रांड: $agencyLabel" else "Workspace: $agencyLabel",
                    containerColor = studio.infoContainer,
                    contentColor = studio.info,
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCountTile(if (isHindi) "चैनल रिपोर्ट्स" else "Channel Snapshots", stats.channelSnapshotsCount.toString(), Modifier.weight(1f))
                    StatCountTile(if (isHindi) "AI रिकॉर्ड्स" else "AI Items", stats.aiItemsCount.toString(), Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCountTile(if (isHindi) "कैलेंडर वीडियो" else "Calendar Entries", stats.calendarItemsCount.toString(), Modifier.weight(1f))
                    StatCountTile(if (isHindi) "A/B टेस्ट्स" else "A/B Experiments", stats.abExperimentsCount.toString(), Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCountTile(if (isHindi) "पब्लिक फ़ीड्स" else "Tracked Feeds", stats.trackedFeedsCount.toString(), Modifier.weight(1f))
                    StatCountTile(if (isHindi) "API कोटा उपयोग" else "Daily Quota", "${stats.dailyQuotaUsed}/10k", Modifier.weight(1f))
                }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isHindi) "YouTube API कोटा मॉनिटर (₹0 फ्री टियर)" else "YouTube API Quota Monitor (₹0 Free Tier)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    LinearProgressIndicator(
                        progress = { quotaFraction },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(100.dp)),
                    )
                    Text(
                        text = if (connectedYouTube.isConnected) {
                            if (isHindi) "कनेक्टेड: ${connectedYouTube.channelTitle} (Read-Only)"
                            else "Connected: ${connectedYouTube.channelTitle} (Read-Only)"
                        } else {
                            if (isHindi) "YouTube OAuth अभी कनेक्ट नहीं है — मैनुअल मोड उपलब्ध।"
                            else "YouTube OAuth not connected yet — manual mode available."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCountTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalStudioColors.current.subtleBorder),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AdminSecurityTab(
    isHindi: Boolean,
    checks: List<SecurityCheckItem>,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
) {
    val studio = LocalStudioColors.current
    val reportText = remember(checks, isHindi) {
        SecurityAuditEngine.formatSecurityReport(checks, isHindi)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onShare(reportText) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_share_security_btn"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "ऑडिट शेयर करें" else "Share Audit")
                }
                OutlinedButton(
                    onClick = { onCopy(reportText) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_copy_security_btn"),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHindi) "कॉपी करें" else "Copy")
                }
            }
        }

        items(checks, key = { it.id }) { item ->
            val (icon, tint, bg) = when (item.status) {
                AuditStatus.PASS -> Triple(Icons.Rounded.CheckCircle, studio.success, studio.successContainer)
                AuditStatus.INFO -> Triple(Icons.Rounded.Info, studio.info, studio.infoContainer)
                AuditStatus.WARN -> Triple(Icons.Rounded.Warning, studio.warning, studio.warningContainer)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isHindi) item.titleHi else item.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (isHindi) item.detailHi else item.detailEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill(
                        text = item.status.name,
                        containerColor = bg,
                        contentColor = tint,
                    )
                }
            }
        }
    }
}

@Composable
fun AdminPlansTab(
    isHindi: Boolean,
    agencyLabel: String,
    onSaveAgencyLabel: (String) -> Unit,
) {
    val studio = LocalStudioColors.current
    var labelInput by remember(agencyLabel) { mutableStateOf(agencyLabel) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = studio.warningContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, studio.warning.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = studio.warning)
                    Text(
                        text = if (isHindi) {
                            "पेमेंट सुरक्षा लॉक सक्रिय है। आपकी मंज़ूरी व पेमेंट गेटवे सेटअप के बिना कोई भी प्लान चार्ज नहीं होगा।"
                        } else {
                            "Payments lock is active. No billing or checkout runs until you approve and configure a real gateway."
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        item {
            PlanPreviewCard(
                title = if (isHindi) "FREE प्लान" else "FREE Plan",
                price = "₹0",
                badge = if (isHindi) "अभी चालू" else "ACTIVE",
                isActive = true,
                features = if (isHindi) {
                    "चैनल डॉक्टर, Read-Only OAuth, Gemini AI स्टूडियो, लाइव RSS, क्रिएटर स्टूडियो, A/B टेस्ट व अलर्ट्स।"
                } else {
                    "Channel Doctor, Read-Only OAuth, Gemini AI Studio, Live RSS, Creator Studio, A/B Tracker & Alerts."
                },
            )
        }
        item {
            PlanPreviewCard(
                title = if (isHindi) "CREATOR PRO (भविष्य)" else "CREATOR PRO (Future)",
                price = if (isHindi) "तय नहीं" else "TBD",
                badge = if (isHindi) "बंद" else "DISABLED",
                isActive = false,
                features = if (isHindi) {
                    "क्लाउड सिंक, मल्टी-चैनल प्रोफ़ाइल और ऑटोमैटिक ईमेल रिपोर्ट्स (मंज़ूरी के बाद)।"
                } else {
                    "Optional cloud sync, multi-channel profiles & automated digests (only after approval)."
                },
            )
        }
        item {
            PlanPreviewCard(
                title = if (isHindi) "AGENCY (भविष्य)" else "AGENCY (Future)",
                price = if (isHindi) "तय नहीं" else "TBD",
                badge = if (isHindi) "बंद" else "DISABLED",
                isActive = false,
                features = if (isHindi) {
                    "टीम सीट्स, क्लाइंट वर्कस्पेस और ब्रांडेड एक्सपोर्ट रिपोर्ट्स (मंज़ूरी के बाद)।"
                } else {
                    "Team seats, client workspaces & white-label report exports (only after approval)."
                },
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isHindi) "एजेंसी / ब्रांड वर्कस्पेस नाम (लोकल)" else "Agency / Brand Workspace Label (Local)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    OutlinedTextField(
                        value = labelInput,
                        onValueChange = { labelInput = it },
                        label = { Text(if (isHindi) "उदा. मेरा डिजिटल स्टूडियो" else "e.g. My Media Studio") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_agency_label_input"),
                    )
                    Button(
                        onClick = { onSaveAgencyLabel(labelInput) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_agency_btn"),
                    ) {
                        Text(if (isHindi) "नाम सेव करें" else "Save Workspace Label")
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanPreviewCard(
    title: String,
    price: String,
    badge: String,
    isActive: Boolean,
    features: String,
) {
    val studio = LocalStudioColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isActive) studio.success.copy(alpha = 0.55f) else studio.subtleBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("$title • $price", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                StatusPill(
                    text = badge,
                    containerColor = if (isActive) studio.successContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isActive) studio.success else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(features, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AdminLaunchTab(
    isHindi: Boolean,
    completedIds: Set<String>,
    onToggleItem: (String) -> Unit,
    onShare: (String) -> Unit,
) {
    val items = SecurityAuditEngine.defaultLaunchChecklist
    val doneCount = items.count { it.id in completedIds }
    val progress = doneCount.toFloat() / items.size.toFloat()
    val studio = LocalStudioColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (isHindi) "लॉन्च तैयारी प्रगति" else "Launch Readiness Progress",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text("$doneCount / ${items.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(100.dp)),
                    )
                }
            }
        }

        items(items, key = { it.id }) { item ->
            val checked = item.id in completedIds
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (checked) studio.success.copy(alpha = 0.4f) else studio.subtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleItem(item.id) }
                    .testTag("launch_chk_${item.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = checked, onCheckedChange = { onToggleItem(item.id) })
                    Text(
                        text = if (isHindi) item.titleHi else item.titleEn,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    val summary = buildString {
                        appendLine(if (isHindi) "ViewBoost AI — लॉन्च चेकलिस्ट ($doneCount/${items.size})" else "ViewBoost AI — Launch Checklist ($doneCount/${items.size})")
                        items.forEach {
                            val mark = if (it.id in completedIds) "[x]" else "[ ]"
                            appendLine("$mark ${if (isHindi) it.titleHi else it.titleEn}")
                        }
                    }.trim()
                    onShare(summary)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_share_launch_btn"),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isHindi) "चेकलिस्ट शेयर करें" else "Share Launch Checklist")
            }
        }
    }
}
