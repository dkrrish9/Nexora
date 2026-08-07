package com.example.nexora.features.dashboard.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.features.dashboard.domain.model.MessMenuModel
import com.example.nexora.features.dashboard.presentation.home.WidgetState
import com.example.nexora.features.dashboard.presentation.components.shimmer
import java.util.Calendar

@Composable
fun MessMenuSection(
    state: WidgetState<MessMenuModel>,
    onFullMenuClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Mess Menu",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Full Menu",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onFullMenuClick() }.padding(4.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                when (state) {
                    is WidgetState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .shimmer()
                        )
                    }
                    is WidgetState.Success -> {
                        val menu = state.data
                        val cal = Calendar.getInstance()
                        val hour = cal.get(Calendar.HOUR_OF_DAY)
                        val minute = cal.get(Calendar.MINUTE)
                        val currentMinutes = hour * 60 + minute

                        // Define timings in minutes from midnight
                        val breakfastStart = 7 * 60
                        val breakfastEnd = 9 * 60 + 30
                        val lunchStart = 12 * 60 + 30
                        val lunchEnd = 14 * 60 + 30
                        val snacksStart = 17 * 60
                        val snacksEnd = 18 * 60 + 30
                        val dinnerStart = 19 * 60 + 30
                        val dinnerEnd = 21 * 60 // 9:00 PM

                        val isBreakfastServing = currentMinutes in breakfastStart..breakfastEnd
                        val isLunchServing = currentMinutes in lunchStart..lunchEnd
                        val isSnacksServing = currentMinutes in snacksStart..snacksEnd
                        val isDinnerServing = currentMinutes in dinnerStart..dinnerEnd

                        val isBreakfastNext = currentMinutes < breakfastStart || currentMinutes > dinnerEnd
                        val isLunchNext = currentMinutes > breakfastEnd && currentMinutes < lunchStart
                        val isSnacksNext = currentMinutes > lunchEnd && currentMinutes < snacksStart
                        val isDinnerNext = currentMinutes > snacksEnd && currentMinutes < dinnerStart

                        if (menu.breakfast.isNotEmpty()) {
                            MealSection("BREAKFAST", menu.breakfast, isBreakfastServing, isBreakfastNext)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        if (menu.lunch.isNotEmpty()) {
                            MealSection("LUNCH", menu.lunch, isLunchServing, isLunchNext)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        if (menu.snacks.isNotEmpty()) {
                            MealSection("SNACKS", menu.snacks, isSnacksServing, isSnacksNext)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        if (menu.dinner.isNotEmpty()) {
                            MealSection("DINNER", menu.dinner, isDinnerServing, isDinnerNext)
                        }
                    }
                    is WidgetState.Empty -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Menu not available for today.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    is WidgetState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(state.message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MealSection(
    title: String,
    items: List<String>,
    isServing: Boolean,
    isNext: Boolean = false
) {
    val bgColor = if (isServing) Color(0xFFE8F5E9) else Color.Transparent // Green tint if serving
    val titleColor = if (isServing) Color(0xFF388E3C) else if (isNext) Color(0xFF1976D2) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isServing) 12.dp else 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isServing) "$title (CURRENT MEAL)" else title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                if (isServing) {
                    Surface(
                        color = Color(0xFF388E3C),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "SERVING",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (isNext) {
                    Surface(
                        color = Color(0xFFE3F2FD),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "NEXT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1976D2),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (items.isNotEmpty()) items.joinToString(", ") else "Not Available",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
