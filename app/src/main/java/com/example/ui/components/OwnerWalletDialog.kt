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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Country
import com.example.data.model.OwnerEarningsSummary
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import kotlinx.coroutines.launch

@Composable
fun OwnerWalletDialog(
    earnings: OwnerEarningsSummary,
    country: Country,
    onDismiss: () -> Unit,
    onWithdraw: suspend (Double) -> Boolean
) {
    val scope = rememberCoroutineScope()
    var withdrawAmountText by remember { mutableStateOf("") }
    var ibanInput by remember { mutableStateOf("IR88 0120 0000 0000 1234 5678 90") }
    var selectedBank by remember { mutableStateOf("Melli Bank / Ziraat / Emirates NBD") }
    var withdrawSuccessMsg by remember { mutableStateOf("") }
    var withdrawErrorMsg by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val amount = withdrawAmountText.toDoubleOrNull()
                    if (amount == null || amount <= 0) {
                        withdrawErrorMsg = "Please enter a valid withdrawal amount"
                        return@Button
                    }
                    if (amount > earnings.availableWalletBalance) {
                        withdrawErrorMsg = "Amount exceeds available wallet balance"
                        return@Button
                    }
                    scope.launch {
                        isProcessing = true
                        withdrawErrorMsg = ""
                        val success = onWithdraw(amount)
                        isProcessing = false
                        if (success) {
                            withdrawSuccessMsg = "Successfully requested withdrawal of ${country.currencySymbol} $amount to IBAN $ibanInput!"
                            withdrawAmountText = ""
                        } else {
                            withdrawErrorMsg = "Withdrawal failed. Please check funds."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                enabled = !isProcessing,
                modifier = Modifier.testTag("submit_withdraw_button")
            ) {
                Text("Process Withdrawal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = IndustrialOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Owner Wallet & Withdraw", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Wallet Balance Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Available Wallet Balance", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            text = "${country.currencySymbol} ${earnings.availableWalletBalance.toInt()}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IndustrialOrange
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Pending Escrow: ${country.currencySymbol} ${earnings.pendingPayouts.toInt()}", fontSize = 11.sp)
                            Text("Total Earned: ${country.currencySymbol} ${earnings.totalEarnings.toInt()}", fontSize = 11.sp)
                        }
                    }
                }

                if (withdrawSuccessMsg.isNotEmpty()) {
                    Surface(
                        color = SafetyGreen.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = withdrawSuccessMsg,
                            color = SafetyGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (withdrawErrorMsg.isNotEmpty()) {
                    Text(text = withdrawErrorMsg, color = Color.Red, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = withdrawAmountText,
                    onValueChange = { withdrawAmountText = it },
                    label = { Text("Withdrawal Amount (${country.currencySymbol})") },
                    placeholder = { Text("Max: ${earnings.availableWalletBalance.toInt()}") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = selectedBank,
                    onValueChange = { selectedBank = it },
                    label = { Text("Destination Bank") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ibanInput,
                    onValueChange = { ibanInput = it },
                    label = { Text("IBAN / Bank Account Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Payout Method & Escrow Security", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    text = "Payouts are automatically settled to your verified bank IBAN within 24 hours of rental completion.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}
