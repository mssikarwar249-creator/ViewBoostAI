package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GrowthStrategyPlan
import com.example.model.AppLanguage
import com.example.model.LocalizedStrings
import com.example.ui.components.StatusPill
import com.example.ui.state.GrowthStrategyUiState
import com.example.ui.theme.LocalStudioColors

@Composable
fun GrowthStrategyTab(
    language: AppLanguage,
    strings: LocalizedStrings,
    strategyState: GrowthStrategyUiState,
    prefillTopic: String?,
    onConsumePrefillTopic: () -> Unit,
    onGenerate: (topic: String, goal: String, format: String) -> Unit,
    onCopy: (String) -> Unit,
) {
    val isHindi = language == AppLanguage.HINDI
    val studio = LocalStudioColors.current

    var topic by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable { mutableStateOf("") }
    var selectedFormat by rememberSaveable { mutableStateOf("Mixed") }
    var topicError by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(prefillTopic) {
        if (!prefillTopic.isNullOrBlank()) {
            topic = prefillTopic
            topicError = false
            onConsumePrefillTopic()
        }
    }

    val formats = listOf("Mixed", "Shorts", "Long-form", "Series")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = strings.aiStrategyIntro,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = topic,
                        onValueChange = {
                            topic = it
                            if (topicError && it.isNotBlank()) topicError = false
                        },
                        label = { Text(strings.aiFieldTopic) },
                        isError = topicError,
                        supportingText = if (topicError) {
                            { Text(strings.aiTopicRequired) }
                        } else {
                            null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("strategy_topic_input"),
                    )

                    OutlinedTextField(
                        value = goal,
                        onValueChange = { goal = it },
                        label = { Text(strings.aiFieldGoal) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("strategy_goal_input"),
                    )

                    Text(
                        text = strings.aiFieldFormat,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        formats.forEach { fmt ->
                            val selected = selectedFormat == fmt
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable { selectedFormat = fmt }
                                    .testTag("strategy_format_${fmt.lowercase()}"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = fmt,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (topic.trim().isEmpty()) {
                                topicError = true
                            } else {
                                onGenerate(topic, goal, selectedFormat)
                            }
                        },
                        enabled = strategyState !is GrowthStrategyUiState.Loading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("strategy_generate_button"),
                    ) {
                        if (strategyState is GrowthStrategyUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHindi) "रणनीति तैयार हो रही है..." else "Generating strategy...")
                        } else {
                            Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.aiRunStrategyBtn)
                        }
                    }
                }
            }
        }

        if (strategyState is GrowthStrategyUiState.Error) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = strategyState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }

        if (strategyState is GrowthStrategyUiState.Success) {
            item {
                GrowthStrategyResultCards(
                    plan = strategyState.plan,
                    isHindi = isHindi,
                    strings = strings,
                    onCopy = onCopy,
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrowthStrategyResultCards(
    plan: GrowthStrategyPlan,
    isHindi: Boolean,
    strings: LocalizedStrings,
    onCopy: (String) -> Unit,
) {
    val studio = LocalStudioColors.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, studio.success.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = studio.success, modifier = Modifier.size(18.dp))
                    Text(plan.topic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(plan.summary, style = MaterialTheme.typography.bodyMedium)
            }
        }

        // 5 Video Ideas
        if (plan.videoIdeas.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = studio.warning, modifier = Modifier.size(18.dp))
                        Text(if (isHindi) "5 वीडियो आइडिया" else "5 Video Ideas", style = MaterialTheme.typography.titleSmall)
                    }
                    plan.videoIdeas.forEachIndexed { i, idea ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onCopy(idea.title) },
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${i + 1}. ${idea.title}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (idea.format.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        StatusPill(
                                            text = idea.format,
                                            containerColor = studio.infoContainer,
                                            contentColor = studio.info,
                                        )
                                    }
                                }
                                if (idea.angle.isNotBlank()) {
                                    Text(idea.angle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (idea.hook.isNotBlank()) {
                                    Text(
                                        text = "Hook: ${idea.hook}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = studio.info,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hooks + Script Outline + SEO
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, studio.subtleBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (plan.hooks.isNotEmpty()) {
                    Text(if (isHindi) "3 शुरुआती हुक" else "3 Opening Hooks", style = MaterialTheme.typography.titleSmall)
                    plan.hooks.forEach { h ->
                        Text("• $h", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (plan.scriptOutline.isNotEmpty()) {
                    Text(if (isHindi) "स्क्रिप्ट आउटलाइन" else "Script Outline", style = MaterialTheme.typography.titleSmall)
                    plan.scriptOutline.forEachIndexed { idx, beat ->
                        Text("${idx + 1}. $beat", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (plan.descriptionDraft.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(if (isHindi) "SEO डिस्क्रिप्शन ड्राफ्ट" else "SEO Description Draft", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onCopy(plan.descriptionDraft) }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = strings.aiCopyText, modifier = Modifier.size(14.dp))
                            Text(strings.aiCopyText, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Text(plan.descriptionDraft, style = MaterialTheme.typography.bodySmall)
                }
                if (plan.keywords.isNotEmpty()) {
                    Text(if (isHindi) "कीवर्ड्स" else "Keywords", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        plan.keywords.forEach { kw ->
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable { onCopy(kw) },
                            ) {
                                Text(kw, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
                if (plan.hashtags.isNotEmpty()) {
                    Text(if (isHindi) "हैशटैग्स" else "Hashtags", style = MaterialTheme.typography.titleSmall)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        plan.hashtags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = studio.infoContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable { onCopy(tag) },
                            ) {
                                Text(
                                    tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = studio.info,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
                if (plan.thumbnailConcept.isNotBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = studio.warning, modifier = Modifier.size(16.dp))
                        Column {
                            Text(if (isHindi) "थंबनेल कॉन्सेप्ट (टेक्स्ट ब्रीफ़)" else "Thumbnail Concept (Text Brief)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(plan.thumbnailConcept, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // 7-Day Plan
        if (plan.sevenDayPlan.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = studio.info, modifier = Modifier.size(18.dp))
                        Text(if (isHindi) "7-दिन का कंटेंट प्लान" else "7-Day Content Plan", style = MaterialTheme.typography.titleSmall)
                    }
                    plan.sevenDayPlan.forEach { dayTask ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(studio.infoContainer)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(dayTask.day, style = MaterialTheme.typography.labelSmall, color = studio.info, fontWeight = FontWeight.Bold)
                            }
                            Text(dayTask.action, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        }
                    }
                    if (plan.honestyDisclaimer.isNotBlank()) {
                        Text(
                            text = plan.honestyDisclaimer,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
