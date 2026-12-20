package com.example.domain

import org.json.JSONArray
import org.json.JSONObject

data class SeoPackResult(
    val topic: String,
    val titles: List<String>,
    val description: String,
    val keywords: List<String>,
    val hashtags: List<String>,
    val pinnedComment: String,
    val honestyNote: String,
)

data class ScriptQualityReport(
    val overallScore: Int,
    val hookScore: Int,
    val pacingScore: Int,
    val clarityScore: Int,
    val ctaScore: Int,
    val wordCount: Int,
    val estimatedReadSeconds: Int,
    val summary: String,
    val dropOffRisks: List<String>,
    val improvedHook: String,
    val quickFixes: List<String>,
    val analysisScopeNote: String,
)

data class ThumbnailConceptItem(
    val overlayText: String,
    val focalSubject: String,
    val backgroundMood: String,
    val primaryHex: String,
    val accentHex: String,
    val layoutTip: String,
)

data class ThumbnailConceptPack(
    val videoTitle: String,
    val concepts: List<ThumbnailConceptItem>,
    val readabilityNote: String,
)

object StudioJsonParser {
    private const val WORDS_PER_MINUTE_SPEECH = 135.0

    fun estimateWordCount(text: String): Int =
        text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    fun estimateReadSeconds(wordCount: Int): Int =
        if (wordCount <= 0) 0 else ((wordCount / WORDS_PER_MINUTE_SPEECH) * 60.0).toInt().coerceAtLeast(1)

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val item = optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }

    private fun sanitizeHex(raw: String, fallback: String): String {
        val clean = raw.trim()
        return if (Regex("^#[0-9A-Fa-f]{6}$").matches(clean)) clean else fallback
    }

    fun parseSeoPack(rawJson: String, topic: String): SeoPackResult {
        val obj = JSONObject(rawJson)
        return SeoPackResult(
            topic = topic.trim(),
            titles = obj.optJSONArray("titles").toStringList(),
            description = obj.optString("description").trim(),
            keywords = obj.optJSONArray("keywords").toStringList(),
            hashtags = obj.optJSONArray("hashtags").toStringList(),
            pinnedComment = obj.optString("pinnedComment").trim(),
            honestyNote = obj.optString("honestyNote").trim(),
        )
    }

    fun parseScriptReport(rawJson: String, scriptText: String): ScriptQualityReport {
        val obj = JSONObject(rawJson)
        val words = estimateWordCount(scriptText)
        val estSec = estimateReadSeconds(words)
        return ScriptQualityReport(
            overallScore = obj.optInt("overallScore", 0).coerceIn(0, 100),
            hookScore = obj.optInt("hookScore", 0).coerceIn(0, 100),
            pacingScore = obj.optInt("pacingScore", 0).coerceIn(0, 100),
            clarityScore = obj.optInt("clarityScore", 0).coerceIn(0, 100),
            ctaScore = obj.optInt("ctaScore", 0).coerceIn(0, 100),
            wordCount = words,
            estimatedReadSeconds = estSec,
            summary = obj.optString("summary").trim(),
            dropOffRisks = obj.optJSONArray("dropOffRisks").toStringList(),
            improvedHook = obj.optString("improvedHook").trim(),
            quickFixes = obj.optJSONArray("quickFixes").toStringList(),
            analysisScopeNote = obj.optString("analysisScopeNote").trim(),
        )
    }

    fun parseThumbnailPack(rawJson: String, videoTitle: String): ThumbnailConceptPack {
        val obj = JSONObject(rawJson)
        val arr = obj.optJSONArray("concepts")
        val concepts = buildList {
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val overlay = item.optString("overlayText").trim()
                    if (overlay.isEmpty()) continue
                    add(
                        ThumbnailConceptItem(
                            overlayText = overlay,
                            focalSubject = item.optString("focalSubject").trim(),
                            backgroundMood = item.optString("backgroundMood").trim(),
                            primaryHex = sanitizeHex(item.optString("primaryHex"), "#111827"),
                            accentHex = sanitizeHex(item.optString("accentHex"), "#F59E0B"),
                            layoutTip = item.optString("layoutTip").trim(),
                        ),
                    )
                }
            }
        }
        return ThumbnailConceptPack(
            videoTitle = videoTitle.trim(),
            concepts = concepts,
            readabilityNote = obj.optString("readabilityNote").trim(),
        )
    }
}
