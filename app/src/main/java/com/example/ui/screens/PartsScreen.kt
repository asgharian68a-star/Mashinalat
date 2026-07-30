package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.data.model.PartCategory
import com.example.data.model.PartItem
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartsScreen(
    country: Country,
    parts: List<PartItem>,
    onBuyPart: (PartItem) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<PartCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showOemOnly by remember { mutableStateOf(false) }
    var selectedPartItem by remember { mutableStateOf<PartItem?>(null) }
    var orderPlacedSuccess by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .testTag("parts_screen")
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Text(text = "Spare Parts Marketplace", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = "OEM & Aftermarket Heavy Machinery Components", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Part #, Tooth, Pump, Filter, Tyre...", fontSize = 13.sp) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = IndustrialOrange) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            // Category Chips & Filter Options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = showOemOnly, onCheckedChange = { showOemOnly = it })
                    Text("OEM Genuine Parts Only", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Parts") }
                    )
                }
                items(PartCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IndustrialOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Parts List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val filtered = parts.filter { p ->
                    (selectedCategory == null || p.category == selectedCategory) &&
                            (!showOemOnly || p.isOem) &&
                            (searchQuery.isEmpty() || p.name.contains(searchQuery, ignoreCase = true) || p.partNumber.contains(searchQuery, ignoreCase = true))
                }

                items(filtered) { part ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("part_card_${part.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        onClick = { selectedPartItem = part }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(IndustrialOrange.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = part.name,
                                    tint = IndustrialOrange,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (part.isOem) {
                                        Surface(
                                            color = SafetyGreen,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "OEM",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = "P/N: ${part.partNumber}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IndustrialOrange
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = part.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(
                                    text = "Fits: ${part.compatibleBrand} • Stock: ${part.stockCount} units",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${country.currencySymbol} ${part.price.toInt()}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { selectedPartItem = part },
                                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Buy", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Part Detail & Order Modal
        if (selectedPartItem != null) {
            val part = selectedPartItem!!
            AlertDialog(
                onDismissRequest = { selectedPartItem = null },
                title = { Text(text = part.name, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column {
                        Text(text = "Part Number: ${part.partNumber}", fontWeight = FontWeight.Bold, color = IndustrialOrange)
                        Text(text = "Compatible Brand: ${part.compatibleBrand}", fontSize = 12.sp)
                        Text(text = "Seller: ${part.sellerName} (${part.sellerPhone})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = part.description, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Price:", fontWeight = FontWeight.Bold)
                            Text(text = "${country.currencySymbol} ${part.price.toInt()}", fontWeight = FontWeight.ExtraBold, color = IndustrialOrange, fontSize = 18.sp)
                        }
                        if (orderPlacedSuccess) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "✓ Order Placed! Dispatch notification sent to seller.", color = SafetyGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            orderPlacedSuccess = true
                            onBuyPart(part)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Place Order")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedPartItem = null }) { Text("Close") }
                }
            )
        }
    }
}
