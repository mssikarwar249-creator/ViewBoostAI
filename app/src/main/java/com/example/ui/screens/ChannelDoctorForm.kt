package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ChannelSnapshotEntity
import com.example.data.local.UserEntity
import com.example.model.LocalizedStrings
import com.example.model.Phase1Catalog
import com.example.ui.theme.LocalStudioColors

@Composable
fun ChannelDoctorInputForm(
    user: UserEntity,
    latestSnapshot: ChannelSnapshotEntity?,
    isHindi: Boolean,
    strings: LocalizedStrings,
    onSubmit: (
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
) {
    val studio = LocalStudioColors.current

    var channelName by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.channelName ?: "")
    }
    var channelHandle by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.channelHandle ?: user.channelHandle)
    }
    var categoryId by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.categoryId ?: user.primaryCategoryId)
    }
    var subsText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.subscribers?.toString() ?: "")
    }
    var totalViewsText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.totalViews?.toString() ?: "")
    }
    var totalVideosText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.totalVideos?.toString() ?: "")
    }
    var views28dText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.views28d?.toString() ?: "")
    }
    var watchHoursText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.watchHours28d?.toString() ?: "")
    }
    var impressionsText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.impressions28d?.toString() ?: "")
    }
    var ctrText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.ctrPercent?.toString() ?: "")
    }
    var avgDurText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.avgViewDurationSec?.toString() ?: "")
    }
    var likesText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.likes28d?.toString() ?: "")
    }
    var commentsText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.comments28d?.toString() ?: "")
    }
    var uploadsText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.uploads28d?.toString() ?: "")
    }
    var titlesText by remember(latestSnapshot?.id) {
        mutableStateOf(latestSnapshot?.recentTitlesRaw ?: "")
    }
    var categoryExpanded by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, studio.subtleBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Text(
                text = strings.docFormIntro,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = channelName,
                onValueChange = {
                    channelName = it
                    formError = null
                },
                label = { Text(strings.docFieldChannelName) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doctor_channel_name_input"),
            )

            OutlinedTextField(
                value = channelHandle,
                onValueChange = { channelHandle = it },
                label = { Text(strings.fieldChannelHandle) },
                placeholder = { Text(strings.fieldChannelHandleHint) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { categoryExpanded = true },
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Rounded.Category, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = Phase1Catalog.findCategoryName(categoryId, isHindi),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                ) {
                    Phase1Catalog.categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(if (isHindi) cat.nameHi else cat.nameEn) },
                            onClick = {
                                categoryId = cat.id
                                categoryExpanded = false
                            },
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumericMetricField(
                    value = subsText,
                    label = strings.docFieldSubs,
                    isDecimal = false,
                    onValueChange = { subsText = it; formError = null },
                    modifier = Modifier.weight(1f).testTag("doctor_subs_input"),
                )
                NumericMetricField(
                    value = totalVideosText,
                    label = strings.docFieldTotalVideos,
                    isDecimal = false,
                    onValueChange = { totalVideosText = it; formError = null },
                    modifier = Modifier.weight(1f),
                )
            }

            NumericMetricField(
                value = totalViewsText,
                label = strings.docFieldTotalViews,
                isDecimal = false,
                onValueChange = { totalViewsText = it; formError = null },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumericMetricField(
                    value = views28dText,
                    label = strings.docFieldViews28d,
                    isDecimal = false,
                    onValueChange = { views28dText = it; formError = null },
                    modifier = Modifier.weight(1f).testTag("doctor_views28d_input"),
                )
                NumericMetricField(
                    value = watchHoursText,
                    label = strings.docFieldWatchHours28d,
                    isDecimal = true,
                    onValueChange = { watchHoursText = it; formError = null },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumericMetricField(
                    value = impressionsText,
                    label = strings.docFieldImpressions28d,
                    isDecimal = false,
                    onValueChange = { impressionsText = it; formError = null },
                    modifier = Modifier.weight(1f),
                )
                NumericMetricField(
                    value = ctrText,
                    label = strings.docFieldCtrPercent,
                    isDecimal = true,
                    onValueChange = { ctrText = it; formError = null },
                    modifier = Modifier.weight(1f).testTag("doctor_ctr_input"),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumericMetricField(
                    value = avgDurText,
                    label = strings.docFieldAvgDurationSec,
                    isDecimal = false,
                    onValueChange = { avgDurText = it; formError = null },
                    modifier = Modifier.weight(1f),
                )
                NumericMetricField(
                    value = uploadsText,
                    label = strings.docFieldUploads28d,
                    isDecimal = false,
                    onValueChange = { uploadsText = it; formError = null },
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumericMetricField(
                    value = likesText,
                    label = strings.docFieldLikes28d,
                    isDecimal = false,
                    onValueChange = { likesText = it; formError = null },
                    modifier = Modifier.weight(1f),
                )
                NumericMetricField(
                    value = commentsText,
                    label = strings.docFieldComments28d,
                    isDecimal = false,
                    onValueChange = { commentsText = it; formError = null },
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = titlesText,
                onValueChange = { titlesText = it },
                label = { Text(strings.docFieldRecentTitles) },
                placeholder = { Text(strings.docFieldRecentTitlesHint) },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            val err = formError
            if (err != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }

            Button(
                onClick = {
                    if (channelName.trim().isEmpty()) {
                        formError = strings.docErrChannelName
                        return@Button
                    }
                    val subs = parseLongOrZero(subsText)
                    val tViews = parseLongOrZero(totalViewsText)
                    val tVids = parseIntOrZero(totalVideosText)
                    val v28 = parseLongOrZero(views28dText)
                    val wh = parseDoubleOrZero(watchHoursText)
                    val impr = parseLongOrZero(impressionsText)
                    val ctr = parseDoubleOrZero(ctrText)
                    val avgSec = parseIntOrZero(avgDurText)
                    val likes = parseLongOrZero(likesText)
                    val comments = parseLongOrZero(commentsText)
                    val uploads = parseIntOrZero(uploadsText)

                    if (listOf(subs, tViews, tVids, v28, wh, impr, ctr, avgSec, likes, comments, uploads).any { it == null }) {
                        formError = strings.docErrInvalidNumber
                        return@Button
                    }

                    onSubmit(
                        channelName,
                        channelHandle,
                        categoryId,
                        subs!!,
                        tViews!!,
                        tVids!!,
                        v28!!,
                        wh!!,
                        impr!!,
                        ctr!!,
                        avgSec!!,
                        likes!!,
                        comments!!,
                        uploads!!,
                        titlesText,
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("doctor_save_analyze_button"),
            ) {
                Icon(Icons.Rounded.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.docSaveAndAnalyze,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun NumericMetricField(
    value: String,
    label: String,
    isDecimal: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || (isDecimal && it == '.') }
            onValueChange(filtered)
        },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number,
        ),
        modifier = modifier,
    )
}

private fun parseLongOrZero(text: String): Long? {
    val clean = text.trim()
    if (clean.isEmpty()) return 0L
    val parsed = clean.toLongOrNull() ?: return null
    return if (parsed < 0L) null else parsed
}

private fun parseIntOrZero(text: String): Int? {
    val clean = text.trim()
    if (clean.isEmpty()) return 0
    val parsed = clean.toIntOrNull() ?: return null
    return if (parsed < 0) null else parsed
}

private fun parseDoubleOrZero(text: String): Double? {
    val clean = text.trim()
    if (clean.isEmpty()) return 0.0
    val parsed = clean.toDoubleOrNull() ?: return null
    return if (parsed < 0.0 || parsed.isNaN() || parsed.isInfinite()) null else parsed
}
