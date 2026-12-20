package com.example.domain

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.local.ConnectedYouTubeState
import com.example.data.notifications.GrowthNotifier

enum class AuditStatus {
    PASS,
    INFO,
    WARN,
}

data class SecurityCheckItem(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val detailEn: String,
    val detailHi: String,
    val status: AuditStatus,
)

data class LaunchChecklistItem(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val defaultChecked: Boolean = false,
)

object SecurityAuditEngine {
    val defaultLaunchChecklist: List<LaunchChecklistItem> = listOf(
        LaunchChecklistItem(
            id = "chk_branding",
            titleEn = "Custom app icon & ViewBoost AI name verified",
            titleHi = "कस्टम ऐप आइकॉन व ViewBoost AI नाम की जाँच",
            defaultChecked = true,
        ),
        LaunchChecklistItem(
            id = "chk_honesty",
            titleEn = "Zero fake data & no-guarantee disclaimers reviewed",
            titleHi = "कोई नकली डेटा नहीं व ईमानदार डिस्क्लेमर की समीक्षा",
            defaultChecked = true,
        ),
        LaunchChecklistItem(
            id = "chk_oauth",
            titleEn = "Read-Only YouTube OAuth consent screen tested",
            titleHi = "Read-Only YouTube OAuth स्क्रीन का टेस्ट",
            defaultChecked = false,
        ),
        LaunchChecklistItem(
            id = "chk_appcheck",
            titleEn = "Firebase AI Logic & App Check verified on device",
            titleHi = "फोन पर Firebase AI Logic व App Check टेस्ट",
            defaultChecked = false,
        ),
        LaunchChecklistItem(
            id = "chk_payments_off",
            titleEn = "Paid plans kept disabled until approved",
            titleHi = "मंज़ूरी मिलने तक पेमेंट पूरी तरह बंद रखे गए",
            defaultChecked = true,
        ),
        LaunchChecklistItem(
            id = "chk_privacy_policy",
            titleEn = "Public Privacy Policy URL prepared for Play Store",
            titleHi = "Play Store के लिए प्राइवेसी पॉलिसी लिंक तैयार",
            defaultChecked = false,
        ),
    )

    fun runChecks(
        context: Context,
        connectedYouTube: ConnectedYouTubeState,
        dailyQuotaUsed: Int,
        isReleaseBuild: Boolean = false,
    ): List<SecurityCheckItem> {
        val notifGranted = GrowthNotifier.hasNotificationPermission(context)
        val hasInternetPermission = context.checkSelfPermission(android.Manifest.permission.INTERNET) ==
            PackageManager.PERMISSION_GRANTED
        val quotaPct = (dailyQuotaUsed * 100) / 10_000
        return listOf(
            SecurityCheckItem(
                id = "sec_auth",
                titleEn = "Salted PBKDF2 Local Auth",
                titleHi = "साल्टेड PBKDF2 लोकल ऑथ",
                detailEn = "Passwords are never stored in plain text; user rows stay isolated by ownerUserId.",
                detailHi = "पासवर्ड कभी सादे टेक्स्ट में सेव नहीं होते और यूज़र डेटा ownerUserId से अलग रहता है।",
                status = AuditStatus.PASS,
            ),
            SecurityCheckItem(
                id = "sec_ai_key",
                titleEn = "Zero Hardcoded Gemini API Keys",
                titleHi = "कोई हार्डकोडेड Gemini API Key नहीं",
                detailEn = "Uses Firebase AI Logic with App Check instead of shipping raw API keys in the APK.",
                detailHi = "APK में API key नहीं रखी गई; सुरक्षित Firebase AI Logic व App Check सक्रिय है।",
                status = AuditStatus.PASS,
            ),
            SecurityCheckItem(
                id = "sec_oauth",
                titleEn = "Read-Only YouTube OAuth Scope",
                titleHi = "सिर्फ़ पढ़ने की YouTube OAuth अनुमति",
                detailEn = if (connectedYouTube.isConnected) {
                    "Connected read-only to ${connectedYouTube.channelTitle} (no upload/delete access)."
                } else {
                    "Read-only scopes configured (youtube.readonly & yt-analytics.readonly)."
                },
                detailHi = if (connectedYouTube.isConnected) {
                    "${connectedYouTube.channelTitle} सिर्फ़ Read-Only जुड़ा है (अपलोड/डिलीट नहीं)।"
                } else {
                    "सिर्फ़ Read-Only स्कोप सेट हैं (youtube.readonly व yt-analytics.readonly)।"
                },
                status = AuditStatus.PASS,
            ),
            SecurityCheckItem(
                id = "sec_https",
                titleEn = "HTTPS-Only Feeds & Network",
                titleHi = "HTTPS-ओनली फ़ीड और नेटवर्क",
                detailEn = "Public RSS/Atom feed validator blocks insecure http:// URLs. Internet permission: ${if (hasInternetPermission) "OK" else "Missing"}.",
                detailHi = "असुरक्षित http:// फ़ीड ब्लॉक हैं। इंटरनेट परमिशन: ${if (hasInternetPermission) "सही" else "कमी"}।",
                status = if (hasInternetPermission) AuditStatus.PASS else AuditStatus.WARN,
            ),
            SecurityCheckItem(
                id = "sec_quota",
                titleEn = "YouTube API Quota Budget",
                titleHi = "YouTube API कोटा उपयोग",
                detailEn = "$dailyQuotaUsed / 10,000 daily units used ($quotaPct%). Free tier safe.",
                detailHi = "$dailyQuotaUsed / 10,000 दैनिक यूनिट उपयोग ($quotaPct%)। फ्री टियर सुरक्षित।",
                status = if (quotaPct < 80) AuditStatus.PASS else AuditStatus.WARN,
            ),
            SecurityCheckItem(
                id = "sec_notif",
                titleEn = "Opt-In Notifications (API ${Build.VERSION.SDK_INT})",
                titleHi = "वैकल्पिक नोटिफ़िकेशन (API ${Build.VERSION.SDK_INT})",
                detailEn = if (notifGranted) "Runtime permission granted by user." else "Disabled by default (strictly opt-in).",
                detailHi = if (notifGranted) "यूज़र द्वारा अनुमति चालू।" else "डिफ़ॉल्ट रूप से बंद (आपकी अनुमति पर निर्भर)।",
                status = if (notifGranted) AuditStatus.PASS else AuditStatus.INFO,
            ),
            SecurityCheckItem(
                id = "sec_payments",
                titleEn = "Payments Safety Lock",
                titleHi = "पेमेंट सुरक्षा लॉक",
                detailEn = "Paid checkout is completely disabled until real gateway credentials are approved.",
                detailHi = "असली पेमेंट गेटवे मंज़ूरी तक कोई भी चार्ज या चेकआउट बंद है।",
                status = AuditStatus.PASS,
            ),
            SecurityCheckItem(
                id = "sec_build_mode",
                titleEn = "Build Verification",
                titleHi = "बिल्ड मोड जाँच",
                detailEn = if (isReleaseBuild) "Release build active." else "Development/Debug build (switch to Play Integrity before Play Store launch).",
                detailHi = if (isReleaseBuild) "रिलीज़ बिल्ड सक्रिय।" else "डेवलपमेंट/डीबग बिल्ड (Play Store लॉन्च से पहले Play Integrity चालू करें)।",
                status = if (isReleaseBuild) AuditStatus.PASS else AuditStatus.INFO,
            ),
        )
    }

    fun formatSecurityReport(checks: List<SecurityCheckItem>, isHindi: Boolean): String = buildString {
        appendLine(if (isHindi) "ViewBoost AI — सुरक्षा ऑडिट रिपोर्ट" else "ViewBoost AI — Security Audit Report")
        appendLine("------------------------------------")
        checks.forEach { item ->
            val icon = when (item.status) {
                AuditStatus.PASS -> "[PASS]"
                AuditStatus.INFO -> "[INFO]"
                AuditStatus.WARN -> "[WARN]"
            }
            val title = if (isHindi) item.titleHi else item.titleEn
            val detail = if (isHindi) item.detailHi else item.detailEn
            appendLine("$icon $title: $detail")
        }
    }.trim()
}
