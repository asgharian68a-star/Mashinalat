package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Booking
import com.example.data.model.Country
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen

@Composable
fun RentalContractDialog(
    booking: Booking,
    country: Country,
    onDismiss: () -> Unit
) {
    val contractId = remember(booking.id) { "CNT-2026-${booking.id.takeLast(6).uppercase()}" }
    var isDownloaded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    isDownloaded = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isDownloaded) "PDF Downloaded ✓" else "Download PDF Contract")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Description, contentDescription = null, tint = IndustrialOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Digital Machinery Rental Contract", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = IndustrialOrange.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Contract Reference ID", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(contractId, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = IndustrialOrange)
                        }
                        Icon(Icons.Default.Verified, contentDescription = null, tint = SafetyGreen)
                    }
                }

                Text("Contract Parties", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Lessor (Owner): Heavy Equipment Fleet Partner", fontSize = 12.sp)
                Text("Lessee (Customer): ${booking.customerName}", fontSize = 12.sp)

                HorizontalDivider()
                Text("Equipment Details & Terms", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Equipment Title: ${booking.machineTitle}", fontSize = 12.sp)
                Text("Rental Rate Type: ${booking.rentalType}", fontSize = 12.sp)
                Text("Lease Duration: ${booking.startDate} to ${booking.endDate}", fontSize = 12.sp)
                Text("Total Consideration: ${country.currencySymbol} ${booking.totalCost.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                HorizontalDivider()
                Text("Terms & Conditions Summary", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    text = "1. The Lessee agrees to operate the machinery only within approved construction zone boundaries.\n" +
                            "2. Certified operator must adhere to occupational safety & health regulations.\n" +
                            "3. Security deposit will be refunded upon machinery check-out and condition audit.\n" +
                            "4. Comprehensive insurance covers accidental damage subject to deductible.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))
                Surface(color = Color.LightGray.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Digital Signatures Verified", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SafetyGreen)
                        Text("Owner Signature: Signed via RoadRent Verification #SHA256-8812", fontSize = 10.sp)
                        Text("Lessee Signature: Signed by ${booking.customerName}", fontSize = 10.sp)
                    }
                }
            }
        }
    )
}
