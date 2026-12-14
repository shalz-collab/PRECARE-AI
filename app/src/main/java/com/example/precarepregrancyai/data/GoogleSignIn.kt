package com.example.precarepregrancyai.data

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.precarepregrancyai.BuildConfig
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

/**
 * "Continue with Google" through Android's Credential Manager. Shows Google's account picker and
 * returns a Google ID token for the backend to verify. Needs an Activity context.
 */
object GoogleSignIn {

    /** The button is only shown when the build was given a Web client ID. */
    val isConfigured: Boolean get() = BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()

    sealed interface Outcome {
        data class Token(val idToken: String) : Outcome
        /** The user closed the picker: nothing to report. */
        data object Cancelled : Outcome
        data class Failed(val message: String) : Outcome
    }

    suspend fun requestIdToken(activityContext: Context): Outcome {
        if (!isConfigured) return Outcome.Failed("Google sign-in isn't set up in this build.")
        val option = GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        return try {
            val credential = CredentialManager.create(activityContext)
                .getCredential(activityContext, request).credential
            if (credential is CustomCredential && credential.type in GOOGLE_ID_TOKEN_TYPES) {
                Outcome.Token(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                Outcome.Failed("Google sign-in returned an unexpected response.")
            }
        } catch (e: GetCredentialCancellationException) {
            Outcome.Cancelled
        } catch (e: NoCredentialException) {
            Outcome.Failed("No Google account is available. Add one in your phone's Settings and try again.")
        } catch (e: GoogleIdTokenParsingException) {
            Log.w(TAG, "Bad Google ID token", e)
            Outcome.Failed("Google sign-in failed. Please try again.")
        } catch (e: GetCredentialException) {
            // Most often a setup problem: the app's package/SHA-1 isn't registered in Google Cloud.
            Log.w(TAG, "Google sign-in failed: ${e.type}", e)
            Outcome.Failed("Google sign-in failed. Please try again or use your email and password.")
        }
    }

    private const val TAG = "GoogleSignIn"
    private val GOOGLE_ID_TOKEN_TYPES = setOf(
        GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
        GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_SIWG_CREDENTIAL
    )
}
