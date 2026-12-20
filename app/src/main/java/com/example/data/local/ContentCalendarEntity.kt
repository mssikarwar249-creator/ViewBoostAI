package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "content_calendar")
data class ContentCalendarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ownerUserId: Long,
    val title: String,
    val format: String,
    val status: String,
    val targetDateIso: String,
    val notes: String,
    val categoryId: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    companion object {
        const val STATUS_IDEA = "idea"
        const val STATUS_SCRIPTING = "scripting"
        const val STATUS_FILMING = "filming"
        const val STATUS_PUBLISHED = "published"

        val orderedStatuses = listOf(
            STATUS_IDEA,
            STATUS_SCRIPTING,
            STATUS_FILMING,
            STATUS_PUBLISHED,
        )
    }
}
