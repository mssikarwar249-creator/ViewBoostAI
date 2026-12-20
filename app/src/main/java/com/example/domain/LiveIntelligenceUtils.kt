package com.example.domain

import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

enum class FreshnessBucket {
    LIVE,      // <= 6 hours
    TODAY,     // <= 24 hours
    RECENT,    // <= 7 days
    OLDER,     // > 7 days
    UNKNOWN,   // missing/unparseable date
}

enum class LiveRegion(val code: String, val geo: String, val labelEn: String, val labelHi: String) {
    INDIA("IN", "IN", "India", "भारत"),
    US("US", "US", "US", "US"),
    UK("GB", "GB", "UK", "UK"),
    GLOBAL("GLOBAL", "US", "Global", "ग्लोबल"),
}

object LiveIntelligenceUtils {
    private const val SIX_HOURS_MS = 6L * 60L * 60L * 1000L
    private const val ONE_DAY_MS = 24L * 60L * 60L * 1000L
    private const val SEVEN_DAYS_MS = 7L * ONE_DAY_MS

    private val YOUTUBE_CHANNEL_ID_REGEX = Regex("^UC[a-zA-Z0-9_-]{20,26}$")
    private val YOUTUBE_CHANNEL_URL_REGEX = Regex("youtube\\.com/channel/(UC[a-zA-Z0-9_-]{20,26})")
    private val HTML_TAG_REGEX = Regex("<[^>]+>")
    private val WHITESPACE_REGEX = Regex("\\s+")

    fun classifyFreshness(publishedAtMillis: Long?, nowMillis: Long = System.currentTimeMillis()): FreshnessBucket {
        if (publishedAtMillis == null || publishedAtMillis <= 0L) return FreshnessBucket.UNKNOWN
        val ageMs = (nowMillis - publishedAtMillis).coerceAtLeast(0L)
        return when {
            ageMs <= SIX_HOURS_MS -> FreshnessBucket.LIVE
            ageMs <= ONE_DAY_MS -> FreshnessBucket.TODAY
            ageMs <= SEVEN_DAYS_MS -> FreshnessBucket.RECENT
            else -> FreshnessBucket.OLDER
        }
    }

    fun normalizeDedupeKey(title: String, articleUrl: String): String {
        val cleanUrl = articleUrl
            .trim()
            .lowercase(Locale.ROOT)
            .substringBefore('#')
            .substringBefore('?')
            .removeSuffix("/")
        val cleanTitle = Normalizer.normalize(title.trim().lowercase(Locale.ROOT), Normalizer.Form.NFKC)
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
        return if (cleanTitle.length >= 10) "t:$cleanTitle" else "u:$cleanUrl"
    }

    fun stripHtml(input: String): String {
        if (input.isBlank()) return ""
        return input
            .replace(HTML_TAG_REGEX, " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace(WHITESPACE_REGEX, " ")
            .trim()
    }

    fun resolveCompetitorFeedUrl(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        if (YOUTUBE_CHANNEL_ID_REGEX.matches(trimmed)) {
            return "https://www.youtube.com/feeds/videos.xml?channel_id=$trimmed"
        }
        val urlMatch = YOUTUBE_CHANNEL_URL_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
        if (!urlMatch.isNullOrBlank()) {
            return "https://www.youtube.com/feeds/videos.xml?channel_id=$urlMatch"
        }
        if (trimmed.startsWith("https://", ignoreCase = true) && !trimmed.contains(' ')) {
            return trimmed
        }
        return null
    }

    fun parseFeedDateMillis(raw: String?): Long? {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return null

        val patterns = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "dd MMM yyyy HH:mm:ss Z",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd",
        )
        for (pattern in patterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = true
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = fmt.parse(text)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
                // Try next format
            }
        }
        return null
    }
}
