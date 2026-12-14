package com.example.precarepregrancyai.network

import com.example.precarepregrancyai.BuildConfig
import com.example.precarepregrancyai.data.SessionStore
import com.google.gson.FieldNamingPolicy
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Builds the Retrofit client with bearer auth and automatic, single-flight token refresh. */
class ApiClient(private val session: SessionStore, baseUrl: String = BuildConfig.API_BASE_URL) {

    val gson: Gson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    /** Plain client for the refresh call itself (no auth interceptor, no authenticator). */
    private val bareClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        // Often the first call after the app opens: a free-tier server may need ~1 min to wake up.
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    private val refreshUrl = baseUrl.trimEnd('/') + "/auth/refresh"

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        // Report upload runs OCR + triage, and Maya may call an AI provider: allow time for both.
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(BearerInterceptor())
        .authenticator(RefreshingAuthenticator())
        .apply {
            if (BuildConfig.DEBUG) {
                // Headers would print tokens; bodies would print health data. Log only the request line.
                addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
            }
        }
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(ApiService::class.java)

    private inner class BearerInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val token = session.accessToken
            if (token == null || isPublicAuthPath(request)) {
                return chain.proceed(request)
            }
            return chain.proceed(request.newBuilder().header("Authorization", "Bearer $token").build())
        }
    }

    /** Called by OkHttp on 401: rotate the refresh token once and retry, or sign the user out. */
    private inner class RefreshingAuthenticator : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            if (isPublicAuthPath(response.request) || priorResponses(response) >= 2) {
                return null
            }
            val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            synchronized(this@ApiClient) {
                val current = session.accessToken ?: return null
                // Another request already refreshed while this one was in flight: just retry.
                if (sentToken != null && sentToken != current) {
                    return response.request.newBuilder().header("Authorization", "Bearer $current").build()
                }
                val refresh = session.refreshToken ?: return null
                return when (val outcome = refresh(refresh)) {
                    is RefreshOutcome.Refreshed ->
                        response.request.newBuilder().header("Authorization", "Bearer ${outcome.accessToken}").build()
                    RefreshOutcome.Rejected -> {
                        session.clear() // refresh token expired or revoked: back to the login screen
                        null
                    }
                    RefreshOutcome.Unavailable -> null // offline / server error: keep the session
                }
            }
        }

        private fun refresh(refreshToken: String): RefreshOutcome {
            val body = gson.toJson(RefreshRequest(refreshToken)).toRequestBody(JSON)
            return try {
                bareClient.newCall(Request.Builder().url(refreshUrl).post(body).build()).execute().use { r ->
                    when {
                        r.code == 400 || r.code == 401 || r.code == 403 || r.code == 422 -> RefreshOutcome.Rejected
                        !r.isSuccessful -> RefreshOutcome.Unavailable
                        else -> {
                            val auth = gson.fromJson(r.body?.charStream(), AuthResponse::class.java)
                            val access = auth?.accessToken
                            val newRefresh = auth?.refreshToken
                            if (access == null || newRefresh == null) {
                                RefreshOutcome.Unavailable
                            } else {
                                session.save(access, newRefresh)
                                RefreshOutcome.Refreshed(access)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                RefreshOutcome.Unavailable
            }
        }

        private fun priorResponses(response: Response): Int {
            var count = 1
            var prior = response.priorResponse
            while (prior != null) {
                count++
                prior = prior.priorResponse
            }
            return count
        }
    }

    private fun isPublicAuthPath(request: Request): Boolean {
        val path = request.url.encodedPath
        return PUBLIC_AUTH_PATHS.any { path.endsWith(it) }
    }

    private sealed interface RefreshOutcome {
        data class Refreshed(val accessToken: String) : RefreshOutcome
        data object Rejected : RefreshOutcome
        data object Unavailable : RefreshOutcome
    }

    companion object {
        private val JSON = "application/json".toMediaType()

        /** Endpoints used while signed out: a 401 from them means bad credentials, not an expired session. */
        val PUBLIC_AUTH_PATHS = listOf(
            "/auth/login", "/auth/signup", "/auth/google", "/auth/refresh", "/auth/forgot-password", "/auth/reset-password"
        )
    }
}
