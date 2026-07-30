package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppLanguage
import com.example.ui.components.MaintenanceLanguageHelper
import com.example.ui.theme.AmberYellow
import com.example.ui.theme.IndustrialOrange
import kotlin.math.roundToInt

private enum class MaintenanceSubTab(val titleKey: String, val icon: ImageVector) {
    SERVICES("tab_maintenance", Icons.Default.Build),
    TRANSPORT("tab_transport", Icons.Default.LocalShipping),
    AI_DIAGNOSIS("tab_ai", Icons.Default.Psychology),
    RECORDS("tab_records", Icons.Default.Assignment),
    NEARBY_MAP("tab_map", Icons.Default.Explore)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaintenanceLogisticsScreen(
    country: String,
    serviceProviders: List<ServiceProvider>,
    serviceRecords: List<MaintenanceServiceRecord>,
    transportBookings: List<TransportBooking>,
    walletBalance: Double,
    onRequestEmergency: (machineName: String, category: MaintenanceCategory, notes: String) -> Unit,
    onBookTransport: (machineName: String, transportType: MaintenanceTransportType, pickup: String, dest: String, distKm: Double, cost: Double) -> Unit,
    onAddServiceRecord: (MaintenanceServiceRecord) -> Unit,
    onPerformAiDiagnosis: suspend (imageContext: String) -> AiDiagnosisResult
) {
    val context = LocalContext.current
    var currentLang by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var activeSubTab by remember { mutableStateOf(MaintenanceSubTab.SERVICES) }
    var showEmergencyDialog by remember { mutableStateOf(false) }

    // Emergency Request Form State
    var emergencyMachine by remember { mutableStateOf("CAT 320D Excavator") }
    var emergencyCategory by remember { mutableStateOf(MaintenanceCategory.EMERGENCY_BREAKDOWN) }
    var emergencyNotes by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 3.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Handyman,
                                contentDescription = "Maintenance Icon",
                                tint = IndustrialOrange,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = MaintenanceLanguageHelper.getTranslation("module_title", currentLang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "24/7 Mobile Response • Lowbed Logistics • AI Diagnostics",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Wallet & Language row
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "\$${String.format("%.0f", walletBalance)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Language Selector Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(AppLanguage.values()) { lang ->
                            FilterChip(
                                selected = currentLang == lang,
                                onClick = { currentLang = lang },
                                label = { Text(lang.displayName, fontSize = 11.sp) },
                                leadingIcon = { Text(lang.flag, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Sub Tabs
                    ScrollableTabRow(
                        selectedTabIndex = activeSubTab.ordinal,
                        edgePadding = 0.dp,
                        divider = {}
                    ) {
                        MaintenanceSubTab.values().forEach { tab ->
                            Tab(
                                selected = activeSubTab == tab,
                                onClick = { activeSubTab = tab },
                                text = {
                                    Text(
                                        MaintenanceLanguageHelper.getTranslation(tab.titleKey, currentLang),
                                        fontWeight = if (activeSubTab == tab) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
                                    )
                                },
                                icon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showEmergencyDialog = true },
                icon = { Icon(Icons.Default.Warning, contentDescription = "Emergency SOS", tint = Color.White) },
                text = { Text(MaintenanceLanguageHelper.getTranslation("emergency_service", currentLang), color = Color.White, fontWeight = FontWeight.Bold) },
                containerColor = Color(0xFFD32F2F),
                modifier = Modifier.testTag("emergency_sos_fab")
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (activeSubTab) {
                MaintenanceSubTab.SERVICES -> MaintenanceServicesView(
                    lang = currentLang,
                    serviceProviders = serviceProviders,
                    onSelectCategory = { cat ->
                        emergencyCategory = cat
                        showEmergencyDialog = true
                    }
                )
                MaintenanceSubTab.TRANSPORT -> TransportLogisticsView(
                    lang = currentLang,
                    transportBookings = transportBookings,
                    onBookTransport = onBookTransport
                )
                MaintenanceSubTab.AI_DIAGNOSIS -> AiFaultDiagnosisView(
                    lang = currentLang,
                    onPerformDiagnosis = onPerformAiDiagnosis
                )
                MaintenanceSubTab.RECORDS -> ServiceRecordsView(
                    lang = currentLang,
                    records = serviceRecords,
                    onAddRecord = onAddServiceRecord
                )
                MaintenanceSubTab.NEARBY_MAP -> NearbyServicesMapView(
                    lang = currentLang,
                    providers = serviceProviders
                )
            }
        }

        // Emergency Request Modal Dialog
        if (showEmergencyDialog) {
            AlertDialog(
                onDismissRequest = { showEmergencyDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(MaintenanceLanguageHelper.getTranslation("emergency_service", currentLang))
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Immediate field repair unit with mobile scanner & spare parts will be dispatched to your GPS location.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = emergencyMachine,
                            onValueChange = { emergencyMachine = it },
                            label = { Text("Machine Model / Serial") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Select Service Required:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))

                        var expandedCategory by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expandedCategory,
                            onExpandedChange = { expandedCategory = !expandedCategory }
                        ) {
                            OutlinedTextField(
                                value = emergencyCategory.displayName,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedCategory,
                                onDismissRequest = { expandedCategory = false }
                            ) {
                                MaintenanceCategory.values().forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.displayName) },
                                        onClick = {
                                            emergencyCategory = cat
                                            expandedCategory = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = emergencyNotes,
                            onValueChange = { emergencyNotes = it },
                            label = { Text("Description of Issue / Noise") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Attachment preview buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { Toast.makeText(context, "Photo attached from camera", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(MaintenanceLanguageHelper.getTranslation("photo_upload", currentLang), fontSize = 11.sp)
                            }

                            OutlinedButton(
                                onClick = { Toast.makeText(context, "Engine audio recorded", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(MaintenanceLanguageHelper.getTranslation("video_upload", currentLang), fontSize = 11.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onRequestEmergency(emergencyMachine, emergencyCategory, emergencyNotes)
                            showEmergencyDialog = false
                            Toast.makeText(context, "Emergency SOS Request sent! Technician assigned.", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                    ) {
                        Text("DISPATCH TECHNICIAN NOW", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEmergencyDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 1. Maintenance Services Tab
// -----------------------------------------------------------------------------
@Composable
private fun MaintenanceServicesView(
    lang: AppLanguage,
    serviceProviders: List<ServiceProvider>,
    onSelectCategory: (MaintenanceCategory) -> Unit
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Banner Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.BuildCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Certified Machinery Mechanics & Field Technicians",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Mobile workshops equipped with OBD diagnostic tools, hydraulic presses & genuine OEM parts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // Maintenance Categories Header
        item {
            Text(
                text = "14 Maintenance & Repair Categories",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // 14 Categories Grid
        item {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.height(340.dp)
            ) {
                items(MaintenanceCategory.values()) { category ->
                    Card(
                        onClick = { onSelectCategory(category) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = getCategoryIcon(category),
                                contentDescription = null,
                                tint = IndustrialOrange,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = category.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Spare Parts Categories Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spare Parts Marketplace (12 Categories)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { Toast.makeText(context, "Redirecting to Spare Parts catalog", Toast.LENGTH_SHORT).show() }) {
                    Text("View All")
                }
            }
        }

        // Spare Parts Horizontal Chips
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(MaintenanceSparePartCategory.values()) { partCat ->
                    SuggestionChip(
                        onClick = { Toast.makeText(context, "Browsing ${partCat.displayName}", Toast.LENGTH_SHORT).show() },
                        label = { Text(partCat.displayName, fontSize = 12.sp) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
            }
        }

        // Featured Field Technicians
        item {
            Text(
                text = "Top Rated Service Providers Near You",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(serviceProviders) { provider ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = IndustrialOrange.copy(alpha = 0.15f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Engineering, contentDescription = null, tint = IndustrialOrange)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(provider.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(provider.serviceCategory.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = AmberYellow, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("${provider.rating} (${provider.reviewCount} reviews) • ${provider.distanceKm} km away", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Button(
                        onClick = { Toast.makeText(context, "Calling ${provider.phone}", Toast.LENGTH_SHORT).show() },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Call", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

private fun getCategoryIcon(cat: MaintenanceCategory): ImageVector {
    return when (cat) {
        MaintenanceCategory.MOBILE_MECHANIC -> Icons.Default.Build
        MaintenanceCategory.HYDRAULIC_REPAIR -> Icons.Default.Water
        MaintenanceCategory.ENGINE_REPAIR -> Icons.Default.Engineering
        MaintenanceCategory.GEARBOX_REPAIR -> Icons.Default.Settings
        MaintenanceCategory.ELECTRICAL_REPAIR -> Icons.Default.ElectricalServices
        MaintenanceCategory.WELDING -> Icons.Default.Handyman
        MaintenanceCategory.TIRE_REPAIR -> Icons.Default.TireRepair
        MaintenanceCategory.OIL_CHANGE -> Icons.Default.Opacity
        MaintenanceCategory.GREASING -> Icons.Default.OilBarrel
        MaintenanceCategory.FUEL_DELIVERY -> Icons.Default.LocalGasStation
        MaintenanceCategory.BATTERY_REPLACEMENT -> Icons.Default.BatteryChargingFull
        MaintenanceCategory.EMERGENCY_BREAKDOWN -> Icons.Default.Warning
        MaintenanceCategory.PREVENTIVE_MAINTENANCE -> Icons.Default.Schedule
        MaintenanceCategory.MACHINE_INSPECTION -> Icons.Default.Verified
    }
}

// -----------------------------------------------------------------------------
// 2. Transportation & Lowbed Logistics Tab
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransportLogisticsView(
    lang: AppLanguage,
    transportBookings: List<TransportBooking>,
    onBookTransport: (machineName: String, transportType: MaintenanceTransportType, pickup: String, dest: String, distKm: Double, cost: Double) -> Unit
) {
    val context = LocalContext.current
    var machineTitle by remember { mutableStateOf("Komatsu D155A Bulldozer (40T)") }
    var selectedType by remember { mutableStateOf(MaintenanceTransportType.LOWBED_TRAILER) }
    var pickupAddress by remember { mutableStateOf("Tehran Industrial Zone Phase 2") }
    var destAddress by remember { mutableStateOf("Qazvin Highway Project Site #4") }
    var distanceKmSlider by remember { mutableStateOf(65.0f) }

    val calculatedCost = remember(selectedType, distanceKmSlider) {
        distanceKmSlider * selectedType.baseRatePerKm
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Transport Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Heavy Machinery Hauling & Lowbed Logistics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Book certified lowbed trailers, multi-axle modular haulers, and escort vehicles with real-time GPS route tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Booking Form Card
        item {
            Card(
                elevation = CardDefaults.cardElevation(3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = MaintenanceLanguageHelper.getTranslation("heavy_transport_booking", lang),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = machineTitle,
                        onValueChange = { machineTitle = it },
                        label = { Text("Machine Model / Weight") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Transport Service Type:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))

                    var expandedType by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedType,
                        onExpandedChange = { expandedType = !expandedType }
                    ) {
                        OutlinedTextField(
                            value = selectedType.displayName,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedType) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedType,
                            onDismissRequest = { expandedType = false }
                        ) {
                            MaintenanceTransportType.values().forEach { type ->
                                DropdownMenuItem(
                                    text = { Text("${type.displayName} (\$${type.baseRatePerKm}/km)") },
                                    onClick = {
                                        selectedType = type
                                        expandedType = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = pickupAddress,
                        onValueChange = { pickupAddress = it },
                        label = { Text(MaintenanceLanguageHelper.getTranslation("pickup", lang)) },
                        leadingIcon = { Icon(Icons.Default.MyLocation, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = destAddress,
                        onValueChange = { destAddress = it },
                        label = { Text(MaintenanceLanguageHelper.getTranslation("destination", lang)) },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFD32F2F)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${MaintenanceLanguageHelper.getTranslation("distance", lang)}: ${distanceKmSlider.roundToInt()} km",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Est. Cost: \$${String.format("%.2f", calculatedCost)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = IndustrialOrange
                        )
                    }

                    Slider(
                        value = distanceKmSlider,
                        onValueChange = { distanceKmSlider = it },
                        valueRange = 10f..500f,
                        steps = 49
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onBookTransport(
                                machineTitle,
                                selectedType,
                                pickupAddress,
                                destAddress,
                                distanceKmSlider.toDouble(),
                                calculatedCost
                            )
                            Toast.makeText(context, "Transport booking dispatched! Lowbed assigned.", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Confirm Transport Booking (\$${String.format("%.2f", calculatedCost)})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active Transport Bookings & Tracking
        item {
            Text(
                text = "Active & In-Transit Heavy Transport Bookings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(transportBookings) { booking ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(containerColor = IndustrialOrange) {
                            Text(booking.status, color = Color.White, modifier = Modifier.padding(4.dp))
                        }
                        Text(booking.bookingNumber, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(booking.machineName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(booking.transportType.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SubdirectoryArrowRight, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("From: ${booking.pickupLocation} ➔ To: ${booking.destinationLocation}", style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Simulated Route GPS Card
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth().height(90.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                            // Canvas GPS Route Simulation
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLine(
                                    color = Color.LightGray,
                                    start = Offset(40f, size.height / 2),
                                    end = Offset(size.width - 40f, size.height / 2),
                                    strokeWidth = 6f
                                )
                                drawCircle(
                                    color = Color(0xFF2E7D32),
                                    radius = 12f,
                                    center = Offset(40f, size.height / 2)
                                )
                                drawCircle(
                                    color = Color(0xFFD32F2F),
                                    radius = 12f,
                                    center = Offset(size.width - 40f, size.height / 2)
                                )
                                drawCircle(
                                    color = IndustrialOrange,
                                    radius = 16f,
                                    center = Offset(size.width * 0.45f, size.height / 2)
                                )
                            }

                            Row(
                                modifier = Modifier.align(Alignment.BottomStart),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Driver: ${booking.driverName} • ETA: ${booking.eta}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { Toast.makeText(context, "Calling Driver ${booking.driverPhone}", Toast.LENGTH_SHORT).show() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call Driver", fontSize = 11.sp)
                        }

                        Button(
                            onClick = { Toast.makeText(context, "Opening Live Route GPS", Toast.LENGTH_SHORT).show() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Live GPS", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 3. AI Fault Diagnosis View
// -----------------------------------------------------------------------------
@Composable
private fun AiFaultDiagnosisView(
    lang: AppLanguage,
    onPerformDiagnosis: suspend (imageContext: String) -> AiDiagnosisResult
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var photoDescription by remember { mutableStateOf("Hydraulic oil leaking near main boom cylinder piston seal") }
    var isAnalyzing by remember { mutableStateOf(false) }
    var diagnosisResult by remember { mutableStateOf<AiDiagnosisResult?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = MaintenanceLanguageHelper.getTranslation("ai_fault_diagnosis", lang),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = "Upload machine fault photo or sound recording. RoadRent AI vision model analyzes components, suggests parts, and estimates repair costs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }

        item {
            Card(
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Machine Vision Inspection Input", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Simulated Photo Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Click to Upload Machine Fault Photo / Video", style = MaterialTheme.typography.bodySmall)
                            Text("Supports JPG, PNG, MP4, MP3", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = photoDescription,
                        onValueChange = { photoDescription = it },
                        label = { Text("Fault Symptoms / Noises Observed") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            isAnalyzing = true
                            coroutineScope.launch {
                                val result = onPerformDiagnosis(photoDescription)
                                diagnosisResult = result
                                isAnalyzing = false
                            }
                        },
                        enabled = !isAnalyzing,
                        modifier = Modifier.fillMaxWidth().testTag("run_ai_diagnosis_btn")
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing with RoadRent AI...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RUN AI FAULT DIAGNOSIS", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Diagnosis Results Display
        diagnosisResult?.let { result ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("AI Diagnostic Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Badge(containerColor = Color(0xFF2E7D32)) {
                                Text("${(result.confidenceScore * 100).toInt()}% Match", color = Color.White, modifier = Modifier.padding(4.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Machine Identified: ${result.machineModel}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        // Faults
                        Text(MaintenanceLanguageHelper.getTranslation("possible_faults", lang), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.height(4.dp))
                        result.detectedFaults.forEach { fault ->
                            Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(fault, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Recommended Parts
                        Text(MaintenanceLanguageHelper.getTranslation("required_parts", lang), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        result.recommendedParts.forEach { part ->
                            Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(part, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Cost & Time Estimation Card
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(MaintenanceLanguageHelper.getTranslation("repair_cost", lang), style = MaterialTheme.typography.labelSmall)
                                    Text("\$${String.format("%.2f", result.estimatedRepairCost)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(MaintenanceLanguageHelper.getTranslation("repair_time", lang), style = MaterialTheme.typography.labelSmall)
                                    Text("${result.estimatedRepairHours} Hours", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Action Buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { Toast.makeText(context, "Added recommended parts to order cart", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Order Parts", fontSize = 12.sp)
                            }

                            Button(
                                onClick = { Toast.makeText(context, "Dispatched mechanic based on AI diagnosis", Toast.LENGTH_SHORT).show() },
                                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Book Repair", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 4. Service Records & Passport View
// -----------------------------------------------------------------------------
@Composable
private fun ServiceRecordsView(
    lang: AppLanguage,
    records: List<MaintenanceServiceRecord>,
    onAddRecord: (MaintenanceServiceRecord) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Digital Machine Passport & Service History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Official maintenance logbooks and inspection reports", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Service Log", tint = IndustrialOrange)
                }
            }
        }

        items(records) { record ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(record.machineName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Badge(containerColor = if (record.status == "COMPLETED") Color(0xFF2E7D32) else IndustrialOrange) {
                            Text(record.status, color = Color.White, modifier = Modifier.padding(4.dp))
                        }
                    }

                    Text("S/N: ${record.machineSerial} • Op Hours: ${record.operatingHours} hrs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Service: ${record.serviceType}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("Technician: ${record.technicianName} • Date: ${record.date}", style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Report Notes:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text(record.reportNotes, style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Parts Replaced: ${record.partsReplaced.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { Toast.makeText(context, "Downloading Official Invoice PDF for ${record.id}", Toast.LENGTH_SHORT).show() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFD32F2F))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(MaintenanceLanguageHelper.getTranslation("invoice_pdf", lang), fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = { Toast.makeText(context, "Opening Official Service Contract", Toast.LENGTH_SHORT).show() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(MaintenanceLanguageHelper.getTranslation("service_contract", lang), fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 5. Nearby Services Radar & Map View
// -----------------------------------------------------------------------------
@Composable
private fun NearbyServicesMapView(
    lang: AppLanguage,
    providers: List<ServiceProvider>
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("ALL") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Nearby Maintenance Radar & Map", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("Locate mechanics, repair shops, fuel stations & spare parts stores around your site", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(10.dp))

        // Radar Filters
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val filters = listOf("ALL", "Mechanics", "Repair Shops", "Fuel Stations", "Spare Parts")
            items(filters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Interactive Canvas Simulated Radar Map
        Card(
            modifier = Modifier.fillMaxWidth().height(260.dp),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize().background(Color(0xFF1B2A38))) {
                    val center = Offset(size.width / 2, size.height / 2)
                    drawCircle(color = Color(0xFF2C3E50), radius = 200f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                    drawCircle(color = Color(0xFF2C3E50), radius = 380f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))

                    // Center user machine marker
                    drawCircle(color = IndustrialOrange, radius = 18f, center = center)

                    // Provider Markers
                    drawCircle(color = Color(0xFF4CAF50), radius = 12f, center = Offset(center.x + 120f, center.y - 80f))
                    drawCircle(color = Color(0xFF2196F3), radius = 12f, center = Offset(center.x - 140f, center.y + 90f))
                    drawCircle(color = Color(0xFFFF9800), radius = 12f, center = Offset(center.x + 90f, center.y + 130f))
                }

                Column(
                    modifier = Modifier.padding(12.dp).align(Alignment.BottomStart)
                ) {
                    Badge(containerColor = IndustrialOrange) {
                        Text("Live Radar Active • 5 Service Units Online", modifier = Modifier.padding(4.dp), color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Dispatched Radar List:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            items(providers) { provider ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(provider.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("${provider.serviceCategory.displayName} • ${provider.distanceKm} km", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { Toast.makeText(context, "Navigating to ${provider.name}", Toast.LENGTH_SHORT).show() }) {
                            Text("Navigate")
                        }
                    }
                }
            }
        }
    }
}
