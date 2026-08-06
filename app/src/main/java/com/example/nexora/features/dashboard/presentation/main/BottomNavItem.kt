package com.example.nexora.features.dashboard.presentation.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Forum
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Home : BottomNavItem("home", "Home", Icons.Filled.Home)
    data object Academics : BottomNavItem("academics", "Academics", Icons.Filled.MenuBook)
    data object Community : BottomNavItem("community", "Community", Icons.Filled.Forum)
    data object Resources : BottomNavItem("resources", "Res", Icons.Filled.DateRange)
    data object Events : BottomNavItem("events", "Events", Icons.Filled.People)
    data object Profile : BottomNavItem("profile", "Profile", Icons.Filled.AccountCircle)
}
