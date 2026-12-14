package com.example.precarepregrancyai.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.ProfileViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onLogout: () -> Unit,
    vm: ProfileViewModel = viewModel(factory = appViewModelFactory { ProfileViewModel(it.repository, it.preferences) })
) {
    val context = LocalContext.current
    var changingPassword by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    var loggingOut by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    if (changingPassword) ChangePasswordDialog(vm, onDismiss = {
        vm.clearFormError()
        changingPassword = false
    })
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Log out?", fontWeight = FontWeight.Bold) },
            text = { Text("You'll need to sign in again to see your reports.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogout = false
                    loggingOut = true
                    vm.logout(onLogout)
                }) { Text("Log out", color = StatusRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    Scaffold(
        topBar = { PreCareTopBar(title = "Settings", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            GroupTitle("Account & Security")
            Group {
                SettingsRowItem(Icons.Default.Lock, "Change Password") { changingPassword = true }
            }

            Spacer(modifier = Modifier.height(24.dp))
            GroupTitle("Preferences")
            Group {
                SettingsRowItem(Icons.Default.Tune, "App permissions") {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                    runCatching { context.startActivity(intent) }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            GroupTitle("Support & About")
            Group {
                SettingsRowItem(Icons.Default.Info, "About PreCare App", onClick = onNavigateToAbout)
                HorizontalDivider(color = BorderLight)
                SettingsRowItem(Icons.Default.PrivacyTip, "Privacy & your data", onClick = onNavigateToAbout)
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { confirmLogout = true },
                enabled = !loggingOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StatusRedLight, contentColor = StatusRed)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = StatusRed, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (loggingOut) "Logging out…" else "Log Out", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = TextSecondary,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun Group(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsRowItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PreCarePink, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextPrimary, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextLight)
    }
}

@Composable
private fun ChangePasswordDialog(vm: ProfileViewModel, onDismiss: () -> Unit) {
    var current by remember { mutableStateOf("") }
    var new by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Password", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                com.example.precarepregrancyai.ui.components.PreCareTextField(current, { current = it }, "Current password", isPassword = true)
                Spacer(modifier = Modifier.height(8.dp))
                com.example.precarepregrancyai.ui.components.PreCareTextField(new, { new = it }, "New password (min. 8)", isPassword = true)
                Spacer(modifier = Modifier.height(8.dp))
                com.example.precarepregrancyai.ui.components.PreCareTextField(confirm, { confirm = it }, "Confirm new password", isPassword = true)
                vm.formError?.let { Text(it, color = StatusRed, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = {
            TextButton(enabled = !vm.saving, onClick = { vm.changePassword(current, new, confirm, onDone = onDismiss) }) {
                Text(if (vm.saving) "Saving…" else "Change", color = PreCarePink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}
