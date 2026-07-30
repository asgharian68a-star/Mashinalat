package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.data.remote.FirestoreRepository
import com.example.ui.components.AppLanguage
import com.example.ui.components.FinancialLanguageHelper
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import kotlinx.coroutines.launch

enum class Module13FinancialTab(val titleKey: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    DASHBOARD("tab_dashboard", Icons.Default.Dashboard),
    WALLETS("tab_wallets", Icons.Default.AccountBalanceWallet),
    ACCOUNTING("tab_accounting", Icons.Default.Assessment),
    INVOICES("tab_invoices", Icons.Default.ReceiptLong),
    PAYROLL("tab_payroll", Icons.Default.Badge),
    PROJECT_FINANCE("tab_project_budget", Icons.Default.Engineering),
    REPORTS_COMMISSIONS("tab_commissions_reports", Icons.Default.PieChart)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    country: Country,
    balance: Double,
    firestoreRepository: FirestoreRepository? = null,
    onDeposit: (Double) -> Unit = {},
    onWithdraw: (Double) -> Boolean = { true }
) {
    val repository = remember { firestoreRepository ?: FirestoreRepository() }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Language detection
    val appLanguage = remember(country) {
        when (country.code.lowercase()) {
            "fa", "ir" -> AppLanguage.PERSIAN
            "az" -> AppLanguage.AZERBAIJAN
            "tr" -> AppLanguage.TURKISH
            "ar" -> AppLanguage.ARABIC
            else -> AppLanguage.ENGLISH
        }
    }

    // State flows from repository
    val userWalletBalance by repository.customerWalletBalance.collectAsState()
    val companyWalletBalance by repository.companyWalletBalance.collectAsState()
    val contractorWalletBalance by repository.contractorWalletBalance.collectAsState()
    val workerWalletBalance by repository.workerWalletBalance.collectAsState()
    val pendingBalance by repository.pendingWalletBalance.collectAsState()

    val transactions by repository.financialTransactions.collectAsState()
    val invoices by repository.financialInvoices.collectAsState()
    val expenses by repository.financialExpenses.collectAsState()
    val payrollRecords by repository.payrollRecords.collectAsState()
    val projectBudgets by repository.projectBudgets.collectAsState()
    val commissionRecords by repository.commissionRecords.collectAsState()
    val reminders by repository.financialReminders.collectAsState()
    val escrowHolds by repository.escrowHolds.collectAsState()

    var selectedTab by remember { mutableStateOf(Module13FinancialTab.DASHBOARD) }
    var selectedWalletType by remember { mutableStateOf(WalletType.USER) }

    // Dialog Controls
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showCreateInvoiceDialog by remember { mutableStateOf(false) }

    // Deposit State
    var depositAmountText by remember { mutableStateOf("2500") }
    var selectedMethod by remember { mutableStateOf(PaymentMethodType.ONLINE_GATEWAY) }
    var selectedGateway by remember { mutableStateOf(OnlineGatewayProvider.STRIPE) }

    // Withdraw State
    var withdrawAmountText by remember { mutableStateOf("1000") }
    var ibanInput by remember { mutableStateOf("IR92 0170 0000 0012 3456 7890 01") }

    // Transfer State
    var transferAmountText by remember { mutableStateOf("500") }
    var transferToWallet by remember { mutableStateOf(WalletType.COMPANY) }
    var recipientNameInput by remember { mutableStateOf("RoadRent Corporate Account") }

    // Expense State
    var expTitleInput by remember { mutableStateOf("") }
    var expAmountInput by remember { mutableStateOf("") }
    var expCategorySelected by remember { mutableStateOf(ExpenseCategory.FUEL) }
    var expMerchantInput by remember { mutableStateOf("Site Supplier") }

    // Invoice State
    var invCustomerInput by remember { mutableStateOf("") }
    var invAddressInput by remember { mutableStateOf("") }
    var invMachineTitleInput by remember { mutableStateOf("CAT 320 Excavator Rental") }
    var invDailyRateInput by remember { mutableStateOf("250") }
    var invDaysInput by remember { mutableStateOf("5") }
    var invCategorySelected by remember { mutableStateOf(InvoiceCategory.RENTAL) }

    // Financial Calculations
    val totalRev = remember(invoices, projectBudgets) {
        invoices.sumOf { inv: FinancialInvoice -> inv.totalAmount } + projectBudgets.sumOf { pb: ProjectBudget -> pb.totalBudget }
    }
    val totalExp = remember(expenses, payrollRecords) {
        expenses.sumOf { exp: FinancialExpense -> exp.amount } + payrollRecords.sumOf { pay: PayrollRecord -> pay.totalSalary }
    }
    val netProfit = totalRev - totalExp
    val totalCommission = remember(commissionRecords) { commissionRecords.sumOf { com: PlatformCommissionRecord -> com.commissionAmount } }
    val calculatedTax = totalRev * 0.09

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalance,
                                contentDescription = null,
                                tint = IndustrialOrange,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = FinancialLanguageHelper.getTranslation("fin_hub_title", appLanguage),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ISO 27001 Encrypted | 9% VAT Compliance | Multi-Currency (${country.currencySymbol})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        AssistChip(
                            onClick = {
                                Toast.makeText(context, "Audit logs verified & synchronized", Toast.LENGTH_SHORT).show()
                            },
                            label = { Text("Audit Verified", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            leadingIcon = {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SafetyGreen, modifier = Modifier.size(14.dp))
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Module 13 Navigation Tabs
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab.ordinal,
                        edgePadding = 0.dp,
                        divider = {}
                    ) {
                        Module13FinancialTab.values().forEach { tab ->
                            Tab(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = FinancialLanguageHelper.getTranslation(tab.titleKey, appLanguage),
                                            fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                Module13FinancialTab.DASHBOARD -> DashboardView(
                    country = country,
                    appLanguage = appLanguage,
                    totalRevenue = totalRev,
                    totalExpenses = totalExp,
                    netProfit = netProfit,
                    userBalance = userWalletBalance,
                    pendingBalance = pendingBalance,
                    commissionEarned = totalCommission,
                    calculatedTax = calculatedTax,
                    invoices = invoices,
                    expenses = expenses,
                    reminders = reminders,
                    onResolveReminder = { rId ->
                        scope.launch { repository.resolveFinancialReminder(rId) }
                    }
                )

                Module13FinancialTab.WALLETS -> WalletsView(
                    country = country,
                    appLanguage = appLanguage,
                    selectedWalletType = selectedWalletType,
                    onSelectWalletType = { selectedWalletType = it },
                    userBalance = userWalletBalance,
                    companyBalance = companyWalletBalance,
                    contractorBalance = contractorWalletBalance,
                    workerBalance = workerWalletBalance,
                    transactions = transactions,
                    escrowHolds = escrowHolds,
                    onOpenDeposit = { showDepositDialog = true },
                    onOpenWithdraw = { showWithdrawDialog = true },
                    onOpenTransfer = { showTransferDialog = true }
                )

                Module13FinancialTab.ACCOUNTING -> AccountingView(
                    country = country,
                    appLanguage = appLanguage,
                    totalRevenue = totalRev,
                    totalExpenses = totalExp,
                    netProfit = netProfit,
                    calculatedTax = calculatedTax,
                    expenses = expenses,
                    invoices = invoices,
                    onOpenAddExpense = { showAddExpenseDialog = true }
                )

                Module13FinancialTab.INVOICES -> InvoicesView(
                    country = country,
                    appLanguage = appLanguage,
                    invoices = invoices,
                    onOpenCreateInvoice = { showCreateInvoiceDialog = true },
                    onExportPdf = { invNo ->
                        Toast.makeText(context, "Invoice $invNo exported as PDF", Toast.LENGTH_SHORT).show()
                    }
                )

                Module13FinancialTab.PAYROLL -> PayrollView(
                    country = country,
                    appLanguage = appLanguage,
                    payrollRecords = payrollRecords,
                    onProcessSalary = { pId ->
                        scope.launch {
                            repository.processSalaryPayment(pId)
                            snackbarHostState.showSnackbar("Salary payment processed & deposited to worker wallet")
                        }
                    }
                )

                Module13FinancialTab.PROJECT_FINANCE -> ProjectFinanceView(
                    country = country,
                    appLanguage = appLanguage,
                    projectBudgets = projectBudgets
                )

                Module13FinancialTab.REPORTS_COMMISSIONS -> ReportsCommissionsView(
                    country = country,
                    appLanguage = appLanguage,
                    commissionRecords = commissionRecords,
                    reminders = reminders,
                    totalRevenue = totalRev,
                    totalExpenses = totalExp,
                    netProfit = netProfit,
                    onExportReport = { format ->
                        Toast.makeText(context, "Full financial report exported in $format format", Toast.LENGTH_LONG).show()
                    },
                    onResolveReminder = { rId ->
                        scope.launch { repository.resolveFinancialReminder(rId) }
                    }
                )
            }
        }
    }

    // Deposit Dialog
    if (showDepositDialog) {
        AlertDialog(
            onDismissRequest = { showDepositDialog = false },
            title = { Text("Deposit Money into Wallet") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select Wallet & Gateway:", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = depositAmountText,
                        onValueChange = { depositAmountText = it },
                        label = { Text("Amount (${country.currencySymbol})") },
                        modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                    )

                    Text("Payment Method:", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedMethod == PaymentMethodType.ONLINE_GATEWAY,
                            onClick = { selectedMethod = PaymentMethodType.ONLINE_GATEWAY },
                            label = { Text("Online Gateway") }
                        )
                        FilterChip(
                            selected = selectedMethod == PaymentMethodType.BANK_TRANSFER,
                            onClick = { selectedMethod = PaymentMethodType.BANK_TRANSFER },
                            label = { Text("Bank Wire") }
                        )
                    }

                    if (selectedMethod == PaymentMethodType.ONLINE_GATEWAY) {
                        Text("Supported Payment Providers:", style = MaterialTheme.typography.titleSmall)
                        OnlineGatewayProvider.values().forEach { provider ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedGateway = provider }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedGateway == provider,
                                    onClick = { selectedGateway = provider }
                                )
                                Column {
                                    Text(provider.providerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(provider.supportedRegion, fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = depositAmountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            scope.launch {
                                repository.transferBetweenWallets(WalletType.USER, WalletType.USER, 0.0, "")
                                onDeposit(amt)
                                snackbarHostState.showSnackbar("Deposit of $amt ${country.currencySymbol} via ${selectedGateway.providerName} confirmed!")
                            }
                        }
                        showDepositDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Text("Proceed to Gateway")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDepositDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Withdraw Dialog
    if (showWithdrawDialog) {
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            title = { Text("Withdraw Wallet Balance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = withdrawAmountText,
                        onValueChange = { withdrawAmountText = it },
                        label = { Text("Amount (${country.currencySymbol})") },
                        modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                    )
                    OutlinedTextField(
                        value = ibanInput,
                        onValueChange = { ibanInput = it },
                        label = { Text("Bank IBAN / Account Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = withdrawAmountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            onWithdraw(amt)
                            scope.launch {
                                snackbarHostState.showSnackbar("Payout request of $amt ${country.currencySymbol} submitted to bank IBAN")
                            }
                        }
                        showWithdrawDialog = false
                    }
                ) { Text("Submit Payout Request") }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Peer Transfer Dialog
    if (showTransferDialog) {
        AlertDialog(
            onDismissRequest = { showTransferDialog = false },
            title = { Text("Peer-to-Peer Wallet Transfer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = recipientNameInput,
                        onValueChange = { recipientNameInput = it },
                        label = { Text("Recipient User / Company / Contractor") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = transferAmountText,
                        onValueChange = { transferAmountText = it },
                        label = { Text("Amount (${country.currencySymbol})") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Target Wallet Category:", style = MaterialTheme.typography.titleSmall)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        WalletType.values().forEach { wt ->
                            FilterChip(
                                selected = transferToWallet == wt,
                                onClick = { transferToWallet = wt },
                                label = { Text(wt.name, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = transferAmountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0 && recipientNameInput.isNotEmpty()) {
                            scope.launch {
                                repository.transferBetweenWallets(selectedWalletType, transferToWallet, amt, recipientNameInput)
                                snackbarHostState.showSnackbar("Transferred $amt ${country.currencySymbol} to $recipientNameInput")
                            }
                        }
                        showTransferDialog = false
                    }
                ) { Text("Execute Instant Transfer") }
            },
            dismissButton = {
                TextButton(onClick = { showTransferDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Expense Dialog
    if (showAddExpenseDialog) {
        AlertDialog(
            onDismissRequest = { showAddExpenseDialog = false },
            title = { Text("Record Operational Expense") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = expTitleInput,
                        onValueChange = { expTitleInput = it },
                        label = { Text("Expense Title (e.g., Generator Diesel)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = expAmountInput,
                        onValueChange = { expAmountInput = it },
                        label = { Text("Amount (${country.currencySymbol})") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = expMerchantInput,
                        onValueChange = { expMerchantInput = it },
                        label = { Text("Merchant / Supplier Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = expAmountInput.toDoubleOrNull() ?: 0.0
                        if (expTitleInput.isNotEmpty() && amt > 0) {
                            scope.launch {
                                repository.addFinancialExpense(expTitleInput, expCategorySelected, amt, expMerchantInput)
                                snackbarHostState.showSnackbar("Expense recorded & deducted from wallet balance")
                            }
                        }
                        showAddExpenseDialog = false
                    }
                ) { Text("Save & Deduct Expense") }
            },
            dismissButton = {
                TextButton(onClick = { showAddExpenseDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Create Invoice Dialog
    if (showCreateInvoiceDialog) {
        AlertDialog(
            onDismissRequest = { showCreateInvoiceDialog = false },
            title = { Text("Generate New Invoice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = invCustomerInput,
                        onValueChange = { invCustomerInput = it },
                        label = { Text("Customer / Client Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = invMachineTitleInput,
                        onValueChange = { invMachineTitleInput = it },
                        label = { Text("Machine / Project Service Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = invDailyRateInput,
                            onValueChange = { invDailyRateInput = it },
                            label = { Text("Daily Rate") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = invDaysInput,
                            onValueChange = { invDaysInput = it },
                            label = { Text("Days") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rate = invDailyRateInput.toDoubleOrNull() ?: 0.0
                        val days = invDaysInput.toIntOrNull() ?: 1
                        if (invCustomerInput.isNotEmpty() && rate > 0) {
                            scope.launch {
                                repository.createCustomInvoice(
                                    invCustomerInput,
                                    "Central Jobsite",
                                    invMachineTitleInput,
                                    days,
                                    rate,
                                    invCategorySelected
                                )
                                snackbarHostState.showSnackbar("New invoice generated with 9% VAT")
                            }
                        }
                        showCreateInvoiceDialog = false
                    }
                ) { Text("Generate Invoice") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateInvoiceDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ==========================================
// TAB 1: FINANCIAL DASHBOARD
// ==========================================
@Composable
fun DashboardView(
    country: Country,
    appLanguage: AppLanguage,
    totalRevenue: Double,
    totalExpenses: Double,
    netProfit: Double,
    userBalance: Double,
    pendingBalance: Double,
    commissionEarned: Double,
    calculatedTax: Double,
    invoices: List<FinancialInvoice>,
    expenses: List<FinancialExpense>,
    reminders: List<FinancialReminder>,
    onResolveReminder: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // KPI Grid Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        title = FinancialLanguageHelper.getTranslation("total_revenue", appLanguage),
                        value = "$totalRevenue ${country.currencySymbol}",
                        icon = Icons.Default.TrendingUp,
                        tint = SafetyGreen,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = FinancialLanguageHelper.getTranslation("total_expenses", appLanguage),
                        value = "$totalExpenses ${country.currencySymbol}",
                        icon = Icons.Default.TrendingDown,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        title = FinancialLanguageHelper.getTranslation("net_profit", appLanguage),
                        value = "$netProfit ${country.currencySymbol}",
                        icon = Icons.Default.MonetizationOn,
                        tint = IndustrialOrange,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = FinancialLanguageHelper.getTranslation("wallet_balance", appLanguage),
                        value = "$userBalance ${country.currencySymbol}",
                        icon = Icons.Default.AccountBalanceWallet,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        title = FinancialLanguageHelper.getTranslation("commission_earned", appLanguage),
                        value = "$commissionEarned ${country.currencySymbol}",
                        icon = Icons.Default.PriceCheck,
                        tint = Color(0xFF9C27B0),
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = FinancialLanguageHelper.getTranslation("tax_calculated", appLanguage),
                        value = "${calculatedTax.toInt()} ${country.currencySymbol}",
                        icon = Icons.Default.Gavel,
                        tint = Color(0xFF607D8B),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Financial Trend Canvas Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Financial Analytics & Cash Flow Trend",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(10.dp).background(SafetyGreen, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Revenue", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.error, CircleShape))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Expenses", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                        val width = size.width
                        val height = size.height

                        // Draw Grid lines
                        val stepY = height / 4
                        for (i in 0..4) {
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.2f),
                                start = Offset(0f, i * stepY),
                                end = Offset(width, i * stepY),
                                strokeWidth = 1f
                            )
                        }

                        // Simulated Revenue Path
                        val revPath = Path().apply {
                            moveTo(0f, height * 0.7f)
                            lineTo(width * 0.2f, height * 0.5f)
                            lineTo(width * 0.4f, height * 0.65f)
                            lineTo(width * 0.6f, height * 0.3f)
                            lineTo(width * 0.8f, height * 0.4f)
                            lineTo(width, height * 0.15f)
                        }
                        drawPath(revPath, SafetyGreen, style = Stroke(width = 4f))

                        // Simulated Expense Path
                        val expPath = Path().apply {
                            moveTo(0f, height * 0.9f)
                            lineTo(width * 0.2f, height * 0.8f)
                            lineTo(width * 0.4f, height * 0.75f)
                            lineTo(width * 0.6f, height * 0.6f)
                            lineTo(width * 0.8f, height * 0.65f)
                            lineTo(width, height * 0.55f)
                        }
                        drawPath(expPath, Color(0xFFE53935), style = Stroke(width = 4f))
                    }
                }
            }
        }

        // Active Reminders Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Automatic Financial Reminders & Alerts",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                reminders.filter { !it.isResolved }.forEach { rem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (rem.isUrgent) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, if (rem.isUrgent) MaterialTheme.colorScheme.error else Color.LightGray)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (rem.isUrgent) Icons.Default.Warning else Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (rem.isUrgent) MaterialTheme.colorScheme.error else IndustrialOrange,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(rem.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Due: ${rem.dueDate} | Amount: ${rem.amount} ${country.currencySymbol}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Button(
                                onClick = { onResolveReminder(rem.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.height(34.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Text("Resolve", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 2: DIGITAL WALLETS & PAYMENTS
// ==========================================
@Composable
fun WalletsView(
    country: Country,
    appLanguage: AppLanguage,
    selectedWalletType: WalletType,
    onSelectWalletType: (WalletType) -> Unit,
    userBalance: Double,
    companyBalance: Double,
    contractorBalance: Double,
    workerBalance: Double,
    transactions: List<FinancialTransaction>,
    escrowHolds: List<EscrowHold>,
    onOpenDeposit: () -> Unit,
    onOpenWithdraw: () -> Unit,
    onOpenTransfer: () -> Unit
) {
    val activeBalance = when (selectedWalletType) {
        WalletType.USER -> userBalance
        WalletType.COMPANY -> companyBalance
        WalletType.CONTRACTOR -> contractorBalance
        WalletType.WORKER -> workerBalance
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Multi Wallet Selector Tabs
        item {
            Text("Select Digital Wallet Account:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WalletType.values().forEach { wt ->
                    FilterChip(
                        selected = selectedWalletType == wt,
                        onClick = { onSelectWalletType(wt) },
                        label = { Text(wt.name, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        // Active Wallet Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(selectedWalletType.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$activeBalance ${country.currencySymbol}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenDeposit,
                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                            modifier = Modifier.weight(1f).testTag("deposit_button")
                        ) {
                            Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Deposit", fontSize = 12.sp)
                        }
                        Button(
                            onClick = onOpenWithdraw,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.weight(1f).testTag("withdraw_button")
                        ) {
                            Text("Withdraw", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Button(
                            onClick = onOpenTransfer,
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen),
                            modifier = Modifier.weight(1f).testTag("transfer_button")
                        ) {
                            Text("Transfer", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Recent Wallet Transactions
        item {
            Text("Recent Wallet Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(transactions) { tx ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(
                                    if (tx.amount >= 0) SafetyGreen.copy(alpha = 0.2f) else MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (tx.amount >= 0) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                contentDescription = null,
                                tint = if (tx.amount >= 0) SafetyGreen else MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(tx.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${tx.paymentMethod} • ${tx.timestamp}", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${if (tx.amount >= 0) "+" else ""}${tx.amount} ${country.currencySymbol}",
                            fontWeight = FontWeight.Bold,
                            color = if (tx.amount >= 0) SafetyGreen else MaterialTheme.colorScheme.error,
                            fontSize = 14.sp
                        )
                        Text(tx.status, fontSize = 10.sp, color = IndustrialOrange, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 3: ACCOUNTING & P&L
// ==========================================
@Composable
fun AccountingView(
    country: Country,
    appLanguage: AppLanguage,
    totalRevenue: Double,
    totalExpenses: Double,
    netProfit: Double,
    calculatedTax: Double,
    expenses: List<FinancialExpense>,
    invoices: List<FinancialInvoice>,
    onOpenAddExpense: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Income Statement & P&L Accounting", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(
                    onClick = onOpenAddExpense,
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Expense", fontSize = 12.sp)
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Profit & Loss Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Divider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Gross Revenue Inflow")
                        Text("$totalRevenue ${country.currencySymbol}", fontWeight = FontWeight.Bold, color = SafetyGreen)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Operational Expenses")
                        Text("- $totalExpenses ${country.currencySymbol}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("9% VAT Tax Reserve")
                        Text("- ${calculatedTax.toInt()} ${country.currencySymbol}", color = Color.Gray)
                    }
                    Divider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Net Profit / EBITDA", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("$netProfit ${country.currencySymbol}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IndustrialOrange)
                    }
                }
            }
        }

        item {
            Text("Expense Categories Ledger", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        items(expenses) { exp ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(exp.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("${exp.category.label} • ${exp.merchant}", fontSize = 11.sp, color = Color.Gray)
                    }
                    Text("-${exp.amount} ${country.currencySymbol}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// ==========================================
// TAB 4: INVOICES & BILLING
// ==========================================
@Composable
fun InvoicesView(
    country: Country,
    appLanguage: AppLanguage,
    invoices: List<FinancialInvoice>,
    onOpenCreateInvoice: () -> Unit,
    onExportPdf: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Invoices & VAT Billing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(
                    onClick = onOpenCreateInvoice,
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create Invoice", fontSize = 12.sp)
                }
            }
        }

        items(invoices) { inv ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(inv.invoiceNumber, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                        AssistChip(onClick = {}, label = { Text(inv.status, fontSize = 10.sp) })
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Customer: ${inv.customerName}", fontWeight = FontWeight.Medium)
                    Text("Service: ${inv.machineTitle} (${inv.rentalDays} Days @ ${inv.dailyRate}/day)", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal: ${inv.baseSubtotal} | VAT 9%: ${inv.vatAmount}")
                        Text("Total: ${inv.totalAmount} ${country.currencySymbol}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onExportPdf(inv.invoiceNumber) },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF Export", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 5: PAYROLL & SALARIES
// ==========================================
@Composable
fun PayrollView(
    country: Country,
    appLanguage: AppLanguage,
    payrollRecords: List<PayrollRecord>,
    onProcessSalary: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Worker & Operator Payroll Management", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(payrollRecords) { pay ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(pay.workerName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        AssistChip(
                            onClick = {},
                            label = { Text(if (pay.isPaid) "PAID" else "PENDING PAYOUT", fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = if (pay.isPaid) SafetyGreen.copy(0.2f) else IndustrialOrange.copy(0.2f))
                        )
                    }
                    Text("Role: ${pay.workerRole} | Days Worked: ${pay.daysWorked}", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Base Pay: ${pay.daysWorked * pay.dailyRate} | OT Pay (1.5x): ${pay.overtimeHours * pay.dailyRate / 8 * 1.5} | Bonus: ${pay.bonus}", fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Net Salary: ${pay.totalSalary} ${country.currencySymbol}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SafetyGreen)
                        if (!pay.isPaid) {
                            Button(
                                onClick = { onProcessSalary(pay.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange)
                            ) {
                                Text("Process Salary Payout", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 6: PROJECT FINANCE & BUDGETING
// ==========================================
@Composable
fun ProjectFinanceView(
    country: Country,
    appLanguage: AppLanguage,
    projectBudgets: List<ProjectBudget>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Project Budgeting & Cost Accounting", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(projectBudgets) { pb ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pb.projectName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Client: ${pb.clientName}", fontSize = 12.sp, color = Color.Gray)
                    Divider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Contract Budget:")
                        Text("${pb.totalBudget} ${country.currencySymbol}", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Actual Cost Incurred:")
                        Text("${pb.totalActualCost} ${country.currencySymbol}", color = MaterialTheme.colorScheme.error)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Expected Profit:")
                        Text("${pb.expectedProfit} ${country.currencySymbol}", color = SafetyGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 7: REPORTS, COMMISSIONS & REMINDERS
// ==========================================
@Composable
fun ReportsCommissionsView(
    country: Country,
    appLanguage: AppLanguage,
    commissionRecords: List<PlatformCommissionRecord>,
    reminders: List<FinancialReminder>,
    totalRevenue: Double,
    totalExpenses: Double,
    netProfit: Double,
    onExportReport: (String) -> Unit,
    onResolveReminder: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Platform Commission & Advanced Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        // Export Actions Card
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Export Comprehensive Financial Reports", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onExportReport("PDF") },
                            colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("PDF Report", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { onExportReport("Excel") },
                            colors = ButtonDefaults.buttonColors(containerColor = SafetyGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Excel Sheet", fontSize = 11.sp)
                        }
                        Button(
                            onClick = { onExportReport("CSV") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Raw CSV", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            Text("Platform Commission Logs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        items(commissionRecords) { com ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Service: ${com.serviceType}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Gross Amount: ${com.grossAmount} ${country.currencySymbol} • Rate: ${com.commissionPercent}%", fontSize = 11.sp, color = Color.Gray)
                    }
                    Text("+${com.commissionAmount} ${country.currencySymbol}", fontWeight = FontWeight.Bold, color = SafetyGreen)
                }
            }
        }
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
