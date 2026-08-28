package com.zerlina.pawhealth.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.zerlina.pawhealth.navigation.*
import com.zerlina.pawhealth.ui.theme.PawGreen
import com.zerlina.pawhealth.viewmodels.AuthViewModel

sealed class NavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
) {

    object VetDashboard : NavItem(
        ROUT_VET_DASHBOARD,
        Icons.Default.Dashboard,
        "Home"
    )

    object Patients : NavItem(
        ROUT_PETS,
        Icons.Default.Pets,
        "Patients"
    )

    object Appointments : NavItem(
        ROUT_APPOINTMENTS,
        Icons.Default.CalendarMonth,
        "Visits"
    )

    object Settings : NavItem(
        ROUT_SETTINGS,
        Icons.Default.Settings,
        "Menu"
    )

    object OwnerDashboard : NavItem(
        ROUT_OWNER_DASHBOARD,
        Icons.Default.Dashboard,
        "Home"
    )

    object MyPets : NavItem(
        ROUT_PETS,
        Icons.Default.Pets,
        "Pets"
    )
}

@Composable
fun BottomNavigationBar(
    navController: NavController,
    role: String?
) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry?.destination?.route

    val normalizedRole =
        role?.trim()?.lowercase()

    val items = when (normalizedRole) {

        "vet" -> listOf(
            NavItem.VetDashboard,
            NavItem.Patients,
            NavItem.Appointments,
            NavItem.Settings
        )

        "owner" -> listOf(
            NavItem.OwnerDashboard,
            NavItem.MyPets,
            NavItem.Appointments,
            NavItem.Settings
        )

        else -> emptyList()
    }

    val hideBottomBarRoutes = setOf(
        ROUT_SPLASH,
        ROUT_ONBOARDING1,
        ROUT_ONBOARDING2,
        ROUT_LOGIN,
        ROUT_REGISTER,
        "onboarding3"
    )

    val shouldShow =
        currentRoute != null &&
                currentRoute !in hideBottomBarRoutes &&
                items.isNotEmpty()

    AnimatedVisibility(
        visible = shouldShow,
        enter = expandVertically(),
        exit = shrinkVertically()
    ) {

        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 24.dp,
                        topEnd = 24.dp
                    )
                )
        ) {

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {

                items.forEach { item ->

                    val isSelected =
                        currentRoute == item.route ||
                                (
                                        item.route == ROUT_PETS &&
                                                (
                                                        currentRoute?.startsWith("pet_profile") == true ||
                                                                currentRoute?.startsWith("add_pet") == true
                                                        )
                                        )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {

                                // HOME BUTTON
                                if (item is NavItem.OwnerDashboard) {

                                    if (normalizedRole == "owner") {

                                        navController.navigate(
                                            ROUT_OWNER_DASHBOARD
                                        ) {
                                            popUpTo(
                                                ROUT_OWNER_DASHBOARD
                                            ) {
                                                inclusive = false
                                            }

                                            launchSingleTop = true
                                        }
                                    }

                                    return@clickable
                                }

                                if (item is NavItem.VetDashboard) {

                                    if (normalizedRole == "vet") {

                                        navController.navigate(
                                            ROUT_VET_DASHBOARD
                                        ) {
                                            popUpTo(
                                                ROUT_VET_DASHBOARD
                                            ) {
                                                inclusive = false
                                            }

                                            launchSingleTop = true
                                        }
                                    }

                                    return@clickable
                                }

                                // OTHER NAVIGATION
                                if (currentRoute != item.route) {

                                    navController.navigate(item.route) {

                                        launchSingleTop = true

                                        restoreState = true

                                        popUpTo(
                                            if (normalizedRole == "vet") {
                                                ROUT_VET_DASHBOARD
                                            } else {
                                                ROUT_OWNER_DASHBOARD
                                            }
                                        ) {
                                            saveState = true
                                        }
                                    }
                                }
                            }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp),
                            tint =
                                if (isSelected)
                                    PawGreen
                                else
                                    MaterialTheme.colorScheme
                                        .onSurfaceVariant
                                        .copy(alpha = 0.6f)
                        )

                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            fontWeight =
                                if (isSelected)
                                    FontWeight.Bold
                                else
                                    FontWeight.Medium,
                            color =
                                if (isSelected)
                                    PawGreen
                                else
                                    MaterialTheme.colorScheme
                                        .onSurfaceVariant
                                        .copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}