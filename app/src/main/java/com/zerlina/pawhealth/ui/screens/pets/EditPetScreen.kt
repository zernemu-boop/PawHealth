package com.zerlina.pawhealth.ui.screens.pets

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.navigation.NavController
import com.zerlina.pawhealth.models.Pet
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel
import com.zerlina.pawhealth.utils.PetData
import com.zerlina.pawhealth.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPetScreen(
    petId: String,
    navController: NavController,
    viewModel: PetViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()
    val pet by viewModel.selectedPet.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var petName by remember { mutableStateOf("") }
    var selectedSpecies by remember { mutableStateOf("") }
    var selectedBreed by remember { mutableStateOf("") }
    var customBreed by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var healthStatus by remember { mutableStateOf("") }
    var ownerId by remember { mutableStateOf("") }
    var vetName by remember { mutableStateOf("") }
    var vetIdState by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    // Dropdown states
    var speciesExpanded by remember { mutableStateOf(false) }
    var breedExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }
    var healthExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(petId) {
        viewModel.fetchPetById(petId)
    }

    LaunchedEffect(pet) {
        pet?.let {
            petName = it.name
            selectedSpecies = it.species
            selectedBreed = it.breed
            age = it.age
            weight = it.weight
            gender = it.gender
            healthStatus = it.healthStatus
            ownerId = it.ownerId
            vetName = it.vetName
            vetIdState = it.vetId
            notes = it.notes
            imageUrl = it.imageUrl
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Edit Patient", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (pet == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Patient not found")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // PHOTO PLACEHOLDER
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(PawLightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    com.zerlina.pawhealth.ui.components.SpeciesIcon(species = selectedSpecies.ifBlank { "Other" }, size = 64.dp)
                }

                Text(text = "Update Information", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PawText)

                OutlinedTextField(value = petName, onValueChange = { petName = it }, label = { Text("Pet Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                
                // Species Dropdown
                ExposedDropdownMenuBox(
                    expanded = speciesExpanded,
                    onExpandedChange = { speciesExpanded = !speciesExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedSpecies,
                        onValueChange = {},
                        label = { Text("Species") },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = speciesExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = speciesExpanded,
                        onDismissRequest = { speciesExpanded = false }
                    ) {
                        PetData.speciesList.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s) },
                                onClick = {
                                    selectedSpecies = s
                                    selectedBreed = ""
                                    speciesExpanded = false
                                }
                            )
                        }
                    }
                }

                // Breed Dropdown
                ExposedDropdownMenuBox(
                    expanded = breedExpanded,
                    onExpandedChange = { breedExpanded = !breedExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedBreed,
                        onValueChange = {},
                        label = { Text("Breed") },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = breedExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = breedExpanded,
                        onDismissRequest = { breedExpanded = false }
                    ) {
                        PetData.breedsMap[selectedSpecies]?.forEach { b ->
                            DropdownMenuItem(
                                text = { Text(b) },
                                onClick = {
                                    selectedBreed = b
                                    breedExpanded = false
                                }
                            )
                        }
                    }
                }

                if (selectedSpecies == "Other" || selectedBreed == "Other") {
                    OutlinedTextField(value = customBreed, onValueChange = { customBreed = it }, label = { Text("Specify Breed") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }

                // Gender Dropdown
                ExposedDropdownMenuBox(
                    expanded = genderExpanded,
                    onExpandedChange = { genderExpanded = !genderExpanded }
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        label = { Text("Gender") },
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = genderExpanded,
                        onDismissRequest = { genderExpanded = false }
                    ) {
                        PetData.genders.forEach { g ->
                            DropdownMenuItem(
                                text = { Text(g) },
                                onClick = {
                                    gender = g
                                    genderExpanded = false
                                }
                            )
                        }
                    }
                }

                // Health Status Dropdown (Only for Vets)
                if (currentUser?.role?.lowercase() == "vet") {
                    ExposedDropdownMenuBox(
                        expanded = healthExpanded,
                        onExpandedChange = { healthExpanded = !healthExpanded }
                    ) {
                        OutlinedTextField(
                            value = healthStatus,
                            onValueChange = {},
                            label = { Text("Health Status") },
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = healthExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PawGreen,
                                focusedLabelColor = PawGreen
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = healthExpanded,
                            onDismissRequest = { healthExpanded = false }
                        ) {
                            listOf("Healthy", "Recovering", "Needs attention", "Critical", "Status pending").forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status) },
                                    onClick = {
                                        healthStatus = status
                                        healthExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Health Notes") }, modifier = Modifier.fillMaxWidth(), minLines = 3, shape = RoundedCornerShape(12.dp))

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val finalBreed = if (selectedBreed == "Other" || selectedSpecies == "Other") customBreed else selectedBreed
                        val updatedPet = pet!!.copy(
                            name = petName,
                            species = selectedSpecies,
                            breed = finalBreed,
                            age = age,
                            weight = weight,
                            gender = gender,
                            healthStatus = healthStatus,
                            vetName = vetName,
                            vetId = vetIdState,
                            notes = notes
                        )
                        
                        viewModel.updatePet(updatedPet, context) { navController.popBackStack() }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PawDarkGreen),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(text = "UPDATE PATIENT", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
