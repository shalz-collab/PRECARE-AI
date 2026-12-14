package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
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
import com.example.precarepregrancyai.ui.theme.TextPrimary
import com.example.precarepregrancyai.ui.theme.TextSecondary
import com.example.precarepregrancyai.ui.viewmodel.LoginViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun LoginScreen(
    onSignInSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit = {},
    onNavigateToForgotPassword: () -> Unit = {},
    vm: LoginViewModel = viewModel(factory = appViewModelFactory { LoginViewModel(it.repository) })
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

                Spacer(modifier = Modifier.height(40.dp))

                Text(
                    text = "Welcome back",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                PreCareTextField(
                    value = vm.email,
                    onValueChange = { vm.email = it },
                    placeholder = "Email address",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    enabled = !vm.loading
                )

                Spacer(modifier = Modifier.height(16.dp))

                PreCareTextField(
                    value = vm.password,
                    onValueChange = { vm.password = it },
                    placeholder = "Password",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true,
                    enabled = !vm.loading
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = "Forgot password?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PreCarePink,
                        modifier = Modifier.clickable { onNavigateToForgotPassword() }
                    )
                }

                vm.error?.let {
                    Spacer(modifier = Modifier.height(16.dp))
                    ErrorBanner(it)
                }

                Spacer(modifier = Modifier.height(24.dp))

                PrimaryButton(
                    text = "Sign in",
                    loading = vm.loading,
                    onClick = { vm.submit(onSignInSuccess) }
                )

                val context = LocalContext.current
                GoogleSignInSection(enabled = !vm.loading) {
                    vm.continueWithGoogle(context, onSignInSuccess)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextSecondary)) { append("Don't have an account? ") }
                    withStyle(SpanStyle(color = PreCarePink, fontWeight = FontWeight.Bold)) { append("Sign up") }
                },
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .clickable { onNavigateToSignUp() }
            )
        }
    }
}

@Composable
internal fun BrandHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = PreCarePink,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "PreCare", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
    Text(
        text = "AI Healthcare Platform",
        fontSize = 12.sp,
        color = TextSecondary,
        modifier = Modifier.padding(top = 2.dp)
    )
}
