package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ChannelSnapshotEntity
import com.example.domain.ChannelDoctorEngine
import com.example.domain.ChannelHealthReport
import com.example.model.LocalizedStrings
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalStudioColors
import java.text.DateFormat
import java.util.Date

@Composable
fun ChannelDoctorReportContent(
    snapshot: ChannelSnapshotEntity,
    report: ChannelHealthReport,
    isHindi: Boolean,
    strings: LocalizedStrings,
) {
    val studio = LocalStudioColors.current
    var selectedPlanTab by remember { mutableIntStateOf(0) } // 0=7d, 1=30d, 2=90d

    val scoreColor = when {
        report.overallScore >= 75 -> studio.success
        report.overallScore >= 50 -> studio.warning
        else -> MaterialTheme.colorScheme.primary
    }

    val animatedSweep by animateFloatAsState(
        targetValue = (report.overallScore / 100f) * 240f,
        animationSpec = tween(durationMillis = 650),
        label = "health_score_sweep",
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Overall Score Hero Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, studio.subtleBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val isApiSource = snapshot.dataSource == ChannelSnapshotEntity.SOURCE_YOUTUBE_API
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusPill(
                        text = if (isApiSource) strings.oauthConnectedBadge else strings.docActualDataBadge,
                        containerColor = if (isApiSource) studio.successContainer else studio.infoContainer,
                        contentColor = if (isApiSource) studio.success else studio.info,
                    )
                    StatusPill(
                        text = strings.docEstimateBadge,
                        containerColor = studio.warningContainer,
                        contentColor = studio.warning,
                    )
                }

                Box(
                    modifier = Modifier.size(154.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(modifier = Modifier.size(144.dp)) {
                        val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = trackColor,
                            startAngle = 150f,
                            sweepAngle = 240f,
                            useCenter = false,
                            style = stroke,
                        )
                        drawArc(
                            color = scoreColor,
                            startAngle = 150f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            style = stroke,
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${report.overallScore}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "/ 100",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Text(
                    text = if (isHindi) report.gradeLabelHi else report.gradeLabelEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = scoreColor,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${snapshot.channelName} • ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(snapshot.createdAtMillis))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactActualMetric(
                        label = strings.dashMetricSubscribers,
                        value = ChannelDoctorEngine.formatCompact(snapshot.subscribers),
                        modifier = Modifier.weight(1f),
                    )
                    CompactActualMetric(
                        label = strings.dashMetricViews,
                        value = ChannelDoctorEngine.formatCompact(snapshot.views28d),
                        modifier = Modifier.weight(1f),
                    )
                    CompactActualMetric(
                        label = "CTR",
                        value = "${snapshot.ctrPercent}%",
                        modifier = Modifier.weight(1f),
                    )
                }
                if (isApiSource && snapshot.impressions28d == 0L) {
                    Text(
                        text = strings.oauthCtrApiNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = studio.warning,
                    )
                }
                Text(
                    text = strings.docScoreDisclaimer,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 5 Pillars
        SectionHeading(title = strings.docPillarsTitle)
        report.pillars.forEach { pillar ->
            val pillarColor = when {
                pillar.score >= 75 -> studio.success
                pillar.score >= 50 -> studio.warning
                else -> MaterialTheme.colorScheme.primary
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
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
                        Text(
                            text = if (isHindi) pillar.titleHi else pillar.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${pillar.score}/100",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = pillarColor,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (pillar.score / 100f).coerceIn(0f, 1f) },
                        color = pillarColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(100.dp)),
                    )
                    Text(
                        text = if (isHindi) pillar.actualLabelHi else pillar.actualLabelEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = studio.info,
                    )
                    Text(
                        text = if (isHindi) pillar.insightHi else pillar.insightEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isHindi) pillar.benchmarkNoteHi else pillar.benchmarkNoteEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Strengths / Weaknesses / Opportunities
        InsightBulletCard(
            title = strings.docStrengthsTitle,
            items = if (isHindi) report.strengthsHi else report.strengthsEn,
            accent = studio.success,
            container = studio.successContainer,
            icon = Icons.Rounded.ThumbUp,
        )
        InsightBulletCard(
            title = strings.docWeaknessesTitle,
            items = if (isHindi) report.weaknessesHi else report.weaknessesEn,
            accent = MaterialTheme.colorScheme.primary,
            container = MaterialTheme.colorScheme.primaryContainer,
            icon = Icons.Rounded.Warning,
        )
        InsightBulletCard(
            title = strings.docOpportunitiesTitle,
            items = if (isHindi) report.opportunitiesHi else report.opportunitiesEn,
            accent = studio.info,
            container = studio.infoContainer,
            icon = Icons.Rounded.AutoAwesome,
        )

        // Optional Title Check (only when titles provided)
        if (report.titleAudits.isNotEmpty()) {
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
                        Icon(Icons.Rounded.TextFields, contentDescription = null, tint = studio.warning)
                        Text(
                            text = strings.docTitleAuditTitle,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    Text(
                        text = strings.docTitleAuditNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    report.titleAudits.forEach { audit ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = audit.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (isHindi) audit.noteHi else audit.noteEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (audit.isGoodLength) studio.success else studio.warning,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7 / 30 / 90 Day Plan
        SectionHeading(title = strings.docPlanTitle)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf(strings.docPlan7, strings.docPlan30, strings.docPlan90).forEachIndexed { idx, label ->
                    val selected = selectedPlanTab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedPlanTab = idx },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        val activePlan = when (selectedPlanTab) {
            0 -> report.plan7Days
            1 -> report.plan30Days
            else -> report.plan90Days
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, studio.subtleBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                activePlan.forEach { step ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = studio.success,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isHindi) step.titleHi else step.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isHindi) step.detailHi else step.detailEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun CompactActualMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun InsightBulletCard(
    title: String,
    items: List<String>,
    accent: Color,
    container: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    val studio = LocalStudioColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, studio.subtleBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            items.forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
