package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.network.HealthMetricDto
import com.example.precarepregrancyai.ui.components.EmptyState
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.LoadingBox
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.components.StatusPill
import com.example.precarepregrancyai.ui.components.formatDateTime
import com.example.precarepregrancyai.ui.components.formatShortDate
import com.example.precarepregrancyai.ui.components.metricStatusStyle
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.HealthViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory
import java.util.Locale

@Composable
fun HealthTrackingScreen(
    onBack: () -> Unit,
    onNavigateToAnalysis: () -> Unit,
    vm: HealthViewModel = viewModel(factory = appViewModelFactory { HealthViewModel(it.repository) })
) {
    var showForm by remember { mutableStateOf(false) }
    if (showForm) {
        AddReadingDialog(vm, onDismiss = {
            vm.clearFormError()
            showForm = false
        })
    }

    Scaffold(
        topBar = { PreCareTopBar(title = "Health Tracking", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showForm = true },
                containerColor = PreCarePink,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Reading", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        when {
            vm.loading && vm.history.isEmpty() -> LoadingBox(Modifier.padding(innerPadding))
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                vm.error?.let {
                    ErrorBanner(it, onRetry = vm::load)
                    Spacer(modifier = Modifier.height(12.dp))
                }
                val latest = vm.latest
                if (latest == null) {
                    EmptyState(
                        "No readings yet",
                        "Add your hemoglobin, blood pressure, glucose and weight to start tracking trends. " +
                            "You can also upload a report from the home screen."
                    )
                    TextButton(onClick = onNavigateToAnalysis, modifier = Modifier.fillMaxWidth()) {
                        Text("Upload a report instead", color = PreCarePink)
                    }
                } else {
                    Text("Latest • ${formatDateTime(latest.capturedAt)}", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    LatestGrid(latest)

                    Spacer(modifier = Modifier.height(24.dp))
                    SectionTitle("Trend history")
                    TrendCard("Hemoglobin", "Normal: 11–15 g/dL", vm.history) { m ->
                        m.hemoglobin?.let { String.format(Locale.ROOT, "%.1f g/dL", it) } to m.hemoglobinStatus
                    }
                    TrendCard("Blood Pressure", "Normal: below 140/90 mmHg", vm.history) { m ->
                        (if (m.systolicBp != null && m.diastolicBp != null) "${m.systolicBp}/${m.diastolicBp} mmHg" else null) to
                            m.bloodPressureStatus
                    }
                    TrendCard("Blood Glucose", "Normal: 70–139 mg/dL", vm.history) { m ->
                        m.bloodGlucose?.let { String.format(Locale.ROOT, "%.0f mg/dL", it) } to m.bloodGlucoseStatus
                    }
                    TrendCard("Weight", "Track steady gain with your doctor", vm.history) { m ->
                        m.weightKg?.let { String.format(Locale.ROOT, "%.1f kg", it) } to m.weightKgStatus
                    }
                }
                Spacer(modifier = Modifier.height(80.dp)) // room for the FAB
            }
        }
    }
}

@Composable
private fun LatestGrid(latest: HealthMetricDto) {
    val cards = latest.cards.orEmpty()
    cards.chunked(2).forEach { row ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { c ->
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(c.title ?: "", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                            StatusPill(metricStatusStyle(c.status))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(c.value ?: "—", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
            }
            if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun TrendCard(
    title: String,
    hint: String,
    history: List<HealthMetricDto>,
    pick: (HealthMetricDto) -> Pair<String?, String?>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(hint, fontSize = 11.sp, color = TextLight)
            Spacer(modifier = Modifier.height(8.dp))
            history.take(5).forEach { m ->
                val (value, status) = pick(m)
                if (value != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formatShortDate(m.capturedAt), fontSize = 12.sp, color = TextSecondary, modifier = Modifier.width(60.dp))
                        Text(value, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                        StatusPill(metricStatusStyle(status))
                    }
                }
            }
        }
    }
}

@Composable
private fun AddReadingDialog(vm: HealthViewModel, onDismiss: () -> Unit) {
    val latest = vm.latest
    var hb by remember { mutableStateOf(latest?.hemoglobin?.toString() ?: "") }
    var sys by remember { mutableStateOf(latest?.systolicBp?.toString() ?: "") }
    var dia by remember { mutableStateOf(latest?.diastolicBp?.toString() ?: "") }
    var glucose by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf(latest?.weightKg?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Reading", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                NumberField("Hemoglobin (g/dL)", hb) { hb = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberField("Systolic", sys, Modifier.weight(1f), decimal = false) { sys = it }
                    NumberField("Diastolic", dia, Modifier.weight(1f), decimal = false) { dia = it }
                }
                NumberField("Blood glucose (mg/dL)", glucose) { glucose = it }
                NumberField("Weight (kg)", weight) { weight = it }
                vm.formError?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(it, color = StatusRed, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !vm.saving,
                onClick = { vm.record(hb, sys, dia, glucose, weight, onSaved = onDismiss) }
            ) { Text(if (vm.saving) "Saving…" else "Save", color = PreCarePink, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    decimal: Boolean = true,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter { it.isDigit() || (decimal && it == '.') }.take(6)) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PreCarePink, focusedLabelColor = PreCarePink)
    )
}
