package com.example.precarepregrancyai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.precarepregrancyai.network.EmergencyContactDto
import com.example.precarepregrancyai.ui.components.EmptyState
import com.example.precarepregrancyai.ui.components.ErrorBanner
import com.example.precarepregrancyai.ui.components.LoadingBox
import com.example.precarepregrancyai.ui.components.PreCareTopBar
import com.example.precarepregrancyai.ui.components.dial
import com.example.precarepregrancyai.ui.theme.*
import com.example.precarepregrancyai.ui.viewmodel.ContactsViewModel
import com.example.precarepregrancyai.ui.viewmodel.appViewModelFactory

@Composable
fun EmergencyContactsScreen(
    onBack: () -> Unit,
    vm: ContactsViewModel = viewModel(factory = appViewModelFactory { ContactsViewModel(it.repository) })
) {
    val context = LocalContext.current
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<EmergencyContactDto?>(null) }

    if (showAdd) {
        AddContactDialog(vm, onDismiss = {
            vm.clearFormError()
            showAdd = false
        })
    }
    toDelete?.let { c ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Remove ${c.label ?: "contact"}?", fontWeight = FontWeight.Bold) },
            text = { Text("They will no longer be alerted in an emergency.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(c)
                    toDelete = null
                }) { Text("Remove", color = StatusRed) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    Scaffold(
        topBar = {
            PreCareTopBar(title = "Emergency Contacts", onBack = onBack, actions = {
                IconButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add contact", tint = PreCarePink)
                }
            })
        },
        containerColor = Color.White
    ) { innerPadding ->
        if (vm.loading && vm.contacts.isEmpty()) {
            LoadingBox(Modifier.padding(innerPadding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = "These people are notified when you send an SOS or a report shows a critical risk.",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            vm.error?.let {
                ErrorBanner(it, onRetry = vm::load)
                Spacer(modifier = Modifier.height(12.dp))
            }
            if (vm.contacts.isEmpty()) {
                EmptyState("No emergency contacts", "Add at least one person, like your partner or a family member.")
                Button(
                    onClick = { showAdd = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PreCarePink)
                ) { Text("Add Contact") }
            }
            vm.contacts.forEach { c ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, if (c.isPrimary == true) PreCarePink else BorderLight)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PreCarePinkLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = PreCarePink)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                (c.label ?: "Contact") + if (c.isPrimary == true) "  • Primary" else "",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Text(
                                listOfNotNull(c.relationship, c.phoneNumber).joinToString(" • "),
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        c.phoneNumber?.let { phone ->
                            IconButton(onClick = { dial(context, phone) }) {
                                Icon(Icons.Default.Call, contentDescription = "Call", tint = StatusGreen)
                            }
                        }
                        IconButton(onClick = { toDelete = c }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = TextLight)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddContactDialog(vm: ContactsViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var primary by remember { mutableStateOf(vm.contacts.isEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Emergency Contact", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("Relation (e.g. Spouse, Mother)") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = primary,
                        onCheckedChange = { primary = it },
                        colors = CheckboxDefaults.colors(checkedColor = PreCarePink)
                    )
                    Text("Primary contact", fontSize = 14.sp)
                }
                vm.formError?.let { Text(it, color = StatusRed, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            TextButton(enabled = !vm.saving, onClick = { vm.add(name, relation, phone, primary, onSaved = onDismiss) }) {
                Text(if (vm.saving) "Saving…" else "Add", color = PreCarePink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}
