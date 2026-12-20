package com.example.domain

import com.example.data.local.ChannelSnapshotEntity
import com.example.model.Phase1Catalog
import kotlin.math.roundToInt

data class PillarEvaluation(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val score: Int, // 0..100
    val actualLabelEn: String,
    val actualLabelHi: String,
    val benchmarkNoteEn: String,
    val benchmarkNoteHi: String,
    val insightEn: String,
    val insightHi: String,
)

data class TitleAuditItem(
    val title: String,
    val lengthChars: Int,
    val isGoodLength: Boolean,
    val noteEn: String,
    val noteHi: String,
)

data class GrowthPlanItem(
    val titleEn: String,
    val titleHi: String,
    val detailEn: String,
    val detailHi: String,
)

data class ChannelHealthReport(
    val overallScore: Int,
    val gradeLabelEn: String,
    val gradeLabelHi: String,
    val pillars: List<PillarEvaluation>,
    val strengthsEn: List<String>,
    val strengthsHi: List<String>,
    val weaknessesEn: List<String>,
    val weaknessesHi: List<String>,
    val opportunitiesEn: List<String>,
    val opportunitiesHi: List<String>,
    val titleAudits: List<TitleAuditItem>,
    val plan7Days: List<GrowthPlanItem>,
    val plan30Days: List<GrowthPlanItem>,
    val plan90Days: List<GrowthPlanItem>,
)

/**
 * Deterministic, local rule-based Channel Doctor engine.
 * Transparently separates user-entered actual metrics from general benchmark estimates.
 * Never claims to analyze video visuals/audio and never guarantees views, growth, or income.
 */
object ChannelDoctorEngine {

    fun analyze(snapshot: ChannelSnapshotEntity): ChannelHealthReport {
        val ctrScore = scoreCtr(snapshot.ctrPercent, snapshot.impressions28d)
        val retentionScore = scoreRetention(snapshot.avgViewDurationSec, snapshot.watchHours28d, snapshot.views28d)
        val consistencyScore = scoreConsistency(snapshot.uploads28d)
        val engagementRate = if (snapshot.views28d > 0) {
            ((snapshot.likes28d + snapshot.comments28d).toDouble() / snapshot.views28d.toDouble()) * 100.0
        } else {
            0.0
        }
        val engagementScore = scoreEngagement(engagementRate, snapshot.views28d)
        val velocityRatio = if (snapshot.subscribers > 0) {
            snapshot.views28d.toDouble() / snapshot.subscribers.toDouble()
        } else {
            0.0
        }
        val velocityScore = scoreVelocity(velocityRatio, snapshot.views28d, snapshot.subscribers)

        val avgWatchMinutes = snapshot.avgViewDurationSec / 60.0
        val avgMinStr = formatOneDecimal(avgWatchMinutes)
        val engStr = formatOneDecimal(engagementRate)
        val ctrStr = formatOneDecimal(snapshot.ctrPercent)
        val velStr = formatOneDecimal(velocityRatio)

        val pillars = listOf(
            PillarEvaluation(
                id = "ctr",
                titleEn = "Packaging & CTR",
                titleHi = "पैकेजिंग और CTR",
                score = ctrScore,
                actualLabelEn = "$ctrStr% (${formatCompact(snapshot.impressions28d)} impr.)",
                actualLabelHi = "$ctrStr% (${formatCompact(snapshot.impressions28d)} इम्प्रेशन)",
                benchmarkNoteEn = "General benchmark estimate: 4%–8% depends on traffic source.",
                benchmarkNoteHi = "सामान्य अनुमानित मानक: 4%–8% (ट्रैफ़िक सोर्स पर निर्भर)।",
                insightEn = if (snapshot.ctrPercent >= 6.0) {
                    "Your thumbnail + title clicks are above typical browse averages."
                } else if (snapshot.ctrPercent >= 4.0) {
                    "Healthy starting click rate. A/B test sharper titles and fewer words on thumbnails."
                } else {
                    "Low click rate relative to impressions. Simplify thumbnail focus and sharpen title curiosity."
                },
                insightHi = if (snapshot.ctrPercent >= 6.0) {
                    "आपका थंबनेल और टाइटल क्लिक रेट सामान्य औसत से बेहतर है।"
                } else if (snapshot.ctrPercent >= 4.0) {
                    "ठीक-ठाक शुरुआत। थंबनेल पर कम शब्द और साफ़ टाइटल टेस्ट करें।"
                } else {
                    "इम्प्रेशन के मुकाबले क्लिक रेट कम है। थंबनेल सरल करें और टाइटल को अधिक स्पष्ट बनाएँ।"
                },
            ),
            PillarEvaluation(
                id = "retention",
                titleEn = "Watch Depth & Retention",
                titleHi = "वॉच डेप्थ और रिटेंशन",
                score = retentionScore,
                actualLabelEn = "${snapshot.avgViewDurationSec}s avg ($avgMinStr min) • ${formatOneDecimal(snapshot.watchHours28d)} hrs",
                actualLabelHi = "${snapshot.avgViewDurationSec} सेकंड ($avgMinStr मिनट) • ${formatOneDecimal(snapshot.watchHours28d)} घंटे",
                benchmarkNoteEn = "Estimate only: Shorts vs long-form require different duration targets.",
                benchmarkNoteHi = "सिर्फ़ अनुमान: Shorts और लॉन्ग वीडियो के टारगेट अलग होते हैं।",
                insightEn = if (snapshot.avgViewDurationSec >= 210) {
                    "Strong average watch duration suggests viewers stay past your intro."
                } else if (snapshot.avgViewDurationSec >= 90) {
                    "Moderate hold time. Tighten the first 15 seconds and remove slow greetings."
                } else {
                    "Short average duration. If these are long videos, open directly with the value/hook."
                },
                insightHi = if (snapshot.avgViewDurationSec >= 210) {
                    "अच्छा औसत वॉच टाइम दर्शाता है कि दर्शक इंट्रो के बाद भी रुक रहे हैं।"
                } else if (snapshot.avgViewDurationSec >= 90) {
                    "मध्यम रिटेंशन। शुरुआती 15 सेकंड तेज़ करें और लंबा परिचय हटाएँ।"
                } else {
                    "औसत देखने का समय कम है। यदि ये लॉन्ग वीडियो हैं, तो सीधे मुख्य हुक से शुरुआत करें।"
                },
            ),
            PillarEvaluation(
                id = "consistency",
                titleEn = "Upload Consistency",
                titleHi = "अपलोड निरंतरता",
                score = consistencyScore,
                actualLabelEn = "${snapshot.uploads28d} uploads in 28 days",
                actualLabelHi = "28 दिनों में ${snapshot.uploads28d} वीडियो",
                benchmarkNoteEn = "General estimate: 4–12 steady uploads/month help viewer habits.",
                benchmarkNoteHi = "सामान्य अनुमान: महीने में 4–12 नियमित अपलोड दर्शकों की आदत बनाते हैं।",
                insightEn = when {
                    snapshot.uploads28d >= 8 -> "High publishing cadence. Ensure quality and pacing stay consistent."
                    snapshot.uploads28d >= 4 -> "Balanced monthly rhythm (roughly 1+ video/week)."
                    snapshot.uploads28d >= 1 -> "Light upload rhythm. Aim for a realistic repeatable weekly slot."
                    else -> "No uploads recorded in the last 28 days. Restart with one focused video."
                },
                insightHi = when {
                    snapshot.uploads28d >= 8 -> "बहुत अच्छी अपलोड गति। साथ में क्वालिटी बनाए रखना ज़रूरी है।"
                    snapshot.uploads28d >= 4 -> "संतुलित गति (लगभग हर हफ्ते 1 या ज़्यादा वीडियो)।"
                    snapshot.uploads28d >= 1 -> "कम अपलोड। एक आसान और टिकाऊ साप्ताहिक शेड्यूल तय करें।"
                    else -> "पिछले 28 दिनों में कोई अपलोड नहीं। एक छोटे व साफ़ वीडियो से शुरुआत करें।"
                },
            ),
            PillarEvaluation(
                id = "engagement",
                titleEn = "Audience Engagement",
                titleHi = "ऑडियंस एंगेजमेंट",
                score = engagementScore,
                actualLabelEn = "$engStr% (${formatCompact(snapshot.likes28d)} likes, ${formatCompact(snapshot.comments28d)} comments)",
                actualLabelHi = "$engStr% (${formatCompact(snapshot.likes28d)} लाइक, ${formatCompact(snapshot.comments28d)} कमेंट)",
                benchmarkNoteEn = "General benchmark estimate: 3%–6%+ combined likes & comments per view.",
                benchmarkNoteHi = "सामान्य अनुमानित मानक: प्रति व्यू 3%–6%+ (लाइक और कमेंट मिलाकर)।",
                insightEn = if (engagementRate >= 5.0) {
                    "Active community response! Reply to comments and mine them for next video ideas."
                } else if (engagementRate >= 2.5) {
                    "Solid engagement. Add one specific question mid-video to spark comments."
                } else {
                    "Low interaction ratio. Give viewers a clear reason to comment their opinion or question."
                },
                insightHi = if (engagementRate >= 5.0) {
                    "दर्शक काफ़ी सक्रिय हैं! कमेंट्स के जवाब दें और उन्हीं से नए टॉपिक चुनें।"
                } else if (engagementRate >= 2.5) {
                    "ठीक एंगेजमेंट। वीडियो के बीच में दर्शकों से एक साफ़ सवाल पूछें।"
                } else {
                    "एंगेजमेंट कम है। दर्शकों को कमेंट में अपनी राय या सवाल लिखने का कारण दें।"
                },
            ),
            PillarEvaluation(
                id = "velocity",
                titleEn = "View-to-Sub Velocity",
                titleHi = "व्यूज़ और सब्सक्राइबर अनुपात",
                score = velocityScore,
                actualLabelEn = "${velStr}x (28d views / subscribers)",
                actualLabelHi = "${velStr}x (28 दिन व्यूज़ / सब्सक्राइबर)",
                benchmarkNoteEn = "General estimate: ≥ 1.0x monthly means active reach beyond old subscribers.",
                benchmarkNoteHi = "सामान्य अनुमान: ≥ 1.0x का मतलब पुराने सब्सक्राइबर्स के बाहर भी पहुँच।",
                insightEn = if (velocityRatio >= 1.5) {
                    "Strong discovery reach compared to channel subscriber size."
                } else if (velocityRatio >= 0.5) {
                    "Steady reach. Refresh older high-impression videos' titles and end screens."
                } else {
                    "Discovery looks narrow. Target clearer search intent and timely category topics."
                },
                insightHi = if (velocityRatio >= 1.5) {
                    "आपके सब्सक्राइबर बेस के मुकाबले नई पहुँच बहुत अच्छी है।"
                } else if (velocityRatio >= 0.5) {
                    "स्थिर पहुँच। पुराने अच्छे वीडियो के टाइटल और एंड-स्क्रीन अपडेट करें।"
                } else {
                    "नई पहुँच सीमित दिख रही है। अधिक सर्च होने वाले व ताज़ा टॉपिक चुनें।"
                },
            ),
        )

        val overallScore = (
            ctrScore * 0.25 +
                retentionScore * 0.25 +
                consistencyScore * 0.18 +
                engagementScore * 0.16 +
                velocityScore * 0.16
            ).roundToInt().coerceIn(0, 100)

        val (gradeEn, gradeHi) = when {
            overallScore >= 80 -> "Strong Foundation" to "मज़बूत स्थिति"
            overallScore >= 60 -> "Growing Momentum" to "बढ़ती रफ़्तार"
            overallScore >= 40 -> "Needs Optimization" to "सुधार की ज़रूरत"
            else -> "Early / Recovery Stage" to "शुरुआती / सुधार चरण"
        }

        val sortedByScore = pillars.sortedByDescending { it.score }
        val strengthsEn = sortedByScore.filter { it.score >= 65 }.take(3).map {
            "${it.titleEn} (${it.score}/100): ${it.insightEn}"
        }.ifEmpty {
            listOf("Baseline captured honestly. Use the 7-day plan below to raise your first key pillar.")
        }
        val strengthsHi = sortedByScore.filter { it.score >= 65 }.take(3).map {
            "${it.titleHi} (${it.score}/100): ${it.insightHi}"
        }.ifEmpty {
            listOf("आपका वास्तविक बेसलाइन डेटा सेव हो गया है। नीचे दिए 7-दिन के प्लान से पहला सुधार शुरू करें।")
        }

        val weakestPillars = pillars.sortedBy { it.score }.take(3)
        val weaknessesEn = weakestPillars.filter { it.score < 70 }.map {
            "${it.titleEn} (${it.score}/100): ${it.insightEn}"
        }.ifEmpty {
            listOf("No severe weakness flagged by these manual ratios. Keep testing one new format monthly.")
        }
        val weaknessesHi = weakestPillars.filter { it.score < 70 }.map {
            "${it.titleHi} (${it.score}/100): ${it.insightHi}"
        }.ifEmpty {
            listOf("इन मैनुअल आँकड़ों में कोई बड़ी कमी नहीं मिली। हर महीने एक नया फ़ॉर्मैट टेस्ट करते रहें।")
        }

        val catEn = Phase1Catalog.findCategoryName(snapshot.categoryId, isHindi = false)
        val catHi = Phase1Catalog.findCategoryName(snapshot.categoryId, isHindi = true)
        val titleAudits = auditTitles(snapshot.recentTitlesRaw)

        val opportunitiesEn = buildList {
            add("Build a 3-part repeatable series inside $catEn answering beginner questions viewers search most.")
            if (snapshot.ctrPercent < 5.5) {
                add("Redesign thumbnails on your top 3 impression videos from the last 28 days (keep under 4 words).")
            }
            if (snapshot.uploads28d < 4) {
                add("Test 2 short vertical clips alongside 1 main long-form video to maintain weekly momentum.")
            }
            if (titleAudits.any { !it.isGoodLength }) {
                add("Trim or clarify video titles that fall outside the 35–70 character readability range.")
            }
            add("Note: Real competitor & live trend gaps will unlock in Phase 4 without inventing data.")
        }

        val opportunitiesHi = buildList {
            add("$catHi कैटेगरी में शुरुआती दर्शकों के सबसे ज़्यादा पूछे जाने वाले सवालों पर 3 वीडियो की सीरीज़ बनाएँ।")
            if (snapshot.ctrPercent < 5.5) {
                add("पिछले 28 दिनों के टॉप 3 इम्प्रेशन वाले वीडियो के थंबनेल दोबारा टेस्ट करें (4 से कम शब्द रखें)।")
            }
            if (snapshot.uploads28d < 4) {
                add("साप्ताहिक रफ़्तार बनाए रखने के लिए 1 लॉन्ग वीडियो के साथ 2 छोटे Shorts जोड़कर देखें।")
            }
            if (titleAudits.any { !it.isGoodLength }) {
                add("जिन टाइटल की लंबाई 35–70 अक्षरों से बाहर है, उन्हें और साफ़ व छोटा करें।")
            }
            add("नोट: असली कॉम्पिटिटर व लाइव ट्रेंड गैप विश्लेषण Phase 4 में जुड़ेगा।")
        }

        val focus1 = weakestPillars.firstOrNull()?.titleEn ?: "Packaging"
        val focus1Hi = weakestPillars.firstOrNull()?.titleHi ?: "पैकेजिंग"

        val plan7Days = listOf(
            GrowthPlanItem(
                titleEn = "Fix your #1 bottleneck: $focus1",
                titleHi = "सबसे बड़ी कमी सुधारें: $focus1Hi",
                detailEn = "Review your last 3 uploads in YouTube Studio and apply one focused change based on the insight above.",
                detailHi = "YouTube Studio में अपने पिछले 3 वीडियो देखें और ऊपर दिए सुझाव के आधार पर एक मुख्य सुधार लागू करें।",
            ),
            GrowthPlanItem(
                titleEn = "Draft 3 clear titles before filming",
                titleHi = "शूटिंग से पहले 3 साफ़ टाइटल लिखें",
                detailEn = "Keep titles between 35–70 characters with one clear promise or outcome.",
                detailHi = "हर टाइटल 35–70 अक्षरों के बीच रखें और दर्शक को मिलने वाला मुख्य फ़ायदा साफ़ लिखें।",
            ),
            GrowthPlanItem(
                titleEn = "Tighten the first 15 seconds",
                titleHi = "शुरुआती 15 सेकंड तेज़ और स्पष्ट करें",
                detailEn = "Open directly with the topic value instead of a long channel greeting.",
                detailHi = "लंबे स्वागत के बजाय सीधे वीडियो के मुख्य टॉपिक और वादे से शुरुआत करें।",
            ),
        )

        val plan30Days = listOf(
            GrowthPlanItem(
                titleEn = "Lock a repeatable $catEn schedule",
                titleHi = "$catHi के लिए एक आसान साप्ताहिक शेड्यूल तय करें",
                detailEn = "Target ${maxOf(4, snapshot.uploads28d + 2)} steady uploads over the next 28–30 days.",
                detailHi = "अगले 28–30 दिनों में कम से कम ${maxOf(4, snapshot.uploads28d + 2)} नियमित वीडियो का लक्ष्य रखें।",
            ),
            GrowthPlanItem(
                titleEn = "Audit audience comments for topic gaps",
                titleHi = "दर्शकों के कमेंट्स से नए टॉपिक खोजें",
                detailEn = "Turn recurring viewer questions into dedicated follow-up videos or Shorts.",
                detailHi = "बार-बार पूछे जाने वाले सवालों पर अगले वीडियो या Shorts बनाएँ।",
            ),
            GrowthPlanItem(
                titleEn = "Record a follow-up Channel Doctor snapshot",
                titleHi = "30 दिन बाद नया चैनल डॉक्टर स्नैपशॉट सेव करें",
                detailEn = "Compare real before/after CTR, watch hours, and engagement right here in History.",
                detailHi = "हिस्ट्री टैब में असली पहले और बाद के CTR, वॉच टाइम और एंगेजमेंट की तुलना करें।",
            ),
        )

        val plan90Days = listOf(
            GrowthPlanItem(
                titleEn = "Build 2 signature series formats",
                titleHi = "2 भरोसेमंद सीरीज़ फ़ॉर्मैट तैयार करें",
                detailEn = "Double down only on formats where your actual retention and CTR stay strongest.",
                detailHi = "सिर्फ़ उन्हीं वीडियो फ़ॉर्मैट को बढ़ाएँ जहाँ आपका असली रिटेंशन और CTR सबसे मज़बूत रहे।",
            ),
            GrowthPlanItem(
                titleEn = "Refresh top evergreen library videos",
                titleHi = "पुराने उपयोगी वीडियो को अपडेट करें",
                detailEn = "Improve end screens, pinned comments, and descriptions linking into playlists.",
                detailHi = "एंड-स्क्रीन, पिन कमेंट और प्लेलिस्ट लिंक जोड़कर दर्शकों का सेशन समय बढ़ाएँ।",
            ),
            GrowthPlanItem(
                titleEn = "Re-evaluate quarterly milestones honestly",
                titleHi = "तिमाही प्रगति की ईमानदार समीक्षा करें",
                detailEn = "Track growth trends without chasing shortcuts or fake engagement services.",
                detailHi = "किसी शॉर्टकट या नकली एंगेजमेंट के बिना असली दर्शकों की ग्रोथ पर ध्यान दें।",
            ),
        )

        return ChannelHealthReport(
            overallScore = overallScore,
            gradeLabelEn = gradeEn,
            gradeLabelHi = gradeHi,
            pillars = pillars,
            strengthsEn = strengthsEn,
            strengthsHi = strengthsHi,
            weaknessesEn = weaknessesEn,
            weaknessesHi = weaknessesHi,
            opportunitiesEn = opportunitiesEn,
            opportunitiesHi = opportunitiesHi,
            titleAudits = titleAudits,
            plan7Days = plan7Days,
            plan30Days = plan30Days,
            plan90Days = plan90Days,
        )
    }

    private fun scoreCtr(ctr: Double, impressions: Long): Int {
        if (impressions <= 0L) return 35
        return when {
            ctr >= 8.0 -> 95
            ctr >= 6.0 -> 82
            ctr >= 4.5 -> 68
            ctr >= 3.0 -> 50
            ctr > 0.0 -> 32
            else -> 20
        }
    }

    private fun scoreRetention(avgSec: Int, watchHours: Double, views28d: Long): Int {
        if (views28d <= 0L && watchHours <= 0.0) return 30
        return when {
            avgSec >= 300 -> 95
            avgSec >= 210 -> 82
            avgSec >= 120 -> 67
            avgSec >= 60 -> 50
            avgSec >= 25 -> 38
            else -> 22
        }
    }

    private fun scoreConsistency(uploads28d: Int): Int {
        return when {
            uploads28d >= 12 -> 95
            uploads28d >= 8 -> 88
            uploads28d >= 4 -> 76
            uploads28d >= 2 -> 54
            uploads28d == 1 -> 38
            else -> 15
        }
    }

    private fun scoreEngagement(ratePercent: Double, views28d: Long): Int {
        if (views28d <= 0L) return 30
        return when {
            ratePercent >= 7.0 -> 95
            ratePercent >= 5.0 -> 84
            ratePercent >= 3.0 -> 68
            ratePercent >= 1.5 -> 50
            ratePercent > 0.0 -> 34
            else -> 18
        }
    }

    private fun scoreVelocity(ratio: Double, views28d: Long, subs: Long): Int {
        if (subs <= 0L) return if (views28d > 100) 60 else 30
        return when {
            ratio >= 3.0 -> 95
            ratio >= 1.5 -> 82
            ratio >= 0.8 -> 68
            ratio >= 0.3 -> 48
            ratio > 0.0 -> 32
            else -> 18
        }
    }

    private fun auditTitles(raw: String): List<TitleAuditItem> {
        val lines = raw.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(10)

        return lines.map { title ->
            val len = title.length
            val goodLen = len in 35..70
            val tooShort = len < 35
            val tooLong = len > 70
            val allCaps = title.any { it.isLetter() } && title == title.uppercase() && title.any { it in 'A'..'Z' }

            val noteEn = when {
                allCaps -> "Avoid ALL CAPS — easier to read in Title Case."
                tooShort -> "Short ($len chars). Add a clearer benefit or keyword (35–70 chars ideal)."
                tooLong -> "Long ($len chars). Key words may get truncated on mobile (35–70 chars ideal)."
                else -> "Clean length ($len chars) for mobile readability."
            }
            val noteHi = when {
                allCaps -> "पूरा ALL CAPS न लिखें — पढ़ने में साफ नहीं लगता।"
                tooShort -> "छोटा टाइटल ($len अक्षर)। स्पष्ट कीवर्ड/फ़ायदा जोड़ें (35–70 अक्षर बेहतर)।"
                tooLong -> "लंबा टाइटल ($len अक्षर)। मोबाइल पर कट सकता है (35–70 अक्षर बेहतर)।"
                else -> "मोबाइल पर पढ़ने के लिए अच्छी लंबाई ($len अक्षर)।"
            }
            TitleAuditItem(
                title = title,
                lengthChars = len,
                isGoodLength = goodLen && !allCaps,
                noteEn = noteEn,
                noteHi = noteHi,
            )
        }
    }

    private fun formatOneDecimal(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }

    fun formatCompact(value: Long): String {
        return when {
            value >= 1_000_000L -> "${formatOneDecimal(value / 1_000_000.0)}M"
            value >= 1_000L -> "${formatOneDecimal(value / 1_000.0)}K"
            else -> value.toString()
        }
    }
}
