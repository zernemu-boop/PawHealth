package com.zerlina.pawhealth.ui.screens.owners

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zerlina.pawhealth.models.User
import com.zerlina.pawhealth.ui.components.PawEmptyState
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.OwnerViewModel
import com.zerlina.pawhealth.viewmodels.PetViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import android.net.Uri
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnersScreen(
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
                    Text(text = "Owners", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = { refresh() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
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
                if (isLoading && owners.isEmpty()) {
                    PawLoadingIndicator(message = "Loading owners...")
                } else if (owners.isEmpty() && !isLoading) {
                    PawEmptyState(
                        icon = Icons.Default.People,
                        title = "No owners found",
                        description = "Register a pet owner to start managing their pet's health.",
                        actionText = "ADD OWNER",
                        onActionClick = onAddOwnerClick
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = searchText,
                                onValueChange = { searchText = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search owners...") },
                                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = PawGreen) },
                                singleLine = true,
                                shape = RoundedCornerShape(26.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PawGreen,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }

                        item {
                            Text(text = "${filteredOwners.size} registered owners", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }

                        if (filteredOwners.isEmpty()) {
                            item {
                                Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                                    Text("No matching owners found.", color = PawMuted)
                                }
                            }
                        } else {
                            items(filteredOwners) { owner ->
                                val ownerPets = pets.filter { it.ownerId == owner.uid || it.ownerName == owner.fullName }
                                PremiumOwnerCard(
                                    owner = owner, 
                                    ownerPets = ownerPets,
                                    onCall = {
                                        if (owner.phoneNumber.isNotBlank()) {
                                            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL, Uri.parse("tel:${owner.phoneNumber}"))
                                            context.startActivity(intent)
                                        } else {
                                            Toast.makeText(context, "Phone number not provided", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onClick = { onOwnerClick(owner.uid) }
                                )
                            }
                        }
                        
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumOwnerCard(
    owner: User, 
    ownerPets: List<com.zerlina.pawhealth.models.Pet> = emptyList(),
    onCall: () -> Unit = {},
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(PawLightBlue), contentAlignment = Alignment.Center) {
                    if (owner.profileImageUrl.isNotEmpty()) {
                        AsyncImage(model = owner.profileImageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PawBlue, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = owner.fullName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = owner.phoneNumber.ifBlank { "No contact info" }, fontSize = 13.sp, color = PawMuted)
                }
                IconButton(onClick = onCall) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Call", tint = PawBlue)
                }
            }
            
            if (ownerPets.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = PawLightBlue.copy(alpha = 0.5f), thickness = 1.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Pets: " + ownerPets.joinToString(", ") { it.name },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawGreen
                )
            }
        }
    }
}
