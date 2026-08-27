package com.zerlina.pawhealth.ui.screens.vaccinations

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.zerlina.pawhealth.ui.components.PawEmptyState
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.components.PetAnimation
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.utils.NotificationHelper
import com.zerlina.pawhealth.utils.PetData
import com.zerlina.pawhealth.viewmodels.HealthViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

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
    val isLoading by healthViewModel.isLoading.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var preselectedVaccine by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun refresh() {
        petViewModel.fetchPetById(petId)
        healthViewModel.fetchVaccinations(petId)
    }

    LaunchedEffect(petId) {
        refresh()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val ageYears = pet?.age?.toDoubleOrNull() ?: 0.0
    val recommended = PetData.recommendedVaccines(pet?.species.orEmpty(), ageYears)
    val administered = vaccinations.filter { it.status.equals("Administered", true) }
    val pending = vaccinations.filter { it.status.equals("Pending", true) }
    val overdue = vaccinations.filter { it.status.equals("Overdue", true) }
    val receivedNames = administered.map { it.name.lowercase().trim() }.toSet()
    val dueRecommendations = recommended.filterNot { recommendation ->
        receivedNames.any { received ->
            received == recommendation.lowercase().trim() || received.contains(recommendation.lowercase().trim())
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Vaccination Plan", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { preselectedVaccine = ""; showAddDialog = true },
                containerColor = PawGreen,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Record vaccination")
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { refresh() },
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Box(Modifier.fillMaxSize()) {
                if (isLoading && vaccinations.isEmpty() && pet == null) {
                    PawLoadingIndicator(message = "Loading vaccination plan...")
                } else if (pet == null && !isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Pet data not found. Swipe down to refresh.")
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(26.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(62.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
                                        pet?.let { PetAnimation(it.species, it.breed, PawAmber, 42.dp) }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "${pet?.species ?: "Pet"} • ${pet?.age ?: "0"} years", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = "Vaccination recommendations are filtered using this pet's species and age.", fontSize = 11.sp, color = PawMuted)
                                    }
                                }
                            }
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                VaccineSummary(number = dueRecommendations.size, label = "Due", color = PawAmber, background = PawLightAmber, modifier = Modifier.weight(1f))
                                VaccineSummary(number = pending.size, label = "Pending", color = PawBlue, background = PawLightBlue, modifier = Modifier.weight(1f))
                                VaccineSummary(number = overdue.size, label = "Overdue", color = PawRed, background = PawLightRed, modifier = Modifier.weight(1f))
                                VaccineSummary(number = administered.size, label = "Given", color = PawGreen, background = PawLightGreen, modifier = Modifier.weight(1f))
                            }
                        }

                        item { Text(text = "Recommended Vaccines", fontSize = 19.sp, fontWeight = FontWeight.Bold) }

                        if (dueRecommendations.isEmpty()) {
                            item { NoVaccinesDueCard() }
                        } else {
                            items(dueRecommendations) { vaccineName ->
                                RecommendedVaccineCard(name = vaccineName, onAddClick = { preselectedVaccine = vaccineName; showAddDialog = true })
                            }
                        }

                        if (pending.isNotEmpty()) {
                            item { Text(text = "Scheduled / Pending", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PawBlue) }
                            items(pending) { vaccination -> PremiumVaccinationCard(vaccination) }
                        }

                        if (overdue.isNotEmpty()) {
                            item { Text(text = "Needs Attention", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PawRed) }
                            items(overdue) { vaccination -> PremiumVaccinationCard(vaccination) }
                        }

                        item { Text(text = "Vaccination History", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PawGreen) }

                        if (administered.isEmpty()) {
                            item { 
                                pet?.let { 
                                    PawEmptyState(
                                        icon = Icons.Default.History,
                                        title = "No history recorded",
                                        description = "Start recording vaccines for ${it.name} to see them here.",
                                        modifier = Modifier.fillMaxWidth().height(200.dp)
                                    )
                                }
                            }
                        } else {
                            items(administered) { vaccination -> PremiumVaccinationCard(vaccination) }
                        }

                        item {
                            Text(text = "Schedule templates are planning aids only. The veterinarian should confirm the appropriate vaccine and timing for each patient.", fontSize = 10.sp, color = PawMuted, modifier = Modifier.padding(top = 6.dp))
                        }
                        item { Spacer(modifier = Modifier.height(70.dp)) }
                    }
                }
            }
        }
    }

    if (showAddDialog && pet != null) {
        AddVaccinationDialog(
            recommended = dueRecommendations.ifEmpty { recommended },
            initialName = preselectedVaccine,
            petSpecies = pet!!.species,
            petAge = ageYears,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, date, due, status ->
                if (name.isBlank()) {
                    Toast.makeText(context, "Please select or enter a vaccine.", Toast.LENGTH_SHORT).show()
                    return@AddVaccinationDialog
                }
                val finalDueDate = if (status.equals("Administered", true) && due.isBlank()) {
                    calculateNextDueDate(date, pet!!.species, ageYears, name)
                } else due

                val vaccination = Vaccination(petId = petId, name = name, dateAdministered = if (status.equals("Administered", true)) date else "", dueDate = finalDueDate, status = status)
                healthViewModel.addVaccination(vaccination, context)
                
                if (status.equals("Administered", true)) {
                    NotificationHelper.showNotification(context, "Vaccination Recorded", "$name for ${pet!!.name} has been recorded.")
                    if (finalDueDate.isNotBlank()) {
                        NotificationHelper.scheduleVaccinationReminder(context, petId, pet!!.name, name, finalDueDate)
                    }
                    Toast.makeText(context, "Vaccination recorded. Next due: $finalDueDate", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Vaccination scheduled.", Toast.LENGTH_SHORT).show()
                }
                showAddDialog = false
            }
        )
    }
}


@Composable
private fun VaccineSummary(number: Int, label: String, color: Color, background: Color, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = background)) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = number.toString(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PawMuted)
        }
    }
}

@Composable
fun RecommendedVaccineCard(name: String, onAddClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = PawLightAmber.copy(alpha = 0.62f))) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(46.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Default.Vaccines, contentDescription = null, tint = PawAmber)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, fontWeight = FontWeight.Bold)
                Text(text = "Not recorded as administered", fontSize = 10.sp, color = PawMuted)
            }
            TextButton(onClick = onAddClick) {
                Text(text = "RECORD", color = PawAmber, fontWeight = FontWeight.ExtraBold)
            }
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

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = bg, shape = CircleShape, modifier = Modifier.size(52.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Vaccines, contentDescription = null, tint = color)
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = vaccination.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(text = "Status: ${vaccination.status}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                if (vaccination.dateAdministered.isNotBlank()) {
                    Text(text = "Given: ${vaccination.dateAdministered}", fontSize = 11.sp, color = PawMuted)
                }
                if (vaccination.dueDate.isNotBlank()) {
                    Text(text = "Next due: ${vaccination.dueDate}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (vaccination.status.equals("Overdue", true)) PawRed else PawMuted)
                }
            }
        }
    }
}

@Composable
private fun NoVaccinesDueCard() {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = PawLightGreen)) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Verified, contentDescription = null, tint = PawGreen, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = "Nothing outstanding", fontWeight = FontWeight.Bold, color = PawGreen)
                Text(text = "All currently recommended vaccines are recorded.", fontSize = 11.sp, color = PawMuted)
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard(petName: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Default.History, contentDescription = null, tint = PawMuted.copy(alpha = 0.5f), modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "No administered vaccines yet", fontWeight = FontWeight.Bold)
            Text(text = "Recorded vaccinations for $petName will appear here.", fontSize = 11.sp, color = PawMuted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVaccinationDialog(
    recommended: List<String>,
    initialName: String = "",
    petSpecies: String = "",
    petAge: Double = 0.0,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    val sdf = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()) }
    var name by remember(initialName) { mutableStateOf(initialName) }
    var date by remember { mutableStateOf(sdf.format(java.util.Date())) }
    var due by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Administered") }
    
    var vaccineExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Record Vaccination", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text("For $petSpecies • Age: ${"%.1f".format(petAge)} yrs", fontSize = 11.sp, color = PawMuted)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = vaccineExpanded,
                    onExpandedChange = { vaccineExpanded = !vaccineExpanded }
                ) {
                    PremiumTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Vaccine Name",
                        placeholder = "Select or type vaccine",
                        modifier = Modifier.menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(vaccineExpanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = vaccineExpanded,
                        onDismissRequest = { vaccineExpanded = false }
                    ) {
                        recommended.forEach { vaccine ->
                            DropdownMenuItem(
                                text = { Text(vaccine) },
                                onClick = { name = vaccine; vaccineExpanded = false }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded }
                ) {
                    PremiumTextField(
                        value = status,
                        onValueChange = {},
                        label = "Record Status",
                        placeholder = "Select Status",
                        readOnly = true,
                        modifier = Modifier.menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusExpanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        listOf("Administered", "Pending", "Overdue").forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt) },
                                onClick = { status = opt; statusExpanded = false }
                            )
                        }
                    }
                }

                PremiumTextField(value = date, onValueChange = { date = it }, label = "Date (YYYY-MM-DD)", placeholder = "e.g. 2024-08-26")
                PremiumTextField(value = due, onValueChange = { due = it }, label = "Next Due Date (Optional)", placeholder = "Leave blank for auto-calc")
                
                Text(text = "If left blank, Paw Health will estimate the next dose based on standard protocols.", fontSize = 10.sp, color = PawMuted, lineHeight = 14.sp)
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onConfirm(name, date, due, status) }, colors = ButtonDefaults.buttonColors(containerColor = PawGreen), shape = RoundedCornerShape(12.dp)) {
                Text("SAVE RECORD", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = PawMuted) }
        },
        shape = RoundedCornerShape(28.dp)
    )
}

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = { Text(placeholder, fontSize = 12.sp) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        readOnly = readOnly,
        trailingIcon = trailingIcon,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PawGreen,
            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedLabelColor = PawGreen
        )
    )
}

private fun calculateNextDueDate(administeredDate: String, species: String, ageYears: Double, vaccineName: String): String {
    return try {
        val date = LocalDate.parse(administeredDate, DateTimeFormatter.ISO_LOCAL_DATE)
        val monthsToAdd = when {
            ageYears < 1.0 -> 3
            vaccineName.contains("rabies", true) -> 12
            else -> 12
        }
        date.plusMonths(monthsToAdd.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (exception: DateTimeParseException) { "" }
}
