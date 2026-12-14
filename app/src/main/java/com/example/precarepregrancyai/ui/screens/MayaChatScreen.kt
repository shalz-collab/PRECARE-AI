package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.chatMarkdown
import com.example.precarepregrancyai.ui.components.formatDateTime
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.ChatItem
import com.example.precarepregrancyai.ui.viewmodel.MayaViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

private val SUGGESTIONS = listOf(
    "What should I eat this week?",
    "Is my hemoglobin low?",
    "Signs of preeclampsia",
    "When should I call my doctor?",
    "Safe exercises in pregnancy"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MayaChatScreen(
    onBack: () -> Unit,
    vm: MayaViewModel = viewModel(factory = appViewModelFactory { MayaViewModel(it.repository) })
) {
    val listState = rememberLazyListState()
    val itemCount = vm.messages.size + if (vm.sending) 1 else 0

    // Keep the newest message in view.
    LaunchedEffect(itemCount) {
        if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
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
                            Icon(Icons.Default.ChatBubble, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "Ask Maya", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(StatusGreen)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (vm.sending) "Maya is typing…" else "24/7 AI Assistant",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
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
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                vm.error?.let {
                    ErrorBanner(it, onRetry = vm::retry)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SUGGESTIONS.forEach { s ->
                        SuggestionChip(
                            onClick = { vm.send(s) },
                            enabled = !vm.sending,
                            label = { Text(s, fontSize = 11.sp) }
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = vm.input,
                        onValueChange = { vm.input = it.take(2000) },
                        placeholder = { Text("Ask Maya anything...", color = Color.LightGray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PreCarePink,
                            unfocusedBorderColor = BorderLight
                        ),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { vm.send() })
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { vm.send() },
                        enabled = vm.input.isNotBlank() && !vm.sending,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (vm.input.isNotBlank() && !vm.sending) PreCarePink else BorderLight)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        },
        containerColor = BackgroundLight
    ) { innerPadding ->
        if (vm.loadingHistory) {
            Box(Modifier
                .fillMaxSize()
                .padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PreCarePink)
            }
            return@Scaffold
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(vm.messages, key = { it.id }) { message -> ChatBubbleItem(message) }
            if (vm.sending) {
                item(key = "typing") { TypingBubble() }
            }
            item(key = "disclaimer") {
                Text(
                    "Maya gives general guidance, not a diagnosis. In an emergency use the SOS button.",
                    fontSize = 10.sp,
                    color = TextLight,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(message: ChatItem) {
    val isUser = message.fromUser
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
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
                text = if (isUser) AnnotatedString(message.text) else chatMarkdown(message.text),
                fontSize = 14.sp,
                color = if (isUser) Color.White else TextPrimary,
                lineHeight = 20.sp
            )
        }
        val time = formatDateTime(message.createdAt)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = time.ifBlank { "Just now" },
            fontSize = 10.sp,
            color = TextLight,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun TypingBubble() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text("Maya is typing…", fontSize = 13.sp, color = TextSecondary)
    }
}
