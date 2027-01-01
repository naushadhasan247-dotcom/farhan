package com.arshfaris.xflox.data

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.arshfaris.xflox.config.AppConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Pure standalone authentication helper wired strictly to BuildConfig.CUSTOM_SERVER_URL
 * (Render + Neon PostgreSQL) via Android Credential Manager + dynamic public config.
 */
object AuthHelper {
    private const val TAG = "XFloxAuth"

    suspend fun refreshPublicAuthConfig(context: Context): PublicServerAuthConfig? {
        if (!AppConfig.isCustomServerConfigured()) return null
        val cfg = CustomServerAuthClient().fetchPublicConfig().getOrNull() ?: return null
        AppConfig.updatePublicAuthConfig(
            context = context,
            googleWebClientId = cfg.googleWebClientId,
            googleLoginEnabled = cfg.googleLoginEnabled,
            emailLoginEnabled = cfg.emailLoginEnabled
        )
        return cfg
    }

    fun onGoogleSignInClicked(
        context: Context,
        credentialManager: CredentialManager,
        scope: CoroutineScope,
        onAuthSuccess: (AuthSession, Boolean) -> Unit,
        onAuthError: (String) -> Unit,
        onAuthCancelled: () -> Unit = {}
    ) {
        val activity = context.findActivity() ?: run {
            onAuthError("Unable to launch Google Sign-In without an Activity context.")
            return
        }
        if (!AppConfig.isCustomServerConfigured()) {
            onAuthError("Server URL is not configured yet.")
            return
        }

        scope.launch {
            try {
                // Ensure we have the latest dynamic Google Web Client ID from GET /api/config/public
                var clientId = AppConfig.googleWebClientId(context)
                if (clientId.isBlank()) {
                    val refreshed = refreshPublicAuthConfig(context)
                    clientId = refreshed?.googleWebClientId.orEmpty()
                }
                if (clientId.isBlank()) {
                    onAuthError("Google Sign-In is not enabled on the server right now. Please sign in with Email.")
                    return@launch
                }

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val primaryRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val cred = try {
                    credentialManager.getCredential(activity, primaryRequest).credential
                } catch (e: GetCredentialCancellationException) {
                    throw e
                } catch (e: NoCredentialException) {
                    Log.w(TAG, "No account returned via GetGoogleIdOption; trying GetSignInWithGoogleOption", e)
                    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
                    val fallbackRequest = GetCredentialRequest.Builder()
                        .addCredentialOption(signInOption)
                        .build()
                    credentialManager.getCredential(activity, fallbackRequest).credential
                }

                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val idToken = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    val serverClient = CustomServerAuthClient()
                    val authRes = serverClient.signInWithGoogleIdToken(idToken)
                    val user = authRes.getOrElse { err ->
                        onAuthError(AuthValidationUtils.mapAuthError(err))
                        return@launch
                    }
                    val session = AuthSession(
                        userId = user.userId,
                        email = user.email,
                        accessToken = user.token,
                        displayName = user.fullName.ifBlank { user.username },
                        username = user.username,
                        xfxId = user.xfxId,
                        avatarUrl = user.avatarUrl,
                        faceVerificationUrl = user.faceVerificationUrl,
                        faceVerified = user.faceVerified,
                        isVerified = user.isVerified,
                        requireAdForUsernameChange = user.requireAdForUsernameChange
                    )
                    val needsFace = !session.faceVerified && user.isNewUser
                    if (!needsFace) {
                        runCatching {
                            SessionStore(context.applicationContext).saveSession(session)
                        }
                    }
                    onAuthSuccess(session, needsFace)
                } else {
                    onAuthError("Unexpected credential type received.")
                }
            } catch (e: GetCredentialCancellationException) {
                Log.w(TAG, "Google Sign-In cancelled: ${e.message}")
                onAuthCancelled()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Google Sign-In failed", e)
                onAuthError(
                    e.localizedMessage
                        ?: "No Google account found on this device. Add one in Settings or sign in with Email."
                )
            }
        }
    }

    fun signOut(
        credentialManager: CredentialManager?,
        scope: CoroutineScope,
        context: Context? = null,
        onSignOutComplete: () -> Unit = {}
    ) {
        scope.launch {
            withContext(NonCancellable) {
                try {
                    if (context != null) {
                        runCatching { SessionStore(context.applicationContext).clearActiveSession() }
                    }
                    credentialManager?.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Throwable) {
                    Log.w(TAG, "Failed to clear credential state: ${e.message}")
                } finally {
                    onSignOutComplete()
                }
            }
        }
    }
}
