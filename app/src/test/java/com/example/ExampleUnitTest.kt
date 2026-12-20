package com.example

import com.example.data.local.ChannelSnapshotEntity
import com.example.domain.ChannelDoctorEngine
import com.example.model.AppLanguage
import com.example.model.Phase1Catalog
import com.example.model.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1CatalogTest {

    @Test
    fun catalogMeetsPhase1ProductRequirements() {
        assertEquals(3, Phase1Catalog.aiEngines.size)
        assertEquals(18, Phase1Catalog.coreModules.size)
        assertTrue(
            "Expected at least 35 categories, found ${Phase1Catalog.categories.size}",
            Phase1Catalog.categories.size >= 35,
        )
        assertEquals(8, Phase1Catalog.roadmapPhases.size)
        assertTrue(Phase1Catalog.roadmapPhases[0].isCompleted)
        assertTrue(Phase1Catalog.roadmapPhases[1].isCompleted)
        assertTrue(Phase1Catalog.roadmapPhases[2].isCompleted)
        assertTrue(Phase1Catalog.roadmapPhases[3].isCompleted)
        assertTrue(Phase1Catalog.roadmapPhases[4].isCompleted)
        assertTrue(Phase1Catalog.roadmapPhases[5].isCompleted)
        assertTrue(Phase1Catalog.roadmapPhases[6].isCompleted)
        assertTrue(Phase1Catalog.roadmapPhases[7].isCompleted)
        assertTrue(Phase1Catalog.roadmapPhases.all { it.isCompleted })
        assertEquals(6, com.example.domain.SecurityAuditEngine.defaultLaunchChecklist.size)
    }

    @Test
    fun growthHubAbEvaluationAndCompetitorSummaryWork() {
        assertEquals(
            com.example.domain.AbWinnerStatus.AWAITING_DATA,
            com.example.domain.GrowthHubUtils.evaluateAbWinner(5.2, null).status,
        )
        val aLeads = com.example.domain.GrowthHubUtils.evaluateAbWinner(6.4, 5.1)
        assertEquals(com.example.domain.AbWinnerStatus.VARIANT_A_LEADS, aLeads.status)
        assertEquals(1.3, aLeads.deltaPercentagePoints, 0.001)
        val close = com.example.domain.GrowthHubUtils.evaluateAbWinner(5.1, 5.25)
        assertEquals(com.example.domain.AbWinnerStatus.TOO_CLOSE, close.status)

        val items = listOf(
            com.example.data.local.LiveIntelItemEntity(
                ownerUserId = 1L,
                regionCode = "IN",
                categoryId = "tech",
                feedType = com.example.data.local.LiveIntelItemEntity.TYPE_COMPETITOR,
                title = "YouTube Shorts Guide 2026 #shorts",
                summary = "",
                articleUrl = "https://youtube.com/1",
                sourceName = "Demo",
                sourceUrl = "https://youtube.com/feeds",
                publishedAtMillis = 1000L,
                dedupeKey = "k1",
            ),
            com.example.data.local.LiveIntelItemEntity(
                ownerUserId = 1L,
                regionCode = "IN",
                categoryId = "tech",
                feedType = com.example.data.local.LiveIntelItemEntity.TYPE_COMPETITOR,
                title = "How to Edit Videos Fast",
                summary = "",
                articleUrl = "https://youtube.com/2",
                sourceName = "Demo",
                sourceUrl = "https://youtube.com/feeds",
                publishedAtMillis = 5000L,
                dedupeKey = "k2",
            ),
        )
        val summary = com.example.domain.GrowthHubUtils.summarizeCompetitorUploads(items)
        assertEquals(2, summary.uploadCount)
        assertEquals(5000L, summary.latestPublishedAtMillis)
        assertEquals(1, summary.shortsLikeCount)
        assertEquals(2, summary.tutorialLikeCount)
    }

    @Test
    fun scriptWordCountAndDurationEstimateWork() {
        assertEquals(0, com.example.domain.StudioJsonParser.estimateWordCount("   "))
        assertEquals(0, com.example.domain.StudioJsonParser.estimateReadSeconds(0))
        val words = com.example.domain.StudioJsonParser.estimateWordCount("Namaste dosto aaj hum YouTube SEO seekhenge")
        assertEquals(7, words)
        assertEquals(3, com.example.domain.StudioJsonParser.estimateReadSeconds(words))
        assertEquals(60, com.example.domain.StudioJsonParser.estimateReadSeconds(135))
    }

    @Test
    fun liveIntelligenceHelpersClassifyDedupeAndResolveFeeds() {
        val now = 1_760_000_000_000L
        assertEquals(
            com.example.domain.FreshnessBucket.LIVE,
            com.example.domain.LiveIntelligenceUtils.classifyFreshness(now - 2L * 3600_000L, now),
        )
        assertEquals(
            com.example.domain.FreshnessBucket.TODAY,
            com.example.domain.LiveIntelligenceUtils.classifyFreshness(now - 12L * 3600_000L, now),
        )
        assertEquals(
            com.example.domain.FreshnessBucket.OLDER,
            com.example.domain.LiveIntelligenceUtils.classifyFreshness(now - 10L * 86400_000L, now),
        )
        assertEquals(
            com.example.domain.FreshnessBucket.UNKNOWN,
            com.example.domain.LiveIntelligenceUtils.classifyFreshness(null, now),
        )

        val k1 = com.example.domain.LiveIntelligenceUtils.normalizeDedupeKey("YouTube SEO Guide 2026!", "https://example.com/a")
        val k2 = com.example.domain.LiveIntelligenceUtils.normalizeDedupeKey("youtube seo guide 2026", "https://example.com/b")
        assertEquals(k1, k2)

        assertEquals(
            "https://www.youtube.com/feeds/videos.xml?channel_id=UC_x5XG1OV2P6uZZ5FSM9Ttw",
            com.example.domain.LiveIntelligenceUtils.resolveCompetitorFeedUrl("UC_x5XG1OV2P6uZZ5FSM9Ttw"),
        )
        assertEquals(
            null,
            com.example.domain.LiveIntelligenceUtils.resolveCompetitorFeedUrl("http://insecure.example/rss"),
        )
    }

    @Test
    fun hindiAndEnglishStringsAreNonBlank() {
        val hi = stringsFor(AppLanguage.HINDI)
        val en = stringsFor(AppLanguage.ENGLISH)
        assertFalse(hi.heroHeadline.isBlank())
        assertFalse(en.heroHeadline.isBlank())
        assertEquals(hi.appName, en.appName)
        assertFalse(hi.docOAuthOffBadge.isBlank())
        assertFalse(en.docOAuthOffBadge.isBlank())
        assertFalse(hi.aiTitle.isBlank())
        assertFalse(en.aiTitle.isBlank())
        assertFalse(hi.aiHonestyBanner.isBlank())
        assertFalse(en.aiHonestyBanner.isBlank())
    }

    @Test
    fun channelDoctorComputesValidReportAndTitleChecks() {
        val snapshot = ChannelSnapshotEntity(
            ownerUserId = 1L,
            channelName = "Test Tech Studio",
            channelHandle = "@testtech",
            categoryId = "technology",
            subscribers = 1_200L,
            totalViews = 54_000L,
            totalVideos = 28,
            views28d = 3_000L,
            watchHours28d = 120.5,
            impressions28d = 25_000L,
            ctrPercent = 6.2,
            avgViewDurationSec = 185,
            likes28d = 180L,
            comments28d = 24L,
            uploads28d = 5,
            recentTitlesRaw = "Short\nHow To Build Better YouTube Titles For Higher Click Rate\nALL CAPS TITLE HERE",
            healthScore = 0,
        )

        val report = ChannelDoctorEngine.analyze(snapshot)
        assertTrue(report.overallScore in 0..100)
        assertEquals(5, report.pillars.size)
        assertEquals(3, report.plan7Days.size)
        assertEquals(3, report.plan30Days.size)
        assertEquals(3, report.plan90Days.size)
        assertEquals(3, report.titleAudits.size)
        assertFalse(report.titleAudits[0].isGoodLength)
        assertTrue(report.titleAudits[1].isGoodLength)
        assertFalse(report.titleAudits[2].isGoodLength)
        assertEquals("1.2K", ChannelDoctorEngine.formatCompact(1_200L))
    }
}
