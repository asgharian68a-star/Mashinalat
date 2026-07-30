package com.example.data.model

enum class MaintenanceCategory(val displayName: String, val iconName: String) {
    MOBILE_MECHANIC("Mobile Mechanic", "Build"),
    HYDRAULIC_REPAIR("Hydraulic Repair", "Water"),
    ENGINE_REPAIR("Engine Repair", "Engineering"),
    GEARBOX_REPAIR("Gearbox Repair", "Settings"),
    ELECTRICAL_REPAIR("Electrical Repair", "ElectricalServices"),
    WELDING("Welding & Structural Repair", "Handyman"),
    TIRE_REPAIR("Tire & Track Repair", "TireRepair"),
    OIL_CHANGE("Oil Change & Fluid Flush", "Opacity"),
    GREASING("Chassis Greasing & Lube", "OilBarrel"),
    FUEL_DELIVERY("Mobile Diesel Fuel Delivery", "LocalGasStation"),
    BATTERY_REPLACEMENT("Battery Replacement", "BatteryChargingFull"),
    EMERGENCY_BREAKDOWN("Emergency Breakdown Service 24/7", "Warning"),
    PREVENTIVE_MAINTENANCE("Preventive Maintenance (PM)", "Schedule"),
    MACHINE_INSPECTION("Comprehensive Machine Inspection", "Verified")
}

enum class MaintenanceSparePartCategory(val displayName: String) {
    ENGINE_PARTS("Engine Parts"),
    HYDRAULIC_PARTS("Hydraulic Parts"),
    UNDERCARRIAGE_PARTS("Undercarriage & Tracks"),
    FILTERS("Filters (Fuel, Oil, Air)"),
    OILS_LUBRICANTS("Oils & Lubricants"),
    TIRES("Heavy Equipment Tires"),
    ELECTRICAL_PARTS("Electrical & Sensors"),
    BEARINGS("Bearings & Seals"),
    CUTTING_EDGES("Cutting Edges & Blades"),
    TEETH_BUCKETS("Bucket Teeth & Adapters"),
    BELTS("Engine Belts & Hoses"),
    BATTERIES("Heavy Duty Batteries")
}

enum class MaintenanceTransportType(val displayName: String, val baseRatePerKm: Double) {
    LOWBED_TRAILER("Lowbed Trailer (Up to 60 Tons)", 8.5),
    FLATBED_TRAILER("Flatbed Trailer (Up to 25 Tons)", 5.0),
    HEAVY_HAUL("Heavy Haul Multi-Axle Modular Transporter", 15.0),
    CRANE_TRANSPORT("Crane Truck & Rigging Transport", 12.0),
    MACHINE_RELOCATION("Turnkey Jobsite Machine Relocation", 10.0),
    ESCORT_VEHICLES("Oversized Load Escort & Pilot Car", 3.0)
}

data class ServiceProvider(
    val id: String,
    val name: String,
    val serviceCategory: MaintenanceCategory,
    val rating: Double = 4.9,
    val reviewCount: Int = 42,
    val phone: String,
    val city: String,
    val isEmergency247: Boolean = true,
    val distanceKm: Double = 4.2,
    val lat: Double = 35.7200,
    val lng: Double = 51.4200
)

data class MaintenanceServiceRecord(
    val id: String,
    val machineName: String,
    val machineSerial: String,
    val serviceType: String,
    val date: String,
    val operatingHours: Int,
    val technicianName: String,
    val cost: Double,
    val reportNotes: String,
    val partsReplaced: List<String>,
    val status: String = "COMPLETED" // "SCHEDULED", "IN_PROGRESS", "COMPLETED"
)

data class TransportBooking(
    val id: String,
    val bookingNumber: String,
    val machineName: String,
    val transportType: MaintenanceTransportType,
    val pickupLocation: String,
    val destinationLocation: String,
    val distanceKm: Double,
    val estimatedCost: Double,
    val driverName: String = "Saeed Kazemi (Volvo FH16 Lowbed)",
    val driverPhone: String = "+98 912 333 4455",
    val currentLat: Double = 35.7100,
    val currentLng: Double = 51.4100,
    val eta: String = "45 Mins",
    val status: String = "IN_TRANSIT", // "BOOKED", "DISPATCHED", "IN_TRANSIT", "DELIVERED"
    val createdAt: String
)

data class AiDiagnosisResult(
    val machineModel: String,
    val detectedFaults: List<String>,
    val recommendedParts: List<String>,
    val estimatedRepairCost: Double,
    val estimatedRepairHours: Double,
    val preventiveAdvice: List<String>,
    val confidenceScore: Double = 0.94
)
