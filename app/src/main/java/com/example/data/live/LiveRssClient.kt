package com.example.data.live

import android.util.Xml
import com.example.domain.LiveIntelligenceUtils
import com.example.domain.LiveRegion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.URI
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class ParsedFeedItem(
    val title: String,
    val summary: String,
    val articleUrl: String,
    val sourceName: String,
    val sourceUrl: String,
    val publishedAtMillis: Long?,
    val feedType: String,
    val approxTraffic: String = "",
)

data class FeedFetchOutcome(
    val sourceLabel: String,
    val feedUrl: String,
    val items: List<ParsedFeedItem>,
    val errorMessage: String? = null,
)

class LiveRssClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build(),
) {
    fun buildGoogleTrendsUrl(region: LiveRegion): String =
        "https://trends.google.com/trending/rss?geo=${region.geo}"

    fun buildGoogleNewsCategoryUrl(
        categoryQuery: String,
        region: LiveRegion,
        languageCode: String,
    ): String {
        val encoded = URLEncoder.encode("$categoryQuery youtube OR creator OR trend", "UTF-8")
        val (hl, gl, ceid) = when {
            region == LiveRegion.INDIA && languageCode == "hi" -> Triple("hi", "IN", "IN:hi")
            region == LiveRegion.INDIA -> Triple("en-IN", "IN", "IN:en")
            region == LiveRegion.UK -> Triple("en-GB", "GB", "GB:en")
            region == LiveRegion.GLOBAL -> Triple("en-US", "US", "US:en")
            else -> Triple("en-US", "US", "US:en")
        }
        return "https://news.google.com/rss/search?q=$encoded&hl=$hl&gl=$gl&ceid=$ceid"
    }

    fun buildYouTubeOfficialBlogUrl(): String = "https://blog.youtube/rss/"

    suspend fun fetchFeed(
        sourceLabel: String,
        feedUrl: String,
        feedType: String,
        maxItems: Int = 12,
    ): FeedFetchOutcome = withContext(Dispatchers.IO) {
        if (!feedUrl.startsWith("https://", ignoreCase = true)) {
            return@withContext FeedFetchOutcome(
                sourceLabel = sourceLabel,
                feedUrl = feedUrl,
                items = emptyList(),
                errorMessage = "Only HTTPS feeds are permitted.",
            )
        }
        try {
            val request = Request.Builder()
                .url(feedUrl)
                .header("User-Agent", "ViewBoostAI/1.0 (Android RSS Reader)")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext FeedFetchOutcome(
                        sourceLabel = sourceLabel,
                        feedUrl = feedUrl,
                        items = emptyList(),
                        errorMessage = "HTTP ${response.code}",
                    )
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    return@withContext FeedFetchOutcome(
                        sourceLabel = sourceLabel,
                        feedUrl = feedUrl,
                        items = emptyList(),
                        errorMessage = "Empty feed body",
                    )
                }
                val items = parseXmlFeed(
                    xml = body,
                    defaultSourceLabel = sourceLabel,
                    sourceUrl = feedUrl,
                    feedType = feedType,
                    maxItems = maxItems,
                )
                FeedFetchOutcome(
                    sourceLabel = sourceLabel,
                    feedUrl = feedUrl,
                    items = items,
                )
            }
        } catch (e: Exception) {
            FeedFetchOutcome(
                sourceLabel = sourceLabel,
                feedUrl = feedUrl,
                items = emptyList(),
                errorMessage = e.localizedMessage ?: "Network error",
            )
        }
    }

    internal fun parseXmlFeed(
        xml: String,
        defaultSourceLabel: String,
        sourceUrl: String,
        feedType: String,
        maxItems: Int = 12,
    ): List<ParsedFeedItem> {
        val results = mutableListOf<ParsedFeedItem>()
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(StringReader(xml))
        }

        var insideEntry = false
        var title = ""
        var summary = ""
        var link = ""
        var pubDateRaw = ""
        var sourceName = defaultSourceLabel
        var traffic = ""
        var currentTag = ""

        val hostFallback = try {
            URI(sourceUrl).host?.removePrefix("www.").orEmpty().ifBlank { defaultSourceLabel }
        } catch (_: Exception) {
            defaultSourceLabel
        }

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT && results.size < maxItems) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.orEmpty().lowercase()
                    currentTag = tag
                    if (tag == "item" || tag == "entry") {
                        insideEntry = true
                        title = ""
                        summary = ""
                        link = ""
                        pubDateRaw = ""
                        sourceName = defaultSourceLabel.ifBlank { hostFallback }
                        traffic = ""
                    } else if (insideEntry && tag == "link") {
                        val href = parser.getAttributeValue(null, "href")
                        if (!href.isNullOrBlank()) {
                            link = href.trim()
                        }
                    }
                }

                XmlPullParser.TEXT -> {
                    if (insideEntry) {
                        val txt = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> title += txt
                            "description", "summary", "content", "media:description" -> summary += txt
                            "link" -> if (link.isBlank()) link += txt
                            "pubdate", "published", "updated", "dc:date" -> pubDateRaw += txt
                            "source", "author", "name" -> if (txt.isNotBlank() && sourceName == defaultSourceLabel) {
                                sourceName = txt.trim()
                            }
                            "ht:approx_traffic" -> traffic += txt
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty().lowercase()
                    if (insideEntry && (tag == "item" || tag == "entry")) {
                        val cleanTitle = LiveIntelligenceUtils.stripHtml(title)
                        val cleanLink = link.trim()
                        if (cleanTitle.isNotEmpty() && cleanLink.startsWith("http")) {
                            val cleanSummary = LiveIntelligenceUtils.stripHtml(summary).take(220)
                            val parsedDate = LiveIntelligenceUtils.parseFeedDateMillis(pubDateRaw)
                            results.add(
                                ParsedFeedItem(
                                    title = cleanTitle,
                                    summary = cleanSummary,
                                    articleUrl = cleanLink,
                                    sourceName = LiveIntelligenceUtils.stripHtml(sourceName)
                                        .ifBlank { hostFallback },
                                    sourceUrl = sourceUrl,
                                    publishedAtMillis = parsedDate,
                                    feedType = feedType,
                                    approxTraffic = traffic.trim(),
                                ),
                            )
                        }
                        insideEntry = false
                    }
                    currentTag = ""
                }
            }
            event = parser.next()
        }
        return results
    }
}
