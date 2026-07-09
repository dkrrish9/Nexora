package com.example.nexora.features.resources.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable

object ResourceRoutes {
    const val UPLOAD = "resources_upload"
    const val DETAILS = "resources_details/{resourceId}"
    const val DOWNLOADS = "resources_downloads"
    
    fun details(id: String) = "resources_details/$id"
}

fun NavGraphBuilder.resourcesNavGraph(navController: NavHostController) {
    composable(ResourceRoutes.UPLOAD) {
        com.example.nexora.features.resources.presentation.upload.UploadResourceScreen(navController = navController)
    }
    
    composable(ResourceRoutes.DETAILS) { backStackEntry ->
        val resourceId = backStackEntry.arguments?.getString("resourceId") ?: ""
        com.example.nexora.features.resources.presentation.details.ResourceDetailScreen(navController = navController)
    }
    
    composable(ResourceRoutes.DOWNLOADS) {
        com.example.nexora.features.resources.presentation.downloads.DownloadsScreen(navController = navController)
    }
}
