package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkforceScreen(
    country: Country,
    workers: List<WorkerProfile>,
    contracts: List<DigitalWorkContract>,
    attendanceLogs: List<GpsAttendanceLog>,
    timesheets: List<TimesheetEntry>,
    payrolls: List<PayrollSummary>,
    chatMessages: List<WorkerChatMessage>,
    walletBalance: Double,
    onCreateContract: (WorkerProfile, HireDurationType, Int, String) -> Unit,
    onRecordAttendance: (String, String, Double, Double, Boolean) -> Unit,
    onAddTimesheet: (String, String, String, Double, Double, String) -> Unit,
    onProcessPayroll: (String, String, String, Double) -> Unit,
    onSendMessage: (String) -> Unit
) {
    var selectedCategoryFilter by remember { mutableStateOf<WorkerCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("All Cities") }
    var minExperienceYears by remember { mutableStateOf(0) }
    var maxHourlyRateFilter by remember { mutableStateOf(100.0) }
    var currentSubTab by remember { mutableStateOf(0) } // 0: Workers Marketplace, 1: Live Map, 2: Contracts & GPS, 3: Timesheet & Payroll

    var selectedWorkerForProfile by remember { mutableStateOf<WorkerProfile?>(null) }
    var selectedWorkerForHiring by remember { mutableStateOf<WorkerProfile?>(null) }
    var selectedWorkerForComm by remember { mutableStateOf<WorkerProfile?>(null) }
    var activeCommMode by remember { mutableStateOf("CHAT") } // "CHAT", "VOICE", "VIDEO"

    var showGpsAttendanceModal by remember { mutableStateOf(false) }
    var showTimesheetModal by remember { mutableStateOf(false) }
    var showPayrollModal by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    val cities = listOf("All Cities", "Tehran", "Esfahan", "Shiraz", "Mashhad", "Tabriz")

    val filteredWorkers = remember(workers, selectedCategoryFilter, searchQuery, selectedCity, minExperienceYears, maxHourlyRateFilter) {
        workers.filter { w ->
            (selectedCategoryFilter == null || w.category == selectedCategoryFilter) &&
            (searchQuery.isEmpty() || w.fullName.contains(searchQuery, ignoreCase = true) || w.skills.any { s -> s.contains(searchQuery, ignoreCase = true) }) &&
            (selectedCity == "All Cities" || w.city.equals(selectedCity, ignoreCase = true)) &&
            (w.experienceYears >= minExperienceYears) &&
            (w.hourlyRate <= maxHourlyRateFilter)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 80.dp)
                .testTag("workforce_screen")
        ) {
            // Header Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Engineering,
                                    contentDescription = "Workforce",
                                    tint = IndustrialOrange,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Workforce Marketplace", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Hire Certified Operators, Engineers & Specialized Site Labor",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = IndustrialOrange.copy(alpha = 0.12f),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(IndustrialOrange))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = "Verified", tint = IndustrialOrange, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("25 Worker Categories", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tab Selector Navigation Bar
                    TabRow(
                        selectedTabIndex = currentSubTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = IndustrialOrange
                    ) {
                        Tab(
                            selected = currentSubTab == 0,
                            onClick = { currentSubTab = 0 },
                            text = { Text("Marketplace", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = currentSubTab == 1,
                            onClick = { currentSubTab = 1 },
                            text = { Text("Live Map", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = currentSubTab == 2,
                            onClick = { currentSubTab = 2 },
                            text = { Text("Contracts & GPS", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                        Tab(
                            selected = currentSubTab == 3,
                            onClick = { currentSubTab = 3 },
                            text = { Text("Payroll", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }

            // Tab 0: Workers Marketplace
            if (currentSubTab == 0) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Search & Filters Bar
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            // Search Text Box
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search by name, skill (e.g. Vögele, GPS), or role...", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear")
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("workforce_search_input"),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // City & Experience Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // City Dropdown Chip / Selector
                                LazyRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(cities) { city ->
                                        FilterChip(
                                            selected = selectedCity == city,
                                            onClick = { selectedCity = city },
                                            label = { Text(city, fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = IndustrialOrange,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }

                                // Min Experience Filter Chip
                                FilterChip(
                                    selected = minExperienceYears > 0,
                                    onClick = { minExperienceYears = if (minExperienceYears == 0) 10 else 0 },
                                    label = { Text(if (minExperienceYears > 0) "10+ Yrs Exp" else "All Exp", fontSize = 11.sp) }
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // 25 Worker Category Horizontal Chips
                            Text(text = "Filter by Specialist Category (25 Options):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedCategoryFilter == null,
                                        onClick = { selectedCategoryFilter = null },
                                        label = { Text("All Categories (${WorkerCategory.entries.size})", fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = IndustrialOrange,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                                items(WorkerCategory.entries) { cat ->
                                    FilterChip(
                                        selected = selectedCategoryFilter == cat,
                                        onClick = { selectedCategoryFilter = if (selectedCategoryFilter == cat) null else cat },
                                        label = { Text(cat.displayName, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = IndustrialOrange,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Worker Cards List
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredWorkers) { worker ->
                            WorkerCardItem(
                                worker = worker,
                                country = country,
                                onSelectProfile = { selectedWorkerForProfile = worker },
                                onSelectHire = { selectedWorkerForHiring = worker },
                                onSelectComm = { workerTarget, mode ->
                                    selectedWorkerForComm = workerTarget
                                    activeCommMode = mode
                                }
                            )
                        }
                    }
                }
            }

            // Tab 1: Live Worker Map View
            if (currentSubTab == 1) {
                WorkforceMapView(
                    country = country,
                    workers = filteredWorkers,
                    onSelectWorker = { selectedWorkerForProfile = it }
                )
            }

            // Tab 2: Contracts & GPS Attendance
            if (currentSubTab == 2) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Quick Action GPS Check-in Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MyLocation, contentDescription = "GPS", tint = IndustrialOrange)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("GPS Site Attendance Tracker", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = SafetyGreen) {
                                    Text("GPS active", fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Real-time geofenced clock in/out with coordinates log for on-site personnel.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        onRecordAttendance(contracts.firstOrNull()?.id ?: "wc1", "Alireza Hosseini", 35.6892, 51.3890, true)
                                        showGpsAttendanceModal = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("GPS Check-In", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        onRecordAttendance(contracts.firstOrNull()?.id ?: "wc1", "Alireza Hosseini", 35.6895, 51.3892, false)
                                        showGpsAttendanceModal = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("GPS Check-Out", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Active Contracts List Header
                    Text("Active Digital Work Contracts (${contracts.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    contracts.forEach { contract ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Contract #${contract.id.takeLast(6).uppercase()}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Surface(shape = RoundedCornerShape(4.dp), color = SafetyGreen) {
                                        Text(contract.status, fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Worker: ${contract.workerName} (${contract.categoryName})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = IndustrialOrange)
                                Text("Employer: ${contract.employerName}", fontSize = 12.sp)
                                Text("Terms: ${contract.durationUnits} ${contract.hireDurationType.lowercase()}(s) @ ${country.currencySymbol} ${contract.ratePerUnit.toInt()}/${contract.hireDurationType.take(2).lowercase()}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Jobsite: ${contract.jobsiteAddress}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Total Escrow Amount: ${country.currencySymbol} ${contract.totalContractAmount.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Verified, contentDescription = "Signed", tint = SafetyGreen, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Dual Signed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SafetyGreen)
                                    }
                                }
                            }
                        }
                    }

                    // GPS Attendance Logs Section
                    Text("Live GPS Check-in Logs", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    attendanceLogs.forEach { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(log.workerName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("In: ${log.checkInTime} • Out: ${if(log.checkOutTime.isEmpty()) "Active on Site" else log.checkOutTime}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("GPS: ${log.checkInLat}, ${log.checkInLng}", fontSize = 10.sp, color = IndustrialOrange)
                                }
                                Surface(shape = RoundedCornerShape(4.dp), color = if (log.status == "CHECKED_IN") IndustrialOrange else SafetyGreen) {
                                    Text(log.status, fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Tab 3: Timesheet & Payroll
            if (currentSubTab == 3) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Bar for Payroll
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Timesheet & Automated Site Payroll", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Automatic tax, social security deduction, & instant escrow disbursement.", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { showTimesheetModal = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Log Timesheet Hours", fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { showPayrollModal = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen)
                                ) {
                                    Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Run Payroll", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    // Timesheet Log List
                    Text("Approved Timesheets", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    timesheets.forEach { ts ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ts.workerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(ts.date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Task: ${ts.taskDescription}", fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Regular: ${ts.regularHours} hrs | OT: ${ts.overtimeHours} hrs", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = IndustrialOrange)
                                    Surface(shape = RoundedCornerShape(4.dp), color = SafetyGreen) {
                                        Text("Supervisor Approved ✓", fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Payroll Summaries List
                    Text("Executed Payroll Summaries", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    payrolls.forEach { py ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(py.workerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Surface(shape = RoundedCornerShape(4.dp), color = SafetyGreen) {
                                        Text(py.status, fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Period: ${py.period} (${py.totalHours} Total Hours)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Gross Pay: ${country.currencySymbol} ${py.grossPay.toInt()}", fontSize = 12.sp)
                                        Text("Social Sec (7%): -${country.currencySymbol} ${py.insuranceDeduction.toInt()}", fontSize = 11.sp, color = EmergencyRed)
                                        Text("Income Tax (5%): -${country.currencySymbol} ${py.taxDeduction.toInt()}", fontSize = 11.sp, color = EmergencyRed)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Net Payout", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${country.currencySymbol} ${py.netPayout.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = SafetyGreen)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dialog 1: Worker Profile Detail Modal
        if (selectedWorkerForProfile != null) {
            WorkerProfileDetailModal(
                worker = selectedWorkerForProfile!!,
                country = country,
                onDismiss = { selectedWorkerForProfile = null },
                onHire = {
                    val target = selectedWorkerForProfile
                    selectedWorkerForProfile = null
                    selectedWorkerForHiring = target
                },
                onComm = { mode ->
                    val target = selectedWorkerForProfile
                    selectedWorkerForProfile = null
                    selectedWorkerForComm = target
                    activeCommMode = mode
                }
            )
        }

        // Dialog 2: Digital Work Contract & Hiring Modal
        if (selectedWorkerForHiring != null) {
            DigitalWorkContractHireModal(
                worker = selectedWorkerForHiring!!,
                country = country,
                walletBalance = walletBalance,
                onDismiss = { selectedWorkerForHiring = null },
                onConfirmContract = { durationType, units, jobsite ->
                    onCreateContract(selectedWorkerForHiring!!, durationType, units, jobsite)
                    selectedWorkerForHiring = null
                    currentSubTab = 2 // Switch to active contracts tab
                }
            )
        }

        // Dialog 3: Communication Suite Modal (Chat, Voice, Video)
        if (selectedWorkerForComm != null) {
            WorkerCommunicationModal(
                worker = selectedWorkerForComm!!,
                initialMode = activeCommMode,
                chatMessages = chatMessages,
                onDismiss = { selectedWorkerForComm = null },
                onSendMessage = onSendMessage
            )
        }

        // Dialog 4: GPS Attendance Modal
        if (showGpsAttendanceModal) {
            AlertDialog(
                onDismissRequest = { showGpsAttendanceModal = false },
                title = { Text("GPS Geofenced Attendance Logged", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("✓ Location verified via satellite GPS.", color = SafetyGreen, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Jobsite: Tehran Northern Highway Site B", fontSize = 12.sp)
                        Text("Coordinates: Lat 35.6892, Lng 51.3890 (Accuracy: 1.8 meters)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Timestamp: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    Button(onClick = { showGpsAttendanceModal = false }, colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)) {
                        Text("OK")
                    }
                }
            )
        }

        // Dialog 5: Log Timesheet Hours Modal
        if (showTimesheetModal) {
            var dateInput by remember { mutableStateOf("2026-07-29") }
            var regHoursInput by remember { mutableStateOf("8.0") }
            var otHoursInput by remember { mutableStateOf("1.5") }
            var taskInput by remember { mutableStateOf("Grading highway sub-base with motor grader") }

            AlertDialog(
                onDismissRequest = { showTimesheetModal = false },
                title = { Text("Log Daily Worker Timesheet", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = dateInput, onValueChange = { dateInput = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = regHoursInput, onValueChange = { regHoursInput = it }, label = { Text("Regular Hours Worked") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = otHoursInput, onValueChange = { otHoursInput = it }, label = { Text("Overtime Hours") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = taskInput, onValueChange = { taskInput = it }, label = { Text("Task Description") }, modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val r = regHoursInput.toDoubleOrNull() ?: 8.0
                            val ot = otHoursInput.toDoubleOrNull() ?: 0.0
                            onAddTimesheet("w1", "Alireza Hosseini", dateInput, r, ot, taskInput)
                            showTimesheetModal = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                    ) {
                        Text("Submit for Supervisor Sign-off")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTimesheetModal = false }) { Text("Cancel") }
                }
            )
        }

        // Dialog 6: Run Payroll Modal
        if (showPayrollModal) {
            var periodInput by remember { mutableStateOf("July 2026 Final") }
            var grossPayInput by remember { mutableStateOf("1500.0") }

            AlertDialog(
                onDismissRequest = { showPayrollModal = false },
                title = { Text("Execute Site Payroll & Payout", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Calculate net payout after 7% social security & 5% tax deduction.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = periodInput, onValueChange = { periodInput = it }, label = { Text("Pay Period") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = grossPayInput, onValueChange = { grossPayInput = it }, label = { Text("Gross Earnings Amount ($)") }, modifier = Modifier.fillMaxWidth())
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val gross = grossPayInput.toDoubleOrNull() ?: 1500.0
                            onProcessPayroll("w1", "Alireza Hosseini", periodInput, gross)
                            showPayrollModal = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen)
                    ) {
                        Text("Disburse Net Payroll")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPayrollModal = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun WorkerCardItem(
    worker: WorkerProfile,
    country: Country,
    onSelectProfile: () -> Unit,
    onSelectHire: () -> Unit,
    onSelectComm: (WorkerProfile, String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("worker_card_${worker.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(IndustrialOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = worker.fullName.take(1),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = IndustrialOrange
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = worker.fullName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = worker.category.displayName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Rating & Exp Badge
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = "Rating", tint = Color(0xFFFFB800), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("${worker.rating} (${worker.reviewCount})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("${worker.experienceYears} Yrs Exp", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(text = worker.bioResume, fontSize = 12.sp, maxLines = 2, color = MaterialTheme.colorScheme.onSurface)

            Spacer(modifier = Modifier.height(8.dp))

            // Skills Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(worker.skills.take(3)) { skill ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(skill, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(10.dp))

            // Rates & Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Hourly: ${country.currencySymbol} ${worker.hourlyRate.toInt()}/hr", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                    Text("Daily: ${country.currencySymbol} ${worker.dailyRate.toInt()}/day", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { onSelectComm(worker, "CHAT") },
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = "Chat", tint = IndustrialOrange, modifier = Modifier.size(18.dp))
                    }

                    IconButton(
                        onClick = { onSelectComm(worker, "VOICE") },
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Call", tint = SafetyGreen, modifier = Modifier.size(18.dp))
                    }

                    Button(
                        onClick = onSelectProfile,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onSelectHire,
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Hire Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun WorkforceMapView(
    country: Country,
    workers: List<WorkerProfile>,
    onSelectWorker: (WorkerProfile) -> Unit
) {
    var selectedPin by remember { mutableStateOf<WorkerProfile?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0F172A))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val roadPath = Path().apply {
                moveTo(width * 0.15f, height * 0.2f)
                cubicTo(width * 0.4f, height * 0.1f, width * 0.7f, height * 0.5f, width * 0.85f, height * 0.8f)
            }
            drawPath(path = roadPath, color = Color(0xFF334155), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 12f))
        }

        // Worker Map Pins Overlay
        Box(modifier = Modifier.fillMaxSize()) {
            workers.forEachIndexed { idx, worker ->
                val offsetX = (0.2f + (idx * 0.18f)).coerceIn(0.1f, 0.85f)
                val offsetY = (0.3f + ((idx % 3) * 0.22f)).coerceIn(0.15f, 0.85f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, top = 16.dp)
                ) {
                    Surface(
                        onClick = { selectedPin = worker },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(
                                x = (offsetX * 260 - 130).dp,
                                y = (offsetY * 300 - 150).dp
                            ),
                        shape = RoundedCornerShape(20.dp),
                        color = IndustrialOrange,
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PersonPin, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(worker.fullName.split(" ").first(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            // Selected Pin Quick Overlay Card
            if (selectedPin != null) {
                val target = selectedPin!!
                Card(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(target.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${target.category.displayName} • ${target.city}", fontSize = 12.sp, color = IndustrialOrange)
                            Text("Rate: ${country.currencySymbol} ${target.hourlyRate.toInt()}/hr", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = { onSelectWorker(target) },
                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                        ) {
                            Text("View Profile", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WorkerProfileDetailModal(
    worker: WorkerProfile,
    country: Country,
    onDismiss: () -> Unit,
    onHire: () -> Unit,
    onComm: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Bio & Resume, 1: Skills & Certs, 2: Calendar, 3: Reviews

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Profile Info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(IndustrialOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(worker.fullName.take(1), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(worker.fullName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(worker.category.displayName, fontSize = 13.sp, color = IndustrialOrange, fontWeight = FontWeight.SemiBold)
                        Text("${worker.city}, ${worker.countryCode} • ${worker.experienceYears} Years Exp", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Detail Tabs
                TabRow(selectedTabIndex = activeTab) {
                    Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Resume", fontSize = 11.sp) })
                    Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Certs & License", fontSize = 11.sp) })
                    Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Calendar", fontSize = 11.sp) })
                    Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text("Reviews (${worker.reviewCount})", fontSize = 11.sp) })
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (activeTab == 0) {
                    Text("Professional Summary & Resume", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(worker.bioResume, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Hiring Rates", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hourly: ${country.currencySymbol} ${worker.hourlyRate.toInt()}/hr", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                        Text("Daily: ${country.currencySymbol} ${worker.dailyRate.toInt()}/day", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Weekly: ${country.currencySymbol} ${worker.weeklyRate.toInt()}/wk", fontSize = 12.sp)
                        Text("Monthly: ${country.currencySymbol} ${worker.monthlyRate.toInt()}/mo", fontSize = 12.sp)
                    }
                }

                if (activeTab == 1) {
                    Text("Certificates & Accreditation", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    worker.certificates.forEach { cert ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = SafetyGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(cert, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Driver & Machinery Licenses", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    worker.driverLicenses.forEach { lic ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(lic, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Languages Spoken", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(worker.languages.joinToString(", "), fontSize = 12.sp)
                }

                if (activeTab == 2) {
                    Text("Worker Availability Calendar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Status: ${worker.availabilityStatus}", fontSize = 12.sp, color = SafetyGreen, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("August 2026 Schedule", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("✓ Aug 1 - Aug 20: Open for Site Contracts", fontSize = 11.sp, color = SafetyGreen)
                            Text("x Aug 21 - Aug 25: Booked (Tehran Highway Site)", fontSize = 11.sp, color = IndustrialOrange)
                            Text("✓ Aug 26 - Aug 31: Open for Hourly / Daily Hire", fontSize = 11.sp, color = SafetyGreen)
                        }
                    }
                }

                if (activeTab == 3) {
                    Text("Client Reviews & Ratings ⭐ ${worker.rating}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    worker.reviews.forEach { rev ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(rev.reviewerName, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text("⭐ ${rev.rating}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB800))
                                }
                                Text(rev.comment, fontSize = 11.sp)
                                Text(rev.date, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onComm("CHAT") }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)) {
                    Text("Chat / Call")
                }
                Button(onClick = onHire, colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)) {
                    Text("Hire & Sign Contract")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun DigitalWorkContractHireModal(
    worker: WorkerProfile,
    country: Country,
    walletBalance: Double,
    onDismiss: () -> Unit,
    onConfirmContract: (HireDurationType, Int, String) -> Unit
) {
    var selectedDurationType by remember { mutableStateOf(HireDurationType.DAILY) }
    var unitsCountInput by remember { mutableStateOf("5") }
    var jobsiteInput by remember { mutableStateOf("Tehran Highway Project Site #4") }
    var employerSignatureInput by remember { mutableStateOf("Mohammad Rahimi") }
    var agreeTerms by remember { mutableStateOf(true) }

    val units = unitsCountInput.toIntOrNull() ?: 1
    val rate = when (selectedDurationType) {
        HireDurationType.HOURLY -> worker.hourlyRate
        HireDurationType.DAILY -> worker.dailyRate
        HireDurationType.WEEKLY -> worker.weeklyRate
        HireDurationType.MONTHLY -> worker.monthlyRate
    }
    val totalAmount = rate * units

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Generate Digital Work Contract", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Worker: ${worker.fullName} (${worker.category.displayName})", fontWeight = FontWeight.Bold, color = IndustrialOrange)

                Text("1. Select Hire Duration Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HireDurationType.entries.forEach { dtype ->
                        FilterChip(
                            selected = selectedDurationType == dtype,
                            onClick = { selectedDurationType = dtype },
                            label = { Text(dtype.displayName.replace("Hire by ", ""), fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = IndustrialOrange, selectedLabelColor = Color.White)
                        )
                    }
                }

                OutlinedTextField(
                    value = unitsCountInput,
                    onValueChange = { unitsCountInput = it },
                    label = { Text("Number of ${selectedDurationType.unitLabel}s") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = jobsiteInput,
                    onValueChange = { jobsiteInput = it },
                    label = { Text("Jobsite Address / GPS Location") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Contract Terms Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Digital Employment Terms", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("• Worker agrees to comply with HSE PPE safety standard.", fontSize = 11.sp)
                        Text("• Standard work hours: 8 hrs/day. Overtime paid @ 1.5x rate.", fontSize = 11.sp)
                        Text("• Payment held securely in RoadRent Workforce Escrow.", fontSize = 11.sp)
                    }
                }

                // Signature Input Box
                OutlinedTextField(
                    value = employerSignatureInput,
                    onValueChange = { employerSignatureInput = it },
                    label = { Text("Employer Digital Signature Pad") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = agreeTerms, onCheckedChange = { agreeTerms = it })
                    Text("I agree to work contract terms & safety escrow guarantee.", fontSize = 11.sp)
                }

                // Cost Summary Box
                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Contract Escrow:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${country.currencySymbol} ${totalAmount.toInt()}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = IndustrialOrange)
                }
                Text("Wallet Balance: ${country.currencySymbol} ${walletBalance.toInt()}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmContract(selectedDurationType, units, jobsiteInput) },
                enabled = agreeTerms && employerSignatureInput.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
            ) {
                Text("Sign & Escrow Pay")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WorkerCommunicationModal(
    worker: WorkerProfile,
    initialMode: String,
    chatMessages: List<WorkerChatMessage>,
    onDismiss: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    var commMode by remember { mutableStateOf(initialMode) }
    var inputText by remember { mutableStateOf("") }
    var callTimerSeconds by remember { mutableStateOf(14) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(worker.fullName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row {
                    IconButton(onClick = { commMode = "CHAT" }) { Icon(Icons.Default.Chat, contentDescription = "Chat", tint = if(commMode == "CHAT") IndustrialOrange else Color.Gray) }
                    IconButton(onClick = { commMode = "VOICE" }) { Icon(Icons.Default.Call, contentDescription = "Voice", tint = if(commMode == "VOICE") SafetyGreen else Color.Gray) }
                    IconButton(onClick = { commMode = "VIDEO" }) { Icon(Icons.Default.Videocam, contentDescription = "Video", tint = if(commMode == "VIDEO") EmergencyRed else Color.Gray) }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                if (commMode == "CHAT") {
                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(chatMessages) { msg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (msg.isMe) IndustrialOrange else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.align(if (msg.isMe) Alignment.End else Alignment.Start)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text(msg.messageText, fontSize = 12.sp, color = if (msg.isMe) Color.White else MaterialTheme.colorScheme.onSurface)
                                        Text(msg.timestamp, fontSize = 9.sp, color = if (msg.isMe) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                placeholder = { Text("Type site instructions...") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = {
                                    if (inputText.isNotEmpty()) {
                                        onSendMessage(inputText)
                                        inputText = ""
                                    }
                                },
                                modifier = Modifier.background(IndustrialOrange, CircleShape)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                            }
                        }
                    }
                }

                if (commMode == "VOICE") {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(SafetyGreen.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Voice Call", tint = SafetyGreen, modifier = Modifier.size(40.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Voice Call Connected", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("00:${if(callTimerSeconds < 10) "0" else ""}$callTimerSeconds", fontSize = 14.sp, color = SafetyGreen, fontWeight = FontWeight.Bold)
                        Text("Jobsite Direct Line: ${worker.phone}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(modifier = Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            IconButton(onClick = {}, modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
                                Icon(Icons.Default.MicOff, contentDescription = "Mute")
                            }
                            IconButton(onClick = {}, modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)) {
                                Icon(Icons.Default.VolumeUp, contentDescription = "Speaker")
                            }
                            IconButton(onClick = onDismiss, modifier = Modifier.background(EmergencyRed, CircleShape)) {
                                Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.White)
                            }
                        }
                    }
                }

                if (commMode == "VIDEO") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black)
                    ) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                            Text("HD Site Inspection Video Stream", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Connected with ${worker.fullName}", color = Color.LightGray, fontSize = 11.sp)
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            IconButton(onClick = {}, modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                                Icon(Icons.Default.SwitchCamera, contentDescription = "Flip", tint = Color.White)
                            }
                            IconButton(onClick = onDismiss, modifier = Modifier.background(EmergencyRed, CircleShape)) {
                                Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.White)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
