package com.example.precarepregrancyai.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.data.PreCareRepository
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.PrimaryButton
import com.example.precarepregrancyai.ui.components.StatusPill
import com.example.precarepregrancyai.ui.components.formatDateTime
import com.example.precarepregrancyai.ui.components.riskStyle
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.HomeViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

private val UPLOAD_TYPES = arrayOf(
    "application/pdf", "image/*", "text/plain", PreCareRepository.DOCX_MIME
)

@Composable
fun HomeScreen(
    onNavigateToProfile: () -> Unit,
    onReportAnalyzed: (reportId: String) -> Unit,
    onOpenReport: (reportId: String) -> Unit,
    onOpenAppointment: (appointmentId: String) -> Unit,
    onNavigateToHealthTracking: () -> Unit = {},
    onNavigateToChat: () -> Unit = {},
    onNavigateToEmergency: () -> Unit = {},
    onBookDoctor: () -> Unit = {},
    vm: HomeViewModel = viewModel(factory = appViewModelFactory { HomeViewModel(it.repository, it.location) })
) {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) vm.selectFile(uri, displayName(context, uri))
    }

    // Refresh when coming back from other screens (new appointment, resolved SOS, ...).
    // (Skips the first resume: the view model has just loaded.)
    var resumedBefore by remember { mutableStateOf(false) }
    LifecycleResumeEffect(Unit) {
        if (resumedBefore) vm.refresh() else resumedBefore = true
        onPauseOrDispose { }
    }

    Scaffold(containerColor = Color.White) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Top bar: brand, SOS, profile
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "PreCare", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onNavigateToEmergency) {
                        Icon(Icons.Default.Sos, contentDescription = "Emergency SOS", tint = StatusRed, modifier = Modifier.size(30.dp))
                    }
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = Color.Gray, modifier = Modifier.size(32.dp))
                    }
                }
            }

            Text(
                text = vm.user?.let { "Hi ${it.firstName} 👋" } ?: "Hi there 👋",
                fontSize = 15.sp,
                color = TextSecondary
            )

            vm.error?.let {
                Spacer(modifier = Modifier.height(12.dp))
                ErrorBanner(it, onRetry = vm::refresh)
            }

            vm.activeEmergency?.let { sos ->
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToEmergency() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusRedLight)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = StatusRed)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Emergency in progress", fontWeight = FontWeight.Bold, color = StatusRed)
                            Text(
                                "Ambulance ${sos.ambulanceStatus?.lowercase() ?: "notified"}" +
                                    (sos.etaMinutes?.let { " • ETA $it min" } ?: ""),
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = StatusRed)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(text = "AI Health Analysis", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Upload your pregnancy medical report for instant AI risk analysis and next steps.",
                fontSize = 14.sp,
                color = TextSecondary,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Upload box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, if (vm.selectedFile != null) PreCarePink else BorderLight, RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .clickable(enabled = !vm.uploading) { picker.launch(UPLOAD_TYPES) }
                    .padding(vertical = 32.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, PreCarePink.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .background(PreCarePinkLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = vm.selectedFileName ?: "Tap to choose a report",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (vm.selectedFile != null) PreCarePink else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (vm.selectedFile != null) "Ready for analysis • tap to change" else "PDF, JPG, PNG, DOCX or TXT • Max 20 MB",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            vm.uploadError?.let {
                Spacer(modifier = Modifier.height(12.dp))
                ErrorBanner(it)
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryButton(
                text = "Start Analysis",
                loading = vm.uploading,
                enabled = vm.selectedFile != null,
                onClick = { vm.upload(onReportAnalyzed) }
            )
            if (vm.uploading) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Reading your report and checking for risks… this can take up to a minute.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Feature cards
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FeatureCard(Icons.Default.Favorite, "Health Tracking", "Log & monitor vitals", "View", onNavigateToHealthTracking, Modifier.weight(1f))
                FeatureCard(Icons.Default.ChatBubble, "Ask Maya", "24/7 AI assistant", "Chat", onNavigateToChat, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                FeatureCard(Icons.Default.CalendarMonth, "Book Doctor", "Nearest maternity care", "Book", onBookDoctor, Modifier.weight(1f))
                FeatureCard(Icons.Default.Sos, "Emergency", "SOS & ambulance", "Open", onNavigateToEmergency, Modifier.weight(1f))
            }

            vm.nextAppointment?.let { appt ->
                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle("Upcoming appointment")
                ListRow(
                    icon = Icons.Default.CalendarMonth,
                    title = appt.doctorName ?: "Doctor",
                    subtitle = listOfNotNull(appt.hospitalName, formatDateTime(appt.appointmentTime).ifBlank { null })
                        .joinToString(" • "),
                    trailing = { StatusPill(appointmentStatusStyle(appt.status)) },
                    onClick = { appt.id?.let(onOpenAppointment) }
                )
            }

            if (vm.reports.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle("Recent reports")
                vm.reports.take(5).forEach { r ->
                    ListRow(
                        icon = Icons.Default.Description,
                        title = r.filename ?: "Report",
                        subtitle = formatDateTime(r.createdAt),
                        trailing = { StatusPill(riskStyle(r.riskLevel)) },
                        onClick = { r.id?.let(onOpenReport) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0288D1))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = action, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PreCarePink)
        }
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
internal fun ListRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, fontSize = 12.sp, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

internal fun appointmentStatusStyle(status: String?) = when (status) {
    "CONFIRMED" -> com.example.precarepregrancyai.ui.components.StatusStyle("Confirmed", StatusGreen, StatusGreenLight)
    "BOOKED", "SCHEDULED" -> com.example.precarepregrancyai.ui.components.StatusStyle("Booked", StatusGreen, StatusGreenLight)
    "PENDING_CONFIRMATION" -> com.example.precarepregrancyai.ui.components.StatusStyle("Pending", StatusOrange, StatusOrangeLight)
    "CANCELLED" -> com.example.precarepregrancyai.ui.components.StatusStyle("Cancelled", TextSecondary, BorderLight)
    else -> com.example.precarepregrancyai.ui.components.StatusStyle(status ?: "—", TextSecondary, BorderLight)
}

private fun displayName(context: android.content.Context, uri: Uri): String? =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    }
