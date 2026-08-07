package com.example.nexora.features.events.presentation.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import com.example.nexora.features.events.domain.model.EventCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormScreen(
    viewModel: EventFormViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onNavigateBack()
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onEvent(EventFormAction.BannerUriChanged(uri))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditMode) "Edit Event" else "Create Event") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (uiState.error != null) {
                        Text(text = uiState.error!!, color = MaterialTheme.colorScheme.error)
                    }

                    // Image Picker
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.newBannerUri != null) {
                            AsyncImage(model = uiState.newBannerUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else if (uiState.existingBannerUrl.isNotBlank()) {
                            AsyncImage(model = uiState.existingBannerUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(48.dp))
                                Text("Upload Banner Image")
                            }
                        }
                    }

                    // Title
                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = { viewModel.onEvent(EventFormAction.TitleChanged(it)) },
                        label = { Text("Event Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Description
                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = { viewModel.onEvent(EventFormAction.DescriptionChanged(it)) },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    // Category
                    var categoryExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = uiState.category.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            EventCategory.values().forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.displayName) },
                                    onClick = {
                                        viewModel.onEvent(EventFormAction.CategoryChanged(category))
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Date & Time
                    var showStartDatePicker by remember { mutableStateOf(false) }
                    var showEndDatePicker by remember { mutableStateOf(false) }
                    var showStartTimePicker by remember { mutableStateOf(false) }
                    var showEndTimePicker by remember { mutableStateOf(false) }
                    var showRegDatePicker by remember { mutableStateOf(false) }
                    var showRegTimePicker by remember { mutableStateOf(false) }
                    
                    val startDatePickerState = rememberDatePickerState()
                    val endDatePickerState = rememberDatePickerState()
                    val regDatePickerState = rememberDatePickerState()
                    val startTimePickerState = rememberTimePickerState()
                    val endTimePickerState = rememberTimePickerState()
                    val regTimePickerState = rememberTimePickerState()

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = uiState.startDate,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Start Date") },
                            modifier = Modifier.weight(1f),
                            interactionSource = remember { MutableInteractionSource() }.also { interactionSource ->
                                LaunchedEffect(interactionSource) {
                                    interactionSource.interactions.collect {
                                        if (it is PressInteraction.Release) showStartDatePicker = true
                                    }
                                }
                            }
                        )
                        
                        OutlinedTextField(
                            value = uiState.endDate,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("End Date") },
                            modifier = Modifier.weight(1f),
                            interactionSource = remember { MutableInteractionSource() }.also { interactionSource ->
                                LaunchedEffect(interactionSource) {
                                    interactionSource.interactions.collect {
                                        if (it is PressInteraction.Release) showEndDatePicker = true
                                    }
                                }
                            }
                        )
                    }
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = uiState.startTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Start Time") },
                            modifier = Modifier.weight(1f),
                            interactionSource = remember { MutableInteractionSource() }.also { interactionSource ->
                                LaunchedEffect(interactionSource) {
                                    interactionSource.interactions.collect {
                                        if (it is PressInteraction.Release) showStartTimePicker = true
                                    }
                                }
                            }
                        )
                        
                        OutlinedTextField(
                            value = uiState.endTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("End Time") },
                            modifier = Modifier.weight(1f),
                            interactionSource = remember { MutableInteractionSource() }.also { interactionSource ->
                                LaunchedEffect(interactionSource) {
                                    interactionSource.interactions.collect {
                                        if (it is PressInteraction.Release) showEndTimePicker = true
                                    }
                                }
                            }
                        )
                    }
                    
                    Text("Registration Deadline (Optional - defaults to Event Start)", style = MaterialTheme.typography.labelMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = uiState.registrationDeadlineDate,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Date") },
                            modifier = Modifier.weight(1f),
                            interactionSource = remember { MutableInteractionSource() }.also { interactionSource ->
                                LaunchedEffect(interactionSource) {
                                    interactionSource.interactions.collect {
                                        if (it is PressInteraction.Release) showRegDatePicker = true
                                    }
                                }
                            }
                        )
                        
                        OutlinedTextField(
                            value = uiState.registrationDeadlineTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Time") },
                            modifier = Modifier.weight(1f),
                            interactionSource = remember { MutableInteractionSource() }.also { interactionSource ->
                                LaunchedEffect(interactionSource) {
                                    interactionSource.interactions.collect {
                                        if (it is PressInteraction.Release) showRegTimePicker = true
                                    }
                                }
                            }
                        )
                    }

                    if (showStartDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showStartDatePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    showStartDatePicker = false
                                    startDatePickerState.selectedDateMillis?.let { millis ->
                                        val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
                                        viewModel.onEvent(EventFormAction.StartDateChanged(formattedDate))
                                    }
                                }) { Text("OK") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showStartDatePicker = false }) { Text("Cancel") }
                            }
                        ) {
                            DatePicker(state = startDatePickerState)
                        }
                    }

                    if (showEndDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showEndDatePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    showEndDatePicker = false
                                    endDatePickerState.selectedDateMillis?.let { millis ->
                                        val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
                                        viewModel.onEvent(EventFormAction.EndDateChanged(formattedDate))
                                    }
                                }) { Text("OK") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showEndDatePicker = false }) { Text("Cancel") }
                            }
                        ) {
                            DatePicker(state = endDatePickerState)
                        }
                    }

                    if (showRegDatePicker) {
                        DatePickerDialog(
                            onDismissRequest = { showRegDatePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    showRegDatePicker = false
                                    regDatePickerState.selectedDateMillis?.let { millis ->
                                        val formattedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
                                        viewModel.onEvent(EventFormAction.RegistrationDeadlineDateChanged(formattedDate))
                                    }
                                }) { Text("OK") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showRegDatePicker = false }) { Text("Cancel") }
                            }
                        ) {
                            DatePicker(state = regDatePickerState)
                        }
                    }

                    if (showRegTimePicker) {
                        AlertDialog(
                            onDismissRequest = { showRegTimePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    showRegTimePicker = false
                                    val formattedTime = String.format("%02d:%02d", regTimePickerState.hour, regTimePickerState.minute)
                                    viewModel.onEvent(EventFormAction.RegistrationDeadlineTimeChanged(formattedTime))
                                }) { Text("OK") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showRegTimePicker = false }) { Text("Cancel") }
                            },
                            text = {
                                TimePicker(state = regTimePickerState)
                            }
                        )
                    }

                    if (showStartTimePicker) {
                        AlertDialog(
                            onDismissRequest = { showStartTimePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    showStartTimePicker = false
                                    val formattedTime = String.format("%02d:%02d", startTimePickerState.hour, startTimePickerState.minute)
                                    viewModel.onEvent(EventFormAction.StartTimeChanged(formattedTime))
                                }) { Text("OK") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showStartTimePicker = false }) { Text("Cancel") }
                            },
                            text = { TimePicker(state = startTimePickerState) }
                        )
                    }
                    
                    if (showEndTimePicker) {
                        AlertDialog(
                            onDismissRequest = { showEndTimePicker = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    showEndTimePicker = false
                                    val formattedTime = String.format("%02d:%02d", endTimePickerState.hour, endTimePickerState.minute)
                                    viewModel.onEvent(EventFormAction.EndTimeChanged(formattedTime))
                                }) { Text("OK") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showEndTimePicker = false }) { Text("Clear") }
                            },
                            text = { TimePicker(state = endTimePickerState) }
                        )
                    }

                    // Venue
                    OutlinedTextField(
                        value = uiState.venue,
                        onValueChange = { viewModel.onEvent(EventFormAction.VenueChanged(it)) },
                        label = { Text("Venue") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    // Organizer
                    OutlinedTextField(
                        value = uiState.organizer,
                        onValueChange = { viewModel.onEvent(EventFormAction.OrganizerChanged(it)) },
                        label = { Text("Organizer") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    // Conducting Club
                    OutlinedTextField(
                        value = uiState.conductingClub,
                        onValueChange = { viewModel.onEvent(EventFormAction.ConductingClubChanged(it)) },
                        label = { Text("Conducting Club") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    
                    // Rules
                    OutlinedTextField(
                        value = uiState.rules,
                        onValueChange = { viewModel.onEvent(EventFormAction.RulesChanged(it)) },
                        label = { Text("Rules") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    
                    // Eligibility
                    OutlinedTextField(
                        value = uiState.eligibility,
                        onValueChange = { viewModel.onEvent(EventFormAction.EligibilityChanged(it)) },
                        label = { Text("Eligibility") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Button(
                        onClick = { viewModel.onEvent(EventFormAction.Submit) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (viewModel.isEditMode) "Update Event" else "Create Event")
                    }
                }
            }
        }
    }
}
