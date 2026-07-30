package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Country
import com.example.data.model.Machine
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen

enum class MapFilter { ALL, MACHINES, WORKSHOPS, PARTS, FUEL_STATIONS }

@Composable
fun MapViewCompose(
    country: Country,
    machines: List<Machine>,
    onSelectMachine: (Machine) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(MapFilter.ALL) }
    var selectedMachinePin by remember { mutableStateOf<Machine?>(null) }
    var isTrackingGps by remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
            .testTag("interactive_map_view")
    ) {
        // High polish Custom Canvas Map Vector Representation
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Draw map background grid / terrain routes
            val roadPath = Path().apply {
                moveTo(width * 0.1f, height * 0.2f)
                cubicTo(width * 0.3f, height * 0.4f, width * 0.6f, height * 0.1f, width * 0.9f, height * 0.5f)
                cubicTo(width * 0.7f, height * 0.8f, width * 0.4f, height * 0.7f, width * 0.1f, height * 0.9f)
            }

            drawPath(
                path = roadPath,
                color = Color(0xFF334155),
                style = Stroke(width = 24f)
            )

            drawPath(
                path = roadPath,
                color = Color(0xFFF59E0B),
                style = Stroke(width = 4f)
            )

            // Secondary Roads grid
            for (i in 1..4) {
                drawLine(
                    color = Color(0xFF1E293B),
                    start = Offset(0f, height * i / 5),
                    end = Offset(width, height * i / 5),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color(0xFF1E293B),
                    start = Offset(width * i / 5, 0f),
                    end = Offset(width * i / 5, height),
                    strokeWidth = 2f
                )
            }

            // GPS Location Ripple (Simulated User Position)
            if (isTrackingGps) {
                val userX = width * 0.5f
                val userY = height * 0.55f
                drawCircle(color = IndustrialOrange.copy(alpha = 0.2f), radius = 48f, center = Offset(userX, userY))
                drawCircle(color = IndustrialOrange.copy(alpha = 0.5f), radius = 24f, center = Offset(userX, userY))
                drawCircle(color = IndustrialOrange, radius = 10f, center = Offset(userX, userY))
                drawCircle(color = Color.White, radius = 4f, center = Offset(userX, userY))
            }
        }

        // Filter chips bar at top of map
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(10.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MapFilter.entries.forEach { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter.name, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IndustrialOrange,
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFF1E293B).copy(alpha = 0.9f),
                        labelColor = Color.White
                    )
                )
            }
        }

        // Interactive Machine Location Pins overlaid on map canvas
        val pinPositions = listOf(
            Pair(0.25f, 0.35f),
            Pair(0.70f, 0.28f),
            Pair(0.35f, 0.72f),
            Pair(0.80f, 0.65f),
            Pair(0.15f, 0.60f)
        )

        machines.take(5).forEachIndexed { index, m ->
            val pos = pinPositions.getOrElse(index) { Pair(0.5f, 0.5f) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .offset(
                            x = (pos.first * 260).dp,
                            y = (pos.second * 180).dp
                        )
                        .clip(CircleShape)
                        .background(
                            if (selectedMachinePin?.id == m.id) IndustrialOrange else Color(0xFF1E293B)
                        )
                        .border(2.dp, IndustrialOrange, CircleShape)
                        .clickable {
                            selectedMachinePin = m
                            onSelectMachine(m)
                        }
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Agriculture,
                        contentDescription = m.title,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Map Controls: Recenter GPS, Zoom
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = { isTrackingGps = !isTrackingGps },
                containerColor = Color(0xFF1E293B),
                contentColor = if (isTrackingGps) IndustrialOrange else Color.White,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "GPS Location",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Bottom Selected Pin Info Banner
        if (selectedMachinePin != null) {
            val pin = selectedMachinePin!!
            Card(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.85f)
                    .padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.95f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pin.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "📍 ${pin.city}, ${pin.countryCode} • ${country.currencySymbol} ${pin.dailyRate.toInt()}/day",
                            fontSize = 11.sp,
                            color = IndustrialOrange
                        )
                    }
                    Button(
                        onClick = { onSelectMachine(pin) },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("View", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
