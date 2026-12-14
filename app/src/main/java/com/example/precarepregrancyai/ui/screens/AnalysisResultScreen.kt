package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.network.IndicatorDto
import com.example.precarepregrancyai.network.ReportDto
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.LoadingBox
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.components.PrimaryButton
import com.example.precarepregrancyai.ui.components.StatusPill
import com.example.precarepregrancyai.ui.components.formatDateTime
import com.example.precarepregrancyai.ui.components.metricStatusStyle
import com.example.precarepregrancyai.ui.components.riskStyle
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.ReportViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory
import java.util.Locale

@Composable
fun AnalysisResultScreen(
    reportId: String,
    onBack: () -> Unit,
    onViewAiDecision: () -> Unit,
    vm: ReportViewModel = viewModel(key = "report-$reportId", factory = appViewModelFactory { ReportViewModel(it.repository, reportId) })
) {
    Scaffold(
        topBar = { PreCareTopBar(title = "Analysis Result", onBack = onBack) },
        bottomBar = {
            if (vm.report != null) {
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp)) {
                    PrimaryButton(text = "View AI Decision", onClick = onViewAiDecision)
                }
            }
        },
        containerColor = Color.White
    ) { innerPadding ->
        val report = vm.report
        when {
            vm.loading && report == null -> LoadingBox(Modifier.padding(innerPadding), "Loading your report…")
            report == null -> Box(Modifier.padding(innerPadding).padding(20.dp)) {
                ErrorBanner(vm.error ?: "Report not available", onRetry = vm::load)
            }
            else -> ReportContent(report, Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun ReportContent(report: ReportDto, modifier: Modifier) {
    val risk = riskStyle(report.riskLevel)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        // Summary card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = risk.background)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (risk.label == "Safe") Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = risk.color
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Risk: ${risk.label}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = risk.color)
                    Spacer(modifier = Modifier.weight(1f))
                    report.confidence?.let {
                        Text(
                            "Score ${String.format(Locale.ROOT, "%.0f", it * 100)}%",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val who = listOfNotNull(report.patientName, report.age?.let { "$it yrs" }).joinToString(" • ")
                if (who.isNotBlank()) Text(who, fontSize = 13.sp, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(
                    listOfNotNull(report.filename, formatDateTime(report.createdAt).ifBlank { null }).joinToString(" • "),
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        report.reasoning?.takeIf { it.isNotBlank() }?.let {
            Spacer(modifier = Modifier.height(16.dp))
            InfoCard("Why", it)
        }
        report.recommendation?.takeIf { it.isNotBlank() }?.let {
            Spacer(modifier = Modifier.height(12.dp))
            InfoCard("What to do", it)
        }

        val indicators = report.indicators.orEmpty()
        Spacer(modifier = Modifier.height(20.dp))
        SectionTitle(if (indicators.isEmpty()) "No measurements found" else "Measurements found in your report")
        if (indicators.isEmpty()) {
            Text(
                "We couldn't read individual values from this document. The risk above is based on its text.",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }
        indicators.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { IndicatorCard(it, Modifier.weight(1f)) }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "This analysis supports, but does not replace, your doctor's judgement.",
            fontSize = 11.sp,
            color = TextLight
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(body, fontSize = 13.sp, color = TextSecondary, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun IndicatorCard(indicator: IndicatorDto, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = indicator.name ?: "Value",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    lineHeight = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                StatusPill(metricStatusStyle(indicator.status))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = indicator.value ?: "—", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            indicator.normalRange?.takeIf { it.isNotBlank() }?.let {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Normal: $it", fontSize = 10.sp, color = TextLight)
            }
            indicator.description?.takeIf { it.isNotBlank() }?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = it, fontSize = 11.sp, color = TextSecondary, lineHeight = 14.sp)
            }
        }
    }
}
