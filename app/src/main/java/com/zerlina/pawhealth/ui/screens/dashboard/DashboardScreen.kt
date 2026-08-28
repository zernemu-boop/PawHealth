package com.zerlina.pawhealth.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.zerlina.pawhealth.models.Appointment
import com.zerlina.pawhealth.models.Pet
import com.zerlina.pawhealth.models.Vaccination
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.components.PetSelectorBottomSheet
import com.zerlina.pawhealth.navigation.ROUT_PETS
import com.zerlina.pawhealth.navigation.ROUT_SETTINGS
import com.zerlina.pawhealth.navigation.ROUT_OWNERS
import com.zerlina.pawhealth.navigation.ROUT_VET_TEAM
import com.zerlina.pawhealth.navigation.ROUT_ADD_PET
import com.zerlina.pawhealth.navigation.ROUT_ADD_OWNER
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    petViewModel: PetViewModel = viewModel(),
    appointmentViewModel: AppointmentViewModel = viewModel(),
    healthViewModel: HealthViewModel = viewModel(),
    ownerViewModel: OwnerViewModel = viewModel(),
    notificationViewModel: NotificationViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val pets by petViewModel.pets.collectAsState()
    val appointments by appointmentViewModel.appointments.collectAsState()
    val vaccinations by healthViewModel.vaccinations.collectAsState()
    val owners by ownerViewModel.owners.collectAsState()
    val notifications by notificationViewModel.notifications.collectAsState()

    val isPetLoading by petViewModel.isLoading.collectAsState()
    val isOwnerLoading by ownerViewModel.isLoading.collectAsState()
    val isNotificationLoading by notificationViewModel.isLoading.collectAsState()
    
    val isRefreshing = isPetLoading || isOwnerLoading || isNotificationLoading

    var showContent by remember { mutableStateOf(false) }
    
    // Quick Jump Selection States
    var showPetSelector by remember { mutableStateOf(false) }
    var selectorMode by remember { mutableStateOf("") } // "vaccines", "records", "profile"
    val sheetState = rememberModalBottomSheetState()

    fun refreshData() {
        petViewModel.fetchPets()
        appointmentViewModel.fetchAppointments(currentUser?.uid, "vet")
        healthViewModel.fetchAllVaccinations()
        ownerViewModel.fetchOwners()
        ownerViewModel.fetchVets()
        currentUser?.uid?.let { notificationViewModel.fetchNotifications(it) }
    }

    LaunchedEffect(currentUser) {
        refreshData()
        showContent = true
    }

    val firstName = currentUser?.fullName?.split(" ")?.firstOrNull() ?: "Doctor"
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good Morning,"
        in 12..17 -> "Good Afternoon,"
        else -> "Good Evening,"
    }

    val myPets = pets.filter { it.vetId == currentUser?.uid }
    val myPetIds = myPets.map { it.id }.toSet()
    
    val myAppointments = appointments.filter { it.vetId == currentUser?.uid }
    val dueVaccines = vaccinations.filter { (it.status == "Pending" || it.status == "Overdue") && it.petId in myPetIds }
    val unreadNotifications = notifications.count { !it.isRead }
    val otherVets = owners.filter { it.role == "vet" && it.uid != currentUser?.uid }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        com.zerlina.pawhealth.ui.components.CollectiveLogo(size = 28.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(text = "Paw Health", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("notifications") }) {
                        BadgedBox(badge = { if (unreadNotifications > 0) Badge() }) {
                            Icon(Icons.Default.Notifications, "Notifications", modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = { navController.navigate(ROUT_SETTINGS) }) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(CircleShape).background(PawLightGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, "Settings", tint = PawGreen, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(ROUT_PETS) },
                containerColor = PawGreen,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Default.Add, "Add")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { refreshData() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    com.zerlina.pawhealth.ui.components.BubbleBackground()
                    
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            AnimatedVisibility(visible = showContent, enter = fadeIn() + slideInVertically()) {
                                Column {
                                    Text(text = greeting, fontSize = 14.sp, color = PawMuted)
                                    Text(text = "Dr. $firstName", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(text = "Here's what's happening today.", fontSize = 12.sp, color = PawMuted)
                                }
                            }
                        }

                        item {
                            Text(text = "Quick Statistics", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatCard(title = "Pets", value = pets.size.toString(), icon = Icons.Default.Pets, color = PawGreen, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_PETS) }
                                StatCard(title = "Owners", value = owners.count { it.role == "owner" }.toString(), icon = Icons.Default.People, color = PawBlue, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_OWNERS) }
                            }
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatCard(title = "My Vaccines Due", value = dueVaccines.size.toString(), icon = Icons.Default.Vaccines, color = PawAmber, modifier = Modifier.weight(1f)) { 
                                    navController.navigate(ROUT_PETS) 
                                }
                                StatCard(title = "My Visits", value = myAppointments.size.toString(), icon = Icons.Default.CalendarMonth, color = PawPurple, modifier = Modifier.weight(1f)) { navController.navigate("appointments") }
                            }
                        }

                        if (otherVets.isNotEmpty()) {
                            item {
                                Text(text = "Clinic Team", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            item {
                                androidx.compose.foundation.lazy.LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    contentPadding = PaddingValues(end = 20.dp)
                                ) {
                                    items(otherVets) { vet ->
                                        TeamMemberCard(vet)
                                    }
                                }
                            }
                        }

                        item {
                            Text(text = "Quick Actions", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuickActionCard(title = "Add Pet", icon = Icons.Default.AddCircle, color = PawGreen, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_ADD_PET) }
                                    QuickActionCard(title = "Add Owner", icon = Icons.Default.PersonAdd, color = PawBlue, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_ADD_OWNER) }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuickActionCard(title = "Vaccinations", icon = Icons.Default.Vaccines, color = PawAmber, modifier = Modifier.weight(1f)) { 
                                        selectorMode = "vaccines"
                                        showPetSelector = true
                                    }
                                    QuickActionCard(title = "Appointments", icon = Icons.Default.CalendarToday, color = PawPurple, modifier = Modifier.weight(1f)) { navController.navigate("appointments") }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuickActionCard(title = "Medical Records", icon = Icons.Default.Description, color = PawCyan, modifier = Modifier.weight(1f)) { 
                                        selectorMode = "records"
                                        showPetSelector = true
                                    }
                                    QuickActionCard(title = "View Pets", icon = Icons.Default.Pets, color = PawGreen, modifier = Modifier.weight(1f)) { 
                                        selectorMode = "profile"
                                        showPetSelector = true
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    QuickActionCard(title = "View Owners", icon = Icons.Default.People, color = PawBlue, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_OWNERS) }
                                    QuickActionCard(title = "Colleagues", icon = Icons.Default.SupervisorAccount, color = PawPurple, modifier = Modifier.weight(1f)) { navController.navigate(ROUT_VET_TEAM) }
                                }
                            }
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Your Appointments", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(text = "View all", fontSize = 12.sp, color = PawGreen, modifier = Modifier.clickable { navController.navigate("appointments") })
                            }
                        }

                        if (myAppointments.isEmpty()) {
                            item { EmptyStateCard("No appointments scheduled for you today.") }
                        } else {
                            items(myAppointments.take(3)) { appt ->
                                AppointmentCard(appt) { navController.navigate("appointments") }
                            }
                        }

                        item {
                            Text(text = "Vaccinations Due", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }

                        if (dueVaccines.isEmpty()) {
                            item { EmptyStateCard("No vaccinations due for your patients.") }
                        } else {
                            items(dueVaccines.take(3)) { vaccine ->
                                val pet = myPets.find { it.id == vaccine.petId }
                                VaccineDueCard(vaccine, pet?.name ?: "Unknown Pet") {
                                    navController.navigate("vaccinations/${vaccine.petId}")
                                }
                            }
                        }

                        item {
                            Text(text = "Recent Activity", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }

                        val recentVaccinations = vaccinations.sortedByDescending { it.dateAdministered }.take(3)
                        if (recentVaccinations.isEmpty()) {
                            item { EmptyStateCard("No recent activity recorded.") }
                        } else {
                            items(recentVaccinations) { activity ->
                                RecentActivityCard(activity)
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                }
            }
            
            if (isRefreshing && !showContent) {
                PawLoadingIndicator(message = "Fetching clinic data...")
            }
        }
    }

    if (showPetSelector) {
        PetSelectorBottomSheet(
            title = when(selectorMode) {
                "vaccines" -> "Vaccination Plan"
                "records" -> "Medical History"
                else -> "Patient Profile"
            },
            subtitle = "Select a patient to jump directly to their records.",
            pets = pets,
            onDismiss = { showPetSelector = false },
            onPetSelected = { pet ->
                showPetSelector = false
                val route = when(selectorMode) {
                    "vaccines" -> "vaccinations/${pet.id}"
                    "records" -> "medical_records/${pet.id}"
                    else -> "pet_profile/${pet.id}"
                }
                navController.navigate(route)
            },
            sheetState = sheetState
        )
    }
}

@Composable
fun TeamMemberCard(vet: com.zerlina.pawhealth.models.User) {
    val statusColor = when (vet.availability.lowercase()) {
        "available" -> PawGreen
        "busy" -> PawRed
        "in surgery" -> PawBlue
        "on break" -> PawAmber
        else -> PawMuted
    }
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(PawLightGreen),
                contentAlignment = Alignment.Center
            ) {
                if (vet.profileImageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = vet.profileImageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.Person, null, tint = PawGreen, modifier = Modifier.size(32.dp))
                }
            }
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(statusColor)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = vet.fullName.split(" ").firstOrNull() ?: "Dr.", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(text = vet.availability, fontSize = 9.sp, color = PawMuted)
    }
}

@Composable
fun QuickActionCard(title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f), contentColor = color)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun RecentActivityCard(vaccination: Vaccination) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, null, tint = PawMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(text = "Vaccination Recorded: ${vaccination.name}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(text = "Status: ${vaccination.status} • ${vaccination.dateAdministered}", fontSize = 11.sp, color = PawMuted)
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(100.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PawText)
        }
    }
}

@Composable
fun AppointmentCard(appt: Appointment, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(PawLightGreen), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.AccessTime, null, tint = PawGreen)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = appt.petName, fontWeight = FontWeight.Bold)
                Text(text = appt.reason, fontSize = 12.sp, color = PawMuted)
                Text(text = appt.time, fontSize = 11.sp, color = PawGreen, fontWeight = FontWeight.Bold)
            }
            StatusBadge(appt.status)
        }
    }
}

@Composable
fun VaccineDueCard(vaccine: Vaccination, petName: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(PawLightAmber), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Vaccines, null, tint = PawAmber)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = vaccine.name, fontWeight = FontWeight.Bold)
                Text(text = "For $petName", fontSize = 11.sp, color = PawMuted)
                Text(text = "Due: ${vaccine.dueDate}", fontSize = 12.sp, color = PawAmber, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.ChevronRight, null, tint = PawMuted)
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val color = when (status) {
        "Confirmed" -> PawGreen
        "Pending" -> PawAmber
        "Cancelled" -> PawRed
        else -> PawBlue
    }
    Box(
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Text(text = message, modifier = Modifier.padding(20.dp), fontSize = 13.sp, color = PawMuted)
    }
}
