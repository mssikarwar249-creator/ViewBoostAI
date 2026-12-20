package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Search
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
import com.example.data.local.ContentCalendarEntity
import com.example.model.AppLanguage
import com.example.ui.components.StatusPill
import com.example.ui.state.CreatorStudioSubTab
import com.example.ui.state.CreatorStudioUiState
import com.example.ui.theme.LocalStudioColors

@Composable
fun CreatorStudioScreen(
    language: AppLanguage,
    studioState: CreatorStudioUiState,
    onBackClick: () -> Unit,
    onSelectSubTab: (CreatorStudioSubTab) -> Unit,
    onGenerateSeo: (topic: String, audience: String, format: String) -> Unit,
    onAnalyzeScript: (script: String, format: String) -> Unit,
    onGenerateThumbnails: (title: String, mood: String) -> Unit,
    onAddCalendarEntry: (title: String, format: String, dateIso: String, notes: String) -> Unit,
    onCycleCalendarStatus: (ContentCalendarEntity) -> Unit,
    onDeleteCalendarEntry: (Long) -> Unit,
    onConsumeToast: () -> Unit,
) {
    val isHindi = language == AppLanguage.HINDI
    val studio = LocalStudioColors.current
    val context = LocalContext.current

    LaunchedEffect(studioState.toastMessage) {
        val msg = studioState.toastMessage
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onConsumeToast()
        }
    }

    val copyHelper: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("ViewBoost Creator Studio", text))
        Toast.makeText(
            context,
            if (isHindi) "कॉपी हो गया!" else "Copied!",
            Toast.LENGTH_SHORT,
        ).show()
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("creator_studio_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (isHindi) "वापस" else "Back",
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHindi) "क्रिएटर स्टूडियो (Phase 5)" else "Creator Studio (Phase 5)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isHindi) "SEO, स्क्रिप्ट जाँच, थंबनेल कॉन्सेप्ट और कैलेंडर" else "SEO, Script Audit, Thumbnail Briefs & Calendar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusPill(
                    text = if (isHindi) "लाइव" else "Live",
                    containerColor = studio.warningContainer,
                    contentColor = studio.warning,
                )
            }

            // Honesty strip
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
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = studio.info, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isHindi) {
                            "कोई रैंकिंग गारंटी नहीं। स्क्रिप्ट जाँच केवल पेस्ट टेक्स्ट देखती है और थंबनेल स्टूडियो टेक्स्ट/रंग ब्रीफ़ देता है।"
                        } else {
                            "No ranking guarantees. Script audit checks pasted text only & Thumbnail Studio creates layout briefs."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 4 Sub-tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StudioSubTabChip(
                    label = "SEO",
                    icon = Icons.Rounded.Search,
                    selected = studioState.activeSubTab == CreatorStudioSubTab.SEO,
                    testTag = "studio_tab_seo",
                    onClick = { onSelectSubTab(CreatorStudioSubTab.SEO) },
                    modifier = Modifier.weight(1f),
                )
                StudioSubTabChip(
                    label = if (isHindi) "स्क्रिप्ट" else "Script",
                    icon = Icons.Rounded.Description,
                    selected = studioState.activeSubTab == CreatorStudioSubTab.SCRIPT,
                    testTag = "studio_tab_script",
                    onClick = { onSelectSubTab(CreatorStudioSubTab.SCRIPT) },
                    modifier = Modifier.weight(1f),
                )
                StudioSubTabChip(
                    label = if (isHindi) "थंबनेल" else "Thumb",
                    icon = Icons.Rounded.Image,
                    selected = studioState.activeSubTab == CreatorStudioSubTab.THUMBNAIL,
                    testTag = "studio_tab_thumbnail",
                    onClick = { onSelectSubTab(CreatorStudioSubTab.THUMBNAIL) },
                    modifier = Modifier.weight(1f),
                )
                StudioSubTabChip(
                    label = if (isHindi) "कैलेंडर" else "Plan",
                    icon = Icons.Rounded.CalendarMonth,
                    selected = studioState.activeSubTab == CreatorStudioSubTab.CALENDAR,
                    testTag = "studio_tab_calendar",
                    onClick = { onSelectSubTab(CreatorStudioSubTab.CALENDAR) },
                    modifier = Modifier.weight(1f),
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (studioState.activeSubTab) {
                    CreatorStudioSubTab.SEO -> SeoStudioTab(
                        isHindi = isHindi,
                        seoState = studioState.seoState,
                        onGenerate = onGenerateSeo,
                        onScheduleTitle = { title, format ->
                            onAddCalendarEntry(title, format, defaultFutureIsoDate(2), "Added from SEO Studio")
                        },
                        onCopy = copyHelper,
                    )

                    CreatorStudioSubTab.SCRIPT -> ScriptAnalyzerTab(
                        isHindi = isHindi,
                        scriptState = studioState.scriptState,
                        onAnalyze = onAnalyzeScript,
                        onCopy = copyHelper,
                    )

                    CreatorStudioSubTab.THUMBNAIL -> ThumbnailStudioTab(
                        isHindi = isHindi,
                        thumbnailState = studioState.thumbnailState,
                        onGenerate = onGenerateThumbnails,
                        onCopy = copyHelper,
                    )

                    CreatorStudioSubTab.CALENDAR -> ContentCalendarTab(
                        isHindi = isHindi,
                        entries = studioState.calendarEntries,
                        onAddEntry = onAddCalendarEntry,
                        onCycleStatus = onCycleCalendarStatus,
                        onDeleteEntry = onDeleteCalendarEntry,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioSubTabChip(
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
