package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "local_users",
    indices = [Index(value = ["email"], unique = true)],
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val preferredLanguage: String = "hi",
    val planTier: String = "FREE",
    val primaryCategoryId: String = "technology",
    val channelHandle: String = "",
    val referralCode: String,
    val isDarkTheme: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ownerUserId: Long,
    val name: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
