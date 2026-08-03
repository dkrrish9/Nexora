package com.example.nexora.core.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nexora.data.local.UserDao
import com.example.nexora.data.repository.AuthRepository
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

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
            finish()
            return
        }

        val widgetManager = AppWidgetManager.getInstance(this)
        val info = widgetManager.getAppWidgetInfo(appWidgetId)
        val providerName = info?.provider?.className ?: ""

        val widgetType = when {
            providerName.contains("Classes") -> WidgetType.CLASSES
            providerName.contains("Attendance") -> WidgetType.ATTENDANCE
            providerName.contains("Mess") -> WidgetType.MESS
            else -> WidgetType.ASSIGNMENT
        }

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WidgetConfigureContent(widgetType)
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun WidgetConfigureContent(widgetType: WidgetType) {
        val coroutineScope = rememberCoroutineScope()
        var userSemester by remember { mutableStateOf(1) }
        var userBranch by remember { mutableStateOf("") }
        var subjectsList by remember { mutableStateOf<List<String>>(emptyList()) }

        // Fetch User and subjects
        LaunchedEffect(Unit) {
            val currentUser = authRepository.getCurrentUser()
            if (currentUser != null) {
                val user = userDao.getUserById(currentUser.uid)
                if (user != null) {
                    userSemester = user.semester
                    userBranch = user.branch
                    
                    val list = academicsRepository.observeSubjects(user.branch, user.semester).first()
                    subjectsList = list.map { it.subjectName }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Widget Settings",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            val prefs = getSharedPreferences("widget_config_prefs", Context.MODE_PRIVATE)

            when (widgetType) {
                WidgetType.CLASSES -> {
                    // Today vs Tomorrow Classes configuration
                    var selectedDay by remember { mutableStateOf("TODAY") }
                    var selectedSem by remember { mutableStateOf(userSemester) }

                    Text(
                        text = "Today's Classes Widget Options",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedDay == "TODAY",
                            onClick = { selectedDay = "TODAY" }
                        )
                        Text("Today's Classes", modifier = Modifier.clickable { selectedDay = "TODAY" })
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        RadioButton(
                            selected = selectedDay == "TOMORROW",
                            onClick = { selectedDay = "TOMORROW" }
                        )
                        Text("Tomorrow's Classes", modifier = Modifier.clickable { selectedDay = "TOMORROW" })
                    }

                    // Semester picker
                    Text(
                        text = "Select Semester",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )

                    var expandedSem by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                        Button(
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

                    Button(
                        onClick = {
                            prefs.edit().apply {
                                putString("classes_day_$appWidgetId", selectedDay)
                                putInt("classes_sem_$appWidgetId", selectedSem)
                                apply()
                            }
                            saveWidgetResult()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Configuration")
                    }
                }

                WidgetType.ATTENDANCE -> {
                    var selectedType by remember { mutableStateOf("OVERALL") }
                    var selectedSubject by remember { mutableStateOf(subjectsList.firstOrNull() ?: "") }

                    Text(
                        text = "Attendance Widget Options",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedType == "OVERALL",
                            onClick = { selectedType = "OVERALL" }
                        )
                        Text("Overall Attendance", modifier = Modifier.clickable { selectedType = "OVERALL" })

                        Spacer(modifier = Modifier.width(16.dp))

                        RadioButton(
                            selected = selectedType == "SUBJECT",
                            onClick = { selectedType = "SUBJECT" }
                        )
                        Text("Specific Subject", modifier = Modifier.clickable { selectedType = "SUBJECT" })
                    }

                    if (selectedType == "SUBJECT" && subjectsList.isNotEmpty()) {
                        Text(
                            text = "Select Subject",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )

                        var expandedSub by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                            Button(
                                onClick = { expandedSub = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(selectedSubject.ifBlank { "Select Subject" })
                            }
                            DropdownMenu(
                                expanded = expandedSub,
                                onDismissRequest = { expandedSub = false }
                            ) {
                                subjectsList.forEach { sub ->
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

                    Button(
                        onClick = {
                            prefs.edit().apply {
                                putString("attendance_type_$appWidgetId", selectedType)
                                putString("attendance_subject_$appWidgetId", selectedSubject)
                                apply()
                            }
                            saveWidgetResult()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Configuration")
                    }
                }

                WidgetType.MESS -> {
                    var vegOnly by remember { mutableStateOf(false) }

                    Text(
                        text = "Mess Menu Widget Options",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Display Vegetarian Meals Only", fontSize = 14.sp)
                        Switch(
                            checked = vegOnly,
                            onCheckedChange = { vegOnly = it }
                        )
                    }

                    Button(
                        onClick = {
                            prefs.edit().apply {
                                putBoolean("mess_veg_only_$appWidgetId", vegOnly)
                                apply()
                            }
                            saveWidgetResult()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Configuration")
                    }
                }

                WidgetType.ASSIGNMENT -> {
                    // Assignment Widget doesn't have custom configs, save defaults
                    Text(
                        text = "No custom configurations needed for Next Assignment widget.",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    Button(
                        onClick = {
                            saveWidgetResult()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Place Widget")
                    }
                }
            }
        }
    }

    private fun saveWidgetResult() {
        val resultValue = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        setResult(Activity.RESULT_OK, resultValue)
        
        // Broadcast update to the placed widget
        updateAllWidgets(this)

        Toast.makeText(this, "Configuration Saved", Toast.LENGTH_SHORT).show()
        finish()
    }
}

enum class WidgetType {
    CLASSES, ATTENDANCE, MESS, ASSIGNMENT
}
