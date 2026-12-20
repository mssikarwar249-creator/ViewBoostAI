package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ai_history")
data class AiHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ownerUserId: Long,
    val recordType: String,
    val title: String,
    val payloadJson: String,
    val usedVisualInput: Boolean = false,
    val languageCode: String = "hi",
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    companion object {
        const val TYPE_CHAT_USER = "chat_user"
        const val TYPE_CHAT_MODEL = "chat_model"
        const val TYPE_VIDEO_DOCTOR = "video_doctor"
        const val TYPE_GROWTH_STRATEGY = "growth_strategy"
    }
}
