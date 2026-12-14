package com.example.precarepregrancyai.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.example.precarepregrancyai.network.ApiClient
import com.example.precarepregrancyai.network.ApiErrorBody
import com.example.precarepregrancyai.network.AuthResponse
import com.example.precarepregrancyai.network.BookRequest
import com.example.precarepregrancyai.network.ChangePasswordRequest
import com.example.precarepregrancyai.network.ChatRequest
import com.example.precarepregrancyai.network.ConfirmRequest
import com.example.precarepregrancyai.network.EmergencyContactRequest
import com.example.precarepregrancyai.network.ForgotPasswordRequest
import com.example.precarepregrancyai.network.GoogleSignInRequest
import com.example.precarepregrancyai.network.LoginRequest
import com.example.precarepregrancyai.network.LogoutRequest
import com.example.precarepregrancyai.network.MetricsRequest
import com.example.precarepregrancyai.network.ResetPasswordRequest
import com.example.precarepregrancyai.network.SignupRequest
import com.example.precarepregrancyai.network.TriggerEmergencyRequest
import com.example.precarepregrancyai.network.UpdateProfileRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException

/** Thrown inside [PreCareRepository] calls; [message] is safe to show to the user. */
class AppError(message: String, val status: Int? = null) : Exception(message)

/** The one place screens go through to reach the backend. All calls are main-safe. */
class PreCareRepository(
    private val client: ApiClient,
    private val session: SessionStore,
    private val resolver: ContentResolver
) {
    private val api = client.api

    // ------------------------------------------------------------------ auth

    suspend fun login(email: String, password: String) = call {
        startSession(api.login(LoginRequest(email.trim(), password)))
    }

    suspend fun signup(name: String, email: String, password: String, phone: String?) = call {
        startSession(api.signup(SignupRequest(email.trim(), password, name.trim(), phone?.trim()?.ifBlank { null })))
    }

    suspend fun googleSignIn(idToken: String) = call {
        startSession(api.googleSignIn(GoogleSignInRequest(idToken)))
    }

    suspend fun forgotPassword(email: String) = call { api.forgotPassword(ForgotPasswordRequest(email.trim())) }

    suspend fun resetPassword(email: String, code: String, newPassword: String) =
        call { api.resetPassword(ResetPasswordRequest(email.trim(), code.filter { it.isDigit() }, newPassword)) }

    suspend fun changePassword(current: String, new: String) =
        call { api.changePassword(ChangePasswordRequest(current, new)) }

    suspend fun me() = call { api.me() }

    suspend fun updateProfile(fullName: String?, mobile: String?) =
        call { api.updateMe(UpdateProfileRequest(fullName?.trim(), mobile?.trim())) }

    /** Revokes the refresh token server-side when online; always signs out locally. */
    suspend fun logout() {
        val refresh = session.refreshToken
        runCatching { withContext(Dispatchers.IO) { api.logout(LogoutRequest(refresh)) } }
        session.clear()
    }

    private fun startSession(auth: AuthResponse): AuthResponse {
        val access = auth.accessToken ?: throw AppError("Sign-in failed: no token returned")
        val refresh = auth.refreshToken ?: throw AppError("Sign-in failed: no refresh token returned")
        session.save(access, refresh)
        return auth
    }

    // ------------------------------------------------------------------ emergency contacts

    suspend fun contacts() = call { api.emergencyContacts() }

    suspend fun addContact(name: String, phone: String, relationship: String?, primary: Boolean) = call {
        api.addEmergencyContact(EmergencyContactRequest(name.trim(), phone.trim(), relationship?.trim(), primary))
    }

    suspend fun deleteContact(id: Long) = call {
        val r = api.deleteEmergencyContact(id)
        if (!r.isSuccessful) throw HttpException(r)
    }

    // ------------------------------------------------------------------ reports

    suspend fun uploadReport(uri: Uri, lat: Double?, lon: Double?) = call {
        val (name, mime, bytes) = readDocument(uri)
        val part = MultipartBody.Part.createFormData("file", name, bytes.toRequestBody(mime.toMediaTypeOrNull()))
        val text = "text/plain".toMediaTypeOrNull()
        api.uploadReport(part, lat?.toString()?.toRequestBody(text), lon?.toString()?.toRequestBody(text))
    }

    suspend fun reports() = call { api.reports().reports.orEmpty() }
    suspend fun report(id: String) = call { api.report(id) }
    suspend fun respondToReportAction(id: String, accept: Boolean) =
        call { api.confirmReportAction(id, ConfirmRequest(accept)) }

    private fun readDocument(uri: Uri): Triple<String, String, ByteArray> {
        var name: String? = null
        var size: Long? = null
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                name = c.getString(0)
                if (!c.isNull(1)) size = c.getLong(1)
            }
        }
        if ((size ?: 0L) > MAX_UPLOAD_BYTES) throw AppError("File is larger than 20 MB")
        val mime = resolver.getType(uri) ?: "application/octet-stream"
        val bytes = resolver.openInputStream(uri)?.use { input ->
            val buffer = input.readBytes()
            if (buffer.size > MAX_UPLOAD_BYTES) throw AppError("File is larger than 20 MB")
            buffer
        } ?: throw AppError("Could not open the selected file")
        // The backend accepts files by extension, so make sure the name has one.
        var fileName = name?.takeIf { it.isNotBlank() } ?: "report"
        if (!fileName.contains('.')) {
            fileName += when (mime) {
                "application/pdf" -> ".pdf"
                "image/jpeg" -> ".jpg"
                "image/png" -> ".png"
                "image/webp" -> ".webp"
                "text/plain" -> ".txt"
                DOCX_MIME -> ".docx"
                else -> ""
            }
        }
        return Triple(fileName, mime, bytes)
    }

    // ------------------------------------------------------------------ appointments

    suspend fun nearbyHospitals(lat: Double?, lon: Double?) = call { api.nearbyHospitals(lat, lon) }
    suspend fun appointments() = call { api.appointments() }
    suspend fun book(doctor: String, hospital: String, date: String, time: String) =
        call { api.book(BookRequest(doctor, hospital, date, time)) }

    suspend fun confirmAppointment(id: String) = call { api.confirmAppointment(id) }
    suspend fun cancelAppointment(id: String) = call { api.cancelAppointment(id) }

    // ------------------------------------------------------------------ emergency

    suspend fun triggerEmergency(lat: Double?, lon: Double?) =
        call { api.triggerEmergency(TriggerEmergencyRequest(lat = lat, lon = lon)) }

    /** The open emergency, or null when there is none. */
    suspend fun activeEmergency() = call { api.activeEmergency().takeIf { it.status == "OPEN" } }
    suspend fun resolveEmergency(id: String) = call { api.resolveEmergency(id) }

    // ------------------------------------------------------------------ health tracking

    suspend fun recordMetrics(request: MetricsRequest) = call { api.recordMetrics(request) }
    suspend fun metricsHistory() = call { api.metricsHistory(30) }

    // ------------------------------------------------------------------ Maya

    suspend fun chat(message: String) = call { api.chat(ChatRequest(message)) }
    suspend fun chatHistory() = call { api.chatHistory(50) }

    // ------------------------------------------------------------------ plumbing

    private suspend fun <T> call(block: suspend () -> T): Result<T> = withContext(Dispatchers.IO) {
        try {
            Result.success(block())
        } catch (e: AppError) {
            Result.failure(e)
        } catch (e: HttpException) {
            Result.failure(AppError(errorMessage(e), e.code()))
        } catch (e: IOException) {
            Result.failure(AppError("Can't reach PreCare. Check your internet connection and try again."))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(AppError("Something went wrong. Please try again."))
        }
    }

    private fun errorMessage(e: HttpException): String {
        val detail = runCatching {
            e.response()?.errorBody()?.charStream()?.use { client.gson.fromJson(it, ApiErrorBody::class.java) }
        }.getOrNull()
        val fieldErrors = detail?.errors?.values?.firstOrNull()
        return when {
            e.code() == 401 && !session.signedIn.value && !isPublicAuthCall(e) ->
                "Your session has ended. Please sign in again."
            !detail?.detail.isNullOrBlank() && e.code() != 500 -> detail?.detail!!
            fieldErrors != null -> fieldErrors
            e.code() >= 500 -> "PreCare is having trouble right now. Please try again shortly."
            else -> "Request failed (${e.code()})"
        }
    }

    private fun isPublicAuthCall(e: HttpException): Boolean {
        val path = e.response()?.raw()?.request?.url?.encodedPath ?: return false
        return ApiClient.PUBLIC_AUTH_PATHS.any { path.endsWith(it) }
    }

    companion object {
        const val MAX_UPLOAD_BYTES = 20L * 1024 * 1024
        const val DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    }
}
