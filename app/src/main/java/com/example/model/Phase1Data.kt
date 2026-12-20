package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector

data class AiEngineInfo(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val phaseNumber: Int,
    val icon: ImageVector,
    val requiresCloudApi: Boolean,
)

data class GrowthModuleInfo(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val phaseNumber: Int,
    val icon: ImageVector,
    val categoryTag: String,
    val honestyNoteEn: String,
    val honestyNoteHi: String,
)

data class CategoryInfo(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val icon: ImageVector,
)

data class RoadmapPhase(
    val phase: Int,
    val titleEn: String,
    val titleHi: String,
    val summaryEn: String,
    val summaryHi: String,
    val isCurrent: Boolean = false,
    val isCompleted: Boolean = false,
    val costNoteEn: String,
    val costNoteHi: String,
)

object Phase1Catalog {

    val aiEngines: List<AiEngineInfo> = listOf(
        AiEngineInfo(
            id = "live_intelligence",
            titleEn = "Live Intelligence AI",
            titleHi = "लाइव इंटेलिजेंस AI",
            subtitleEn = "Trends, news, RSS, regional updates & public competitor uploads with source dates.",
            subtitleHi = "स्रोत व तारीख़ के साथ ट्रेंड, न्यूज़, RSS, क्षेत्रीय अपडेट और पब्लिक कॉम्पिटिटर निगरानी।",
            phaseNumber = 4,
            icon = Icons.Rounded.TrendingUp,
            requiresCloudApi = true,
        ),
        AiEngineInfo(
            id = "channel_intelligence",
            titleEn = "Channel Intelligence AI",
            titleHi = "चैनल इंटेलिजेंस AI",
            subtitleEn = "Official YouTube API health reports, strengths, gaps & 7/30/90-day plans.",
            subtitleHi = "ऑफिशियल YouTube API से चैनल हेल्थ रिपोर्ट, कमियाँ और 7/30/90 दिन के प्लान।",
            phaseNumber = 2,
            icon = Icons.Rounded.QueryStats,
            requiresCloudApi = true,
        ),
        AiEngineInfo(
            id = "growth_strategy",
            titleEn = "Growth Strategy AI",
            titleHi = "ग्रोथ स्ट्रैटेजी AI",
            subtitleEn = "Personalized ideas, titles, hooks, scripts, SEO tags, thumbnails & calendars.",
            subtitleHi = "व्यक्तिगत वीडियो आइडिया, टाइटल, हुक, स्क्रिप्ट, SEO टैग, थंबनेल कॉन्सेप्ट और कैलेंडर।",
            phaseNumber = 3,
            icon = Icons.Rounded.RocketLaunch,
            requiresCloudApi = true,
        ),
    )

    val coreModules: List<GrowthModuleInfo> = listOf(
        GrowthModuleInfo(
            id = "growth_chat",
            titleEn = "AI Growth Chat",
            titleHi = "AI ग्रोथ चैट",
            descriptionEn = "Ask YouTube growth questions in Hindi or English.",
            descriptionHi = "हिंदी या अंग्रेज़ी में YouTube ग्रोथ के सवाल पूछें।",
            phaseNumber = 3,
            icon = Icons.Rounded.Forum,
            categoryTag = "STRATEGY",
            honestyNoteEn = "Phase 3 Live: Powered by Gemini via Firebase AI Logic with App Check. Never fabricates metrics.",
            honestyNoteHi = "Phase 3 चालू: Firebase AI Logic व App Check के ज़रिए Gemini AI। नकली आँकड़े कभी नहीं।",
        ),
        GrowthModuleInfo(
            id = "channel_doctor",
            titleEn = "YouTube Channel Doctor",
            titleHi = "YouTube चैनल डॉक्टर",
            descriptionEn = "Audit authorized channel metrics, strengths and gaps.",
            descriptionHi = "अधिकृत चैनल डेटा का हेल्थ ऑडिट, ताकत और कमियाँ।",
            phaseNumber = 2,
            icon = Icons.Rounded.MedicalServices,
            categoryTag = "CHANNEL",
            honestyNoteEn = "Phase 2 Live: Supports official Read-Only YouTube OAuth sync + manual YouTube Studio stats mode.",
            honestyNoteHi = "Phase 2 चालू: ऑफिशियल Read-Only YouTube OAuth सिंक और मैनुअल YouTube Studio मोड दोनों उपलब्ध।",
        ),
        GrowthModuleInfo(
            id = "video_doctor",
            titleEn = "Video Doctor",
            titleHi = "वीडियो डॉक्टर",
            descriptionEn = "Diagnose titles, packaging & transcript-based pacing.",
            descriptionHi = "टाइटल, पैकेजिंग और ट्रांसक्रिप्ट-आधारित वीडियो सुधार।",
            phaseNumber = 3,
            icon = Icons.Rounded.SmartDisplay,
            categoryTag = "CHANNEL",
            honestyNoteEn = "Phase 3 Live: Analyzes provided text/transcript + optional thumbnail image only — never claims video/audio file processing.",
            honestyNoteHi = "Phase 3 चालू: केवल दिए गए टेक्स्ट/ट्रांसक्रिप्ट और वैकल्पिक थंबनेल फोटो की जाँच — वीडियो/ऑडियो फ़ाइल विश्लेषण का दावा नहीं।",
        ),
        GrowthModuleInfo(
            id = "live_intel",
            titleEn = "Live Intelligence Center",
            titleHi = "लाइव इंटेलिजेंस सेंटर",
            descriptionEn = "Verified RSS, Google Trends & dated regional updates.",
            descriptionHi = "वेरिफाइड RSS, Google Trends और तारीख़ सहित ताज़ा अपडेट।",
            phaseNumber = 4,
            icon = Icons.Rounded.TrendingUp,
            categoryTag = "LIVE",
            honestyNoteEn = "Phase 4 Live: Fetches official free Google Trends RSS, Google News RSS, YouTube Official Blog & public YouTube Atom feeds with timestamps & deduplication.",
            honestyNoteHi = "Phase 4 चालू: ऑफिशियल फ्री Google Trends RSS, Google News RSS, YouTube Blog व पब्लिक चैनल फ़ीड — तारीख़ और डुप्लीकेट फ़िल्टर सहित।",
        ),
        GrowthModuleInfo(
            id = "news_to_video",
            titleEn = "News-to-Video Generator",
            titleHi = "न्यूज़-टू-वीडियो जनरेटर",
            descriptionEn = "Turn verified breaking stories into video angles & hooks.",
            descriptionHi = "वेरिफाइड न्यूज़ को वीडियो आइडिया, हुक और एंगल में बदलें।",
            phaseNumber = 5,
            icon = Icons.Rounded.Newspaper,
            categoryTag = "CREATE",
            honestyNoteEn = "Live via Live Intelligence 1-tap handoff to AI Growth Strategy.",
            honestyNoteHi = "लाइव इंटेलिजेंस से 1-टैप में AI ग्रोथ स्ट्रैटेजी से जुड़ा है।",
        ),
        GrowthModuleInfo(
            id = "idea_generator",
            titleEn = "Content Idea Generator",
            titleHi = "कंटेंट आइडिया जनरेटर",
            descriptionEn = "Category-tailored Shorts and long-form video ideas.",
            descriptionHi = "कैटेगरी के अनुसार Shorts और लॉन्ग वीडियो आइडिया।",
            phaseNumber = 5,
            icon = Icons.Rounded.Lightbulb,
            categoryTag = "CREATE",
            honestyNoteEn = "Live inside AI Studio Strategy tab tailored to your chosen category.",
            honestyNoteHi = "AI स्टूडियो के स्ट्रैटेजी टैब में आपकी चुनी हुई कैटेगरी के साथ सक्रिय।",
        ),
        GrowthModuleInfo(
            id = "seo_studio",
            titleEn = "SEO Studio",
            titleHi = "SEO स्टूडियो",
            descriptionEn = "Generate titles, descriptions, keywords & hashtags.",
            descriptionHi = "टाइटल, डिस्क्रिप्शन, कीवर्ड्स और हैशटैग बनाएँ।",
            phaseNumber = 5,
            icon = Icons.Rounded.Search,
            categoryTag = "CREATE",
            honestyNoteEn = "Phase 5 Live: Gemini SEO Studio generates titles, descriptions, keywords & hashtags — no ranking guarantees.",
            honestyNoteHi = "Phase 5 चालू: Gemini SEO स्टूडियो से टाइटल, डिस्क्रिप्शन, कीवर्ड्स व हैशटैग — रैंकिंग की झूठी गारंटी नहीं।",
        ),
        GrowthModuleInfo(
            id = "thumbnail_studio",
            titleEn = "Thumbnail Studio",
            titleHi = "थंबनेल स्टूडियो",
            descriptionEn = "High-contrast thumbnail concepts and visual briefs.",
            descriptionHi = "दमदार थंबनेल कॉन्सेप्ट, टेक्स्ट और लेआउट प्लान।",
            phaseNumber = 5,
            icon = Icons.Rounded.Image,
            categoryTag = "CREATE",
            honestyNoteEn = "Phase 5 Live: Text/color/layout briefs with live Compose preview (no Blaze billing required).",
            honestyNoteHi = "Phase 5 चालू: टेक्स्ट/रंग/लेआउट ब्रीफ़ और लाइव प्रीव्यू (पेड बिलिंग की ज़रूरत नहीं)।",
        ),
        GrowthModuleInfo(
            id = "retention_analyzer",
            titleEn = "Retention Analyzer",
            titleHi = "रिटेंशन एनालाइज़र",
            descriptionEn = "Inspect real drop-off timestamps from YouTube Analytics.",
            descriptionHi = "असली YouTube Analytics से ड्रॉप-ऑफ़ पॉइंट समझें।",
            phaseNumber = 3,
            icon = Icons.Rounded.Timeline,
            categoryTag = "CHANNEL",
            honestyNoteEn = "Requires real YouTube Analytics retention data in Phase 2/3.",
            honestyNoteHi = "Phase 2/3 के असली YouTube Analytics डेटा पर ही काम करेगा।",
        ),
        GrowthModuleInfo(
            id = "competitor_intel",
            titleEn = "Competitor Intelligence",
            titleHi = "कॉम्पिटिटर इंटेलिजेंस",
            descriptionEn = "Track public uploads and topic formats ethically.",
            descriptionHi = "सिर्फ़ पब्लिक अपलोड्स और टॉपिक पैटर्न का सुरक्षित अध्ययन।",
            phaseNumber = 6,
            icon = Icons.Rounded.Explore,
            categoryTag = "LIVE",
            honestyNoteEn = "Phase 6 Live: Tracks public YouTube Atom/RSS uploads only — never estimates private CTR/retention.",
            honestyNoteHi = "Phase 6 चालू: केवल पब्लिक YouTube Atom/RSS अपलोड — प्राइवेट CTR/रिटेंशन का दावा नहीं।",
        ),
        GrowthModuleInfo(
            id = "audience_demand",
            titleEn = "Audience Demand Analyzer",
            titleHi = "ऑडियंस डिमांड एनालाइज़र",
            descriptionEn = "Discover recurring viewer questions and search demand.",
            descriptionHi = "दर्शकों के बार-बार पूछे गए सवाल और सर्च डिमांड जानें।",
            phaseNumber = 4,
            icon = Icons.Rounded.Groups,
            categoryTag = "LIVE",
            honestyNoteEn = "Uses verified search trends and comments where authorized.",
            honestyNoteHi = "अधिकृत कमेंट्स और वेरिफाइड सर्च ट्रेंड्स से डेटा।",
        ),
        GrowthModuleInfo(
            id = "content_gap",
            titleEn = "Content Gap Finder",
            titleHi = "कंटेंट गैप फाइंडर",
            descriptionEn = "Spot underserved topics in your exact niche.",
            descriptionHi = "अपनी कैटेगरी में छूटे हुए अच्छे टॉपिक्स खोजें।",
            phaseNumber = 4,
            icon = Icons.Rounded.AutoAwesome,
            categoryTag = "STRATEGY",
            honestyNoteEn = "Combines category intelligence with public topic data.",
            honestyNoteHi = "कैटेगरी इंटेलिजेंस और पब्लिक टॉपिक डेटा को जोड़ता है।",
        ),
        GrowthModuleInfo(
            id = "script_analyzer",
            titleEn = "Script Quality Analyzer",
            titleHi = "स्क्रिप्ट क्वालिटी एनालाइज़र",
            descriptionEn = "Score hook clarity, pacing, CTA and readability.",
            descriptionHi = "हुक की स्पष्टता, गति, CTA और पढ़ने की आसानी जाँचें।",
            phaseNumber = 5,
            icon = Icons.Rounded.Description,
            categoryTag = "CREATE",
            honestyNoteEn = "Phase 5 Live: Scores pasted script text only + reading time estimate (never audio/video analysis).",
            honestyNoteHi = "Phase 5 चालू: केवल पेस्ट की गई स्क्रिप्ट व समय अनुमान की जाँच (ऑडियो/वीडियो का दावा नहीं)।",
        ),
        GrowthModuleInfo(
            id = "copyright_risk",
            titleEn = "Copyright Risk Assistant",
            titleHi = "कॉपीराइट रिस्क असिस्टेंट",
            descriptionEn = "Checklist for safe music, footage & fair-use awareness.",
            descriptionHi = "सुरक्षित म्यूज़िक, फुटेज और कॉपीराइट सावधानी चेकलिस्ट।",
            phaseNumber = 5,
            icon = Icons.Rounded.Gavel,
            categoryTag = "STRATEGY",
            honestyNoteEn = "Guidance only — not legal advice.",
            honestyNoteHi = "सिर्फ़ मार्गदर्शन — कानूनी सलाह नहीं।",
        ),
        GrowthModuleInfo(
            id = "content_calendar",
            titleEn = "Content Calendar",
            titleHi = "कंटेंट कैलेंडर",
            descriptionEn = "Plan weekly/monthly uploads with reminder dates.",
            descriptionHi = "साप्ताहिक/मासिक अपलोड शेड्यूल और रिमाइंडर बनाएँ।",
            phaseNumber = 5,
            icon = Icons.Rounded.CalendarMonth,
            categoryTag = "CREATE",
            honestyNoteEn = "Phase 5 Live: Local Room upload scheduler with status workflow & 1-tap add from SEO Studio.",
            honestyNoteHi = "Phase 5 चालू: लोकल अपलोड शेड्यूलर (Idea → Scripting → Filming → Published)।",
        ),
        GrowthModuleInfo(
            id = "ab_testing",
            titleEn = "A/B Testing Planner",
            titleHi = "A/B टेस्टिंग प्लानर",
            descriptionEn = "Plan title and thumbnail comparison experiments.",
            descriptionHi = "टाइटल और थंबनेल तुलना परीक्षण की योजना बनाएँ।",
            phaseNumber = 6,
            icon = Icons.Rounded.CompareArrows,
            categoryTag = "STRATEGY",
            honestyNoteEn = "Phase 6 Live: Local A/B tracker comparing real user-entered YouTube Studio CTR% values.",
            honestyNoteHi = "Phase 6 चालू: आपके असली YouTube Studio CTR% से ऑप्शन A व B की तुलना।",
        ),
        GrowthModuleInfo(
            id = "ai_reports",
            titleEn = "AI Reports & History",
            titleHi = "AI रिपोर्ट और हिस्ट्री",
            descriptionEn = "Save, revisit and share channel growth reports.",
            descriptionHi = "पुरानी चैनल रिपोर्ट सहेजें, देखें और शेयर करें।",
            phaseNumber = 6,
            icon = Icons.Rounded.Summarize,
            categoryTag = "CHANNEL",
            honestyNoteEn = "Phase 6 Live: Unified Channel Doctor & AI history with Copy & Android Share Sheet.",
            honestyNoteHi = "Phase 6 चालू: चैनल डॉक्टर व AI रिपोर्ट्स को कॉपी और शेयर करें।",
        ),
        GrowthModuleInfo(
            id = "notifications",
            titleEn = "Alerts & Recommendations",
            titleHi = "नोटिफ़िकेशन और सुझाव",
            descriptionEn = "Timely alerts for trend spikes and upload checklists.",
            descriptionHi = "ट्रेंड स्पाइक और अपलोड चेकलिस्ट के समय पर अलर्ट।",
            phaseNumber = 6,
            icon = Icons.Rounded.NotificationsActive,
            categoryTag = "LIVE",
            honestyNoteEn = "Phase 6 Live: Strictly opt-in local reminders with Android 13+ runtime permission.",
            honestyNoteHi = "Phase 6 चालू: केवल आपकी अनुमति से लोकल रिमाइंडर अलर्ट।",
        ),
    )

    // 35 Built-in Categories (+ user custom categories stored locally in Room!)
    val categories: List<CategoryInfo> = listOf(
        CategoryInfo("gaming", "Gaming", "गेमिंग", Icons.Rounded.SportsEsports),
        CategoryInfo("education", "Education", "शिक्षा", Icons.Rounded.School),
        CategoryInfo("technology", "Technology", "टेक्नोलॉजी", Icons.Rounded.Memory),
        CategoryInfo("finance", "Finance", "फाइनेंस", Icons.Rounded.AccountBalance),
        CategoryInfo("business", "Business", "बिज़नेस", Icons.Rounded.BusinessCenter),
        CategoryInfo("entertainment", "Entertainment", "मनोरंजन", Icons.Rounded.Movie),
        CategoryInfo("comedy", "Comedy", "कॉमेडी", Icons.Rounded.SentimentVerySatisfied),
        CategoryInfo("vlogging", "Vlogging", "व्लॉगिंग", Icons.Rounded.Mic),
        CategoryInfo("travel", "Travel", "ट्रैवल", Icons.Rounded.Flight),
        CategoryInfo("food", "Food", "फ़ूड / कुकिंग", Icons.Rounded.Fastfood),
        CategoryInfo("fitness", "Fitness", "फ़िटनेस", Icons.Rounded.FitnessCenter),
        CategoryInfo("health", "Health", "स्वास्थ्य", Icons.Rounded.LocalHospital),
        CategoryInfo("beauty", "Beauty", "ब्यूटी", Icons.Rounded.FaceRetouchingNatural),
        CategoryInfo("fashion", "Fashion", "फ़ैशन", Icons.Rounded.Checkroom),
        CategoryInfo("music", "Music", "म्यूज़िक", Icons.Rounded.MusicNote),
        CategoryInfo("news", "News", "न्यूज़", Icons.Rounded.Newspaper),
        CategoryInfo("sports", "Sports", "खेल / स्पोर्ट्स", Icons.Rounded.SportsCricket),
        CategoryInfo("science", "Science", "विज्ञान", Icons.Rounded.Science),
        CategoryInfo("history", "History", "इतिहास", Icons.Rounded.HistoryEdu),
        CategoryInfo("documentary", "Documentary", "डॉक्यूमेंट्री", Icons.Rounded.Movie),
        CategoryInfo("kids", "Kids", "बच्चों का कंटेंट", Icons.Rounded.ChildCare),
        CategoryInfo("agriculture", "Agriculture", "कृषि / खेती", Icons.Rounded.Eco),
        CategoryInfo("automobile", "Automobile", "ऑटोमोबाइल", Icons.Rounded.DirectionsCar),
        CategoryInfo("real_estate", "Real Estate", "रियल एस्टेट", Icons.Rounded.HomeWork),
        CategoryInfo("diy", "DIY & Crafts", "DIY और क्राफ्ट", Icons.Rounded.Handyman),
        CategoryInfo("art", "Art & Design", "आर्ट और डिज़ाइन", Icons.Rounded.Palette),
        CategoryInfo("podcasts", "Podcasts", "पॉडकास्ट", Icons.Rounded.Podcasts),
        CategoryInfo("spirituality", "Spirituality", "आध्यात्म", Icons.Rounded.SelfImprovement),
        CategoryInfo("photography", "Photography", "फ़ोटोग्राफ़ी", Icons.Rounded.CameraAlt),
        CategoryInfo("product_reviews", "Product Reviews", "प्रोडक्ट रिव्यू", Icons.Rounded.RateReview),
        CategoryInfo("career", "Career & Jobs", "करियर और जॉब्स", Icons.Rounded.WorkOutline),
        CategoryInfo("lifestyle", "Lifestyle", "लाइफ़स्टाइल", Icons.Rounded.Style),
        CategoryInfo("motivation", "Motivation", "मोटिवेशन", Icons.Rounded.Psychology),
        CategoryInfo("regional_culture", "Regional Culture", "क्षेत्रीय संस्कृति", Icons.Rounded.Groups),
        CategoryInfo("ai_tutorials", "AI & Coding", "AI और कोडिंग", Icons.Rounded.AutoAwesome),
    )

    val roadmapPhases: List<RoadmapPhase> = listOf(
        RoadmapPhase(
            phase = 1,
            titleEn = "Foundation, Auth & Bilingual UI",
            titleHi = "बुनियाद, लॉगिन और हिंदी/English UI",
            summaryEn = "Landing page, Dashboard, Navigation, Profile, 35+ Category list & real-time Hindi/English selector.",
            summaryHi = "लैंडिंग पेज, डैशबोर्ड, नेविगेशन, प्रोफ़ाइल, 35+ कैटेगरी और तुरंत हिंदी/English भाषा बदलाव।",
            isCurrent = true,
            isCompleted = true,
            costNoteEn = "Free (₹0) — Local Room storage active.",
            costNoteHi = "बिल्कुल फ्री (₹0) — लोकल Room स्टोरेज चालू।",
        ),
        RoadmapPhase(
            phase = 2,
            titleEn = "YouTube OAuth & Channel Doctor",
            titleHi = "YouTube OAuth और चैनल डॉक्टर",
            summaryEn = "Read-only YouTube Data v3 & Analytics v2 OAuth sync, daily quota tracker, manual fallback, 5-pillar score & 7/30/90-day plans.",
            summaryHi = "Read-Only YouTube Data v3 व Analytics v2 OAuth सिंक, कोटा ट्रैकर, मैनुअल मोड, 5-पिलर स्कोर और 7/30/90 दिन के प्लान।",
            isCurrent = true,
            isCompleted = true,
            costNoteEn = "Free quota tier (10,000 units/day — ₹0).",
            costNoteHi = "फ्री कोटा (10,000 यूनिट/दिन — ₹0)।",
        ),
        RoadmapPhase(
            phase = 3,
            titleEn = "Gemini AI, Video Doctor & Strategy",
            titleHi = "Gemini AI, वीडियो डॉक्टर और स्ट्रैटेजी",
            summaryEn = "Streaming AI Growth Chat, structured Video Doctor (with optional Photo Picker thumbnail review) & Growth Strategy AI.",
            summaryHi = "स्ट्रीमिंग AI ग्रोथ चैट, वीडियो डॉक्टर (वैकल्पिक थंबनेल फोटो समीक्षा सहित) और ग्रोथ स्ट्रैटेजी AI।",
            isCurrent = true,
            isCompleted = true,
            costNoteEn = "Uses Firebase AI Logic free tier (App Check secured, no API key).",
            costNoteHi = "Firebase AI Logic फ्री टियर (App Check सुरक्षित, बिना API key)।",
        ),
        RoadmapPhase(
            phase = 4,
            titleEn = "Category & Live Intelligence",
            titleHi = "कैटेगरी और लाइव इंटेलिजेंस",
            summaryEn = "Official free RSS trends, category news, YouTube blog updates, public competitor Atom feeds, freshness badges & deduplication.",
            summaryHi = "फ्री RSS ट्रेंड्स, कैटेगरी न्यूज़, YouTube अपडेट, पब्लिक कॉम्पिटिटर फ़ीड, ताज़गी बैज और डुप्लीकेट हटाना।",
            isCurrent = true,
            isCompleted = true,
            costNoteEn = "Free public RSS & Atom feeds (₹0, no API key).",
            costNoteHi = "बिल्कुल फ्री पब्लिक RSS व Atom फ़ीड (₹0)।",
        ),
        RoadmapPhase(
            phase = 5,
            titleEn = "Content Creation Studio",
            titleHi = "कंटेंट क्रिएशन स्टूडियो",
            summaryEn = "SEO Studio, Script Quality Analyzer, Thumbnail Concept Studio (with live mockup preview) & Content Calendar.",
            summaryHi = "SEO स्टूडियो, स्क्रिप्ट एनालाइज़र, थंबनेल कॉन्सेप्ट स्टूडियो (लाइव प्रीव्यू सहित) और कंटेंट कैलेंडर।",
            isCurrent = true,
            isCompleted = true,
            costNoteEn = "Uses Firebase AI Logic free tier + local Room calendar (₹0).",
            costNoteHi = "Firebase AI Logic फ्री टियर व लोकल कैलेंडर (₹0)।",
        ),
        RoadmapPhase(
            phase = 6,
            titleEn = "Competitors, Reports & Alerts",
            titleHi = "कॉम्पिटिटर, रिपोर्ट्स और अलर्ट",
            summaryEn = "A/B testing CTR tracker, public competitor feed summary, shareable reports & opt-in local reminders.",
            summaryHi = "A/B टेस्टिंग CTR ट्रैकर, पब्लिक कॉम्पिटिटर समरी, शेयर करने योग्य रिपोर्ट्स व वैकल्पिक अलर्ट।",
            isCurrent = true,
            isCompleted = true,
            costNoteEn = "Free local Room storage & opt-in notifications (₹0).",
            costNoteHi = "फ्री लोकल स्टोरेज व वैकल्पिक नोटिफ़िकेशन (₹0)।",
        ),
        RoadmapPhase(
            phase = 7,
            titleEn = "Admin, Security & Web Launch",
            titleHi = "एडमिन, सुरक्षा और वेबसाइट लॉन्च",
            summaryEn = "Admin console, live security audit, agency workspace label, disabled-payments lock & launch checklist.",
            summaryHi = "एडमिन पैनल, लाइव सुरक्षा ऑडिट, एजेंसी लेबल, पेमेंट लॉक व लॉन्च चेकलिस्ट।",
            isCurrent = true,
            isCompleted = true,
            costNoteEn = "Payments stay strictly disabled until you approve (₹0).",
            costNoteHi = "आपकी मंज़ूरी तक पेमेंट पूरी तरह बंद (₹0)।",
        ),
        RoadmapPhase(
            phase = 8,
            titleEn = "Mobile Polish & Release Readiness",
            titleHi = "मोबाइल पॉलिश और रिलीज़ तैयारी",
            summaryEn = "Clean v1.0 release hardening, bilingual copy sync, edge-to-edge adaptive UI & full test verification.",
            summaryHi = "क्लीन v1.0 रिलीज़ तैयारी, हिंदी/English सिंक, रिस्पॉन्सिव UI और पूरे टेस्ट वेरिफ़िकेशन।",
            isCurrent = true,
            isCompleted = true,
            costNoteEn = "Ready for personal Android use (store fees apply only if you publish).",
            costNoteHi = "आपके निजी Android उपयोग के लिए तैयार (स्टोर शुल्क केवल पब्लिश करने पर)।",
        ),
    )

    fun findCategoryName(id: String, isHindi: Boolean): String {
        val found = categories.firstOrNull { it.id == id }
        return if (found != null) {
            if (isHindi) found.nameHi else found.nameEn
        } else {
            id.replace('_', ' ').replaceFirstChar { it.uppercase() }
        }
    }
}
