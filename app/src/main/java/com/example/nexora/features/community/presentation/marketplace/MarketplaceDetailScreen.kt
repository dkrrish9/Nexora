package com.example.nexora.features.community.presentation.marketplace

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.nexora.features.community.domain.model.MarketplaceListing
import com.example.nexora.ui.components.NexoraBackground
import com.example.nexora.ui.components.DeleteConfirmationDialog
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: MarketplaceViewModel = hiltViewModel()
) {
    val uiState by viewModel.detailUiState.collectAsState()
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog && uiState.listing != null) {
        DeleteConfirmationDialog(
            title = "Delete Listing",
            message = "Are you sure you want to delete this marketplace listing? This action cannot be undone.",
            onConfirm = {
                viewModel.deleteListing(uiState.listing!!.id) {
                    onNavigateBack()
                }
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listing Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    uiState.listing?.let { item ->
                        val isSeller = item.sellerId == uiState.currentUserId
                        if (isSeller) {
                            IconButton(onClick = { viewModel.markSold(item.id, item.status == "AVAILABLE") }) {
                                Icon(
                                    imageVector = if (item.status == "SOLD") Icons.Default.Storefront else Icons.Default.Check,
                                    contentDescription = "Toggle Sold",
                                    tint = if (item.status == "SOLD") Color.Gray else MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Listing", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        NexoraBackground {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.listing == null) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("Listing details unavailable")
                }
            } else {
                val listing = uiState.listing!!
                val isSeller = listing.sellerId == uiState.currentUserId
                val isInterested = listing.interestedUserIds.contains(uiState.currentUserId)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Image banner
                        item {
                            if (listing.imageUrls.isNotEmpty()) {
                                AsyncImage(
                                    model = listing.imageUrls.first(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }
                        }

                        // Info details
                        item {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "₹${listing.price.toInt()}",
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (listing.status == "SOLD") Color(0xFFFFCDD2) else Color(0xFFC8E6C9),
                                        contentColor = if (listing.status == "SOLD") Color(0xFFB71C1C) else Color(0xFF1B5E20)
                                    ) {
                                        Text(
                                            text = listing.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = listing.title,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Category: ${listing.category} • Condition: ${listing.condition.replace("_", " ")}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        // Description
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Item Description", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(listing.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Seller Info
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Seller details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Name: ${listing.sellerName}", fontSize = 13.sp)
                                    if (listing.sellerHostel.isNotBlank()) {
                                        Text("Hostel Residence: ${listing.sellerHostel}", fontSize = 13.sp)
                                    }
                                    
                                    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                                    Text("Date Listed: ${dateFormat.format(Date(listing.timestamp))}", fontSize = 13.sp)
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Contact Details:", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    if (listing.sellerContactNumber.isNotBlank()) {
                                        Text("Phone: ${listing.sellerContactNumber}", fontSize = 13.sp)
                                    }
                                    if (listing.otherContactDetails.isNotBlank()) {
                                        Text("Other Info: ${listing.otherContactDetails}", fontSize = 13.sp)
                                    }
                                    // Removed old contact field fallback
                                }
                            }
                        }

                        // Interested Users (Seller-only view)
                        if (isSeller) {
                            item {
                                Divider()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Interested buyers (${uiState.interestedUsers.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                            if (uiState.interestedUsers.isEmpty()) {
                                item {
                                    Text("No buyers have saved or marked interest yet.", fontSize = 13.sp, color = Color.Gray)
                                }
                            } else {
                                item {
                                    Text("Follow up with these interested students on campus or chat directly via contact info.", fontSize = 12.sp, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                items(uiState.interestedUsers) { user ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("${user.branch} • Year ${user.year}", fontSize = 12.sp, color = Color.Gray)
                                            Text("Email: ${user.email}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                            if (user.phoneNumber.isNotBlank()) {
                                                Text("Phone: ${user.phoneNumber}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Save / Contact Seller actions
                    if (!isSeller && listing.status == "AVAILABLE") {
                        Surface(
                            tonalElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.toggleInterest(listing.id) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isInterested) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = null
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (isInterested) "Interested" else "Save Listing")
                                }

                                Button(
                                    onClick = {
                                        viewModel.toggleInterest(listing.id) // Implicit bookmark on contact
                                        val contactNum = listing.sellerContactNumber.trim().filter { !it.isWhitespace() }
                                        if (contactNum.isNotBlank()) {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$contactNum"))
                                            try {
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "No dialer app found", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            Toast.makeText(context, "No contact number provided.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Contact Seller")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
