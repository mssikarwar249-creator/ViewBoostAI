package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        CustomCategoryEntity::class,
        ChannelSnapshotEntity::class,
        AiHistoryEntity::class,
        LiveIntelItemEntity::class,
        TrackedFeedEntity::class,
        ContentCalendarEntity::class,
        AbExperimentEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun channelDao(): ChannelDao
    abstract fun aiHistoryDao(): AiHistoryDao
    abstract fun liveIntelDao(): LiveIntelDao
    abstract fun contentCalendarDao(): ContentCalendarDao
    abstract fun abExperimentDao(): AbExperimentDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `channel_snapshots` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ownerUserId` INTEGER NOT NULL,
                        `channelName` TEXT NOT NULL,
                        `channelHandle` TEXT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `subscribers` INTEGER NOT NULL,
                        `totalViews` INTEGER NOT NULL,
                        `totalVideos` INTEGER NOT NULL,
                        `views28d` INTEGER NOT NULL,
                        `watchHours28d` REAL NOT NULL,
                        `impressions28d` INTEGER NOT NULL,
                        `ctrPercent` REAL NOT NULL,
                        `avgViewDurationSec` INTEGER NOT NULL,
                        `likes28d` INTEGER NOT NULL,
                        `comments28d` INTEGER NOT NULL,
                        `uploads28d` INTEGER NOT NULL,
                        `recentTitlesRaw` TEXT NOT NULL,
                        `healthScore` INTEGER NOT NULL,
                        `dataSource` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ownerUserId` INTEGER NOT NULL,
                        `recordType` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `payloadJson` TEXT NOT NULL,
                        `usedVisualInput` INTEGER NOT NULL,
                        `languageCode` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `live_intel_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ownerUserId` INTEGER NOT NULL,
                        `regionCode` TEXT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `feedType` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `articleUrl` TEXT NOT NULL,
                        `sourceName` TEXT NOT NULL,
                        `sourceUrl` TEXT NOT NULL,
                        `approxTraffic` TEXT NOT NULL,
                        `publishedAtMillis` INTEGER,
                        `fetchedAtMillis` INTEGER NOT NULL,
                        `dedupeKey` TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tracked_feeds` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ownerUserId` INTEGER NOT NULL,
                        `label` TEXT NOT NULL,
                        `feedUrl` TEXT NOT NULL,
                        `feedType` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `content_calendar` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ownerUserId` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `format` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `targetDateIso` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ab_experiments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ownerUserId` INTEGER NOT NULL,
                        `videoTitle` TEXT NOT NULL,
                        `experimentType` TEXT NOT NULL,
                        `variantA` TEXT NOT NULL,
                        `variantB` TEXT NOT NULL,
                        `hypothesis` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `ctrA` REAL,
                        `ctrB` REAL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "viewboost_local.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
