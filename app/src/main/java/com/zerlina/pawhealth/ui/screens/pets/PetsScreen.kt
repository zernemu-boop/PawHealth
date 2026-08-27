package com.zerlina.pawhealth.ui.screens.pets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zerlina.pawhealth.models.Pet
import com.zerlina.pawhealth.ui.components.PawEmptyState
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetsScreen(
    onAddPetClick: () -> Unit = {},
    onPetClick: (String) -> Unit = {},
    viewModel: PetViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    var searchText by remember { mutableStateOf("") }
    val pets by viewModel.pets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    fun refresh() {
        if (currentUser?.role?.lowercase() == "owner") {
            viewModel.fetchPets(currentUser?.uid)
        } else {
            viewModel.fetchPets()
        }
    }

    LaunchedEffect(currentUser) {
        refresh()
    }

    val filteredPets = pets.filter { pet ->
        pet.name.contains(searchText, ignoreCase = true) ||
        pet.breed.contains(searchText, ignoreCase = true) ||
        pet.species.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "My Patients", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                },
                navigationIcon = {
                    IconButton(onClick = { refresh() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 14.dp).size(36.dp).clip(CircleShape).background(PawLightGreen), contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Pets, contentDescription = "Pets", tint = PawGreen, modifier = Modifier.size(20.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddPetClick, containerColor = PawGreen, contentColor = Color.White, shape = CircleShape) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Register pet")
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { refresh() },
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading && pets.isEmpty()) {
                    PawLoadingIndicator(message = "Loading patients...")
                } else if (pets.isEmpty() && !isLoading) {
                    PawEmptyState(
                        icon = Icons.Default.Pets,
                        title = "No pets registered",
                        description = "Start by adding your first companion to the system.",
                        actionText = "ADD PET",
                        onActionClick = onAddPetClick
                    )
                } else {
                    PetBackgroundBubbles()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Column {
                                Text(text = "Your Pet Community", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = if (currentUser?.role?.lowercase() == "owner") "Keep every pet's health journey organized." else "Keep every patient's health journey organized.", fontSize = 12.sp, color = PawMuted)
                            }
                        }

                        item {
                            PetSummaryCard(totalPets = pets.size, visiblePets = filteredPets.size)
                        }

                        item {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text(text = "Search name, breed or species...", fontSize = 12.sp) },
                                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search pets", tint = PawGreen) },
                                trailingIcon = { Icon(imageVector = Icons.Default.Tune, contentDescription = "Pet filters", tint = PawMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(22.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PawGreen,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }

                        item {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "${filteredPets.size} ${if (filteredPets.size == 1) "patient" else "patients"}", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(text = if (searchText.isBlank()) "Currently registered" else "Search results", fontSize = 10.sp, color = PawMuted)
                                }
                                Box(modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(PawLightGreen).padding(horizontal = 11.dp, vertical = 6.dp)) {
                                    Text(text = "PAW HEALTH", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp, color = PawGreen)
                                }
                            }
                        }

                        if (filteredPets.isEmpty()) {
                            item {
                                Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                                    Text("No matching pets found.", color = PawMuted)
                                }
                            }
                        } else {
                            items(items = filteredPets, key = { it.id }) { pet ->
                                PremiumPetCard(pet = pet, onClick = { onPetClick(pet.id) })
                            }
                        }

                        item { Spacer(modifier = Modifier.height(75.dp)) }
                    }
                }
            }
        }
    }
}


@Composable
fun PetBackgroundBubbles() {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.size(150.dp).offset(x = 260.dp, y = 35.dp).alpha(0.045f).clip(CircleShape).background(PawGreen))
        Box(modifier = Modifier.size(100.dp).offset(x = (-45).dp, y = 260.dp).alpha(0.035f).clip(CircleShape).background(PawGreen))
        Box(modifier = Modifier.size(125.dp).offset(x = 290.dp, y = 570.dp).alpha(0.035f).clip(CircleShape).background(Color(0xFF42A5F5)))
        Box(modifier = Modifier.size(75.dp).offset(x = 20.dp, y = 700.dp).alpha(0.035f).clip(CircleShape).background(PawAmber))
    }
}

@Composable
fun PetSummaryCard(totalPets: Int, visiblePets: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = PawGreen),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.size(130.dp).offset(x = 90.dp, y = (-45).dp).alpha(0.09f).clip(CircleShape).background(Color.White))
            Box(modifier = Modifier.size(75.dp).offset(x = 275.dp, y = 70.dp).alpha(0.06f).clip(CircleShape).background(Color.White))

            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Pets, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "Pet Health Center", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text(text = "Everything about your patients in one place", fontSize = 10.sp, color = Color.White.copy(alpha = 0.72f))
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(text = totalPets.toString(), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = if (totalPets == 1) "registered pet" else "registered pets", fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f), modifier = Modifier.padding(bottom = 5.dp))
                }
                if (visiblePets != totalPets) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(text = "$visiblePets matching your search", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
fun PremiumPetCard(pet: Pet, onClick: () -> Unit) {
    val speciesStyle = petSpeciesStyle(pet.species)
    val healthStyle = petHealthStyle(pet.healthStatus)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = speciesStyle.background.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.width(5.dp).height(82.dp).clip(RoundedCornerShape(8.dp)).background(speciesStyle.accent))
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.size(68.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.92f)), contentAlignment = Alignment.Center) {
                com.zerlina.pawhealth.ui.components.PetAnimation(species = pet.species, breed = pet.breed, tint = speciesStyle.accent, size = 37.dp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = pet.name, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, maxLines = 1, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(speciesStyle.accent.copy(alpha = 0.14f)).padding(horizontal = 7.dp, vertical = 3.dp)) {
                        Text(text = speciesStyle.label, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.7.sp, color = speciesStyle.accent)
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = pet.breed.ifBlank { "Breed not specified" }, fontSize = 12.sp, color = PawMuted, maxLines = 1)
                if (pet.ownerName.isNotBlank()) {
                    Text(text = "Owner: ${pet.ownerName}", fontSize = 11.sp, color = PawMuted, maxLines = 1)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(healthStyle.color))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = healthStyle.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = healthStyle.color, maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.width(7.dp))
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = speciesStyle.accent.copy(alpha = 0.70f), modifier = Modifier.size(21.dp))
        }
    }
}

private data class PetHealthStyle(val label: String, val color: Color)
private fun petHealthStyle(status: String): PetHealthStyle {
    return when {
        status.equals("Healthy", true) -> PetHealthStyle("Healthy", PawGreen)
        status.equals("Recovering", true) -> PetHealthStyle("Recovering", Color(0xFFFF9800))
        status.equals("Needs attention", true) || status.equals("Critical", true) -> PetHealthStyle(status, PawRed)
        status.equals("Pending", true) -> PetHealthStyle("Health pending", PawAmber)
        else -> PetHealthStyle(status.ifBlank { "Status pending" }, PawMuted)
    }
}
