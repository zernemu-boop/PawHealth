package com.zerlina.pawhealth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zerlina.pawhealth.navigation.AppNavHost
import com.zerlina.pawhealth.ui.theme.PawHealthTheme
import com.zerlina.pawhealth.viewmodels.ThemeViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val isDarkMode by themeViewModel.isDarkMode.collectAsState()
            
            PawHealthTheme(darkTheme = isDarkMode) {
                AppNavHost(themeViewModel = themeViewModel)
            }
        }
    }
}
