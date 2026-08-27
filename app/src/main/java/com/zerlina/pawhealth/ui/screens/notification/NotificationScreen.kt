package com.zerlina.pawhealth.ui.screens.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.zerlina.pawhealth.models.Notification
import com.zerlina.pawhealth.ui.components.PawEmptyState
import com.zerlina.pawhealth.ui.components.PawLoadingIndicator
import com.zerlina.pawhealth.ui.theme.*
import com.zerlina.pawhealth.viewmodels.AuthViewModel
import com.zerlina.pawhealth.viewmodels.NotificationViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    navController: NavController,
    viewModel: NotificationViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    fun refresh() {
        currentUser?.uid?.let { viewModel.fetchNotifications(it) }
    }

    LaunchedEffect(currentUser) {
        refresh()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = "Notifications", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (notifications.isNotEmpty()) {
                        TextButton(onClick = { currentUser?.uid?.let { viewModel.clearAll(it) } }) {
                            Text("Clear All", color = PawRed)
                        }
                    }
                },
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
                com.zerlina.pawhealth.ui.components.BubbleBackground()
                
                if (isLoading && notifications.isEmpty()) {
                    PawLoadingIndicator(message = "Fetching notifications...")
                } else if (notifications.isEmpty() && !isLoading) {
                    PawEmptyState(
                        icon = Icons.Default.NotificationsNone,
                        title = "No notifications yet",
                        description = "We'll alert you when something needs your attention."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(notifications, key = { it.id }) { notification ->
                            NotificationItem(
                                notification = notification,
                                onRead = { viewModel.markAsRead(notification.id) },
                                onDelete = { viewModel.deleteNotification(notification.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: Notification,
    onRead: () -> Unit,
    onDelete: () -> Unit
) {
    val icon = when (notification.type) {
        "Vaccine" -> Icons.Default.Vaccines
        "Appointment" -> Icons.Default.CalendarMonth
        else -> Icons.Default.Info
    }
    
    val color = when (notification.type) {
        "Vaccine" -> PawAmber
        "Appointment" -> PawPurple
        else -> PawBlue
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onRead() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) 
                MaterialTheme.colorScheme.surface.copy(alpha = 0.7f) 
            else 
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(if (notification.isRead) 0.dp else 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.title, 
                    fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(text = notification.message, fontSize = 12.sp, color = PawMuted)
                Text(
                    text = formatTimestamp(notification.timestamp), 
                    fontSize = 10.sp, 
                    color = PawMuted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            if (!notification.isRead) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(PawGreen))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, "Delete", tint = PawMuted.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun EmptyNotifications() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.NotificationsNone, null, tint = PawMuted, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("No notifications yet", fontWeight = FontWeight.Bold, color = PawMuted)
        Text("We'll alert you when something needs attention.", fontSize = 12.sp, color = PawMuted)
    }
}

fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
