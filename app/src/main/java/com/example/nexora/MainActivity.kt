package com.example.nexora

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.nexora.ui.navigation.NexoraNavGraph
import dagger.hilt.android.AndroidEntryPoint

import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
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
    private var pendingWidgetAction by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        
        authViewModel.checkAuthState()
        
        val initialAction = intent?.getStringExtra("WIDGET_TAP_ACTION")
        if (initialAction != null) {
            pendingWidgetAction = initialAction
            intent?.removeExtra("WIDGET_TAP_ACTION")
        }
        
        splashScreen.setKeepOnScreenCondition {
            authViewModel.splashDestination.value == SplashDestination.Checking
        }
        
        enableEdgeToEdge()
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsState()
            val dynamicColor by themeViewModel.dynamicColorEnabled.collectAsState()
            val fontSize by themeViewModel.fontSize.collectAsState()
            val displayDensity by themeViewModel.displayDensity.collectAsState()
            val language by themeViewModel.language.collectAsState()
            val highContrast by themeViewModel.highContrast.collectAsState()
            val reduceAnimations by themeViewModel.reduceAnimations.collectAsState()
            val improveTouchTargets by themeViewModel.improveTouchTargets.collectAsState()
            val splashDestination by authViewModel.splashDestination.collectAsState()
            
            if (splashDestination != SplashDestination.Checking) {
                androidx.compose.runtime.CompositionLocalProvider(com.example.nexora.ui.settings.LocalLanguage provides language) {
                    NexoraTheme(
                        themeMode = themeMode,
                        dynamicColor = dynamicColor,
                        fontSizeSetting = fontSize,
                        displayDensitySetting = displayDensity,
                        highContrastSetting = highContrast,
                        reduceAnimationsSetting = reduceAnimations,
                        improveTouchTargetsSetting = improveTouchTargets
                    ) {
                        Surface(modifier = Modifier.fillMaxSize().imePadding()) {
                            val navController = rememberNavController()

                            val currentWidgetAction = pendingWidgetAction
                            androidx.compose.runtime.LaunchedEffect(splashDestination, currentWidgetAction) {
                                if (splashDestination == SplashDestination.Dashboard && currentWidgetAction != null) {
                                    pendingWidgetAction = null
                                    try {
                                        when (currentWidgetAction) {
                                            "timetable" -> navController.navigate("timetable")
                                            "attendance" -> navController.navigate("attendance")
                                            "assignments" -> navController.navigate("assignments")
                                            "mess" -> navController.navigate("mess_root")
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("MainActivity", "Failed to navigate to widget action", e)
                                    }
                                }
                            }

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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val action = intent.getStringExtra("WIDGET_TAP_ACTION")
        if (action != null) {
            pendingWidgetAction = action
            intent.removeExtra("WIDGET_TAP_ACTION")
        }
    }
}
