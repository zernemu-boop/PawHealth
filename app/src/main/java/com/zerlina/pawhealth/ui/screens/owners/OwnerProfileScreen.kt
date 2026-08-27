package com.zerlina.pawhealth.ui.screens.owners

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.database.FirebaseDatabase
import com.zerlina.pawhealth.models.Pet
import com.zerlina.pawhealth.models.User
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.screens.pets.PremiumPetCard
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.PetViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerProfileScreen(
    ownerId: String,
    navController: NavController,
    petViewModel: PetViewModel = viewModel(),
    authViewModel: com.zerlina.pawhealth.viewmodels.AuthViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    var owner by remember { mutableStateOf<User?>(null) }
    val pets by petViewModel.pets.collectAsState()
    var isLoading by remember { mutableStateOf(true) }
    var isEditing by remember { mutableStateOf(false) }

    // Edit fields
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    LaunchedEffect(ownerId) {
        val usersRef = FirebaseDatabase.getInstance().getReference("users")
        usersRef.child(ownerId).get().addOnSuccessListener { snapshot ->
            val directOwner = snapshot.getValue(User::class.java)
            if (directOwner != null) {
                owner = directOwner
                phone = directOwner.phoneNumber
                address = directOwner.address
                isLoading = false
            } else {
                // Compatibility with older/demo pet records that stored a username as ownerId.
                usersRef.orderByChild("username").equalTo(ownerId).get().addOnSuccessListener { usernameSnapshot ->
                    val matched = usernameSnapshot.children.firstOrNull()?.getValue(User::class.java)
                    owner = matched
                    phone = matched?.phoneNumber.orEmpty()
                    address = matched?.address.orEmpty()
                    isLoading = false
                }.addOnFailureListener { isLoading = false }
            }
        }.addOnFailureListener { isLoading = false }
        petViewModel.fetchPets(ownerId)
    }

    LaunchedEffect(owner?.uid) {
        owner?.uid?.takeIf { it.isNotBlank() }?.let { petViewModel.fetchPets(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Owner Profile", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground) },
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
            if (isLoading && owner == null) {
                PawLoadingIndicator(message = "Loading profile...")
            } else if (owner != null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item {
                        PremiumOwnerHeader(owner!!)
                    }

                    item {
                        com.zerlina.pawhealth.ui.screens.owner.MyPetsSummaryCard(ownerName = owner?.fullName ?: "Owner", petsCount = pets.size) { }
                    }

                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Contact Details", modifier = Modifier.weight(1f), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            if (currentUser?.uid == ownerId) {
                                TextButton(onClick = { 
                                    if (isEditing) {
                                        // Save
                                        val updatedOwner = owner?.copy(phoneNumber = phone, address = address)
                                        if (updatedOwner != null) {
                                            FirebaseDatabase.getInstance().getReference("users").child(ownerId).setValue(updatedOwner)
                                            owner = updatedOwner
                                        }
                                    }
                                    isEditing = !isEditing 
                                }) {
                                    Text(if (isEditing) "SAVE" else "EDIT", fontWeight = FontWeight.Bold, color = PawGreen)
                                }
                            }
                        }
                    }

                    item {
                        if (isEditing) {
                            OutlinedTextField(
                                value = phone, onValueChange = { phone = it },
                                label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        } else {
                            PremiumContactCard(icon = Icons.Default.Phone, label = "Phone Number", value = owner!!.phoneNumber, color = PawGreen)
                        }
                    }

                    item {
                        PremiumContactCard(icon = Icons.Default.Email, label = "Email Address", value = owner!!.email, color = PawBlue)
                    }

                    item {
                        if (isEditing) {
                            OutlinedTextField(
                                value = address, onValueChange = { address = it },
                                label = { Text("Home Address") }, modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                        } else {
                            PremiumContactCard(icon = Icons.Default.LocationOn, label = "Home Address", value = owner!!.address, color = PawAmber)
                        }
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Registered Pets", modifier = Modifier.weight(1f), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Badge(containerColor = PawLightGreen, contentColor = PawGreen) {
                                Text(text = "${pets.size} pets", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (pets.isEmpty()) {
                        item {
                            Text(text = "No pets registered to this owner", color = PawMuted, modifier = Modifier.padding(start = 4.dp))
                        }
                    } else {
                        items(pets) { pet ->
                            PremiumPetCard(pet = pet, onClick = { navController.navigate("pet_profile/${pet.id}") })
                        }
                    }

                    item {
                        Button(
                            onClick = { navController.navigate("add_pet/$ownerId") },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PawGreen)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = "REGISTER NEW PATIENT", fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            } else {
                Text(text = "Owner not found", modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
fun PremiumOwnerHeader(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(modifier = Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(PawDarkGreen, PawGreen))).padding(26.dp)) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(90.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(50.dp))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(text = user.fullName, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                if (user.username.isNotBlank()) {
                    Text(text = "@${user.username}", fontSize = 15.sp, color = Color.White.copy(alpha = 0.7f))
                }
                Text(text = "Verified Pet Owner", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f), modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun PremiumContactCard(icon: ImageVector, label: String, value: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = label, fontSize = 12.sp, color = PawMuted)
                Text(text = value.ifBlank { "Not provided" }, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
            }
        }
    }
}
