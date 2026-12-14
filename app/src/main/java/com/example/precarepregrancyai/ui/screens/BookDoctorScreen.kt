package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.network.HospitalDto
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.LoadingBox
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.components.PrimaryButton
import com.example.precarepregrancyai.ui.components.dial
import com.example.precarepregrancyai.ui.components.openUrl
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.BookingViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDoctorScreen(
    onBack: () -> Unit,
    onBooked: (appointmentId: String) -> Unit,
    replacesReportId: String? = null,
    vm: BookingViewModel = viewModel(factory = appViewModelFactory {
        BookingViewModel(it.repository, it.location, replacesReportId)
    })
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val today = LocalDate.now()
        val state = rememberDatePickerState(
            initialSelectedDateMillis = vm.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val d = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
                    return !d.isBefore(today) && !d.isAfter(today.plusMonths(3))
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        vm.date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK", color = PreCarePink) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = TextSecondary) } }
        ) { DatePicker(state = state) }
    }

    Scaffold(
        topBar = { PreCareTopBar(title = "Book Doctor", onBack = onBack) },
        bottomBar = {
            if (vm.hospitals.isNotEmpty()) {
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp)) {
                    PrimaryButton(
                        text = "Book for ${vm.date.format(SHORT_DATE)}, ${vm.time}",
                        loading = vm.booking,
                        enabled = vm.selected != null,
                        onClick = { vm.book(onBooked) }
                    )
                }
            }
        },
        containerColor = Color.White
    ) { innerPadding ->
        when {
            vm.loading && vm.hospitals.isEmpty() -> LoadingBox(Modifier.padding(innerPadding), "Finding hospitals near you…")
            vm.hospitals.isEmpty() -> Box(Modifier.padding(innerPadding).padding(20.dp)) {
                ErrorBanner(vm.error ?: "No hospitals available right now", onRetry = vm::load)
            }
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                vm.locationHint?.let { hint ->
                    Text(
                        hint,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                SectionTitle("When")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(vm.date.format(LONG_DATE), color = TextPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BookingViewModel.TIME_SLOTS.forEach { slot ->
                        FilterChip(
                            selected = vm.time == slot,
                            onClick = { vm.time = slot },
                            label = { Text(slot, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PreCarePinkLight,
                                selectedLabelColor = PreCarePink
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                SectionTitle("Where")
                vm.hospitals.forEach { h ->
                    HospitalCard(h, selected = h.id == vm.selectedId, onSelect = { vm.selectedId = h.id })
                    Spacer(modifier = Modifier.height(12.dp))
                }

                vm.error?.let {
                    ErrorBanner(it)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun HospitalCard(h: HospitalDto, selected: Boolean, onSelect: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) PreCarePinkLight else Color.White),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) PreCarePink else BorderLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selected,
                    onClick = onSelect,
                    colors = RadioButtonDefaults.colors(selectedColor = PreCarePink)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(h.name ?: "Hospital", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                    Text(
                        listOfNotNull(h.doctorName, h.specialization).joinToString(" • "),
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                h.rating?.let {
                    Icon(Icons.Default.Star, contentDescription = null, tint = StatusOrange, modifier = Modifier.size(16.dp))
                    Text(String.format(Locale.ROOT, "%.1f", it), fontSize = 12.sp, color = TextPrimary)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                listOfNotNull(
                    h.distanceKm?.let { String.format(Locale.ROOT, "%.1f km away", it) },
                    h.availability
                ).joinToString(" • "),
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.padding(start = 12.dp)
            )
            if (h.aiRecommended == true) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PreCarePurpleLight)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PreCarePurple, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(h.aiReason ?: "AI recommended", fontSize = 11.sp, color = PreCarePurple)
                }
            }
            if (selected) {
                Row(modifier = Modifier.padding(start = 4.dp, top = 6.dp)) {
                    h.phone?.let { phone ->
                        TextButton(onClick = { dial(context, phone) }) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call", color = PreCarePink)
                        }
                    }
                    h.mapsUrl?.let { url ->
                        TextButton(onClick = { openUrl(context, url) }) {
                            Icon(Icons.Default.Directions, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Directions", color = PreCarePink)
                        }
                    }
                }
            }
        }
    }
}

private val SHORT_DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val LONG_DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)
