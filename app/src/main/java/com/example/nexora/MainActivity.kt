package com.example.nexora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.nexora.ui.navigation.NexoraNavGraph
import dagger.hilt.android.AndroidEntryPoint

import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.nexora.core.theme.NexoraTheme
import com.example.nexora.core.theme.ThemeViewModel

import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.nexora.ui.auth.AuthViewModel
import com.example.nexora.ui.auth.SplashDestination

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        authViewModel.checkAuthState()
        
        splashScreen.setKeepOnScreenCondition {
            authViewModel.splashDestination.value == SplashDestination.Checking
        }
        
        enableEdgeToEdge()
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsState()
            val splashDestination by authViewModel.splashDestination.collectAsState()
            
            if (splashDestination != SplashDestination.Checking) {
                NexoraTheme(themeMode = themeMode) {
                    Surface(modifier = Modifier.fillMaxSize().imePadding()) {
                        val navController = rememberNavController()
                        val startDest = when (splashDestination) {
                            SplashDestination.Login -> com.example.nexora.ui.navigation.Routes.LOGIN
                            SplashDestination.Onboarding -> com.example.nexora.ui.navigation.Routes.ONBOARDING
                            else -> com.example.nexora.ui.navigation.Routes.DASHBOARD
                        }
                        NexoraNavGraph(navController = navController, startDestination = startDest)
                    }
                }
            }
        }
    }
}
