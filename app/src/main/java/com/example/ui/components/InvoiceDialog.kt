package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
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
fun InvoiceDialog(
    booking: Booking,
    country: Country,
    onDismiss: () -> Unit
) {
    val invoiceNo = remember(booking.id) { "INV-2026-${booking.id.takeLast(6).uppercase()}" }
    var isShared by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = { isShared = true },
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isShared) "Invoice Shared ✓" else "Share / Export Invoice")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = IndustrialOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Itemized Machinery Invoice", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("RoadRent Heavy Fleet Ltd.", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(invoiceNo, fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 12.sp)
                        }
                        Text("Date: 2026-07-29 • Billed to: ${booking.customerName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Text("Itemized Charges", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                TableLine("Heavy Machine Rental (${booking.machineTitle})", "${country.currencySymbol} ${(booking.totalCost * 0.75).toInt()}")
                TableLine("Certified Machinery Operator Service", "${country.currencySymbol} ${(booking.totalCost * 0.15).toInt()}")
                TableLine("Dispatch & Logistics Insurance Coverage", "${country.currencySymbol} ${(booking.totalCost * 0.10).toInt()}")
                TableLine("Security Escrow Deposit (Refundable)", "${country.currencySymbol} 300")

                HorizontalDivider()

                TableLine("Subtotal", "${country.currencySymbol} ${booking.totalCost.toInt() + 300}")
                TableLine("VAT / Tax (0% Exempt Construction)", "${country.currencySymbol} 0")

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Total Amount Paid:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${country.currencySymbol} ${(booking.totalCost + 300).toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = IndustrialOrange)
                }

                Surface(color = SafetyGreen.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Payment Status: PAID & SECURED IN ESCROW ✓", fontSize = 11.sp, color = SafetyGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    )
}

@Composable
private fun TableLine(label: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
        Text(amount, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}
