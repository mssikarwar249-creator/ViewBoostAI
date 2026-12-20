package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChannelSnapshotEntity
import com.example.data.local.UserEntity
import com.example.domain.ChannelDoctorEngine
import com.example.model.AppLanguage
import com.example.model.LocalizedStrings
import com.example.model.Phase1Catalog
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.MetricPlaceholderTile
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalStudioColors

@Composable
fun DashboardScreen(
    user: UserEntity,
    latestSnapshot: ChannelSnapshotEntity?,
    language: AppLanguage,
    strings: LocalizedStrings,
    onLanguageSelected: (AppLanguage) -> Unit,
    onOpenAiStudioClick: () -> Unit,
    onOpenLiveIntelClick: () -> Unit,
    onOpenCreatorStudioClick: () -> Unit,
    onOpenGrowthHubClick: () -> Unit,
    onOpenAdminClick: () -> Unit,
    onOpenDoctorClick: () -> Unit,
    onOpenRoadmapClick: () -> Unit,
    onOpenModulesClick: () -> Unit,
) {
    val isHindi = language == AppLanguage.HINDI
    val studio = LocalStudioColors.current
    val firstName = user.fullName.substringBefore(' ').ifBlank { user.fullName }
    val categoryLabel = Phase1Catalog.findCategoryName(user.primaryCategoryId, isHindi)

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Welcome banner with generated artwork
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF131A26),
                    border = BorderStroke(1.dp, studio.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dashboard_banner_1797792420891),
                            contentDescription = "Dashboard studio banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(22.dp)),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xD8111824), Color(0x66111824)),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(
                                            text = strings.phase1Badge,
                                            containerColor = studio.successContainer,
                                            contentColor = studio.success,
                                        )
                                        StatusPill(
                                            text = categoryLabel,
                                            containerColor = Color(0x33FFFFFF),
                                            contentColor = Color.White,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${strings.dashGreetingPrefix} $firstName",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = if (user.channelHandle.isNotBlank()) {
                                            "${user.channelHandle} • ${strings.dashSubtitle}"
                                        } else {
                                            strings.dashSubtitle
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFD1DCEB),
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                LanguageTogglePill(
                                    selectedLanguage = language,
                                    onSelect = onLanguageSelected,
                                )
                            }
                        }
                    }
                }
            }

            // Phase 3 Gemini AI Studio Live Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.info.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(studio.infoContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = studio.info,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.aiDashBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = strings.aiDashBannerBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onOpenAiStudioClick,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("dashboard_open_ai_studio_cta"),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.aiDashOpenBtn, maxLines = 1)
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onOpenRoadmapClick)
                                    .testTag("dashboard_open_roadmap_cta"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.Timeline, contentDescription = strings.viewAllRoadmap, modifier = Modifier.size(16.dp))
                                    Text(if (isHindi) "रोडमैप" else "Plan", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Phase 4 Live Intelligence Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.success.copy(alpha = 0.48f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenLiveIntelClick)
                            .padding(16.dp)
                            .testTag("dashboard_open_live_intel_cta"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(studio.successContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = studio.success,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "Phase 4 • लाइव ट्रेंड और RSS" else "Phase 4 • Live Trends & RSS",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isHindi) {
                                    "भारत/ग्लोबल Google Trends, 35+ कैटेगरी न्यूज़ व पब्लिक कॉम्पिटिटर फ़ीड।"
                                } else {
                                    "India/Global Google Trends, 35+ category news & public competitor feeds."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isHindi) "लाइव इंटेलिजेंस खोलें" else "Open Live Intelligence",
                            tint = studio.success,
                        )
                    }
                }
            }

            // Phase 5 Creator Studio Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.warning.copy(alpha = 0.48f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenCreatorStudioClick)
                            .padding(16.dp)
                            .testTag("dashboard_open_creator_studio_cta"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(studio.warningContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = studio.warning,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "Phase 5 • क्रिएटर स्टूडियो" else "Phase 5 • Creator Studio",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isHindi) {
                                    "SEO पैक, स्क्रिप्ट क्वालिटी जाँच, थंबनेल कॉन्सेप्ट प्रीव्यू व अपलोड कैलेंडर।"
                                } else {
                                    "SEO pack, script quality audit, thumbnail concept mockups & upload calendar."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isHindi) "क्रिएटर स्टूडियो खोलें" else "Open Creator Studio",
                            tint = studio.warning,
                        )
                    }
                }
            }

            // Phase 6 Growth Hub Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenGrowthHubClick)
                            .padding(16.dp)
                            .testTag("dashboard_open_growth_hub_cta"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CompareArrows,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "Phase 6 • ग्रोथ हब" else "Phase 6 • Growth Hub",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isHindi) {
                                    "A/B टेस्टिंग, पब्लिक कॉम्पिटिटर्स, शेयर करने योग्य रिपोर्ट्स व अलर्ट्स।"
                                } else {
                                    "A/B testing, public competitors, shareable reports & opt-in alerts."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isHindi) "ग्रोथ हब खोलें" else "Open Growth Hub",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // Phase 7 Admin & Security Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.info.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenAdminClick)
                            .padding(16.dp)
                            .testTag("dashboard_open_admin_cta"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(studio.infoContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = studio.info,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "Phase 7 • एडमिन और सुरक्षा" else "Phase 7 • Admin & Security",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isHindi) {
                                    "लाइव सिस्टम गिनती, सुरक्षा ऑडिट, पेमेंट लॉक व लॉन्च चेकलिस्ट।"
                                } else {
                                    "Real workspace stats, security audit, disabled-billing lock & launch checklist."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = if (isHindi) "एडमिन खोलें" else "Open Admin Console",
                            tint = studio.info,
                        )
                    }
                }
            }

            // Honest YouTube / Channel Doctor Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (latestSnapshot != null) studio.success.copy(alpha = 0.45f) else studio.warning.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (latestSnapshot != null) studio.successContainer else studio.warningContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (latestSnapshot != null) Icons.Rounded.CheckCircle else Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = if (latestSnapshot != null) studio.success else studio.warning,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                val isApi = latestSnapshot?.dataSource == ChannelSnapshotEntity.SOURCE_YOUTUBE_API
                                val badgeSource = if (isApi) strings.oauthApiSourceShort else strings.docManualBadgeShort
                                Column {
                                    Text(
                                        text = if (latestSnapshot != null) latestSnapshot.channelName else strings.dashYouTubeCardTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = if (latestSnapshot != null) {
                                            "${strings.docLatestScoreLabel}: ${latestSnapshot.healthScore}/100 • $badgeSource"
                                        } else {
                                            strings.oauthReadyBadge
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (latestSnapshot != null) studio.success else studio.info,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (latestSnapshot != null) strings.docScoreDisclaimer else strings.oauthReadyBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onOpenDoctorClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("dashboard_open_doctor_cta"),
                            ) {
                                Text(
                                    text = strings.docOpenDoctorCta,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Metrics grid (Real User-Entered or YouTube API if present, otherwise honest placeholders)
            item {
                val activeSourceTag = if (latestSnapshot?.dataSource == ChannelSnapshotEntity.SOURCE_YOUTUBE_API) {
                    strings.oauthApiSourceShort
                } else {
                    strings.docManualBadgeShort
                }
                SectionHeading(
                    title = if (latestSnapshot != null) {
                        "${strings.dashMetricsTitle} • $activeSourceTag"
                    } else {
                        strings.dashMetricsTitle
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (latestSnapshot == null) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricPlaceholderTile(
                                label = strings.dashMetricSubscribers,
                                statusLabel = strings.docManualBadgeShort,
                                icon = Icons.Rounded.Groups,
                                modifier = Modifier.weight(1f),
                            )
                            MetricPlaceholderTile(
                                label = strings.dashMetricViews,
                                statusLabel = strings.docManualBadgeShort,
                                icon = Icons.Rounded.Visibility,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricPlaceholderTile(
                                label = strings.dashMetricWatchTime,
                                statusLabel = strings.docManualBadgeShort,
                                icon = Icons.Rounded.Schedule,
                                modifier = Modifier.weight(1f),
                            )
                            MetricPlaceholderTile(
                                label = strings.dashMetricCtr,
                                statusLabel = strings.docManualBadgeShort,
                                icon = Icons.Rounded.TouchApp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            DashboardRealValueTile(
                                label = strings.dashMetricSubscribers,
                                value = ChannelDoctorEngine.formatCompact(latestSnapshot.subscribers),
                                sourceBadge = activeSourceTag,
                                icon = Icons.Rounded.Groups,
                                modifier = Modifier.weight(1f),
                            )
                            DashboardRealValueTile(
                                label = strings.dashMetricViews,
                                value = ChannelDoctorEngine.formatCompact(latestSnapshot.views28d),
                                sourceBadge = activeSourceTag,
                                icon = Icons.Rounded.Visibility,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            DashboardRealValueTile(
                                label = strings.dashMetricWatchTime,
                                value = "${latestSnapshot.watchHours28d}h",
                                sourceBadge = activeSourceTag,
                                icon = Icons.Rounded.Schedule,
                                modifier = Modifier.weight(1f),
                            )
                            DashboardRealValueTile(
                                label = strings.dashMetricCtr,
                                value = if (latestSnapshot.impressions28d > 0L || latestSnapshot.ctrPercent > 0.0) {
                                    "${latestSnapshot.ctrPercent}%"
                                } else {
                                    "—"
                                },
                                sourceBadge = activeSourceTag,
                                icon = Icons.Rounded.TouchApp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (latestSnapshot != null) strings.docScoreDisclaimer else strings.dashNoFakeDataFootnote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Quick Modules Preview
            item {
                SectionHeading(
                    title = strings.dashQuickAccessTitle,
                    trailing = {
                        Text(
                            text = strings.modulesTabFeatures,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenModulesClick)
                                .padding(horizontal = 8.dp, vertical = 12.dp)
                                .testTag("dashboard_view_all_modules"),
                        )
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Phase1Catalog.coreModules.take(4).chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { module ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, studio.subtleBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(onClick = onOpenModulesClick),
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
                                            Icon(
                                                imageVector = module.icon,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp),
                                            )
                                            StatusPill(
                                                text = "P${module.phaseNumber}",
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Text(
                                            text = if (isHindi) module.titleHi else module.titleEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Phase 1 Checklist card
            item {
                SectionHeading(title = strings.dashPhase1ChecklistTitle)
                Spacer(modifier = Modifier.height(8.dp))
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
                        listOf(
                            strings.checkLanding,
                            strings.checkBilingual,
                            strings.checkLocalAuth,
                            strings.checkNavProfile,
                        ).forEach { label ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = studio.success,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun DashboardRealValueTile(
    label: String,
    value: String,
    sourceBadge: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    val studio = LocalStudioColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, studio.subtleBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = studio.info,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = sourceBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = studio.info,
                    maxLines = 1,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
