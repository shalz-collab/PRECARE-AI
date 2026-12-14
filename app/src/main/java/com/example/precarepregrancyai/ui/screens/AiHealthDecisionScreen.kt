package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.network.ReportDto
import com.example.precarepregrancyai.ui.components.AMBULANCE_NUMBER
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.LoadingBox
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.components.PrimaryButton
import com.example.precarepregrancyai.ui.components.dial
import com.example.precarepregrancyai.ui.components.formatDateTime
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.ReportViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun AiHealthDecisionScreen(
    reportId: String,
    onBack: () -> Unit,
    onBookDoctor: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenAppointment: (appointmentId: String) -> Unit,
    onDone: () -> Unit,
    // Same key as the analysis screen, so the report isn't fetched twice.
    vm: ReportViewModel = viewModel(key = "report-$reportId", factory = appViewModelFactory { ReportViewModel(it.repository, reportId) })
) {
    // Coming back from booking another doctor changes the decision: refresh, but skip the first resume
    // (the report was just loaded).
    var resumedBefore by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        if (resumedBefore) vm.load() else resumedBefore = true
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = { PreCareTopBar(title = "AI Health Decision", onBack = onBack) },
        containerColor = Color.White
    ) { innerPadding ->
        val report = vm.report
        when {
            vm.loading && report == null -> LoadingBox(Modifier.padding(innerPadding))
            report == null -> Box(Modifier.padding(innerPadding).padding(20.dp)) {
                ErrorBanner(vm.error ?: "Report not available", onRetry = vm::load)
            }
            else -> DecisionContent(
                report = report,
                vm = vm,
                modifier = Modifier.padding(innerPadding),
                onBookDoctor = onBookDoctor,
                onOpenEmergency = onOpenEmergency,
                onOpenAppointment = onOpenAppointment,
                onDone = onDone
            )
        }
    }
}

@Composable
private fun DecisionContent(
    report: ReportDto,
    vm: ReportViewModel,
    modifier: Modifier,
    onBookDoctor: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenAppointment: (String) -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val actions = report.autoActions
    val level = report.riskLevel?.uppercase()
    val decided = report.confirmationStatus == "CONFIRMED" || report.confirmationStatus == "DENIED"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        val (bg, color, title, body) = when (level) {
            "DANGER" -> Quad(
                StatusRedLight, StatusRed, "Critical Health Alert",
                "Your report shows serious warning signs. PreCare has started the emergency protocol: " +
                    "your care team and emergency contacts are being alerted and a hospital visit has been booked."
            )
            "WARNING" -> Quad(
                StatusOrangeLight, StatusOrange, "Health Warning",
                "Some values need a doctor's attention soon. We've scheduled a visit at the nearest maternity " +
                    "hospital. Please confirm it or choose another time."
            )
            else -> Quad(
                StatusGreenLight, StatusGreen, "You're Safe",
                "Everything looks within normal limits. Would you like to book a routine check-up?"
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = bg)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = color)
                Spacer(modifier = Modifier.height(8.dp))
                Text(body, fontSize = 14.sp, color = TextSecondary, lineHeight = 20.sp)
            }
        }

        // What the agent did
        if (actions?.emergencyId != null) {
            Spacer(modifier = Modifier.height(16.dp))
            ActionCard(
                icon = { Icon(Icons.Default.LocalHospital, contentDescription = null, tint = StatusRed) },
                title = "Emergency alert raised",
                lines = listOfNotNull(
                    actions.ambulance?.let { "Ambulance: ${it.lowercase()}" },
                    actions.etaMinutes?.let { "Estimated arrival: $it min" },
                    if (actions.familyAlerted == true) "Emergency contacts notified" else "No emergency contacts on file",
                    if (actions.doctorAlerted == true) "Doctor alerted" else null
                )
            )
        }
        if (actions?.appointmentId != null) {
            Spacer(modifier = Modifier.height(12.dp))
            ActionCard(
                icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PreCarePink) },
                title = when {
                    level == "DANGER" -> "Hospital visit booked"
                    report.confirmationStatus == "CONFIRMED" -> "Visit confirmed"
                    report.confirmationStatus == "DENIED" -> "Scheduled visit declined"
                    else -> "Visit scheduled"
                },
                lines = listOfNotNull(
                    actions.doctor,
                    actions.hospital,
                    actions.appointmentTime?.let { formatDateTime(it).ifBlank { null } }
                )
            )
        }

        vm.error?.let {
            Spacer(modifier = Modifier.height(12.dp))
            ErrorBanner(it)
        }
        vm.actionMessage?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(it, color = StatusGreen, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (level) {
            "DANGER" -> {
                PrimaryButton(text = "View Emergency Status", containerColor = StatusRed, onClick = onOpenEmergency)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedAction("Call Ambulance ($AMBULANCE_NUMBER)") { dial(context, AMBULANCE_NUMBER) }
                actions?.appointmentId?.let { id ->
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedAction("View Appointment Details") { onOpenAppointment(id) }
                }
            }

            "WARNING" -> {
                val appointmentId = actions?.appointmentId
                if (!decided && report.requiresConfirmation == true) {
                    PrimaryButton(
                        text = "Confirm Appointment",
                        loading = vm.acting,
                        onClick = { vm.respond(true) { appointmentId?.let(onOpenAppointment) } }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedAction("Choose Another Doctor or Time", onClick = onBookDoctor)
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = { vm.respond(false, onDone) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Decline", color = TextSecondary)
                    }
                } else {
                    DecisionNote(report.confirmationStatus)
                    if (appointmentId != null && report.confirmationStatus == "CONFIRMED") {
                        PrimaryButton(text = "View Appointment", onClick = { onOpenAppointment(appointmentId) })
                    } else {
                        PrimaryButton(text = "Book Doctor", onClick = onBookDoctor)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedAction("Emergency Call", color = StatusRed, onClick = onOpenEmergency)
            }

            else -> {
                PrimaryButton(text = "Book Doctor", onClick = {
                    if (!decided) vm.respond(true)
                    onBookDoctor()
                })
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedAction("Maybe Later") {
                    if (decided) onDone() else vm.respond(false, onDone)
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ActionCard(icon: @Composable () -> Unit, title: String, lines: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            icon()
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                lines.forEach { Text(it, fontSize = 13.sp, color = TextSecondary) }
            }
        }
    }
}

@Composable
private fun DecisionNote(status: String?) {
    val text = when (status) {
        "CONFIRMED" -> "You confirmed this visit."
        "DENIED" -> "You declined the scheduled visit."
        else -> return
    }
    Text(text, fontSize = 13.sp, color = TextSecondary)
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun OutlinedAction(text: String, color: Color = PreCarePink, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.5.dp, color),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color)
    ) {
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

private data class Quad(val bg: Color, val color: Color, val title: String, val body: String)
