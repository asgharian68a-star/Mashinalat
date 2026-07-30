package com.example.data.model

enum class PartCategory(val displayName: String) {
    OEM("OEM Parts"),
    USED("Used Parts"),
    HYDRAULIC("Hydraulic Parts"),
    ENGINE("Engine Parts"),
    ELECTRICAL("Electrical Parts"),
    FILTERS("Filters & Maintenance"),
    OIL("Oil & Lubricants"),
    TRACKS("Tracks & Undercarriage"),
    BUCKETS("Buckets & Attachments"),
    HAMMER("Hydraulic Breakers"),
    TYRES("O T R Tyres")
}

data class PartItem(
    val id: String,
    val name: String,
    val category: PartCategory,
    val compatibleBrand: String,
    val partNumber: String,
    val price: Double,
    val currency: String,
    val countryCode: String,
    val sellerName: String,
    val sellerPhone: String,
    val stockCount: Int,
    val isOem: Boolean,
    val rating: Float = 4.9f,
    val description: String
)

data class TenderOffer(
    val ownerId: String,
    val ownerName: String,
    val machineModel: String,
    val proposedPrice: Double,
    val estimatedDays: Int,
    val comment: String
)

data class TenderItem(
    val id: String,
    val projectTitle: String,
    val requiredMachineType: String,
    val locationCity: String,
    val countryCode: String,
    val durationDays: Int,
    val estimatedBudget: Double,
    val currency: String,
    val deadlineDate: String,
    val description: String,
    val offersCount: Int = 3,
    val bids: List<TenderOffer> = emptyList(),
    val status: String = "OPEN"
)

data class AuctionItem(
    val id: String,
    val machineTitle: String,
    val category: MachineCategory,
    val brand: String,
    val year: Int,
    val startingPrice: Double,
    val currentBid: Double,
    val minBidIncrement: Double = 500.0,
    val currency: String,
    val endTimestampMillis: Long,
    val totalBids: Int,
    val topBidderName: String? = null,
    val isClosed: Boolean = false
)

data class ServiceItem(
    val id: String,
    val serviceType: String,
    val providerName: String,
    val phone: String,
    val city: String,
    val countryCode: String,
    val rating: Float,
    val isEmergency247: Boolean,
    val description: String,
    val hourlyCost: Double
)

data class Booking(
    val id: String,
    val machineId: String,
    val machineTitle: String,
    val rentalType: String, // Hourly, Daily, Weekly, Monthly
    val startDate: String,
    val endDate: String,
    val totalCost: Double,
    val currency: String,
    val customerName: String,
    val status: String = "CONFIRMED", // CONFIRMED, PENDING, COMPLETED, CANCELLED
    val gpsLat: Double = 35.6892,
    val gpsLng: Double = 51.3890
)
