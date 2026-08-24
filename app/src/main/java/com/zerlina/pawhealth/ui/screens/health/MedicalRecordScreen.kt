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
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(petId) {
        petViewModel.fetchPetById(petId)
        healthViewModel.fetchMedicalRecords(petId)
        healthViewModel.fetchVaccinations(petId)
    }

    val administered = vaccinations.filter { it.status.equals("Administered", true) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Health Records", fontSize = 20.sp, fontWeight = FontWeight.Bold)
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
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = PawGreen, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "Add health record")
            }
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
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        HealthStatCard("Visits", records.size.toString(), Icons.Default.MedicalServices, PawBlue, Modifier.weight(1f))
                        HealthStatCard("Vaccines Given", administered.size.toString(), Icons.Default.Vaccines, PawGreen, Modifier.weight(1f))
                    }
                }

                item { Text("Clinical Visits", fontSize = 19.sp, fontWeight = FontWeight.Bold) }

                if (records.isEmpty()) {
                    item { EmptyStateRecords(pet!!.name) }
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

    if (showAddDialog && pet != null) {
        AddMedicalRecordDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { date, symptoms, diagnosis, medication, treatment, vet ->
                healthViewModel.addMedicalRecord(
                    MedicalRecord(
                        petId = petId,
                        date = date,
                        symptoms = symptoms,
                        diagnosis = diagnosis,
                        medication = medication,
                        treatment = treatment,
                        vetName = vet
                    ), context
                )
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
                    Surface(color = PawLightBlue, shape = CircleShape) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Default.HealthAndSafety, null, tint = PawBlue) } }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(record.diagnosis.ifBlank { "Clinical visit" }, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(record.date.ifBlank { "Date not recorded" }, fontSize = 11.sp, color = PawMuted)
                }
                if (record.vetName.isNotBlank()) Text("Dr. ${record.vetName}", fontSize = 10.sp, color = PawMuted)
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
fun AddMedicalRecordDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String, String, String) -> Unit) {
    var date by remember { mutableStateOf("") }
    var symptoms by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var medication by remember { mutableStateOf("") }
    var treatment by remember { mutableStateOf("") }
    var vet by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Clinical Visit") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("Date (YYYY-MM-DD)", date) { value: String -> date = value },
                    Triple("Symptoms", symptoms) { value: String -> symptoms = value },
                    Triple("Diagnosis", diagnosis) { value: String -> diagnosis = value },
                    Triple("Medication", medication) { value: String -> medication = value },
                    Triple("Treatment", treatment) { value: String -> treatment = value },
                    Triple("Veterinarian", vet) { value: String -> vet = value }
                ).forEach { (label, value, setter) ->
                    OutlinedTextField(value = value, onValueChange = setter, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                }
            }
        },
        confirmButton = { Button(onClick = { if (diagnosis.isNotBlank()) onConfirm(date, symptoms, diagnosis, medication, treatment, vet) }, colors = ButtonDefaults.buttonColors(containerColor = PawGreen)) { Text("SAVE") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = PawMuted) } }
    )
}
