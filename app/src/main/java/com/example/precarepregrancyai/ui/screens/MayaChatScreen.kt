package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.precarepregrancyai.ui.theme.*
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val timestamp: String
)

enum class MessageSender {
    USER, MAYA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayaChatScreen(
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                id = "1",
                sender = MessageSender.MAYA,
                text = "Hello! I'm Maya, your 24/7 PreCare AI assistant. How can I help you today? Feel free to ask about your vitals, nutrition, or pregnancy care.",
                timestamp = "10:23 AM"
            )
        )
    }

    fun sendMessage(msgText: String) {
        if (msgText.isBlank()) return
        val userMsg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            sender = MessageSender.USER,
            text = msgText,
            timestamp = "Just now"
        )
        messages.add(userMsg)
        inputText = ""

        // Simulate AI response
        coroutineScope.launch {
            listState.animateScrollToItem(messages.size - 1)
            val aiResponseText = when {
                msgText.contains("hemoglobin", ignoreCase = true) || msgText.contains("iron", ignoreCase = true) ->
                    "Hemoglobin levels of 11.3 g/dL are slightly below the normal pregnancy range (12-14 g/dL). We recommend incorporating iron-rich foods such as spinach, lentils, and lean meat, and taking your doctor-prescribed iron supplements."
                msgText.contains("doctor", ignoreCase = true) || msgText.contains("appointment", ignoreCase = true) ->
                    "You can easily book a doctor consultation directly from the PreCare app! Would you like me to open the doctor booking screen for you?"
                msgText.contains("pain", ignoreCase = true) || msgText.contains("emergency", ignoreCase = true) ->
                    "If you are experiencing severe pain or discomfort, please tap the Emergency Call button or contact your primary healthcare provider immediately."
                else ->
                    "Thank you for sharing. Based on your current health trends, everything is being monitored closely. Is there anything specific about your symptoms or report you'd like to check?"
            }

            val mayaMsg = ChatMessage(
                id = (System.currentTimeMillis() + 1).toString(),
                sender = MessageSender.MAYA,
                text = aiResponseText,
                timestamp = "Just now"
            )
            messages.add(mayaMsg)
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PreCarePinkLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChatBubble,
                                contentDescription = "Maya",
                                tint = PreCarePink,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Ask Maya",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(StatusGreen)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "24/7 AI Assistant",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                // Prompt Quick Suggestion Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SuggestionChip(
                        onClick = { sendMessage("Is 11.3 g/dL hemoglobin low?") },
                        label = { Text("Hemoglobin tips", fontSize = 11.sp) }
                    )
                    SuggestionChip(
                        onClick = { sendMessage("When should I call doctor?") },
                        label = { Text("Doctor advice", fontSize = 11.sp) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask Maya anything...", color = Color.LightGray) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PreCarePink,
                            unfocusedBorderColor = BorderLight
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { sendMessage(inputText) },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PreCarePink)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        },
        containerColor = Color(0xFFFAFAFA)
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(messages) { message ->
                ChatBubbleItem(message = message)
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(message: ChatMessage) {
    val isUser = message.sender == MessageSender.USER
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .background(if (isUser) PreCarePink else Color.White)
                .padding(14.dp)
        ) {
            Text(
                text = message.text,
                fontSize = 14.sp,
                color = if (isUser) Color.White else TextPrimary,
                lineHeight = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = message.timestamp,
            fontSize = 10.sp,
            color = TextLight,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}
