package com.example.precarepregrancyai.ui.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.precarepregrancyai.data.LocationProvider
import com.example.precarepregrancyai.data.PreCareRepository
import com.example.precarepregrancyai.network.AppointmentDto
import com.example.precarepregrancyai.network.EmergencyDto
import com.example.precarepregrancyai.network.HospitalDto
import com.example.precarepregrancyai.network.ReportDto
import com.example.precarepregrancyai.network.ReportSummaryDto
import com.example.precarepregrancyai.network.UserDto
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Dashboard: who is signed in, latest reports, next appointment, open emergency, report upload. */
class HomeViewModel(
    private val repo: PreCareRepository,
    private val location: LocationProvider
) : ViewModel() {
    var user by mutableStateOf<UserDto?>(null)
        private set
    var reports by mutableStateOf<List<ReportSummaryDto>>(emptyList())
        private set
    var nextAppointment by mutableStateOf<AppointmentDto?>(null)
        private set
    var activeEmergency by mutableStateOf<EmergencyDto?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    var selectedFile by mutableStateOf<Uri?>(null)
        private set
    var selectedFileName by mutableStateOf<String?>(null)
        private set
    var uploading by mutableStateOf(false)
        private set
    var uploadError by mutableStateOf<String?>(null)
        private set

    init {
        refresh()
    }

    fun refresh() {
        if (loading) return
        loading = true
        error = null
        viewModelScope.launch {
            val me = async { repo.me() }
            val list = async { repo.reports() }
            val appts = async { repo.appointments() }
            val sos = async { repo.activeEmergency() }
            me.await().onSuccess { user = it }.onFailure { error = it.message }
            list.await().onSuccess { reports = it }
            appts.await().onSuccess { all ->
                nextAppointment = all
                    .filter { it.status == "CONFIRMED" || it.status == "PENDING_CONFIRMATION" }
                    .minByOrNull { it.appointmentTime.orEmpty() }
            }
            sos.await().onSuccess { activeEmergency = it }
            loading = false
        }
    }

    fun selectFile(uri: Uri, displayName: String?) {
        selectedFile = uri
        selectedFileName = displayName ?: "Selected document"
        uploadError = null
    }

    /** Uploads the chosen report; the backend extracts text, triages it and acts on the risk. */
    fun upload(onAnalyzed: (reportId: String) -> Unit) {
        val uri = selectedFile
        if (uri == null) {
            uploadError = "Choose a report to analyse first"
            return
        }
        if (uploading) return
        uploading = true
        uploadError = null
        viewModelScope.launch {
            val here = location.lastKnown()
            repo.uploadReport(uri, here?.latitude, here?.longitude)
                .onSuccess { report ->
                    selectedFile = null
                    selectedFileName = null
                    report.id?.let(onAnalyzed)
                    refresh()
                }
                .onFailure { uploadError = it.message }
            uploading = false
        }
    }
}

/** One analysed report: results, and the agent's follow-up action the user can accept or decline. */
class ReportViewModel(private val repo: PreCareRepository, private val reportId: String) : ViewModel() {
    var report by mutableStateOf<ReportDto?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var acting by mutableStateOf(false)
        private set
    var actionMessage by mutableStateOf<String?>(null)
        private set

    init {
        load()
    }

    fun load() {
        loading = true
        error = null
        viewModelScope.launch {
            repo.report(reportId).onSuccess { report = it }.onFailure { error = it.message }
            loading = false
        }
    }

    /** Accept or decline the proposed action (auto-scheduled visit or routine booking). */
    fun respond(accept: Boolean, then: () -> Unit = {}) {
        if (acting) return
        acting = true
        viewModelScope.launch {
            repo.respondToReportAction(reportId, accept)
                .onSuccess {
                    actionMessage = it.message
                    repo.report(reportId).onSuccess { r -> report = r }
                    then()
                }
                .onFailure { error = it.message }
            acting = false
        }
    }
}

class BookingViewModel(
    private val repo: PreCareRepository,
    private val location: LocationProvider
) : ViewModel() {
    var hospitals by mutableStateOf<List<HospitalDto>>(emptyList())
        private set
    var selectedId by mutableStateOf<String?>(null)
    var date by mutableStateOf<LocalDate>(LocalDate.now().plusDays(1))
    var time by mutableStateOf(TIME_SLOTS[1])
    var usingLocation by mutableStateOf(false)
        private set
    var loading by mutableStateOf(true)
        private set
    var booking by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    val selected: HospitalDto? get() = hospitals.firstOrNull { it.id == selectedId }

    init {
        load()
    }

    fun load() {
        loading = true
        error = null
        viewModelScope.launch {
            val here = location.lastKnown()
            usingLocation = here != null
            repo.nearbyHospitals(here?.latitude, here?.longitude)
                .onSuccess { list ->
                    hospitals = list
                    if (selectedId == null || list.none { it.id == selectedId }) {
                        selectedId = (list.firstOrNull { it.isClosest == true } ?: list.firstOrNull())?.id
                    }
                }
                .onFailure { error = it.message }
            loading = false
        }
    }

    fun book(onBooked: (appointmentId: String) -> Unit) {
        val h = selected
        if (h == null) {
            error = "Choose a hospital"
            return
        }
        if (booking) return
        booking = true
        error = null
        viewModelScope.launch {
            repo.book(
                doctor = h.doctorName ?: "On-duty obstetrician",
                hospital = h.name ?: "Hospital",
                date = date.format(DateTimeFormatter.ISO_LOCAL_DATE),
                time = time
            ).onSuccess { a -> a.id?.let(onBooked) }
                .onFailure { error = it.message }
            booking = false
        }
    }

    companion object {
        val TIME_SLOTS = listOf("9:00 AM", "10:30 AM", "12:00 PM", "2:30 PM", "4:00 PM", "5:30 PM")
    }
}

class AppointmentViewModel(private val repo: PreCareRepository, private val appointmentId: String) : ViewModel() {
    var appointment by mutableStateOf<AppointmentDto?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var working by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        load()
    }

    fun load() {
        loading = true
        error = null
        viewModelScope.launch {
            repo.appointments()
                .onSuccess { all ->
                    appointment = all.firstOrNull { it.id == appointmentId }
                    if (appointment == null) error = "Appointment not found"
                }
                .onFailure { error = it.message }
            loading = false
        }
    }

    fun confirm() = act { repo.confirmAppointment(appointmentId) }
    fun cancel() = act { repo.cancelAppointment(appointmentId) }

    private fun act(block: suspend () -> Result<AppointmentDto>) {
        if (working) return
        working = true
        error = null
        viewModelScope.launch {
            block().onSuccess { appointment = it }.onFailure { error = it.message }
            working = false
        }
    }
}
