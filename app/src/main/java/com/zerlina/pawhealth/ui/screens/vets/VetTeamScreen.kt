package com.zerlina.pawhealth.ui.screens.vets

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.zerlina.pawhealth.models.User
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.OwnerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VetTeamScreen(
    navController: NavController,
    viewModel: OwnerViewModel = viewModel()
) {
    val vets by viewModel.vets.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.fetchVets()
    }

    val filteredVets = vets.filter { 
        it.fullName.contains(searchText, ignoreCase = true) || 
        it.specialization.contains(searchText, ignoreCase = true) 
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Clinic Staff", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("Coordinate with your medical team", fontSize = 11.sp, color = PawMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { viewModel.fetchVets() },
            modifier = Modifier.fillMaxSize().padding(paddingValues)
        ) {
            Box(Modifier.fillMaxSize()) {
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
                            placeholder = { Text("Search by name or specialty...") },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = PawGreen) },
                            trailingIcon = { if (searchText.isNotBlank()) IconButton(onClick = { searchText = "" }) { Icon(Icons.Default.Close, null) } },
                            shape = RoundedCornerShape(24.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PawGreen,
                                unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }

                    if (filteredVets.isEmpty() && !isLoading) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(vertical = 100.dp), contentAlignment = Alignment.Center) {
                                Text("No staff matches your search", color = PawMuted)
                            }
                        }
                    } else {
                        itemsIndexed(filteredVets) { index, vet ->
                            val vetFirstName = vet.fullName.split(" ").firstOrNull() ?: "Doctor"
                            val displayName = "Dr. $vetFirstName"
                            
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(300, delayMillis = index * 50)) + slideInVertically(tween(300, delayMillis = index * 50))
                            ) {
                                EnhancedColleagueCard(
                                    vet = vet,
                                    displayName = displayName,
                                    onCallClick = {
                                        if (vet.phoneNumber.isNotBlank()) {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${vet.phoneNumber}"))
                                            context.startActivity(intent)
                                        } else {
                                            Toast.makeText(context, "Phone number unavailable", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onEmailClick = {
                                        if (vet.email.isNotBlank()) {
                                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${vet.email}"))
                                            context.startActivity(intent)
                                        }
                                    }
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
fun EnhancedColleagueCard(
    vet: User,
    displayName: String,
    onCallClick: () -> Unit,
    onEmailClick: () -> Unit
) {
    val (statusLabel, statusColor, statusIcon) = when (vet.availability.lowercase()) {
        "available" -> Triple("On Duty", PawGreen, Icons.Default.CheckCircle)
        "busy" -> Triple("Busy", PawRed, Icons.Default.DoNotDisturb)
        "in surgery" -> Triple("In Surgery", PawBlue, Icons.Default.MedicalServices)
        "on break" -> Triple("On Break", PawAmber, Icons.Default.Coffee)
        else -> Triple(vet.availability, PawMuted, Icons.Default.Circle)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Profile Section
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(PawLightGreen, Color.White))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = PawGreen, modifier = Modifier.size(36.dp))
                    }
                    // Status Badge
                    Surface(
                        modifier = Modifier.size(20.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(Modifier.size(12.dp).clip(CircleShape).background(statusColor))
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = displayName, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                    if (vet.specialization.isNotBlank()) {
                        Surface(
                            color = PawGreen.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = vet.specialization,
                                fontSize = 10.sp,
                                color = PawGreen,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(statusIcon, null, tint = statusColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = statusLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = statusColor)
                }

                // Action Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FilledTonalIconButton(
                            onClick = onEmailClick,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = PawLightBlue),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Email, "Email", tint = PawBlue, modifier = Modifier.size(18.dp))
                        }
                        Text(text = "email", fontSize = 10.sp, color = PawMuted, fontWeight = FontWeight.Bold)
                    }
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FilledIconButton(
                            onClick = onCallClick,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = PawGreen),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(Icons.Default.Phone, "Call", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Text(text = "call", fontSize = 10.sp, color = PawGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
