package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ab_experiments")
data class AbExperimentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: Long,
    val videoTitle: String,
    val experimentType: String, // "title" | "thumbnail" | "both"
    val variantA: String,
    val variantB: String,
    val hypothesis: String,
    val status: String, // "planning" | "running" | "concluded"
    val ctrA: Double? = null,
    val ctrB: Double? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    companion object {
        const val STATUS_PLANNING = "planning"
        const val STATUS_RUNNING = "running"
        const val STATUS_CONCLUDED = "concluded"

        const val TYPE_TITLE = "title"
        const val TYPE_THUMBNAIL = "thumbnail"
        const val TYPE_BOTH = "both"

        fun nextStatus(current: String): String = when (current) {
            STATUS_PLANNING -> STATUS_RUNNING
            STATUS_RUNNING -> STATUS_CONCLUDED
            else -> STATUS_PLANNING
        }
    }
}
