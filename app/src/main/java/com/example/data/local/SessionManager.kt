package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ConnectedYouTubeState(
    val channelId: String = "",
    val channelTitle: String = "",
    val channelHandle: String = "",
    val lastSyncedAtMillis: Long = 0L,
) {
    val isConnected: Boolean get() = channelId.isNotBlank()
}

class SessionManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _activeUserId = MutableStateFlow(readActiveUserId())
    val activeUserId: StateFlow<Long?> = _activeUserId.asStateFlow()

    private val _guestLanguage = MutableStateFlow(prefs.getString(KEY_LANGUAGE, "hi") ?: "hi")
    val guestLanguage: StateFlow<String> = _guestLanguage.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean(KEY_DARK_THEME, true))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _dailyQuotaUsed = MutableStateFlow(readTodayQuota())
    val dailyQuotaUsed: StateFlow<Int> = _dailyQuotaUsed.asStateFlow()

    private val _connectedYouTube = MutableStateFlow(readConnectedYouTube())
    val connectedYouTube: StateFlow<ConnectedYouTubeState> = _connectedYouTube.asStateFlow()

    private val _deviceGoogleEmail = MutableStateFlow(prefs.getString(KEY_DEVICE_GOOGLE_EMAIL, "").orEmpty())
    val deviceGoogleEmail: StateFlow<String> = _deviceGoogleEmail.asStateFlow()

    private val _uploadRemindersEnabled = MutableStateFlow(prefs.getBoolean(KEY_UPLOAD_REMINDERS, false))
    val uploadRemindersEnabled: StateFlow<Boolean> = _uploadRemindersEnabled.asStateFlow()

    private val _weeklyReviewEnabled = MutableStateFlow(prefs.getBoolean(KEY_WEEKLY_REVIEW, false))
    val weeklyReviewEnabled: StateFlow<Boolean> = _weeklyReviewEnabled.asStateFlow()

    private val _agencyWorkspaceName = MutableStateFlow(prefs.getString(KEY_AGENCY_LABEL, "").orEmpty())
    val agencyWorkspaceName: StateFlow<String> = _agencyWorkspaceName.asStateFlow()

    private val _completedLaunchIds = MutableStateFlow(
        prefs.getStringSet(KEY_LAUNCH_CHECKLIST, DEFAULT_LAUNCH_CHECKED) ?: DEFAULT_LAUNCH_CHECKED,
    )
    val completedLaunchIds: StateFlow<Set<String>> = _completedLaunchIds.asStateFlow()

    private fun readActiveUserId(): Long? {
        val stored = prefs.getLong(KEY_ACTIVE_USER_ID, NO_USER)
        return if (stored == NO_USER) null else stored
    }

    private fun todayUtcKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date())
    }

    private fun readTodayQuota(): Int {
        val savedDate = prefs.getString(KEY_QUOTA_DATE, "")
        return if (savedDate == todayUtcKey()) prefs.getInt(KEY_QUOTA_UNITS, 0) else 0
    }

    private fun readConnectedYouTube(): ConnectedYouTubeState {
        return ConnectedYouTubeState(
            channelId = prefs.getString(KEY_YT_CHANNEL_ID, "").orEmpty(),
            channelTitle = prefs.getString(KEY_YT_CHANNEL_TITLE, "").orEmpty(),
            channelHandle = prefs.getString(KEY_YT_CHANNEL_HANDLE, "").orEmpty(),
            lastSyncedAtMillis = prefs.getLong(KEY_YT_LAST_SYNC, 0L),
        )
    }

    fun recordQuotaUnits(units: Int) {
        val today = todayUtcKey()
        val current = if (prefs.getString(KEY_QUOTA_DATE, "") == today) {
            prefs.getInt(KEY_QUOTA_UNITS, 0)
        } else {
            0
        }
        val next = (current + units).coerceAtLeast(0)
        prefs.edit()
            .putString(KEY_QUOTA_DATE, today)
            .putInt(KEY_QUOTA_UNITS, next)
            .apply()
        _dailyQuotaUsed.value = next
    }

    fun saveConnectedYouTube(
        channelId: String,
        channelTitle: String,
        channelHandle: String,
        syncedAtMillis: Long,
    ) {
        prefs.edit()
            .putString(KEY_YT_CHANNEL_ID, channelId)
            .putString(KEY_YT_CHANNEL_TITLE, channelTitle)
            .putString(KEY_YT_CHANNEL_HANDLE, channelHandle)
            .putLong(KEY_YT_LAST_SYNC, syncedAtMillis)
            .apply()
        _connectedYouTube.value = ConnectedYouTubeState(
            channelId = channelId,
            channelTitle = channelTitle,
            channelHandle = channelHandle,
            lastSyncedAtMillis = syncedAtMillis,
        )
    }

    fun clearConnectedYouTube() {
        prefs.edit()
            .remove(KEY_YT_CHANNEL_ID)
            .remove(KEY_YT_CHANNEL_TITLE)
            .remove(KEY_YT_CHANNEL_HANDLE)
            .remove(KEY_YT_LAST_SYNC)
            .apply()
        _connectedYouTube.value = ConnectedYouTubeState()
    }

    fun setActiveUser(userId: Long) {
        prefs.edit().putLong(KEY_ACTIVE_USER_ID, userId).apply()
        _activeUserId.value = userId
    }

    fun setDeviceGoogleEmail(email: String) {
        val clean = email.trim()
        prefs.edit().putString(KEY_DEVICE_GOOGLE_EMAIL, clean).apply()
        _deviceGoogleEmail.value = clean
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_ACTIVE_USER_ID)
            .remove(KEY_DEVICE_GOOGLE_EMAIL)
            .apply()
        _activeUserId.value = null
        _deviceGoogleEmail.value = ""
    }

    fun setLanguage(code: String) {
        val normalized = if (code == "en") "en" else "hi"
        prefs.edit().putString(KEY_LANGUAGE, normalized).apply()
        _guestLanguage.value = normalized
    }

    fun setDarkTheme(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
        _isDarkTheme.value = isDark
    }

    fun setUploadRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_UPLOAD_REMINDERS, enabled).apply()
        _uploadRemindersEnabled.value = enabled
    }

    fun setWeeklyReviewEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WEEKLY_REVIEW, enabled).apply()
        _weeklyReviewEnabled.value = enabled
    }

    fun setAgencyWorkspaceName(name: String) {
        val clean = name.trim()
        prefs.edit().putString(KEY_AGENCY_LABEL, clean).apply()
        _agencyWorkspaceName.value = clean
    }

    fun toggleLaunchCheckItem(id: String) {
        val next = _completedLaunchIds.value.toMutableSet()
        if (!next.add(id)) next.remove(id)
        prefs.edit().putStringSet(KEY_LAUNCH_CHECKLIST, next).apply()
        _completedLaunchIds.value = next.toSet()
    }

    companion object {
        private const val PREFS_NAME = "viewboost_session_prefs"
        private const val KEY_ACTIVE_USER_ID = "active_user_id"
        private const val KEY_LANGUAGE = "preferred_language"
        private const val KEY_DARK_THEME = "is_dark_theme"
        private const val KEY_QUOTA_DATE = "yt_quota_date_utc"
        private const val KEY_QUOTA_UNITS = "yt_quota_units"
        private const val KEY_YT_CHANNEL_ID = "yt_channel_id"
        private const val KEY_YT_CHANNEL_TITLE = "yt_channel_title"
        private const val KEY_YT_CHANNEL_HANDLE = "yt_channel_handle"
        private const val KEY_YT_LAST_SYNC = "yt_last_sync_millis"
        private const val KEY_DEVICE_GOOGLE_EMAIL = "device_google_email"
        private const val KEY_UPLOAD_REMINDERS = "opt_in_upload_reminders"
        private const val KEY_WEEKLY_REVIEW = "opt_in_weekly_review"
        private const val KEY_AGENCY_LABEL = "agency_workspace_label"
        private const val KEY_LAUNCH_CHECKLIST = "launch_checklist_ids"
        private val DEFAULT_LAUNCH_CHECKED = setOf("chk_branding", "chk_honesty", "chk_payments_off")
        private const val NO_USER = -1L
    }
}
