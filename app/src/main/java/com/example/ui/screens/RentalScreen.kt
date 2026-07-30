package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.model.*
import com.example.data.remote.FirestoreRepository
import com.example.ui.components.BookingDetailDialog
import com.example.ui.components.EnhancedBookingDialog
import com.example.ui.components.MachineCard
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import kotlinx.coroutines.launch

enum class RentalSubTab(val title: String) {
    FLEET("Browse Fleet"),
    MY_BOOKINGS("My Bookings"),
    FAVORITES("Favorites"),
    WALLET("Wallet & Coupons"),
    NOTIFICATIONS("Notifications")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalScreen(
    country: Country,
    machines: List<Machine>,
    favorites: Set<String>,
    firestoreRepository: FirestoreRepository? = null,
    onToggleFavorite: (String) -> Unit,
    onConfirmBooking: ((Machine, String, Int) -> Unit)? = null
) {
    val repository = remember { firestoreRepository ?: FirestoreRepository() }
    val scope = rememberCoroutineScope()

    // Firestore states
    val customerBookings by repository.customerBookings.collectAsState()
    val walletBalance by repository.customerWalletBalance.collectAsState()
    val walletTransactions by repository.walletTransactions.collectAsState()
    val notifications by repository.customerNotifications.collectAsState()
    val recentlyViewedIds by repository.recentlyViewedMachineIds.collectAsState()
    val availableCoupons = repository.availableCoupons

    var selectedSubTab by remember { mutableStateOf(RentalSubTab.FLEET) }

    // Search & Filters
    var searchQuery by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("All Cities") }
    var selectedCategory by remember { mutableStateOf<MachineCategory?>(null) }
    var selectedBrand by remember { mutableStateOf("All Brands") }
    var maxDailyPrice by remember { mutableStateOf(5000.0f) }
    var filterOperatorOnly by remember { mutableStateOf(false) }
    var filterInstantOnly by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    // Multi-Machine selection cart
    var selectedCartMachines by remember { mutableStateOf<List<Machine>>(emptyList()) }

    // Booking Modals
    var bookingTargetMachine by remember { mutableStateOf<Machine?>(null) }
    var selectedBookingForDetail by remember { mutableStateOf<Booking?>(null) }
    var showTopUpDialog by remember { mutableStateOf(false) }
    var topUpAmountText by remember { mutableStateOf("5000") }

    // Snackbar notification simulation
    val snackbarHostState = remember { SnackbarHostState() }

    val rentalMachines = remember(machines) {
        machines.filter { it.listingType == ListingType.RENTAL }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier
            .fillMaxSize()
            .testTag("rental_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header & Navigation Tabs
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Machinery Booking Hub",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Instant & Scheduled Rentals in ${country.name}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Wallet Quick Badge
                        Surface(
                            color = IndustrialOrange.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.clickable { selectedSubTab = RentalSubTab.WALLET }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${country.currencySymbol} ${walletBalance.toInt()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = IndustrialOrange
                                )
                            }
                        }
                    }

                    // Sub Tabs Row
                    TabRow(
                        selectedTabIndex = selectedSubTab.ordinal,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = IndustrialOrange
                    ) {
                        RentalSubTab.entries.forEach { subTab ->
                            Tab(
                                selected = selectedSubTab == subTab,
                                onClick = { selectedSubTab = subTab },
                                text = {
                                    Text(
                                        text = when (subTab) {
                                            RentalSubTab.MY_BOOKINGS -> "Bookings (${customerBookings.size})"
                                            RentalSubTab.NOTIFICATIONS -> "Alerts (${notifications.size})"
                                            else -> subTab.title
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = if (selectedSubTab == subTab) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Body Content per Tab
            when (selectedSubTab) {
                RentalSubTab.FLEET -> {
                    // Fleet Search & Filters Header
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Location & GPS Search Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search by City, GPS, or Model...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("rental_search_input"),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { showFilterSheet = true },
                                modifier = Modifier.background(IndustrialOrange, RoundedCornerShape(8.dp))
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = "Filter", tint = Color.White)
                            }
                        }

                        // Category Chips Row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = { selectedCategory = null },
                                    label = { Text("All Fleet") }
                                )
                            }
                            items(MachineCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.displayName) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = IndustrialOrange, selectedLabelColor = Color.White)
                                )
                            }
                        }

                        // Multi-machine Cart Bar (if any selected)
                        if (selectedCartMachines.isNotEmpty()) {
                            Surface(
                                color = IndustrialOrange,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${selectedCartMachines.size} Machines Selected for Multi-Booking",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Button(
                                        onClick = { bookingTargetMachine = selectedCartMachines.first() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = IndustrialOrange)
                                    ) {
                                        Text("Book Batch (${selectedCartMachines.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Fleet List
                    val filteredFleet = rentalMachines.filter { m ->
                        (selectedCategory == null || m.category == selectedCategory) &&
                                (searchQuery.isEmpty() || m.title.contains(searchQuery, ignoreCase = true) || m.city.contains(searchQuery, ignoreCase = true) || m.brand.contains(searchQuery, ignoreCase = true)) &&
                                (selectedCity == "All Cities" || m.city.contains(selectedCity, ignoreCase = true)) &&
                                (selectedBrand == "All Brands" || m.brand.equals(selectedBrand, ignoreCase = true)) &&
                                (m.dailyRate <= maxDailyPrice) &&
                                (!filterOperatorOnly || m.operatorIncluded) &&
                                (!filterInstantOnly || m.isAvailable)
                    }

                    if (filteredFleet.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No machinery matches current filters", color = Color.Gray, fontSize = 14.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredFleet) { machine ->
                                val isCartSelected = selectedCartMachines.contains(machine)
                                Column {
                                    MachineCard(
                                        machine = machine,
                                        country = country,
                                        isFavorite = favorites.contains(machine.id),
                                        onToggleFavorite = { onToggleFavorite(machine.id) },
                                        onBookNow = {
                                            repository.trackRecentlyViewed(machine.id)
                                            bookingTargetMachine = machine
                                        },
                                        onClickDetail = {
                                            repository.trackRecentlyViewed(machine.id)
                                            bookingTargetMachine = machine
                                        }
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(onClick = {
                                            selectedCartMachines = if (isCartSelected) {
                                                selectedCartMachines.filter { it.id != machine.id }
                                            } else {
                                                selectedCartMachines + machine
                                            }
                                        }) {
                                            Icon(
                                                imageVector = if (isCartSelected) Icons.Default.RemoveShoppingCart else Icons.Default.AddShoppingCart,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isCartSelected) "Remove from Batch" else "+ Multi-Machine Cart", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                RentalSubTab.MY_BOOKINGS -> {
                    // Bookings & History List
                    if (customerBookings.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.EventBusy, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No active or historical bookings found.", color = Color.Gray, fontSize = 14.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(customerBookings) { booking ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedBookingForDetail = booking }
                                        .testTag("booking_card_${booking.id}"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("#${booking.id.takeLast(6).uppercase()}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Surface(
                                                color = when (booking.status) {
                                                    "CONFIRMED" -> SafetyGreen.copy(alpha = 0.2f)
                                                    "COMPLETED" -> MaterialTheme.colorScheme.primaryContainer
                                                    "CANCELLED" -> Color.Red.copy(alpha = 0.2f)
                                                    else -> IndustrialOrange.copy(alpha = 0.2f)
                                                },
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(
                                                    text = booking.status,
                                                    color = when (booking.status) {
                                                        "CONFIRMED" -> SafetyGreen
                                                        "COMPLETED" -> MaterialTheme.colorScheme.onPrimaryContainer
                                                        "CANCELLED" -> Color.Red
                                                        else -> IndustrialOrange
                                                    },
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Text(booking.machineTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Rental Dates: ${booking.startDate} to ${booking.endDate} (${booking.rentalType})", fontSize = 12.sp)

                                        HorizontalDivider()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${country.currencySymbol} ${booking.totalCost.toInt()}",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 16.sp,
                                                color = IndustrialOrange
                                            )
                                            Button(
                                                onClick = { selectedBookingForDetail = booking },
                                                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                                            ) {
                                                Text("View Details & GPS", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                RentalSubTab.FAVORITES -> {
                    val favMachines = rentalMachines.filter { favorites.contains(it.id) }
                    val recentlyViewedMachines = rentalMachines.filter { recentlyViewedIds.contains(it.id) }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Text("Saved Favorite Machinery (${favMachines.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IndustrialOrange)
                        }
                        if (favMachines.isEmpty()) {
                            item {
                                Text("No machines saved as favorites yet.", color = Color.Gray, fontSize = 12.sp)
                            }
                        } else {
                            items(favMachines) { machine ->
                                MachineCard(
                                    machine = machine,
                                    country = country,
                                    isFavorite = true,
                                    onToggleFavorite = { onToggleFavorite(machine.id) },
                                    onBookNow = { bookingTargetMachine = machine },
                                    onClickDetail = { bookingTargetMachine = machine }
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Recently Viewed Fleet (${recentlyViewedMachines.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IndustrialOrange)
                        }
                        items(recentlyViewedMachines) { machine ->
                            MachineCard(
                                machine = machine,
                                country = country,
                                isFavorite = favorites.contains(machine.id),
                                onToggleFavorite = { onToggleFavorite(machine.id) },
                                onBookNow = { bookingTargetMachine = machine },
                                onClickDetail = { bookingTargetMachine = machine }
                            )
                        }
                    }
                }

                RentalSubTab.WALLET -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Balance Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = IndustrialOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("RoadRent Customer Escrow Wallet", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                                Text("${country.currencySymbol} ${walletBalance.toInt()}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { showTopUpDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = IndustrialOrange)
                                ) {
                                    Icon(Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Top-Up Wallet Funds", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Coupons Section
                        Text("Active Coupons & Promotional Discounts", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        availableCoupons.forEach { coupon ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(coupon.code, fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 14.sp)
                                        Text(coupon.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = SafetyGreen)
                                }
                            }
                        }

                        // Transaction Log
                        Text("Recent Wallet Transactions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        walletTransactions.forEach { tx ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(tx.title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text(tx.timestamp, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "${if (tx.amount > 0) "+" else ""}${country.currencySymbol} ${tx.amount.toInt()}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (tx.amount > 0) SafetyGreen else Color.Red
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }

                RentalSubTab.NOTIFICATIONS -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text("System Notifications & Dispatches (${notifications.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        items(notifications) { notif ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (notif.channel) {
                                            "PUSH" -> Icons.Default.NotificationsActive
                                            "SMS" -> Icons.Default.Sms
                                            else -> Icons.Default.Email
                                        },
                                        contentDescription = null,
                                        tint = IndustrialOrange,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(notif.channel, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                                        }
                                        Text(notif.body, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(notif.timestamp, fontSize = 9.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Filter Sheet Modal
    if (showFilterSheet) {
        AlertDialog(
            onDismissRequest = { showFilterSheet = false },
            title = { Text("Filter Machinery Fleet") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("City / Location Filter:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    listOf("All Cities", "Tehran", "Isfahan", "Baku", "Dubai", "Istanbul").forEach { c ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selectedCity == c, onClick = { selectedCity = c })
                            Text(c, fontSize = 12.sp)
                        }
                    }

                    Text("Max Daily Price: ${country.currencySymbol} ${maxDailyPrice.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(
                        value = maxDailyPrice,
                        onValueChange = { maxDailyPrice = it },
                        valueRange = 100.0f..5000.0f
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = filterOperatorOnly, onCheckedChange = { filterOperatorOnly = it })
                        Text("Operator Included Only", fontSize = 12.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = filterInstantOnly, onCheckedChange = { filterInstantOnly = it })
                        Text("Instant Booking Only", fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showFilterSheet = false }, colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)) {
                    Text("Apply Filters")
                }
            }
        )
    }

    // Enhanced Booking Modal
    if (bookingTargetMachine != null) {
        EnhancedBookingDialog(
            primaryMachine = bookingTargetMachine!!,
            additionalCartMachines = selectedCartMachines.filter { it.id != bookingTargetMachine!!.id },
            country = country,
            walletBalance = walletBalance,
            availableCoupons = availableCoupons,
            onDismiss = { bookingTargetMachine = null },
            onConfirmBooking = { createdBookings, payWithWallet ->
                scope.launch {
                    createdBookings.forEach { b ->
                        repository.addCustomerBooking(b)
                        val pMethod = if (payWithWallet) "RoadRent Wallet" else "Credit Card / Online Gateway"
                        repository.processBookingFinancials(b, pMethod, 9.0)
                        onConfirmBooking?.invoke(bookingTargetMachine!!, b.rentalType, 5)
                    }
                    bookingTargetMachine = null
                    selectedCartMachines = emptyList()
                    snackbarHostState.showSnackbar("✓ Booking Confirmed! Digital Contract, VAT Invoice & Escrow Hold generated.")
                    selectedSubTab = RentalSubTab.MY_BOOKINGS
                }
            }
        )
    }

    // Booking Details Modal
    if (selectedBookingForDetail != null) {
        BookingDetailDialog(
            booking = selectedBookingForDetail!!,
            country = country,
            onDismiss = { selectedBookingForDetail = null },
            onCancelBooking = { bId, reason ->
                scope.launch {
                    repository.cancelCustomerBooking(bId, reason)
                    selectedBookingForDetail = null
                    snackbarHostState.showSnackbar("Booking Cancelled. Refund added to Customer Wallet.")
                }
            },
            onReportMachine = { mId, mTitle, reason ->
                scope.launch {
                    repository.reportMachineToAdmin(mId, mTitle, "Mohammad Rahimi", reason)
                    snackbarHostState.showSnackbar("Dispute/Report submitted to Admin.")
                }
            },
            onSubmitReview = { review ->
                scope.launch {
                    repository.addCustomerReview(review)
                    snackbarHostState.showSnackbar("★ Review Submitted Successfully!")
                }
            }
        )
    }

    // Wallet Top Up Modal
    if (showTopUpDialog) {
        AlertDialog(
            onDismissRequest = { showTopUpDialog = false },
            title = { Text("Add Funds to Customer Wallet") },
            text = {
                Column {
                    Text("Enter top-up amount in ${country.currencySymbol}:", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = topUpAmountText,
                        onValueChange = { topUpAmountText = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = topUpAmountText.toDoubleOrNull() ?: 1000.0
                        scope.launch {
                            repository.topUpCustomerWallet(amt)
                            showTopUpDialog = false
                            snackbarHostState.showSnackbar("✓ ${country.currencySymbol} ${amt.toInt()} Added to Wallet!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Text("Top-Up Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTopUpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
