package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Machine
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen

@Composable
fun AvailabilityCalendarDialog(
    machine: Machine,
    onDismiss: () -> Unit,
    onSaveDates: (List<String>) -> Unit
) {
    // Generate dates for August 2026 (1 to 31)
    val augustDays = (1..31).map { day ->
        val formattedDay = if (day < 10) "0$day" else "$day"
        "2026-08-$formattedDay"
    }

    var selectedDates by remember { mutableStateOf(machine.availableCalendarDates.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    onSaveDates(selectedDates.toList().sorted())
                },
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
            ) {
                Text("Save Availability")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = IndustrialOrange)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Availability Calendar - ${machine.title}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tap dates to mark as Available (Green) or Booked/Unavailable (Gray)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("August 2026", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = IndustrialOrange)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { d ->
                        Text(d, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                }

                Box(modifier = Modifier.height(240.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(augustDays) { dateStr ->
                            val dayNum = dateStr.takeLast(2)
                            val isAvailable = selectedDates.contains(dateStr)

                            Surface(
                                color = if (isAvailable) SafetyGreen.copy(alpha = 0.2f) else Color.LightGray.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable {
                                        selectedDates = if (isAvailable) {
                                            selectedDates - dateStr
                                        } else {
                                            selectedDates + dateStr
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = dayNum,
                                        fontSize = 12.sp,
                                        fontWeight = if (isAvailable) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isAvailable) SafetyGreen else Color.DarkGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
