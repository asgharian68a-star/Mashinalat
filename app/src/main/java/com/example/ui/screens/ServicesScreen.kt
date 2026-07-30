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
import com.example.data.model.ServiceItem
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen

@Composable
fun ServicesScreen(
    country: Country,
    services: List<ServiceItem>,
    onRequestService: (ServiceItem) -> Unit
) {
    var selectedServiceTarget by remember { mutableStateOf<ServiceItem?>(null) }
    var serviceRequestedNotice by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .testTag("services_screen")
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Text(text = "Heavy Services & Support", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = "Mobile Repair, Lowbed Haulage, 24/7 Fuel & Site Inspection", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Quick Emergency Call Hotline Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = EmergencyRed.copy(alpha = 0.12f)),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(EmergencyRed))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Call, contentDescription = "Call", tint = EmergencyRed, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "24/7 Breakdown Emergency Line", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = EmergencyRed)
                        Text(text = "Instant mobile mechanic dispatch to your job site", fontSize = 11.sp)
                    }
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Call Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Service Providers List
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(services) { service ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("service_card_${service.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (service.isEmergency247) Icons.Default.Warning else Icons.Default.Build,
                                        contentDescription = service.serviceType,
                                        tint = if (service.isEmergency247) EmergencyRed else IndustrialOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = service.serviceType, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                                if (service.isEmergency247) {
                                    Surface(color = EmergencyRed, shape = RoundedCornerShape(4.dp)) {
                                        Text("24/7 HOTLINE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Provider: ${service.providerName}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = IndustrialOrange)
                            Text(text = "Coverage: ${service.city}, ${service.countryCode}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = service.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Rate: ${country.currencySymbol} ${service.hourlyCost.toInt()} / hr",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Button(
                                    onClick = { selectedServiceTarget = service },
                                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Dispatch Request", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Service Request Modal
        if (selectedServiceTarget != null) {
            val service = selectedServiceTarget!!
            AlertDialog(
                onDismissRequest = { selectedServiceTarget = null },
                title = { Text(text = "Dispatch ${service.serviceType}", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(text = "Provider: ${service.providerName}", fontWeight = FontWeight.Bold)
                        Text(text = "Direct Hotline: ${service.phone}", fontSize = 13.sp, color = IndustrialOrange)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            label = { Text("Your Jobsite GPS Address / Project Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (serviceRequestedNotice) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "✓ Dispatch request submitted to ${service.providerName}!", color = SafetyGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            serviceRequestedNotice = true
                            onRequestService(service)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Confirm Dispatch")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedServiceTarget = null }) { Text("Close") }
                }
            )
        }
    }
}
