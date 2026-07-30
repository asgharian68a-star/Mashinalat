package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.data.remote.GeminiRepository
import com.example.ui.components.AiLanguageHelper
import com.example.ui.components.AppLanguage
import com.example.ui.theme.IndustrialOrange
import com.example.ui.theme.SafetyGreen
import kotlinx.coroutines.launch

enum class Module14AiTab(val labelKey: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    CHATBOT("tab_chatbot", Icons.Default.SmartToy),
    MACHINES("tab_machines", Icons.Default.Engineering),
    WORKERS("tab_workers", Icons.Default.Groups),
    COST_ESTIMATE("tab_cost", Icons.Default.Calculate),
    PROJECT_HEALTH("tab_project", Icons.Default.Analytics),
    NATURAL_SEARCH("tab_search", Icons.Default.SavedSearch),
    TRANSLATE("tab_translate", Icons.Default.Translate),
    VOICE_AI("tab_voice", Icons.Default.Mic),
    SMART_ALERTS("tab_notifications", Icons.Default.NotificationsActive),
    SECURITY_LOGS("AI Security & Logs", Icons.Default.Security)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    country: Country,
    geminiRepository: GeminiRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Multi language setup based on country
    var selectedLanguage by remember(country) {
        mutableStateOf(
            when (country.code.lowercase()) {
                "fa", "ir" -> AppLanguage.PERSIAN
                "az" -> AppLanguage.AZERBAIJAN
                "tr" -> AppLanguage.TURKISH
                "ar" -> AppLanguage.ARABIC
                else -> AppLanguage.ENGLISH
            }
        )
    }

    var activeTab by remember { mutableStateOf(Module14AiTab.CHATBOT) }
    var isLoading by remember { mutableStateOf(false) }

    // State collections from GeminiRepository
    val chats by geminiRepository.chats.collectAsState()
    val machineRecs by geminiRepository.machineRecommendations.collectAsState()
    val workerRecs by geminiRepository.workerRecommendations.collectAsState()
    val costEstimations by geminiRepository.costEstimations.collectAsState()
    val projectAnalyses by geminiRepository.projectAnalyses.collectAsState()
    val translations by geminiRepository.translations.collectAsState()
    val voiceCommands by geminiRepository.voiceCommands.collectAsState()
    val searchHistory by geminiRepository.searchHistory.collectAsState()
    val smartNotifications by geminiRepository.smartNotifications.collectAsState()
    val aiHistory by geminiRepository.aiHistory.collectAsState()

    // Active Chat State
    var selectedChatCategory by remember { mutableStateOf(AiCategory.GENERAL) }
    var chatMessageInput by remember { mutableStateOf("") }
    var activeChatMessages by remember {
        mutableStateOf(
            listOf(
                AIChatMessage(sender = "AI", text = "RoadRent AI Assistant online. Ask about machine specifications, rental terms, hydraulic diagnostics, or site safety.")
            )
        )
    }

    // Machine Sizing State
    var projTypeInput by remember { mutableStateOf("High Mountain Road Widening & Rock Excavation") }
    var projBudgetInput by remember { mutableStateOf("25000") }
    var projLocInput by remember { mutableStateOf("Tabriz - Urmia Pass") }
    var projHoursInput by remember { mutableStateOf("120") }
    var projCapInput by remember { mutableStateOf("45,000 m³ Hard Rock") }

    // Worker Matcher State
    var wProjTypeInput by remember { mutableStateOf("Deep Foundation Bridge Construction") }
    var wMachineTypeInput by remember { mutableStateOf("30-Ton Crawler Excavator") }
    var wSkillsInput by remember { mutableStateOf("Hydraulic Rock Breaker & Heavy Slope Stabilization") }
    var wExpInput by remember { mutableStateOf("7") }
    var wDistInput by remember { mutableStateOf("45") }

    // Cost Estimator State
    var estMachineInput by remember { mutableStateOf("450") }
    var estWorkerInput by remember { mutableStateOf("180") }
    var estFuelInput by remember { mutableStateOf("120") }
    var estMaterialInput by remember { mutableStateOf("600") }
    var estTransportInput by remember { mutableStateOf("150") }
    var estMaintenanceInput by remember { mutableStateOf("80") }

    // Project Health State
    var pNameInput by remember { mutableStateOf("Highway Bypass Subgrade Project") }
    var pProgressInput by remember { mutableStateOf(68f) }
    var pBudgetUsageInput by remember { mutableStateOf(74f) }
    var pDelayInput by remember { mutableStateOf("3") }
    var pUtilizationInput by remember { mutableStateOf(85f) }

    // Natural Search State
    var searchQueryInput by remember { mutableStateOf("Find asphalt finishers near me") }
    var searchFilterSelected by remember { mutableStateOf("Machinery") }
    var searchResultsList by remember { mutableStateOf<List<String>>(emptyList()) }

    // Translation State
    var transSourceTextInput by remember { mutableStateOf("دستگاه گریدر کاترپیلار پس از سرویس دوره‌ای، آماده اعزام به پروژه می‌باشد.") }
    var transSourceLangSelected by remember { mutableStateOf("Persian") }
    var transTargetLangSelected by remember { mutableStateOf("English") }
    var transContentTypeSelected by remember { mutableStateOf(TranslationContentType.CONTRACT) }

    // Voice AI State
    var voiceSpokenTextInput by remember { mutableStateOf("Find available grader operators near Baku") }
    var isListeningVoice by remember { mutableStateOf(false) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = IndustrialOrange,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = AiLanguageHelper.getTranslation("ai_title", selectedLanguage),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = AiLanguageHelper.getTranslation("ai_subtitle", selectedLanguage),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }

                        // Language Switcher Dropdown Chip
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            AppLanguage.values().forEach { lang ->
                                FilterChip(
                                    selected = selectedLanguage == lang,
                                    onClick = { selectedLanguage = lang },
                                    label = { Text(lang.name, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.height(28.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Module 14 Navigation Bar
                    ScrollableTabRow(
                        selectedTabIndex = activeTab.ordinal,
                        edgePadding = 0.dp,
                        divider = {}
                    ) {
                        Module14AiTab.values().forEach { tab ->
                            Tab(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (tab.labelKey.startsWith("tab_")) AiLanguageHelper.getTranslation(tab.labelKey, selectedLanguage) else tab.labelKey,
                                            fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("ai_assistant_screen")
        ) {
            when (activeTab) {
                Module14AiTab.CHATBOT -> ChatbotView(
                    language = selectedLanguage,
                    messages = activeChatMessages,
                    category = selectedChatCategory,
                    onSelectCategory = { selectedChatCategory = it },
                    inputMessage = chatMessageInput,
                    onInputChange = { chatMessageInput = it },
                    isLoading = isLoading,
                    onSendMessage = {
                        val msg = chatMessageInput.trim()
                        if (msg.isNotEmpty()) {
                            val userMsg = AIChatMessage(sender = "USER", text = msg)
                            activeChatMessages = activeChatMessages + userMsg
                            chatMessageInput = ""
                            isLoading = true

                            scope.launch {
                                val replyText = geminiRepository.askChatbot(msg, selectedLanguage.name)
                                val aiMsg = AIChatMessage(sender = "AI", text = replyText)
                                activeChatMessages = activeChatMessages + aiMsg
                                isLoading = false
                            }
                        }
                    },
                    onTriggerVoiceTTS = { txt ->
                        Toast.makeText(context, "TTS Audio Playback: $txt", Toast.LENGTH_SHORT).show()
                    }
                )

                Module14AiTab.MACHINES -> MachineSizingView(
                    country = country,
                    projectType = projTypeInput,
                    onProjectTypeChange = { projTypeInput = it },
                    budget = projBudgetInput,
                    onBudgetChange = { projBudgetInput = it },
                    location = projLocInput,
                    onLocationChange = { projLocInput = it },
                    workingHours = projHoursInput,
                    onWorkingHoursChange = { projHoursInput = it },
                    capacity = projCapInput,
                    onCapacityChange = { projCapInput = it },
                    recommendations = machineRecs,
                    isLoading = isLoading,
                    onGenerate = {
                        val bg = projBudgetInput.toDoubleOrNull() ?: 0.0
                        val hrs = projHoursInput.toIntOrNull() ?: 100
                        isLoading = true
                        scope.launch {
                            geminiRepository.generateMachineRecommendation(projTypeInput, bg, projLocInput, hrs, projCapInput)
                            isLoading = false
                            snackbarHostState.showSnackbar("AI Fleet Sizing recommendation generated!")
                        }
                    }
                )

                Module14AiTab.WORKERS -> WorkerMatcherView(
                    projectType = wProjTypeInput,
                    onProjectTypeChange = { wProjTypeInput = it },
                    machineType = wMachineTypeInput,
                    onMachineTypeChange = { wMachineTypeInput = it },
                    requiredSkills = wSkillsInput,
                    onSkillsChange = { wSkillsInput = it },
                    experience = wExpInput,
                    onExperienceChange = { wExpInput = it },
                    distance = wDistInput,
                    onDistanceChange = { wDistInput = it },
                    recommendations = workerRecs,
                    isLoading = isLoading,
                    onGenerate = {
                        val exp = wExpInput.toIntOrNull() ?: 5
                        val dist = wDistInput.toIntOrNull() ?: 30
                        isLoading = true
                        scope.launch {
                            geminiRepository.generateWorkerRecommendation(wProjTypeInput, wMachineTypeInput, wSkillsInput, exp, dist)
                            isLoading = false
                            snackbarHostState.showSnackbar("AI Worker & Operator recommendations matched!")
                        }
                    }
                )

                Module14AiTab.COST_ESTIMATE -> CostEstimatorView(
                    country = country,
                    machineCost = estMachineInput,
                    onMachineCostChange = { estMachineInput = it },
                    workerCost = estWorkerInput,
                    onWorkerCostChange = { estWorkerInput = it },
                    fuelCost = estFuelInput,
                    onFuelCostChange = { estFuelInput = it },
                    materialCost = estMaterialInput,
                    onMaterialCostChange = { estMaterialInput = it },
                    transportCost = estTransportInput,
                    onTransportCostChange = { estTransportInput = it },
                    maintenanceCost = estMaintenanceInput,
                    onMaintenanceCostChange = { estMaintenanceInput = it },
                    costEstimations = costEstimations,
                    onCalculate = {
                        val mC = estMachineInput.toDoubleOrNull() ?: 0.0
                        val wC = estWorkerInput.toDoubleOrNull() ?: 0.0
                        val fC = estFuelInput.toDoubleOrNull() ?: 0.0
                        val matC = estMaterialInput.toDoubleOrNull() ?: 0.0
                        val tC = estTransportInput.toDoubleOrNull() ?: 0.0
                        val maintC = estMaintenanceInput.toDoubleOrNull() ?: 0.0
                        scope.launch {
                            geminiRepository.calculateCostEstimation(mC, wC, fC, matC, tC, maintC)
                            snackbarHostState.showSnackbar("AI Budget Breakdown computed successfully!")
                        }
                    }
                )

                Module14AiTab.PROJECT_HEALTH -> ProjectHealthView(
                    projectName = pNameInput,
                    onProjectNameChange = { pNameInput = it },
                    progress = pProgressInput,
                    onProgressChange = { pProgressInput = it },
                    budgetUsage = pBudgetUsageInput,
                    onBudgetUsageChange = { pBudgetUsageInput = it },
                    delays = pDelayInput,
                    onDelaysChange = { pDelayInput = it },
                    utilization = pUtilizationInput,
                    onUtilizationChange = { pUtilizationInput = it },
                    projectAnalyses = projectAnalyses,
                    onAnalyze = {
                        val del = pDelayInput.toIntOrNull() ?: 0
                        scope.launch {
                            geminiRepository.analyzeProjectHealth(
                                pNameInput,
                                pProgressInput.toInt(),
                                pBudgetUsageInput.toInt(),
                                del,
                                "Active Fleet & Crew",
                                pUtilizationInput.toInt()
                            )
                            snackbarHostState.showSnackbar("AI Project Health & Delay Analysis complete!")
                        }
                    }
                )

                Module14AiTab.NATURAL_SEARCH -> NaturalSearchView(
                    searchQuery = searchQueryInput,
                    onSearchQueryChange = { searchQueryInput = it },
                    selectedFilter = searchFilterSelected,
                    onFilterChange = { searchFilterSelected = it },
                    results = searchResultsList,
                    history = searchHistory,
                    onExecuteSearch = {
                        if (searchQueryInput.isNotEmpty()) {
                            isLoading = true
                            scope.launch {
                                searchResultsList = geminiRepository.performNaturalLanguageSearch(searchQueryInput, searchFilterSelected)
                                isLoading = false
                            }
                        }
                    }
                )

                Module14AiTab.TRANSLATE -> TranslationView(
                    sourceText = transSourceTextInput,
                    onSourceTextChange = { transSourceTextInput = it },
                    sourceLang = transSourceLangSelected,
                    onSourceLangChange = { transSourceLangSelected = it },
                    targetLang = transTargetLangSelected,
                    onTargetLangChange = { transTargetLangSelected = it },
                    contentType = transContentTypeSelected,
                    onContentTypeChange = { transContentTypeSelected = it },
                    translations = translations,
                    onTranslate = {
                        if (transSourceTextInput.isNotEmpty()) {
                            scope.launch {
                                geminiRepository.translateContent(
                                    transSourceTextInput,
                                    transSourceLangSelected,
                                    transTargetLangSelected,
                                    transContentTypeSelected
                                )
                                snackbarHostState.showSnackbar("AI Translation updated!")
                            }
                        }
                    }
                )

                Module14AiTab.VOICE_AI -> VoiceAiView(
                    spokenText = voiceSpokenTextInput,
                    onSpokenTextChange = { voiceSpokenTextInput = it },
                    isListening = isListeningVoice,
                    onToggleListen = {
                        isListeningVoice = !isListeningVoice
                        if (isListeningVoice) {
                            Toast.makeText(context, "Speech-to-Text active. Speak command...", Toast.LENGTH_SHORT).show()
                        }
                    },
                    voiceCommands = voiceCommands,
                    onExecuteVoiceCommand = {
                        if (voiceSpokenTextInput.isNotEmpty()) {
                            scope.launch {
                                geminiRepository.processVoiceAudioOrText(voiceSpokenTextInput)
                                snackbarHostState.showSnackbar("Voice AI command executed!")
                            }
                        }
                    }
                )

                Module14AiTab.SMART_ALERTS -> SmartAlertsView(
                    notifications = smartNotifications,
                    onDismiss = { id -> geminiRepository.dismissNotification(id) }
                )

                Module14AiTab.SECURITY_LOGS -> SecurityLogsView(
                    aiHistory = aiHistory,
                    onClearLogs = { geminiRepository.clearHistory() }
                )
            }
        }
    }
}

// ==========================================
// VIEW 1: AI CHATBOT & SPECS ASSISTANT
// ==========================================
@Composable
fun ChatbotView(
    language: AppLanguage,
    messages: List<AIChatMessage>,
    category: AiCategory,
    onSelectCategory: (AiCategory) -> Unit,
    inputMessage: String,
    onInputChange: (String) -> Unit,
    isLoading: Boolean,
    onSendMessage: () -> Unit,
    onTriggerVoiceTTS: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Quick Category Selector
        Text("Select Guidance Focus:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AiCategory.values().forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat.label, fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Message Log
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.sender == "USER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 2.dp,
                            bottomEnd = if (isUser) 2.dp else 16.dp
                        ),
                        shadowElevation = 1.dp,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isUser) "You" else "RoadRent AI (${category.name})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else IndustrialOrange
                                )
                                if (!isUser) {
                                    IconButton(
                                        onClick = { onTriggerVoiceTTS(msg.text) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = "Listen TTS", tint = IndustrialOrange, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = msg.text, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = IndustrialOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Gemini AI analyzing request...", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input Field Bar
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = inputMessage,
                onValueChange = onInputChange,
                placeholder = { Text(AiLanguageHelper.getTranslation("ask_placeholder", language), fontSize = 12.sp) },
                modifier = Modifier.weight(1f).testTag("chat_input"),
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            FloatingActionButton(
                onClick = onSendMessage,
                containerColor = IndustrialOrange,
                contentColor = Color.White,
                modifier = Modifier.size(48.dp).testTag("send_chat_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send")
            }
        }
    }
}

// ==========================================
// VIEW 2: AI MACHINE RECOMMENDER (SIZING)
// ==========================================
@Composable
fun MachineSizingView(
    country: Country,
    projectType: String,
    onProjectTypeChange: (String) -> Unit,
    budget: String,
    onBudgetChange: (String) -> Unit,
    location: String,
    onLocationChange: (String) -> Unit,
    workingHours: String,
    onWorkingHoursChange: (String) -> Unit,
    capacity: String,
    onCapacityChange: (String) -> Unit,
    recommendations: List<AIMachineRecommendation>,
    isLoading: Boolean,
    onGenerate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AI Machine Fleet Sizing Parameters", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = projectType,
                        onValueChange = onProjectTypeChange,
                        label = { Text("Project Type (e.g., Mountain Widening)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = budget,
                            onValueChange = onBudgetChange,
                            label = { Text("Max Budget (${country.currencySymbol})") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = workingHours,
                            onValueChange = onWorkingHoursChange,
                            label = { Text("Est. Working Hours") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = location,
                            onValueChange = onLocationChange,
                            label = { Text("Location / Pass") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = capacity,
                            onValueChange = onCapacityChange,
                            label = { Text("Capacity Needs") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = onGenerate,
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        modifier = Modifier.fillMaxWidth().testTag("recommend_machine_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Analyze & Recommend Fleet")
                        }
                    }
                }
            }
        }

        item {
            Text("AI Recommended Fleet Plans", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(recommendations) { rec ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, SafetyGreen)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = SafetyGreen)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(rec.bestMachine, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Text("Est. Rental Cost: ${rec.estimatedRentalCost} ${country.currencySymbol}", fontWeight = FontWeight.Bold, color = IndustrialOrange)
                    Text("Alternatives: ${rec.alternativeMachines.joinToString(", ")}", fontSize = 12.sp)
                    Text("Nearby Available Fleet: ${rec.nearbyAvailableMachines.joinToString(" • ")}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ==========================================
// VIEW 3: AI WORKER & OPERATOR MATCHER
// ==========================================
@Composable
fun WorkerMatcherView(
    projectType: String,
    onProjectTypeChange: (String) -> Unit,
    machineType: String,
    onMachineTypeChange: (String) -> Unit,
    requiredSkills: String,
    onSkillsChange: (String) -> Unit,
    experience: String,
    onExperienceChange: (String) -> Unit,
    distance: String,
    onDistanceChange: (String) -> Unit,
    recommendations: List<AIWorkerRecommendation>,
    isLoading: Boolean,
    onGenerate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AI Certified Workforce Matcher", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = projectType,
                        onValueChange = onProjectTypeChange,
                        label = { Text("Project Type") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = machineType,
                        onValueChange = onMachineTypeChange,
                        label = { Text("Machine Type to Operate") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = requiredSkills,
                        onValueChange = onSkillsChange,
                        label = { Text("Required Special Skills") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = experience,
                            onValueChange = onExperienceChange,
                            label = { Text("Min Exp (Years)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = distance,
                            onValueChange = onDistanceChange,
                            label = { Text("Max Distance (Km)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = onGenerate,
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        modifier = Modifier.fillMaxWidth().testTag("recommend_worker_button")
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Find Best Operators & Mechanics")
                    }
                }
            }
        }

        items(recommendations) { rec ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI Matched Crew for ${rec.machineType}", fontWeight = FontWeight.Bold, color = IndustrialOrange)
                    Text("Top Certified Operators:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    rec.bestOperators.forEach { op ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(14.dp), tint = SafetyGreen)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(op, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Available Mechanics:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    rec.availableMechanics.forEach { mech ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Handyman, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(mech, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// VIEW 4: AI COST ESTIMATOR & BUDGETING
// ==========================================
@Composable
fun CostEstimatorView(
    country: Country,
    machineCost: String,
    onMachineCostChange: (String) -> Unit,
    workerCost: String,
    onWorkerCostChange: (String) -> Unit,
    fuelCost: String,
    onFuelCostChange: (String) -> Unit,
    materialCost: String,
    onMaterialCostChange: (String) -> Unit,
    transportCost: String,
    onTransportCostChange: (String) -> Unit,
    maintenanceCost: String,
    onMaintenanceCostChange: (String) -> Unit,
    costEstimations: List<AICostEstimation>,
    onCalculate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AI Project Cost Breakdown Calculator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = machineCost, onValueChange = onMachineCostChange, label = { Text("Machine Daily") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = workerCost, onValueChange = onWorkerCostChange, label = { Text("Worker Daily") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = fuelCost, onValueChange = onFuelCostChange, label = { Text("Fuel Daily") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = materialCost, onValueChange = onMaterialCostChange, label = { Text("Materials Daily") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = transportCost, onValueChange = onTransportCostChange, label = { Text("Transport Daily") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = maintenanceCost, onValueChange = onMaintenanceCostChange, label = { Text("Maint. Daily") }, modifier = Modifier.weight(1f))
                    }

                    Button(
                        onClick = onCalculate,
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        modifier = Modifier.fillMaxWidth().testTag("estimate_cost_button")
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Total AI Cost Breakdown")
                    }
                }
            }
        }

        items(costEstimations) { est ->
            Card(modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, IndustrialOrange)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI Computed Budget Forecast", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                    Divider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Daily Operational Cost:")
                        Text("${est.dailyCost} ${country.currencySymbol}", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Weekly Operational Cost (6-Day):")
                        Text("${est.weeklyCost} ${country.currencySymbol}", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Monthly Operational Budget:")
                        Text("${est.monthlyCost} ${country.currencySymbol}", fontWeight = FontWeight.Bold, color = SafetyGreen)
                    }
                    Divider()
                    Text("Estimated Total Budget Reserve: ${est.estimatedTotalBudget} ${country.currencySymbol}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

// ==========================================
// VIEW 5: AI PROJECT HEALTH & DELAY WARNINGS
// ==========================================
@Composable
fun ProjectHealthView(
    projectName: String,
    onProjectNameChange: (String) -> Unit,
    progress: Float,
    onProgressChange: (Float) -> Unit,
    budgetUsage: Float,
    onBudgetUsageChange: (Float) -> Unit,
    delays: String,
    onDelaysChange: (String) -> Unit,
    utilization: Float,
    onUtilizationChange: (Float) -> Unit,
    projectAnalyses: List<AIProjectAnalysis>,
    onAnalyze: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AI Real-Time Project Risk Monitor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = projectName, onValueChange = onProjectNameChange, label = { Text("Project Title") }, modifier = Modifier.fillMaxWidth())

                    Text("Physical Progress: ${progress.toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(value = progress, onValueChange = onProgressChange, valueRange = 0f..100f)

                    Text("Budget Consumed: ${budgetUsage.toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(value = budgetUsage, onValueChange = onBudgetUsageChange, valueRange = 0f..100f)

                    Text("Machine Utilization: ${utilization.toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(value = utilization, onValueChange = onUtilizationChange, valueRange = 0f..100f)

                    OutlinedTextField(value = delays, onValueChange = onDelaysChange, label = { Text("Schedule Delays (Days)") }, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = onAnalyze,
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        modifier = Modifier.fillMaxWidth().testTag("analyze_project_button")
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Execute AI Health Audit")
                    }
                }
            }
        }

        items(projectAnalyses) { analysis ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI Audit: ${analysis.projectName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    if (analysis.delayWarnings.isNotEmpty()) {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(analysis.delayWarnings.first(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text("Productivity Tips & Suggestions:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    analysis.improvementSuggestions.forEach { sug ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(sug, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// VIEW 6: NATURAL LANGUAGE AI SEARCH
// ==========================================
@Composable
fun NaturalSearchView(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    results: List<String>,
    history: List<AISearchHistoryItem>,
    onExecuteSearch: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("AI Natural Language Resource Search", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("e.g., Find asphalt finishers near me", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("ai_search_input"),
                    trailingIcon = {
                        IconButton(onClick = onExecuteSearch) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = IndustrialOrange)
                        }
                    }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Machinery", "Workforce", "Carriers").forEach { f ->
                        FilterChip(
                            selected = selectedFilter == f,
                            onClick = { onFilterChange(f) },
                            label = { Text(f, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (results.isNotEmpty()) {
            Text("AI Matched Resources (${results.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(results) { res ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = IndustrialOrange)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(res, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// VIEW 7: AI TRANSLATION
// ==========================================
@Composable
fun TranslationView(
    sourceText: String,
    onSourceTextChange: (String) -> Unit,
    sourceLang: String,
    onSourceLangChange: (String) -> Unit,
    targetLang: String,
    onTargetLangChange: (String) -> Unit,
    contentType: TranslationContentType,
    onContentTypeChange: (TranslationContentType) -> Unit,
    translations: List<AITranslation>,
    onTranslate: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Instant Multi-Language Contract & Chat Translator", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = sourceText,
                        onValueChange = onSourceTextChange,
                        label = { Text("Source Text / Contract / Message") },
                        modifier = Modifier.fillMaxWidth().height(100.dp)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = sourceLang, onValueChange = onSourceLangChange, label = { Text("From") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = targetLang, onValueChange = onTargetLangChange, label = { Text("To") }, modifier = Modifier.weight(1f))
                    }

                    Button(
                        onClick = onTranslate,
                        colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                        modifier = Modifier.fillMaxWidth().testTag("translate_button")
                    ) {
                        Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Execute AI Translation")
                    }
                }
            }
        }

        items(translations) { tr ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${tr.sourceLanguage} ➔ ${tr.targetLanguage} (${tr.contentType})", fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 11.sp)
                    Text(tr.translatedText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
    }
}

// ==========================================
// VIEW 8: VOICE AI & SPEECH COMMAND CENTER
// ==========================================
@Composable
fun VoiceAiView(
    spokenText: String,
    onSpokenTextChange: (String) -> Unit,
    isListening: Boolean,
    onToggleListen: () -> Unit,
    voiceCommands: List<AIVoiceCommand>,
    onExecuteVoiceCommand: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Voice AI Command & Control", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconButton(
                    onClick = onToggleListen,
                    modifier = Modifier.size(72.dp).background(if (isListening) MaterialTheme.colorScheme.error else IndustrialOrange, CircleShape)
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Mic", tint = Color.White, modifier = Modifier.size(36.dp))
                }
                Text(if (isListening) "Listening... Speak your command" else "Tap Mic to Start Voice Command", fontSize = 12.sp)

                OutlinedTextField(
                    value = spokenText,
                    onValueChange = onSpokenTextChange,
                    label = { Text("Transcribed Command") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = onExecuteVoiceCommand,
                    colors = ButtonDefaults.buttonColors(containerColor = IndustrialOrange),
                    modifier = Modifier.fillMaxWidth().testTag("voice_command_button")
                ) {
                    Text("Execute Speech Intent")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Recent Voice Commands Log", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(voiceCommands) { cmd ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("\"${cmd.transcribedText}\"", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Intent: ${cmd.detectedIntent} • ${cmd.actionTaken}", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

// ==========================================
// VIEW 9: AI SMART NOTIFICATIONS
// ==========================================
@Composable
fun SmartAlertsView(
    notifications: List<AISmartNotification>,
    onDismiss: (String) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(notifications) { notif ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (notif.isUrgent) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (notif.isUrgent) MaterialTheme.colorScheme.error else Color.LightGray)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (notif.isUrgent) Icons.Default.Warning else Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = if (notif.isUrgent) MaterialTheme.colorScheme.error else IndustrialOrange
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(notif.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    IconButton(onClick = { onDismiss(notif.id) }) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.Gray)
                    }
                }
            }
        }
    }
}

// ==========================================
// VIEW 10: AI SECURITY, PRIVACY & LOGS
// ==========================================
@Composable
fun SecurityLogsView(
    aiHistory: List<AIHistoryRecord>,
    onClearLogs: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("AI Enterprise Security & Privacy Compliance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = SafetyGreen)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ISO 27001 Encrypted AI Pipeline | Role-Based Access Control", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("All prompt payloads are sanitized and stripped of PII prior to cloud evaluation.", fontSize = 11.sp, color = Color.Gray)

                    Button(onClick = onClearLogs, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                        Text("Clear AI Audit Logs")
                    }
                }
            }
        }

        item {
            Text("AI Usage & Request Logs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }

        items(aiHistory) { log ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(log.actionType, fontWeight = FontWeight.Bold, color = IndustrialOrange, fontSize = 12.sp)
                        Text(log.timestamp, fontSize = 10.sp, color = Color.Gray)
                    }
                    Text("Query: ${log.query}", fontSize = 12.sp)
                    Text("Result: ${log.resultSnippet}", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }
    }
}
