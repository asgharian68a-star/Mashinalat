package com.example.data.model

data class CustomerNotificationLog(
    val id: String,
    val title: String,
    val body: String,
    val channel: String, // "PUSH", "SMS", "EMAIL"
    val timestamp: String,
    val isRead: Boolean = false
)

data class CouponCode(
    val code: String,
    val discountPercent: Double = 0.0,
    val fixedDiscount: Double = 0.0,
    val description: String,
    val minOrderValue: Double = 0.0
)

data class MachineReport(
    val id: String,
    val machineId: String,
    val machineTitle: String,
    val customerName: String,
    val reason: String,
    val timestamp: String,
    val status: String = "PENDING_REVIEW"
)

data class WalletTransaction(
    val id: String,
    val title: String,
    val amount: Double,
    val type: String, // "TOP_UP", "RENTAL_PAYMENT", "REFUND", "ESCROW_RELEASE"
    val timestamp: String
)
