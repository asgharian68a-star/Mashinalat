package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Booking
import com.example.data.model.Country
import com.example.data.model.OwnerReview
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen

@Composable
fun BookingDetailDialog(
    booking: Booking,
    country: Country,
    onDismiss: () -> Unit,
    onCancelBooking: (String, String) -> Unit,
    onReportMachine: (String, String, String) -> Unit,
    onSubmitReview: (OwnerReview) -> Unit
) {
    var showContract by remember { mutableStateOf(false) }
    var showInvoice by remember { mutableStateOf(false) }

    var showCancelConfirm by remember { mutableStateOf(false) }
    var cancelReason by remember { mutableStateOf("Project schedule changed") }

    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("Mechanical fault on site") }

    var showReviewDialog by remember { mutableStateOf(false) }
    var ratingScore by remember { mutableStateOf(5.0f) }
    var reviewComment by remember { mutableStateOf("Machine performed exceptionally well!") }
    var reviewSubmitted by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
            ) {
                Text("Close")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = IndustrialOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Booking #${booking.id.takeLast(6).uppercase()}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Status Banner
                Surface(
                    color = when (booking.status) {
                        "CONFIRMED" -> SafetyGreen.copy(alpha = 0.15f)
                        "COMPLETED" -> MaterialTheme.colorScheme.primaryContainer
                        "CANCELLED" -> Color.Red.copy(alpha = 0.15f)
                        else -> IndustrialOrange.copy(alpha = 0.15f)
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Live Reservation Status", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = booking.status,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = when (booking.status) {
                                    "CONFIRMED" -> SafetyGreen
                                    "COMPLETED" -> MaterialTheme.colorScheme.onPrimaryContainer
                                    "CANCELLED" -> Color.Red
                                    else -> IndustrialOrange
                                }
                            )
                        }
                        Icon(
                            imageVector = when (booking.status) {
                                "CONFIRMED" -> Icons.Default.CheckCircle
                                "CANCELLED" -> Icons.Default.Cancel
                                else -> Icons.Default.LocalShipping
                            },
                            contentDescription = null,
                            tint = IndustrialOrange
                        )
                    }
                }

                // Live GPS Simulator Panel
                if (booking.status == "CONFIRMED" || booking.status == "EN_ROUTE") {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = SafetyGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Live GPS Dispatch Tracking", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Text("Lat: ${booking.gpsLat} • Lng: ${booking.gpsLng}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Driver Status: Heavy Lowboy Transporter is 12 km from project site. ETA: 35 mins.", fontSize = 11.sp, color = SafetyGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Text(booking.machineTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Rental Duration: ${booking.rentalType} (${booking.startDate} to ${booking.endDate})", fontSize = 11.sp)
                Text("Total Cost: ${country.currencySymbol} ${booking.totalCost.toInt()}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)

                HorizontalDivider()
                Text("Documents & Contracts", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showContract = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rental Contract", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = { showInvoice = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Itemized Invoice", fontSize = 11.sp)
                    }
                }

                HorizontalDivider()
                Text("Actions & Issues", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                // Rate & Review option if completed
                if (booking.status == "COMPLETED" || booking.status == "CONFIRMED") {
                    Button(
                        onClick = { showReviewDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (reviewSubmitted) "Review Submitted ★" else "Rate & Review Machine")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (booking.status != "CANCELLED") {
                        OutlinedButton(
                            onClick = { showCancelConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel & Refund", fontSize = 11.sp)
                        }
                    }

                    OutlinedButton(
                        onClick = { showReportDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.DarkGray),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ReportProblem, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Report Issue", fontSize = 11.sp)
                    }
                }
            }
        }
    )

    if (showContract) {
        RentalContractDialog(booking = booking, country = country, onDismiss = { showContract = false })
    }

    if (showInvoice) {
        InvoiceDialog(booking = booking, country = country, onDismiss = { showInvoice = false })
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            title = { Text("Cancel Booking & Request Refund?") },
            text = {
                Column {
                    Text("Are you sure you want to cancel booking #${booking.id}? 100% of ${country.currencySymbol} ${booking.totalCost.toInt()} will be instantly refunded to your RoadRent Customer Wallet.", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = cancelReason,
                        onValueChange = { cancelReason = it },
                        label = { Text("Cancellation Reason") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelBooking(booking.id, cancelReason)
                        showCancelConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Confirm Cancellation")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) {
                    Text("Keep Booking")
                }
            }
        )
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report Machine or Owner Issue") },
            text = {
                Column {
                    Text("Submit a dispute or safety report to RoadRent Admin team.", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        label = { Text("Issue Details / Breakdown Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportMachine(booking.machineId, booking.machineTitle, reportReason)
                        showReportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Text("Submit Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Rate & Review Machinery") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(booking.machineTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Rating: ${ratingScore.toInt()} / 5 Stars", fontSize = 12.sp, color = IndustrialOrange, fontWeight = FontWeight.Bold)

                    Slider(
                        value = ratingScore,
                        onValueChange = { ratingScore = it },
                        valueRange = 1.0f..5.0f,
                        steps = 3
                    )

                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        label = { Text("Your Review Comment") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rev = OwnerReview(
                            id = "rev_${System.currentTimeMillis()}",
                            customerName = booking.customerName,
                            machineTitle = booking.machineTitle,
                            rating = ratingScore,
                            comment = reviewComment,
                            date = "2026-07-29"
                        )
                        onSubmitReview(rev)
                        reviewSubmitted = true
                        showReviewDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Text("Submit Review")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
