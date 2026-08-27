package com.zerlina.pawhealth.ui.screens.pets

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.storage.FirebaseStorage
import com.zerlina.pawhealth.models.Pet
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.PetViewModel

import com.zerlina.pawhealth.models.User
import com.zerlina.pawhealth.utils.PetData
import com.zerlina.pawhealth.viewmodels.OwnerViewModel
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.ui.components.SpeciesIcon
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPetScreen(
    navController: NavController,
    preSelectedOwnerId: String? = null,
    viewModel: PetViewModel = viewModel(),
    ownerViewModel: OwnerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()
    val owners by ownerViewModel.owners.collectAsState()
    val vets by ownerViewModel.vets.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    var petName by remember { mutableStateOf("") }
    var selectedSpecies by remember { mutableStateOf("") }
    var selectedBreed by remember { mutableStateOf("") }
    var customBreed by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("") }
    var selectedOwner by remember { mutableStateOf<com.zerlina.pawhealth.models.User?>(null) }
    var healthStatus by remember { mutableStateOf("Status pending") }
    var vetName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Dropdown states
    var speciesExpanded by remember { mutableStateOf(false) }
    var breedExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }
    var ownerExpanded by remember { mutableStateOf(false) }
    var healthExpanded by remember { mutableStateOf(false) }
    var vetExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser, owners, vets, preSelectedOwnerId) {
        if (currentUser?.role?.equals("owner", true) == true) {
            selectedOwner = currentUser
            if (vets.isEmpty()) ownerViewModel.fetchVets()
        } else {
            if (owners.isEmpty()) ownerViewModel.fetchOwners()
            if (preSelectedOwnerId != null && owners.isNotEmpty()) {
                selectedOwner = owners.find { it.uid == preSelectedOwnerId }
            }
            if (currentUser?.role?.equals("vet", true) == true && vetName.isBlank()) {
                vetName = currentUser?.fullName.orEmpty()
            }
        }
    }

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        selectedImageUri = uri
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Register Patient", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // PHOTO SELECTOR (Restored complexity)
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(35.dp))
                    .background(PawLightGreen)
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (selectedImageUri != null) {
                    AsyncImage(model = selectedImageUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        SpeciesIcon(species = selectedSpecies.ifBlank { "Other" }, size = 64.dp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Add Photo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PawGreen)
                    }
                }
            }

            // FORM SECTIONS
            PremiumFormSection(title = "Basic Info") {
                PremiumTextField(value = petName, onValueChange = { petName = it }, label = "Pet Name", placeholder = "e.g. Max")
                
                // Species Dropdown
                ExposedDropdownMenuBox(
                    expanded = speciesExpanded,
                    onExpandedChange = { speciesExpanded = !speciesExpanded }
                ) {
                    PremiumTextField(
                        value = selectedSpecies,
                        onValueChange = {},
                        label = "Species",
                        placeholder = "Select Species",
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = speciesExpanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = speciesExpanded,
                        onDismissRequest = { speciesExpanded = false }
                    ) {
                        PetData.speciesList.forEach { species ->
                            DropdownMenuItem(
                                text = { 
                                    val style = com.zerlina.pawhealth.ui.theme.petSpeciesStyle(species)
                                    Text(text = species, color = style.accent, fontWeight = FontWeight.Bold) 
                                },
                                onClick = {
                                    selectedSpecies = species
                                    selectedBreed = ""
                                    speciesExpanded = false
                                }
                            )
                        }
                    }
                }

                // Breed Dropdown (Linked)
                if (selectedSpecies.isNotBlank() && selectedSpecies != "Other") {
                    ExposedDropdownMenuBox(
                        expanded = breedExpanded,
                        onExpandedChange = { breedExpanded = !breedExpanded }
                    ) {
                        PremiumTextField(
                            value = selectedBreed,
                            onValueChange = {},
                            label = "Breed",
                            placeholder = "Select Breed",
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = breedExpanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = breedExpanded,
                            onDismissRequest = { breedExpanded = false }
                        ) {
                            PetData.breedsMap[selectedSpecies]?.forEach { breed ->
                                DropdownMenuItem(
                                    text = { Text(text = breed) },
                                    onClick = {
                                        selectedBreed = breed
                                        breedExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (selectedSpecies == "Other" || selectedBreed == "Other") {
                    PremiumTextField(value = customBreed, onValueChange = { customBreed = it }, label = "Specify Breed", placeholder = "Enter breed manually")
                }
            }

            PremiumFormSection(title = "Physical Details") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PremiumTextField(value = age, onValueChange = { age = it }, label = "Age", placeholder = "Years", modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    PremiumTextField(value = weight, onValueChange = { weight = it }, label = "Weight", placeholder = "kg", modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                
                // Gender Dropdown
                ExposedDropdownMenuBox(
                    expanded = genderExpanded,
                    onExpandedChange = { genderExpanded = !genderExpanded }
                ) {
                    PremiumTextField(
                        value = selectedGender,
                        onValueChange = {},
                        label = "Gender",
                        placeholder = "Select Gender",
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = genderExpanded,
                        onDismissRequest = { genderExpanded = false }
                    ) {
                        PetData.genders.forEach { gender ->
                            DropdownMenuItem(
                                text = { Text(text = gender) },
                                onClick = {
                                    selectedGender = gender
                                    genderExpanded = false
                                }
                            )
                        }
                    }
                }

                // Health Status (Only for Vets)
                if (currentUser?.role?.lowercase() == "vet") {
                    ExposedDropdownMenuBox(
                        expanded = healthExpanded,
                        onExpandedChange = { healthExpanded = !healthExpanded }
                    ) {
                        PremiumTextField(
                            value = healthStatus,
                            onValueChange = {},
                            label = "Initial Health Status",
                            placeholder = "Select status",
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(healthExpanded) },
                            modifier = Modifier.menuAnchor()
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
            }

            PremiumFormSection(title = "Ownership & Vet") {
                if (currentUser?.role?.equals("owner", true) == true) {
                    PremiumTextField(
                        value = currentUser?.fullName.orEmpty(),
                        onValueChange = {},
                        label = "Owner",
                        placeholder = "Your account name",
                        readOnly = true
                    )
                    Text(
                        text = "This pet will automatically be registered under your account.",
                        fontSize = 10.sp,
                        color = PawMuted
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Vet Dropdown for Owners
                    ExposedDropdownMenuBox(
                        expanded = vetExpanded,
                        onExpandedChange = { vetExpanded = !vetExpanded }
                    ) {
                        PremiumTextField(
                            value = vetName,
                            onValueChange = {},
                            label = "Assigned Veterinarian",
                            placeholder = "Select Primary Vet",
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(vetExpanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = vetExpanded,
                            onDismissRequest = { vetExpanded = false }
                        ) {
                            vets.forEach { vet ->
                                val vetFirstName = vet.fullName.split(" ").firstOrNull() ?: "Doctor"
                                val displayName = "Dr. $vetFirstName"
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(text = displayName, fontWeight = FontWeight.Bold)
                                            if (vet.specialization.isNotBlank()) {
                                                Text(
                                                    text = vet.specialization,
                                                    fontSize = 11.sp,
                                                    color = PawGreen
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        vetName = displayName
                                        vetExpanded = false
                                    }
                                )
                            }
                        }
                    }

                } else {
                    ExposedDropdownMenuBox(
                        expanded = ownerExpanded,
                        onExpandedChange = { ownerExpanded = !ownerExpanded }
                    ) {
                        PremiumTextField(
                            value = selectedOwner?.fullName ?: "",
                            onValueChange = {},
                            label = "Owner",
                            placeholder = "Select Pet Owner",
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(ownerExpanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = ownerExpanded,
                            onDismissRequest = { ownerExpanded = false }
                        ) {
                            owners.forEach { owner ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(owner.fullName, fontWeight = FontWeight.Bold)
                                            if (owner.username.isNotBlank()) Text("@${owner.username}", fontSize = 10.sp, color = PawMuted)
                                            Text(owner.email, fontSize = 10.sp, color = PawMuted)
                                        }
                                    },
                                    onClick = { selectedOwner = owner; ownerExpanded = false }
                                )
                            }
                        }
                    }
                    PremiumTextField(
                        value = vetName,
                        onValueChange = { vetName = it },
                        label = "Vet's Name",
                        placeholder = "e.g. Dr. Smith"
                    )
                }

                if (currentUser?.role?.equals("owner", true) == true) {
                    PremiumTextField(
                        value = vetName,
                        onValueChange = { vetName = it },
                        label = "Vet's Name",
                        placeholder = "Enter the clinic veterinarian if known"
                    )
                }

                PremiumTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Medical Notes",
                    placeholder = "Any specific details...",
                    singleLine = false
                )
            }

            Button(
                onClick = {
                    if (petName.isBlank() || selectedSpecies.isBlank() || selectedOwner == null) {
                        Toast.makeText(context, "Please fill required fields", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    
                    val finalBreed = if (selectedBreed == "Other" || selectedSpecies == "Other") customBreed else selectedBreed
                    val pet = Pet(
                        name = petName,
                        species = selectedSpecies,
                        breed = finalBreed,
                        age = age,
                        weight = weight,
                        gender = selectedGender,
                        healthStatus = healthStatus,
                        ownerId = selectedOwner!!.uid,
                        ownerName = selectedOwner!!.fullName,
                        vetName = vetName,
                        notes = notes
                    )

                    if (selectedImageUri != null) {
                        uploadImageAndSavePet(selectedImageUri!!, pet, viewModel, context) { navController.popBackStack() }
                    } else {
                        viewModel.addPet(pet, context) { navController.popBackStack() }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PawDarkGreen),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(text = "REGISTER PATIENT", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun PremiumFormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PawGreen, modifier = Modifier.padding(start = 12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                content()
            }
        }
    }
}

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    readOnly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = keyboardOptions,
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

private fun uploadImageAndSavePet(uri: Uri, pet: Pet, viewModel: PetViewModel, context: android.content.Context, onSuccess: () -> Unit) {
    val storageRef = FirebaseStorage.getInstance().getReference("pet_images/${System.currentTimeMillis()}.jpg")
    storageRef.putFile(uri).addOnSuccessListener {
        storageRef.downloadUrl.addOnSuccessListener { dUri ->
            viewModel.addPet(pet.copy(imageUrl = dUri.toString()), context, onSuccess)
        }
    }.addOnFailureListener {
        Toast.makeText(context, "Upload failed", Toast.LENGTH_SHORT).show()
    }
}
