package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Country
import com.example.data.model.TenderItem
import com.example.data.model.TenderOffer
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TendersScreen(
    country: Country,
    tenders: List<TenderItem>,
    onPublishTender: (TenderItem) -> Unit,
    onSubmitBid: (String, TenderOffer) -> Unit
) {
    var showPublishDialog by remember { mutableStateOf(false) }
    var selectedTenderForBidding by remember { mutableStateOf<TenderItem?>(null) }
    var bidPriceText by remember { mutableStateOf("") }
    var bidFleetText by remember { mutableStateOf("") }
    var bidDaysText by remember { mutableStateOf("") }
    var bidSubmittedNotice by remember { mutableStateOf(false) }

    // Form fields for new tender
    var newProjectTitle by remember { mutableStateOf("") }
    var newRequiredMachines by remember { mutableStateOf("") }
    var newCity by remember { mutableStateOf("") }
    var newBudget by remember { mutableStateOf("150000") }
    var newDuration by remember { mutableStateOf("90") }
    var newDesc by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .testTag("tenders_screen")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Project Tender Board", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Publish road & construction contracts for owner bidding", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Button(
                    onClick = { showPublishDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Post", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Post Tender", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Tender Items List
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(tenders) { tender ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tender_card_${tender.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = IndustrialOrange.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "📍 ${tender.locationCity}, ${tender.countryCode}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IndustrialOrange,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "Deadline: ${tender.deadlineDate}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = tender.projectTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Required Fleet: ${tender.requiredMachineType}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = tender.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Estimated Budget", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "${country.currencySymbol} ${tender.estimatedBudget.toInt()}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "📩 ${tender.offersCount} Bids Submitted", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Button(
                                        onClick = { selectedTenderForBidding = tender },
                                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text("Submit Bid", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Post Tender Dialog
        if (showPublishDialog) {
            AlertDialog(
                onDismissRequest = { showPublishDialog = false },
                title = { Text("Post New Machinery Contract Tender", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = newProjectTitle,
                            onValueChange = { newProjectTitle = it },
                            label = { Text("Project Title (e.g. Highway Section 3 Paving)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newRequiredMachines,
                            onValueChange = { newRequiredMachines = it },
                            label = { Text("Required Machinery & Quantity") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newCity,
                                onValueChange = { newCity = it },
                                label = { Text("Location City") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newBudget,
                                onValueChange = { newBudget = it },
                                label = { Text("Budget (${country.currencySymbol})") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = newDesc,
                            onValueChange = { newDesc = it },
                            label = { Text("Contract Terms & Requirements") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val tender = TenderItem(
                                id = "t_${System.currentTimeMillis()}",
                                projectTitle = if (newProjectTitle.isBlank()) "Road Infrastructure Expansion" else newProjectTitle,
                                requiredMachineType = if (newRequiredMachines.isBlank()) "4x Excavators, 2x Rollers" else newRequiredMachines,
                                locationCity = if (newCity.isBlank()) "Tehran" else newCity,
                                countryCode = country.code,
                                durationDays = newDuration.toIntOrNull() ?: 90,
                                estimatedBudget = newBudget.toDoubleOrNull() ?: 180000.0,
                                currency = country.currencyCode,
                                deadlineDate = "2026-09-01",
                                description = newDesc.ifBlank { "Long term contract with certified machine operator crew." }
                            )
                            onPublishTender(tender)
                            showPublishDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Publish Tender")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPublishDialog = false }) { Text("Cancel") }
                }
            )
        }

        // Submit Bid Dialog
        if (selectedTenderForBidding != null) {
            val tender = selectedTenderForBidding!!
            AlertDialog(
                onDismissRequest = { selectedTenderForBidding = null },
                title = { Text("Submit Proposal for Tender", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(text = tender.projectTitle, fontWeight = FontWeight.Bold)
                        Text(text = "Budget Cap: ${country.currencySymbol} ${tender.estimatedBudget.toInt()}", fontSize = 12.sp, color = IndustrialOrange)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = bidPriceText,
                            onValueChange = { bidPriceText = it },
                            label = { Text("Your Bid Amount (${country.currencySymbol})") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = bidFleetText,
                            onValueChange = { bidFleetText = it },
                            label = { Text("Your Proposed Machinery & Model") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (bidSubmittedNotice) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "✓ Bid Proposal Submitted to Project Owner!", color = SafetyGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val offer = TenderOffer(
                                ownerId = "u_me",
                                ownerName = "My Heavy Fleet Co.",
                                machineModel = if (bidFleetText.isBlank()) "CAT 330 Excavator + Hamm Roller" else bidFleetText,
                                proposedPrice = bidPriceText.toDoubleOrNull() ?: (tender.estimatedBudget * 0.95),
                                estimatedDays = 85,
                                comment = "Certified operators & fuel maintenance team included."
                            )
                            onSubmitBid(tender.id, offer)
                            bidSubmittedNotice = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Submit Bid")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedTenderForBidding = null }) { Text("Close") }
                }
            )
        }
    }
}
