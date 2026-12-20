package com.example.data.youtube

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class YouTubeSyncPayload(
    val channelId: String,
    val channelTitle: String,
    val channelHandle: String,
    val subscribers: Long,
    val totalViews: Long,
    val totalVideos: Int,
    val views28d: Long,
    val watchHours28d: Double,
    val avgViewDurationSec: Int,
    val likes28d: Long,
    val comments28d: Long,
    val uploads28d: Int,
    val recentTitles: List<String>,
    val quotaUnitsConsumed: Int,
    val analyticsAvailable: Boolean,
    val syncedAtMillis: Long = System.currentTimeMillis(),
)

sealed interface YouTubeApiResult {
    data class Success(val payload: YouTubeSyncPayload) : YouTubeApiResult
    data object Unauthorized : YouTubeApiResult
    data class ApiError(val code: Int, val message: String) : YouTubeApiResult
    data class NetworkError(val message: String) : YouTubeApiResult
    data object NoChannelFound : YouTubeApiResult
}

/**
 * Official REST client for YouTube Data API v3 and YouTube Analytics API v2.
 * Follows read-only minimum-scope policy and reports exact quota units consumed.
 * Never fabricates metrics — impressions/CTR remain 0 because basic Analytics v2
 * does not expose browse impressions/CTR (Reporting API CSV jobs are required for that).
 */
class YouTubeApiClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build(),
) {
    suspend fun fetchAuthorizedChannelSnapshot(accessToken: String): YouTubeApiResult =
        withContext(Dispatchers.IO) {
            var quotaUsed = 0
            try {
                // 1) YouTube Data API v3: channels.list (1 quota unit)
                val channelUrl = "https://www.googleapis.com/youtube/v3/channels".toHttpUrl().newBuilder()
                    .addQueryParameter("part", "snippet,statistics,contentDetails")
                    .addQueryParameter("mine", "true")
                    .build()

                val channelResponse = executeGet(channelUrl.toString(), accessToken)
                quotaUsed += 1

                if (channelResponse.code == 401) return@withContext YouTubeApiResult.Unauthorized
                if (!channelResponse.isSuccess) {
                    return@withContext YouTubeApiResult.ApiError(
                        code = channelResponse.code,
                        message = parseGoogleErrorMessage(channelResponse.body),
                    )
                }

                val channelRoot = JSONObject(channelResponse.body)
                val items = channelRoot.optJSONArray("items")
                if (items == null || items.length() == 0) {
                    return@withContext YouTubeApiResult.NoChannelFound
                }

                val channelObj = items.getJSONObject(0)
                val channelId = channelObj.optString("id")
                val snippet = channelObj.optJSONObject("snippet")
                val stats = channelObj.optJSONObject("statistics")
                val contentDetails = channelObj.optJSONObject("contentDetails")

                val channelTitle = snippet?.optString("title").orEmpty().ifBlank { "My YouTube Channel" }
                val channelHandle = snippet?.optString("customUrl").orEmpty()
                val subscribers = stats?.optString("subscriberCount")?.toLongOrNull() ?: 0L
                val totalViews = stats?.optString("viewCount")?.toLongOrNull() ?: 0L
                val totalVideos = stats?.optString("videoCount")?.toIntOrNull() ?: 0
                val uploadsPlaylistId = contentDetails
                    ?.optJSONObject("relatedPlaylists")
                    ?.optString("uploads")
                    .orEmpty()

                // 2) Recent uploads via playlistItems.list (1 quota unit)
                val recentTitles = mutableListOf<String>()
                var uploadsLast28d = 0
                val cutoffMillis = System.currentTimeMillis() - (28L * 24L * 60L * 60L * 1000L)

                if (uploadsPlaylistId.isNotBlank()) {
                    val playlistUrl = "https://www.googleapis.com/youtube/v3/playlistItems".toHttpUrl().newBuilder()
                        .addQueryParameter("part", "snippet")
                        .addQueryParameter("playlistId", uploadsPlaylistId)
                        .addQueryParameter("maxResults", "15")
                        .build()

                    val playlistResp = executeGet(playlistUrl.toString(), accessToken)
                    quotaUsed += 1
                    if (playlistResp.isSuccess) {
                        val pItems = JSONObject(playlistResp.body).optJSONArray("items")
                        if (pItems != null) {
                            for (i in 0 until pItems.length()) {
                                val pSnippet = pItems.getJSONObject(i).optJSONObject("snippet") ?: continue
                                val vTitle = pSnippet.optString("title").trim()
                                if (vTitle.isNotEmpty() && recentTitles.size < 10) {
                                    recentTitles.add(vTitle)
                                }
                                val publishedAt = pSnippet.optString("publishedAt")
                                val pubMillis = parseIsoDateMillis(publishedAt)
                                if (pubMillis != null && pubMillis >= cutoffMillis) {
                                    uploadsLast28d += 1
                                }
                            }
                        }
                    }
                }

                // 3) YouTube Analytics API v2: last 28 days (free Analytics query)
                val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val endCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                val startCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                    add(Calendar.DAY_OF_YEAR, -28)
                }

                val analyticsUrl = "https://youtubeanalytics.googleapis.com/v2/reports".toHttpUrl().newBuilder()
                    .addQueryParameter("ids", "channel==MINE")
                    .addQueryParameter("startDate", dateFmt.format(startCal.time))
                    .addQueryParameter("endDate", dateFmt.format(endCal.time))
                    .addQueryParameter("metrics", "views,estimatedMinutesWatched,averageViewDuration,likes,comments")
                    .build()

                var views28d = 0L
                var watchHours28d = 0.0
                var avgDurationSec = 0
                var likes28d = 0L
                var comments28d = 0L
                var analyticsAvailable = false

                val analyticsResp = executeGet(analyticsUrl.toString(), accessToken)
                if (analyticsResp.isSuccess) {
                    val rows = JSONObject(analyticsResp.body).optJSONArray("rows")
                    if (rows != null && rows.length() > 0) {
                        val row = rows.getJSONArray(0)
                        views28d = row.optLong(0, 0L)
                        val minutesWatched = row.optDouble(1, 0.0)
                        watchHours28d = ((minutesWatched / 60.0) * 10.0).toLong() / 10.0
                        avgDurationSec = row.optInt(2, 0)
                        likes28d = row.optLong(3, 0L)
                        comments28d = row.optLong(4, 0L)
                        analyticsAvailable = true
                    }
                }

                YouTubeApiResult.Success(
                    YouTubeSyncPayload(
                        channelId = channelId,
                        channelTitle = channelTitle,
                        channelHandle = channelHandle,
                        subscribers = subscribers,
                        totalViews = totalViews,
                        totalVideos = totalVideos,
                        views28d = views28d,
                        watchHours28d = watchHours28d,
                        avgViewDurationSec = avgDurationSec,
                        likes28d = likes28d,
                        comments28d = comments28d,
                        uploads28d = uploadsLast28d,
                        recentTitles = recentTitles,
                        quotaUnitsConsumed = quotaUsed,
                        analyticsAvailable = analyticsAvailable,
                    ),
                )
            } catch (e: IOException) {
                YouTubeApiResult.NetworkError(e.localizedMessage ?: "Network connection error.")
            } catch (e: Exception) {
                YouTubeApiResult.ApiError(
                    code = -1,
                    message = e.localizedMessage ?: "Unexpected response parsing error.",
                )
            }
        }

    private data class RawHttpResponse(
        val code: Int,
        val body: String,
    ) {
        val isSuccess: Boolean get() = code in 200..299
    }

    private fun executeGet(url: String, accessToken: String): RawHttpResponse {
        val request = Request.Builder()
            .url(url)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("Accept", "application/json")
            .get()
            .build()
        httpClient.newCall(request).execute().use { response ->
            return RawHttpResponse(
                code = response.code,
                body = response.body?.string().orEmpty(),
            )
        }
    }

    private fun parseGoogleErrorMessage(body: String): String {
        return try {
            JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
                .ifBlank { "Google API returned an error." }
        } catch (_: Exception) {
            "Google API returned an error."
        }
    }

    private fun parseIsoDateMillis(iso: String): Long? {
        if (iso.isBlank()) return null
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        )
        for (pattern in patterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = fmt.parse(iso)
                if (date != null) return date.time
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return null
    }
}
