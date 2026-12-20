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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CreditCardOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ConnectedYouTubeState
import com.example.domain.SecurityAuditEngine
import com.example.model.AppLanguage
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalStudioColors

enum class AdminSubTab {
    OVERVIEW,
    SECURITY,
    PLANS,
    LAUNCH,
}

data class AdminWorkspaceStats(
    val channelSnapshotsCount: Int,
    val aiItemsCount: Int,
    val calendarItemsCount: Int,
    val abExperimentsCount: Int,
    val trackedFeedsCount: Int,
    val dailyQuotaUsed: Int,
)

@Composable
fun AdminConsoleScreen(
    language: AppLanguage,
    connectedYouTube: ConnectedYouTubeState,
    stats: AdminWorkspaceStats,
    agencyLabel: String,
    completedLaunchIds: Set<String>,
    onSaveAgencyLabel: (String) -> Unit,
    onToggleLaunchItem: (String) -> Unit,
    onBackClick: () -> Unit,
) {
    val isHindi = language == AppLanguage.HINDI
    val studio = LocalStudioColors.current
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(AdminSubTab.OVERVIEW) }

    val checks = remember(connectedYouTube, stats.dailyQuotaUsed) {
        SecurityAuditEngine.runChecks(
            context = context,
            connectedYouTube = connectedYouTube,
            dailyQuotaUsed = stats.dailyQuotaUsed,
            isReleaseBuild = false,
        )
    }

    val copyHelper: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ViewBoost Security Report", text))
        Toast.makeText(
            context,
            if (isHindi) "कॉपी हो गया!" else "Copied!",
            Toast.LENGTH_SHORT,
        ).show()
    }

    val shareHelper: (String) -> Unit = { text ->
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ViewBoost AI Security & Launch Summary")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(
            Intent.createChooser(intent, if (isHindi) "रिपोर्ट शेयर करें" else "Share Report"),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("admin_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isHindi) "वापस" else "Back",
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "एडमिन और सुरक्षा (Phase 7)" else "Admin & Security (Phase 7)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isHindi) "सिस्टम स्थिति, सुरक्षा ऑडिट, प्लान लॉक व लॉन्च तैयारी" else "System Health, Security Audit, Plans Lock & Launch",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusPill(
                    text = if (isHindi) "लाइव" else "Live",
                    containerColor = studio.successContainer,
                    contentColor = studio.success,
                )
            }

            // Honesty Banner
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
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = studio.success, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isHindi) {
                            "सभी आँकड़े आपके इस डिवाइस से असली गिनती हैं। आपकी मंज़ूरी तक कोई पेमेंट या चार्ज चालू नहीं है।"
                        } else {
                            "All counts reflect real local records on this device. Payments stay disabled until approved."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AdminTabChip(
                    label = if (isHindi) "स्थिति" else "Overview",
                    icon = Icons.Rounded.AdminPanelSettings,
                    selected = activeTab == AdminSubTab.OVERVIEW,
                    testTag = "admin_tab_overview",
                    onClick = { activeTab = AdminSubTab.OVERVIEW },
                    modifier = Modifier.weight(1f),
                )
                AdminTabChip(
                    label = if (isHindi) "सुरक्षा" else "Security",
                    icon = Icons.Rounded.Shield,
                    selected = activeTab == AdminSubTab.SECURITY,
                    testTag = "admin_tab_security",
                    onClick = { activeTab = AdminSubTab.SECURITY },
                    modifier = Modifier.weight(1f),
                )
                AdminTabChip(
                    label = if (isHindi) "प्लान" else "Plans",
                    icon = Icons.Rounded.CreditCardOff,
                    selected = activeTab == AdminSubTab.PLANS,
                    testTag = "admin_tab_plans",
                    onClick = { activeTab = AdminSubTab.PLANS },
                    modifier = Modifier.weight(1f),
                )
                AdminTabChip(
                    label = if (isHindi) "लॉन्च" else "Launch",
                    icon = Icons.Rounded.Checklist,
                    selected = activeTab == AdminSubTab.LAUNCH,
                    testTag = "admin_tab_launch",
                    onClick = { activeTab = AdminSubTab.LAUNCH },
                    modifier = Modifier.weight(1f),
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeTab) {
                    AdminSubTab.OVERVIEW -> AdminOverviewTab(
                        isHindi = isHindi,
                        stats = stats,
                        connectedYouTube = connectedYouTube,
                        agencyLabel = agencyLabel,
                    )
                    AdminSubTab.SECURITY -> AdminSecurityTab(
                        isHindi = isHindi,
                        checks = checks,
                        onCopy = copyHelper,
                        onShare = shareHelper,
                    )
                    AdminSubTab.PLANS -> AdminPlansTab(
                        isHindi = isHindi,
                        agencyLabel = agencyLabel,
                        onSaveAgencyLabel = onSaveAgencyLabel,
                    )
                    AdminSubTab.LAUNCH -> AdminLaunchTab(
                        isHindi = isHindi,
                        completedIds = completedLaunchIds,
                        onToggleItem = onToggleLaunchItem,
                        onShare = shareHelper,
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminTabChip(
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
