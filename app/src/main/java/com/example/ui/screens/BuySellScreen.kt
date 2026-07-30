package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.data.model.*
import com.example.ui.components.MachineCard
import com.example.ui.theme.IndustrialOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuySellScreen(
    country: Country,
    machines: List<Machine>,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onAddNewListing: (Machine) -> Unit
) {
    var showSellModal by remember { mutableStateOf(false) }
    var selectedConditionFilter by remember { mutableStateOf<MachineCondition?>(null) }
    var offerMachineTarget by remember { mutableStateOf<Machine?>(null) }
    var offerAmountText by remember { mutableStateOf("") }
    var offerSentNotice by remember { mutableStateOf(false) }

    // Form fields for selling
    var newTitle by remember { mutableStateOf("") }
    var newBrand by remember { mutableStateOf("") }
    var newModel by remember { mutableStateOf("") }
    var newYear by remember { mutableStateOf("2023") }
    var newHours by remember { mutableStateOf("1200") }
    var newPrice by remember { mutableStateOf("125000") }
    var newDesc by remember { mutableStateOf("") }

    val saleMachines = machines.filter { it.listingType == ListingType.SALE || it.salePrice > 0 }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .testTag("buysell_screen")
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Machinery Buy & Sell", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Verified New & Used Equipment Marketplace", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Button(
                    onClick = { showSellModal = true },
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("post_machine_sale_btn")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Sell", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sell Machine", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Condition Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedConditionFilter == null,
                    onClick = { selectedConditionFilter = null },
                    label = { Text("All Equipment") }
                )
                MachineCondition.entries.forEach { cond ->
                    FilterChip(
                        selected = selectedConditionFilter == cond,
                        onClick = { selectedConditionFilter = cond },
                        label = { Text(cond.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IndustrialOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Sales List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val filtered = saleMachines.filter {
                    selectedConditionFilter == null || it.condition == selectedConditionFilter
                }

                items(filtered) { machine ->
                    MachineCard(
                        machine = machine,
                        country = country,
                        isFavorite = favorites.contains(machine.id),
                        onToggleFavorite = { onToggleFavorite(machine.id) },
                        onBookNow = { offerMachineTarget = machine },
                        onClickDetail = { offerMachineTarget = machine }
                    )
                }
            }
        }

        // Post Machine for Sale Modal
        if (showSellModal) {
            AlertDialog(
                onDismissRequest = { showSellModal = false },
                title = { Text("List Heavy Machine for Sale", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Listing Title (e.g. CAT 330D Excavator)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newBrand,
                                onValueChange = { newBrand = it },
                                label = { Text("Brand (CAT, Komatsu)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newModel,
                                onValueChange = { newModel = it },
                                label = { Text("Model (330D)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newYear,
                                onValueChange = { newYear = it },
                                label = { Text("Year") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newHours,
                                onValueChange = { newHours = it },
                                label = { Text("Working Hours") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = newPrice,
                            onValueChange = { newPrice = it },
                            label = { Text("Asking Sale Price (${country.currencySymbol})") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newDesc,
                            onValueChange = { newDesc = it },
                            label = { Text("Description & Condition Notes") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val newM = Machine(
                                id = "m_${System.currentTimeMillis()}",
                                title = if (newTitle.isBlank()) "Caterpillar Heavy Excavator" else newTitle,
                                category = MachineCategory.CRAWLER_EXCAVATOR,
                                brand = if (newBrand.isBlank()) "Caterpillar" else newBrand,
                                model = if (newModel.isBlank()) "320D" else newModel,
                                year = newYear.toIntOrNull() ?: 2022,
                                workingHours = newHours.toIntOrNull() ?: 1500,
                                condition = MachineCondition.USED,
                                listingType = ListingType.SALE,
                                salePrice = newPrice.toDoubleOrNull() ?: 145000.0,
                                countryCode = country.code,
                                city = "Tehran",
                                ownerName = "My Enterprise Fleet",
                                ownerPhone = "+98 912 000 0000",
                                description = newDesc.ifBlank { "High performance machine ready for site work." }
                            )
                            onAddNewListing(newM)
                            showSellModal = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Publish Listing")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSellModal = false }) { Text("Cancel") }
                }
            )
        }

        // Make Negotiation Offer Dialog
        if (offerMachineTarget != null) {
            val machine = offerMachineTarget!!
            AlertDialog(
                onDismissRequest = { offerMachineTarget = null },
                title = { Text("Negotiate & Send Price Offer", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(text = machine.title, fontWeight = FontWeight.Bold)
                        Text(text = "Asking Price: ${country.currencySymbol} ${machine.salePrice.toInt()}", fontSize = 13.sp, color = IndustrialOrange)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = offerAmountText,
                            onValueChange = { offerAmountText = it },
                            label = { Text("Your Offer Amount (${country.currencySymbol})") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (offerSentNotice) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "✓ Offer submitted to ${machine.ownerName}!", color = IndustrialOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { offerSentNotice = true },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Send Offer")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { offerMachineTarget = null }) { Text("Close") }
                }
            )
        }
    }
}
