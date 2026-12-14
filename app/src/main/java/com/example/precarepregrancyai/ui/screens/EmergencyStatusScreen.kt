package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.network.EmergencyDto
import com.example.precarepregrancyai.ui.components.AMBULANCE_NUMBER
import com.example.precarepregrancyai.ui.components.EMERGENCY_NUMBER
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.LoadingBox
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.components.PrimaryButton
import com.example.precarepregrancyai.ui.components.dial
import com.example.precarepregrancyai.ui.components.formatDateTime
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.EmergencyViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun EmergencyStatusScreen(
    onBack: () -> Unit,
    onManageContacts: () -> Unit,
    vm: EmergencyViewModel = viewModel(factory = appViewModelFactory { EmergencyViewModel(it.repository, it.location) })
) {
    val context = LocalContext.current
    var confirmSos by remember { mutableStateOf(false) }
    var confirmResolve by remember { mutableStateOf(false) }

    if (confirmSos) {
        AlertDialog(
            onDismissRequest = { confirmSos = false },
            title = { Text("Send SOS?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "PreCare will alert your care team and emergency contacts and request an ambulance " +
                        "with your current location."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmSos = false
                    vm.trigger()
                }) { Text("Send SOS", color = StatusRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirmSos = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }
    if (confirmResolve) {
        AlertDialog(
            onDismissRequest = { confirmResolve = false },
            title = { Text("Mark yourself safe?", fontWeight = FontWeight.Bold) },
            text = { Text("This closes the emergency. Only do this if you no longer need help.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmResolve = false
                    vm.resolve()
                }) { Text("I'm safe", color = StatusGreen, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirmResolve = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    Scaffold(
        topBar = { PreCareTopBar(title = "Emergency", onBack = onBack) },
        containerColor = Color.White
    ) { innerPadding ->
        if (vm.loading && vm.active == null) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            vm.error?.let {
                ErrorBanner(it, onRetry = vm::load)
                Spacer(modifier = Modifier.height(12.dp))
            }

            val active = vm.active
            if (active == null) {
                NoEmergency(working = vm.working, onSos = { confirmSos = true })
            } else {
                ActiveEmergency(active)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Calling always works, even offline: the dialer is opened with the number filled in.
            val primary = vm.primaryContact
            if (primary?.phoneNumber != null) {
                OutlinedButton(
                    onClick = { dial(context, primary.phoneNumber) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.5.dp, PreCarePink)
                ) {
                    Text("Call ${primary.label ?: "primary contact"}", color = PreCarePink, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(12.dp))
            } else {
                TextButton(onClick = onManageContacts) {
                    Text("Add an emergency contact so they can be alerted", color = PreCarePink)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
            PrimaryButton(
                text = "Call Ambulance $AMBULANCE_NUMBER",
                containerColor = StatusRed,
                onClick = { dial(context, AMBULANCE_NUMBER) }
            )
            TextButton(onClick = { dial(context, EMERGENCY_NUMBER) }) {
                Text("All emergency services: $EMERGENCY_NUMBER", color = StatusRed)
            }

            if (active != null) {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = { confirmResolve = true }, enabled = !vm.working) {
                    Text("I'm safe now — close emergency", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun NoEmergency(working: Boolean, onSos: () -> Unit) {
    Spacer(modifier = Modifier.height(24.dp))
    Text("Need help now?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        "Tap SOS to alert your care team and emergency contacts and request an ambulance.",
        fontSize = 14.sp,
        color = TextSecondary,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(32.dp))
    Button(
        onClick = onSos,
        enabled = !working,
        modifier = Modifier.size(160.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = StatusRed, contentColor = Color.White)
    ) {
        if (working) {
            CircularProgressIndicator(color = Color.White)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Sos, contentDescription = null, modifier = Modifier.size(56.dp))
                Text("SOS", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ActiveEmergency(e: EmergencyDto) {
    Spacer(modifier = Modifier.height(12.dp))
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(StatusRedLight),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(e.etaMinutes?.let { "$it min" } ?: "—", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = StatusRed)
            Text("ETA", fontSize = 12.sp, color = StatusRed)
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    Text("Help is on the way", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    Text("Raised ${formatDateTime(e.triggeredAt)}", fontSize = 12.sp, color = TextSecondary)
    Spacer(modifier = Modifier.height(20.dp))

    StatusRow(Icons.Default.LocalHospital, "Ambulance", e.ambulanceStatus?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Requested", true)
    StatusRow(Icons.Default.Timer, "Estimated arrival", e.etaMinutes?.let { "$it minutes" } ?: "Pending", true)
    StatusRow(Icons.Default.CheckCircle, "Care team", if (e.doctorAlerted == true) "Alerted" else "Pending", e.doctorAlerted == true)
    StatusRow(Icons.Default.People, "Emergency contacts", if (e.familyAlerted == true) "Notified" else "None on file", e.familyAlerted == true)
}

@Composable
private fun StatusRow(icon: ImageVector, title: String, value: String, ok: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (ok) StatusGreen else StatusOrange)
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontSize = 14.sp, color = TextPrimary, modifier = Modifier.weight(1f))
            Text(value, fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
        }
    }
}
