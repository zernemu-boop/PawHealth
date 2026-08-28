package com.zerlina.pawhealth.ui.screens.owners

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.zerlina.pawhealth.models.User
import com.zerlina.pawhealth.ui.components.PawEmptyState
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.components.SpeciesIcon
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.OwnerViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel
import android.content.Intent
import android.net.Uri
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnersScreen(
    navController: NavController,
    onAddOwnerClick: () -> Unit = {},
    onOwnerClick: (String) -> Unit = {},
    viewModel: OwnerViewModel = viewModel(),
    petViewModel: PetViewModel = viewModel()
) {
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }
    val owners by viewModel.owners.collectAsState()
    val pets by petViewModel.pets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    fun refresh() {
        viewModel.fetchOwners()
        petViewModel.fetchPets()
    }

    LaunchedEffect(Unit) {
        refresh()
    }

    val filteredOwners = owners.filter { owner ->
        owner.fullName.contains(searchText, ignoreCase = true) ||
        owner.email.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Owner Community", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = "Manage your pet parent network", fontSize = 11.sp, color = PawMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddOwnerClick, 
                containerColor = PawGreen, 
                contentColor = Color.White, 
                shape = CircleShape,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add owner")
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { refresh() },
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                com.zerlina.pawhealth.ui.components.BubbleBackground()
                
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search owners by name or email...") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = PawGreen) },
                            shape = RoundedCornerShape(26.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PawGreen,
                                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }

                    if (isLoading && owners.isEmpty()) {
                        item { PawLoadingIndicator(message = "Loading owner records...") }
                    } else if (filteredOwners.isEmpty() && !isLoading) {
                        item {
                            PawEmptyState(
                                icon = Icons.Default.People,
                                title = "No owners found",
                                description = "Start building your clinic's database by registering an owner.",
                                actionText = "REGISTER OWNER",
                                onActionClick = onAddOwnerClick
                            )
                        }
                    } else {
                        itemsIndexed(filteredOwners) { index, owner ->
                            val ownerPets = pets.filter { it.ownerId == owner.uid || it.ownerName == owner.fullName }
                            
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(400, delayMillis = index * 50)) + slideInVertically(tween(400, delayMillis = index * 50))
                            ) {
                                PremiumEnhancedOwnerCard(
                                    owner = owner, 
                                    ownerPets = ownerPets,
                                    onCall = {
                                        if (owner.phoneNumber.isNotBlank()) {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${owner.phoneNumber}"))
                                            context.startActivity(intent)
                                        } else {
                                            Toast.makeText(context, "Phone number not provided", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onEmail = {
                                        if (owner.email.isNotBlank()) {
                                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${owner.email}"))
                                            context.startActivity(intent)
                                        }
                                    },
                                    onClick = { onOwnerClick(owner.uid) }
                                )
                            }
                        }
                    }
                    
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun PetVisualChip(pet: com.zerlina.pawhealth.models.Pet) {
    val healthStyle = petHealthStyle(pet.healthStatus)
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(34.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpeciesIcon(species = pet.species, size = 16.dp)
            Spacer(Modifier.width(6.dp))
            Text(text = pet.name, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Box(Modifier.size(6.dp).clip(CircleShape).background(healthStyle.color))
        }
    }
}

@Composable
fun PremiumEnhancedOwnerCard(
    owner: User, 
    ownerPets: List<com.zerlina.pawhealth.models.Pet> = emptyList(),
    onCall: () -> Unit = {},
    onEmail: () -> Unit = {},
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.clickable { onClick() }.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Profile Avatar with dynamic gradient background
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(PawLightBlue, Color.White))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PawBlue, modifier = Modifier.size(36.dp))
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = owner.fullName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = owner.email, fontSize = 12.sp, color = PawMuted, maxLines = 1)
                }

                // Family Size Badge
                Surface(
                    color = PawLightGreen.copy(alpha = 0.5f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "${ownerPets.size} ${if (ownerPets.size == 1) "Pet" else "Pets"}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PawGreen
                    )
                }
            }
            
            // Pet Chips Row
            if (ownerPets.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ownerPets.take(3).forEach { pet ->
                        PetVisualChip(pet)
                    }
                    if (ownerPets.size > 3) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+${ownerPets.size - 3}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Action Hub Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = owner.phoneNumber.ifBlank { "No phone listed" },
                    fontSize = 13.sp,
                    color = PawMuted,
                    fontWeight = FontWeight.Medium
                )
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FilledTonalIconButton(
                            onClick = onEmail,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = PawLightBlue),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Email, null, tint = PawBlue, modifier = Modifier.size(18.dp))
                        }
                        Text(text = "email", fontSize = 10.sp, color = PawMuted, fontWeight = FontWeight.Bold)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FilledIconButton(
                            onClick = onCall,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = PawGreen),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Phone, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Text(text = "call", fontSize = 10.sp, color = PawGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
