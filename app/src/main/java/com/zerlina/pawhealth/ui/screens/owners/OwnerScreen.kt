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
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.OwnerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnersScreen(
    onAddOwnerClick: () -> Unit = {},
    onOwnerClick: (String) -> Unit = {},
    viewModel: OwnerViewModel = viewModel()
) {
    var searchText by remember { mutableStateOf("") }
    val owners by viewModel.owners.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchOwners()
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
                        Text(text = "Owners", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text(text = "Manage pet owners", fontSize = 12.sp, color = PawMuted)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddOwnerClick, containerColor = PawGreen, contentColor = Color.White, shape = CircleShape) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add owner")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            if (isLoading && owners.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PawGreen)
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
                        Text(text = "${filteredOwners.size} registered owners", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    }

                    if (filteredOwners.isEmpty()) {
                        item { EmptyStateOwnersRestored() }
                    } else {
                        items(filteredOwners) { owner ->
                            PremiumOwnerCard(owner = owner, onClick = { onOwnerClick(owner.uid) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateOwnersRestored() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(PawLightBlue), contentAlignment = Alignment.Center) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PawBlue, modifier = Modifier.size(40.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "No owners found", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text(text = "Try another search or add an owner", fontSize = 13.sp, color = PawMuted)
    }
}

@Composable
fun PremiumOwnerCard(owner: User, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(60.dp).clip(CircleShape).background(PawLightBlue), contentAlignment = Alignment.Center) {
                Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PawBlue, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = owner.fullName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = owner.email, fontSize = 13.sp, color = PawMuted)
                Text(text = owner.phoneNumber.ifBlank { "No contact info" }, fontSize = 12.sp, color = PawMuted)
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = PawMuted)
        }
    }
}
