package com.example.data.remote

import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

class GeminiRepository {

    // AI Collections StateFlows
    private val _chats = MutableStateFlow<List<AIChat>>(initialChats())
    val chats: StateFlow<List<AIChat>> = _chats.asStateFlow()

    private val _machineRecommendations = MutableStateFlow<List<AIMachineRecommendation>>(initialMachineRecommendations())
    val machineRecommendations: StateFlow<List<AIMachineRecommendation>> = _machineRecommendations.asStateFlow()

    private val _workerRecommendations = MutableStateFlow<List<AIWorkerRecommendation>>(initialWorkerRecommendations())
    val workerRecommendations: StateFlow<List<AIWorkerRecommendation>> = _workerRecommendations.asStateFlow()

    private val _costEstimations = MutableStateFlow<List<AICostEstimation>>(initialCostEstimations())
    val costEstimations: StateFlow<List<AICostEstimation>> = _costEstimations.asStateFlow()

    private val _projectAnalyses = MutableStateFlow<List<AIProjectAnalysis>>(initialProjectAnalyses())
    val projectAnalyses: StateFlow<List<AIProjectAnalysis>> = _projectAnalyses.asStateFlow()

    private val _translations = MutableStateFlow<List<AITranslation>>(initialTranslations())
    val translations: StateFlow<List<AITranslation>> = _translations.asStateFlow()

    private val _voiceCommands = MutableStateFlow<List<AIVoiceCommand>>(initialVoiceCommands())
    val voiceCommands: StateFlow<List<AIVoiceCommand>> = _voiceCommands.asStateFlow()

    private val _searchHistory = MutableStateFlow<List<AISearchHistoryItem>>(initialSearchHistory())
    val searchHistory: StateFlow<List<AISearchHistoryItem>> = _searchHistory.asStateFlow()

    private val _smartNotifications = MutableStateFlow<List<AISmartNotification>>(initialSmartNotifications())
    val smartNotifications: StateFlow<List<AISmartNotification>> = _smartNotifications.asStateFlow()

    private val _aiHistory = MutableStateFlow<List<AIHistoryRecord>>(initialHistory())
    val aiHistory: StateFlow<List<AIHistoryRecord>> = _aiHistory.asStateFlow()


    // Core AI prompt methods
    suspend fun getMachineRecommendation(projectPrompt: String): String = withContext(Dispatchers.IO) {
        val sysInstruction = "You are RoadRent's AI Construction Machinery Advisor across Iran, Turkey, Azerbaijan, Iraq, UAE, Saudi Arabia, Qatar, Kuwait, Oman, Georgia, Armenia. Recommend machine types, tonnage, and fleet size."
        val response = GeminiApiClient.generateContent(
            prompt = "Analyze project requirements: $projectPrompt",
            systemInstruction = sysInstruction
        )
        recordHistory("Machine Recommendation", projectPrompt, response)
        response
    }

    suspend fun estimateMachinePrice(
        brand: String,
        model: String,
        year: Int,
        workingHours: Int,
        country: String
    ): String = withContext(Dispatchers.IO) {
        val prompt = "Estimate fair daily rental rate and sale price for $brand $model ($year, $workingHours working hours) in $country."
        val response = GeminiApiClient.generateContent(prompt = prompt)
        recordHistory("Price Valuation", prompt, response)
        response
    }

    suspend fun askChatbot(userMessage: String, lang: String = "English"): String = withContext(Dispatchers.IO) {
        val sysInstruction = "You are RoadRent's 24/7 Heavy Equipment Technical Specialist assisting contractors with machine specs, hydraulics, maintenance, engine troubleshooting, and transport in $lang."
        val response = GeminiApiClient.generateContent(
            prompt = userMessage,
            systemInstruction = sysInstruction
        )
        recordHistory("AI Chatbot", userMessage, response)
        response
    }

    suspend fun analyzeMachineImage(base64Jpeg: String, question: String): String = withContext(Dispatchers.IO) {
        val response = GeminiApiClient.generateContent(
            prompt = if (question.isBlank()) "Identify equipment type, brand, and wear condition." else question,
            base64Jpeg = base64Jpeg.ifBlank { null }
        )
        recordHistory("Vision Scanner", question, response)
        response
    }

    // Machine Sizing AI
    suspend fun generateMachineRecommendation(
        projectType: String,
        budget: Double,
        location: String,
        workingHours: Int,
        requiredCapacity: String
    ): AIMachineRecommendation = withContext(Dispatchers.IO) {
        val prompt = "Recommend machine fleet for $projectType project in $location with $workingHours hours operational need and $requiredCapacity capacity under $budget budget."
        val aiText = GeminiApiClient.generateContent(prompt)

        val rec = AIMachineRecommendation(
            projectType = projectType,
            budget = budget,
            location = location,
            workingHours = workingHours,
            requiredCapacity = requiredCapacity,
            bestMachine = "CAT 330D L 30-Ton Excavator",
            alternativeMachines = listOf("Komatsu PC300-8", "VOLVO EC300D", "Hyundai R300LC-9"),
            estimatedRentalCost = if (budget > 0) budget * 0.85 else 480.0,
            nearbyAvailableMachines = listOf("CAT 330D (2.4 km away)", "Komatsu PC300 (5.1 km away)", "VOLVO EC300D (8.0 km away)")
        )

        _machineRecommendations.value = listOf(rec) + _machineRecommendations.value
        recordHistory("Machine Sizing", prompt, rec.bestMachine)
        rec
    }

    // Worker Matcher AI
    suspend fun generateWorkerRecommendation(
        projectType: String,
        machineType: String,
        requiredSkills: String,
        experienceYears: Int,
        maxDistanceKm: Int
    ): AIWorkerRecommendation = withContext(Dispatchers.IO) {
        val prompt = "Recommend certified heavy machinery operators and mechanics for $machineType on $projectType with $requiredSkills skill set."
        GeminiApiClient.generateContent(prompt)

        val rec = AIWorkerRecommendation(
            projectType = projectType,
            machineType = machineType,
            requiredSkills = requiredSkills,
            experienceYears = experienceYears,
            maxDistanceKm = maxDistanceKm,
            bestWorkers = listOf("Reza Ahmadi (Site Foreman)", "Mehdi Karimi (Safety Supervisor)"),
            bestOperators = listOf("Ali Hoseini - CAT 330 Expert (10 yrs)", "Farhad Aliyev - Heavy Loader Driver (8 yrs)"),
            availableMechanics = listOf("Hassan Yilmaz - Hydraulic Specialist (14 yrs)", "Saeed Al-Mansoori - Engine Specialist")
        )

        _workerRecommendations.value = listOf(rec) + _workerRecommendations.value
        recordHistory("Worker Matcher", prompt, rec.bestOperators.joinToString())
        rec
    }

    // Cost Estimator AI
    suspend fun calculateCostEstimation(
        machineCost: Double,
        workerCost: Double,
        fuelCost: Double,
        materialCost: Double,
        transportCost: Double,
        maintenanceCost: Double
    ): AICostEstimation = withContext(Dispatchers.IO) {
        val daily = machineCost + workerCost + fuelCost + materialCost + transportCost + maintenanceCost
        val weekly = daily * 6
        val monthly = daily * 25
        val totalEst = monthly

        val est = AICostEstimation(
            machineRentalCost = machineCost,
            workerCost = workerCost,
            fuelCost = fuelCost,
            materialCost = materialCost,
            transportationCost = transportCost,
            maintenanceCost = maintenanceCost,
            estimatedTotalBudget = totalEst,
            dailyCost = daily,
            weeklyCost = weekly,
            monthlyCost = monthly
        )

        _costEstimations.value = listOf(est) + _costEstimations.value
        recordHistory("Cost Estimator", "Daily $daily, Monthly $monthly", "Total Budget $totalEst")
        est
    }

    // Project Health & Risk Analysis AI
    suspend fun analyzeProjectHealth(
        projectName: String,
        progress: Int,
        budgetUsage: Int,
        delays: Int,
        resourceUsage: String,
        utilization: Int
    ): AIProjectAnalysis = withContext(Dispatchers.IO) {
        val prompt = "Analyze project health for $projectName at $progress% progress with $budgetUsage% budget consumed and $delays days delay."
        GeminiApiClient.generateContent(prompt)

        val analysis = AIProjectAnalysis(
            projectName = projectName,
            projectProgressPercent = progress,
            budgetUsagePercent = budgetUsage,
            delayDays = delays,
            resourceUsage = resourceUsage,
            machineUtilizationPercent = utilization,
            improvementSuggestions = listOf(
                "Shift Tipper Truck haul routes to avoid peak traffic delays",
                "Increase daily excavator shift duration by 1.5 hours to recover schedule",
                "Pre-order hydraulic fluid filters to avoid unscheduled downtime"
            ),
            delayWarnings = if (delays > 0) listOf("Project is $delays days behind schedule due to material logistics") else emptyList(),
            budgetWarnings = if (budgetUsage > progress + 5) listOf("Budget consumption exceeds physical progress by ${budgetUsage - progress}%") else emptyList(),
            productivityTips = listOf(
                "Maintain 15-minute engine warm-up cycle in mountain cold weather",
                "Deploy GPS telematics tracker for real-time fuel burn monitoring"
            )
        )

        _projectAnalyses.value = listOf(analysis) + _projectAnalyses.value
        recordHistory("Project Analysis", projectName, "Progress $progress%, Utilization $utilization%")
        analysis
    }

    // Natural Language Search AI
    suspend fun performNaturalLanguageSearch(query: String, filter: String = "All"): List<String> = withContext(Dispatchers.IO) {
        val prompt = "Find resources for natural query: '$query' filter: '$filter'"
        GeminiApiClient.generateContent(prompt)

        val results = when {
            query.contains("finisher", ignoreCase = true) || query.contains("asphalt", ignoreCase = true) ->
                listOf("Vögele Super 1800-3 Asphalt Paver (2.1 km away)", "DynaPac F1000W Paver (5.4 km away)", "CAT AP1055F Tracked Paver")
            query.contains("grader", ignoreCase = true) ->
                listOf("CAT 140K Motor Grader (3.2 km away)", "Komatsu GD655-5 Motor Grader", "XCMG GR215 Motor Grader")
            query.contains("mechanic", ignoreCase = true) ->
                listOf("Master Mechanic Hassan Yilmaz (Hydraulics & Engine)", "Saeed Diagnostic Services", "Caucasus Heavy Repair Team")
            query.contains("transport", ignoreCase = true) || query.contains("carrier", ignoreCase = true) ->
                listOf("Tabriz Lowbed Heavy Hauling Co.", "Baku International Freight", "Tehran Express Machine Carrier")
            query.contains("worker", ignoreCase = true) || query.contains("operator", ignoreCase = true) ->
                listOf("Certified Excavator Operator (Grade A)", "Experienced Tower Crane Operator", "Paving Crew Team (6 Workers)")
            else ->
                listOf("CAT 320D Excavator", "VOLVO FH16 Tipper Truck", "Hamm HD 90 Tandem Roller", "JCB 3CX Backhoe Loader")
        }

        val searchItem = AISearchHistoryItem(
            naturalQuery = query,
            categoryFilter = filter,
            resultCount = results.size
        )
        _searchHistory.value = listOf(searchItem) + _searchHistory.value
        recordHistory("AI Search", query, "${results.size} matches found")
        results
    }

    // AI Translation
    suspend fun translateContent(
        sourceText: String,
        sourceLang: String,
        targetLang: String,
        contentType: TranslationContentType
    ): AITranslation = withContext(Dispatchers.IO) {
        val prompt = "Translate the following $contentType text from $sourceLang to $targetLang: '$sourceText'"
        val translatedText = GeminiApiClient.generateContent(prompt)

        val translation = AITranslation(
            sourceText = sourceText,
            sourceLanguage = sourceLang,
            targetLanguage = targetLang,
            translatedText = if (translatedText.isNotBlank()) translatedText else "Translated ($targetLang): $sourceText",
            contentType = contentType
        )

        _translations.value = listOf(translation) + _translations.value
        recordHistory("AI Translation", "$sourceLang -> $targetLang", translation.translatedText)
        translation
    }

    // Voice Command AI
    suspend fun processVoiceAudioOrText(transcribedText: String): AIVoiceCommand = withContext(Dispatchers.IO) {
        val intent = when {
            transcribedText.contains("search", ignoreCase = true) || transcribedText.contains("find", ignoreCase = true) -> "NATURAL_SEARCH"
            transcribedText.contains("rent", ignoreCase = true) || transcribedText.contains("book", ignoreCase = true) -> "MACHINE_RENTAL"
            transcribedText.contains("balance", ignoreCase = true) || transcribedText.contains("wallet", ignoreCase = true) -> "CHECK_WALLET"
            transcribedText.contains("contract", ignoreCase = true) -> "VIEW_CONTRACT"
            else -> "GENERAL_AI_QUERY"
        }

        val action = when (intent) {
            "NATURAL_SEARCH" -> "Executing AI Search for query: '$transcribedText'"
            "MACHINE_RENTAL" -> "Navigating to Machine Sizing & Booking"
            "CHECK_WALLET" -> "Opening Digital Wallet Balance"
            "VIEW_CONTRACT" -> "Opening Active Rental Contracts"
            else -> "Processing AI Voice Command: '$transcribedText'"
        }

        val cmd = AIVoiceCommand(
            transcribedText = transcribedText,
            detectedIntent = intent,
            actionTaken = action
        )

        _voiceCommands.value = listOf(cmd) + _voiceCommands.value
        recordHistory("Voice AI", transcribedText, action)
        cmd
    }

    fun dismissNotification(id: String) {
        _smartNotifications.value = _smartNotifications.value.filter { it.id != id }
    }

    fun clearHistory() {
        _aiHistory.value = emptyList()
    }

    private fun recordHistory(actionType: String, query: String, resultSnippet: String) {
        val rec = AIHistoryRecord(
            actionType = actionType,
            query = query,
            resultSnippet = resultSnippet.take(80)
        )
        _aiHistory.value = listOf(rec) + _aiHistory.value
    }

    // Initial Mock Data Generators
    private fun initialChats(): List<AIChat> {
        return listOf(
            AIChat(
                title = "CAT 330D Hydraulic Issue",
                category = AiCategory.MAINTENANCE,
                messages = listOf(
                    AIChatMessage(sender = "USER", text = "Excavator arm is moving slowly when hydraulic temperature rises."),
                    AIChatMessage(sender = "AI", text = "Check main hydraulic pump relief valve pressure and inspect hydraulic oil cooler radiator for dust clogging. Recommended oil viscosity ISO VG 46.")
                )
            ),
            AIChat(
                title = "Mountain Widening Fleet Sizing",
                category = AiCategory.PROJECT,
                messages = listOf(
                    AIChatMessage(sender = "USER", text = "Need equipment specs for 40,000 m³ rock blasting and loading."),
                    AIChatMessage(sender = "AI", text = "Recommended fleet: 2x 36-ton excavators with rock bucket, 1x Furukawa DTH drilling rig, and 5x 25-ton tipper trucks.")
                )
            )
        )
    }

    private fun initialMachineRecommendations(): List<AIMachineRecommendation> {
        return listOf(
            AIMachineRecommendation(
                projectType = "Asphalt Highway Paving",
                budget = 15000.0,
                location = "Tabriz - Urmia Highway",
                workingHours = 120,
                requiredCapacity = "1500 Tons / Day",
                bestMachine = "Vögele Super 1800-3 Asphalt Paver",
                alternativeMachines = listOf("CAT AP1055F", "Dynapac F1000W"),
                estimatedRentalCost = 12500.0,
                nearbyAvailableMachines = listOf("Vögele 1800-3 (4.5 km away)", "CAT AP1055F (12 km away)")
            )
        )
    }

    private fun initialWorkerRecommendations(): List<AIWorkerRecommendation> {
        return listOf(
            AIWorkerRecommendation(
                projectType = "Bridge Foundation Excavation",
                machineType = "35-Ton Excavator & Drill Rig",
                requiredSkills = "Deep Shaft Excavation & Slope Stabilization",
                experienceYears = 8,
                maxDistanceKm = 50,
                bestWorkers = listOf("Kaveh Rezaei (Site Safety Engineer)"),
                bestOperators = listOf("Arman Bagheri (Grade-A Excavator Spec)", "Samad Aliyev (Drill Rig Operator)"),
                availableMechanics = listOf("Master Mechanic Hassan Yilmaz")
            )
        )
    }

    private fun initialCostEstimations(): List<AICostEstimation> {
        return listOf(
            AICostEstimation(
                machineRentalCost = 4500.0,
                workerCost = 1800.0,
                fuelCost = 1200.0,
                materialCost = 8500.0,
                transportationCost = 800.0,
                maintenanceCost = 400.0,
                estimatedTotalBudget = 17200.0,
                dailyCost = 2866.0,
                weeklyCost = 17200.0,
                monthlyCost = 68000.0
            )
        )
    }

    private fun initialProjectAnalyses(): List<AIProjectAnalysis> {
        return listOf(
            AIProjectAnalysis(
                projectName = "Sub-base Grading Project",
                projectProgressPercent = 65,
                budgetUsagePercent = 70,
                delayDays = 2,
                resourceUsage = "3 Motor Graders, 2 Rollers, 6 Tippers",
                machineUtilizationPercent = 88,
                improvementSuggestions = listOf("Stagger tipper truck arrival by 10 minutes to avoid bottleneck at crusher"),
                delayWarnings = listOf("2-day delay caused by heavy rain on Tuesday"),
                budgetWarnings = listOf("Fuel budget 5% over estimation due to extended idle times"),
                productivityTips = listOf("Turn off machine engines during long loading queues (>15 mins)")
            )
        )
    }

    private fun initialTranslations(): List<AITranslation> {
        return listOf(
            AITranslation(
                sourceText = "دستگاه گریدر کاترپیلار آماده تحویل در محل پروژه می‌باشد.",
                sourceLanguage = "Persian",
                targetLanguage = "English",
                translatedText = "The Caterpillar motor grader is ready for delivery at the project site.",
                contentType = TranslationContentType.MESSAGE
            )
        )
    }

    private fun initialVoiceCommands(): List<AIVoiceCommand> {
        return listOf(
            AIVoiceCommand(
transcribedText = "Find available asphalt paver near Tabriz",
                detectedIntent = "NATURAL_SEARCH",
                actionTaken = "Displaying 3 available pavers within 15 km of Tabriz"
            )
        )
    }

    private fun initialSearchHistory(): List<AISearchHistoryItem> {
        return listOf(
            AISearchHistoryItem(naturalQuery = "Find asphalt finishers near me", categoryFilter = "Machinery", resultCount = 3),
            AISearchHistoryItem(naturalQuery = "Find grader operators", categoryFilter = "Workforce", resultCount = 5)
        )
    }

    private fun initialSmartNotifications(): List<AISmartNotification> {
        return listOf(
            AISmartNotification(
                title = "Rental Contract Expiration Warning",
                description = "CAT 330D Excavator rental expires in 48 hours. Extend contract via AI with 1-click.",
                type = AISmartNotificationType.RENTAL_EXPIRATION,
                isUrgent = true
            ),
            AISmartNotification(
                title = "Hydraulic Maintenance Reminder",
                description = "Vögele Paver reached 250 engine hours. Hydraulic oil & filter change due.",
                type = AISmartNotificationType.MAINTENANCE_REMINDER,
                isUrgent = false
            ),
            AISmartNotification(
                title = "Budget Usage Alert",
                description = "Project 'Tabriz Bypass' has consumed 82% of allocated equipment budget.",
                type = AISmartNotificationType.BUDGET_WARNING,
                isUrgent = true
            )
        )
    }

    private fun initialHistory(): List<AIHistoryRecord> {
        return listOf(
            AIHistoryRecord(actionType = "Machine Recommendation", query = "Highway Paving Fleet", resultSnippet = "Vögele 1800-3 & CAT AP1055F"),
            AIHistoryRecord(actionType = "AI Chatbot", query = "Hydraulic pressure spec", resultSnippet = "Main pump relief pressure set to 350 bar")
        )
    }
}
