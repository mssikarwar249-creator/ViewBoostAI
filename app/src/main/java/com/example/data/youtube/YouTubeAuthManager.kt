package com.example.data.youtube

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

sealed interface YouTubeAuthStep {
    data class TokenReady(val accessToken: String) : YouTubeAuthStep
    data class NeedsConsent(val intentSenderRequest: IntentSenderRequest) : YouTubeAuthStep
    data class Failed(val message: String, val statusCode: Int? = null) : YouTubeAuthStep
}

/**
 * Handles official Android OAuth 2.0 authorization using Google Play Services AuthorizationClient.
 * Requests ONLY read-only YouTube Data & YouTube Analytics scopes — zero write or subscribe access.
 * Keeps short-lived access tokens strictly in memory (never persisted on disk).
 */
class YouTubeAuthManager(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build(),
) {

    @Volatile
    private var cachedAccessToken: String? = null

    fun currentAccessToken(): String? = cachedAccessToken

    fun hasCachedToken(): Boolean = !cachedAccessToken.isNullOrBlank()

    fun requestReadOnlyAuthorization(
        activity: Activity,
        accountEmail: String? = null,
        onResult: (YouTubeAuthStep) -> Unit,
    ) {
        val builder = AuthorizationRequest.builder()
            .setRequestedScopes(READ_ONLY_SCOPES)
        if (!accountEmail.isNullOrBlank()) {
            builder.setAccount(android.accounts.Account(accountEmail.trim(), "com.google"))
        }
        val request = builder.build()

        Identity.getAuthorizationClient(activity)
            .authorize(request)
            .addOnSuccessListener { result: AuthorizationResult ->
                if (result.hasResolution()) {
                    val pendingIntent = result.pendingIntent
                    if (pendingIntent != null) {
                        val senderRequest = IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                        onResult(YouTubeAuthStep.NeedsConsent(senderRequest))
                    } else {
                        onResult(YouTubeAuthStep.Failed("Consent dialog unavailable."))
                    }
                } else {
                    val token = result.accessToken
                    if (!token.isNullOrBlank()) {
                        cachedAccessToken = token
                        onResult(YouTubeAuthStep.TokenReady(token))
                    } else {
                        onResult(YouTubeAuthStep.Failed("No access token returned by Google Play Services."))
                    }
                }
            }
            .addOnFailureListener { e ->
                val code = (e as? ApiException)?.statusCode
                onResult(
                    YouTubeAuthStep.Failed(
                        message = e.localizedMessage ?: "Authorization request failed.",
                        statusCode = code,
                    ),
                )
            }
    }

    fun handleConsentActivityResult(
        context: Context,
        data: Intent?,
    ): YouTubeAuthStep {
        return try {
            val result = Identity.getAuthorizationClient(context)
                .getAuthorizationResultFromIntent(data)
            val token = result.accessToken
            if (!token.isNullOrBlank()) {
                cachedAccessToken = token
                YouTubeAuthStep.TokenReady(token)
            } else {
                YouTubeAuthStep.Failed("Authorization completed without an access token.")
            }
        } catch (e: ApiException) {
            YouTubeAuthStep.Failed(
                message = e.localizedMessage ?: "Authorization cancelled or failed.",
                statusCode = e.statusCode,
            )
        } catch (e: Exception) {
            YouTubeAuthStep.Failed(e.localizedMessage ?: "Unexpected authorization error.")
        }
    }

    fun clearCachedToken(context: Context, onComplete: () -> Unit = {}) {
        val tokenToRevoke = cachedAccessToken
        cachedAccessToken = null
        if (tokenToRevoke.isNullOrBlank()) {
            onComplete()
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val form = FormBody.Builder()
                    .add("token", tokenToRevoke)
                    .build()
                val req = Request.Builder()
                    .url("https://oauth2.googleapis.com/revoke")
                    .post(form)
                    .build()
                httpClient.newCall(req).execute().close()
            } catch (_: Exception) {
                // Local in-memory token is already cleared; network failure shouldn't block disconnect.
            }
        }
        onComplete()
    }

    companion object {
        const val SCOPE_YOUTUBE_READONLY = "https://www.googleapis.com/auth/youtube.readonly"
        const val SCOPE_ANALYTICS_READONLY = "https://www.googleapis.com/auth/yt-analytics.readonly"

        val READ_ONLY_SCOPES: List<Scope> = listOf(
            Scope(SCOPE_YOUTUBE_READONLY),
            Scope(SCOPE_ANALYTICS_READONLY),
        )
    }
}
