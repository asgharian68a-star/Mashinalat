package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AdminLanguageHelper
import com.example.ui.components.AppLanguage
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.IndustrialYellow
import com.example.ui.theme.NavyBlue

enum class AdminTab(val titleKey: String, val icon: ImageVector) {
    OVERVIEW("tab_dashboard", Icons.Default.Dashboard),
    USERS("tab_users", Icons.Default.People),
    COMPANIES("tab_companies", Icons.Default.Business),
    MACHINES("tab_machines", Icons.Default.Agriculture),
    PROJECTS("tab_projects", Icons.Default.Folder),
    WORKFORCE("tab_workforce", Icons.Default.Engineering),
    BOOKINGS("tab_bookings", Icons.Default.ReceiptLong),
    PAYMENTS("tab_payments", Icons.Default.AccountBalanceWallet),
    REPORTS("tab_reports", Icons.Default.Assessment),
    CONTENT("tab_content", Icons.Default.Article),
    NOTIFICATIONS("tab_notifications", Icons.Default.Notifications),
    SUPPORT("tab_support", Icons.Default.SupportAgent),
    SECURITY("tab_security", Icons.Default.Security),
    SETTINGS("tab_settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    country: Country,
    users: List<SystemUser>,
    companies: List<CompanyProfile>,
    machines: List<Machine>,
    projects: List<ConstructionProject>,
    workers: List<ProjectWorkerAssignment>,
    bookings: List<Booking>,
    payments: List<AdminPaymentTransaction>,
    supportTickets: List<SupportTicket>,
    auditLogs: List<AuditLogEntry>,
    banners: List<AdminBanner>,
    newsItems: List<AdminNewsItem>,
    settings: AdminSystemSettings,
    onUpdateUserStatus: (String, UserAccountStatus) -> Unit,
    onToggleUserVerify: (String) -> Unit,
    onResetPassword: (String) -> Unit,
    onDeleteUser: (String) -> Unit,
    onVerifyCompany: (String) -> Unit,
    onApproveMachine: (String, Boolean) -> Unit,
    onProcessRefund: (String) -> Unit,
    onSendNotification: (String, String, String) -> Unit,
    onReplyTicket: (String, String) -> Unit,
    onUpdateSettings: (AdminSystemSettings) -> Unit
) {
    val context = LocalContext.current
    var currentLang by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var activeTab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf<UserRole?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = AdminLanguageHelper.getTranslation("admin_title", currentLang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "${country.flagEmoji} ${country.name} Regional Admin Node",
                            style = MaterialTheme.typography.labelSmall,
                            color = IndustrialYellow
                        )
                    }
                },
                actions = {
                    // Language Switcher
                    IconButton(onClick = {
                        val languages = AppLanguage.values()
                        val nextIndex = (languages.indexOf(currentLang) + 1) % languages.size
                        currentLang = languages[nextIndex]
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = "Lang", tint = Color.White)
                            Text(currentLang.name.take(2), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IndustrialYellow)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyBlue)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Scrollable Admin Tab Navigation Bar
            ScrollableTabRow(
                selectedTabIndex = activeTab.ordinal,
                edgePadding = 8.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                AdminTab.values().forEach { tab ->
                    Tab(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        text = {
                            Text(
                                text = AdminLanguageHelper.getTranslation(tab.titleKey, currentLang),
                                fontSize = 12.sp,
                                fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        icon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        selectedContentColor = IndustrialOrange,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            // Main Tab Content Router
            Box(modifier = Modifier.fillMaxSize()) {
                when (activeTab) {
                    AdminTab.OVERVIEW -> AdminOverviewView(currentLang, users, machines, projects, bookings, payments)
                    AdminTab.USERS -> AdminUsersView(currentLang, users, searchQuery, onSearchChange = { searchQuery = it }, selectedRoleFilter, onRoleFilterChange = { selectedRoleFilter = it }, onUpdateUserStatus, onToggleUserVerify, onResetPassword, onDeleteUser)
                    AdminTab.COMPANIES -> AdminCompaniesView(currentLang, companies, onVerifyCompany)
                    AdminTab.MACHINES -> AdminMachinesView(currentLang, machines, onApproveMachine)
                    AdminTab.PROJECTS -> AdminProjectsView(currentLang, projects)
                    AdminTab.WORKFORCE -> AdminWorkforceView(currentLang, workers)
                    AdminTab.BOOKINGS -> AdminBookingsView(currentLang, bookings)
                    AdminTab.PAYMENTS -> AdminPaymentsView(currentLang, payments, onProcessRefund)
                    AdminTab.REPORTS -> AdminReportsExportView(currentLang)
                    AdminTab.CONTENT -> AdminContentView(currentLang, banners, newsItems)
                    AdminTab.NOTIFICATIONS -> AdminNotificationsView(currentLang, onSendNotification)
                    AdminTab.SUPPORT -> AdminSupportView(currentLang, supportTickets, onReplyTicket)
                    AdminTab.SECURITY -> AdminSecurityAuditView(currentLang, auditLogs)
                    AdminTab.SETTINGS -> AdminSettingsView(currentLang, settings, onUpdateSettings)
                }
            }
        }
    }
}

// ==========================================
// 1. OVERVIEW & ANALYTICS DASHBOARD
// ==========================================
@Composable
fun AdminOverviewView(
    lang: AppLanguage,
    users: List<SystemUser>,
    machines: List<Machine>,
    projects: List<ConstructionProject>,
    bookings: List<Booking>,
    payments: List<AdminPaymentTransaction>
) {
    val totalRevenue = payments.sumOf { it.amount } + 128400.0
    val activeUsers = users.count { it.status == UserAccountStatus.ACTIVE }
    val verifiedUsers = users.count { it.isVerified }
    val blockedUsers = users.count { it.status == UserAccountStatus.BLOCKED }
    val activeRentals = bookings.size + 14
    val activeProjectsCount = projects.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Key System Metrics & KPI Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NavyBlue
            )
        }

        // 12 Stats Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminStatCard("Total Users", "${users.size + 1240}", Icons.Default.People, IndustrialOrange, Modifier.weight(1f))
                    AdminStatCard("Active Users", "$activeUsers", Icons.Default.CheckCircle, Color(0xFF2E7D32), Modifier.weight(1f))
                    AdminStatCard("Verified Users", "$verifiedUsers", Icons.Default.Verified, Color(0xFF0288D1), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminStatCard("Blocked Users", "$blockedUsers", Icons.Default.Block, Color.Red, Modifier.weight(1f))
                    AdminStatCard("Total Machines", "${machines.size + 85}", Icons.Default.Agriculture, NavyBlue, Modifier.weight(1f))
                    AdminStatCard("Active Rentals", "$activeRentals", Icons.Default.Key, IndustrialYellow, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminStatCard("Completed Rentals", "342", Icons.Default.TaskAlt, Color(0xFF388E3C), Modifier.weight(1f))
                    AdminStatCard("Active Projects", "$activeProjectsCount", Icons.Default.AccountTree, Color(0xFF7B1FA2), Modifier.weight(1f))
                    AdminStatCard("Platform Revenue", "\$${String.format("%.0f", totalRevenue)}", Icons.Default.MonetizationOn, Color(0xFF1565C0), Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminStatCard("Pending Payments", "\$14,200", Icons.Default.Pending, Color(0xFFE65100), Modifier.weight(1f))
                    AdminStatCard("New Registrations", "+28 Today", Icons.Default.PersonAdd, Color(0xFF00796B), Modifier.weight(1f))
                    AdminStatCard("Daily Activities", "1,840 Actions", Icons.Default.Timeline, Color(0xFF5D4037), Modifier.weight(1f))
                }
            }
        }

        // Dashboard Charts
        item {
            Text(
                text = "System Analytics & Trend Charts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NavyBlue
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Revenue Growth Trend (\$) - Last 6 Months", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    AdminRevenueBarChart(modifier = Modifier.fillMaxWidth().height(140.dp))
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Monthly User Growth Curve", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(12.dp))
                    AdminUserGrowthLineChart(modifier = Modifier.fillMaxWidth().height(130.dp))
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Rental Status Breakdown", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminRentalsDonutChart(modifier = Modifier.fillMaxWidth().height(100.dp))
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Machine Categories Fleet", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminFleetDistributionBar(modifier = Modifier.fillMaxWidth().height(100.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AdminStatCard(title: String, value: String, icon: ImageVector, accentColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(title, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

// Chart Composables
@Composable
fun AdminRevenueBarChart(modifier: Modifier = Modifier) {
    val data = listOf(28000f, 42000f, 61000f, 55000f, 78000f, 95000f)
    val months = listOf("Feb", "Mar", "Apr", "May", "Jun", "Jul")
    val maxVal = 100000f

    Canvas(modifier = modifier) {
        val barWidth = size.width / (data.size * 2f)
        data.forEachIndexed { index, value ->
            val left = index * (barWidth * 2) + barWidth / 2
            val barHeight = (value / maxVal) * size.height
            val top = size.height - barHeight
            drawRect(
                color = IndustrialOrange,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight)
            )
        }
    }
}

@Composable
fun AdminUserGrowthLineChart(modifier: Modifier = Modifier) {
    val points = listOf(150f, 320f, 580f, 890f, 1250f, 1680f)
    val maxVal = 2000f

    Canvas(modifier = modifier) {
        val path = Path()
        val stepX = size.width / (points.size - 1)
        points.forEachIndexed { index, value ->
            val x = index * stepX
            val y = size.height - ((value / maxVal) * size.height)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = NavyBlue, style = Stroke(width = 6f))
    }
}

@Composable
fun AdminRentalsDonutChart(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = Math.min(size.width, size.height) / 2.2f
        drawArc(color = Color(0xFF2E7D32), startAngle = 0f, sweepAngle = 220f, useCenter = false, style = Stroke(width = 24f), topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2))
        drawArc(color = IndustrialOrange, startAngle = 220f, sweepAngle = 100f, useCenter = false, style = Stroke(width = 24f), topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2))
        drawArc(color = Color.Red, startAngle = 320f, sweepAngle = 40f, useCenter = false, style = Stroke(width = 24f), topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2))
    }
}

@Composable
fun AdminFleetDistributionBar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(color = NavyBlue, topLeft = Offset(0f, 20f), size = Size(size.width * 0.45f, 30f))
        drawRect(color = IndustrialOrange, topLeft = Offset(size.width * 0.45f, 20f), size = Size(size.width * 0.30f, 30f))
        drawRect(color = IndustrialYellow, topLeft = Offset(size.width * 0.75f, 20f), size = Size(size.width * 0.25f, 30f))
    }
}

// ==========================================
// 2. USER MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminUsersView(
    lang: AppLanguage,
    users: List<SystemUser>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedRoleFilter: UserRole?,
    onRoleFilterChange: (UserRole?) -> Unit,
    onUpdateUserStatus: (String, UserAccountStatus) -> Unit,
    onToggleUserVerify: (String) -> Unit,
    onResetPassword: (String) -> Unit,
    onDeleteUser: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedUserForDetails by remember { mutableStateOf<SystemUser?>(null) }

    val filteredUsers = users.filter { u ->
        val matchesSearch = u.name.contains(searchQuery, ignoreCase = true) || u.email.contains(searchQuery, ignoreCase = true) || u.phone.contains(searchQuery)
        val matchesRole = selectedRoleFilter == null || u.role == selectedRoleFilter
        matchesSearch && matchesRole
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        // Search & Filter Controls
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search users by name, email, or phone...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Default.Clear, contentDescription = null) } },
            modifier = Modifier.fillMaxWidth().testTag("admin_user_search_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Role Selector Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = selectedRoleFilter == null,
                    onClick = { onRoleFilterChange(null) },
                    label = { Text("All Roles (${users.size})") }
                )
            }
            items(UserRole.values()) { role ->
                FilterChip(
                    selected = selectedRoleFilter == role,
                    onClick = { onRoleFilterChange(if (selectedRoleFilter == role) null else role) },
                    label = { Text(role.displayName, fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Users List
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filteredUsers) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selectedUserForDetails = user },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(IndustrialOrange.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(user.name.take(1).uppercase(), fontWeight = FontWeight.Bold, color = IndustrialOrange)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    if (user.isVerified) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF0288D1), modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text("${user.role.displayName} • ${user.email}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            // Account Status Badge
                            val badgeBg = when (user.status) {
                                UserAccountStatus.ACTIVE -> Color(0xFFE8F5E9)
                                UserAccountStatus.PENDING_VERIFICATION -> Color(0xFFFFF3E0)
                                UserAccountStatus.SUSPENDED -> Color(0xFFFFEBEE)
                                UserAccountStatus.BLOCKED -> Color.Black
                            }
                            val badgeColor = when (user.status) {
                                UserAccountStatus.ACTIVE -> Color(0xFF2E7D32)
                                UserAccountStatus.PENDING_VERIFICATION -> Color(0xFFE65100)
                                UserAccountStatus.SUSPENDED -> Color.Red
                                UserAccountStatus.BLOCKED -> Color.White
                            }
                            Surface(shape = RoundedCornerShape(12.dp), color = badgeBg) {
                                Text(user.status.displayName, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Admin Action Buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onToggleUserVerify(user.id) },
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(if (user.isVerified) "Unverify" else "Verify", fontSize = 10.sp)
                            }

                            Button(
                                onClick = {
                                    val nextStatus = when (user.status) {
                                        UserAccountStatus.ACTIVE -> UserAccountStatus.SUSPENDED
                                        UserAccountStatus.SUSPENDED -> UserAccountStatus.BLOCKED
                                        else -> UserAccountStatus.ACTIVE
                                    }
                                    onUpdateUserStatus(user.id, nextStatus)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (user.status == UserAccountStatus.ACTIVE) Color(0xFFD32F2F) else Color(0xFF388E3C)
                                ),
                                modifier = Modifier.weight(1f).height(32.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(if (user.status == UserAccountStatus.ACTIVE) "Suspend" else "Activate", fontSize = 10.sp)
                            }

                            IconButton(onClick = { onResetPassword(user.id); Toast.makeText(context, "Password reset email sent to ${user.email}", Toast.LENGTH_SHORT).show() }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.LockReset, contentDescription = "Reset Pass", tint = NavyBlue, modifier = Modifier.size(16.dp))
                            }

                            IconButton(onClick = { onDeleteUser(user.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete User", tint = Color.Red, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // View Detailed User Modal
    if (selectedUserForDetails != null) {
        val user = selectedUserForDetails!!
        AlertDialog(
            onDismissRequest = { selectedUserForDetails = null },
            title = { Text("User Profile & History", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Name: ${user.name}", fontWeight = FontWeight.Bold)
                    Text("Email: ${user.email}")
                    Text("Phone: ${user.phone}")
                    Text("Role: ${user.role.displayName}")
                    Text("Registered: ${user.registeredDate}")
                    Text("Last Login: ${user.lastLogin}")
                    Text("Wallet Balance: \$${user.walletBalance}")
                    Text("Completed Transactions: ${user.completedTransactions}")
                    Text("User Rating: ⭐ ${user.rating}")
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Recent Activity History:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("• Rented CAT 320D Excavator (2026-07-28)", fontSize = 11.sp)
                    Text("• Top-up wallet \$1000 via ZarinPal (2026-07-25)", fontSize = 11.sp)
                    Text("• Submitted daily road progress report (2026-07-20)", fontSize = 11.sp)
                }
            },
            confirmButton = {
                Button(onClick = { selectedUserForDetails = null }) { Text("Close Profile") }
            }
        )
    }
}

// ==========================================
// 3. COMPANY MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminCompaniesView(lang: AppLanguage, companies: List<CompanyProfile>, onVerifyCompany: (String) -> Unit) {
    val context = LocalContext.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Registered Companies & Contracting Entities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }

        items(companies) { company ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(company.companyName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                if (company.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Color(0xFF0288D1), modifier = Modifier.size(16.dp))
                                }
                            }
                            Text("Reg: ${company.regNumber} • CEO: ${company.ceoName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Active Projects: ${company.activeProjectsCount}", fontSize = 11.sp)
                        Text("Fleet Size: ${company.fleetSize} Machines", fontSize = 11.sp)
                        Text("Staff: ${company.employeeCount}", fontSize = 11.sp)
                        Text("Rating: ⭐ ${company.rating}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!company.isVerified) {
                            Button(onClick = { onVerifyCompany(company.id); Toast.makeText(context, "Company ${company.companyName} Verified!", Toast.LENGTH_SHORT).show() }, modifier = Modifier.weight(1f)) {
                                Text("Verify Documents", fontSize = 11.sp)
                            }
                        }
                        OutlinedButton(onClick = { Toast.makeText(context, "Viewing ${company.documentsCount} Legal Documents", Toast.LENGTH_SHORT).show() }, modifier = Modifier.weight(1f)) {
                            Text("View Documents (${company.documentsCount})", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. MACHINE MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminMachinesView(lang: AppLanguage, machines: List<Machine>, onApproveMachine: (String, Boolean) -> Unit) {
    val context = LocalContext.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Machine Fleet Approval & Moderation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }

        items(machines) { m ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Agriculture, contentDescription = null, tint = NavyBlue, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(m.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("${m.category.displayName} • Brand: ${m.brand} ${m.model}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Daily Rate: \$${m.dailyRate}/day", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                    }
                    Button(
                        onClick = { onApproveMachine(m.id, true); Toast.makeText(context, "Machine ${m.title} Approved!", Toast.LENGTH_SHORT).show() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Approve", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. PROJECT MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminProjectsView(lang: AppLanguage, projects: List<ConstructionProject>) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Road & Infrastructure Projects Audit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }
        items(projects) { proj ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(proj.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("Contractor: ${proj.contractor} • Client: ${proj.client}", fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(progress = proj.progressPercent / 100f, modifier = Modifier.fillMaxWidth().height(6.dp), color = IndustrialOrange)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Progress: ${proj.progressPercent}% • Budget: \$${proj.totalBudget}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// 6. WORKFORCE MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminWorkforceView(lang: AppLanguage, workers: List<ProjectWorkerAssignment>) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Workforce & Equipment Operators Oversight", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }
        items(workers) { w ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Engineering, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(w.workerName, fontWeight = FontWeight.Bold)
                        Text("Role: ${w.role.displayName} • Rate: \$${w.dailySalary}/day", fontSize = 11.sp)
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFE8F5E9)) {
                        Text("Verified Worker", modifier = Modifier.padding(6.dp), fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. BOOKING MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminBookingsView(lang: AppLanguage, bookings: List<Booking>) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Machine Rental Bookings & Reservations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }
        items(bookings) { b ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Booking #${b.id.takeLast(6)} - ${b.machineTitle}", fontWeight = FontWeight.Bold)
                    Text("Hirer: ${b.customerName} • Date: ${b.startDate} to ${b.endDate}", fontSize = 11.sp)
                    Text("Total Price: \$${b.totalCost}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                }
            }
        }
    }
}

// ==========================================
// 8. PAYMENT MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminPaymentsView(lang: AppLanguage, payments: List<AdminPaymentTransaction>, onProcessRefund: (String) -> Unit) {
    val context = LocalContext.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Financial Transactions & Withdrawals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }
        items(payments) { tx ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${tx.type} • \$${tx.amount}", fontWeight = FontWeight.Bold)
                        Text("User: ${tx.userName} • ${tx.date}", fontSize = 11.sp)
                    }
                    if (tx.status != "REFUNDED") {
                        OutlinedButton(onClick = { onProcessRefund(tx.id); Toast.makeText(context, "Transaction ${tx.id} Refunded!", Toast.LENGTH_SHORT).show() }) {
                            Text("Refund", fontSize = 10.sp)
                        }
                    } else {
                        Text("REFUNDED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. REPORTS & EXPORT MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminReportsExportView(lang: AppLanguage) {
    val context = LocalContext.current
    val reportCategories = listOf("User Activity & Audit Report", "Machine Fleet Revenue Report", "Rental Bookings & Cancellations", "Road Projects Progress Report", "Platform Financial & Tax Summary", "Workforce Payroll & Hours Log")

    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("System Data Export & Analytics Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }

        items(reportCategories) { cat ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(cat, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text("Comprehensive system analytics log with customizable date range.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { Toast.makeText(context, "Exporting $cat as PDF...", Toast.LENGTH_SHORT).show() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export PDF", fontSize = 10.sp)
                        }
                        Button(onClick = { Toast.makeText(context, "Exporting $cat as Excel...", Toast.LENGTH_SHORT).show() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Excel (.xlsx)", fontSize = 10.sp)
                        }
                        OutlinedButton(onClick = { Toast.makeText(context, "Exporting $cat as CSV...", Toast.LENGTH_SHORT).show() }, modifier = Modifier.weight(1f)) {
                            Text("CSV", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 10. CONTENT MANAGEMENT VIEW
// ==========================================
@Composable
fun AdminContentView(lang: AppLanguage, banners: List<AdminBanner>, newsItems: List<AdminNewsItem>) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Banners & News Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }
        item { Text("Active Promotional Banners", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall) }
        items(banners) { banner ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(banner.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Switch(checked = banner.isActive, onCheckedChange = {})
                }
            }
        }

        item { Text("Platform Announcements & News", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall) }
        items(newsItems) { news ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(news.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Category: ${news.category} • Published: ${news.datePublished} • Views: ${news.views}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ==========================================
// 11. NOTIFICATION DISPATCHER VIEW
// ==========================================
@Composable
fun AdminNotificationsView(lang: AppLanguage, onSendNotification: (String, String, String) -> Unit) {
    val context = LocalContext.current
    var selectedChannel by remember { mutableStateOf("PUSH_NOTIFICATION") }
    var recipientGroup by remember { mutableStateOf("ALL_USERS") }
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState())) {
        Text("Multi-Channel Mass Notification Sender", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue)
        Spacer(modifier = Modifier.height(12.dp))

        Text("Select Delivery Channel:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedChannel == "PUSH_NOTIFICATION", onClick = { selectedChannel = "PUSH_NOTIFICATION" }, label = { Text("Push Notification") })
            FilterChip(selected = selectedChannel == "SMS", onClick = { selectedChannel = "SMS" }, label = { Text("SMS Message") })
            FilterChip(selected = selectedChannel == "EMAIL", onClick = { selectedChannel = "EMAIL" }, label = { Text("Email Broadcast") })
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text("Target Recipient Group:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf("ALL_USERS", "CONTRACTORS", "COMPANIES", "WORKERS", "MACHINE_OWNERS").forEach { group ->
                FilterChip(selected = recipientGroup == group, onClick = { recipientGroup = group }, label = { Text(group.replace("_", " ")) })
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = notifTitle,
            onValueChange = { notifTitle = it },
            label = { Text("Notification Header / Title") },
            modifier = Modifier.fillMaxWidth().testTag("admin_notif_title_input"),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = notifBody,
            onValueChange = { notifBody = it },
            label = { Text("Message Body Content") },
            modifier = Modifier.fillMaxWidth().height(120.dp).testTag("admin_notif_body_input"),
            maxLines = 5
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (notifTitle.isBlank() || notifBody.isBlank()) {
                    Toast.makeText(context, "Please enter title and message body!", Toast.LENGTH_SHORT).show()
                } else {
                    onSendNotification(recipientGroup, notifTitle, notifBody)
                    Toast.makeText(context, "Notification sent via $selectedChannel to $recipientGroup!", Toast.LENGTH_SHORT).show()
                    notifTitle = ""
                    notifBody = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Dispatch Notification Broadcast", fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// 12. SUPPORT CENTER & LIVE CHAT VIEW
// ==========================================
@Composable
fun AdminSupportView(lang: AppLanguage, supportTickets: List<SupportTicket>, onReplyTicket: (String, String) -> Unit) {
    val context = LocalContext.current
    var selectedTicket by remember { mutableStateOf<SupportTicket?>(null) }
    var replyText by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Support Desk & Live Ticket Center", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }
        items(supportTickets) { ticket ->
            Card(modifier = Modifier.fillMaxWidth().clickable { selectedTicket = ticket }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${ticket.ticketNumber} • ${ticket.subject}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(12.dp), color = if (ticket.status == "RESOLVED") Color(0xFFE8F5E9) else Color(0xFFFFF3E0)) {
                            Text(ticket.status, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (ticket.status == "RESOLVED") Color(0xFF2E7D32) else Color(0xFFE65100))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("From: ${ticket.userName} (${ticket.userRole}) • Category: ${ticket.category} • Priority: ${ticket.priority}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (selectedTicket != null) {
        val t = selectedTicket!!
        AlertDialog(
            onDismissRequest = { selectedTicket = null },
            title = { Text("Support Ticket ${t.ticketNumber}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("User: ${t.userName} (${t.userRole})")
                    Text("Subject: ${t.subject}", fontWeight = FontWeight.Bold)
                    Text("Initial Message: 'Hello Admin team, I am experiencing delays in rental payout confirmation.'", fontSize = 12.sp)
                    Divider()
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text("Write Official Admin Reply") },
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReplyTicket(t.id, replyText.ifBlank { "Support ticket reviewed and resolved by RoadRent Admin." })
                    selectedTicket = null
                    Toast.makeText(context, "Ticket ${t.ticketNumber} Replied & Resolved!", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Send Reply & Resolve")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTicket = null }) { Text("Close") }
            }
        )
    }
}

// ==========================================
// 13. SECURITY & AUDIT LOGS VIEW
// ==========================================
@Composable
fun AdminSecurityAuditView(lang: AppLanguage, auditLogs: List<AuditLogEntry>) {
    var is2FAEnabled by remember { mutableStateOf(true) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Security Policy & Live Audit Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue) }

        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = NavyBlue, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mandatory 2FA Authentication for Admins", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Switch(checked = is2FAEnabled, onCheckedChange = { is2FAEnabled = it })
                    }
                    Text("Enforces Google Authenticator TOTP code during admin portal login.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item { Text("Real-Time Audit Trail Log", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall) }

        items(auditLogs) { log ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${log.action} • ${log.target}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Actor: ${log.adminName} • IP: ${log.ipAddress} • ${log.timestamp}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// ==========================================
// 14. APPLICATION SETTINGS VIEW
// ==========================================
@Composable
fun AdminSettingsView(lang: AppLanguage, settings: AdminSystemSettings, onUpdateSettings: (AdminSystemSettings) -> Unit) {
    val context = LocalContext.current
    var taxRate by remember { mutableStateOf(settings.systemTaxPercent.toString()) }
    var commissionRate by remember { mutableStateOf(settings.platformCommissionPercent.toString()) }
    var autoApprove by remember { mutableStateOf(settings.autoApproveBookings) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState())) {
        Text("RoadRent Platform System Configuration", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NavyBlue)
        Spacer(modifier = Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Core Financial & Commission Rates", fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = taxRate,
                    onValueChange = { taxRate = it },
                    label = { Text("System Value Added Tax (VAT %)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = commissionRate,
                    onValueChange = { commissionRate = it },
                    label = { Text("Platform Rental Commission Fee (%)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Auto-Approve Certified Hirer Rentals", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Switch(checked = autoApprove, onCheckedChange = { autoApprove = it })
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val updated = settings.copy(
                    systemTaxPercent = taxRate.toFloatOrNull() ?: 9f,
                    platformCommissionPercent = commissionRate.toFloatOrNull() ?: 5f,
                    autoApproveBookings = autoApprove
                )
                onUpdateSettings(updated)
                Toast.makeText(context, "System Settings Updated Successfully!", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Platform Settings", fontWeight = FontWeight.Bold)
        }
    }
}
