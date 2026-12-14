package com.example.precarepregrancyai.ui.viewmodel

import android.content.Context
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.precarepregrancyai.data.GoogleSignIn
import com.example.precarepregrancyai.data.PreCareRepository
import kotlinx.coroutines.launch

private const val MIN_PASSWORD = 8

private fun validEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

/**
 * Google account picker, then a PreCare session for that account (created on first use).
 * Returns null on success or when the user closed the picker, otherwise an error to show.
 */
private suspend fun googleSession(repo: PreCareRepository, activityContext: Context, onSuccess: () -> Unit): String? =
    when (val outcome = GoogleSignIn.requestIdToken(activityContext)) {
        is GoogleSignIn.Outcome.Token -> repo.googleSignIn(outcome.idToken).fold(
            onSuccess = { onSuccess(); null },
            onFailure = { it.message }
        )
        GoogleSignIn.Outcome.Cancelled -> null
        is GoogleSignIn.Outcome.Failed -> outcome.message
    }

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

    fun continueWithGoogle(activityContext: Context, onSuccess: () -> Unit) {
        if (loading) return
        error = null
        loading = true
        viewModelScope.launch {
            error = googleSession(repo, activityContext, onSuccess)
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

    fun continueWithGoogle(activityContext: Context, onSuccess: () -> Unit) {
        if (loading) return
        error = null
        loading = true
        viewModelScope.launch {
            error = googleSession(repo, activityContext, onSuccess)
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
        private set

    /** Keeps digits only, at most 6 (pasting "123 456" from the e-mail works too). */
    fun updateCode(input: String) {
        code = input.filter { it.isDigit() }.take(CODE_LENGTH)
    }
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
            code.length != CODE_LENGTH -> "Enter the 6-digit code from the email"
            newPassword.length < MIN_PASSWORD -> "Password must be at least $MIN_PASSWORD characters"
            newPassword != confirmPassword -> "Passwords don't match"
            else -> null
        }
        if (error != null || loading) return
        loading = true
        viewModelScope.launch {
            repo.resetPassword(email, code, newPassword)
                .onSuccess { step = Step.DONE }
                .onFailure { error = it.message }
            loading = false
        }
    }

    fun backToRequest() {
        step = Step.REQUEST
        code = ""
        error = null
    }

    private companion object {
        const val CODE_LENGTH = 6
    }
}
