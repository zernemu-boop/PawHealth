package com.zerlina.pawhealth.ui.screens.appointments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.zerlina.pawhealth.models.Appointment
import com.zerlina.pawhealth.ui.components.PawEmptyState
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.viewmodels.AppointmentViewModel
import com.zerlina.pawhealth.viewmodels.OwnerViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    appointmentViewModel: AppointmentViewModel = viewModel(),
    ownerViewModel: OwnerViewModel = viewModel(),
    petViewModel: PetViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()
    val appointments by appointmentViewModel.appointments.collectAsState()
    val vets by ownerViewModel.vets.collectAsState()
    val owners by ownerViewModel.owners.collectAsState()
    val allPets by petViewModel.pets.collectAsState()
    val isLoading by appointmentViewModel.isLoading.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedAppointment by remember { mutableStateOf<Appointment?>(null) }

    fun refresh() {
        appointmentViewModel.fetchAppointments(currentUser?.uid, currentUser?.role)
        if (currentUser?.role?.lowercase() == "owner") {
            ownerViewModel.fetchVets()
        } else {
            ownerViewModel.fetchOwners()
            petViewModel.fetchPets()
        }
    }

    LaunchedEffect(currentUser?.uid) {
        refresh()
    }

    // Grouping Logic
    val sdf = SimpleDateFormat("yyyy-M-d", Locale.getDefault())
    val todayStr = sdf.format(Date())
    
    val todayAppointments = appointments.filter { it.date == todayStr && it.status != "Completed" && it.status != "Cancelled" }
    val upcomingAppointments = appointments.filter { 
        try {
            val date = sdf.parse(it.date)
            val today = sdf.parse(todayStr)
            date != null && date.after(today) && it.status != "Completed" && it.status != "Cancelled"
        } catch (e: Exception) { false }
    }
    val finishedAppointments = appointments.filter { it.status == "Completed" || it.status == "Cancelled" }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(text = "Clinic Visits", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = "Manage your health schedule", fontSize = 11.sp, color = PawMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { 
                selectedAppointment = null
                showAddDialog = true 
            }, containerColor = PawGreen, contentColor = Color.White) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Schedule")
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { refresh() },
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                com.zerlina.pawhealth.ui.components.BubbleBackground()

                if (isLoading && appointments.isEmpty()) {
                    PawLoadingIndicator(message = "Loading visits...")
                } else if (appointments.isEmpty() && !isLoading) {
                    PawEmptyState(
                        icon = Icons.Default.EventNote,
                        title = "No appointments scheduled",
                        description = "Keep track of upcoming clinic visits here.",
                        actionText = "BOOK NOW",
                        onActionClick = { showAddDialog = true }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (todayAppointments.isNotEmpty()) {
                            item { SectionHeader("Today's Schedule", PawGreen) }
                            itemsIndexed(todayAppointments) { index, appt ->
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(tween(400, delayMillis = index * 50)) + slideInVertically(tween(400, delayMillis = index * 50))
                                ) {
                                    AppointmentCardEnhanced(
                                        appt = appt,
                                        isVet = currentUser?.role?.lowercase() == "vet",
                                        onStatusChange = { newStatus -> appointmentViewModel.updateStatus(appt.id, newStatus) },
                                        onCancel = { appointmentViewModel.deleteAppointment(appt.id) },
                                        onReschedule = {
                                            selectedAppointment = appt
                                            showAddDialog = true
                                        }
                                    )
                                }
                            }
                        }

                        if (upcomingAppointments.isNotEmpty()) {
                            item { SectionHeader("Upcoming Visits", PawBlue) }
                            itemsIndexed(upcomingAppointments) { index, appt ->
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(tween(400, delayMillis = index * 50)) + slideInVertically(tween(400, delayMillis = index * 50))
                                ) {
                                    AppointmentCardEnhanced(
                                        appt = appt,
                                        isVet = currentUser?.role?.lowercase() == "vet",
                                        onStatusChange = { newStatus -> appointmentViewModel.updateStatus(appt.id, newStatus) },
                                        onCancel = { appointmentViewModel.deleteAppointment(appt.id) },
                                        onReschedule = {
                                            selectedAppointment = appt
                                            showAddDialog = true
                                        }
                                    )
                                }
                            }
                        }

                        if (finishedAppointments.isNotEmpty()) {
                            item { SectionHeader("History", PawMuted) }
                            itemsIndexed(finishedAppointments) { index, appt ->
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn(tween(400, delayMillis = index * 50)) + slideInVertically(tween(400, delayMillis = index * 50))
                                ) {
                                    AppointmentCardEnhanced(
                                        appt = appt,
                                        isVet = currentUser?.role?.lowercase() == "vet",
                                        onStatusChange = { newStatus -> appointmentViewModel.updateStatus(appt.id, newStatus) },
                                        onCancel = { appointmentViewModel.deleteAppointment(appt.id) },
                                        onReschedule = {
                                            selectedAppointment = appt
                                            showAddDialog = true
                                        }
                                    )
                                }
                            }
                        }
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ScheduleAppointmentDialog(
            appointment = selectedAppointment,
            vets = if (currentUser?.role?.lowercase() == "owner") vets else emptyList(),
            owners = if (currentUser?.role?.lowercase() == "vet") owners else emptyList(),
            allPets = if (currentUser?.role?.lowercase() == "vet") allPets else emptyList(),
            currentRole = currentUser?.role?.lowercase() ?: "owner",
            currentUserFullName = currentUser?.fullName ?: "",
            onDismiss = { 
                showAddDialog = false
                selectedAppointment = null
            },
            onConfirm = { petName, date, time, reason, notes, selectedVet, targetOwnerId ->
                if (selectedAppointment != null) {
                    appointmentViewModel.updateAppointment(
                        selectedAppointment!!.copy(
                            petName = petName,
                            date = date,
                            time = time,
                            reason = reason,
                            notes = notes,
                            status = "Rescheduled",
                            vetName = selectedVet.ifBlank { selectedAppointment!!.vetName }
                        ),
                        context
                    )
                } else {
                    val finalOwnerId = targetOwnerId ?: currentUser?.uid ?: ""
                    val finalOwnerName = if (targetOwnerId != null) {
                        owners.find { it.uid == targetOwnerId }?.fullName ?: "Owner"
                    } else {
                        currentUser?.fullName ?: "Owner"
                    }

                    val resolvedVetId = if (currentUser?.role?.lowercase() == "owner") {
                        vets.find { "Dr. ${it.fullName.split(" ").firstOrNull()}" == selectedVet }?.uid ?: ""
                    } else {
                        currentUser?.uid ?: ""
                    }

                    appointmentViewModel.scheduleAppointment(
                        Appointment(
                            petName = petName,
                            ownerId = finalOwnerId,
                            ownerName = finalOwnerName,
                            date = date,
                            time = time,
                            reason = reason,
                            notes = notes,
                            status = "Scheduled",
                            vetName = selectedVet,
                            vetId = resolvedVetId
                        ),
                        context
                    )

                    if (currentUser?.role?.lowercase() == "vet") {
                        com.zerlina.pawhealth.utils.NotificationHelper.showNotification(
                            context = context,
                            title = "New Appointment",
                            message = "Dr. ${currentUser?.fullName?.split(" ")?.firstOrNull()} scheduled a visit for $petName on $date.",
                            type = "Appointment",
                            targetUserId = finalOwnerId
                        )
                    } else {
                        com.zerlina.pawhealth.utils.NotificationHelper.showNotification(
                            context = context,
                            title = "Appointment Booked",
                            message = "Your visit for $petName has been requested with $selectedVet.",
                            type = "Appointment",
                            targetUserId = currentUser?.uid
                        )
                    }
                }
                showAddDialog = false
                selectedAppointment = null
            }
        )
    }
}

@Composable
fun SectionHeader(title: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        Box(Modifier.size(4.dp, 16.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(8.dp))
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun AppointmentCardEnhanced(
    appt: Appointment,
    isVet: Boolean = false,
    onStatusChange: (String) -> Unit = {},
    onCancel: () -> Unit = {},
    onReschedule: () -> Unit = {}
) {
    var showMenu by remember { mutableStateOf(false) }
    
    val reasonIcon = when {
        appt.reason.contains("Vaccination", true) -> Icons.Default.Vaccines
        appt.reason.contains("Check-up", true) -> Icons.Default.MedicalServices
        appt.reason.contains("Injury", true) -> Icons.Default.Healing
        appt.reason.contains("Emergency", true) -> Icons.Default.Warning
        else -> Icons.AutoMirrored.Filled.Assignment
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(
                    color = PawLightBlue.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = reasonIcon, contentDescription = null, tint = PawBlue, modifier = Modifier.size(28.dp))
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = appt.petName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Default.AccessTime, null, tint = PawMuted, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(text = "${appt.date} • ${appt.time}", fontSize = 12.sp, color = PawMuted)
                    }
                    if (appt.vetName.isNotBlank()) {
                        Text(text = appt.vetName, fontSize = 11.sp, color = PawGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    }
                }
                
                Box {
                    IconButton(onClick = { showMenu = true }) { Icon(Icons.Default.MoreVert, null) }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        if (isVet && appt.status != "Completed") {
                            DropdownMenuItem(text = { Text("Complete Visit") }, onClick = { onStatusChange("Completed"); showMenu = false })
                            DropdownMenuItem(text = { Text("Confirm Appointment") }, onClick = { onStatusChange("Confirmed"); showMenu = false })
                        }
                        if (appt.status != "Completed" && appt.status != "Cancelled") {
                            DropdownMenuItem(text = { Text("Reschedule") }, onClick = { onReschedule(); showMenu = false })
                            DropdownMenuItem(text = { Text("Cancel Visit") }, onClick = { onCancel(); showMenu = false }, colors = MenuDefaults.itemColors(textColor = PawRed))
                        }
                        if (appt.status == "Completed" || appt.status == "Cancelled") {
                            DropdownMenuItem(text = { Text("Remove from list") }, onClick = { onCancel(); showMenu = false })
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(14.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Reason for visit", fontSize = 10.sp, color = PawMuted, fontWeight = FontWeight.Bold)
                    Text(text = appt.reason, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                
                StatusChip(appt.status)
            }

            if (appt.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.AutoMirrored.Filled.Notes, null, tint = PawMuted, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(text = appt.notes, fontSize = 12.sp, color = PawMuted, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val (color, bg) = when(status) {
        "Confirmed" -> PawGreen to PawLightGreen
        "Completed" -> PawBlue to PawLightBlue
        "Cancelled" -> PawRed to PawLightRed
        "Rescheduled" -> PawAmber to PawLightAmber
        else -> PawAmber to PawLightAmber
    }
    
    Box(modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(bg).padding(horizontal = 12.dp, vertical = 6.dp)) {
        Text(text = status.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = color, letterSpacing = 0.5.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleAppointmentDialog(
    appointment: Appointment? = null,
    vets: List<com.zerlina.pawhealth.models.User> = emptyList(),
    owners: List<com.zerlina.pawhealth.models.User> = emptyList(),
    allPets: List<com.zerlina.pawhealth.models.Pet> = emptyList(),
    currentRole: String = "owner",
    currentUserFullName: String = "",
    onDismiss: () -> Unit, 
    onConfirm: (String, String, String, String, String, String, String?) -> Unit
) {
    val context = LocalContext.current
    var petName by remember { mutableStateOf(appointment?.petName ?: "") }
    var date by remember { mutableStateOf(appointment?.date ?: "") }
    var time by remember { mutableStateOf(appointment?.time ?: "") }
    var reason by remember { mutableStateOf(appointment?.reason ?: "") }
    var customReason by remember { mutableStateOf(if (appointment != null && appointment.reason !in listOf("General Check-up", "Vaccination", "Illness / Sickness", "Injury", "Follow-up Visit", "Surgery Consultation", "Dental Care", "Skin / Allergy Problem", "Emergency")) appointment.reason else "") }
    var notes by remember { mutableStateOf(appointment?.notes ?: "") }
    
    val identifiedVet = if (currentRole == "vet") {
        val firstName = currentUserFullName.split(" ").firstOrNull() ?: "Doctor"
        "Dr. $firstName"
    } else {
        appointment?.vetName ?: ""
    }
    
    var selectedVet by remember { mutableStateOf(identifiedVet) }
    var selectedOwner by remember { mutableStateOf<com.zerlina.pawhealth.models.User?>(null) }
    
    var vetExpanded by remember { mutableStateOf(false) }
    var ownerExpanded by remember { mutableStateOf(false) }
    var petExpanded by remember { mutableStateOf(false) }
    var reasonExpanded by remember { mutableStateOf(false) }

    val reasons = listOf("General Check-up", "Vaccination", "Illness / Sickness", "Injury", "Follow-up Visit", "Surgery Consultation", "Dental Care", "Skin / Allergy Problem", "Emergency", "Other")

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(context, { _, year, month, day -> date = "$year-${month + 1}-$day" }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
    val timePickerDialog = TimePickerDialog(context, { _, hour, minute -> time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute) }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (appointment == null) "Schedule Appointment" else "Reschedule Appointment") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                
                if (currentRole == "vet" && appointment == null) {
                    ExposedDropdownMenuBox(expanded = ownerExpanded, onExpandedChange = { ownerExpanded = !ownerExpanded }) {
                        OutlinedTextField(
                            value = selectedOwner?.fullName ?: "Select Owner",
                            onValueChange = {}, readOnly = true, label = { Text("Select Owner") },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(ownerExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen)
                        )
                        ExposedDropdownMenu(expanded = ownerExpanded, onDismissRequest = { ownerExpanded = false }) {
                            owners.forEach { owner ->
                                val ownerPets = allPets.filter { it.ownerId == owner.uid }
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(owner.fullName, fontWeight = FontWeight.Bold)
                                            if (ownerPets.isNotEmpty()) {
                                                Text("Pets: ${ownerPets.joinToString { it.name }}", fontSize = 11.sp, color = PawGreen)
                                            }
                                        }
                                    },
                                    onClick = { selectedOwner = owner; petName = ""; ownerExpanded = false }
                                )
                            }
                        }
                    }

                    if (selectedOwner != null) {
                        val filteredPets = allPets.filter { it.ownerId == selectedOwner!!.uid }
                        ExposedDropdownMenuBox(expanded = petExpanded, onExpandedChange = { petExpanded = !petExpanded }) {
                            OutlinedTextField(
                                value = petName.ifBlank { "Select Pet" },
                                onValueChange = {}, readOnly = true, label = { Text("Select Pet") },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                shape = RoundedCornerShape(12.dp),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(petExpanded) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen)
                            )
                            ExposedDropdownMenu(expanded = petExpanded, onDismissRequest = { petExpanded = false }) {
                                filteredPets.forEach { p ->
                                    DropdownMenuItem(text = { Text(p.name) }, onClick = { petName = p.name; petExpanded = false })
                                }
                            }
                        }
                    }
                } else if (appointment == null) {
                    OutlinedTextField(value = petName, onValueChange = { petName = it }, label = { Text("Pet Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen))
                }

                if (currentRole == "owner") {
                    ExposedDropdownMenuBox(expanded = vetExpanded, onExpandedChange = { vetExpanded = !vetExpanded }) {
                        OutlinedTextField(
                            value = selectedVet, onValueChange = {}, readOnly = true, label = { Text("Select Veterinarian") },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(vetExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen)
                        )
                        ExposedDropdownMenu(expanded = vetExpanded, onDismissRequest = { vetExpanded = false }) {
                            vets.forEach { vet ->
                                val vetFirstName = vet.fullName.split(" ").firstOrNull() ?: "Doctor"
                                val displayName = "Dr. $vetFirstName"
                                DropdownMenuItem(text = { Column { Text(displayName, fontWeight = FontWeight.Bold); if (vet.specialization.isNotBlank()) Text(vet.specialization, fontSize = 11.sp, color = PawGreen) } }, onClick = { selectedVet = displayName; vetExpanded = false })
                            }
                        }
                    }
                } else {
                    OutlinedTextField(value = selectedVet, onValueChange = {}, readOnly = true, label = { Text("Veterinarian") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = PawLightGreen))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { datePickerDialog.show() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PawLightBlue, contentColor = PawBlue)) { Text(text = date.ifBlank { "Select Date" }) }
                    Button(onClick = { timePickerDialog.show() }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PawLightGreen, contentColor = PawGreen)) { Text(text = time.ifBlank { "Select Time" }) }
                }

                ExposedDropdownMenuBox(expanded = reasonExpanded, onExpandedChange = { reasonExpanded = !reasonExpanded }) {
                    OutlinedTextField(value = reason, onValueChange = {}, readOnly = true, label = { Text("Reason for visit") }, modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp), trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(reasonExpanded) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PawGreen))
                    ExposedDropdownMenu(expanded = reasonExpanded, onDismissRequest = { reasonExpanded = false }) {
                        reasons.forEach { res -> DropdownMenuItem(text = { Text(res) }, onClick = { reason = res; reasonExpanded = false }) }
                    }
                }

                if (reason == "Other") { OutlinedTextField(value = customReason, onValueChange = { customReason = it }, label = { Text("Specify Reason") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Additional Notes") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = 2)
            }
        },
        confirmButton = {
            Button(onClick = { 
                if (petName.isNotBlank() && date.isNotBlank() && reason.isNotBlank()) {
                    val finalReason = if (reason == "Other") customReason else reason
                    onConfirm(petName, date, time, finalReason, notes, selectedVet, selectedOwner?.uid) 
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = PawGreen)) { Text(if (appointment == null) "Book Now" else "Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = PawMuted) } }
    )
}
