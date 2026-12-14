package com.example.precarepregrancyai.ui.components

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.precarepregrancyai.ui.theme.BorderLight
import com.example.precarepregrancyai.ui.theme.PreCarePink
import com.example.precarepregrancyai.ui.theme.StatusGreen
import com.example.precarepregrancyai.ui.theme.StatusGreenLight
import com.example.precarepregrancyai.ui.theme.StatusOrange
import com.example.precarepregrancyai.ui.theme.StatusOrangeLight
import com.example.precarepregrancyai.ui.theme.StatusRed
import com.example.precarepregrancyai.ui.theme.StatusRedLight
import com.example.precarepregrancyai.ui.theme.TextPrimary
import com.example.precarepregrancyai.ui.theme.TextSecondary
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Centered-title top bar used by every inner screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreCareTopBar(
    title: String,
    onBack: (() -> Unit)?,
    actions: @Composable () -> Unit = { Spacer(modifier = Modifier.width(48.dp)) }
) {
    TopAppBar(
        title = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
            } else {
                Spacer(modifier = Modifier.width(48.dp))
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true,
    containerColor: Color = PreCarePink
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = Color.White
        )
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Text field in the app's style. Password fields get a show/hide toggle. */
@Composable
fun PreCareTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.LightGray) },
        leadingIcon = if (leadingIcon != null) {
            { Icon(leadingIcon, contentDescription = null, tint = Color.LightGray) }
        } else null,
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (visible) "Hide password" else "Show password",
                        tint = Color.Gray
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType
        ),
        isError = isError,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PreCarePink,
            unfocusedBorderColor = BorderLight
        ),
        singleLine = true
    )
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = StatusRedLight)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = StatusRed, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(message, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
            if (onRetry != null) {
                TextButton(onClick = onRetry) { Text("Retry", color = StatusRed, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier, label: String? = null) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = PreCarePink)
            if (label != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(label, color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun EmptyState(title: String, body: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextPrimary, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(6.dp))
        Text(body, fontSize = 13.sp, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 18.sp)
    }
}

// ------------------------------------------------------------------ status & risk styling

data class StatusStyle(val label: String, val color: Color, val background: Color)

/** Per-measurement status from the backend: Normal / Low / High. */
fun metricStatusStyle(status: String?): StatusStyle = when (status?.lowercase(Locale.ROOT)) {
    "normal" -> StatusStyle("Normal", StatusGreen, StatusGreenLight)
    "low" -> StatusStyle("Low", StatusOrange, StatusOrangeLight)
    "high" -> StatusStyle("High", StatusRed, StatusRedLight)
    "critical" -> StatusStyle("Critical", StatusRed, StatusRedLight)
    null, "" -> StatusStyle("—", TextSecondary, BorderLight)
    else -> StatusStyle(status.orEmpty().replaceFirstChar { it.uppercase() }, StatusOrange, StatusOrangeLight)
}

/** Report risk level from the backend: GOOD / WARNING / DANGER. */
fun riskStyle(level: String?): StatusStyle = when (level?.uppercase(Locale.ROOT)) {
    "GOOD", "FINE", "LOW" -> StatusStyle("Safe", StatusGreen, StatusGreenLight)
    "WARNING", "MODERATE" -> StatusStyle("Warning", StatusOrange, StatusOrangeLight)
    "DANGER", "HIGH", "CRITICAL" -> StatusStyle("Critical", StatusRed, StatusRedLight)
    else -> StatusStyle("Unknown", TextSecondary, BorderLight)
}

@Composable
fun StatusPill(style: StatusStyle, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(style.background)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(style.label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = style.color)
    }
}

// ------------------------------------------------------------------ formatting & intents

private val DISPLAY_DATE_TIME = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH)
private val DISPLAY_DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

/** Backend timestamps are ISO-8601 UTC; show them in the phone's time zone. */
fun formatDateTime(iso: String?): String = parseInstant(iso)
    ?.atZone(ZoneId.systemDefault())?.format(DISPLAY_DATE_TIME) ?: ""

fun formatShortDate(iso: String?): String = parseInstant(iso)
    ?.atZone(ZoneId.systemDefault())?.format(DISPLAY_DATE) ?: ""

private val DISPLAY_LONG_DATE = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)

/** Formats a plain calendar date (yyyy-MM-dd); falls back to the raw text if it doesn't parse. */
fun formatLocalDate(date: String?): String = date?.let {
    runCatching { java.time.LocalDate.parse(it).format(DISPLAY_LONG_DATE) }.getOrDefault(it)
} ?: ""

private fun parseInstant(iso: String?): Instant? = iso?.let { runCatching { Instant.parse(it) }.getOrNull() }

/** Opens the dialer with the number filled in (no CALL_PHONE permission needed; user taps call). */
fun dial(context: Context, number: String) {
    val intent = Intent(Intent.ACTION_DIAL, ("tel:" + number.filter { it.isDigit() || it == '+' }).toUri())
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

/** National emergency numbers (India: 112 all services, 108 ambulance). */
const val EMERGENCY_NUMBER = "112"
const val AMBULANCE_NUMBER = "108"
