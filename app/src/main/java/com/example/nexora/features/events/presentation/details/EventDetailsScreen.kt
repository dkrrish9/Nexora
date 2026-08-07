package com.example.nexora.features.events.presentation.details

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    viewModel: EventDetailsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Event Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    val event = uiState.event
                    if (event != null) {
                        IconButton(onClick = { viewModel.toggleSave() }) {
                            Icon(
                                imageVector = if (uiState.isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Save",
                                tint = if (uiState.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                val shareIntent = Intent().apply {
                                    val displayDate = if (event.startDate == event.endDate) event.startDate else "${event.startDate} to ${event.endDate}"
                                    action = Intent.ACTION_SEND
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "Check out this event: ${event.title} at ${event.venue} on $displayDate!")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Event via"))
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                }
            )
        },
        bottomBar = {
            val event = uiState.event
            if (event != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        val remaining = event.maxParticipants - event.registeredCount
                        val isFull = event.maxParticipants != -1 && remaining <= 0
                        val isDeadlinePassed = System.currentTimeMillis() > event.registrationDeadline
                        
                        var isEventOver = false
                        try {
                            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            val dateTimeString = "${event.endDate} ${if (event.endTime.isNotBlank()) event.endTime else event.startTime}"
                            val eventDate = sdf.parse(dateTimeString)
                            if (eventDate != null && System.currentTimeMillis() > eventDate.time) {
                                isEventOver = true
                            }
                        } catch (e: Exception) {
                            // Ignored if parsing fails
                        }

                        var showDialog by remember { mutableStateOf(false) }
                        var comments by remember { mutableStateOf("") }

                        var showCancelDialog by remember { mutableStateOf(false) }

                        if (showDialog) {
                            AlertDialog(
                                onDismissRequest = { showDialog = false },
                                title = { Text("Complete Registration") },
                                text = {
                                    Column {
                                        Text("Are you sure you want to register for ${event.title}?")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = comments,
                                            onValueChange = { comments = it },
                                            label = { Text("Additional Comments (Optional)") },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = {
                                        showDialog = false
                                        viewModel.registerForEvent(comments)
                                    }) { Text("Register") }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                                }
                            )
                        }

                        if (showCancelDialog) {
                            AlertDialog(
                                onDismissRequest = { showCancelDialog = false },
                                title = { Text("Cancel Registration") },
                                text = { Text("Are you sure you want to cancel your registration for this event?") },
                                confirmButton = {
                                    TextButton(onClick = {
                                        showCancelDialog = false
                                        viewModel.cancelRegistration()
                                    }) { Text("Confirm Cancel", color = MaterialTheme.colorScheme.error) }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showCancelDialog = false }) { Text("Close") }
                                }
                            )
                        }

                        if (uiState.isRegistered && !isEventOver) {
                            Button(
                                onClick = { showCancelDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !uiState.isRegistering,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                if (uiState.isRegistering) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                                } else {
                                    Text(
                                        text = "Cancel Registration",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        } else {
                            val registrationClosed = isDeadlinePassed || event.isRegistrationClosed
                            val eventEnded = isEventOver || event.isEventEnded
                            Button(
                                onClick = { showDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !uiState.isRegistered && !isFull && !registrationClosed && !eventEnded && !uiState.isRegistering,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (uiState.isRegistering) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                                } else {
                                    Text(
                                        text = when {
                                            uiState.isRegistered -> "Already Registered"
                                            eventEnded -> "Event Ended"
                                            registrationClosed -> "Registration Closed"
                                            isFull -> "Event Full"
                                            else -> "Register for Event"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.error != null) {
                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                val event = uiState.event!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    if (event.bannerUrl.isNotBlank()) {
                        AsyncImage(
                            model = event.bannerUrl,
                            contentDescription = "Event Banner",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = event.title,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))

                        // Info grid
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                val displayDate = if (event.startDate == event.endDate) event.startDate else "${event.startDate} to ${event.endDate}"
                                InfoItem(Icons.Default.DateRange, "Date", displayDate)
                                Spacer(modifier = Modifier.height(12.dp))
                                InfoItem(Icons.Default.Person, "Organizer", event.organizer)
                                if (event.conductingClub.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    InfoItem(Icons.Default.Person, "Club", event.conductingClub)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                InfoItem(Icons.Default.DateRange, "Time", "${event.startTime} - ${event.endTime}")
                                Spacer(modifier = Modifier.height(12.dp))
                                InfoItem(Icons.Default.LocationOn, "Venue", event.venue)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "About Event",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = event.description,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Rules & Eligibility",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = event.eligibility + "\n\n" + event.rules,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )
                        
                        Spacer(modifier = Modifier.height(80.dp)) // padding for bottom bar
                    }
                }
            }
        }
    }
}

@Composable
fun InfoItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                .padding(8.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
