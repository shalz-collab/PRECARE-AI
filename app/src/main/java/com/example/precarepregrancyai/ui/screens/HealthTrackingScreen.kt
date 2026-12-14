package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.precarepregrancyai.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthTrackingScreen(
    onBack: () -> Unit,
    onNavigateToAnalysis: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Health Tracking",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    Spacer(modifier = Modifier.width(48.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAnalysis,
                containerColor = PreCarePink,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Upload Report"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Report", fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Vitals Trend History",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Hemoglobin Trend Card
            TrendCard(
                title = "Hemoglobin Trend",
                currentVal = "11.3 g/dL",
                trendSummary = "↓ -0.2 g/dL over last 3 weeks",
                statusColor = StatusOrange,
                statusBg = StatusOrangeLight,
                statusText = "Needs Attention",
                historyList = listOf("Jan 05: 11.9 g/dL", "Jan 18: 11.5 g/dL", "Feb 02: 11.3 g/dL")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Blood Pressure Trend Card
            TrendCard(
                title = "Blood Pressure History",
                currentVal = "128/85 mmHg",
                trendSummary = "↑ Stable within normal limits",
                statusColor = StatusGreen,
                statusBg = StatusGreenLight,
                statusText = "Optimal",
                historyList = listOf("Jan 05: 124/80 mmHg", "Jan 18: 126/82 mmHg", "Feb 02: 128/85 mmHg")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Weight History Card
            TrendCard(
                title = "Weight Tracker",
                currentVal = "77 kg",
                trendSummary = "↑ +1 kg steady healthy growth",
                statusColor = StatusGreen,
                statusBg = StatusGreenLight,
                statusText = "Normal",
                historyList = listOf("Dec 15: 74 kg", "Jan 10: 76 kg", "Feb 02: 77 kg")
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
private fun TrendCard(
    title: String,
    currentVal: String,
    trendSummary: String,
    statusColor: Color,
    statusBg: Color,
    statusText: String,
    historyList: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = currentVal,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = trendSummary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = statusColor
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = BorderLight
            )

            Text(
                text = "Recent Measurements",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            historyList.forEach { record ->
                Text(
                    text = "•  $record",
                    fontSize = 12.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}
