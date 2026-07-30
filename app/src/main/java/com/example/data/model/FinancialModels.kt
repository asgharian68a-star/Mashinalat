package com.example.data.model

enum class PaymentMethodType(val displayName: String, val iconName: String) {
    WALLET("RoadRent Wallet", "AccountBalanceWallet"),
    CREDIT_CARD("Credit / Debit Card", "CreditCard"),
    BANK_TRANSFER("Direct Bank Wire / IBAN", "AccountBalance"),
    CASH("Cash on Delivery / Site", "Payments"),
    ONLINE_GATEWAY("Online Payment Gateway", "Language")
}

enum class OnlineGatewayProvider(val providerName: String, val supportedRegion: String) {
    STRIPE("Stripe International", "Global (USD/EUR/GBP)"),
    PAYPAL("PayPal Wallet", "Global (USD/EUR)"),
    ZARINPAL("ZarinPal WebGate", "Iran (IRT / IRR)"),
    IDPAY("IDPay Direct Gateway", "Iran (IRT)"),
    SHAPARAK("Shaparak / Mellat Shetab", "Iran (IRR)")
}

data class FinancialTransaction(
    val id: String,
    val title: String,
    val amount: Double,
    val type: String, // "DEPOSIT", "WITHDRAWAL", "RENTAL_ESCROW_HOLD", "ESCROW_RELEASE", "REFUND", "SERVICE_PAYMENT"
    val paymentMethod: String,
    val timestamp: String,
    val status: String = "COMPLETED", // "COMPLETED", "PENDING", "HELD_IN_ESCROW", "REFUNDED"
    val referenceNo: String = ""
)

data class EscrowHold(
    val id: String,
    val bookingId: String,
    val machineTitle: String,
    val customerName: String,
    val ownerName: String,
    val rentalAmount: Double,
    val securityDeposit: Double,
    val status: String = "HELD", // "HELD", "RELEASED_TO_OWNER", "REFUNDED_TO_CUSTOMER", "DISPUTED"
    val createdAt: String
)

data class FinancialDispute(
    val id: String,
    val bookingId: String,
    val machineTitle: String,
    val raisedBy: String,
    val reason: String,
    val amountInDispute: Double,
    val status: String = "PENDING_REVIEW", // "PENDING_REVIEW", "UNDER_INVESTIGATION", "RESOLVED_REFUND", "RESOLVED_RELEASE"
    val createdAt: String,
    val adminNotes: String = ""
)

data class DigitalContract(
    val id: String,
    val bookingId: String,
    val machineTitle: String,
    val serialNumber: String = "HE-2026-X918",
    val customerName: String,
    val ownerName: String = "RoadRent Heavy Equipment Partner",
    val startDate: String,
    val endDate: String,
    val dailyRate: Double,
    val rentalDays: Int,
    val vatPercent: Double = 9.0,
    val totalAmount: Double,
    val customerSignature: String = "", // Digital Signature SVG/base64/text
    val ownerSignature: String = "Signed Digitally by Fleet Owner #OWN-9921",
    val isSignedByCustomer: Boolean = false,
    val isSignedByOwner: Boolean = true,
    val createdAt: String
)

data class FinancialInvoice(
    val id: String,
    val invoiceNumber: String,
    val bookingId: String,
    val customerName: String,
    val billingAddress: String,
    val machineTitle: String,
    val rentalDays: Int,
    val dailyRate: Double,
    val baseSubtotal: Double,
    val vatPercent: Double = 9.0,
    val vatAmount: Double,
    val securityDeposit: Double = 300.0,
    val totalAmount: Double,
    val paymentMethod: String,
    val status: String = "PAID",
    val issueDate: String,
    val dueDate: String = "2026-08-15",
    val category: InvoiceCategory = InvoiceCategory.RENTAL
)

enum class WalletType(val label: String) {
    USER("Personal User Wallet"),
    COMPANY("Enterprise Company Wallet"),
    CONTRACTOR("Contractor Escrow Wallet"),
    WORKER("Worker Salary Wallet")
}

enum class InvoiceCategory(val label: String) {
    RENTAL("Rental Invoice"),
    PROJECT("Road Construction Project Invoice"),
    MAINTENANCE("Machinery Maintenance Invoice"),
    WORKER_SALARY("Worker Salary Payroll Invoice")
}

enum class ExpenseCategory(val label: String) {
    FUEL("Diesel & Lubricant Fuel"),
    REPAIRS("Emergency Parts & Repairs"),
    MAINTENANCE("Routine Machine Servicing"),
    SALARIES("Site Worker Payroll"),
    MATERIALS("Asphalt, Concrete & Aggregate"),
    TRANSPORTATION("Heavy Lowboy Haulage"),
    OFFICE_EXPENSES("Administrative & Software"),
    MISCELLANEOUS("Other General Operational")
}

data class FinancialExpense(
    val id: String,
    val title: String,
    val category: ExpenseCategory,
    val amount: Double,
    val date: String,
    val merchant: String = "Site Logistics",
    val isPaid: Boolean = true,
    val receiptRef: String = "EXP-9821"
)

data class PayrollRecord(
    val id: String,
    val workerId: String,
    val workerName: String,
    val workerRole: String, // "HEAVY_OPERATOR", "SITE_SUPERVISOR", "MECHANIC", "WORKER"
    val daysWorked: Int,
    val dailyRate: Double,
    val overtimeHours: Double,
    val overtimeRate: Double = 1.5,
    val bonus: Double = 0.0,
    val deductions: Double = 0.0,
    val totalSalary: Double,
    val isPaid: Boolean = false,
    val payDate: String = "2026-07-30"
)

data class ProjectBudget(
    val id: String,
    val projectName: String,
    val clientName: String,
    val totalBudget: Double,
    val materialCost: Double,
    val fuelCost: Double,
    val equipmentCost: Double,
    val laborCost: Double,
    val maintenanceCost: Double,
    val totalActualCost: Double,
    val expectedProfit: Double,
    val actualProfit: Double
)

data class PlatformCommissionRecord(
    val id: String,
    val serviceType: String, // "MACHINE_RENTAL", "WORKER_HIRING", "MAINTENANCE_SERVICE", "SPARE_PARTS", "TRANSPORTATION"
    val referenceId: String,
    val grossAmount: Double,
    val commissionPercent: Double,
    val commissionAmount: Double,
    val date: String
)

data class FinancialReminder(
    val id: String,
    val title: String,
    val reminderType: String, // "INVOICE_DUE", "SALARY_PAYMENT", "SUBSCRIPTION_RENEWAL", "PENDING_PAYMENT", "BUDGET_WARNING"
    val dueDate: String,
    val amount: Double,
    val isResolved: Boolean = false,
    val isUrgent: Boolean = false
)

data class FinancialReportSummary(
    val period: String, // "DAILY", "WEEKLY", "MONTHLY", "ANNUAL"
    val totalRevenue: Double,
    val totalExpenses: Double,
    val netProfit: Double,
    val taxAmount: Double,
    val commissionEarned: Double,
    val walletBalance: Double,
    val pendingPayments: Double
)

