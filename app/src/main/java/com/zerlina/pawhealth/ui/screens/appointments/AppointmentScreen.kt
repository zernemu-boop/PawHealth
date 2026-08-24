package com.zerlina.pawhealth.ui.screens.appointments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.*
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
import androidx.navigation.NavController
import com.zerlina.pawhealth.models.Appointment
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.viewmodels.AppointmentViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    appointmentViewModel: AppointmentViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()
    val appointments by appointmentViewModel.appointments.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser?.uid) {
        appointmentViewModel.fetchAppointments(if (currentUser?.role == "owner") currentUser?.uid else null)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Appointments", fontWeight = FontWeight.Bold, color = PawText) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PawText)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = PawGreen, contentColor = Color.White) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Schedule")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (appointments.isEmpty()) {
                EmptyStateAppt()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(appointments) { appt ->
                        AppointmentCard(appt)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ScheduleAppointmentDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { pet, date, time, reason ->
                appointmentViewModel.scheduleAppointment(
                    Appointment(
                        petName = pet,
                        ownerId = currentUser?.uid ?: "",
                        ownerName = currentUser?.fullName ?: "Owner",
                        date = date,
                        time = time,
                        reason = reason,
                        status = "Scheduled"
                    ),
                    context
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AppointmentCard(appt: Appointment) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFEDE5F7)), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = Color(0xFF7B4FA3), modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = appt.petName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PawText)
                Text(text = "${appt.date} at ${appt.time}", fontSize = 12.sp, color = PawMuted)
                Text(text = appt.reason, fontSize = 12.sp, color = PawText)
            }
            Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(PawLightGreen).padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text(text = appt.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PawGreen)
            }
        }
    }
}

@Composable
fun EmptyStateAppt() {
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(imageVector = Icons.AutoMirrored.Filled.EventNote, contentDescription = null, modifier = Modifier.size(64.dp), tint = PawMuted.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "No appointments scheduled", fontWeight = FontWeight.Bold, color = PawText)
        Text(text = "Your upcoming vet visits will appear here", fontSize = 13.sp, color = PawMuted)
    }
}

@Composable
fun ScheduleAppointmentDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String) -> Unit) {
    val context = LocalContext.current
    var pet by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            date = "$year-${month + 1}-$day"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Schedule Appointment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = pet, onValueChange = { pet = it }, label = { Text("Pet Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen))
                
                Button(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawLightBlue, contentColor = PawBlue)
                ) {
                    Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (date.isEmpty()) "Select Date" else date)
                }

                Button(
                    onClick = { timePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawLightGreen, contentColor = PawGreen)
                ) {
                    Icon(imageVector = Icons.Default.AccessTime, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (time.isEmpty()) "Select Time" else time)
                }

                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason for visit") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen, unfocusedBorderColor = PawLightGreen))
            }
        },
        confirmButton = {
            Button(onClick = { if (pet.isNotBlank() && date.isNotBlank()) onConfirm(pet, date, time, reason) }, colors = ButtonDefaults.buttonColors(containerColor = PawGreen)) { Text("Book Now") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = PawMuted) }
        }
    )
}
