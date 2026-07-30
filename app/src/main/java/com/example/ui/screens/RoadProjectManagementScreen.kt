package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.AppLanguage
import com.example.ui.components.ProjectLanguageHelper
import com.example.ui.theme.AmberYellow
import com.example.ui.theme.IndustrialOrange
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class ProjectSubTab(val titleKey: String, val icon: ImageVector) {
    PROJECTS("tab_projects", Icons.Default.Folder),
    DASHBOARD("tab_dashboard", Icons.Default.Dashboard),
    DAILY_REPORTS("tab_daily_reports", Icons.Default.Assignment),
    MACHINES("tab_machines", Icons.Default.Agriculture),
    WORKFORCE("tab_workforce", Icons.Default.Engineering),
    MATERIALS("tab_materials", Icons.Default.Category),
    FINANCES("tab_finances", Icons.Default.AttachMoney),
    SCHEDULE("tab_schedule", Icons.Default.DateRange),
    AI_ASSISTANT("tab_ai_assistant", Icons.Default.AutoAwesome),
    MAP("tab_map", Icons.Default.Map)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadProjectManagementScreen(
    country: Country,
    projects: List<ConstructionProject>,
    dailyReports: List<ProjectDailyReport>,
    projectMachines: List<ProjectMachineAssignment>,
    projectWorkers: List<ProjectWorkerAssignment>,
    projectMaterials: List<ProjectMaterialStock>,
    projectTasks: List<ProjectTaskSchedule>,
    projectDocuments: List<ProjectDocument>,
    walletBalance: Double,
    onCreateProject: (ConstructionProject) -> Unit,
    onSubmitDailyReport: (ProjectDailyReport) -> Unit,
    onAssignMachine: (ProjectMachineAssignment) -> Unit,
    onAssignWorker: (ProjectWorkerAssignment) -> Unit,
    onAnalyzeAi: suspend (ConstructionProject) -> AiProjectInsight
) {
    val context = LocalContext.current
    var currentLang by remember { mutableStateOf(AppLanguage.ENGLISH) }
    var activeSubTab by remember { mutableStateOf(ProjectSubTab.DASHBOARD) }
    var selectedProject by remember { mutableStateOf(projects.firstOrNull()) }
    val currProject = selectedProject ?: projects.firstOrNull()

    var showNewProjectDialog by remember { mutableStateOf(false) }
    var showNewReportDialog by remember { mutableStateOf(false) }
    var showAssignMachineDialog by remember { mutableStateOf(false) }
    var showAssignWorkerDialog by remember { mutableStateOf(false) }

    // Forms State
    var newProjName by remember { mutableStateOf("") }
    var newProjClient by remember { mutableStateOf("") }
    var newProjContractor by remember { mutableStateOf("") }
    var newProjLocation by remember { mutableStateOf("") }
    var newProjType by remember { mutableStateOf(ProjectType.ROAD_CONSTRUCTION) }
    var newProjBudget by remember { mutableStateOf("1500000") }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 3.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Architecture,
                                contentDescription = "Project Icon",
                                tint = IndustrialOrange,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = ProjectLanguageHelper.getTranslation("module_title", currentLang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Civil Works • Daily Progress • Fleet & Workforce • AI Assistant",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Wallet & Language
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "\$${String.format("%.0f", walletBalance)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Language Selector
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(AppLanguage.values()) { lang ->
                            FilterChip(
                                selected = currentLang == lang,
                                onClick = { currentLang = lang },
                                label = { Text(lang.displayName, fontSize = 11.sp) },
                                leadingIcon = { Text(lang.flag, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Project Selector Dropdown if multiple projects exist
                    if (projects.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Active Project:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            var projDropdown by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = projDropdown,
                                onExpandedChange = { projDropdown = !projDropdown },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = selectedProject?.name ?: "Select Project",
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = projDropdown) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                                    textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                                ExposedDropdownMenu(
                                    expanded = projDropdown,
                                    onDismissRequest = { projDropdown = false }
                                ) {
                                    projects.forEach { proj ->
                                        DropdownMenuItem(
                                            text = { Text(proj.name, style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedProject = proj
                                                projDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Navigation Sub-tabs
                    ScrollableTabRow(
                        selectedTabIndex = activeSubTab.ordinal,
                        edgePadding = 0.dp,
                        divider = {}
                    ) {
                        ProjectSubTab.values().forEach { tab ->
                            Tab(
                                selected = activeSubTab == tab,
                                onClick = { activeSubTab = tab },
                                text = {
                                    Text(
                                        ProjectLanguageHelper.getTranslation(tab.titleKey, currentLang),
                                        fontWeight = if (activeSubTab == tab) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    )
                                },
                                icon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewProjectDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "New Project") },
                text = { Text(ProjectLanguageHelper.getTranslation("new_project", currentLang), fontWeight = FontWeight.Bold) },
                containerColor = IndustrialOrange,
                contentColor = Color.White,
                modifier = Modifier.testTag("create_new_project_fab")
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (currProject == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No active road projects found. Click + to create one.")
                }
            } else {
                when (activeSubTab) {
                    ProjectSubTab.PROJECTS -> AllProjectsListView(
                        lang = currentLang,
                        projects = projects,
                        onSelectProject = { selectedProject = it },
                        onNewProject = { showNewProjectDialog = true }
                    )
                    ProjectSubTab.DASHBOARD -> ProjectDashboardView(
                        lang = currentLang,
                        project = currProject,
                        dailyReports = dailyReports.filter { it.projectId == currProject.id },
                        machines = projectMachines.filter { it.projectId == currProject.id },
                        workers = projectWorkers.filter { it.projectId == currProject.id },
                        onAddDailyReport = { showNewReportDialog = true }
                    )
                    ProjectSubTab.DAILY_REPORTS -> DailyReportsView(
                        lang = currentLang,
                        reports = dailyReports.filter { it.projectId == currProject.id },
                        onAddReport = { showNewReportDialog = true }
                    )
                    ProjectSubTab.MACHINES -> ProjectMachinesView(
                        lang = currentLang,
                        machines = projectMachines.filter { it.projectId == currProject.id },
                        onAssignMachine = { showAssignMachineDialog = true }
                    )
                    ProjectSubTab.WORKFORCE -> ProjectWorkforceView(
                        lang = currentLang,
                        workers = projectWorkers.filter { it.projectId == currProject.id },
                        onAssignWorker = { showAssignWorkerDialog = true }
                    )
                    ProjectSubTab.MATERIALS -> ProjectMaterialsView(
                        lang = currentLang,
                        materials = projectMaterials.filter { it.projectId == currProject.id }
                    )
                    ProjectSubTab.FINANCES -> ProjectFinancesView(
                        lang = currentLang,
                        project = currProject,
                        machines = projectMachines.filter { it.projectId == currProject.id },
                        workers = projectWorkers.filter { it.projectId == currProject.id },
                        materials = projectMaterials.filter { it.projectId == currProject.id }
                    )
                    ProjectSubTab.SCHEDULE -> ProjectScheduleView(
                        lang = currentLang,
                        tasks = projectTasks.filter { it.projectId == currProject.id }
                    )
                    ProjectSubTab.AI_ASSISTANT -> ProjectAiAssistantView(
                        lang = currentLang,
                        project = currProject,
                        onAnalyze = onAnalyzeAi
                    )
                    ProjectSubTab.MAP -> ProjectMapView(
                        lang = currentLang,
                        project = currProject,
                        machines = projectMachines.filter { it.projectId == currProject.id }
                    )
                }
            }
        }

        // New Project Registration Modal
        if (showNewProjectDialog) {
            AlertDialog(
                onDismissRequest = { showNewProjectDialog = false },
                title = { Text(ProjectLanguageHelper.getTranslation("new_project", currentLang), fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = newProjName,
                            onValueChange = { newProjName = it },
                            label = { Text("Project Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newProjClient,
                            onValueChange = { newProjClient = it },
                            label = { Text("Client Name / Ministry") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newProjContractor,
                            onValueChange = { newProjContractor = it },
                            label = { Text("Contractor Company") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newProjLocation,
                            onValueChange = { newProjLocation = it },
                            label = { Text("Location / Site Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newProjBudget,
                            onValueChange = { newProjBudget = it },
                            label = { Text("Total Budget (\$)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newProjName.isNotBlank()) {
                                val proj = ConstructionProject(
                                    id = "proj_${System.currentTimeMillis()}",
                                    name = newProjName,
                                    client = newProjClient.ifBlank { "Ministry of Roads" },
                                    contractor = newProjContractor.ifBlank { "RoadRent Certified Construction" },
                                    location = newProjLocation.ifBlank { "Tehran Site #1" },
                                    type = newProjType,
                                    startDate = "2026-08-01",
                                    endDate = "2026-12-30",
                                    totalBudget = newProjBudget.toDoubleOrNull() ?: 1000000.0
                                )
                                onCreateProject(proj)
                                selectedProject = proj
                                showNewProjectDialog = false
                                Toast.makeText(context, "Road Construction Project Registered Successfully!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("Register Project")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNewProjectDialog = false }) { Text("Cancel") }
                }
            )
        }

        // Create Daily Report Modal
        if (showNewReportDialog && currProject != null) {
            var reportDesc by remember { mutableStateOf("") }
            var reportTasks by remember { mutableStateOf("") }
            var reportDelta by remember { mutableStateOf("1.5") }
            var reportHours by remember { mutableStateOf("10.0") }

            AlertDialog(
                onDismissRequest = { showNewReportDialog = false },
                title = { Text(ProjectLanguageHelper.getTranslation("create_daily_report", currentLang), fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = reportDesc,
                            onValueChange = { reportDesc = it },
                            label = { Text(ProjectLanguageHelper.getTranslation("work_description", currentLang)) },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = reportTasks,
                            onValueChange = { reportTasks = it },
                            label = { Text(ProjectLanguageHelper.getTranslation("completed_tasks", currentLang)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = reportDelta,
                                onValueChange = { reportDelta = it },
                                label = { Text("Progress Added (%)") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = reportHours,
                                onValueChange = { reportHours = it },
                                label = { Text("Working Hours") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { Toast.makeText(context, "Photo attached from camera", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Attach Photo", fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = { Toast.makeText(context, "Video recording attached", Toast.LENGTH_SHORT).show() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Attach Video", fontSize = 11.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val rpt = ProjectDailyReport(
                                id = "pdr_${System.currentTimeMillis()}",
                                projectId = currProject.id,
                                date = "Today",
                                workDescription = reportDesc.ifBlank { "Laid asphalt binder course & sub-base leveling" },
                                completedTasks = reportTasks.ifBlank { "2.5 km asphalt compaction completed" },
                                progressPercentageDelta = reportDelta.toFloatOrNull() ?: 1.2f,
                                workingHours = reportHours.toFloatOrNull() ?: 9.5f
                            )
                            onSubmitDailyReport(rpt)
                            showNewReportDialog = false
                            Toast.makeText(context, "Daily Report Submitted & Progress Updated!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Submit Report")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNewReportDialog = false }) { Text("Cancel") }
                }
            )
        }

        // Assign Machine Modal
        if (showAssignMachineDialog && currProject != null) {
            var mName by remember { mutableStateOf("Vögele Super 1800-3 Asphalt Finisher") }
            var mOp by remember { mutableStateOf("Hamid Ghasemi") }
            var mRate by remember { mutableStateOf("450") }

            AlertDialog(
                onDismissRequest = { showAssignMachineDialog = false },
                title = { Text("Assign Heavy Machine to Project", fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = mName,
                            onValueChange = { mName = it },
                            label = { Text("Machine Name & Model") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = mOp,
                            onValueChange = { mOp = it },
                            label = { Text("Operator Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = mRate,
                            onValueChange = { mRate = it },
                            label = { Text("Daily Rental Rate (\$)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val machine = ProjectMachineAssignment(
                                id = "pm_${System.currentTimeMillis()}",
                                projectId = currProject.id,
                                machineName = mName,
                                machineType = "Road Construction Machine",
                                operatorName = mOp,
                                totalWorkingHours = 0.0f,
                                fuelConsumedLiters = 0.0f,
                                dailyRentalRate = mRate.toDoubleOrNull() ?: 400.0,
                                totalCost = 0.0
                            )
                            onAssignMachine(machine)
                            showAssignMachineDialog = false
                            Toast.makeText(context, "Machine assigned to site!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Assign Machine")
                    }
                },
                dismissButton = { TextButton(onClick = { showAssignMachineDialog = false }) { Text("Cancel") } }
            )
        }

        // Assign Worker Modal
        if (showAssignWorkerDialog && currProject != null) {
            var wName by remember { mutableStateOf("Bahman Shahidi") }
            var wRole by remember { mutableStateOf(ProjectWorkerRole.PROJECT_SUPERVISOR) }
            var wSalary by remember { mutableStateOf("80") }

            AlertDialog(
                onDismissRequest = { showAssignWorkerDialog = false },
                title = { Text("Assign Worker / Specialist to Project", fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = wName,
                            onValueChange = { wName = it },
                            label = { Text("Worker Full Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Select Worker Role:", style = MaterialTheme.typography.labelMedium)
                        var expandedRole by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = expandedRole,
                            onExpandedChange = { expandedRole = !expandedRole }
                        ) {
                            OutlinedTextField(
                                value = wRole.displayName,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRole) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedRole,
                                onDismissRequest = { expandedRole = false }
                            ) {
                                ProjectWorkerRole.values().forEach { role ->
                                    DropdownMenuItem(
                                        text = { Text(role.displayName) },
                                        onClick = {
                                            wRole = role
                                            expandedRole = false
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = wSalary,
                            onValueChange = { wSalary = it },
                            label = { Text("Daily Salary (\$)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val worker = ProjectWorkerAssignment(
                                id = "pw_${System.currentTimeMillis()}",
                                projectId = currProject.id,
                                workerName = wName,
                                role = wRole,
                                attendanceDays = 1,
                                dailySalary = wSalary.toDoubleOrNull() ?: 70.0,
                                totalSalaryEarned = wSalary.toDoubleOrNull() ?: 70.0
                            )
                            onAssignWorker(worker)
                            showAssignWorkerDialog = false
                            Toast.makeText(context, "Worker assigned to site!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Assign Worker")
                    }
                },
                dismissButton = { TextButton(onClick = { showAssignWorkerDialog = false }) { Text("Cancel") } }
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Sub Views
// -----------------------------------------------------------------------------
@Composable
private fun AllProjectsListView(
    lang: AppLanguage,
    projects: List<ConstructionProject>,
    onSelectProject: (ConstructionProject) -> Unit,
    onNewProject: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Road Construction Projects (${projects.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = onNewProject) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Project", fontSize = 12.sp)
                }
            }
        }

        items(projects) { proj ->
            Card(
                onClick = { onSelectProject(proj) },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(containerColor = IndustrialOrange) {
                            Text(proj.status.displayName, color = Color.White, modifier = Modifier.padding(4.dp))
                        }
                        Text("${proj.progressPercent.roundToInt()}% Completed", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(proj.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Client: ${proj.client} • Contractor: ${proj.contractor}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Location: ${proj.location}", style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = proj.progressPercent / 100f,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = IndustrialOrange
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Budget: \$${String.format("%.0f", proj.totalBudget)}", style = MaterialTheme.typography.labelSmall)
                        Text("Spent: \$${String.format("%.0f", proj.spentBudget)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectDashboardView(
    lang: AppLanguage,
    project: ConstructionProject,
    dailyReports: List<ProjectDailyReport>,
    machines: List<ProjectMachineAssignment>,
    workers: List<ProjectWorkerAssignment>,
    onAddDailyReport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Progress Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(project.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Location: ${project.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Physical Progress", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${project.progressPercent}%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                    }

                    LinearProgressIndicator(
                        progress = project.progressPercent / 100f,
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                        color = IndustrialOrange
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Start Date", style = MaterialTheme.typography.labelSmall)
                            Text(project.startDate, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Target Deadline", style = MaterialTheme.typography.labelSmall)
                            Text(project.endDate, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4 KPI Summary Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(title = "Active Fleet", value = "${machines.size} Machines", icon = Icons.Default.Agriculture, modifier = Modifier.weight(1f))
                KpiCard(title = "Site Workforce", value = "${workers.size} Workers", icon = Icons.Default.Engineering, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(title = "Total Budget", value = "\$${String.format("%.0f", project.totalBudget)}", icon = Icons.Default.AttachMoney, modifier = Modifier.weight(1f))
                KpiCard(title = "Budget Spent", value = "\$${String.format("%.0f", project.spentBudget)}", icon = Icons.Default.AccountBalanceWallet, modifier = Modifier.weight(1f))
            }
        }

        // Recent Daily Activities Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Site Activity Feed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = onAddDailyReport) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Daily Report", fontSize = 11.sp)
                }
            }
        }

        items(dailyReports) { report ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(report.date, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                        Text("+${report.progressPercentageDelta}% Progress", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(report.workDescription, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Supervisor Note: ${report.supervisorNotes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun DailyReportsView(
    lang: AppLanguage,
    reports: List<ProjectDailyReport>,
    onAddReport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Site Progress Reports (${reports.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = onAddReport) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create Report")
                }
            }
        }

        items(reports) { rpt ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Date: ${rpt.date}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Weather: ${rpt.weatherCondition}", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Work Performed:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text(rpt.workDescription, style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Tasks Completed: ${rpt.completedTasks}", style = MaterialTheme.typography.bodySmall)
                    Text("Problems/Delays: ${rpt.projectProblems}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD32F2F))

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SuggestionChip(onClick = {}, label = { Text("${rpt.imageCount} Photos Attached") }, icon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(14.dp)) })
                        SuggestionChip(onClick = {}, label = { Text("${rpt.videoCount} Video Log") }, icon = { Icon(Icons.Default.Videocam, contentDescription = null, modifier = Modifier.size(14.dp)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectMachinesView(
    lang: AppLanguage,
    machines: List<ProjectMachineAssignment>,
    onAssignMachine: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Assigned Construction Fleet (${machines.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = onAssignMachine) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Assign Machine")
                }
            }
        }

        items(machines) { m ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(m.machineName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Badge(containerColor = if (m.maintenanceStatus == "OPERATIONAL") Color(0xFF2E7D32) else Color(0xFFD32F2F)) {
                            Text(m.maintenanceStatus, color = Color.White, modifier = Modifier.padding(4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Operator: ${m.operatorName} • Type: ${m.machineType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hours: ${m.totalWorkingHours} hrs", style = MaterialTheme.typography.labelSmall)
                        Text("Fuel: ${m.fuelConsumedLiters} L", style = MaterialTheme.typography.labelSmall)
                        Text("Rental: \$${m.dailyRentalRate}/day", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectWorkforceView(
    lang: AppLanguage,
    workers: List<ProjectWorkerAssignment>,
    onAssignWorker: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Project Workforce & Operators (${workers.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = onAssignWorker) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Assign Worker")
                }
            }
        }

        items(workers) { w ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = IndustrialOrange.copy(alpha = 0.15f), modifier = Modifier.size(44.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = IndustrialOrange)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(w.workerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(w.role.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        Text("Attendance: ${w.attendanceDays} Days • Salary Rate: \$${w.dailySalary}/day", style = MaterialTheme.typography.labelSmall)
                    }
                    Text("Rating: ${w.performanceRating}★", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = AmberYellow)
                }
            }
        }
    }
}

@Composable
private fun ProjectMaterialsView(
    lang: AppLanguage,
    materials: List<ProjectMaterialStock>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Construction Material Stock & Fuel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(materials) { mat ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(mat.materialType.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Supplier: ${mat.supplierName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Received", style = MaterialTheme.typography.labelSmall)
                            Text("${mat.totalReceived} ${mat.materialType.unit}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Daily Consumed", style = MaterialTheme.typography.labelSmall)
                            Text("${mat.dailyConsumed} ${mat.materialType.unit}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Stock Left", style = MaterialTheme.typography.labelSmall)
                            Text("${mat.remainingStock} ${mat.materialType.unit}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectFinancesView(
    lang: AppLanguage,
    project: ConstructionProject,
    machines: List<ProjectMachineAssignment>,
    workers: List<ProjectWorkerAssignment>,
    materials: List<ProjectMaterialStock>
) {
    val context = LocalContext.current
    val machineTotalCost = remember(machines) { machines.sumOf { it.totalCost } }
    val workerTotalCost = remember(workers) { workers.sumOf { it.totalSalaryEarned } }
    val materialTotalCost = remember(materials) { materials.sumOf { it.totalCost } }
    val profitLoss = remember(project, machineTotalCost, workerTotalCost, materialTotalCost) {
        project.totalBudget - project.spentBudget
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Financial Summary & P&L Statement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Contract Budget: \$${String.format("%.0f", project.totalBudget)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("Spent to Date: \$${String.format("%.0f", project.spentBudget)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Remaining Reserve: \$${String.format("%.0f", profitLoss)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            }
        }

        item {
            Text("Cost Breakdown by Category", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    FinanceRow("Materials & Fuel Expenses", materialTotalCost)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    FinanceRow("Machinery Fleet Rental", machineTotalCost)
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    FinanceRow("Workforce & Engineer Payroll", workerTotalCost)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { Toast.makeText(context, "Generating Income & Expense PDF Report...", Toast.LENGTH_SHORT).show() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export P&L Report PDF", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun FinanceRow(title: String, amount: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        Text("\$${String.format("%.2f", amount)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = IndustrialOrange)
    }
}

@Composable
private fun ProjectScheduleView(
    lang: AppLanguage,
    tasks: List<ProjectTaskSchedule>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Project Timeline & Gantt Schedule", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(tasks) { task ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(task.taskName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Badge(containerColor = if (task.status == "COMPLETED") Color(0xFF2E7D32) else IndustrialOrange) {
                            Text(task.status, color = Color.White, modifier = Modifier.padding(4.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Assigned Crew: ${task.assignedTo}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Text("Dates: ${task.startDate} ➔ ${task.endDate}", style = MaterialTheme.typography.labelSmall)

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = task.progress / 100f,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = IndustrialOrange
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectAiAssistantView(
    lang: AppLanguage,
    project: ConstructionProject,
    onAnalyze: suspend (ConstructionProject) -> AiProjectInsight
) {
    val coroutineScope = rememberCoroutineScope()
    var isAnalyzing by remember { mutableStateOf(false) }
    var insight by remember { mutableStateOf<AiProjectInsight?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("AI Construction Project Assistant", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                        Text("Analyzes real-time progress, daily reports, machine fuel rates, and workforce productivity to predict delays and optimize costs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    isAnalyzing = true
                    coroutineScope.launch {
                        val res = onAnalyze(project)
                        insight = res
                        isAnalyzing = false
                    }
                },
                enabled = !isAnalyzing,
                modifier = Modifier.fillMaxWidth().testTag("run_project_ai_btn")
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyzing Site Data...")
                } else {
                    Icon(Icons.Default.Psychology, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("RUN AI SITE ANALYSIS", fontWeight = FontWeight.Bold)
                }
            }
        }

        insight?.let { res ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Project Health Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Badge(containerColor = Color(0xFF2E7D32)) {
                                Text(res.progressHealth, color = Color.White, modifier = Modifier.padding(4.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Predicted Completion: ${res.predictedCompletionDate}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)

                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                        Text("Cost Optimization Suggestions:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = IndustrialOrange)
                        res.costOptimizationTips.forEach { tip ->
                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = IndustrialOrange, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(tip, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Resource Allocation Recommendations:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        res.resourceRecommendations.forEach { rec ->
                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                Icon(Icons.Default.Engineering, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(rec, style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Detected Risks & Bottlenecks:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                        res.detectedRisks.forEach { risk ->
                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(risk, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectMapView(
    lang: AppLanguage,
    project: ConstructionProject,
    machines: List<ProjectMachineAssignment>
) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Site Work Zones & GPS Machine Tracking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Live positions of finisher, rollers, grader & excavators along Km 12 - Km 28 work corridor.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Interactive Canvas Map Simulation
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().height(260.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw Road Corridor
                        drawLine(
                            color = Color.Gray,
                            start = Offset(50f, size.height * 0.3f),
                            end = Offset(size.width - 50f, size.height * 0.7f),
                            strokeWidth = 32f
                        )
                        drawLine(
                            color = Color.Yellow,
                            start = Offset(50f, size.height * 0.3f),
                            end = Offset(size.width - 50f, size.height * 0.7f),
                            strokeWidth = 4f
                        )

                        // Machine Pin #1: Finisher
                        drawCircle(color = IndustrialOrange, radius = 18f, center = Offset(size.width * 0.3f, size.height * 0.4f))

                        // Machine Pin #2: Roller
                        drawCircle(color = Color(0xFF2E7D32), radius = 18f, center = Offset(size.width * 0.5f, size.height * 0.5f))

                        // Machine Pin #3: Grader
                        drawCircle(color = AmberYellow, radius = 18f, center = Offset(size.width * 0.7f, size.height * 0.6f))
                    }

                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                        Text("Legend: 🟠 Finisher | 🟢 Roller | 🟡 Grader", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("Work Zone A (Km 14+200) - Asphalt Laying Active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            Button(
                onClick = { Toast.makeText(context, "Opening Google Maps Navigation for Site...", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Navigation, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Site Route in Google Maps")
            }
        }
    }
}
