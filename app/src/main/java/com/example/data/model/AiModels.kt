package com.example.data.model

import java.util.UUID

enum class AiCategory(val label: String) {
    GENERAL("General Q&A"),
    RENTAL("Rental Guidance"),
    TECHNICAL("Technical & Specs"),
    PROJECT("Project Assistance"),
    FINANCIAL("Financial & Cost"),
    MAINTENANCE("Maintenance & Repair")
}

data class AIChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String, // "USER" or "AI"
    val text: String,
    val timestamp: String = "Just now",
    val language: String = "English",
    val isVoice: Boolean = false
)

data class AIChat(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "user_101",
    val title: String,
    val category: AiCategory = AiCategory.GENERAL,
    val lastUpdated: String = "Just now",
    val messages: List<AIChatMessage> = emptyList()
)

data class AIHistoryRecord(
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "user_101",
    val actionType: String,
    val query: String,
    val resultSnippet: String,
    val timestamp: String = "Just now"
)

data class AIMachineRecommendation(
    val id: String = UUID.randomUUID().toString(),
    val projectType: String,
    val budget: Double,
    val location: String,
    val workingHours: Int,
    val requiredCapacity: String,
    val bestMachine: String,
    val alternativeMachines: List<String>,
    val estimatedRentalCost: Double,
    val nearbyAvailableMachines: List<String>,
    val timestamp: String = "Just now"
)

data class AIWorkerRecommendation(
    val id: String = UUID.randomUUID().toString(),
    val projectType: String,
    val machineType: String,
    val requiredSkills: String,
    val experienceYears: Int,
    val maxDistanceKm: Int,
    val bestWorkers: List<String>,
    val bestOperators: List<String>,
    val availableMechanics: List<String>,
    val timestamp: String = "Just now"
)

data class AICostEstimation(
    val id: String = UUID.randomUUID().toString(),
    val machineRentalCost: Double,
    val workerCost: Double,
    val fuelCost: Double,
    val materialCost: Double,
    val transportationCost: Double,
    val maintenanceCost: Double,
    val estimatedTotalBudget: Double,
    val dailyCost: Double,
    val weeklyCost: Double,
    val monthlyCost: Double,
    val timestamp: String = "Just now"
)

data class AIProjectAnalysis(
    val id: String = UUID.randomUUID().toString(),
    val projectName: String,
    val projectProgressPercent: Int,
    val budgetUsagePercent: Int,
    val delayDays: Int,
    val resourceUsage: String,
    val machineUtilizationPercent: Int,
    val improvementSuggestions: List<String>,
    val delayWarnings: List<String>,
    val budgetWarnings: List<String>,
    val productivityTips: List<String>,
    val timestamp: String = "Just now"
)

enum class TranslationContentType {
    MESSAGE, PROJECT_NOTE, CONTRACT, CHAT
}

data class AITranslation(
    val id: String = UUID.randomUUID().toString(),
    val sourceText: String,
    val sourceLanguage: String,
    val targetLanguage: String,
    val translatedText: String,
    val contentType: TranslationContentType = TranslationContentType.MESSAGE,
    val timestamp: String = "Just now"
)

data class AIVoiceCommand(
    val id: String = UUID.randomUUID().toString(),
    val transcribedText: String,
    val detectedIntent: String,
    val actionTaken: String,
    val timestamp: String = "Just now"
)

data class AISearchHistoryItem(
    val id: String = UUID.randomUUID().toString(),
    val naturalQuery: String,
    val categoryFilter: String,
    val resultCount: Int,
    val timestamp: String = "Just now"
)

enum class AISmartNotificationType {
    RENTAL_EXPIRATION,
    MAINTENANCE_REMINDER,
    BUDGET_WARNING,
    PROJECT_DELAY_WARNING,
    LOW_WALLET_BALANCE,
    PAYMENT_REMINDER
}

data class AISmartNotification(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val type: AISmartNotificationType,
    val isUrgent: Boolean = false,
    val timestamp: String = "Just now",
    val isRead: Boolean = false
)
