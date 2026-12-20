package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.AiJsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `parseVideoAudit clamps scores and preserves visual scope flag`() {
    val raw = """
      {
        "overallScore": 120,
        "titleScore": 84,
        "hookScore": -5,
        "seoScore": 70,
        "readabilityScore": 90,
        "summary": "Clear title, missing script hook.",
        "strengths": ["Clear keyword"],
        "fixes": ["Add stronger opening question"],
        "improvedTitles": ["How to Start YouTube SEO in 2026"],
        "hookRewrite": "Stop guessing YouTube tags...",
        "suggestedTags": ["youtube seo", "creator tips"],
        "visualFeedback": "No image provided.",
        "analysisScopeNote": "Text metadata only."
      }
    """.trimIndent()

    val parsed = AiJsonParser.parseVideoAudit(raw, usedThumbnailImage = false)
    assertEquals(100, parsed.overallScore)
    assertEquals(0, parsed.hookScore)
    assertEquals(84, parsed.titleScore)
    assertFalse(parsed.usedThumbnailImage)
    assertEquals(1, parsed.improvedTitles.size)
    assertEquals(2, parsed.suggestedTags.size)
  }

  @Test
  fun `parseGrowthStrategy extracts ideas and 7 day plan`() {
    val raw = """
      {
        "summary": "Focus on beginner tutorials.",
        "videoIdeas": [
          {"title": "5 Mic Mistakes", "format": "Shorts", "angle": "Quick fixes", "hook": "Your audio loses viewers!"}
        ],
        "hooks": ["Hook 1", "Hook 2"],
        "scriptOutline": ["Intro", "Problem", "Fix"],
        "descriptionDraft": "Learn mic tips.",
        "keywords": ["audio tips"],
        "hashtags": ["#YouTubeTips"],
        "thumbnailConcept": "Big mic icon + FIX AUDIO",
        "sevenDayPlan": [
          {"day": "Day 1", "action": "Write script"}
        ],
        "honestyDisclaimer": "Estimates only."
      }
    """.trimIndent()

    val plan = AiJsonParser.parseGrowthStrategy(raw, topic = "Budget Mic Tips")
    assertEquals("Budget Mic Tips", plan.topic)
    assertEquals(1, plan.videoIdeas.size)
    assertEquals("Shorts", plan.videoIdeas[0].format)
    assertEquals(1, plan.sevenDayPlan.size)
    assertEquals("Day 1", plan.sevenDayPlan[0].day)
  }

  @Test
  fun `parseXmlFeed handles RSS items and strips HTML`() {
    val rss = """
      <?xml version="1.0" encoding="UTF-8"?>
      <rss version="2.0" xmlns:ht="https://trends.google.com/trending/rss">
        <channel>
          <item>
            <title><![CDATA[YouTube Shorts <b>2026</b> Update]]></title>
            <link>https://example.com/news/1</link>
            <description><![CDATA[<p>Creator monetization update &amp; more.</p>]]></description>
            <pubDate>Sat, 20 Dec 2026 10:00:00 +0000</pubDate>
            <ht:approx_traffic>500K+</ht:approx_traffic>
          </item>
        </channel>
      </rss>
    """.trimIndent()

    val client = com.example.data.live.LiveRssClient()
    val parsed = client.parseXmlFeed(
      xml = rss,
      defaultSourceLabel = "Google Trends (IN)",
      sourceUrl = "https://trends.google.com/trending/rss?geo=IN",
      feedType = "trends",
    )
    assertEquals(1, parsed.size)
    assertEquals("YouTube Shorts 2026 Update", parsed[0].title)
    assertEquals("Creator monetization update & more.", parsed[0].summary)
    assertEquals("500K+", parsed[0].approxTraffic)
    assertTrue(parsed[0].publishedAtMillis != null)
  }

  @Test
  fun `parseSeoPack extracts titles keywords hashtags and comment`() {
    val raw = """
      {
        "titles": ["YouTube SEO Guide 2026", "Rank Videos Faster"],
        "description": "Step by step YouTube SEO checklist.",
        "keywords": ["youtube seo", "video ranking"],
        "hashtags": ["#YouTubeSEO", "#Creators"],
        "pinnedComment": "Which tip will you try first?",
        "honestyNote": "Suggestions are estimates only."
      }
    """.trimIndent()

    val seo = com.example.domain.StudioJsonParser.parseSeoPack(raw, topic = "YouTube SEO")
    assertEquals("YouTube SEO", seo.topic)
    assertEquals(2, seo.titles.size)
    assertEquals(2, seo.keywords.size)
    assertEquals(2, seo.hashtags.size)
    assertEquals("Which tip will you try first?", seo.pinnedComment)
  }

  @Test
  fun `parseScriptReport clamps scores and calculates speech timing`() {
    val raw = """
      {
        "overallScore": 145,
        "hookScore": 80,
        "pacingScore": -10,
        "clarityScore": 75,
        "ctaScore": 60,
        "summary": "Good opening hook.",
        "dropOffRisks": ["Long intro"],
        "improvedHook": "Wait before you hit upload!",
        "quickFixes": ["Cut filler words"],
        "analysisScopeNote": "Text only."
      }
    """.trimIndent()

    val script = "Hello creators today we learn how to write better YouTube hooks in thirty seconds flat"
    val report = com.example.domain.StudioJsonParser.parseScriptReport(raw, script)
    assertEquals(100, report.overallScore)
    assertEquals(0, report.pacingScore)
    assertEquals(15, report.wordCount)
    assertTrue(report.estimatedReadSeconds > 0)
    assertEquals(1, report.dropOffRisks.size)
  }

  @Test
  fun `parseThumbnailPack sanitizes invalid hex colors`() {
    val raw = """
      {
        "concepts": [
          {
            "overlayText": "STOP GUESSING",
            "focalSubject": "Creator surprised",
            "backgroundMood": "High contrast studio",
            "primaryHex": "not-a-color",
            "accentHex": "#22C55E",
            "layoutTip": "Subject on left, text right"
          }
        ],
        "readabilityNote": "Keep under 4 words."
      }
    """.trimIndent()

    val pack = com.example.domain.StudioJsonParser.parseThumbnailPack(raw, videoTitle = "SEO Tips")
    assertEquals(1, pack.concepts.size)
    assertEquals("#111827", pack.concepts[0].primaryHex)
    assertEquals("#22C55E", pack.concepts[0].accentHex)
    assertEquals("STOP GUESSING", pack.concepts[0].overlayText)
  }

  @Test
  fun `formatShareableReport includes source badge and disclaimer in both languages`() {
    val snap = com.example.data.local.ChannelSnapshotEntity(
      ownerUserId = 1L,
      channelName = "Creator Lab",
      channelHandle = "@creatorlab",
      categoryId = "technology",
      subscribers = 2500L,
      totalViews = 90000L,
      totalVideos = 40,
      views28d = 8000L,
      watchHours28d = 210.0,
      impressions28d = 0L,
      ctrPercent = 0.0,
      avgViewDurationSec = 160,
      likes28d = 400L,
      comments28d = 45L,
      uploads28d = 6,
      recentTitlesRaw = "Test",
      healthScore = 76,
      dataSource = com.example.data.local.ChannelSnapshotEntity.SOURCE_YOUTUBE_API,
    )
    val enReport = com.example.domain.GrowthHubUtils.formatShareableReport(snap, emptyList(), isHindi = false)
    assertTrue(enReport.contains("Creator Lab"))
    assertTrue(enReport.contains("YouTube API"))
    assertTrue(enReport.contains("76/100"))
    assertTrue(enReport.contains("never guarantees"))

    val hiReport = com.example.domain.GrowthHubUtils.formatShareableReport(snap, emptyList(), isHindi = true)
    assertTrue(hiReport.contains("Creator Lab"))
    assertTrue(hiReport.contains("गारंटी नहीं"))
  }
}
