package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channel_snapshots")
data class ChannelSnapshotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ownerUserId: Long,
    val channelName: String,
    val channelHandle: String,
    val categoryId: String,
    val subscribers: Long,
    val totalViews: Long,
    val totalVideos: Int,
    val views28d: Long,
    val watchHours28d: Double,
    val impressions28d: Long,
    val ctrPercent: Double,
    val avgViewDurationSec: Int,
    val likes28d: Long,
    val comments28d: Long,
    val uploads28d: Int,
    val recentTitlesRaw: String,
    val healthScore: Int,
    val dataSource: String = SOURCE_MANUAL,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    companion object {
        const val SOURCE_MANUAL = "MANUAL_USER_INPUT"
        const val SOURCE_YOUTUBE_API = "YOUTUBE_OAUTH_API"
    }
}
