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
import com.example.data.model.AuctionItem
import com.example.data.model.Country
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import kotlinx.coroutines.delay

@Composable
fun AuctionsScreen(
    country: Country,
    auctions: List<AuctionItem>,
    onPlaceBid: (String, Double) -> Unit
) {
    var auctionList by remember { mutableStateOf(auctions) }
    var selectedAuctionForBid by remember { mutableStateOf<AuctionItem?>(null) }
    var customBidAmountText by remember { mutableStateOf("") }
    var bidSuccessAlert by remember { mutableStateOf(false) }

    // Live countdown timer state simulation
    var timeLeftSec by remember { mutableStateOf(3600 * 14) }

    LaunchedEffect(Unit) {
        while (timeLeftSec > 0) {
            delay(1000)
            timeLeftSec--
        }
    }

    val hoursLeft = timeLeftSec / 3600
    val minsLeft = (timeLeftSec % 3600) / 60
    val secsLeft = timeLeftSec % 60

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .testTag("auctions_screen")
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Live Machinery Auctions", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Real-time competitive bidding on heavy equipment", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Surface(
                        color = Color.Red.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color.Red, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "LIVE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.Red)
                        }
                    }
                }
            }

            // Auction Items List
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(auctionList) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auction_card_${item.id}"),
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
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "⌛ ${hoursLeft}h ${minsLeft}m ${secsLeft}s Remaining",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IndustrialOrange,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "${item.totalBids} Total Bids",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(text = item.machineTitle, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${item.brand} • ${item.year} Model", fontSize = 12.sp, color = IndustrialOrange)

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Starting Price", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = "${country.currencySymbol} ${item.startingPrice.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "Current Top Bid", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "${country.currencySymbol} ${item.currentBid.toInt()}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = IndustrialOrange
                                    )
                                    if (item.topBidderName != null) {
                                        Text(text = "Top: ${item.topBidderName}", fontSize = 10.sp, color = SafetyGreen)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Min Increment: +${country.currencySymbol} ${item.minBidIncrement.toInt()}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Button(
                                    onClick = { selectedAuctionForBid = item },
                                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Gavel, contentDescription = "Bid", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Place Live Bid", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Bidding Dialog
        if (selectedAuctionForBid != null) {
            val item = selectedAuctionForBid!!
            val minNextBid = item.currentBid + item.minBidIncrement

            AlertDialog(
                onDismissRequest = { selectedAuctionForBid = null },
                title = { Text(text = "Live Auction Bidding", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(text = item.machineTitle, fontWeight = FontWeight.Bold)
                        Text(text = "Current Top Bid: ${country.currencySymbol} ${item.currentBid.toInt()}", fontSize = 13.sp, color = IndustrialOrange)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(text = "Recommended Next Bid (+${item.minBidIncrement.toInt()}):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Button(
                            onClick = { customBidAmountText = minNextBid.toInt().toString() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Quick Bid: ${country.currencySymbol} ${minNextBid.toInt()}", color = IndustrialOrange, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customBidAmountText,
                            onValueChange = { customBidAmountText = it },
                            label = { Text("Custom Bid Amount (${country.currencySymbol})") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (bidSuccessAlert) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "🎉 You are now the HIGHEST BIDDER!", color = SafetyGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val amount = customBidAmountText.toDoubleOrNull() ?: minNextBid
                            val updatedList = auctionList.map {
                                if (it.id == item.id) {
                                    it.copy(currentBid = amount, totalBids = it.totalBids + 1, topBidderName = "You (Highest Bidder)")
                                } else it
                            }
                            auctionList = updatedList
                            bidSuccessAlert = true
                            onPlaceBid(item.id, amount)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Confirm Bid")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedAuctionForBid = null }) { Text("Close") }
                }
            )
        }
    }
}
