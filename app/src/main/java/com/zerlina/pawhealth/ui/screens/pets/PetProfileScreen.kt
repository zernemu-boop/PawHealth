package com.zerlina.pawhealth.ui.screens.pets

import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.zerlina.pawhealth.models.Pet
import com.zerlina.pawhealth.models.Vaccination
import com.zerlina.pawhealth.models.Appointment
import com.google.firebase.database.FirebaseDatabase
import com.zerlina.pawhealth.navigation.ROUT_VACCINATIONS
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.PetViewModel
import com.zerlina.pawhealth.viewmodels.HealthViewModel
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.ui.components.PetAnimation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetProfileScreen(
    petId: String,
    navController: NavController,
    viewModel: PetViewModel = viewModel(),
    healthViewModel: HealthViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    appointmentViewModel: com.zerlina.pawhealth.viewmodels.AppointmentViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentUser by authViewModel.currentUser.collectAsState()
    val pet by viewModel.selectedPet.collectAsState()
    val vaccinations by healthViewModel.vaccinations.collectAsState()
    val appointments by appointmentViewModel.appointments.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var resolvedOwnerName by remember { mutableStateOf("") }
    var resolvedOwnerImage by remember { mutableStateOf("") }
    var resolvedOwnerPhone by remember { mutableStateOf("") }

    fun refresh() {
        viewModel.fetchPetById(petId)
        healthViewModel.fetchVaccinations(petId)
        appointmentViewModel.fetchAppointments()
    }

    LaunchedEffect(petId) {
        refresh()
    }

    LaunchedEffect(pet?.ownerId, pet?.ownerName) {
        val ownerId = pet?.ownerId.orEmpty()
        if (ownerId.isNotBlank()) {
            FirebaseDatabase.getInstance().getReference("users").child(ownerId).get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(com.zerlina.pawhealth.models.User::class.java)
                    resolvedOwnerName = user?.fullName.orEmpty()
                    resolvedOwnerImage = user?.profileImageUrl.orEmpty()
                    resolvedOwnerPhone = user?.phoneNumber.orEmpty()
                }
        }
    }

    val petAppointments = appointments.filter { it.petId == petId || it.petName == pet?.name }
        .sortedBy { it.date }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Patient Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { refresh() },
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (pet != null) {
                    val currentPet = pet!!

                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        PremiumPetHeader(currentPet)
                        
                        Text(text = "Information", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        PetDetailCard(currentPet)
                        
                        Text(text = "Medical Identity", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        MedicalIdentityCard(currentPet)
                        
                        if (currentUser?.role?.lowercase() == "vet") {
                            Text(text = "Responsible Owner", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            PremiumOwnerLink(currentPet.ownerId, resolvedOwnerName, resolvedOwnerImage, resolvedOwnerPhone, navController)
                        }

                        val nextAppt = petAppointments.firstOrNull { it.status == "Scheduled" || it.status == "Confirmed" }
                        if (nextAppt != null) {
                            Text(text = "Next Appointment", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            NextAppointmentCard(nextAppt)
                        }

                        Text(text = "Health Overview", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        PetHealthOverviewCard(vaccinations)

                        Text(text = "Quick Actions", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        PetQuickActionsGrid(currentPet, navController)
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = {
                                viewModel.deletePet(petId, context)
                                navController.popBackStack()
                            },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PawRed.copy(alpha = 0.1f), contentColor = PawRed)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "REMOVE PATIENT RECORD", fontWeight = FontWeight.ExtraBold)
                        }
                        
                        Spacer(modifier = Modifier.height(30.dp))
                    }
                } else if (!isLoading) {
                    Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.ErrorOutline, contentDescription = null, tint = PawRed, modifier = Modifier.size(60.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "Patient not found", fontWeight = FontWeight.Bold)
                        Text(text = "Swipe down to try again", fontSize = 12.sp, color = PawMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun NextAppointmentCard(appt: Appointment) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PawLightBlue.copy(alpha = 0.4f))
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.CalendarMonth, null, tint = PawBlue)
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(text = "Appointment scheduled", fontSize = 12.sp, color = PawBlue, fontWeight = FontWeight.Bold)
                Text(text = "${appt.date} • ${appt.time}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(text = appt.reason, fontSize = 12.sp, color = PawMuted)
            }
        }
    }
}

@Composable
fun PetHealthOverviewCard(vaccinations: List<Vaccination>) {
    val completed = vaccinations.count { it.status == "Administered" }
    val total = vaccinations.size
    val nextDue = vaccinations.filter { it.status == "Pending" || it.status == "Overdue" }
        .minByOrNull { it.dueDate }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PawLightGreen.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HealthAndSafety, null, tint = PawGreen)
                Spacer(Modifier.width(8.dp))
                Text(text = "Vaccination Progress", fontWeight = FontWeight.Bold, color = PawGreen)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (total > 0) completed.toFloat() / total else 0f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = PawGreen,
                trackColor = Color.White
            )
            Spacer(Modifier.height(8.dp))
            Text(text = "$completed / $total completed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            
            if (nextDue != null) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f))
                Spacer(Modifier.height(12.dp))
                Text(text = "Next Due: ${nextDue.name}", fontSize = 12.sp, color = PawMuted)
                Text(text = nextDue.dueDate, fontWeight = FontWeight.ExtraBold, color = PawAmber)
            }
        }
    }
}

@Composable
fun PetQuickActionsGrid(pet: Pet, navController: NavController) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionItem(
                title = "Records",
                icon = Icons.Default.Description,
                color = PawGreen,
                modifier = Modifier.weight(1f)
            ) { navController.navigate("medical_records/${pet.id}") }
            QuickActionItem(
                title = "Vaccines",
                icon = Icons.Default.Vaccines,
                color = PawAmber,
                modifier = Modifier.weight(1f)
            ) { navController.navigate("vaccinations/${pet.id}") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickActionItem(
                title = "Visits",
                icon = Icons.Default.CalendarMonth,
                color = PawBlue,
                modifier = Modifier.weight(1f)
            ) { navController.navigate("appointments") }
            QuickActionItem(
                title = "Edit Info",
                icon = Icons.Default.Edit,
                color = PawPurple,
                modifier = Modifier.weight(1f)
            ) { navController.navigate("edit_pet/${pet.id}") }
        }
    }
}

@Composable
fun QuickActionItem(title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(90.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
fun PremiumOwnerLink(ownerId: String, ownerName: String, profileImageUrl: String = "", phoneNumber: String = "", navController: NavController) {
    val displayName = ownerName.ifBlank { "Owner information unavailable" }
    val context = LocalContext.current
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PawLightBlue.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(PawLightBlue)
                    .clickable { if (ownerId.isNotBlank()) navController.navigate("owner_profile/$ownerId") }, 
                contentAlignment = Alignment.Center
            ) {
                if (profileImageUrl.isNotEmpty()) {
                    AsyncImage(model = profileImageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PawBlue)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Owner", fontSize = 11.sp, color = PawMuted)
                Text(text = displayName, fontWeight = FontWeight.Bold, color = PawBlue)
            }
            IconButton(onClick = { 
                if (phoneNumber.isNotBlank()) {
                    val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))
                    context.startActivity(intent)
                } else {
                    Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show()
                }
            }) {
                Icon(Icons.Default.Phone, "Call Owner", tint = PawBlue)
            }
        }
    }
}
