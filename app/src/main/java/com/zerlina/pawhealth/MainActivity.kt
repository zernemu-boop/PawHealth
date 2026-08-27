package com.zerlina.pawhealth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zerlina.pawhealth.navigation.AppNavHost
import com.zerlina.pawhealth.ui.theme.PawBackground
import com.zerlina.pawhealth.ui.theme.PawHealthTheme
import com.zerlina.pawhealth.viewmodels.ThemeViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge first
        enableEdgeToEdge()
        
        // Disable system windows fitting to allow us to control system bars manually
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val isDarkMode by themeViewModel.isDarkMode.collectAsState()
            
            PawHealthTheme(darkTheme = isDarkMode) {
                
                // SideEffect to update system bar colors/appearance whenever isDarkMode changes
                LaunchedEffect(isDarkMode) {
                    val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
                    
                    // Status Bar: Light theme -> dark icons, Dark theme -> white icons
                    windowInsetsController.isAppearanceLightStatusBars = !isDarkMode
                    
                    // Optional: Manually set status bar color if not fully edge-to-edge
                    window.statusBarColor = if (isDarkMode) {
                        androidx.compose.ui.graphics.Color(0xFF121212).toArgb()
                    } else {
                        PawBackground.toArgb()
                    }

                    // Navigation Bar: Hide the phone navigation bar
                    windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
                    
                    // Allow temporary swipe to show navigation
                    windowInsetsController.systemBarsBehavior =
                        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }

                AppNavHost(themeViewModel = themeViewModel)
            }
        }
    }
}
