package com.example.data.ai

import android.graphics.Bitmap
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

private const val TAG = "GeminiGrowthService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

class GeminiGrowthService {

    private fun buildSystemInstruction(): Content = content {
        text(
            """
            You are ViewBoost AI, an honest, practical YouTube Growth Consultant for Hindi and English creators.
            Strict honesty rules:
            - Never invent, guess, or fabricate channel metrics, views, subscribers, CTR, watch time, or live trends.
            - Never promise or guarantee views, subscribers, viral rankings, or income.
            - Never claim to analyze video footage or audio unless the user actually provided the transcript or thumbnail image.
            - Keep answers clear, beginner-friendly, actionable, and written in the requested language (Hindi or English).
            - Clearly distinguish estimates/suggestions from actual user metrics.
            """.trimIndent(),
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = buildSystemInstruction(),
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryChatModel by lazy {
        createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val videoAuditSchema = Schema.obj(
        properties = mapOf(
            "overallScore" to Schema.integer(description = "Estimated text/packaging readiness score 0-100"),
            "titleScore" to Schema.integer(description = "Title clarity, curiosity, and length score 0-100"),
            "hookScore" to Schema.integer(description = "Opening hook/script pacing score 0-100; 0 if no script provided"),
            "seoScore" to Schema.integer(description = "Description and tag relevance score 0-100"),
            "readabilityScore" to Schema.integer(description = "Beginner readability and structure score 0-100"),
            "summary" to Schema.string(description = "Concise 2-sentence honest diagnosis"),
            "strengths" to Schema.array(Schema.string(), description = "2-4 real strengths observed in provided input"),
            "fixes" to Schema.array(Schema.string(), description = "3-5 concrete, prioritized improvements"),
            "improvedTitles" to Schema.array(Schema.string(), description = "3 stronger alternative video titles"),
            "hookRewrite" to Schema.string(description = "Improved 10-15 second opening hook rewrite"),
            "suggestedTags" to Schema.array(Schema.string(), description = "6-10 relevant YouTube SEO keywords/tags"),
            "visualFeedback" to Schema.string(description = "Thumbnail feedback if an image was attached; otherwise state clearly that no image was analyzed"),
            "analysisScopeNote" to Schema.string(description = "Explicit statement of exactly what inputs were analyzed (text only vs text + thumbnail) and that video/audio files were not processed"),
        ),
    )

    private fun createVideoAuditModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = buildSystemInstruction(),
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = videoAuditSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryVideoAuditModel by lazy {
        createVideoAuditModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackVideoAuditModel by lazy {
        createVideoAuditModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private val growthStrategySchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Concise 2-sentence tailored strategy summary"),
            "videoIdeas" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Clickable, honest video title"),
                        "format" to Schema.string(description = "Short, Long-form, Live, or Series"),
                        "angle" to Schema.string(description = "Unique value angle for the viewer"),
                        "hook" to Schema.string(description = "Opening 1-sentence hook"),
                    ),
                ),
                description = "5 actionable video ideas",
            ),
            "hooks" to Schema.array(Schema.string(), description = "3 ready-to-speak opening hooks"),
            "scriptOutline" to Schema.array(Schema.string(), description = "5-6 sequential script beats"),
            "descriptionDraft" to Schema.string(description = "SEO-friendly video description draft"),
            "keywords" to Schema.array(Schema.string(), description = "8-10 search keywords"),
            "hashtags" to Schema.array(Schema.string(), description = "5-8 concise hashtags"),
            "thumbnailConcept" to Schema.string(description = "Text-only high-contrast thumbnail layout concept (max 3 words overlay)"),
            "sevenDayPlan" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "day" to Schema.string(description = "Day 1 to Day 7 label"),
                        "action" to Schema.string(description = "Specific creator task for that day"),
                    ),
                ),
                description = "7-day execution checklist",
            ),
            "honestyDisclaimer" to Schema.string(description = "Short note that suggestions are estimates and do not guarantee views, rankings, or income"),
        ),
    )

    private fun createStrategyModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = buildSystemInstruction(),
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = growthStrategySchema
                maxOutputTokens = 6144
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val primaryStrategyModel by lazy {
        createStrategyModel(PRIMARY_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackStrategyModel by lazy {
        createStrategyModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        historyTurns: List<Pair<Boolean, String>>,
        userMessage: String,
        contextBlock: String,
        languageCode: String,
        onPartialText: (String) -> Unit,
    ): String {
        val langName = if (languageCode == "hi") "simple Hindi (Devanagari, friendly beginner tone)" else "clear, concise English"
        val chatHistory = historyTurns.takeLast(12).map { (isUser, msg) ->
            content(role = if (isUser) "user" else "model") {
                text(msg)
            }
        }
        val promptWithContext = buildString {
            appendLine("[Response language: $langName]")
            if (contextBlock.isNotBlank()) {
                appendLine("[Creator context - actual saved data only]")
                appendLine(contextBlock)
            }
            appendLine()
            append(userMessage.trim())
        }

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(promptWithContext).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onPartialText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun generateVideoAuditJson(
        title: String,
        description: String,
        scriptOrTranscript: String,
        tags: String,
        thumbnailBitmap: Bitmap?,
        categoryName: String,
        languageCode: String,
    ): String {
        val langName = if (languageCode == "hi") "Hindi (Devanagari, simple terms; keep English YouTube SEO keywords natural)" else "English"
        val hasThumbnail = thumbnailBitmap != null
        val promptContent = content {
            text(
                buildString {
                    appendLine("Audit this YouTube video draft as ViewBoost AI Video Doctor.")
                    appendLine("Write all explanations in: $langName")
                    appendLine("Channel category: $categoryName")
                    appendLine("Video Title: ${title.trim()}")
                    appendLine("Description: ${description.trim().ifEmpty { "(not provided)" }}")
                    appendLine("Script / Transcript / Hook: ${scriptOrTranscript.trim().ifEmpty { "(not provided)" }}")
                    appendLine("Tags / Keywords: ${tags.trim().ifEmpty { "(not provided)" }}")
                    if (hasThumbnail) {
                        appendLine("A thumbnail image IS attached. Give honest, specific visual contrast, text-legibility, and focal-point feedback.")
                    } else {
                        appendLine("NO thumbnail image was attached. In visualFeedback and analysisScopeNote, explicitly state that only text metadata was analyzed — NOT video visuals or audio.")
                    }
                    appendLine("Never claim to have watched the video or listened to the audio file.")
                    appendLine("If script/transcript was not provided, set hookScore to 0 and explain clearly.")
                },
            )
            if (thumbnailBitmap != null) {
                image(thumbnailBitmap)
            }
        }

        return runWithFallback(primaryVideoAuditModel, fallbackVideoAuditModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
    }

    suspend fun generateGrowthStrategyJson(
        topic: String,
        goal: String,
        targetFormat: String,
        categoryName: String,
        channelContext: String,
        languageCode: String,
    ): String {
        val langName = if (languageCode == "hi") "Hindi (Devanagari, simple creator-friendly style; keep technical SEO tags/hashtags searchable)" else "English"
        val prompt = buildString {
            appendLine("Create a practical YouTube Growth Strategy Pack for a creator.")
            appendLine("Write explanations in: $langName")
            appendLine("Category: $categoryName")
            appendLine("Topic / Niche focus: ${topic.trim()}")
            appendLine("Main goal: ${goal.trim().ifEmpty { "Consistent audience growth and better packaging" }}")
            appendLine("Preferred video format: $targetFormat")
            if (channelContext.isNotBlank()) {
                appendLine("Actual saved channel snapshot context (do not invent missing values):")
                appendLine(channelContext)
            } else {
                appendLine("No live channel snapshot is connected yet — tailor suggestions to the topic and category honestly.")
            }
            appendLine("Include 5 video ideas, 3 spoken opening hooks, a 5-6 beat script outline, SEO description draft, keywords, hashtags, a concise thumbnail concept, and a 7-day plan.")
            appendLine("Do not guarantee views, subscribers, rankings, or income.")
        }

        return runWithFallback(primaryStrategyModel, fallbackStrategyModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
    }
}
