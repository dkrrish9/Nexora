package com.example.nexora.features.dashboard.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.features.dashboard.domain.model.AttendanceModel
import com.example.nexora.features.dashboard.presentation.home.WidgetState
import com.example.nexora.features.dashboard.presentation.components.shimmer

@Composable
fun AttendanceSection(
    state: WidgetState<AttendanceModel>,
    onViewDetailsClick: () -> Unit = {},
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
                text = "Attendance",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "View Details",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { onViewDetailsClick() }.padding(4.dp)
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
                modifier = Modifier.fillMaxWidth()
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
                        val attendance = state.data
                        if (attendance.subjects.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No attendance records found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                // Show up to 4 subjects to keep dashboard compact
                                attendance.subjects.take(4).forEachIndexed { index, subject ->
                                    SubjectAttendanceRow(subject = subject)
                                    if (index < minOf(attendance.subjects.size, 4) - 1) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                    is WidgetState.Empty -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No attendance records found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    is WidgetState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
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
fun SubjectAttendanceRow(subject: com.example.nexora.features.dashboard.domain.model.SubjectAttendanceModel) {
    val pctString = String.format(java.util.Locale.getDefault(), "%.1f%%", subject.percentage * 100)
    val isBelowMin = subject.percentage < 0.75f
    val progressColor = if (isBelowMin) Color(0xFFD32F2F) else Color(0xFF388E3C)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = subject.subjectName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            if (isBelowMin && subject.classesRequired > 0) {
                Text(
                    text = "Requires ${subject.classesRequired} classes to hit 75%",
                    fontSize = 10.sp,
                    color = Color(0xFFD32F2F)
                )
            } else {
                Text(
                    text = "On track",
                    fontSize = 10.sp,
                    color = Color(0xFF388E3C)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = pctString,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = progressColor
            )
            Text(
                text = "${subject.present}/${subject.total} attended",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
