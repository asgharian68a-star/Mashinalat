package com.example.data.model

enum class UserAccountStatus(val displayName: String) {
    ACTIVE("Active"),
    PENDING_VERIFICATION("Pending Verification"),
    SUSPENDED("Suspended"),
    BLOCKED("Blocked")
}

data class SystemUser(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val status: UserAccountStatus = UserAccountStatus.ACTIVE,
    val isVerified: Boolean = true,
    val registeredDate: String,
    val lastLogin: String,
    val rating: Float = 4.8f,
    val walletBalance: Double = 2500.0,
    val completedTransactions: Int = 14
)

data class CompanyProfile(
    val id: String,
    val companyName: String,
    val regNumber: String,
    val ceoName: String,
    val rating: Float = 4.9f,
    val isVerified: Boolean = true,
    val activeProjectsCount: Int = 5,
    val fleetSize: Int = 18,
    val employeeCount: Int = 45,
    val documentsCount: Int = 8
)

data class AdminPaymentTransaction(
    val id: String,
    val userId: String,
    val userName: String,
    val type: String, // "RENTAL_PAYMENT", "WALLET_TOPUP", "WITHDRAWAL", "COMMISSION_PAYOUT"
    val amount: Double,
    val status: String, // "COMPLETED", "PENDING", "REFUNDED"
    val date: String,
    val gateway: String = "Stripe / ZarinPal"
)

data class SupportTicket(
    val id: String,
    val ticketNumber: String,
    val userName: String,
    val userRole: String,
    val subject: String,
    val category: String, // "RENTAL", "PAYMENT", "TECHNICAL", "COMPLAINT"
    val priority: String, // "HIGH", "MEDIUM", "LOW"
    val status: String = "OPEN", // "OPEN", "IN_PROGRESS", "RESOLVED"
    val dateCreated: String,
    val messagesCount: Int = 3
)

data class AuditLogEntry(
    val id: String,
    val adminName: String,
    val action: String,
    val target: String,
    val timestamp: String,
    val ipAddress: String = "192.168.1.104"
)

data class AdminSystemSettings(
    val defaultLanguage: String = "ENGLISH",
    val defaultCurrency: String = "USD ($)",
    val systemTaxPercent: Float = 9.0f,
    val platformCommissionPercent: Float = 5.0f,
    val autoApproveBookings: Boolean = false,
    val require2FAForAdmins: Boolean = true,
    val minWithdrawalAmount: Double = 100.0
)

data class AdminBanner(
    val id: String,
    val title: String,
    val imageUrl: String,
    val targetScreen: String,
    val isActive: Boolean = true
)

data class AdminNewsItem(
    val id: String,
    val title: String,
    val category: String,
    val datePublished: String,
    val views: Int = 1420
)
