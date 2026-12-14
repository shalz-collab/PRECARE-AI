package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.PreCareTextField
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.components.PrimaryButton
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.ForgotPasswordViewModel
import com.example.precarepregrancyai.ui.viewmodel.ForgotPasswordViewModel.Step
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onResetSuccess: () -> Unit,
    vm: ForgotPasswordViewModel = viewModel(factory = appViewModelFactory { ForgotPasswordViewModel(it.repository) })
) {
    Scaffold(
        topBar = { PreCareTopBar(title = "Forgot Password", onBack = onBack) },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(PreCarePinkLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.LockReset, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))

            when (vm.step) {
                Step.REQUEST -> {
                    Heading(
                        "Reset your password",
                        "Enter your registered email address and we'll email you a reset code."
                    )
                    PreCareTextField(
                        value = vm.email,
                        onValueChange = { vm.email = it },
                        placeholder = "Email address",
                        leadingIcon = Icons.Default.Email,
                        keyboardType = KeyboardType.Email,
                        enabled = !vm.loading
                    )
                    vm.error?.let { Spacer(Modifier.height(16.dp)); ErrorBanner(it) }
                    Spacer(modifier = Modifier.height(24.dp))
                    PrimaryButton(text = "Send Reset Code", loading = vm.loading, onClick = vm::requestCode)
                }

                Step.RESET -> {
                    Heading(
                        "Check your email",
                        "If ${vm.email.trim()} has a PreCare account, we've sent it a reset code. " +
                            "Enter it below with your new password."
                    )
                    PreCareTextField(
                        value = vm.code,
                        onValueChange = vm::updateCode,
                        placeholder = "6-digit reset code",
                        leadingIcon = Icons.Default.Key,
                        keyboardType = KeyboardType.NumberPassword,
                        enabled = !vm.loading
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PreCareTextField(
                        value = vm.newPassword,
                        onValueChange = { vm.newPassword = it },
                        placeholder = "New password (min. 8 characters)",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        enabled = !vm.loading
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PreCareTextField(
                        value = vm.confirmPassword,
                        onValueChange = { vm.confirmPassword = it },
                        placeholder = "Confirm new password",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        enabled = !vm.loading
                    )
                    vm.error?.let { Spacer(Modifier.height(16.dp)); ErrorBanner(it) }
                    Spacer(modifier = Modifier.height(24.dp))
                    PrimaryButton(text = "Set New Password", loading = vm.loading, onClick = vm::reset)
                    TextButton(onClick = vm::backToRequest) {
                        Text("Use a different email", color = TextSecondary)
                    }
                }

                Step.DONE -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = StatusGreenLight)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Password updated", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = StatusGreen)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "You can now sign in with your new password.",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    PrimaryButton(text = "Back to Sign in", onClick = onResetSuccess)
                }
            }

            if (vm.step != Step.DONE) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Back to Sign in",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PreCarePink,
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .clickable { onBack() }
                )
            }
        }
    }
}

@Composable
private fun Heading(title: String, body: String) {
    Text(text = title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = body, fontSize = 14.sp, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 20.sp)
    Spacer(modifier = Modifier.height(32.dp))
}
