package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.network.AppointmentDto
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.LoadingBox
import com.example.precarepregrancyai.ui.components.formatLocalDate
import com.example.precarepregrancyai.ui.components.PrimaryButton
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.AppointmentViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun AppointmentConfirmedScreen(
    appointmentId: String,
    onGoToDashboard: () -> Unit,
    vm: AppointmentViewModel = viewModel(
        key = "appointment-$appointmentId",
        factory = appViewModelFactory { AppointmentViewModel(it.repository, appointmentId) }
    )
) {
    var confirmCancel by remember { mutableStateOf(false) }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text("Cancel appointment?", fontWeight = FontWeight.Bold) },
            text = { Text("The hospital slot will be released.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmCancel = false
                    vm.cancel()
                }) { Text("Cancel appointment", color = StatusRed) }
            },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text("Keep", color = TextSecondary) } }
        )
    }

    Scaffold(containerColor = Color.White) { innerPadding ->
        val appt = vm.appointment
        if (vm.loading && appt == null) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (appt == null) {
                ErrorBanner(vm.error ?: "Appointment not found", onRetry = vm::load)
                Spacer(modifier = Modifier.height(24.dp))
                PrimaryButton(text = "Go to Dashboard", onClick = onGoToDashboard)
                return@Column
            }

            val (icon, color, title) = when (appt.status) {
                "CONFIRMED" -> Triple(Icons.Default.Check, StatusGreen, "Appointment Confirmed")
                "BOOKED", "SCHEDULED" -> Triple(Icons.Default.Check, StatusGreen, "Appointment Booked")
                "CANCELLED" -> Triple(Icons.Default.Close, TextSecondary, "Appointment Cancelled")
                else -> Triple(Icons.Default.Schedule, StatusOrange, "Awaiting Your Confirmation")
            }

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(20.dp))

            AppointmentDetails(appt)

            vm.error?.let {
                Spacer(modifier = Modifier.height(16.dp))
                ErrorBanner(it)
            }

            Spacer(modifier = Modifier.height(28.dp))

            if (appt.status == "PENDING_CONFIRMATION") {
                PrimaryButton(text = "Confirm Appointment", loading = vm.working, onClick = vm::confirm)
                Spacer(modifier = Modifier.height(12.dp))
            }
            PrimaryButton(
                text = "Go to Dashboard",
                containerColor = if (appt.status == "PENDING_CONFIRMATION") TextSecondary else PreCarePink,
                onClick = onGoToDashboard
            )
            if (appt.status != "CANCELLED") {
                TextButton(onClick = { confirmCancel = true }, enabled = !vm.working) {
                    Text("Cancel appointment", color = StatusRed)
                }
            }
        }
    }
}

@Composable
private fun AppointmentDetails(appt: AppointmentDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            DetailRow("Doctor", appt.doctorName)
            DetailRow("Hospital", appt.hospitalName)
            DetailRow("Date", formatLocalDate(appt.date))
            DetailRow("Time", appt.time)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Row(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 4.dp)) {
        Text(label, fontSize = 13.sp, color = TextSecondary, modifier = Modifier.width(80.dp))
        Text(value, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}
