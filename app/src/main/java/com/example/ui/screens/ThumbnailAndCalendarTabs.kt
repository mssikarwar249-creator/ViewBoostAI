package com.example.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ContentCalendarEntity
import com.example.domain.ThumbnailConceptItem
import com.example.ui.components.StatusPill
import com.example.ui.state.ThumbnailStudioUiState
import com.example.ui.theme.LocalStudioColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal fun defaultFutureIsoDate(daysAhead: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysAhead)
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
}

private fun parseColorOrDefault(hex: String, fallback: Color): Color =
    try {
        Color(AndroidColor.parseColor(hex))
    } catch (_: Exception) {
        fallback
    }

@Composable
fun ThumbnailStudioTab(
    isHindi: Boolean,
    thumbnailState: ThumbnailStudioUiState,
    onGenerate: (title: String, mood: String) -> Unit,
    onCopy: (String) -> Unit,
) {
    val studio = LocalStudioColors.current
    var title by rememberSaveable { mutableStateOf("") }
    var mood by rememberSaveable { mutableStateOf("") }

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
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isHindi) "वीडियो टाइटल (अनिवार्य)" else "Video Title (required)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("thumb_title_input"),
                    )
                    OutlinedTextField(
                        value = mood,
                        onValueChange = { mood = it },
                        label = { Text(if (isHindi) "स्टाइल / मूड (जैसे Bold, Dark Tech)" else "Style / Mood (e.g. Bold, Clean)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { onGenerate(title, mood) },
                        enabled = title.trim().isNotEmpty() && thumbnailState !is ThumbnailStudioUiState.Loading,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("thumb_generate_button"),
                    ) {
                        if (thumbnailState is ThumbnailStudioUiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHindi) "कॉन्सेप्ट बन रहे हैं..." else "Creating concepts...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isHindi) "3 थंबनेल कॉन्सेप्ट बनाएँ" else "Generate 3 Thumbnail Concepts")
                        }
                    }
                }
            }
        }

        if (thumbnailState is ThumbnailStudioUiState.Error) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                        Text(thumbnailState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }

        if (thumbnailState is ThumbnailStudioUiState.Success) {
            val pack = thumbnailState.pack
            items(pack.concepts.size) { idx ->
                ThumbnailConceptCard(
                    concept = pack.concepts[idx],
                    index = idx + 1,
                    isHindi = isHindi,
                    onCopy = onCopy,
                )
            }
            if (pack.readabilityNote.isNotBlank()) {
                item {
                    Text(pack.readabilityNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ThumbnailConceptCard(
    concept: ThumbnailConceptItem,
    index: Int,
    isHindi: Boolean,
    onCopy: (String) -> Unit,
) {
    val bgPrimary = parseColorOrDefault(concept.primaryHex, Color(0xFF0F172A))
    val accent = parseColorOrDefault(concept.accentHex, Color(0xFFFACC15))
    val studio = LocalStudioColors.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, studio.subtleBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Live 16:9 concept layout preview (clearly labeled as text/color mockup)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(bgPrimary, bgPrimary.copy(alpha = 0.78f))),
                    )
                    .padding(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "#$index MOCKUP",
                        color = Color(0xFF0F172A),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = concept.overlayText.uppercase(),
                    color = accent,
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.72f),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${concept.primaryHex} / ${concept.accentHex}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isHindi) "कॉन्सेप्ट #$index ब्रीफ़" else "Concept #$index Brief", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onCopy("${concept.overlayText} | Subject: ${concept.focalSubject} | Mood: ${concept.backgroundMood} | Tip: ${concept.layoutTip}")
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy concept", modifier = Modifier.size(14.dp))
                    Text(if (isHindi) "कॉपी" else "Copy", style = MaterialTheme.typography.labelSmall)
                }
            }
            Text("• ${if (isHindi) "मुख्य विषय" else "Subject"}: ${concept.focalSubject}", style = MaterialTheme.typography.bodySmall)
            Text("• ${if (isHindi) "बैकग्राउंड" else "Mood"}: ${concept.backgroundMood}", style = MaterialTheme.typography.bodySmall)
            Text("• ${if (isHindi) "लेआउट टिप" else "Layout"}: ${concept.layoutTip}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ContentCalendarTab(
    isHindi: Boolean,
    entries: List<ContentCalendarEntity>,
    onAddEntry: (title: String, format: String, dateIso: String, notes: String) -> Unit,
    onCycleStatus: (ContentCalendarEntity) -> Unit,
    onDeleteEntry: (Long) -> Unit,
) {
    val studio = LocalStudioColors.current
    var title by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    var format by rememberSaveable { mutableStateOf("Long-form") }
    var targetDate by rememberSaveable { mutableStateOf(defaultFutureIsoDate(1)) }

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
                    Text(
                        text = if (isHindi) "नया अपलोड शेड्यूल जोड़ें" else "Schedule New Upload",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isHindi) "वीडियो आइडिया / टाइटल" else "Video Idea / Title") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("calendar_title_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("Long-form", "Shorts", "Live").forEach { fmt ->
                            val sel = format == fmt
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.height(48.dp).clip(RoundedCornerShape(100.dp)).clickable { format = fmt },
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                    Text(fmt, style = MaterialTheme.typography.labelMedium, color = if (sel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val quickDates = listOf(
                            (if (isHindi) "आज" else "Today") to defaultFutureIsoDate(0),
                            "+2d" to defaultFutureIsoDate(2),
                            "+5d" to defaultFutureIsoDate(5),
                            "+7d" to defaultFutureIsoDate(7),
                        )
                        quickDates.forEach { (label, iso) ->
                            val sel = targetDate == iso
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) studio.infoContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.height(48.dp).clip(RoundedCornerShape(10.dp)).clickable { targetDate = iso },
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                    Text("$label ($iso)", style = MaterialTheme.typography.labelSmall, color = if (sel) studio.info else MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(if (isHindi) "नोट्स (वैकल्पिक)" else "Notes (optional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            if (title.trim().isNotEmpty()) {
                                onAddEntry(title, format, targetDate, notes)
                                title = ""
                                notes = ""
                            }
                        },
                        enabled = title.trim().isNotEmpty(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("calendar_add_button"),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "कैलेंडर में जोड़ें" else "Add to Calendar")
                    }
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, studio.subtleBorder), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
                        Text(
                            if (isHindi) "अभी कोई अपलोड शेड्यूल नहीं है।" else "No scheduled uploads yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                val (statusLabel, sBg, sFg) = when (entry.status) {
                    ContentCalendarEntity.STATUS_SCRIPTING -> Triple(if (isHindi) "स्क्रिप्टिंग" else "Scripting", studio.infoContainer, studio.info)
                    ContentCalendarEntity.STATUS_FILMING -> Triple(if (isHindi) "शूटिंग" else "Filming", studio.warningContainer, studio.warning)
                    ContentCalendarEntity.STATUS_PUBLISHED -> Triple(if (isHindi) "पब्लिश्ड" else "Published", studio.successContainer, studio.success)
                    else -> Triple(if (isHindi) "आइडिया" else "Idea", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, studio.subtleBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(entry.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("${entry.targetDateIso} • ${entry.format}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (entry.notes.isNotBlank()) {
                                Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = sBg,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable { onCycleStatus(entry) }
                                    .padding(top = 2.dp),
                            ) {
                                Text(
                                    text = "$statusLabel ↻",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sFg,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteEntry(entry.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete scheduled video", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
