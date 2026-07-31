package com.example.nexora.features.resources.presentation.resources

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nexora.features.resources.domain.model.ResourceFilter
import com.example.nexora.features.resources.domain.model.ResourceType
import com.example.nexora.features.resources.presentation.components.CategoryChip
import com.example.nexora.features.resources.presentation.components.ResourceCard
import com.example.nexora.features.resources.presentation.navigation.ResourceRoutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourcesScreen(
    navController: NavController,
    viewModel: ResourcesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Resources", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            if (uiState.canUpload) {
                FloatingActionButton(
                    onClick = { navController.navigate(ResourceRoutes.UPLOAD) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Filled.Add, "Upload Resource")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar Placeholder
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = { Text("Search resources...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            // Categories
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryChip(
                        text = "All",
                        isSelected = uiState.filter.resourceType == null,
                        onClick = { viewModel.onFilterChanged(uiState.filter.copy(resourceType = null)) }
                    )
                }
                items(ResourceType.values()) { type ->
                    CategoryChip(
                        text = type.displayName,
                        isSelected = uiState.filter.resourceType == type,
                        onClick = { viewModel.onFilterChanged(uiState.filter.copy(resourceType = type)) }
                    )
                }
            }

            // Quick Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.filter.showFavorites,
                    onClick = { viewModel.onFilterChanged(uiState.filter.copy(showFavorites = !uiState.filter.showFavorites)) },
                    label = { Text("Favorites") }
                )
                FilterChip(
                    selected = uiState.filter.showDownloaded,
                    onClick = { viewModel.onFilterChanged(uiState.filter.copy(showDownloaded = !uiState.filter.showDownloaded)) },
                    label = { Text("Downloaded") }
                )
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.resources.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No resources found",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.resources, key = { it.resourceId }) { resource ->
                        ResourceCard(
                            resource = resource,
                            onClick = { navController.navigate(ResourceRoutes.details(resource.resourceId)) },
                            onDownloadClick = { viewModel.downloadResource(resource) },
                            onFavoriteClick = { viewModel.toggleFavorite(resource.resourceId, resource.isFavorite) }
                        )
                    }
                }
            }
        }
    }
}
