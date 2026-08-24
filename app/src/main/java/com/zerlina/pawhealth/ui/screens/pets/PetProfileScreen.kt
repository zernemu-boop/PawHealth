package com.zerlina.pawhealth.ui.screens.pets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.zerlina.pawhealth.models.Pet
import com.google.firebase.database.FirebaseDatabase
import com.zerlina.pawhealth.navigation.ROUT_VACCINATIONS
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.PetViewModel

import com.zerlina.pawhealth.ui.components.PetAnimation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetProfileScreen(
    petId: String,
    navController: NavController,
    viewModel: PetViewModel = viewModel()
) {
    val context = LocalContext.current
    val pet by viewModel.selectedPet.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var resolvedOwnerName by remember { mutableStateOf("") }

    LaunchedEffect(pet?.ownerId, pet?.ownerName) {
        val ownerId = pet?.ownerId.orEmpty()
        if (pet?.ownerName.isNullOrBlank() && ownerId.isNotBlank()) {
            FirebaseDatabase.getInstance().getReference("users").child(ownerId).get()
                .addOnSuccessListener { snapshot ->
                    resolvedOwnerName = snapshot.getValue(com.zerlina.pawhealth.models.User::class.java)?.fullName.orEmpty()
                }
        } else {
            resolvedOwnerName = pet?.ownerName.orEmpty()
        }
    }

    LaunchedEffect(petId) {
        viewModel.fetchPetById(petId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Patient Profile", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading && pet == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PawGreen)
            } else if (pet != null) {
                // Compose delegated state remains nullable at the call site, so keep a
                // stable non-null reference for the rest of this branch.
                val currentPet = pet!!

                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    PremiumPetHeader(currentPet)
                    
                    Text(text = "Information", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    PetDetailCard(currentPet)
                    
                    Text(text = "Medical Identity", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    MedicalIdentityCard(currentPet)
                    
                    Text(text = "Responsible Owner", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    PremiumOwnerLink(currentPet.ownerId, resolvedOwnerName, navController)

                    Text(text = "Health & Records", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    PremiumHealthSection(currentPet, navController)
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { navController.navigate("edit_pet/$petId") },
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PawBlue)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "EDIT", fontWeight = FontWeight.Bold)
                        }
                        
                        Button(
                            onClick = {
                                viewModel.deletePet(petId, context)
                                navController.popBackStack()
                            },
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PawRed)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "DELETE", fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(30.dp))
                }
            } else if (!isLoading) {
                Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.ErrorOutline, contentDescription = null, tint = PawRed, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Patient not found", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { viewModel.fetchPets() }) {
                        Text("RETRY", color = PawGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumPetHeader(pet: Pet) {
    val speciesStyle = petSpeciesStyle(pet.species)
    val gradientEnd = speciesStyle.accent.copy(alpha = 0.78f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(PawDarkGreen, gradientEnd)
                    )
                )
                .padding(26.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 35.dp, y = (-45).dp)
                    .background(Color.White.copy(alpha = 0.07f), CircleShape)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    PetAnimation(
                        species = pet.species,
                        breed = pet.breed,
                        tint = Color.White,
                        size = 56.dp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = pet.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${pet.species} • ${pet.breed.ifBlank { "Breed not specified" }}",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )

                if (pet.ownerName.isNotBlank()) {
                    Text(
                        text = "By ${pet.ownerName}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = speciesStyle.label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun PetDetailCard(pet: Pet) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailRow(label = "Age", value = "${pet.age} Years")
            DetailRow(label = "Gender", value = pet.gender)
            DetailRow(label = "Weight", value = "${pet.weight} kg")
            DetailRow(label = "Notes", value = pet.notes, isLast = true)
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, isLast: Boolean = false) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, color = PawMuted, fontSize = 14.sp)
            Text(text = value.ifBlank { "N/A" }, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
        }
        if (!isLast) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
        }
    }
}

@Composable
fun MedicalIdentityCard(pet: Pet) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailRow(label = "Vet in Charge", value = pet.vetName)
            DetailRow(label = "Health Status", value = pet.healthStatus, isLast = true)
        }
    }
}

@Composable
fun PremiumOwnerLink(ownerId: String, ownerName: String, navController: NavController) {
    val displayName = ownerName.ifBlank { "Owner information unavailable" }
    
    Card(
        onClick = { if (ownerId.isNotBlank()) navController.navigate("owner_profile/$ownerId") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PawLightBlue.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(PawLightBlue), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PawBlue)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Owner", fontSize = 11.sp, color = PawMuted)
                Text(text = displayName, fontWeight = FontWeight.Bold, color = PawBlue)
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = PawBlue.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun PremiumHealthSection(pet: Pet, navController: NavController) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PremiumFeatureLink(
            title = "Vaccination History",
            icon = Icons.Default.Vaccines,
            color = PawAmber,
            onClick = { navController.navigate("vaccinations/${pet.id}") }
        )
        PremiumFeatureLink(
            title = "Medical Records",
            icon = Icons.Default.HealthAndSafety,
            color = PawGreen,
            onClick = { navController.navigate("medical_records/${pet.id}") }
        )
        PremiumFeatureLink(
            title = "Appointments",
            icon = Icons.Default.CalendarMonth,
            color = Color(0xFF7B4FA3),
            onClick = { navController.navigate("appointments") }
        )
    }
}

@Composable
fun PremiumFeatureLink(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = PawMuted.copy(alpha = 0.5f))
        }
    }
}
