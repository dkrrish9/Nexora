package com.example.nexora.features.dashboard.presentation.main

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.nexora.core.sync.SyncViewModel
import com.example.nexora.core.sync.SyncState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import androidx.navigation.NavHostController

@Composable
fun DashboardMainScreen(
    rootNavController: NavHostController,
    initialTab: String = "home",
    onLogoutSuccess: () -> Unit = {}
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    var lastConsumedTab by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf("") }

    LaunchedEffect(initialTab) {
        if (initialTab != lastConsumedTab && initialTab in listOf("home", "academics", "community", "events", "profile")) {
            val currentRoute = navController.currentDestination?.route
            if (currentRoute != initialTab) {
                navController.navigate(initialTab) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            lastConsumedTab = initialTab
        }
    }

    val syncViewModel: SyncViewModel = hiltViewModel()
    val isOnline by syncViewModel.isOnline.collectAsState(initial = true)
    val syncState by syncViewModel.syncState.collectAsState(initial = SyncState.IDLE)
    val pendingCount by syncViewModel.pendingCount.collectAsState(initial = 0)

    val bannerText = when {
        !isOnline -> "Offline Mode \u2022 Using locally stored data"
        syncState == SyncState.SYNCING -> "Syncing changes..."
        syncState == SyncState.FAILED -> "Sync failed \u2022 Will retry"
        pendingCount > 0 -> "Pending upload: $pendingCount actions"
        else -> null
    }
    
    val permissionsToRequest = mutableListOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle result
    }

    LaunchedEffect(Unit) {
        val permissionsNotGranted = permissionsToRequest.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (permissionsNotGranted.isNotEmpty()) {
            permissionLauncher.launch(permissionsNotGranted.toTypedArray())
        }
    }
    
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Academics,
        BottomNavItem.Community,
        BottomNavItem.Events,
        BottomNavItem.Profile
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
            
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = {
                            val locTitle = item.title
                            Text(
                                text = com.example.nexora.ui.settings.Translator.translate(locTitle, com.example.nexora.ui.settings.LocalLanguage.current),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                softWrap = false
                            )
                        },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            bannerText?.let { text ->
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (!isOnline) MaterialTheme.colorScheme.surfaceVariant
                            else if (syncState == SyncState.FAILED) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.primaryContainer
                        )
                        .padding(vertical = 4.dp, horizontal = 16.dp),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (!isOnline) MaterialTheme.colorScheme.onSurfaceVariant
                                else if (syncState == SyncState.FAILED) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            DashboardNavGraph(
                navController = navController,
                rootNavController = rootNavController,
                onLogoutSuccess = onLogoutSuccess
            )
        }
    }
}
