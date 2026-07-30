package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.data.remote.FirestoreRepository
import com.example.ui.components.AddEditMachineDialog
import com.example.ui.components.AvailabilityCalendarDialog
import com.example.ui.components.OwnerWalletDialog
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerPanelScreen(
    country: Country,
    machines: List<Machine>,
    bookings: List<Booking>,
    firestoreRepository: FirestoreRepository = remember { FirestoreRepository() },
    onToggleAvailability: (String, Boolean) -> Unit = { _, _ -> },
    onAddMachine: (Machine) -> Unit = {},
    onUpdateMachine: (Machine) -> Unit = {},
    onDeleteMachine: (String) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var ownerFleet by remember { mutableStateOf(machines) }
    var bookingRequests by remember { mutableStateOf(bookings) }

    val earningsSummary by firestoreRepository.ownerEarnings.collectAsState()
    val reviewsList by firestoreRepository.ownerReviews.collectAsState()
    val notificationsList by firestoreRepository.ownerNotifications.collectAsState()

    var selectedSubTab by remember { mutableStateOf(0) } // 0: Fleet & Dashboard, 1: Bookings & Sales, 2: Customer Reviews, 3: Notifications & Wallet

    var showAddEditDialog by remember { mutableStateOf(false) }
    var machineToEdit by remember { mutableStateOf<Machine?>(null) }
    var machineToDelete by remember { mutableStateOf<Machine?>(null) }
    var calendarMachine by remember { mutableStateOf<Machine?>(null) }
    var showWalletDialog by remember { mutableStateOf(false) }

    // Keep state updated when machines parameter changes
    LaunchedEffect(machines) {
        ownerFleet = machines
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    machineToEdit = null
                    showAddEditDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Machine") },
                text = { Text("Add New Machine") },
                containerColor = IndustrialOrange,
                contentColor = Color.White,
                modifier = Modifier
                    .padding(bottom = 70.dp)
                    .testTag("add_machine_fab")
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("owner_panel_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with Partner Verification Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Machine Owner Control Panel", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Manage fleet, Firebase Firestore sync & payouts", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Surface(
                    color = SafetyGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = "Verified", tint = SafetyGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Verified Fleet Partner", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SafetyGreen)
                    }
                }
            }

            // Top Navigation Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedSubTab,
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clip(RoundedCornerShape(10.dp))
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("Dashboard & Fleet (${ownerFleet.size})") }
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Active Rentals & Sales") }
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = { Text("Customer Reviews (${reviewsList.size})") }
                )
                Tab(
                    selected = selectedSubTab == 3,
                    onClick = { selectedSubTab = 3 },
                    text = { Text("Wallet & Notifications") }
                )
            }

            // Tab 0: Dashboard Overview & Machine Fleet List
            if (selectedSubTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Earnings Metric Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showWalletDialog = true },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Total Earnings", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = "${country.currencySymbol} ${earningsSummary.totalEarnings.toInt()}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = IndustrialOrange
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Wallet: ${country.currencySymbol} ${earningsSummary.availableWalletBalance.toInt()} (Withdraw)", fontSize = 10.sp, color = SafetyGreen, fontWeight = FontWeight.Bold)
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(text = "Active Fleet", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = "${ownerFleet.size} Machines", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "${ownerFleet.count { it.isAvailable }} Available for rent", fontSize = 10.sp, color = SafetyGreen)
                            }
                        }
                    }

                    // Fleet Header & Quick Add Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "My Machine Fleet (Firestore Synced)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        TextButton(
                            onClick = {
                                machineToEdit = null
                                showAddEditDialog = true
                            }
                        ) {
                            Icon(Icons.Default.AddCircle, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Machine", color = IndustrialOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (ownerFleet.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(24.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.PrecisionManufacturing, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No machines in your fleet yet.", fontWeight = FontWeight.Bold)
                                Text("Click 'Add New Machine' to publish your heavy equipment to Firestore.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Render Each Machine Card in Fleet
                    ownerFleet.forEach { machine ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = machine.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text(
                                            text = "${machine.brand} ${machine.model} • Year ${machine.year} • ${machine.workingHours} hrs",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Category: ${machine.category.displayName} • Capacity: ${machine.capacity}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Availability Toggle Switch
                                    Column(horizontalAlignment = Alignment.End) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = if (machine.isAvailable) "Available" else "Busy",
                                                fontSize = 11.sp,
                                                color = if (machine.isAvailable) SafetyGreen else Color.Red,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Switch(
                                                checked = machine.isAvailable,
                                                onCheckedChange = { isChecked ->
                                                    val updated = machine.copy(isAvailable = isChecked)
                                                    ownerFleet = ownerFleet.map { if (it.id == machine.id) updated else it }
                                                    onToggleAvailability(machine.id, isChecked)
                                                    scope.launch {
                                                        firestoreRepository.updateMachineInFirestore(updated)
                                                    }
                                                },
                                                colors = SwitchDefaults.colors(checkedThumbColor = IndustrialOrange)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Image Thumbnail & Details Row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AsyncImage(
                                        model = machine.imageUrl ?: "https://images.unsplash.com/photo-1579684385127-1ef15d508118?w=800",
                                        contentDescription = machine.title,
                                        modifier = Modifier
                                            .size(80.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Rates: Daily ${country.currencySymbol} ${machine.dailyRate.toInt()} | Weekly ${country.currencySymbol} ${machine.weeklyRate.toInt()} | Monthly ${country.currencySymbol} ${machine.monthlyRate.toInt()}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = IndustrialOrange
                                        )
                                        if (machine.salePrice > 0) {
                                            Text(text = "Sale Price: ${country.currencySymbol} ${machine.salePrice.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(text = "${machine.city} (Radius: ${machine.workingRadiusKm} km)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            AssistChip(
                                                onClick = {},
                                                label = { Text(if (machine.operatorIncluded) "Operator ✓" else "No Operator", fontSize = 9.sp) },
                                                modifier = Modifier.height(24.dp)
                                            )
                                            AssistChip(
                                                onClick = {},
                                                label = { Text(if (machine.fuelIncluded) "Fuel Included ✓" else "No Fuel", fontSize = 9.sp) },
                                                modifier = Modifier.height(24.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Action Buttons: Edit, Delete, Calendar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { calendarMachine = machine },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Calendar", fontSize = 11.sp)
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TextButton(
                                            onClick = { machineToDelete = machine },
                                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text("Delete", fontSize = 11.sp)
                                        }

                                        Button(
                                            onClick = {
                                                machineToEdit = machine
                                                showAddEditDialog = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Edit Machine", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tab 1: Active Rentals & Sales Manager
            if (selectedSubTab == 1) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(text = "Active Rentals & Sales Queue", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    bookingRequests.forEach { req ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = req.machineTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(text = "${country.currencySymbol} ${req.totalCost.toInt()}", fontWeight = FontWeight.Bold, color = IndustrialOrange)
                                }
                                Text(text = "Customer: ${req.customerName} • Rental Type: ${req.rentalType}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = "Dates: ${req.startDate} to ${req.endDate}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = if (req.status == "CONFIRMED") SafetyGreen.copy(alpha = 0.2f) else IndustrialOrange.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Status: ${req.status}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (req.status == "CONFIRMED") SafetyGreen else IndustrialOrange,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }

                                    Row {
                                        TextButton(onClick = { bookingRequests = bookingRequests.filter { it.id != req.id } }) {
                                            Text("Decline", color = Color.Red, fontSize = 11.sp)
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Button(
                                            onClick = {
                                                bookingRequests = bookingRequests.map {
                                                    if (it.id == req.id) it.copy(status = "CONFIRMED") else it
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                        ) {
                                            Text(if (req.status == "CONFIRMED") "Confirmed ✓" else "Accept Booking", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tab 2: Customer Reviews
            if (selectedSubTab == 2) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Customer Ratings & Feedback", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    reviewsList.forEach { rev ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = rev.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(text = "${rev.rating}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                Text(text = rev.machineTitle, fontSize = 11.sp, color = IndustrialOrange, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "\"${rev.comment}\"", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Date: ${rev.date}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Tab 3: Notifications & Wallet
            if (selectedSubTab == 3) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Wallet Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Owner Wallet Balance", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text(
                                        text = "${country.currencySymbol} ${earningsSummary.availableWalletBalance.toInt()}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = IndustrialOrange
                                    )
                                }
                                Button(
                                    onClick = { showWalletDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.testTag("withdraw_earnings_button")
                                ) {
                                    Text("Withdraw Payout")
                                }
                            }
                        }
                    }

                    Text(text = "Owner Notifications", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    notificationsList.forEach { notif ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when (notif.type) {
                                        "PAYMENT" -> Icons.Default.Paid
                                        "REVIEW" -> Icons.Default.Star
                                        else -> Icons.Default.Notifications
                                    },
                                    contentDescription = null,
                                    tint = IndustrialOrange,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = notif.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = notif.timestamp, fontSize = 9.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog for Adding / Editing Machines
    if (showAddEditDialog) {
        AddEditMachineDialog(
            machineToEdit = machineToEdit,
            country = country,
            onDismiss = { showAddEditDialog = false },
            onSave = { savedMachine ->
                showAddEditDialog = false
                scope.launch {
                    if (machineToEdit == null) {
                        ownerFleet = listOf(savedMachine) + ownerFleet
                        onAddMachine(savedMachine)
                        firestoreRepository.addMachineToFirestore(savedMachine)
                        snackbarHostState.showSnackbar("Machine '${savedMachine.title}' published to Firestore!")
                    } else {
                        ownerFleet = ownerFleet.map { if (it.id == savedMachine.id) savedMachine else it }
                        onUpdateMachine(savedMachine)
                        firestoreRepository.updateMachineInFirestore(savedMachine)
                        snackbarHostState.showSnackbar("Machine '${savedMachine.title}' updated in Firestore!")
                    }
                }
            },
            onUploadStorageFile = { fileName, folder ->
                firestoreRepository.uploadFileToFirebaseStorage(fileName, folder)
            }
        )
    }

    // Modal Dialog for Deleting Machine Confirmation
    if (machineToDelete != null) {
        val target = machineToDelete!!
        AlertDialog(
            onDismissRequest = { machineToDelete = null },
            title = { Text("Delete Machine Listing?") },
            text = { Text("Are you sure you want to delete '${target.title}' from your fleet and Firestore? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            ownerFleet = ownerFleet.filter { it.id != target.id }
                            onDeleteMachine(target.id)
                            firestoreRepository.deleteMachineFromFirestore(target.id)
                            snackbarHostState.showSnackbar("Machine '${target.title}' deleted from Firestore.")
                            machineToDelete = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { machineToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Modal Dialog for Calendar Availability Management
    if (calendarMachine != null) {
        val target = calendarMachine!!
        AvailabilityCalendarDialog(
            machine = target,
            onDismiss = { calendarMachine = null },
            onSaveDates = { updatedDates ->
                scope.launch {
                    val updatedMachine = target.copy(availableCalendarDates = updatedDates)
                    ownerFleet = ownerFleet.map { if (it.id == target.id) updatedMachine else it }
                    firestoreRepository.updateMachineInFirestore(updatedMachine)
                    snackbarHostState.showSnackbar("Availability calendar updated for ${target.title}")
                    calendarMachine = null
                }
            }
        )
    }

    // Modal Dialog for Wallet & Withdraw Payouts
    if (showWalletDialog) {
        OwnerWalletDialog(
            earnings = earningsSummary,
            country = country,
            onDismiss = { showWalletDialog = false },
            onWithdraw = { amount ->
                firestoreRepository.withdrawOwnerEarnings(amount)
            }
        )
    }
}
