package com.example.nexora.features.calendar.presentation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.nexora.features.calendar.domain.model.*
import com.example.nexora.features.academics.presentation.navigation.AcademicsDestinations
import com.example.nexora.features.events.presentation.navigation.EventsRoutes
import com.example.nexora.ui.components.NexoraBackground
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onNavigateBack: () -> Unit,
    navController: NavController,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showAddTaskSheet by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<PersonalTask?>(null) }
    var showAddHolidayDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Nexora Calendar", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.jumpToToday() }) {
                        Icon(Icons.Default.Today, contentDescription = "Jump to Today")
                    }
                    if (uiState.isAdmin) {
                        IconButton(onClick = { showAddHolidayDialog = true }) {
                            Icon(Icons.Default.AddCard, contentDescription = "Add Academic Holiday")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showAddTaskSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        }
    ) { paddingValues ->
        NexoraBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Calendar Card Section
                CalendarCard(
                    uiState = uiState,
                    onPrevMonth = { viewModel.prevMonth() },
                    onNextMonth = { viewModel.nextMonth() },
                    onDateSelected = { viewModel.selectDate(it) },
                    onSwipeLeft = { viewModel.nextMonth() },
                    onSwipeRight = { viewModel.prevMonth() }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Filters Row
                FiltersSection(
                    selectedFilters = uiState.selectedFilters,
                    onFilterToggle = { viewModel.toggleFilter(it) },
                    onClearFilters = { viewModel.clearFilters() }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Agenda Details Section
                Text(
                    text = getFormattedDateHeader(uiState.selectedDate),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                Box(modifier = Modifier.weight(1f)) {
                    if (uiState.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 80.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Agenda items
                            if (uiState.agendaItems.isEmpty()) {
                                item {
                                    EmptyAgendaState()
                                }
                            } else {
                                items(uiState.agendaItems) { item ->
                                    AgendaItemCard(
                                        item = item,
                                        onItemClick = {
                                            when (item.type) {
                                                CalendarItemType.CLASS -> navController.navigate(AcademicsDestinations.TIMETABLE)
                                                CalendarItemType.ASSIGNMENT -> navController.navigate(AcademicsDestinations.ASSIGNMENTS)
                                                CalendarItemType.EXAM -> navController.navigate(AcademicsDestinations.EXAMS)
                                                CalendarItemType.EVENT -> navController.navigate(EventsRoutes.createDetailsRoute(item.sourceId))
                                                CalendarItemType.HOLIDAY -> {
                                                    // Show Holiday info dialog
                                                    showHolidayInfoDialog(context, item.title, item.description)
                                                }
                                                CalendarItemType.PERSONAL_TASK -> {
                                                    // Load task into bottom sheet for editing
                                                    taskToEdit = PersonalTask(
                                                        id = item.sourceId,
                                                        userId = uiState.userId,
                                                        title = item.title,
                                                        description = item.description,
                                                        date = item.date,
                                                        startTime = item.startTime.ifEmpty { null },
                                                        endTime = item.endTime.ifEmpty { null },
                                                        isCompleted = item.status == "Completed"
                                                    )
                                                    showAddTaskSheet = true
                                                }
                                            }
                                        },
                                        onTaskCheckToggle = {
                                            viewModel.togglePersonalTaskCompletion(item.sourceId)
                                        },
                                        onTaskDelete = {
                                            viewModel.deletePersonalTask(item.sourceId)
                                        }
                                    )
                                }
                            }

                            // Upcoming Items Header
                            if (uiState.upcomingItems.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Upcoming",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 4.dp)
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                }

                                items(uiState.upcomingItems) { item ->
                                    UpcomingItemCard(
                                        item = item,
                                        relativeDay = viewModel.getRelativeDayString(item.date),
                                        onItemClick = {
                                            when (item.type) {
                                                CalendarItemType.CLASS -> navController.navigate(AcademicsDestinations.TIMETABLE)
                                                CalendarItemType.ASSIGNMENT -> navController.navigate(AcademicsDestinations.ASSIGNMENTS)
                                                CalendarItemType.EXAM -> navController.navigate(AcademicsDestinations.EXAMS)
                                                CalendarItemType.EVENT -> navController.navigate(EventsRoutes.createDetailsRoute(item.sourceId))
                                                CalendarItemType.HOLIDAY -> showHolidayInfoDialog(context, item.title, item.description)
                                                CalendarItemType.PERSONAL_TASK -> {}
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Task Bottom Sheet
            if (showAddTaskSheet) {
                AddTaskBottomSheet(
                    task = taskToEdit,
                    defaultDate = uiState.selectedDate,
                    onDismiss = { showAddTaskSheet = false },
                    onSave = { title, desc, date, start, end, hasReminder ->
                        if (taskToEdit == null) {
                            viewModel.addPersonalTask(title, desc, date, start, end, hasReminder)
                        } else {
                            viewModel.updatePersonalTask(
                                taskToEdit!!.copy(
                                    title = title,
                                    description = desc,
                                    date = date,
                                    startTime = start,
                                    endTime = end,
                                    isCompleted = taskToEdit!!.isCompleted
                                )
                            )
                        }
                        showAddTaskSheet = false
                    }
                )
            }

            // Holiday Dialog
            if (showAddHolidayDialog) {
                AddHolidayDialog(
                    onDismiss = { showAddHolidayDialog = false },
                    onAdd = { name, desc, date ->
                        viewModel.addHoliday(name, desc, date)
                        showAddHolidayDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun CalendarCard(
    uiState: CalendarUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (Long) -> Unit,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Month Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Previous Month")
                }

                Text(
                    text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(uiState.currentMonth.time),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next Month")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Weekdays Row
            Row(modifier = Modifier.fillMaxWidth()) {
                val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                weekdays.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Month Grid
            var dragOffset by remember { mutableStateOf(0f) }
            val daysGridModifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            if (dragOffset > 100f) {
                                onSwipeRight() // swipe right to prev month
                            } else if (dragOffset < -100f) {
                                onSwipeLeft() // swipe left to next month
                            }
                            dragOffset = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragOffset += dragAmount.x
                        }
                    )
                }

            Column(modifier = daysGridModifier) {
                val cal = uiState.currentMonth.clone() as Calendar
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                val offset = (firstDayOfWeek + 5) % 7 // Monday-first index
                val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

                val today = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                var dayCount = 1
                for (row in 0..5) {
                    if (dayCount > daysInMonth) break
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0..6) {
                            val cellIndex = row * 7 + col
                            if (cellIndex < offset || dayCount > daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f))
                            } else {
                                val currentDay = dayCount
                                cal.set(Calendar.DAY_OF_MONTH, currentDay)
                                val cellTime = cal.timeInMillis

                                val isSelected = uiState.selectedDate == cellTime
                                val isToday = today == cellTime

                                val indicators = uiState.dateIndicators[cellTime] ?: emptyList()

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.primary
                                                isToday -> MaterialTheme.colorScheme.primaryContainer.copy(
                                                    alpha = 0.5f
                                                )
                                                else -> Color.Transparent
                                            }
                                        )
                                        .clickable { onDateSelected(cellTime) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = currentDay.toString(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                isToday -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        
                                        // Dots indicators
                                        if (indicators.isNotEmpty()) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 2.dp)
                                            ) {
                                                indicators.take(4).forEach { type ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(getCategoryColor(type))
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                dayCount++
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersSection(
    selectedFilters: Set<CalendarItemType>,
    onFilterToggle: (CalendarItemType) -> Unit,
    onClearFilters: () -> Unit
) {
    val filters = listOf(
        "Classes" to CalendarItemType.CLASS,
        "Assignments" to CalendarItemType.ASSIGNMENT,
        "Exams" to CalendarItemType.EXAM,
        "Events" to CalendarItemType.EVENT,
        "Holidays" to CalendarItemType.HOLIDAY,
        "Tasks" to CalendarItemType.PERSONAL_TASK
    )

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedFilters.isEmpty(),
                onClick = onClearFilters,
                label = { Text("All") }
            )
        }

        items(filters) { (label, type) ->
            val isSelected = selectedFilters.contains(type)
            FilterChip(
                selected = isSelected,
                onClick = { onFilterToggle(type) },
                label = { Text(label) },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(getCategoryColor(type))
                    )
                }
            )
        }
    }
}

@Composable
fun AgendaItemCard(
    item: CalendarItem,
    onItemClick: () -> Unit,
    onTaskCheckToggle: () -> Unit = {},
    onTaskDelete: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onItemClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Category color bar
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(getCategoryColor(item.type))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Time column
                if (!item.isAllDay) {
                    Column(
                        modifier = Modifier.width(72.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = item.startTime,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (item.endTime.isNotBlank()) {
                            Text(
                                text = item.endTime,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.width(72.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "All Day",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Details column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when (item.type) {
                            CalendarItemType.CLASS -> "Class • ${item.venue ?: "Online"}"
                            CalendarItemType.ASSIGNMENT -> "${item.subject ?: ""} • Due"
                            CalendarItemType.EXAM -> "Exam • ${item.venue ?: "TBD"}"
                            CalendarItemType.EVENT -> "Event • ${item.venue ?: "Auditorium"}"
                            CalendarItemType.HOLIDAY -> "Holiday"
                            CalendarItemType.PERSONAL_TASK -> item.description.ifEmpty { "Personal Task" }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Task extra controls or indicators
                if (item.type == CalendarItemType.PERSONAL_TASK) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = item.status == "Completed",
                            onCheckedChange = { onTaskCheckToggle() }
                        )
                        IconButton(onClick = onTaskDelete) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Task",
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                            )
                        }
                    }
                } else if (item.type == CalendarItemType.ASSIGNMENT) {
                    val statusText = item.status ?: "Pending"
                    val isOverdue = statusText == "Overdue"
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(
                                color = if (isOverdue) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.primaryContainer.copy(
                                    alpha = 0.3f
                                ),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun UpcomingItemCard(
    item: CalendarItem,
    relativeDay: String,
    onItemClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onItemClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(getCategoryColor(item.type))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when (item.type) {
                        CalendarItemType.ASSIGNMENT -> "Assignment due $relativeDay"
                        CalendarItemType.EXAM -> "Exam $relativeDay"
                        CalendarItemType.EVENT -> "Event $relativeDay"
                        CalendarItemType.HOLIDAY -> "Holiday $relativeDay"
                        else -> "$relativeDay"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun EmptyAgendaState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No activities scheduled for today.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
fun AddHolidayDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            dateMillis = calendar.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Academic Holiday") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Holiday Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dateMillis))
                    Text("Select Date: $formattedDate")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onAdd(name, desc, dateMillis) },
                enabled = name.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheet(
    task: PersonalTask? = null,
    defaultDate: Long,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, String?, String?, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var desc by remember { mutableStateOf(task?.description ?: "") }
    var dateMillis by remember { mutableStateOf(task?.date ?: defaultDate) }
    var startTime by remember { mutableStateOf(task?.startTime ?: "") }
    var endTime by remember { mutableStateOf(task?.endTime ?: "") }
    var hasReminder by remember { mutableStateOf(task?.reminderTime != null) }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            dateMillis = calendar.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val startTimePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            startTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        },
        12, 0, true
    )

    val endTimePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            endTime = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
        },
        12, 0, true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (task == null) "Create Personal Task" else "Edit Personal Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Description (Optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.weight(1f)
                ) {
                    val formattedDate = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(dateMillis))
                    Text("Date: $formattedDate")
                }

                Button(
                    onClick = { startTimePickerDialog.show() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (startTime.isBlank()) "Start Time" else "Start: $startTime")
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { endTimePickerDialog.show() },
                    modifier = Modifier.weight(1f),
                    enabled = startTime.isNotBlank()
                ) {
                    Text(if (endTime.isBlank()) "End Time" else "End: $endTime")
                }

                if (startTime.isNotBlank()) {
                    Button(
                        onClick = {
                            startTime = ""
                            endTime = ""
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)
                    ) {
                        Text("Clear Times")
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = hasReminder,
                    onCheckedChange = { hasReminder = it },
                    enabled = startTime.isNotBlank()
                )
                Text("Set reminder notification")
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            title,
                            desc,
                            dateMillis,
                            startTime.ifBlank { null },
                            endTime.ifBlank { null },
                            hasReminder
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}

fun getFormattedDateHeader(timeMillis: Long): String {
    val sdf = SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault())
    return sdf.format(Date(timeMillis))
}

fun showHolidayInfoDialog(context: android.content.Context, title: String, description: String) {
    android.app.AlertDialog.Builder(context)
        .setTitle(title)
        .setMessage(description.ifEmpty { "Academic Holiday" })
        .setPositiveButton("OK", null)
        .show()
}

@Composable
fun getCategoryColor(type: CalendarItemType): Color {
    return when (type) {
        CalendarItemType.CLASS -> Color(0xFF4285F4) // Blue
        CalendarItemType.ASSIGNMENT -> Color(0xFFEA4335) // Red
        CalendarItemType.EXAM -> Color(0xFFA142F4) // Purple
        CalendarItemType.EVENT -> Color(0xFF34A853) // Green
        CalendarItemType.HOLIDAY -> Color(0xFFF9AB00) // Yellow
        CalendarItemType.PERSONAL_TASK -> Color(0xFF00ACC1) // Teal
    }
}
