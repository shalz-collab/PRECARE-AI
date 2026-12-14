package com.example.precarepregrancyai.network

import com.google.gson.annotations.SerializedName

/*
 * Wire models for the PreCare Spring Boot backend. Gson maps camelCase properties to the
 * backend's snake_case keys (FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES), so only keys that
 * are not snake_case need @SerializedName. Every response field is nullable on purpose: Gson
 * does not run Kotlin constructors, so a missing key must not become a crash later.
 */

// ---------------------------------------------------------------- errors

/** Error body of every failed request: {"detail": "...", "status": 422, "errors": {...}}. */
data class ApiErrorBody(val detail: String?, val status: Int?, val errors: Map<String, String>?)

// ---------------------------------------------------------------- auth

data class LoginRequest(val email: String, val password: String)

/** Google ID token from Credential Manager; the backend verifies it with Google. */
data class GoogleSignInRequest(val idToken: String)

data class SignupRequest(
    val email: String,
    val password: String,
    val name: String,
    val phone: String? = null,
    val role: String = "PATIENT"
)

data class RefreshRequest(val refreshToken: String)
data class LogoutRequest(val refreshToken: String?)
data class ForgotPasswordRequest(val email: String)
/** [token] is the 6-digit code from the reset e-mail. */
data class ResetPasswordRequest(val email: String, val token: String, val newPassword: String)
data class ChangePasswordRequest(val currentPassword: String, val newPassword: String)
data class UpdateProfileRequest(val fullName: String?, val mobile: String?)

data class UserDto(
    val id: String?,
    val email: String?,
    val name: String?,
    val fullName: String?,
    val role: String?,
    val mobile: String?,
    val createdAt: String?
) {
    val displayName: String get() = fullName ?: name ?: email ?: "there"
    val firstName: String get() = displayName.trim().substringBefore(' ')
}

data class AuthResponse(
    val accessToken: String?,
    val refreshToken: String?,
    val expiresIn: Long?,
    val user: UserDto?
)

data class MessageResponse(val status: String?, val message: String?)

data class EmergencyContactRequest(
    val label: String,
    val phoneNumber: String,
    val relationship: String?,
    val isPrimary: Boolean
)

data class EmergencyContactDto(
    val id: Long?,
    val label: String?,
    val phoneNumber: String?,
    val relationship: String?,
    val isPrimary: Boolean?
)

// ---------------------------------------------------------------- reports

data class IndicatorDto(
    val name: String?,
    val value: String?,
    val normalRange: String?,
    val status: String?,
    val description: String?
)

data class ReportSummaryDto(
    val id: String?,
    val filename: String?,
    val patientName: String?,
    val riskLevel: String?,
    val confidence: Double?,
    val confirmationStatus: String?,
    val createdAt: String?
)

data class ReportListResponse(val count: Int?, val reports: List<ReportSummaryDto>?)

/** GET /reports/{id}, also the relevant part of the upload response. */
data class ReportDto(
    val id: String?,
    val patientName: String?,
    val age: Int?,
    val filename: String?,
    val riskLevel: String?,
    val confidence: Double?,
    val reasoning: String?,
    val recommendation: String?,
    val indicators: List<IndicatorDto>?,
    val autoActions: AutoActionsDto?,
    val requiresConfirmation: Boolean?,
    val confirmationStatus: String?,
    val createdAt: String?
)

/** What the backend agent did after triage: booked a visit, raised an emergency, or nothing. */
data class AutoActionsDto(
    val appointmentAutoBooked: Boolean?,
    val emergencyTriggered: Boolean?,
    val appointmentId: String?,
    val doctor: String?,
    val hospital: String?,
    val appointmentTime: String?,
    val status: String?,
    val emergencyId: String?,
    val ambulance: String?,
    val etaMinutes: Int?,
    val doctorAlerted: Boolean?,
    val familyAlerted: Boolean?
)

data class ConfirmRequest(val confirm: Boolean)

// ---------------------------------------------------------------- appointments

data class HospitalDto(
    val id: String?,
    val name: String?,
    val doctorName: String?,
    val specialization: String?,
    val rating: Double?,
    val address: String?,
    val phone: String?,
    val availability: String?,
    val experience: String?,
    val distanceKm: Double?,
    @SerializedName("mapsUrl") val mapsUrl: String?,
    @SerializedName("aiRecommended") val aiRecommended: Boolean?,
    @SerializedName("isClosest") val isClosest: Boolean?,
    @SerializedName("aiReason") val aiReason: String?
)

data class BookRequest(
    val doctorName: String,
    val hospitalName: String,
    /** yyyy-MM-dd */
    val preferredDate: String,
    /** h:mm a, e.g. 10:30 AM */
    val preferredTime: String
)

data class AppointmentDto(
    val id: String?,
    val doctorName: String?,
    val hospitalName: String?,
    val appointmentTime: String?,
    val date: String?,
    val time: String?,
    val status: String?,
    val notes: String?
)

// ---------------------------------------------------------------- emergency

data class TriggerEmergencyRequest(
    val severity: String = "HIGH",
    val lat: Double? = null,
    val lon: Double? = null
)

data class EmergencyDto(
    val id: String?,
    val severity: String?,
    val ambulanceStatus: String?,
    val doctorAlerted: Boolean?,
    val familyAlerted: Boolean?,
    val etaMinutes: Int?,
    val location: String?,
    /** OPEN, RESOLVED, or NONE from /emergency/active when there is nothing open. */
    val status: String?,
    val triggeredAt: String?
)

// ---------------------------------------------------------------- health tracking

data class MetricsRequest(
    val hemoglobin: Double,
    val systolicBp: Int,
    val diastolicBp: Int,
    val bloodGlucose: Double,
    val weightKg: Double
)

data class MetricCardDto(val title: String?, val value: String?, val status: String?)

data class HealthMetricDto(
    val id: Long?,
    val cards: List<MetricCardDto>?,
    val hemoglobin: Double?,
    val hemoglobinStatus: String?,
    val systolicBp: Int?,
    val diastolicBp: Int?,
    val bloodPressureStatus: String?,
    val bloodGlucose: Double?,
    val bloodGlucoseStatus: String?,
    val weightKg: Double?,
    val weightKgStatus: String?,
    val capturedAt: String?
)

// ---------------------------------------------------------------- Maya

data class ChatRequest(val message: String)
data class ChatResponse(val reply: String?, val latestRisk: String?, val answeredBy: String?)
data class ChatMessageDto(val id: Long?, val role: String?, val content: String?, val isUser: Boolean?, val createdAt: String?)
