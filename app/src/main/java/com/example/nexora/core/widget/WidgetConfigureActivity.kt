package com.example.nexora.core.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.core.theme.NexoraTheme
import com.example.nexora.data.local.UserDao
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class WidgetType(val title: String, val description: String, val icon: ImageVector) {
    CLASSES("Today's Classes", "Schedule, rooms, and upcoming lectures", Icons.Default.DateRange),
    ATTENDANCE("Attendance", "Overall and subject-wise attendance stats", Icons.Default.PieChart),
    MESS("Mess Menu", "Daily meals and active meal highlighting", Icons.Default.Restaurant),
    ASSIGNMENT("Next Assignment", "Upcoming assignment dues and countdowns", Icons.Default.Assignment)
}

@AndroidEntryPoint
class WidgetConfigureActivity : ComponentActivity() {

    @Inject
    lateinit var academicsRepository: AcademicsRepository

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var userDao: UserDao

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set result to CANCELED first so if user exits, the widget is not placed
        setResult(Activity.RESULT_CANCELED)

        val extras = intent.extras
        if (extras != null) {
            appWidgetId = extras.getInt(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
        }

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            Log.e("WidgetConfigureActivity", "Invalid AppWidget ID passed to configuration")
            finish()
            return
        }

        val widgetManager = AppWidgetManager.getInstance(this)
        val info = widgetManager.getAppWidgetInfo(appWidgetId)
        val providerName = info?.provider?.className ?: ""

        val initialWidgetType = when {
            providerName.contains("Attendance") -> WidgetType.ATTENDANCE
            providerName.contains("Mess") -> WidgetType.MESS
            providerName.contains("Assignment") -> WidgetType.ASSIGNMENT
            providerName.contains("Classes") -> WidgetType.CLASSES
            else -> WidgetType.CLASSES
        }

        setContent {
            NexoraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WidgetConfigureContent(initialWidgetType)
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun WidgetConfigureContent(initialWidgetType: WidgetType) {
        val coroutineScope = rememberCoroutineScope()
        var selectedWidgetType by remember { mutableStateOf(initialWidgetType) }

        var userSemester by remember { mutableIntStateOf(1) }
        var userBranch by remember { mutableStateOf("") }
        var userName by remember { mutableStateOf("") }

        // Today vs Tomorrow Classes configuration
        var selectedDay by remember { mutableStateOf("TODAY") }
        var selectedSem by remember { mutableIntStateOf(1) }

        // Attendance configuration
        var selectedAttendanceMode by remember { mutableStateOf("OVERALL") }
        var selectedSubject by remember { mutableStateOf("") }

        // Mess configuration
        var vegOnly by remember { mutableStateOf(false) }

        // Asynchronously load user details & subjects
        LaunchedEffect(Unit) {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser != null) {
                    val user = userDao.getUserById(currentUser.uid)
                    if (user != null) {
                        userSemester = user.semester
                        userBranch = user.branch
                        userName = user.name
                        selectedSem = user.semester
                    }
                }
            } catch (e: Exception) {
                Log.e("WidgetConfigureActivity", "Error fetching user details for widget config", e)
            }
        }

        val subjectsFlow = remember(userBranch, selectedSem) {
            if (userBranch.isNotBlank()) academicsRepository.observeSubjects(userBranch, selectedSem)
            else flowOf(emptyList())
        }
        val subjectsList by subjectsFlow.collectAsState(initial = emptyList())
        val subjectNames = remember(subjectsList) { subjectsList.map { it.subjectName } }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            // Top branding header
            Text(
                text = "✦ NEXORA WIDGETS",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Customize Your Widget",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Configure display options for widget #${appWidgetId}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Widget Type Selection Cards
            Text(
                text = "WIDGET DISPLAY TYPE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            WidgetType.values().forEach { type ->
                val selected = selectedWidgetType == type
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { selectedWidgetType = type },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = type.icon,
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = type.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = type.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { selectedWidgetType = type }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Custom Display Options per Widget Type
            Text(
                text = "DISPLAY OPTIONS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    when (selectedWidgetType) {
                        WidgetType.CLASSES -> {
                            Text(
                                text = "Target Day",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                FilterChip(
                                    selected = selectedDay == "TODAY",
                                    onClick = { selectedDay = "TODAY" },
                                    label = { Text("Today's Schedule") },
                                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                                )
                                FilterChip(
                                    selected = selectedDay == "TOMORROW",
                                    onClick = { selectedDay = "TOMORROW" },
                                    label = { Text("Tomorrow's Schedule") },
                                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Semester",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            var expandedSem by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { expandedSem = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Semester $selectedSem")
                                }
                                DropdownMenu(
                                    expanded = expandedSem,
                                    onDismissRequest = { expandedSem = false }
                                ) {
                                    (1..8).forEach { sem ->
                                        DropdownMenuItem(
                                            text = { Text("Semester $sem") },
                                            onClick = {
                                                selectedSem = sem
                                                expandedSem = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        WidgetType.ATTENDANCE -> {
                            Text(
                                text = "Attendance Focus",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                FilterChip(
                                    selected = selectedAttendanceMode == "OVERALL",
                                    onClick = { selectedAttendanceMode = "OVERALL" },
                                    label = { Text("Overall Average") },
                                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                                )
                                FilterChip(
                                    selected = selectedAttendanceMode == "SUBJECT",
                                    onClick = { selectedAttendanceMode = "SUBJECT" },
                                    label = { Text("Specific Subject") },
                                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                                )
                            }

                            if (selectedAttendanceMode == "SUBJECT") {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Select Subject",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                var expandedSub by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { expandedSub = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(selectedSubject.ifBlank { subjectNames.firstOrNull() ?: "All Subjects" })
                                    }
                                    DropdownMenu(
                                        expanded = expandedSub,
                                        onDismissRequest = { expandedSub = false }
                                    ) {
                                        if (subjectNames.isEmpty()) {
                                            DropdownMenuItem(
                                                text = { Text("All Subjects (Default)") },
                                                onClick = {
                                                    selectedSubject = ""
                                                    expandedSub = false
                                                }
                                            )
                                        } else {
                                            subjectNames.forEach { sub ->
                                                DropdownMenuItem(
                                                    text = { Text(sub) },
                                                    onClick = {
                                                        selectedSubject = sub
                                                        expandedSub = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        WidgetType.MESS -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Vegetarian Only",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Filter and display vegetarian items only",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = vegOnly,
                                    onCheckedChange = { vegOnly = it }
                                )
                            }
                        }

                        WidgetType.ASSIGNMENT -> {
                            Text(
                                text = "Next Assignment Tracker",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Automatically tracks and highlights your nearest upcoming due assignment with days-remaining countdown.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Save & Add Widget Button
            Button(
                onClick = {
                    saveWidgetConfiguration(
                        widgetType = selectedWidgetType,
                        classesDay = selectedDay,
                        classesSem = selectedSem,
                        attendanceMode = selectedAttendanceMode,
                        attendanceSubject = if (selectedAttendanceMode == "SUBJECT") selectedSubject.ifBlank { subjectNames.firstOrNull() ?: "" } else "",
                        vegOnly = vegOnly
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Save & Add Widget ✦",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    private fun saveWidgetConfiguration(
        widgetType: WidgetType,
        classesDay: String,
        classesSem: Int,
        attendanceMode: String,
        attendanceSubject: String,
        vegOnly: Boolean
    ) {
        try {
            val prefs = getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)
            prefs.edit().apply {
                putString("widget_type_$appWidgetId", widgetType.name)
                putString("classes_day_$appWidgetId", classesDay)
                putInt("classes_sem_$appWidgetId", classesSem)
                putString("attendance_type_$appWidgetId", attendanceMode)
                putString("attendance_subject_$appWidgetId", attendanceSubject)
                putBoolean("mess_veg_only_$appWidgetId", vegOnly)
                commit()
            }

            val resultValue = Intent().apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            setResult(Activity.RESULT_OK, resultValue)

            // Broadcast update to all widget providers
            updateWidgetById(this, appWidgetId)
            updateAllWidgets(this)

            Toast.makeText(this, "Widget Added & Configured Successfully", Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            Log.e("WidgetConfigureActivity", "Failed to save widget configuration", e)
            Toast.makeText(this, "Failed to save configuration: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
