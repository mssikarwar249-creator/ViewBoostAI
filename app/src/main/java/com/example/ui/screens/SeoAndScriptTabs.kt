package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.domain.StudioJsonParser
import com.example.ui.state.ScriptAuditUiState
import com.example.ui.state.SeoUiState
import com.example.ui.theme.LocalStudioColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeoStudioTab(
    isHindi: Boolean,
    seoState: SeoUiState,
    onGenerate: (topic: String, audience: String, format: String) -> Unit,
    onScheduleTitle: (title: String, format: String) -> Unit,
    onCopy: (String) -> Unit,
) {
    val studio = LocalStudioColors.current
    var topic by rememberSaveable { mutableStateOf("") }
    var audience by rememberSaveable { mutableStateOf("") }
    var selectedFormat by rememberSaveable { mutableStateOf("Long-form") }
    var topicErr by rememberSaveable { mutableStateOf(false) }

    val formats = listOf("Long-form", "Shorts", "Live")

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = topic,
                        onValueChange = {
                            topic = it
                            if (topicErr && it.isNotBlank()) topicErr = false
                        },
                        label = { Text(if (isHindi) "वीडियो टॉपिक (अनिवार्य)" else "Video Topic (required)") },
                        isError = topicErr,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("seo_topic_input"),
                    )
                    OutlinedTextField(
                        value = audience,
                        onValueChange = { audience = it },
                        label = { Text(if (isHindi) "लक्षित दर्शक (वैकल्पिक)" else "Target Audience (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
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
                                    .clickable { selectedFormat = fmt },
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        fmt,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = {
                            if (topic.trim().isEmpty()) topicErr = true
                            else onGenerate(topic, audience, selectedFormat)
                        },
                        enabled = seoState !is SeoUiState.Loading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("seo_generate_button"),
                    ) {
                        if (seoState is SeoUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHindi) "SEO पैक तैयार हो रहा है..." else "Generating SEO pack...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "SEO पैक बनाएँ" else "Generate SEO Pack")
                        }
                    }
                }
            }
        }

        if (seoState is SeoUiState.Error) {
            item {
                ErrorNoticeCard(seoState.message)
            }
        }

        if (seoState is SeoUiState.Success) {
            val res = seoState.result
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.info.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isHindi) "5 SEO टाइटल (कैलेंडर में जोड़ने के लिए आइकन दबाएँ)" else "5 SEO Titles (tap calendar to schedule)",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        res.titles.forEach { t ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(t, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onCopy(t) }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy title", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onScheduleTitle(t, selectedFormat) }) {
                                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Add to calendar", tint = studio.info, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        if (res.description.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isHindi) "डिस्क्रिप्शन" else "Description", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (isHindi) "कॉपी" else "Copy",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { onCopy(res.description) }.padding(8.dp),
                                )
                            }
                            Text(res.description, style = MaterialTheme.typography.bodySmall)
                        }

                        if (res.keywords.isNotEmpty()) {
                            Text(if (isHindi) "कीवर्ड्स" else "Keywords", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                res.keywords.forEach { kw ->
                                    Surface(
                                        shape = RoundedCornerShape(100.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.clip(RoundedCornerShape(100.dp)).clickable { onCopy(kw) },
                                    ) {
                                        Text(kw, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }

                        if (res.hashtags.isNotEmpty()) {
                            Text(if (isHindi) "हैशटैग्स" else "Hashtags", style = MaterialTheme.typography.titleSmall)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                res.hashtags.forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(100.dp),
                                        color = studio.infoContainer,
                                        modifier = Modifier.clip(RoundedCornerShape(100.dp)).clickable { onCopy(tag) },
                                    ) {
                                        Text(tag, style = MaterialTheme.typography.labelSmall, color = studio.info, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                    }
                                }
                            }
                        }

                        if (res.pinnedComment.isNotBlank()) {
                            Text(if (isHindi) "पिन्ड कमेंट आइडिया" else "Pinned Comment", style = MaterialTheme.typography.titleSmall)
                            Text(res.pinnedComment, style = MaterialTheme.typography.bodySmall)
                        }
                        if (res.honestyNote.isNotBlank()) {
                            Text(res.honestyNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
fun ScriptAnalyzerTab(
    isHindi: Boolean,
    scriptState: ScriptAuditUiState,
    onAnalyze: (script: String, format: String) -> Unit,
    onCopy: (String) -> Unit,
) {
    val studio = LocalStudioColors.current
    var scriptText by rememberSaveable { mutableStateOf("") }
    var format by rememberSaveable { mutableStateOf("Long-form") }
    val wordCount = StudioJsonParser.estimateWordCount(scriptText)
    val estSec = StudioJsonParser.estimateReadSeconds(wordCount)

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = scriptText,
                        onValueChange = { scriptText = it },
                        label = { Text(if (isHindi) "अपनी वीडियो स्क्रिप्ट यहाँ पेस्ट करें" else "Paste your draft script here") },
                        minLines = 5,
                        maxLines = 10,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("script_analyzer_input"),
                    )
                    Text(
                        text = if (isHindi) "$wordCount शब्द • बोलने का अनुमान ~${estSec} सेकंड" else "$wordCount words • Est. read ~${estSec}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Long-form", "Shorts").forEach { fmt ->
                            val selected = format == fmt
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.height(48.dp).clip(RoundedCornerShape(100.dp)).clickable { format = fmt },
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                    Text(fmt, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { onAnalyze(scriptText, format) },
                        enabled = scriptText.trim().isNotEmpty() && scriptState !is ScriptAuditUiState.Loading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("script_analyzer_submit"),
                    ) {
                        if (scriptState is ScriptAuditUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHindi) "स्क्रिप्ट जाँच जारी..." else "Analyzing script...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "स्क्रिप्ट क्वालिटी जाँचें" else "Analyze Script Quality")
                        }
                    }
                }
            }
        }

        if (scriptState is ScriptAuditUiState.Error) {
            item { ErrorNoticeCard(scriptState.message) }
        }

        if (scriptState is ScriptAuditUiState.Success) {
            val r = scriptState.report
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.success.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isHindi) "स्क्रिप्ट स्कोर (टेक्स्ट अनुमान)" else "Script Score (Text Est.)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${r.overallScore}/100", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(r.summary, style = MaterialTheme.typography.bodyMedium)
                        ScriptBar(if (isHindi) "हुक (15s)" else "Hook (15s)", r.hookScore)
                        ScriptBar(if (isHindi) "गति / पेसिंग" else "Pacing", r.pacingScore)
                        ScriptBar(if (isHindi) "स्पष्टता" else "Clarity", r.clarityScore)
                        ScriptBar("CTA", r.ctaScore)

                        if (r.dropOffRisks.isNotEmpty()) {
                            Text(if (isHindi) "ड्रॉप-ऑफ़ जोखिम" else "Drop-Off Risks", style = MaterialTheme.typography.titleSmall, color = studio.warning)
                            r.dropOffRisks.forEach { d ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = studio.warning, modifier = Modifier.size(16.dp))
                                    Text(d, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        if (r.improvedHook.isNotBlank()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isHindi) "बेहतर शुरुआती हुक" else "Improved Hook", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (isHindi) "कॉपी" else "Copy",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { onCopy(r.improvedHook) }.padding(8.dp),
                                )
                            }
                            Text(r.improvedHook, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (r.quickFixes.isNotEmpty()) {
                            Text(if (isHindi) "त्वरित सुधार" else "Quick Edits", style = MaterialTheme.typography.titleSmall)
                            r.quickFixes.forEach { f -> Text("• $f", style = MaterialTheme.typography.bodySmall) }
                        }
                        if (r.analysisScopeNote.isNotBlank()) {
                            Text(r.analysisScopeNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ScriptBar(label: String, score: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("$score%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(100.dp)),
        )
    }
}

@Composable
private fun ErrorNoticeCard(message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}
