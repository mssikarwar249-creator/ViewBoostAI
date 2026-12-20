package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiStudioService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiStudioService {

    private fun systemInstruction(): Content = content {
        text(
            """
            You are ViewBoost AI Creator Studio (SEO, Script Quality & Thumbnail Concept specialist).
            Strict honesty rules:
            - Never guarantee search rankings, viral reach, views, subscribers, or income.
            - For Script Analysis, analyze ONLY the pasted text (never claim to hear audio or watch footage).
            - For Thumbnail Studio, provide text/color/layout briefs only (never claim an actual image file was generated).
            - Write explanations in the requested language (Hindi or English), keeping searchable YouTube SEO keywords/hashtags natural.
            """.trimIndent(),
        )
    }

    private val seoSchema = Schema.obj(
        properties = mapOf(
            "titles" to Schema.array(Schema.string(), description = "5 clear, high-CTR honest video titles"),
            "description" to Schema.string(description = "Structured YouTube description with intro, bullet value & CTA"),
            "keywords" to Schema.array(Schema.string(), description = "10-12 searchable YouTube keywords/tags"),
            "hashtags" to Schema.array(Schema.string(), description = "5-8 concise #hashtags"),
            "pinnedComment" to Schema.string(description = "Engaging pinned comment question for viewers"),
            "honestyNote" to Schema.string(description = "Short note that SEO suggestions are estimates, not ranking guarantees"),
        ),
    )

    private fun seoModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            systemInstruction = systemInstruction(),
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = seoSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
        )

    private val primarySeo by lazy { seoModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackSeo by lazy { seoModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val scriptSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Estimated text script quality score 0-100"),
            "hookScore" to Schema.integer(description = "Opening 15-second hook strength 0-100"),
            "pacingScore" to Schema.integer(description = "Text pacing, sentence length & retention rhythm 0-100"),
            "clarityScore" to Schema.integer(description = "Simple beginner clarity & flow 0-100"),
            "ctaScore" to Schema.integer(description = "Natural call-to-action effectiveness 0-100"),
            "summary" to Schema.string(description = "Concise 2-sentence honest review"),
            "dropOffRisks" to Schema.array(Schema.string(), description = "3-4 places viewers might lose interest"),
            "improvedHook" to Schema.string(description = "Punchier 15-second rewrite of the opening hook"),
            "quickFixes" to Schema.array(Schema.string(), description = "3-5 actionable script edits"),
            "analysisScopeNote" to Schema.string(description = "State clearly only pasted text was analyzed — not audio delivery or visuals"),
        ),
    )

    private fun scriptModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            systemInstruction = systemInstruction(),
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = scriptSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
        )

    private val primaryScript by lazy { scriptModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackScript by lazy { scriptModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val thumbnailSchema = Schema.obj(
        properties = mapOf(
            "concepts" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "overlayText" to Schema.string(description = "Bold 2-4 word thumbnail overlay text"),
                        "focalSubject" to Schema.string(description = "Main visual subject/expression to shoot"),
                        "backgroundMood" to Schema.string(description = "Background setting/contrast description"),
                        "primaryHex" to Schema.string(description = "Background hex color like #0F172A"),
                        "accentHex" to Schema.string(description = "High-contrast accent/text hex like #FACC15"),
                        "layoutTip" to Schema.string(description = "Short composition tip (rule of thirds, arrow, split)"),
                    ),
                ),
                description = "3 distinct high-contrast thumbnail concepts",
            ),
            "readabilityNote" to Schema.string(description = "Short mobile legibility tip & reminder that this is a text/layout brief"),
        ),
    )

    private fun thumbnailModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            systemInstruction = systemInstruction(),
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = thumbnailSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            },
        )

    private val primaryThumb by lazy { thumbnailModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackThumb by lazy { thumbnailModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private fun isTransient(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun runStreamingJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
    ): String {
        val block: suspend (GenerativeModel) -> String = { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransient(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateSeoPackJson(
        topic: String,
        targetAudience: String,
        format: String,
        categoryName: String,
        languageCode: String,
    ): String {
        val lang = if (languageCode == "hi") "Hindi (Devanagari, beginner-friendly; keep YouTube SEO keywords/tags searchable)" else "English"
        val prompt = """
            Generate a YouTube SEO Studio pack.
            Language for explanations/titles: $lang
            Category: $categoryName
            Topic: ${topic.trim()}
            Target Audience: ${targetAudience.trim().ifEmpty { "General YouTube viewers" }}
            Format: $format
            Provide 5 titles, a clean structured description, 10-12 keywords, 5-8 hashtags, and 1 pinned comment.
        """.trimIndent()
        return runStreamingJson(primarySeo, fallbackSeo, prompt)
    }

    suspend fun generateScriptAuditJson(
        scriptText: String,
        format: String,
        categoryName: String,
        languageCode: String,
    ): String {
        val lang = if (languageCode == "hi") "Hindi (Devanagari, simple creator-friendly advice)" else "English"
        val prompt = """
            Audit this pasted YouTube script draft (TEXT ONLY — do not claim audio or video analysis).
            Response language: $lang
            Category: $categoryName
            Video Format: $format
            Script draft:
            ${scriptText.trim()}
        """.trimIndent()
        return runStreamingJson(primaryScript, fallbackScript, prompt)
    }

    suspend fun generateThumbnailConceptsJson(
        videoTitle: String,
        mood: String,
        categoryName: String,
        languageCode: String,
    ): String {
        val lang = if (languageCode == "hi") "Hindi (Devanagari; short 2-3 word bold overlay text can be Hindi/Hinglish/English)" else "English"
        val prompt = """
            Create 3 high-contrast YouTube thumbnail concept briefs (no image file generation — visual layout brief only).
            Language: $lang
            Category: $categoryName
            Video Title: ${videoTitle.trim()}
            Desired Style/Mood: ${mood.trim().ifEmpty { "Bold, clean, mobile-readable" }}
            Return valid 6-digit hex colors (#RRGGBB) with strong contrast between primaryHex and accentHex.
        """.trimIndent()
        return runStreamingJson(primaryThumb, fallbackThumb, prompt)
    }
}
