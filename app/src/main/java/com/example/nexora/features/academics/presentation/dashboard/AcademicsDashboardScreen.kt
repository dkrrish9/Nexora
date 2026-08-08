package com.example.nexora.features.academics.presentation.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nexora.features.academics.presentation.navigation.AcademicsDestinations

data class AcademicMenu(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun AcademicsDashboardScreen(navController: NavController) {
    AcademicsDashboardContent(onNavigate = { route -> navController.navigate(route) })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcademicsDashboardContent(onNavigate: (String) -> Unit) {
    val menuItems = listOf(
        AcademicMenu("Timetable", Icons.Default.CalendarToday, AcademicsDestinations.TIMETABLE),
        AcademicMenu("Attendance", Icons.Default.CheckCircleOutline, AcademicsDestinations.ATTENDANCE),
        AcademicMenu("Assignments", Icons.Default.Assignment, AcademicsDestinations.ASSIGNMENTS),
        AcademicMenu("Subjects", Icons.Default.MenuBook, AcademicsDestinations.SUBJECTS),
        AcademicMenu("Resources", Icons.Default.Folder, AcademicsDestinations.RESOURCES),
        AcademicMenu("Exams", Icons.Default.Event, AcademicsDestinations.EXAMS)
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Academics", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(menuItems) { menu ->
                AcademicMenuCard(menu = menu, onClick = { onNavigate(menu.route) })
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun AcademicsDashboardPreview() {
    MaterialTheme {
        AcademicsDashboardContent(onNavigate = {})
    }
}

@Composable
fun AcademicMenuCard(menu: AcademicMenu, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = menu.icon,
                contentDescription = menu.title,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = menu.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
