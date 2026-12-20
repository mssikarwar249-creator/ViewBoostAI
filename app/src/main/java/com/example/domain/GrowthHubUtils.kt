package com.example.domain

import com.example.data.local.AiHistoryEntity
import com.example.data.local.ChannelSnapshotEntity
import com.example.data.local.LiveIntelItemEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class AbWinnerStatus {
    AWAITING_DATA,
    VARIANT_A_LEADS,
    VARIANT_B_LEADS,
    TOO_CLOSE,
}

data class AbEvaluation(
    val status: AbWinnerStatus,
    val deltaPercentagePoints: Double,
)

data class CompetitorFeedSummary(
    val uploadCount: Int,
    val latestPublishedAtMillis: Long?,
    val shortsLikeCount: Int,
    val tutorialLikeCount: Int,
)

object GrowthHubUtils {
    private const val MIN_MEANINGFUL_CTR_DELTA = 0.3

    fun evaluateAbWinner(ctrA: Double?, ctrB: Double?): AbEvaluation {
        if (ctrA == null || ctrB == null) {
            return AbEvaluation(AbWinnerStatus.AWAITING_DATA, 0.0)
        }
        val delta = ctrA - ctrB
        return when {
            delta >= MIN_MEANINGFUL_CTR_DELTA -> AbEvaluation(AbWinnerStatus.VARIANT_A_LEADS, abs(delta))
            delta <= -MIN_MEANINGFUL_CTR_DELTA -> AbEvaluation(AbWinnerStatus.VARIANT_B_LEADS, abs(delta))
            else -> AbEvaluation(AbWinnerStatus.TOO_CLOSE, abs(delta))
        }
    }

    fun summarizeCompetitorUploads(items: List<LiveIntelItemEntity>): CompetitorFeedSummary {
        if (items.isEmpty()) {
            return CompetitorFeedSummary(0, null, 0, 0)
        }
        val latest = items.mapNotNull { it.publishedAtMillis }.maxOrNull()
        val shortsCount = items.count {
            val t = it.title.lowercase(Locale.US)
            t.contains("#short") || t.contains("shorts")
        }
        val tutorialCount = items.count {
            val t = it.title.lowercase(Locale.US)
            t.contains("how to") || t.contains("guide") || t.contains("tutorial") ||
                t.contains("कैसे") || t.contains("सीखें") || t.contains("टिप्स")
        }
        return CompetitorFeedSummary(
            uploadCount = items.size,
            latestPublishedAtMillis = latest,
            shortsLikeCount = shortsCount,
            tutorialLikeCount = tutorialCount,
        )
    }

    fun formatShareableReport(
        channelSnapshot: ChannelSnapshotEntity?,
        aiReports: List<AiHistoryEntity>,
        isHindi: Boolean,
    ): String {
        val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
        val today = dateFmt.format(Date())
        return buildString {
            if (isHindi) {
                appendLine("ViewBoost AI — ग्रोथ रिपोर्ट ($today)")
                appendLine("--------------------------------")
                if (channelSnapshot != null) {
                    val src = if (channelSnapshot.dataSource == ChannelSnapshotEntity.SOURCE_YOUTUBE_API) {
                        "YouTube API"
                    } else {
                        "मैनुअल इनपुट"
                    }
                    appendLine("चैनल: ${channelSnapshot.channelName} ($src)")
                    appendLine("हेल्थ स्कोर: ${channelSnapshot.healthScore}/100 (अनुमान)")
                    appendLine("सब्सक्राइबर्स: ${ChannelDoctorEngine.formatCompact(channelSnapshot.subscribers)}")
                    appendLine("28-दिन व्यूज़: ${ChannelDoctorEngine.formatCompact(channelSnapshot.views28d)}")
                    appendLine("वॉच टाइम: ${channelSnapshot.watchHours28d} घंटे")
                } else {
                    appendLine("चैनल डेटा: अभी तक कोई स्नैपशॉट सेव नहीं है।")
                }
                if (aiReports.isNotEmpty()) {
                    appendLine()
                    appendLine("ताज़ा AI रिपोर्ट्स (${aiReports.size}):")
                    aiReports.take(5).forEach { item ->
                        appendLine("• ${item.title} (${dateFmt.format(Date(item.createdAtMillis))})")
                    }
                }
                appendLine()
                appendLine("नोट: यह रिपोर्ट केवल आपके असली डेटा और नियम/AI अनुमानों पर आधारित है — व्यूज़, सब्सक्राइबर या कमाई की कोई गारंटी नहीं।")
            } else {
                appendLine("ViewBoost AI — Growth Report ($today)")
                appendLine("--------------------------------")
                if (channelSnapshot != null) {
                    val src = if (channelSnapshot.dataSource == ChannelSnapshotEntity.SOURCE_YOUTUBE_API) {
                        "YouTube API"
                    } else {
                        "Manual Input"
                    }
                    appendLine("Channel: ${channelSnapshot.channelName} ($src)")
                    appendLine("Health Score: ${channelSnapshot.healthScore}/100 (Estimate)")
                    appendLine("Subscribers: ${ChannelDoctorEngine.formatCompact(channelSnapshot.subscribers)}")
                    appendLine("28-Day Views: ${ChannelDoctorEngine.formatCompact(channelSnapshot.views28d)}")
                    appendLine("Watch Time: ${channelSnapshot.watchHours28d} hrs")
                } else {
                    appendLine("Channel Data: No snapshot saved yet.")
                }
                if (aiReports.isNotEmpty()) {
                    appendLine()
                    appendLine("Recent AI Reports (${aiReports.size}):")
                    aiReports.take(5).forEach { item ->
                        appendLine("• ${item.title} (${dateFmt.format(Date(item.createdAtMillis))})")
                    }
                }
                appendLine()
                appendLine("Disclaimer: Based strictly on your actual saved data and rule/AI estimates — never guarantees views, subscribers, or income.")
            }
        }.trim()
    }
}
