package com.example.precarepregrancyai.ui.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.precarepregrancyai.data.PreCareRepository
import kotlinx.coroutines.launch

private const val MIN_PASSWORD = 8

private fun validEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

class LoginViewModel(private val repo: PreCareRepository) : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun submit(onSuccess: () -> Unit) {
        error = when {
            !validEmail(email) -> "Enter a valid email address"
            password.isEmpty() -> "Enter your password"
            else -> null
        }
        if (error != null || loading) return
        loading = true
        viewModelScope.launch {
            repo.login(email, password)
                .onSuccess { onSuccess() }
                .onFailure { error = it.message }
            loading = false
        }
    }
}

class SignUpViewModel(private val repo: PreCareRepository) : ViewModel() {
    var fullName by mutableStateOf("")
    var email by mutableStateOf("")
    var phone by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun submit(onSuccess: () -> Unit) {
        error = when {
            fullName.isBlank() -> "Enter your full name"
            !validEmail(email) -> "Enter a valid email address"
            phone.isNotBlank() && phone.count { it.isDigit() } < 7 -> "Enter a valid phone number"
            password.length < MIN_PASSWORD -> "Password must be at least $MIN_PASSWORD characters"
            password != confirmPassword -> "Passwords don't match"
            else -> null
        }
        if (error != null || loading) return
        loading = true
        viewModelScope.launch {
            repo.signup(fullName, email, password, phone)
                .onSuccess { onSuccess() }
                .onFailure { error = it.message }
            loading = false
        }
    }
}

/** Two steps: request a reset code by email, then set a new password with that code. */
class ForgotPasswordViewModel(private val repo: PreCareRepository) : ViewModel() {
    enum class Step { REQUEST, RESET, DONE }

    var step by mutableStateOf(Step.REQUEST)
        private set
    var email by mutableStateOf("")
    var code by mutableStateOf("")
    var newPassword by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun requestCode() {
        error = if (!validEmail(email)) "Enter a valid email address" else null
        if (error != null || loading) return
        loading = true
        viewModelScope.launch {
            repo.forgotPassword(email)
                .onSuccess { step = Step.RESET }
                .onFailure { error = it.message }
            loading = false
        }
    }

    fun reset() {
        error = when {
            code.isBlank() -> "Enter the code from the email"
            newPassword.length < MIN_PASSWORD -> "Password must be at least $MIN_PASSWORD characters"
            newPassword != confirmPassword -> "Passwords don't match"
            else -> null
        }
        if (error != null || loading) return
        loading = true
        viewModelScope.launch {
            repo.resetPassword(code, newPassword)
                .onSuccess { step = Step.DONE }
                .onFailure { error = it.message }
            loading = false
        }
    }

    fun backToRequest() {
        step = Step.REQUEST
        error = null
    }
}
