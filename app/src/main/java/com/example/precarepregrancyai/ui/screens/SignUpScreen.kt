package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.GoogleSignInSection
import com.example.precarepregrancyai.ui.components.PreCareTextField
import com.example.precarepregrancyai.ui.components.PrimaryButton
import com.example.precarepregrancyai.ui.theme.PreCarePink
import com.example.precarepregrancyai.ui.theme.TextLight
import com.example.precarepregrancyai.ui.theme.TextPrimary
import com.example.precarepregrancyai.ui.theme.TextSecondary
import com.example.precarepregrancyai.ui.viewmodel.SignUpViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    vm: SignUpViewModel = viewModel(factory = appViewModelFactory { SignUpViewModel(it.repository) })
) {
    Scaffold(containerColor = Color.White) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BrandHeader()

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Create Account",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                PreCareTextField(
                    value = vm.fullName,
                    onValueChange = { vm.fullName = it },
                    placeholder = "Full Name",
                    leadingIcon = Icons.Default.Person,
                    enabled = !vm.loading
                )
                Spacer(modifier = Modifier.height(14.dp))
                PreCareTextField(
                    value = vm.email,
                    onValueChange = { vm.email = it },
                    placeholder = "Email address",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    enabled = !vm.loading
                )
                Spacer(modifier = Modifier.height(14.dp))
                PreCareTextField(
                    value = vm.phone,
                    onValueChange = { vm.phone = it },
                    placeholder = "Mobile number (optional)",
                    leadingIcon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone,
                    enabled = !vm.loading
                )
                Spacer(modifier = Modifier.height(14.dp))
                PreCareTextField(
                    value = vm.password,
                    onValueChange = { vm.password = it },
                    placeholder = "Password (min. 8 characters)",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true,
                    enabled = !vm.loading
                )
                Spacer(modifier = Modifier.height(14.dp))
                PreCareTextField(
                    value = vm.confirmPassword,
                    onValueChange = { vm.confirmPassword = it },
                    placeholder = "Confirm Password",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true,
                    isError = vm.confirmPassword.isNotEmpty() && vm.confirmPassword != vm.password,
                    enabled = !vm.loading
                )

                vm.error?.let {
                    Spacer(modifier = Modifier.height(16.dp))
                    ErrorBanner(it)
                }

                Spacer(modifier = Modifier.height(20.dp))

                PrimaryButton(text = "Sign up", loading = vm.loading, onClick = { vm.submit(onSignUpSuccess) })

                val context = LocalContext.current
                GoogleSignInSection(enabled = !vm.loading) {
                    vm.continueWithGoogle(context, onSignUpSuccess)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "PreCare gives guidance, not a diagnosis. Always follow your doctor's advice.",
                    fontSize = 11.sp,
                    color = TextLight
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextSecondary)) { append("Already have an account? ") }
                    withStyle(SpanStyle(color = PreCarePink, fontWeight = FontWeight.Bold)) { append("Sign in") }
                },
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .clickable { onNavigateToLogin() }
            )
        }
    }
}
