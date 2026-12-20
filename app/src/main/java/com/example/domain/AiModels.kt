package com.example.domain

import org.json.JSONArray
import org.json.JSONObject

data class VideoAuditReport(
    val overallScore: Int,
    val titleScore: Int,
    val hookScore: Int,
    val seoScore: Int,
    val readabilityScore: Int,
    val summary: String,
    val strengths: List<String>,
    val fixes: List<String>,
    val improvedTitles: List<String>,
    val hookRewrite: String,
    val suggestedTags: List<String>,
    val visualFeedback: String,
    val analysisScopeNote: String,
    val usedThumbnailImage: Boolean,
)

data class StrategyVideoIdea(
    val title: String,
    val format: String,
    val angle: String,
    val hook: String,
)

data class StrategyDayTask(
    val day: String,
    val action: String,
)

data class GrowthStrategyPlan(
    val topic: String,
    val summary: String,
    val videoIdeas: List<StrategyVideoIdea>,
    val hooks: List<String>,
    val scriptOutline: List<String>,
    val descriptionDraft: String,
    val keywords: List<String>,
    val hashtags: List<String>,
    val thumbnailConcept: String,
    val sevenDayPlan: List<StrategyDayTask>,
    val honestyDisclaimer: String,
)

object AiJsonParser {
    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val item = optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }

    fun parseVideoAudit(rawJson: String, usedThumbnailImage: Boolean): VideoAuditReport {
        val obj = JSONObject(rawJson)
        return VideoAuditReport(
            overallScore = obj.optInt("overallScore", 0).coerceIn(0, 100),
            titleScore = obj.optInt("titleScore", 0).coerceIn(0, 100),
            hookScore = obj.optInt("hookScore", 0).coerceIn(0, 100),
            seoScore = obj.optInt("seoScore", 0).coerceIn(0, 100),
            readabilityScore = obj.optInt("readabilityScore", 0).coerceIn(0, 100),
            summary = obj.optString("summary").trim(),
            strengths = obj.optJSONArray("strengths").toStringList(),
            fixes = obj.optJSONArray("fixes").toStringList(),
            improvedTitles = obj.optJSONArray("improvedTitles").toStringList(),
            hookRewrite = obj.optString("hookRewrite").trim(),
            suggestedTags = obj.optJSONArray("suggestedTags").toStringList(),
            visualFeedback = obj.optString("visualFeedback").trim(),
            analysisScopeNote = obj.optString("analysisScopeNote").trim(),
            usedThumbnailImage = usedThumbnailImage,
        )
    }

    fun parseGrowthStrategy(rawJson: String, topic: String): GrowthStrategyPlan {
        val obj = JSONObject(rawJson)
        val ideasArr = obj.optJSONArray("videoIdeas")
        val ideas = buildList {
            if (ideasArr != null) {
                for (i in 0 until ideasArr.length()) {
                    val item = ideasArr.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    if (title.isEmpty()) continue
                    add(
                        StrategyVideoIdea(
                            title = title,
                            format = item.optString("format").trim(),
                            angle = item.optString("angle").trim(),
                            hook = item.optString("hook").trim(),
                        ),
                    )
                }
            }
        }

        val planArr = obj.optJSONArray("sevenDayPlan")
        val sevenDay = buildList {
            if (planArr != null) {
                for (i in 0 until planArr.length()) {
                    val item = planArr.optJSONObject(i) ?: continue
                    val action = item.optString("action").trim()
                    if (action.isEmpty()) continue
                    add(
                        StrategyDayTask(
                            day = item.optString("day", "Day ${i + 1}").trim(),
                            action = action,
                        ),
                    )
                }
            }
        }

        return GrowthStrategyPlan(
            topic = topic.trim(),
            summary = obj.optString("summary").trim(),
            videoIdeas = ideas,
            hooks = obj.optJSONArray("hooks").toStringList(),
            scriptOutline = obj.optJSONArray("scriptOutline").toStringList(),
            descriptionDraft = obj.optString("descriptionDraft").trim(),
            keywords = obj.optJSONArray("keywords").toStringList(),
            hashtags = obj.optJSONArray("hashtags").toStringList(),
            thumbnailConcept = obj.optString("thumbnailConcept").trim(),
            sevenDayPlan = sevenDay,
            honestyDisclaimer = obj.optString("honestyDisclaimer").trim(),
        )
    }
}
