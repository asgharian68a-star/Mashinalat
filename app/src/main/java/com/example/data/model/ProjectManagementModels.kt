package com.example.data.model

enum class ProjectType(val displayName: String) {
    ROAD_CONSTRUCTION("Road Construction"),
    ASPHALT_PAVING("Asphalt Paving"),
    EARTHWORK("Earthwork & Excavation"),
    BRIDGE_CONSTRUCTION("Bridge & Culvert Construction"),
    HIGHWAY_CONSTRUCTION("Highway & Freeway Construction"),
    URBAN_ROAD("Urban Road & Street Upgrade"),
    INDUSTRIAL_SITE("Industrial & Mining Site Infrastructure")
}

enum class ProjectStatus(val displayName: String) {
    PLANNING("Planning & Design"),
    ACTIVE("Active / In Progress"),
    ON_HOLD("On Hold / Delayed"),
    COMPLETED("Completed"),
    INSPECTION("Under Final Inspection")
}

enum class ProjectWorkerRole(val displayName: String) {
    GENERAL_WORKER("General Construction Worker"),
    ASPHALT_WORKER("Asphalt & Paving Specialist"),
    FINISHER_OPERATOR("Asphalt Finisher Operator"),
    STEEL_ROLLER_OPERATOR("Steel Drum Roller Operator"),
    PNEUMATIC_ROLLER_OPERATOR("Pneumatic Tire Roller Operator"),
    GRADER_OPERATOR("Motor Grader Operator"),
    EXCAVATOR_OPERATOR("Hydraulic Excavator Operator"),
    TRUCK_DRIVER("Heavy Dump Truck Driver"),
    PROJECT_SUPERVISOR("Site Project Supervisor"),
    SITE_ENGINEER("Civil & Road Site Engineer")
}

enum class ProjectMaterialType(val displayName: String, val unit: String) {
    ASPHALT("Hot Mix Asphalt (HMA)", "Tons"),
    BITUMEN("Bitumen Emulsion / Tack Coat", "Liters"),
    GRAVEL("Crushed Aggregate Gravel", "Cubic Meters"),
    SAND("River Sand & Fine Aggregate", "Cubic Meters"),
    CEMENT("Portland Cement", "Bags / Tons"),
    BASE_MATERIAL("Sub-Base Stabilization Mix", "Cubic Meters"),
    FUEL("Diesel Fuel", "Liters")
}

data class ConstructionProject(
    val id: String,
    val name: String,
    val client: String,
    val contractor: String,
    val location: String,
    val lat: Double = 35.7100,
    val lng: Double = 51.4100,
    val type: ProjectType,
    val startDate: String,
    val endDate: String,
    val status: ProjectStatus = ProjectStatus.ACTIVE,
    val progressPercent: Float = 42.0f,
    val totalBudget: Double = 1250000.0,
    val spentBudget: Double = 485000.0,
    val activeMachinesCount: Int = 12,
    val activeWorkersCount: Int = 28
)

data class ProjectDailyReport(
    val id: String,
    val projectId: String,
    val date: String,
    val workDescription: String,
    val completedTasks: String,
    val progressPercentageDelta: Float,
    val workingHours: Float,
    val weatherCondition: String = "Sunny 32°C",
    val projectProblems: String = "None",
    val delayReport: String = "No delay",
    val supervisorNotes: String = "Compaction tests passed 98% Proctor standard.",
    val imageCount: Int = 4,
    val videoCount: Int = 1
)

data class ProjectMachineAssignment(
    val id: String,
    val projectId: String,
    val machineName: String, // e.g., "Vögele Super 1800-3 Asphalt Finisher"
    val machineType: String,
    val operatorName: String,
    val totalWorkingHours: Float,
    val fuelConsumedLiters: Float,
    val dailyRentalRate: Double,
    val totalCost: Double,
    val maintenanceStatus: String = "OPERATIONAL" // "OPERATIONAL", "NEEDS_SERVICE", "IN_REPAIR"
)

data class ProjectWorkerAssignment(
    val id: String,
    val projectId: String,
    val workerName: String,
    val role: ProjectWorkerRole,
    val attendanceDays: Int,
    val dailySalary: Double,
    val totalSalaryEarned: Double,
    val performanceRating: Float = 4.8f
)

data class ProjectMaterialStock(
    val id: String,
    val projectId: String,
    val materialType: ProjectMaterialType,
    val totalReceived: Float,
    val dailyConsumed: Float,
    val remainingStock: Float,
    val supplierName: String,
    val unitCost: Double,
    val totalCost: Double
)

data class ProjectTaskSchedule(
    val id: String,
    val projectId: String,
    val taskName: String,
    val assignedTo: String,
    val startDate: String,
    val endDate: String,
    val status: String = "IN_PROGRESS", // "NOT_STARTED", "IN_PROGRESS", "COMPLETED", "DELAYED"
    val progress: Float = 50.0f
)

data class ProjectDocument(
    val id: String,
    val projectId: String,
    val title: String,
    val category: String, // "CONTRACT", "TECHNICAL_DRAWING", "PERMIT", "INVOICE", "REPORT"
    val uploadDate: String,
    val fileSizeMb: Double = 3.5
)

data class AiProjectInsight(
    val progressHealth: String, // "ON_SCHEDULE", "SLIGHT_DELAY", "BEHIND_SCHEDULE"
    val predictedCompletionDate: String,
    val costOptimizationTips: List<String>,
    val resourceRecommendations: List<String>,
    val detectedRisks: List<String>,
    val budgetEfficiencyPercent: Float = 94.2f
)
