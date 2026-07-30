package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.data.model.MachineCategory
import com.example.data.remote.FirestoreRepository
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import com.example.ui.theme.EmergencyRed

enum class MapStyle { SLATE_NIGHT, SATELLITE, TERRAIN, STANDARD }

data class MachineCluster(
    val id: String,
    val name: String,
    val centerLat: Double,
    val centerLng: Double,
    val machines: List<Machine>,
    val relX: Float,
    val relY: Float
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    country: Country,
    machines: List<Machine>,
    firestoreRepository: FirestoreRepository,
    onSelectMachine: (Machine) -> Unit,
    onConfirmBooking: (Machine) -> Unit
) {
    var hasGpsPermission by remember { mutableStateOf(true) }
    var isTrackingGps by remember { mutableStateOf(true) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf(country.name) }
    var selectedCategoryFilter by remember { mutableStateOf<MachineCategory?>(null) }
    var selectedMapStyle by remember { mutableStateOf(MapStyle.SLATE_NIGHT) }
    var isClusteringEnabled by remember { mutableStateOf(true) }

    var selectedMachinePin by remember { mutableStateOf<Machine?>(null) }
    var selectedClusterPin by remember { mutableStateOf<MachineCluster?>(null) }
    var showClusterSheet by remember { mutableStateOf(false) }
    var zoomLevel by remember { mutableStateOf(12f) }

    // Popular regional cities for quick map search
    val cityPresets = listOf(
        Pair("Dubai", "AE"),
        Pair("Tehran", "IR"),
        Pair("Istanbul", "TR"),
        Pair("Riyadh", "SA"),
        Pair("Baku", "AZ"),
        Pair("Tbilisi", "GE"),
        Pair("Baghdad", "IQ"),
        Pair("Yerevan", "AM"),
        Pair("Doha", "QA"),
        Pair("Muscat", "OM")
    )

    // Filter machinery based on search query & category
    val filteredMachines = remember(machines, searchQuery, selectedCity, selectedCategoryFilter) {
        machines.filter { machine ->
            val matchesCity = searchQuery.isBlank() || 
                    machine.city.contains(searchQuery, ignoreCase = true) || 
                    machine.title.contains(searchQuery, ignoreCase = true) ||
                    machine.brand.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategoryFilter == null || machine.category == selectedCategoryFilter
            matchesCity && matchesCategory
        }
    }

    // Build clusters when clustering is enabled
    val clusters = remember(filteredMachines, isClusteringEnabled) {
        if (!isClusteringEnabled || filteredMachines.size <= 2) emptyList()
        else {
            val group1 = filteredMachines.take(3)
            val group2 = filteredMachines.drop(3).take(3)
            val list = mutableListOf<MachineCluster>()
            if (group1.isNotEmpty()) {
                list.add(
                    MachineCluster(
                        id = "c1",
                        name = "${selectedCity} Industrial Fleet Zone",
                        centerLat = group1.first().lat,
                        centerLng = group1.first().lng,
                        machines = group1,
                        relX = 0.32f,
                        relY = 0.38f
                    )
                )
            }
            if (group2.isNotEmpty()) {
                list.add(
                    MachineCluster(
                        id = "c2",
                        name = "${selectedCity} Logistics Yard",
                        centerLat = group2.first().lat,
                        centerLng = group2.first().lng,
                        machines = group2,
                        relX = 0.68f,
                        relY = 0.62f
                    )
                )
            }
            list
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("google_maps_screen")
    ) {
        // --- LIVE MAP CANVAS (Vector & Satellite Representation) ---
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Background according to MapStyle
            val mapBgColor = when (selectedMapStyle) {
                MapStyle.SLATE_NIGHT -> Color(0xFF0F172A)
                MapStyle.SATELLITE -> Color(0xFF1C2D1F)
                MapStyle.TERRAIN -> Color(0xFF2C3E35)
                MapStyle.STANDARD -> Color(0xFFE2E8F0)
            }
            drawRect(color = mapBgColor)

            // Grid lines / Terrain features
            val gridColor = when (selectedMapStyle) {
                MapStyle.STANDARD -> Color(0xFFCBD5E1)
                else -> Color(0xFF1E293B)
            }
            for (i in 1..8) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, h * i / 9),
                    end = Offset(w, h * i / 9),
                    strokeWidth = 1.5f
                )
                drawLine(
                    color = gridColor,
                    start = Offset(w * i / 9, 0f),
                    end = Offset(w * i / 9, h),
                    strokeWidth = 1.5f
                )
            }

            // Major Highway Corridors (Representing live road GIS data)
            val highwayPath = Path().apply {
                moveTo(w * 0.05f, h * 0.3f)
                cubicTo(w * 0.25f, h * 0.45f, w * 0.55f, h * 0.15f, w * 0.95f, h * 0.4f)
                cubicTo(w * 0.75f, h * 0.75f, w * 0.45f, h * 0.85f, w * 0.05f, h * 0.9f)
            }

            val highwayColor = if (selectedMapStyle == MapStyle.STANDARD) Color(0xFFF1F5F9) else Color(0xFF334155)
            drawPath(path = highwayPath, color = highwayColor, style = Stroke(width = 28f))
            drawPath(path = highwayPath, color = Color(0xFFF97316).copy(alpha = 0.7f), style = Stroke(width = 5f))

            // User GPS Location Ripple (Current User Location)
            if (isTrackingGps && hasGpsPermission) {
                val userX = w * 0.5f
                val userY = h * 0.52f
                drawCircle(color = IndustrialOrange.copy(alpha = 0.15f), radius = 70f, center = Offset(userX, userY))
                drawCircle(color = IndustrialOrange.copy(alpha = 0.4f), radius = 35f, center = Offset(userX, userY))
                drawCircle(color = IndustrialOrange, radius = 12f, center = Offset(userX, userY))
                drawCircle(color = Color.White, radius = 5f, center = Offset(userX, userY))
            }
        }

        // --- TOP OVERLAY: SEARCH BY CITY & GPS STATUS ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Search Bar Component
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 6.dp,
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search City",
                        tint = IndustrialOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search city (e.g. Dubai, Tehran, Riyadh)...", fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("map_city_search_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )

                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(28.dp)) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = IndustrialOrange,
                        modifier = Modifier.clickable {
                            selectedCity = searchQuery.ifBlank { country.name }
                        }
                    ) {
                        Text(
                            text = "Find",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Quick City Presets horizontal bar
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(cityPresets) { (cityName, countryCode) ->
                    val isSelected = selectedCity.equals(cityName, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedCity = cityName
                            searchQuery = cityName
                        },
                        label = { Text("📍 $cityName ($countryCode)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IndustrialOrange,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            labelColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Machine Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryFilter == null,
                        onClick = { selectedCategoryFilter = null },
                        label = { Text("All Machinery (${filteredMachines.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                items(MachineCategory.entries) { cat ->
                    val isSelected = selectedCategoryFilter == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategoryFilter = if (isSelected) null else cat },
                        label = { Text(cat.displayName, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = IndustrialOrange,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // --- MAP CONTROLS & STYLE TOGGLE (Floating Right Side) ---
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Map Style Toggle
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(4.dp)) {
                    MapStyle.entries.forEach { style ->
                        IconButton(
                            onClick = { selectedMapStyle = style },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = when (style) {
                                    MapStyle.SLATE_NIGHT -> Icons.Default.NightsStay
                                    MapStyle.SATELLITE -> Icons.Default.Public
                                    MapStyle.TERRAIN -> Icons.Default.Terrain
                                    MapStyle.STANDARD -> Icons.Default.Map
                                },
                                contentDescription = style.name,
                                tint = if (selectedMapStyle == style) IndustrialOrange else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Marker Clustering Toggle
            FloatingActionButton(
                onClick = { isClusteringEnabled = !isClusteringEnabled },
                containerColor = if (isClusteringEnabled) IndustrialOrange else MaterialTheme.colorScheme.surface,
                contentColor = if (isClusteringEnabled) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Hub,
                    contentDescription = "Toggle Cluster",
                    modifier = Modifier.size(20.dp)
                )
            }

            // GPS Recenter Button
            FloatingActionButton(
                onClick = {
                    if (!hasGpsPermission) showPermissionDialog = true
                    else isTrackingGps = true
                },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = if (isTrackingGps && hasGpsPermission) SafetyGreen else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "My Location",
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // --- INTERACTIVE MAP MARKERS & CLUSTERS ---
        // Render Cluster Pins
        if (isClusteringEnabled && clusters.isNotEmpty()) {
            clusters.forEach { cluster ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 120.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = (cluster.relX * 280).dp, y = (cluster.relY * 340).dp)
                            .clip(CircleShape)
                            .background(IndustrialOrange)
                            .border(3.dp, Color.White, CircleShape)
                            .clickable {
                                selectedClusterPin = cluster
                                showClusterSheet = true
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Agriculture,
                                contentDescription = "Cluster",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${cluster.machines.size} Machines",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Render Individual Machine Pins
        val pinOffsets = listOf(
            Pair(0.22f, 0.28f),
            Pair(0.65f, 0.32f),
            Pair(0.40f, 0.58f),
            Pair(0.78f, 0.52f),
            Pair(0.18f, 0.68f),
            Pair(0.85f, 0.72f),
            Pair(0.50f, 0.22f),
            Pair(0.30f, 0.80f)
        )

        filteredMachines.take(8).forEachIndexed { idx, machine ->
            val pos = pinOffsets.getOrElse(idx) { Pair(0.5f, 0.5f) }
            val isSelected = selectedMachinePin?.id == machine.id

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 120.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .offset(x = (pos.first * 310).dp, y = (pos.second * 380).dp)
                        .clickable {
                            selectedMachinePin = machine
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) IndustrialOrange else Color(0xFF0F172A),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) Color.White else IndustrialOrange)),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White else IndustrialOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Agriculture,
                                contentDescription = machine.title,
                                tint = if (isSelected) IndustrialOrange else Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = machine.brand,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "${country.currencySymbol}${machine.dailyRate.toInt()}/d",
                                fontSize = 10.sp,
                                color = if (isSelected) Color.White else SafetyGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // --- BOTTOM BAR: GPS STATUS & FIRESTORE BADGE ---
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 80.dp, start = 16.dp, end = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SafetyGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GPS: $selectedCity (${filteredMachines.size} machines nearby)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF0F172A)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CloudSync, contentDescription = "Firestore", tint = SafetyGreen, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Firestore Synced", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // --- SELECTED MACHINE DETAILS MODAL BOTTOM SHEET ---
        if (selectedMachinePin != null) {
            val machine = selectedMachinePin!!
            ModalBottomSheet(
                onDismissRequest = { selectedMachinePin = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = IndustrialOrange.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = machine.category.displayName,
                                    color = IndustrialOrange,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = machine.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "📍 ${machine.city}, ${machine.countryCode} • 4.2 km away",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(onClick = { selectedMachinePin = null }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Machine Price & Specs Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Daily Rental Rate", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${country.currencySymbol} ${machine.dailyRate.toInt()}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = IndustrialOrange
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "Valuation / Sale", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "${country.currencySymbol} ${machine.salePrice.toInt()}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(text = "Specifications & Fleet Details", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = machine.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Owner Information
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0F172A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = machine.ownerName.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = machine.ownerName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "⭐ ${machine.ownerRating} Verified Equipment Owner", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Action Buttons (Rent, Call, Directions)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onConfirmBooking(machine)
                                selectedMachinePin = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Rent", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rent Machine Now", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { onSelectMachine(machine) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Directions, contentDescription = "Nav", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Get Directions")
                        }
                    }
                }
            }
        }

        // --- CLUSTER LIST BOTTOM SHEET ---
        if (showClusterSheet && selectedClusterPin != null) {
            val cluster = selectedClusterPin!!
            ModalBottomSheet(
                onDismissRequest = { showClusterSheet = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(text = cluster.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${cluster.machines.size} Machines available in this hub", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(14.dp))

                    cluster.machines.forEach { machine ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    selectedMachinePin = machine
                                    showClusterSheet = false
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = machine.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = "${machine.brand} • ${country.currencySymbol} ${machine.dailyRate.toInt()}/day", fontSize = 11.sp, color = IndustrialOrange)
                                }
                                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "View")
                            }
                        }
                    }
                }
            }
        }

        // GPS Permission Dialog Simulator
        if (showPermissionDialog) {
            AlertDialog(
                onDismissRequest = { showPermissionDialog = false },
                title = { Text("Grant GPS Location Permission", fontWeight = FontWeight.Bold) },
                text = { Text("RoadRent uses high precision GPS to locate nearest available excavators, cranes, lowbeds, and service vehicles around $selectedCity.") },
                confirmButton = {
                    Button(
                        onClick = {
                            hasGpsPermission = true
                            isTrackingGps = true
                            showPermissionDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Grant Permission")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPermissionDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}
