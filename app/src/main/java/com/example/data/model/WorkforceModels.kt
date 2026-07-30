package com.example.data.model

enum class WorkerCategory(val displayName: String, val categoryGroup: String) {
    GENERAL_LABOR("General Labor", "General Construction"),
    ASPHALT_WORKER("Asphalt Worker", "Paving & Asphalt"),
    ASPHALT_FINISHER("Asphalt Finisher (Maleh Kesh)", "Paving & Asphalt"),
    EXCAVATOR_OPERATOR("Excavator Operator", "Heavy Equipment"),
    LOADER_OPERATOR("Loader Operator", "Heavy Equipment"),
    BULLDOZER_OPERATOR("Bulldozer Operator", "Heavy Equipment"),
    GRADER_OPERATOR("Grader Operator", "Heavy Equipment"),
    PAVER_OPERATOR("Paver Operator", "Heavy Equipment"),
    STEEL_ROLLER_OPERATOR("Steel Roller Operator", "Heavy Equipment"),
    PNEUMATIC_ROLLER_OPERATOR("Pneumatic Roller Operator", "Heavy Equipment"),
    DUMP_TRUCK_DRIVER("Dump Truck Driver", "Haulage & Fleet"),
    WATER_TANK_DRIVER("Water Tank Driver", "Haulage & Fleet"),
    BITUMEN_TANK_DRIVER("Bitumen Tank Driver", "Haulage & Fleet"),
    ASPHALT_PLANT_OPERATOR("Asphalt Plant Operator", "Plant Operators"),
    BATCHING_PLANT_OPERATOR("Batching Plant Operator", "Plant Operators"),
    CRANE_OPERATOR("Crane Operator", "Heavy Equipment"),
    MECHANIC("Heavy Equipment Mechanic", "Technical & Repair"),
    ELECTRICIAN("Industrial Electrician", "Technical & Repair"),
    WELDER("Certified Structural Welder", "Technical & Repair"),
    SURVEYOR("Land Surveyor", "Engineering & Ops"),
    CIVIL_ENGINEER("Civil Engineer", "Engineering & Ops"),
    ROAD_ENGINEER("Road & Highway Engineer", "Engineering & Ops"),
    SITE_SUPERVISOR("Site Supervisor / Foreman", "Engineering & Ops"),
    QC_ENGINEER("Quality Control (QC) Engineer", "Engineering & Ops"),
    HSE_OFFICER("HSE Safety Officer", "Engineering & Ops")
}

enum class HireDurationType(val displayName: String, val unitLabel: String) {
    HOURLY("Hire by Hour", "hr"),
    DAILY("Hire by Day", "day"),
    WEEKLY("Hire by Week", "wk"),
    MONTHLY("Hire by Month", "mo")
}

data class WorkerReview(
    val reviewerName: String,
    val rating: Double,
    val comment: String,
    val date: String
)

data class WorkerProfile(
    val id: String,
    val fullName: String,
    val category: WorkerCategory,
    val avatarUrl: String = "",
    val phone: String,
    val city: String,
    val countryCode: String = "IR",
    val latitude: Double,
    val longitude: Double,
    val bioResume: String,
    val experienceYears: Int,
    val hourlyRate: Double,
    val dailyRate: Double,
    val weeklyRate: Double,
    val monthlyRate: Double,
    val skills: List<String>,
    val certificates: List<String>,
    val driverLicenses: List<String>,
    val languages: List<String>,
    val rating: Double = 4.8,
    val reviewCount: Int = 14,
    val reviews: List<WorkerReview> = emptyList(),
    val isAvailable: Boolean = true,
    val availabilityStatus: String = "Available for Dispatch"
)

data class DigitalWorkContract(
    val id: String,
    val workerId: String,
    val workerName: String,
    val employerName: String,
    val categoryName: String,
    val hireDurationType: String, // "HOURLY", "DAILY", "WEEKLY", "MONTHLY"
    val durationUnits: Int,
    val ratePerUnit: Double,
    val totalContractAmount: Double,
    val startDate: String,
    val endDate: String,
    val jobsiteAddress: String,
    val employerSignature: String = "",
    val workerSignature: String = "",
    val isSignedByEmployer: Boolean = true,
    val isSignedByWorker: Boolean = true,
    val status: String = "ACTIVE", // "ACTIVE", "COMPLETED", "TERMINATED"
    val createdAt: String
)

data class GpsAttendanceLog(
    val id: String,
    val contractId: String,
    val workerName: String,
    val checkInTime: String,
    val checkOutTime: String = "",
    val checkInLat: Double,
    val checkInLng: Double,
    val checkOutLat: Double = 0.0,
    val checkOutLng: Double = 0.0,
    val status: String = "CHECKED_IN", // "CHECKED_IN", "CHECKED_OUT"
    val hoursWorked: Double = 0.0
)

data class TimesheetEntry(
    val id: String,
    val workerId: String,
    val workerName: String,
    val date: String,
    val regularHours: Double,
    val overtimeHours: Double,
    val taskDescription: String,
    val isApprovedBySupervisor: Boolean = true
)

data class PayrollSummary(
    val id: String,
    val workerId: String,
    val workerName: String,
    val period: String,
    val totalHours: Double,
    val regularPay: Double,
    val overtimePay: Double,
    val grossPay: Double,
    val insuranceDeduction: Double,
    val taxDeduction: Double,
    val netPayout: Double,
    val status: String = "PAID" // "PENDING", "PAID"
)

data class WorkerChatMessage(
    val id: String,
    val senderName: String,
    val isMe: Boolean,
    val messageText: String,
    val timestamp: String
)
