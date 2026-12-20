package com.example.data.auth

import android.accounts.AccountManager
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CancellationException

data class DeviceGoogleAccount(
    val email: String,
    val displayName: String,
)

sealed interface DeviceSignInResult {
    data class Success(val account: DeviceGoogleAccount) : DeviceSignInResult
    data object Cancelled : DeviceSignInResult
    data object NoDeviceAccount : DeviceSignInResult
    data class Error(val message: String) : DeviceSignInResult
}

object DeviceGoogleSignInHelper {

    fun findActivity(context: Context): Activity? {
        var current: Context? = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }

    /**
     * Opens the official Android Credential Manager sheet for the Google account
     * already signed in on the device. Keeps manual login completely available too.
     */
    suspend fun signInWithDeviceGoogle(context: Context): DeviceSignInResult {
        val serverClientId = BuildConfig.OAUTH_WEB_CLIENT_ID
        if (serverClientId.isBlank()) {
            return DeviceSignInResult.Error("OAuth Client ID is not configured.")
        }
        val activity = findActivity(context)
            ?: return DeviceSignInResult.Error("Unable to access screen for Google Sign-In.")

        return try {
            val option = GetSignInWithGoogleOption.Builder(serverClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(option)
                .build()

            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val email = googleCred.id.trim()
                val name = googleCred.displayName?.trim().orEmpty()
                    .ifBlank { email.substringBefore('@') }
                DeviceSignInResult.Success(DeviceGoogleAccount(email = email, displayName = name))
            } else {
                DeviceSignInResult.Error("Unsupported credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("DeviceAuth", "Google sign-in cancelled: ${e.message}")
            DeviceSignInResult.Cancelled
        } catch (_: NoCredentialException) {
            DeviceSignInResult.NoDeviceAccount
        } catch (e: GetCredentialException) {
            Log.w("DeviceAuth", "Credential Manager error: ${e.type} - ${e.message}")
            DeviceSignInResult.Error(e.errorMessage?.toString() ?: "Google sign-in unavailable.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DeviceSignInResult.Error(e.localizedMessage ?: "Unexpected sign-in error.")
        }
    }

    /**
     * Native system Google account chooser (API 24+, zero dangerous permissions).
     * Lets users pick any Google/YouTube account already on the device or add another manually.
     */
    fun createGoogleAccountChooserIntent(): Intent {
        @Suppress("DEPRECATION")
        return AccountManager.newChooseAccountIntent(
            null,
            null,
            arrayOf("com.google"),
            null,
            null,
            null,
            null,
        )
    }
}
