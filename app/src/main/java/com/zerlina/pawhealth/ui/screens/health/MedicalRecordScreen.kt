package com.zerlina.pawhealth.ui.screens.health

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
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
import com.zerlina.pawhealth.models.MedicalRecord
import com.zerlina.pawhealth.ui.components.PawEmptyState
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.screens.vaccinations.PremiumVaccinationCard
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.HealthViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalRecordScreen(
    petId: String,
    navController: NavController,
    healthViewModel: HealthViewModel = viewModel(),
    petViewModel: PetViewModel = viewModel()
) {
    val context = LocalContext.current
    val pet by petViewModel.selectedPet.collectAsState()
    val records by healthViewModel.medicalRecords.collectAsState()
    val vaccinations by healthViewModel.vaccinations.collectAsState()
    val isLoading by healthViewModel.isLoading.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    fun refresh() {
        petViewModel.fetchPetById(petId)
        healthViewModel.fetchMedicalRecords(petId)
        healthViewModel.fetchVaccinations(petId)
    }

    LaunchedEffect(petId) {
        refresh()
    }

    val administered = vaccinations.filter { it.status.equals("Administered", true) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text("Health Records", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = PawGreen, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "Add health record")
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { refresh() },
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Box(Modifier.fillMaxSize()) {
                if (isLoading && records.isEmpty() && pet == null) {
                    PawLoadingIndicator(message = "Fetching medical history...")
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
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                HealthStatCard("Visits", records.size.toString(), Icons.Default.MedicalServices, PawBlue, Modifier.weight(1f))
                                HealthStatCard("Vaccines Given", administered.size.toString(), Icons.Default.Vaccines, PawGreen, Modifier.weight(1f))
                            }
                        }

                        item { Text("Clinical Visits", fontSize = 19.sp, fontWeight = FontWeight.Bold) }

                        if (records.isEmpty()) {
                            item { 
                                PawEmptyState(
                                    icon = Icons.AutoMirrored.Filled.Assignment,
                                    title = "No clinical visits yet",
                                    description = "Health history for ${pet?.name ?: "this pet"} will appear here.",
                                    actionText = "ADD RECORD",
                                    onActionClick = { showAddDialog = true },
                                    modifier = Modifier.fillMaxWidth().height(250.dp)
                                )
                            }
                        } else {
                            items(records) { record -> MedicalRecordCard(record) }
                        }

                        item {
                            Text("Vaccines Given", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PawGreen, modifier = Modifier.padding(top = 8.dp))
                        }

                        if (administered.isEmpty()) {
                            item {
                                Text("No vaccines have been marked as administered yet. Use Vaccinations to record them.", fontSize = 12.sp, color = PawMuted)
                            }
                        } else {
                            items(administered) { vaccination -> PremiumVaccinationCard(vaccination) }
                        }

                        item {
                            Text("This page is the pet's health timeline: clinical visits plus every vaccine recorded as given.", fontSize = 10.sp, color = PawMuted)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog && pet != null) {
        AddMedicalRecordDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { date, symptoms, diagnosis, medication, treatment, vet, notes ->
                healthViewModel.addMedicalRecord(
                    MedicalRecord(
                        petId = petId,
                        date = date,
                        symptoms = symptoms,
                        diagnosis = diagnosis,
                        medication = medication,
                        treatment = treatment,
                        vetName = vet,
                        notes = notes
                    ), context
                ) {
                    refresh()
                }
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun HealthStatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier) {
    Card(modifier = modifier.height(105.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f))) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = color)
                Spacer(Modifier.width(5.dp))
                Text(title, fontSize = 11.sp, color = PawMuted, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

@Composable
fun MedicalRecordCard(record: MedicalRecord) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(38.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.HealthAndSafety, null, tint = MaterialTheme.colorScheme.primary) } }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(record.diagnosis.ifBlank { "Clinical visit" }, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(record.date.ifBlank { "Date not recorded" }, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (record.vetName.isNotBlank()) Text("Dr. ${record.vetName}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            RecordField("Symptoms", record.symptoms)
            RecordField("Medication", record.medication)
            RecordField("Treatment", record.treatment)
            RecordField("Notes", record.notes)
        }
    }
}

@Composable
fun RecordField(label: String, value: String) {
    if (value.isNotBlank()) {
        Column(Modifier.padding(vertical = 3.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PawGreen)
            Text(value, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun EmptyStateRecords(petName: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.AutoMirrored.Filled.Assignment, null, modifier = Modifier.size(52.dp), tint = PawMuted.copy(alpha = 0.4f))
            Spacer(Modifier.height(10.dp))
            Text("No clinical visits yet", fontWeight = FontWeight.Bold)
            Text("Health history for $petName will appear here.", fontSize = 12.sp, color = PawMuted)
        }
    }
}

@Composable
fun AddMedicalRecordDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String, String, String, String) -> Unit) {
    val sdf = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()) }
    var date by remember { mutableStateOf(sdf.format(java.util.Date())) }
    var symptoms by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var medication by remember { mutableStateOf("") }
    var treatment by remember { mutableStateOf("") }
    var vet by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Add Clinical Visit", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text("Document the patient's symptoms and diagnosis", fontSize = 11.sp, color = PawMuted)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                MedicalFormSection(title = "Clinical Details") {
                    PremiumTextField(value = date, onValueChange = { date = it }, label = "Visit Date", placeholder = "YYYY-MM-DD")
                    PremiumTextField(value = symptoms, onValueChange = { symptoms = it }, label = "Observed Symptoms", placeholder = "e.g. Fever, coughing", singleLine = false)
                    PremiumTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = "Final Diagnosis", placeholder = "e.g. Kennel cough")
                }
                
                MedicalFormSection(title = "Treatment Plan") {
                    PremiumTextField(value = medication, onValueChange = { medication = it }, label = "Prescribed Medication", placeholder = "e.g. Amoxicillin")
                    PremiumTextField(value = treatment, onValueChange = { treatment = it }, label = "Treatment Administered", placeholder = "e.g. IV Fluids", singleLine = false)
                    PremiumTextField(value = vet, onValueChange = { vet = it }, label = "Veterinarian", placeholder = "Doctor's name")
                    PremiumTextField(value = notes, onValueChange = { notes = it }, label = "Internal Notes", placeholder = "Private notes...", singleLine = false)
                }
            }
        },
        confirmButton = { 
            Button(
                onClick = { if (diagnosis.isNotBlank()) onConfirm(date, symptoms, diagnosis, medication, treatment, vet, notes) }, 
                colors = ButtonDefaults.buttonColors(containerColor = PawGreen),
                shape = RoundedCornerShape(12.dp)
            ) { 
                Text("SAVE VISIT", fontWeight = FontWeight.Bold) 
            } 
        },
        dismissButton = { 
            TextButton(onClick = onDismiss) { 
                Text("CANCEL", color = PawMuted) 
            } 
        },
        shape = RoundedCornerShape(28.dp)
    )
}

@Composable
fun MedicalFormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PawGreen)
        content()
    }
}

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = { Text(placeholder, fontSize = 12.sp) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PawGreen,
            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedLabelColor = PawGreen
        )
    )
}
