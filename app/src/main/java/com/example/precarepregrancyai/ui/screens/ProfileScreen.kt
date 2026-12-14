package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.LoadingBox
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.ProfileViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    onEmergencyContactsClick: () -> Unit = {},
    vm: ProfileViewModel = viewModel(factory = appViewModelFactory { ProfileViewModel(it.repository, it.preferences) })
) {
    var editing by remember { mutableStateOf(false) }
    if (editing) EditProfileDialog(vm, onDismiss = {
        vm.clearFormError()
        editing = false
    })

    Scaffold(
        topBar = {
            PreCareTopBar(title = "Profile", onBack = onBack, actions = {
                IconButton(onClick = onNavigateToSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextPrimary)
                }
            })
        },
        containerColor = Color.White
    ) { innerPadding ->
        val user = vm.user
        if (vm.loading && user == null) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            vm.error?.let {
                ErrorBanner(it, onRetry = vm::load)
                Spacer(modifier = Modifier.height(12.dp))
            }

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(PreCarePinkLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials(user?.displayName),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = PreCarePink
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(user?.displayName ?: "", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(user?.email ?: "", fontSize = 13.sp, color = TextSecondary)

            Spacer(modifier = Modifier.height(24.dp))

            ProfileCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Personal Information", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                    IconButton(onClick = { editing = true }, enabled = user != null) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PreCarePink)
                    }
                }
                InfoLine("Full Name", user?.displayName)
                InfoLine("Email", user?.email)
                InfoLine("Mobile", user?.mobile?.ifBlank { null } ?: "Not added")
            }

            Spacer(modifier = Modifier.height(16.dp))

            ProfileCard {
                Text("Notification Preferences", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                ToggleLine("Push Notifications", "Alerts about your reports and appointments", vm.pushNotifications, vm::updatePushNotifications)
                ToggleLine("Report Reminders", "Remind me to log vitals and upload reports", vm.reportReminders, vm::updateReportReminders)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEmergencyContactsClick() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ContactPhone, contentDescription = null, tint = PreCarePink)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Emergency Contacts", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Family members to notify in emergencies", fontSize = 12.sp, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextLight)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun InfoLine(label: String, value: String?) {
    Text(label, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(top = 8.dp))
    Text(value ?: "", fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
}

@Composable
private fun ToggleLine(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PreCarePink)
        )
    }
}

@Composable
private fun EditProfileDialog(vm: ProfileViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(vm.user?.displayName ?: "") }
    var mobile by remember { mutableStateOf(vm.user?.mobile ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full name") }, singleLine = true)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                vm.formError?.let { Text(it, color = StatusRed, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }
            }
        },
        confirmButton = {
            TextButton(enabled = !vm.saving, onClick = { vm.save(name, mobile, onSaved = onDismiss) }) {
                Text(if (vm.saving) "Saving…" else "Save", color = PreCarePink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

private fun initials(name: String?): String =
    name?.split(' ')?.filter { it.isNotBlank() }?.take(2)?.joinToString("") { it.first().uppercase() }?.ifBlank { null } ?: "🙂"
