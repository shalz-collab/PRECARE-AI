package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.precarepregrancyai.ui.theme.*

enum class DecisionState {
    CRITICAL, WARNING, SAFE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiHealthDecisionScreen(
    onBack: () -> Unit,
    onBookDoctor: () -> Unit,
    onEmergencyCall: () -> Unit,
    onViewAppointmentDetails: () -> Unit,
    onMaybeLater: () -> Unit = {}
) {
    var currentState by remember { mutableStateOf(DecisionState.CRITICAL) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AI Health Decision",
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
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // State Selector Segmented Control / Tabs for demonstration
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FilterChip(
                    selected = currentState == DecisionState.CRITICAL,
                    onClick = { currentState = DecisionState.CRITICAL },
                    label = { Text("Critical Alert", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusRedLight,
                        selectedLabelColor = StatusRed
                    )
                )
                FilterChip(
                    selected = currentState == DecisionState.WARNING,
                    onClick = { currentState = DecisionState.WARNING },
                    label = { Text("Warning", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusOrangeLight,
                        selectedLabelColor = StatusOrange
                    )
                )
                FilterChip(
                    selected = currentState == DecisionState.SAFE,
                    onClick = { currentState = DecisionState.SAFE },
                    label = { Text("Safe", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = StatusGreenLight,
                        selectedLabelColor = StatusGreen
                    )
                )
            }

            // Alert Box depending on state
            val (bgColor, titleColor, titleText, bodyText) = when (currentState) {
                DecisionState.CRITICAL -> Quadruple(
                    StatusRedLight,
                    StatusRed,
                    "Critical Health Alert",
                    "Your vitals indicate a serious risk. PreCare AI has automatically initiated doctor booking."
                )
                DecisionState.WARNING -> Quadruple(
                    StatusOrangeLight,
                    StatusOrange,
                    "Health Warning",
                    "Your vitals indicate a potential issue. Please consider consulting a doctor."
                )
                DecisionState.SAFE -> Quadruple(
                    StatusGreenLight,
                    StatusGreen,
                    "You're Safe",
                    "Everything looks normal. Do you want me to book a doctor for a routine checkup?"
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                border = BorderStroke(0.dp, Color.Transparent)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = titleText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = bodyText,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action Buttons depending on state
            if (currentState == DecisionState.CRITICAL) {
                // Purple Button: View Appointment Details
                Button(
                    onClick = onViewAppointmentDetails,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PreCarePurple,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "View Appointment Details",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Red Button: Emergency Call
                Button(
                    onClick = onEmergencyCall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusRed,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Emergency Call",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else if (currentState == DecisionState.WARNING) {
                // Purple Button: Book Doctor
                Button(
                    onClick = onBookDoctor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PreCarePurple,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Book Doctor",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Red Button: Emergency Call
                Button(
                    onClick = onEmergencyCall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusRed,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Emergency Call",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                // Safe State:
                // Purple Button: Book Doctor
                Button(
                    onClick = onBookDoctor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PreCarePurple,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Book Doctor",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // White Button: Maybe Later
                OutlinedButton(
                    onClick = onMaybeLater,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderLight),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TextSecondary
                    )
                ) {
                    Text(
                        text = "Maybe Later",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Red Button: Emergency Call
                Button(
                    onClick = onEmergencyCall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusRed,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Emergency Call",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
