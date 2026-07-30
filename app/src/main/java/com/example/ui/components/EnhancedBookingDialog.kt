package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Booking
import com.example.data.model.Country
import com.example.data.model.CouponCode
import com.example.data.model.Machine
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedBookingDialog(
    primaryMachine: Machine,
    additionalCartMachines: List<Machine> = emptyList(),
    country: Country,
    walletBalance: Double,
    availableCoupons: List<CouponCode>,
    onDismiss: () -> Unit,
    onConfirmBooking: (List<Booking>, Boolean) -> Unit
) {
    var isInstantBooking by remember { mutableStateOf(true) }
    var selectedRatePeriod by remember { mutableStateOf("Daily") } // Hourly, Daily, Weekly, Monthly
    var rentalDuration by remember { mutableStateOf(3) } // days/hours
    var includeOperator by remember { mutableStateOf(primaryMachine.operatorIncluded) }
    var includeFuel by remember { mutableStateOf(primaryMachine.fuelIncluded) }
    var deliveryAddress by remember { mutableStateOf("Tehran Construction District 4, Site #82") }
    var customerPhone by remember { mutableStateOf("+98 912 987 6543") }
    var customerEmail by remember { mutableStateOf("client.contractor@build.com") }

    // Coupon handling
    var couponInput by remember { mutableStateOf("") }
    var appliedCoupon by remember { mutableStateOf<CouponCode?>(null) }
    var couponErrorMsg by remember { mutableStateOf("") }

    // Multi-machine selection toggle
    val allSelectedMachines = remember(additionalCartMachines) {
        listOf(primaryMachine) + additionalCartMachines
    }

    var payWithWallet by remember { mutableStateOf(true) }
    var contractAgreed by remember { mutableStateOf(true) }

    // Cost calculations
    val baseSubtotal = allSelectedMachines.sumOf { m ->
        val rate = when (selectedRatePeriod) {
            "Hourly" -> m.hourlyRate
            "Weekly" -> m.weeklyRate / 7.0
            "Monthly" -> m.monthlyRate / 30.0
            else -> m.dailyRate
        }
        rate * rentalDuration
    }

    val operatorFee = if (includeOperator) (50.0 * rentalDuration * allSelectedMachines.size) else 0.0
    val securityDeposit = 300.0 * allSelectedMachines.size

    val discountAmount = when {
        appliedCoupon != null && appliedCoupon!!.discountPercent > 0 -> baseSubtotal * appliedCoupon!!.discountPercent
        appliedCoupon != null && appliedCoupon!!.fixedDiscount > 0 -> appliedCoupon!!.fixedDiscount
        else -> 0.0
    }

    val finalTotal = (baseSubtotal + operatorFee + securityDeposit - discountAmount).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (!contractAgreed) return@Button
                    val bookingsToCreate = allSelectedMachines.map { machine ->
                        val machineBaseRate = when (selectedRatePeriod) {
                            "Hourly" -> machine.hourlyRate
                            "Weekly" -> machine.weeklyRate / 7.0
                            "Monthly" -> machine.monthlyRate / 30.0
                            else -> machine.dailyRate
                        }
                        val machineTotal = (machineBaseRate * rentalDuration) + (if (includeOperator) 50.0 * rentalDuration else 0.0) - (discountAmount / allSelectedMachines.size)

                        Booking(
                            id = "b_${System.currentTimeMillis()}_${machine.id}",
                            machineId = machine.id,
                            machineTitle = machine.title,
                            rentalType = selectedRatePeriod,
                            startDate = "2026-08-01",
                            endDate = "2026-08-${(1 + rentalDuration).toString().padStart(2, '0')}",
                            totalCost = machineTotal.coerceAtLeast(0.0),
                            currency = country.currencySymbol,
                            customerName = "Mohammad Rahimi",
                            status = if (isInstantBooking) "CONFIRMED" else "PENDING",
                            gpsLat = machine.lat,
                            gpsLng = machine.lng
                        )
                    }
                    onConfirmBooking(bookingsToCreate, payWithWallet)
                },
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                enabled = contractAgreed,
                modifier = Modifier.testTag("submit_enhanced_booking_button")
            ) {
                Text(if (isInstantBooking) "Instant Book Now (${country.currencySymbol} ${finalTotal.toInt()})" else "Send Booking Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PrecisionManufacturing, contentDescription = null, tint = IndustrialOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Machinery Customer Booking", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Booking Type Chip Row: Instant vs Scheduled
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isInstantBooking,
                        onClick = { isInstantBooking = true },
                        leadingIcon = { Icon(Icons.Default.FlashOn, contentDescription = null, tint = if (isInstantBooking) Color.White else IndustrialOrange) },
                        label = { Text("Instant Booking") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = IndustrialOrange, selectedLabelColor = Color.White)
                    )
                    FilterChip(
                        selected = !isInstantBooking,
                        onClick = { isInstantBooking = false },
                        leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                        label = { Text("Scheduled Request") }
                    )
                }

                Text("Machines in Reservation (${allSelectedMachines.size}):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = IndustrialOrange)
                allSelectedMachines.forEach { m ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(m.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("${m.brand} ${m.model} • ${m.city}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${country.currencySymbol} ${m.dailyRate.toInt()}/day", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = IndustrialOrange)
                        }
                    }
                }

                HorizontalDivider()
                Text("Rental Period & Multi-Day Duration", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Hourly", "Daily", "Weekly", "Monthly").forEach { period ->
                        FilterChip(
                            selected = selectedRatePeriod == period,
                            onClick = { selectedRatePeriod = period },
                            label = { Text(period, fontSize = 11.sp) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Duration ($selectedRatePeriod):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (rentalDuration > 1) rentalDuration-- }) {
                            Icon(Icons.Default.RemoveCircleOutline, contentDescription = null)
                        }
                        Text("$rentalDuration $selectedRatePeriod(s)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        IconButton(onClick = { rentalDuration++ }) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                        }
                    }
                }

                HorizontalDivider()
                Text("Operator & Delivery Site Info", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Certified Operator Included (+$50/day)", fontSize = 12.sp)
                    Switch(checked = includeOperator, onCheckedChange = { includeOperator = it })
                }

                OutlinedTextField(
                    value = deliveryAddress,
                    onValueChange = { deliveryAddress = it },
                    label = { Text("Delivery Project Address / GPS Site") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("Contact Phone") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = customerEmail,
                        onValueChange = { customerEmail = it },
                        label = { Text("Email (Invoice)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()
                Text("Coupons & Promotional Code", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = couponInput,
                        onValueChange = { couponInput = it.uppercase() },
                        label = { Text("Coupon Code (e.g. ROADRENT20)") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val match = availableCoupons.find { it.code.equals(couponInput, ignoreCase = true) }
                            if (match != null) {
                                appliedCoupon = match
                                couponErrorMsg = ""
                            } else {
                                couponErrorMsg = "Invalid Coupon Code!"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Apply")
                    }
                }

                if (appliedCoupon != null) {
                    Surface(color = SafetyGreen.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = "✓ Coupon '${appliedCoupon!!.code}' Applied: ${appliedCoupon!!.description}",
                            color = SafetyGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                if (couponErrorMsg.isNotEmpty()) {
                    Text(couponErrorMsg, color = Color.Red, fontSize = 11.sp)
                }

                HorizontalDivider()
                Text("Payment Method & Wallet Balance", fontWeight = FontWeight.Bold, fontSize = 13.sp)

                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = payWithWallet, onClick = { payWithWallet = true })
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text("Pay via RoadRent Customer Wallet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Available: ${country.currencySymbol} ${walletBalance.toInt()}", fontSize = 10.sp, color = IndustrialOrange)
                            }
                        }
                    }
                }

                // Financial Breakdown Summary
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Rental Base Cost:", fontSize = 11.sp)
                            Text("${country.currencySymbol} ${baseSubtotal.toInt()}", fontSize = 11.sp)
                        }
                        if (operatorFee > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Operator Fees:", fontSize = 11.sp)
                                Text("${country.currencySymbol} ${operatorFee.toInt()}", fontSize = 11.sp)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Security Refundable Deposit:", fontSize = 11.sp)
                            Text("${country.currencySymbol} ${securityDeposit.toInt()}", fontSize = 11.sp)
                        }
                        if (discountAmount > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Coupon Discount:", fontSize = 11.sp, color = SafetyGreen)
                                Text("-${country.currencySymbol} ${discountAmount.toInt()}", fontSize = 11.sp, color = SafetyGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                        HorizontalDivider()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Payable Amount:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${country.currencySymbol} ${finalTotal.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = IndustrialOrange)
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = contractAgreed, onCheckedChange = { contractAgreed = it })
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("I agree to the Digital Heavy Equipment Lease Agreement and Terms.", fontSize = 11.sp)
                }
            }
        }
    )
}
