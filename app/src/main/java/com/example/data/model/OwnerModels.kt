package com.example.data.model

data class OwnerReview(
    val id: String,
    val customerName: String,
    val machineTitle: String,
    val rating: Float,
    val comment: String,
    val date: String
)

data class OwnerNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val isRead: Boolean = false,
    val type: String = "RENTAL_REQUEST" // RENTAL_REQUEST, PAYMENT, SYSTEM, REVIEW
)

data class OwnerEarningsSummary(
    val totalEarnings: Double = 34500.0,
    val activeRentalEarnings: Double = 18200.0,
    val salesEarnings: Double = 16300.0,
    val pendingPayouts: Double = 4200.0,
    val availableWalletBalance: Double = 14100.0
)
