package com.zerlina.pawhealth.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zerlina.pawhealth.ui.screens.auth.LoginScreen
import com.zerlina.pawhealth.ui.screens.auth.RegisterScreen
import com.zerlina.pawhealth.ui.screens.dashboard.DashboardScreen
import com.zerlina.pawhealth.ui.screens.dashboard.OnboardingScreen1
import com.zerlina.pawhealth.ui.screens.dashboard.OnboardingScreen2
import com.zerlina.pawhealth.ui.screens.owner.OwnerDashboardScreen
import com.zerlina.pawhealth.ui.screens.health.MedicalRecordScreen
import com.zerlina.pawhealth.ui.screens.appointments.AppointmentScreen
import com.zerlina.pawhealth.ui.screens.settings.SettingsScreen
import com.zerlina.pawhealth.ui.screens.owners.AddOwnerScreen
import com.zerlina.pawhealth.ui.screens.owners.OwnerProfileScreen
import com.zerlina.pawhealth.ui.screens.owners.OwnersScreen
import com.zerlina.pawhealth.ui.screens.pets.AddPetScreen
import com.zerlina.pawhealth.ui.screens.pets.EditPetScreen
import com.zerlina.pawhealth.ui.screens.pets.PetProfileScreen
import com.zerlina.pawhealth.ui.screens.pets.PetsScreen
import com.zerlina.pawhealth.ui.screens.splash.SplashScreen
import com.zerlina.pawhealth.ui.screens.vaccinations.VaccinationScreen
import com.zerlina.pawhealth.ui.screens.notification.NotificationScreen
import com.zerlina.pawhealth.viewmodels.ThemeViewModel

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zerlina.pawhealth.ui.components.BottomNavigationBar
import com.zerlina.pawhealth.viewmodels.AuthViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUT_SPLASH,
    themeViewModel: ThemeViewModel,
    authViewModel: AuthViewModel = viewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController,
                role = currentUser?.role
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier.padding(innerPadding)
        ) {
        composable(ROUT_SPLASH) { SplashScreen(navController) }
        composable(ROUT_ONBOARDING1) { OnboardingScreen1(navController) }
        composable(ROUT_ONBOARDING2) { OnboardingScreen2(navController) }
        composable(ROUT_LOGIN) { LoginScreen(navController) }
        composable(ROUT_REGISTER) { RegisterScreen(navController) }

        // Dashboards
        composable(ROUT_VET_DASHBOARD) { DashboardScreen(navController) }
        composable(ROUT_OWNER_DASHBOARD) { OwnerDashboardScreen(navController) }

        // Pets
        composable(ROUT_PETS) {
            PetsScreen(
                onAddPetClick = { navController.navigate(ROUT_ADD_PET) },
                onPetClick = { petId -> navController.navigate("pet_profile/$petId") }
            )
        }
        composable(ROUT_ADD_PET) { AddPetScreen(navController) }
        composable(
            route = ROUT_ADD_PET_WITH_OWNER,
            arguments = listOf(navArgument("ownerId") { type = NavType.StringType })
        ) { backStackEntry ->
            AddPetScreen(
                navController = navController,
                preSelectedOwnerId = backStackEntry.arguments?.getString("ownerId")
            )
        }
        composable(
            route = ROUT_PET_PROFILE,
            arguments = listOf(navArgument("petId") { type = NavType.StringType })
        ) { backStackEntry ->
            PetProfileScreen(
                petId = backStackEntry.arguments?.getString("petId") ?: "",
                navController = navController
            )
        }
        composable(
            route = ROUT_EDIT_PET,
            arguments = listOf(navArgument("petId") { type = NavType.StringType })
        ) { backStackEntry ->
            EditPetScreen(
                petId = backStackEntry.arguments?.getString("petId") ?: "",
                navController = navController
            )
        }

        // Owners (Vet side)
        composable(ROUT_OWNERS) {
            OwnersScreen(
                onAddOwnerClick = { navController.navigate(ROUT_ADD_OWNER) },
                onOwnerClick = { ownerId -> navController.navigate("owner_profile/$ownerId") }
            )
        }
        composable(ROUT_ADD_OWNER) { AddOwnerScreen(navController) }
        composable(
            route = ROUT_OWNER_PROFILE,
            arguments = listOf(navArgument("ownerId") { type = NavType.StringType })
        ) { backStackEntry ->
            OwnerProfileScreen(
                ownerId = backStackEntry.arguments?.getString("ownerId") ?: "",
                navController = navController
            )
        }

        // Health Records
        composable(
            route = ROUT_VACCINATIONS,
            arguments = listOf(navArgument("petId") { type = NavType.StringType })
        ) { backStackEntry ->
            VaccinationScreen(
                petId = backStackEntry.arguments?.getString("petId") ?: "",
                navController = navController
            )
        }

        composable(
            route = ROUT_MEDICAL_RECORDS,
            arguments = listOf(navArgument("petId") { type = NavType.StringType })
        ) { backStackEntry ->
            MedicalRecordScreen(
                petId = backStackEntry.arguments?.getString("petId") ?: "",
                navController = navController
            )
        }

        // Appointments & Settings
        composable(ROUT_APPOINTMENTS) {
            AppointmentScreen(navController = navController)
        }
        composable(ROUT_SCHEDULE_APPOINTMENT) {
            AppointmentScreen(navController = navController)
        }
        composable(ROUT_SETTINGS) {
            SettingsScreen(navController = navController, themeViewModel = themeViewModel)
        }
        composable(ROUT_NOTIFICATIONS) {
            NotificationScreen(navController = navController)
        }
    }
}
}
