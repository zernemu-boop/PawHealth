package com.zerlina.pawhealth.ui.screens.vaccinations

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.zerlina.pawhealth.models.Vaccination
import com.zerlina.pawhealth.ui.components.PetAnimation
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.utils.PetData
import com.zerlina.pawhealth.utils.NotificationHelper
import com.zerlina.pawhealth.viewmodels.HealthViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaccinationScreen(
    petId: String,
    navController: NavController,
    healthViewModel: HealthViewModel = viewModel(),
    petViewModel: PetViewModel = viewModel()
) {
    val context = LocalContext.current
    val pet by petViewModel.selectedPet.collectAsState()
    val vaccinations by healthViewModel.vaccinations.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var preselectedVaccine by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(petId) {
        petViewModel.fetchPetById(petId)
        healthViewModel.fetchVaccinations(petId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val ageYears = pet?.age?.toDoubleOrNull() ?: 0.0
    val recommended = PetData.recommendedVaccines(pet?.species.orEmpty(), ageYears)
    val administered = vaccinations.filter { it.status.equals("Administered", true) }
    val pending = vaccinations.filter { !it.status.equals("Administered", true) }
    val receivedNames = administered.map { it.name.lowercase().trim() }.toSet()
    val dueRecommendations = recommended.filterNot { rec ->
        receivedNames.any { received -> received == rec.lowercase().trim() || received.contains(rec.lowercase().trim()) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Vaccination Plan", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(pet?.name ?: "Loading patient…", fontSize = 12.sp, color = PawMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { preselectedVaccine = ""; showAddDialog = true },
                containerColor = PawGreen,
                contentColor = Color.White
            ) { Icon(Icons.Default.Add, contentDescription = "Record vaccination") }
        }
    ) { padding ->
        if (pet == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PawGreen)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(containerColor = PawLightAmber.copy(alpha = 0.75f))
                    ) {
                        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(62.dp).clip(CircleShape).then(Modifier), contentAlignment = Alignment.Center) {
                                PetAnimation(pet!!.species, pet!!.breed, PawAmber, 42.dp)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${pet!!.species} • ${pet!!.age.ifBlank { "Age not set" }} years", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                Text("Recommendations are filtered for this pet's species and age.", fontSize = 11.sp, color = PawMuted)
                            }
                        }
                    }
                }

                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Vaccines Yet To Receive", fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Badge(containerColor = if (dueRecommendations.isEmpty()) PawLightGreen else PawLightAmber) {
                            Text("${dueRecommendations.size}", color = if (dueRecommendations.isEmpty()) PawGreen else PawAmber)
                        }
                    }
                }

                if (dueRecommendations.isEmpty()) {
                    item { NoVaccinesDueCard() }
                } else {
                    items(dueRecommendations) { vaccineName ->
                        RecommendedVaccineCard(vaccineName) {
                            preselectedVaccine = vaccineName
                            showAddDialog = true
                        }
                    }
                }

                if (pending.isNotEmpty()) {
                    item {
                        Text("Scheduled / Pending", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PawBlue)
                    }
                    items(pending) { vaccination ->
                        PremiumVaccinationCard(vaccination)
                    }
                }

                item {
                    Text("Vaccination History", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PawGreen)
                }

                if (administered.isEmpty()) {
                    item { EmptyHistoryCard(pet!!.name) }
                } else {
                    items(administered) { vaccination -> PremiumVaccinationCard(vaccination) }
                }

                item {
                    Text(
                        "Schedule templates are for record planning only. Your veterinarian should confirm the actual vaccine and timing.",
                        fontSize = 10.sp,
                        color = PawMuted,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }

    if (showAddDialog && pet != null) {
        AddVaccinationDialog(
            recommended = dueRecommendations.ifEmpty { recommended },
            initialName = preselectedVaccine,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, date, due, status ->
                if (name.isBlank()) return@AddVaccinationDialog
                healthViewModel.addVaccination(
                    Vaccination(
                        petId = petId,
                        name = name,
                        dateAdministered = if (status == "Administered") date else "",
                        dueDate = due,
                        status = status
                    ),
                    context
                )
                if (status == "Administered") {
                    NotificationHelper.showNotification(context, "Vaccination Added", "$name for ${pet!!.name} has been recorded.")
                } else {
                    Toast.makeText(context, "Vaccination scheduled", Toast.LENGTH_SHORT).show()
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
fun RecommendedVaccineCard(name: String, onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PawLightAmber.copy(alpha = 0.62f))
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(CircleShape).then(Modifier), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Vaccines, contentDescription = null, tint = PawAmber)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text("Not recorded as administered", fontSize = 10.sp, color = PawMuted)
            }
            TextButton(onClick = onAddClick) { Text("RECORD", color = PawAmber, fontWeight = FontWeight.ExtraBold) }
        }
    }
}

@Composable
fun PremiumVaccinationCard(vaccination: Vaccination) {
    val administered = vaccination.status.equals("Administered", true)
    val color = when {
        administered -> PawGreen
        vaccination.status.equals("Overdue", true) -> PawRed
        else -> PawBlue
    }
    val bg = when {
        administered -> PawLightGreen
        vaccination.status.equals("Overdue", true) -> PawLightRed
        else -> PawLightBlue
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(CircleShape).then(Modifier), contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxSize().clip(CircleShape).then(Modifier), contentAlignment = Alignment.Center) {
                    Surface(color = bg, shape = CircleShape) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.Vaccines, null, tint = color) } }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(vaccination.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text("Status: ${vaccination.status}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                if (vaccination.dateAdministered.isNotBlank()) Text("Given: ${vaccination.dateAdministered}", fontSize = 11.sp, color = PawMuted)
                if (vaccination.dueDate.isNotBlank()) Text("Next due: ${vaccination.dueDate}", fontSize = 11.sp, color = PawMuted)
            }
        }
    }
}

@Composable
private fun NoVaccinesDueCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PawLightGreen)
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Verified, null, tint = PawGreen, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Nothing outstanding", fontWeight = FontWeight.Bold, color = PawGreen)
                Text("All recommended vaccines are already recorded as administered.", fontSize = 11.sp, color = PawMuted)
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard(petName: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.History, null, tint = PawMuted.copy(alpha = 0.5f), modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(8.dp))
            Text("No administered vaccines yet", fontWeight = FontWeight.Bold)
            Text("Recorded vaccinations for $petName will appear here.", fontSize = 11.sp, color = PawMuted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVaccinationDialog(
    recommended: List<String>,
    initialName: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var date by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Administered") }
    var vaccineExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Vaccination") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(expanded = vaccineExpanded, onExpandedChange = { vaccineExpanded = !vaccineExpanded }) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Vaccine") },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(vaccineExpanded) }
                    )
                    ExposedDropdownMenu(expanded = vaccineExpanded, onDismissRequest = { vaccineExpanded = false }) {
                        recommended.forEach { rec ->
                            DropdownMenuItem(text = { Text(rec) }, onClick = { name = rec; vaccineExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = !statusExpanded }) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Record status") },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusExpanded) }
                    )
                    ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                        listOf("Administered", "Pending", "Overdue").forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { status = option; statusExpanded = false })
                        }
                    }
                }
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date given (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("Next due (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
            }
        },
        confirmButton = { Button(onClick = { onConfirm(name, date, due, status) }, colors = ButtonDefaults.buttonColors(containerColor = PawGreen)) { Text("SAVE") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = PawMuted) } }
    )
}
