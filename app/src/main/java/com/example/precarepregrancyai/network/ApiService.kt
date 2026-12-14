package com.example.precarepregrancyai.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/** PreCare backend API. Paths are relative to BuildConfig.API_BASE_URL. */
interface ApiService {

    @GET("health")
    suspend fun checkHealth(): Map<String, Any?>

    // ---- auth (public)
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("auth/signup")
    suspend fun signup(@Body body: SignupRequest): AuthResponse

    @POST("auth/google")
    suspend fun googleSignIn(@Body body: GoogleSignInRequest): AuthResponse

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body body: ForgotPasswordRequest): MessageResponse

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body body: ResetPasswordRequest): MessageResponse

    // ---- account
    @GET("auth/me")
    suspend fun me(): UserDto

    @PATCH("auth/me")
    suspend fun updateMe(@Body body: UpdateProfileRequest): UserDto

    @POST("auth/change-password")
    suspend fun changePassword(@Body body: ChangePasswordRequest): MessageResponse

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest): Response<Unit>

    @GET("auth/emergency-contacts")
    suspend fun emergencyContacts(): List<EmergencyContactDto>

    @POST("auth/emergency-contacts")
    suspend fun addEmergencyContact(@Body body: EmergencyContactRequest): EmergencyContactDto

    @DELETE("auth/emergency-contacts/{id}")
    suspend fun deleteEmergencyContact(@Path("id") id: Long): Response<Unit>

    // ---- reports
    @Multipart
    @POST("reports/upload")
    suspend fun uploadReport(
        @Part file: MultipartBody.Part,
        @Part("lat") lat: RequestBody?,
        @Part("lon") lon: RequestBody?
    ): ReportDto

    @GET("reports")
    suspend fun reports(): ReportListResponse

    @GET("reports/{id}")
    suspend fun report(@Path("id") id: String): ReportDto

    @POST("reports/{id}/confirm")
    suspend fun confirmReportAction(@Path("id") id: String, @Body body: ConfirmRequest): MessageResponse

    // ---- appointments
    @GET("appointments/nearby-hospitals")
    suspend fun nearbyHospitals(@Query("lat") lat: Double?, @Query("lon") lon: Double?): List<HospitalDto>

    @GET("appointments")
    suspend fun appointments(): List<AppointmentDto>

    @POST("appointments/book")
    suspend fun book(@Body body: BookRequest): AppointmentDto

    @POST("appointments/{id}/confirm")
    suspend fun confirmAppointment(@Path("id") id: String): AppointmentDto

    @POST("appointments/{id}/cancel")
    suspend fun cancelAppointment(@Path("id") id: String): AppointmentDto

    // ---- emergency
    @POST("emergency/trigger")
    suspend fun triggerEmergency(@Body body: TriggerEmergencyRequest): EmergencyDto

    @GET("emergency/active")
    suspend fun activeEmergency(): EmergencyDto

    @POST("emergency/{id}/resolve")
    suspend fun resolveEmergency(@Path("id") id: String): EmergencyDto

    // ---- health tracking
    @POST("health-tracking/metrics")
    suspend fun recordMetrics(@Body body: MetricsRequest): HealthMetricDto

    @GET("health-tracking/history")
    suspend fun metricsHistory(@Query("limit") limit: Int = 30): List<HealthMetricDto>

    // ---- Ask Maya
    @POST("maya/chat")
    suspend fun chat(@Body body: ChatRequest): ChatResponse

    @GET("maya/chat/history")
    suspend fun chatHistory(@Query("limit") limit: Int = 50): List<ChatMessageDto>
}
