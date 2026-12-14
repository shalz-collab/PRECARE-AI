package com.example.precarepregrancyai.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.precarepregrancyai.data.AppPreferences
import com.example.precarepregrancyai.data.LocationProvider
import com.example.precarepregrancyai.data.PreCareRepository
import com.example.precarepregrancyai.network.EmergencyContactDto
import com.example.precarepregrancyai.network.EmergencyDto
import com.example.precarepregrancyai.network.HealthMetricDto
import com.example.precarepregrancyai.network.MetricsRequest
import com.example.precarepregrancyai.network.UserDto
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

// ------------------------------------------------------------------ Ask Maya

data class ChatItem(val id: String, val fromUser: Boolean, val text: String, val createdAt: String?)

class MayaViewModel(private val repo: PreCareRepository) : ViewModel() {
    val messages = mutableStateListOf<ChatItem>()
    var input by mutableStateOf("")
    var loadingHistory by mutableStateOf(true)
        private set
    var sending by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    private var failedMessage: String? = null

    init {
        viewModelScope.launch {
            repo.chatHistory()
                .onSuccess { history ->
                    messages.clear()
                    history.forEach { m ->
                        val text = m.content ?: return@forEach
                        messages += ChatItem("h${m.id}", m.isUser == true || m.role == "user", text, m.createdAt)
                    }
                }
                .onFailure { error = it.message }
            if (messages.isEmpty()) messages += ChatItem("welcome", false, WELCOME, null)
            loadingHistory = false
        }
    }

    fun send(text: String = input) {
        val message = text.trim()
        if (message.isEmpty() || sending) return
        if (message.length > 2000) {
            error = "Please keep your message under 2000 characters"
            return
        }
        input = ""
        error = null
        messages += ChatItem("u${System.nanoTime()}", true, message, null)
        sending = true
        viewModelScope.launch {
            repo.chat(message)
                .onSuccess { r -> messages += ChatItem("m${System.nanoTime()}", false, r.reply.orEmpty(), null) }
                .onFailure {
                    failedMessage = message
                    error = it.message
                }
            sending = false
        }
    }

    fun retry() {
        val m = failedMessage ?: return
        failedMessage = null
        // The user bubble is already shown; drop it so it is not duplicated.
        messages.lastOrNull()?.takeIf { it.fromUser && it.text == m }?.let { messages.remove(it) }
        send(m)
    }

    private companion object {
        const val WELCOME = "Hello! I'm Maya, your 24/7 PreCare assistant. Ask me about your vitals, nutrition, " +
            "symptoms or pregnancy care. For an emergency, use the SOS button instead."
    }
}

// ------------------------------------------------------------------ health tracking

class HealthViewModel(private val repo: PreCareRepository) : ViewModel() {
    var history by mutableStateOf<List<HealthMetricDto>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var formError by mutableStateOf<String?>(null)
        private set

    val latest: HealthMetricDto? get() = history.firstOrNull()

    init {
        load()
    }

    fun load() {
        loading = true
        error = null
        viewModelScope.launch {
            repo.metricsHistory().onSuccess { history = it }.onFailure { error = it.message }
            loading = false
        }
    }

    /** Validates against the backend's plausibility bounds before sending. */
    fun record(hb: String, systolic: String, diastolic: String, glucose: String, weight: String, onSaved: () -> Unit) {
        val h = hb.toDoubleOrNull()
        val s = systolic.toIntOrNull()
        val d = diastolic.toIntOrNull()
        val g = glucose.toDoubleOrNull()
        val w = weight.toDoubleOrNull()
        formError = when {
            h == null || h !in 2.0..25.0 -> "Hemoglobin should be between 2 and 25 g/dL"
            s == null || s !in 50..260 -> "Systolic pressure should be between 50 and 260"
            d == null || d !in 30..180 -> "Diastolic pressure should be between 30 and 180"
            (s ?: 0) <= (d ?: 0) -> "Systolic (top number) should be higher than diastolic"
            g == null || g !in 20.0..700.0 -> "Glucose should be between 20 and 700 mg/dL"
            w == null || w !in 25.0..250.0 -> "Weight should be between 25 and 250 kg"
            else -> null
        }
        if (formError != null || saving) return
        saving = true
        viewModelScope.launch {
            repo.recordMetrics(MetricsRequest(h!!, s!!, d!!, g!!, w!!))
                .onSuccess {
                    history = listOf(it) + history
                    onSaved()
                }
                .onFailure { formError = it.message }
            saving = false
        }
    }

    fun clearFormError() {
        formError = null
    }
}

// ------------------------------------------------------------------ emergency contacts

class ContactsViewModel(private val repo: PreCareRepository) : ViewModel() {
    var contacts by mutableStateOf<List<EmergencyContactDto>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var formError by mutableStateOf<String?>(null)
        private set

    init {
        load()
    }

    fun load() {
        loading = true
        error = null
        viewModelScope.launch {
            repo.contacts().onSuccess { contacts = it }.onFailure { error = it.message }
            loading = false
        }
    }

    fun add(name: String, relationship: String, phone: String, primary: Boolean, onSaved: () -> Unit) {
        formError = when {
            name.isBlank() -> "Enter a name"
            phone.count { it.isDigit() } < 3 -> "Enter a valid phone number"
            else -> null
        }
        if (formError != null || saving) return
        saving = true
        viewModelScope.launch {
            repo.addContact(name, phone, relationship.ifBlank { null }, primary || contacts.isEmpty())
                .onSuccess {
                    onSaved()
                    repo.contacts().onSuccess { contacts = it }
                }
                .onFailure { formError = it.message }
            saving = false
        }
    }

    fun delete(contact: EmergencyContactDto) {
        val id = contact.id ?: return
        viewModelScope.launch {
            repo.deleteContact(id)
                .onSuccess { contacts = contacts.filterNot { it.id == id } }
                .onFailure { error = it.message }
        }
    }

    fun clearFormError() {
        formError = null
    }
}

// ------------------------------------------------------------------ emergency

class EmergencyViewModel(
    private val repo: PreCareRepository,
    private val location: LocationProvider
) : ViewModel() {
    var active by mutableStateOf<EmergencyDto?>(null)
        private set
    var contacts by mutableStateOf<List<EmergencyContactDto>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set
    var working by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    val primaryContact: EmergencyContactDto?
        get() = contacts.firstOrNull { it.isPrimary == true } ?: contacts.firstOrNull()

    init {
        load()
    }

    fun load() {
        loading = true
        error = null
        viewModelScope.launch {
            val sos = async { repo.activeEmergency() }
            val people = async { repo.contacts() }
            sos.await().onSuccess { active = it }.onFailure { error = it.message }
            people.await().onSuccess { contacts = it }
            loading = false
        }
    }

    /** Raises an emergency: alerts the care team and emergency contacts, dispatches help. */
    fun trigger() {
        if (working) return
        working = true
        error = null
        viewModelScope.launch {
            val here = location.lastKnown()
            repo.triggerEmergency(here?.latitude, here?.longitude)
                .onSuccess { active = it }
                .onFailure { error = it.message }
            working = false
        }
    }

    fun resolve() {
        val id = active?.id ?: return
        if (working) return
        working = true
        viewModelScope.launch {
            repo.resolveEmergency(id).onSuccess { active = null }.onFailure { error = it.message }
            working = false
        }
    }
}

// ------------------------------------------------------------------ profile & settings

class ProfileViewModel(
    private val repo: PreCareRepository,
    private val prefs: AppPreferences
) : ViewModel() {
    var user by mutableStateOf<UserDto?>(null)
        private set
    var loading by mutableStateOf(true)
        private set
    var saving by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var formError by mutableStateOf<String?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    var reportReminders by mutableStateOf(prefs.reportReminders)
        private set
    var pushNotifications by mutableStateOf(prefs.pushNotifications)
        private set

    init {
        load()
    }

    fun load() {
        loading = true
        error = null
        viewModelScope.launch {
            repo.me().onSuccess { user = it }.onFailure { error = it.message }
            loading = false
        }
    }

    fun updateReportReminders(on: Boolean) {
        reportReminders = on
        prefs.reportReminders = on
    }

    fun updatePushNotifications(on: Boolean) {
        pushNotifications = on
        prefs.pushNotifications = on
    }

    fun save(fullName: String, mobile: String, onSaved: () -> Unit) {
        formError = if (fullName.isBlank()) "Name can't be empty" else null
        if (formError != null || saving) return
        saving = true
        viewModelScope.launch {
            repo.updateProfile(fullName, mobile)
                .onSuccess {
                    user = it
                    onSaved()
                }
                .onFailure { formError = it.message }
            saving = false
        }
    }

    fun changePassword(current: String, new: String, confirm: String, onDone: () -> Unit) {
        formError = when {
            current.isEmpty() -> "Enter your current password"
            new.length < 8 -> "New password must be at least 8 characters"
            new != confirm -> "Passwords don't match"
            else -> null
        }
        if (formError != null || saving) return
        saving = true
        viewModelScope.launch {
            repo.changePassword(current, new)
                .onSuccess {
                    message = "Password changed"
                    onDone()
                }
                .onFailure { formError = it.message }
            saving = false
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            onDone()
        }
    }

    fun clearFormError() {
        formError = null
    }

    fun consumeMessage() {
        message = null
    }
}
