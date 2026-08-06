package com.example.nexora.features.dashboard.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.ui.navigation.Routes

data class QuickActionItem(
    val title: String,
    val icon: ImageVector,
    val bgColor: Color,
    val iconColor: Color,
    val route: String
)

@Composable
fun QuickActionsSection(
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val actions = listOf(
        QuickActionItem("Timetable", Icons.Outlined.DateRange, Color(0xFFE3F2FD), Color(0xFF1976D2), "timetable"),
        QuickActionItem("Clubs", Icons.Outlined.Groups, Color(0xFFE1F5FE), Color(0xFF0288D1), "clubs_graph"),
        QuickActionItem("Mess", Icons.Outlined.RestaurantMenu, Color(0xFFFFF3E0), Color(0xFFF57C00), "mess_root"),
        QuickActionItem("Resources", Icons.Outlined.MenuBook, Color(0xFFFFFDE7), Color(0xFFFBC02D), "resources"),
        QuickActionItem("Assignments", Icons.Outlined.Assignment, Color(0xFFF3E5F5), Color(0xFF7B1FA2), "assignments"),
        QuickActionItem("Attendance", Icons.Outlined.CheckCircleOutline, Color(0xFFE8F5E9), Color(0xFF388E3C), "attendance"),
        QuickActionItem("Lost & Found", Icons.Outlined.Search, Color(0xFFFFEBEE), Color(0xFFD32F2F), "lost_found"),
        QuickActionItem("Settings", Icons.Outlined.Settings, Color(0xFFF5F5F5), Color(0xFF616161), "settings")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = "Quick Actions",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        val chunkedActions = actions.chunked(4)
        
        chunkedActions.forEachIndexed { index, rowActions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowActions.forEach { action ->
                    QuickActionCard(
                        item = action,
                        onClick = { onNavigateToRoute(action.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (index == 0) {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun QuickActionCard(
    item: QuickActionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(item.bgColor, shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = item.iconColor,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
