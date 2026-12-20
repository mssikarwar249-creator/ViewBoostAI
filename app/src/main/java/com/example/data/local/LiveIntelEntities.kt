package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "live_intel_items")
data class LiveIntelItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ownerUserId: Long,
    val regionCode: String,
    val categoryId: String,
    val feedType: String,
    val title: String,
    val summary: String,
    val articleUrl: String,
    val sourceName: String,
    val sourceUrl: String,
    val approxTraffic: String = "",
    val publishedAtMillis: Long? = null,
    val fetchedAtMillis: Long = System.currentTimeMillis(),
    val dedupeKey: String,
) {
    companion object {
        const val TYPE_TRENDS = "trends"
        const val TYPE_NEWS = "news"
        const val TYPE_YOUTUBE = "youtube"
        const val TYPE_COMPETITOR = "competitor"
    }
}

@Entity(tableName = "tracked_feeds")
data class TrackedFeedEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ownerUserId: Long,
    val label: String,
    val feedUrl: String,
    val feedType: String = LiveIntelItemEntity.TYPE_COMPETITOR,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
