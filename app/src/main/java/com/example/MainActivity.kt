package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.model.*
import com.example.data.remote.FirestoreRepository
import com.example.data.remote.GeminiRepository
import com.example.data.repository.RoadRentRepository
import com.example.ui.components.AppBottomNav
import com.example.ui.components.AppTopBar
import com.example.ui.components.ScreenTab
import com.example.ui.screens.*
import com.example.ui.theme.RoadRentTheme
import kotlinx.coroutines.launch

enum class AppAuthState {
    SPLASH,
    ONBOARDING,
    AUTH,
    MAIN
}

class MainActivity : ComponentActivity() {

    private val roadRentRepository by lazy { RoadRentRepository() }
    private val geminiRepository by lazy { GeminiRepository() }
    private val firestoreRepository by lazy { FirestoreRepository() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var authState by remember { mutableStateOf(AppAuthState.SPLASH) }
            var isDarkTheme by remember { mutableStateOf(true) }
            val currentCountry by roadRentRepository.selectedCountry.collectAsState()
            val currentLanguage by roadRentRepository.selectedLanguage.collectAsState()
            val currentRole by roadRentRepository.currentUserRole.collectAsState()
            val walletBalance by roadRentRepository.userWalletBalance.collectAsState()
            val favorites by roadRentRepository.favorites.collectAsState()
            val coroutineScope = rememberCoroutineScope()

            // Workforce Marketplace StateFlows
            val workers by firestoreRepository.workerProfiles.collectAsState()
            val workContracts by firestoreRepository.workContracts.collectAsState()
            val attendanceLogs by firestoreRepository.attendanceLogs.collectAsState()
            val timesheets by firestoreRepository.timesheets.collectAsState()
            val payrolls by firestoreRepository.payrolls.collectAsState()
            val chatMessages by firestoreRepository.workerChatMessages.collectAsState()

            // Construction Materials Marketplace StateFlows
            val materialProducts by firestoreRepository.materialProducts.collectAsState()
            val materialCart by firestoreRepository.materialCart.collectAsState()
            val rfqRequests by firestoreRepository.rfqRequests.collectAsState()
            val materialOrders by firestoreRepository.materialOrders.collectAsState()
            val materialWishlist by firestoreRepository.materialWishlist.collectAsState()

            // Module 9: Maintenance & Logistics StateFlows
            val serviceProviders by firestoreRepository.serviceProviders.collectAsState()
            val maintenanceServiceRecords by firestoreRepository.maintenanceServiceRecords.collectAsState()
            val transportBookings by firestoreRepository.transportBookings.collectAsState()

            // Module 10: Road Construction Project Management StateFlows
            val projects by firestoreRepository.projects.collectAsState()
            val projectDailyReports by firestoreRepository.projectDailyReports.collectAsState()
            val projectMachines by firestoreRepository.projectMachines.collectAsState()
            val projectWorkers by firestoreRepository.projectWorkers.collectAsState()
            val projectMaterials by firestoreRepository.projectMaterials.collectAsState()
            val projectTasks by firestoreRepository.projectTasks.collectAsState()
            val projectDocuments by firestoreRepository.projectDocuments.collectAsState()

            // Module 11: Admin Dashboard & User Management StateFlows
            val adminUsers by firestoreRepository.adminUsers.collectAsState()
            val adminCompanies by firestoreRepository.adminCompanies.collectAsState()
            val adminPayments by firestoreRepository.adminPayments.collectAsState()
            val adminSupportTickets by firestoreRepository.adminSupportTickets.collectAsState()
            val adminAuditLogs by firestoreRepository.adminAuditLogs.collectAsState()
            val adminBanners by firestoreRepository.adminBanners.collectAsState()
            val adminNews by firestoreRepository.adminNews.collectAsState()
            val adminSettings by firestoreRepository.adminSettings.collectAsState()

            // Module 12: Communication StateFlows
            val chatRooms by firestoreRepository.chatRooms.collectAsState()
            val chatMessagesMap by firestoreRepository.chatMessages.collectAsState()
            val callLogs by firestoreRepository.callLogs.collectAsState()
            val notifications by firestoreRepository.notifications.collectAsState()
            val announcements by firestoreRepository.announcements.collectAsState()
            val userPresenceList by firestoreRepository.userPresenceList.collectAsState()
            val blockedUsers by firestoreRepository.blockedUsers.collectAsState()

            val appLang = when (currentLanguage.code.lowercase()) {
                "fa" -> com.example.ui.components.AppLanguage.PERSIAN
                "az" -> com.example.ui.components.AppLanguage.AZERBAIJAN
                "tr" -> com.example.ui.components.AppLanguage.TURKISH
                "ar" -> com.example.ui.components.AppLanguage.ARABIC
                else -> com.example.ui.components.AppLanguage.ENGLISH
            }

            var currentTab by remember { mutableStateOf(ScreenTab.HOME) }

            // Dynamic Machinery list state
            var machineryList by remember { mutableStateOf(roadRentRepository.sampleMachines) }
            var partsList by remember { mutableStateOf(roadRentRepository.sampleParts) }
            var tendersList by remember { mutableStateOf(roadRentRepository.sampleTenders) }
            var auctionsList by remember { mutableStateOf(roadRentRepository.sampleAuctions) }
            var servicesList by remember { mutableStateOf(roadRentRepository.sampleServices) }
            var bookingsList by remember { mutableStateOf(roadRentRepository.sampleBookings) }

            LaunchedEffect(machineryList) {
                firestoreRepository.initializeWithFleet(machineryList)
            }

            RoadRentTheme(darkTheme = isDarkTheme) {
                when (authState) {
                    AppAuthState.SPLASH -> SplashScreen(
                        currentCountry = currentCountry,
                        currentLanguage = currentLanguage,
                        onSelectCountry = { c -> roadRentRepository.selectCountry(c) },
                        onSelectLanguage = { l -> roadRentRepository.selectLanguage(l) },
                        onProceed = { authState = AppAuthState.ONBOARDING }
                    )

                    AppAuthState.ONBOARDING -> OnboardingScreen(
                        onFinishOnboarding = { authState = AppAuthState.AUTH },
                        onSkip = { authState = AppAuthState.MAIN }
                    )

                    AppAuthState.AUTH -> AuthScreen(
                        country = currentCountry,
                        firestoreRepository = firestoreRepository,
                        onAuthComplete = { userProfile ->
                            roadRentRepository.setUserRole(userProfile.role)
                            when (userProfile.role) {
                                UserRole.MACHINE_OWNER -> currentTab = ScreenTab.USER_PANEL
                                UserRole.ADMINISTRATOR -> currentTab = ScreenTab.ADMIN_PANEL
                                UserRole.PARTS_SELLER, UserRole.SPARE_PARTS_SELLER -> currentTab = ScreenTab.PARTS
                                UserRole.CONTRACTOR, UserRole.COMPANY -> currentTab = ScreenTab.PROJECTS
                                UserRole.WORKER, UserRole.OPERATOR -> currentTab = ScreenTab.WORKFORCE
                                else -> currentTab = ScreenTab.HOME
                            }
                            authState = AppAuthState.MAIN
                        },
                        onBackToHome = { authState = AppAuthState.MAIN }
                    )

                    AppAuthState.MAIN -> Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            AppTopBar(
                                currentCountry = currentCountry,
                                currentLanguage = currentLanguage,
                                currentRole = currentRole,
                                walletBalance = walletBalance,
                                isDarkTheme = isDarkTheme,
                                onCountrySelected = { country ->
                                    roadRentRepository.selectCountry(country)
                                },
                                onLanguageSelected = { lang ->
                                    roadRentRepository.selectLanguage(lang)
                                },
                                onRoleSelected = { role ->
                                    roadRentRepository.setUserRole(role)
                                },
                                onToggleDarkTheme = { isDarkTheme = !isDarkTheme },
                                onOpenWallet = { currentTab = ScreenTab.USER_PANEL }
                            )
                        },
                        bottomBar = {
                            AppBottomNav(
                                currentTab = currentTab,
                                currentRole = currentRole,
                                onTabSelected = { tab -> currentTab = tab }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Crossfade(targetState = currentTab, label = "TabSwitch") { tab ->
                                when (tab) {
                                    ScreenTab.HOME -> HomeScreen(
                                        country = currentCountry,
                                        machines = machineryList,
                                        favorites = favorites,
                                        onToggleFavorite = { id -> roadRentRepository.toggleFavorite(id) },
                                        onSelectCategory = { cat -> currentTab = ScreenTab.RENTAL },
                                        onSelectMachine = { machine -> currentTab = ScreenTab.RENTAL },
                                        onOpenAiHub = { currentTab = ScreenTab.AI_HUB },
                                        onOpenEmergencyService = { currentTab = ScreenTab.TENDERS_AUCTIONS },
                                        onOpenTenders = { currentTab = ScreenTab.TENDERS_AUCTIONS },
                                        onOpenMap = { currentTab = ScreenTab.MAP }
                                    )

                                    ScreenTab.MAP -> MapScreen(
                                        country = currentCountry,
                                        machines = machineryList,
                                        firestoreRepository = firestoreRepository,
                                        onSelectMachine = { machine -> currentTab = ScreenTab.RENTAL },
                                        onConfirmBooking = { machine ->
                                            val newB = Booking(
                                                id = "b_${System.currentTimeMillis()}",
                                                machineId = machine.id,
                                                machineTitle = machine.title,
                                                rentalType = "Daily",
                                                startDate = "2026-08-01",
                                                endDate = "2026-08-08",
                                                totalCost = machine.dailyRate * 7,
                                                currency = currentCountry.currencyCode,
                                                customerName = "My Company Fleet",
                                                status = "CONFIRMED"
                                            )
                                            bookingsList = listOf(newB) + bookingsList
                                            currentTab = ScreenTab.USER_PANEL
                                        }
                                    )

                                    ScreenTab.RENTAL -> RentalScreen(
                                        country = currentCountry,
                                        machines = machineryList,
                                        favorites = favorites,
                                        firestoreRepository = firestoreRepository,
                                        onToggleFavorite = { id -> roadRentRepository.toggleFavorite(id) },
                                        onConfirmBooking = { machine, period, duration ->
                                            val newB = Booking(
                                                id = "b_${System.currentTimeMillis()}",
                                                machineId = machine.id,
                                                machineTitle = machine.title,
                                                rentalType = period,
                                                startDate = "2026-08-01",
                                                endDate = "2026-08-10",
                                                totalCost = machine.dailyRate * duration,
                                                currency = currentCountry.currencyCode,
                                                customerName = "My Company Fleet",
                                                status = "PENDING"
                                            )
                                            bookingsList = listOf(newB) + bookingsList
                                        }
                                    )

                                    ScreenTab.BUY_SELL -> BuySellScreen(
                                        country = currentCountry,
                                        machines = machineryList,
                                        favorites = favorites,
                                        onToggleFavorite = { id -> roadRentRepository.toggleFavorite(id) },
                                        onAddNewListing = { newM ->
                                            machineryList = listOf(newM) + machineryList
                                        }
                                    )

                                    ScreenTab.MATERIALS -> MaterialsScreen(
                                        country = currentCountry.name,
                                        products = materialProducts,
                                        cartItems = materialCart,
                                        rfqRequests = rfqRequests,
                                        orders = materialOrders,
                                        wishlistIds = materialWishlist,
                                        walletBalance = walletBalance,
                                        onToggleWishlist = { id ->
                                            coroutineScope.launch { firestoreRepository.toggleMaterialWishlist(id) }
                                        },
                                        onAddToCart = { p, q, t ->
                                            coroutineScope.launch { firestoreRepository.addToMaterialCart(p, q, t) }
                                        },
                                        onRemoveFromCart = { id ->
                                            coroutineScope.launch { firestoreRepository.removeFromMaterialCart(id) }
                                        },
                                        onSubmitRFQ = { rfq ->
                                            coroutineScope.launch { firestoreRepository.submitRFQ(rfq) }
                                        },
                                        onPlaceOrder = { items, sub, disc, net, payMethod, addr, lang ->
                                            coroutineScope.launch {
                                                firestoreRepository.placeMaterialOrder(items, sub, disc, net, payMethod, addr, lang)
                                                roadRentRepository.withdrawWallet(net)
                                            }
                                        },
                                        onPostMaterial = { product ->
                                            coroutineScope.launch { firestoreRepository.postMaterialForSale(product) }
                                        }
                                    )

                                    ScreenTab.MAINTENANCE -> MaintenanceLogisticsScreen(
                                        country = currentCountry.name,
                                        serviceProviders = serviceProviders,
                                        serviceRecords = maintenanceServiceRecords,
                                        transportBookings = transportBookings,
                                        walletBalance = walletBalance,
                                        onRequestEmergency = { name, cat, notes ->
                                            coroutineScope.launch { firestoreRepository.requestEmergencyService(name, cat, notes) }
                                        },
                                        onBookTransport = { name, type, pickup, dest, dist, cost ->
                                            coroutineScope.launch {
                                                firestoreRepository.bookHeavyTransport(name, type, pickup, dest, dist, cost)
                                                roadRentRepository.withdrawWallet(cost)
                                            }
                                        },
                                        onAddServiceRecord = { rec ->
                                            coroutineScope.launch { firestoreRepository.addMaintenanceRecord(rec) }
                                        },
                                        onPerformAiDiagnosis = { imgCtx ->
                                            firestoreRepository.diagnoseMachineFaultWithAi(imgCtx)
                                        }
                                    )

                                    ScreenTab.PARTS -> PartsScreen(
                                        country = currentCountry,
                                        parts = partsList,
                                        onBuyPart = { part ->
                                            roadRentRepository.withdrawWallet(part.price)
                                        }
                                    )

                                    ScreenTab.WORKFORCE -> WorkforceScreen(
                                        country = currentCountry,
                                        workers = workers,
                                        contracts = workContracts,
                                        attendanceLogs = attendanceLogs,
                                        timesheets = timesheets,
                                        payrolls = payrolls,
                                        chatMessages = chatMessages,
                                        walletBalance = walletBalance,
                                        onCreateContract = { worker, durationType, units, jobsite ->
                                            coroutineScope.launch {
                                                firestoreRepository.createWorkContract(worker, durationType, units, jobsite)
                                            }
                                        },
                                        onRecordAttendance = { contractId, workerName, lat, lng, isCheckIn ->
                                            coroutineScope.launch {
                                                firestoreRepository.recordGpsAttendance(contractId, workerName, lat, lng, isCheckIn)
                                            }
                                        },
                                        onAddTimesheet = { workerId, workerName, date, regHours, otHours, task ->
                                            coroutineScope.launch {
                                                firestoreRepository.addTimesheetEntry(workerId, workerName, date, regHours, otHours, task)
                                            }
                                        },
                                        onProcessPayroll = { workerId, workerName, period, grossPay ->
                                            coroutineScope.launch {
                                                firestoreRepository.processWorkforcePayroll(workerId, workerName, period, grossPay)
                                            }
                                        },
                                        onSendMessage = { text ->
                                            coroutineScope.launch {
                                                firestoreRepository.sendWorkerChatMessage(text)
                                            }
                                        }
                                    )

                                    ScreenTab.PROJECTS -> RoadProjectManagementScreen(
                                        country = currentCountry,
                                        projects = projects,
                                        dailyReports = projectDailyReports,
                                        projectMachines = projectMachines,
                                        projectWorkers = projectWorkers,
                                        projectMaterials = projectMaterials,
                                        projectTasks = projectTasks,
                                        projectDocuments = projectDocuments,
                                        walletBalance = walletBalance,
                                        onCreateProject = { proj ->
                                            coroutineScope.launch { firestoreRepository.createProject(proj) }
                                        },
                                        onSubmitDailyReport = { rpt ->
                                            coroutineScope.launch { firestoreRepository.submitDailyReport(rpt) }
                                        },
                                        onAssignMachine = { m ->
                                            coroutineScope.launch { firestoreRepository.assignMachineToProject(m) }
                                        },
                                        onAssignWorker = { w ->
                                            coroutineScope.launch { firestoreRepository.assignWorkerToProject(w) }
                                        },
                                        onAnalyzeAi = { proj ->
                                            firestoreRepository.analyzeProjectWithAi(proj)
                                        }
                                    )

                                    ScreenTab.TENDERS_AUCTIONS -> Column {
                                        TabRow(selectedTabIndex = 0) {
                                            Tab(selected = true, onClick = {}, text = { Text("Project Tenders", style = MaterialTheme.typography.titleSmall) })
                                        }
                                        TendersScreen(
                                            country = currentCountry,
                                            tenders = tendersList,
                                            onPublishTender = { tender -> tendersList = listOf(tender) + tendersList },
                                            onSubmitBid = { id, offer -> }
                                        )
                                    }

                                    ScreenTab.COMMUNICATIONS -> CommunicationHubScreen(
                                        lang = appLang,
                                        chatRooms = chatRooms,
                                        chatMessagesMap = chatMessagesMap,
                                        callLogs = callLogs,
                                        notifications = notifications,
                                        announcements = announcements,
                                        userPresenceList = userPresenceList,
                                        blockedUsers = blockedUsers,
                                        onSendMessage = { roomId, text, type, attUrl, attName ->
                                            coroutineScope.launch {
                                                firestoreRepository.sendChatMessage(roomId, "user_1", "Mohammad Rahimi", "Customer", text, type, attUrl, attName)
                                            }
                                        },
                                        onMakeCall = { peerId, peerName, peerRole, type, status, duration ->
                                            coroutineScope.launch {
                                                firestoreRepository.addCallLog(peerId, peerName, peerRole, type, status, duration)
                                            }
                                        },
                                        onMarkNotificationsRead = {
                                            coroutineScope.launch {
                                                 firestoreRepository.markNotificationsAsRead()
                                            }
                                        },
                                        onBlockUser = { uId ->
                                            coroutineScope.launch {
                                                firestoreRepository.blockUser(uId)
                                            }
                                        },
                                        onReportUser = { uId, reason ->
                                            coroutineScope.launch {
                                                firestoreRepository.reportUser(uId, reason)
                                            }
                                        },
                                        onCreateGroupChat = { name, names, roles ->
                                            coroutineScope.launch {
                                                firestoreRepository.createGroupChat(name, names, roles)
                                            }
                                        }
                                    )

                                    ScreenTab.AI_HUB -> AiAssistantScreen(
                                        country = currentCountry,
                                        geminiRepository = geminiRepository
                                    )

                                    ScreenTab.ADMIN_PANEL -> AdminDashboardScreen(
                                        country = currentCountry,
                                        users = adminUsers,
                                        companies = adminCompanies,
                                        machines = machineryList,
                                        projects = projects,
                                        workers = projectWorkers,
                                        bookings = bookingsList,
                                        payments = adminPayments,
                                        supportTickets = adminSupportTickets,
                                        auditLogs = adminAuditLogs,
                                        banners = adminBanners,
                                        newsItems = adminNews,
                                        settings = adminSettings,
                                        onUpdateUserStatus = { uId, st ->
                                            coroutineScope.launch { firestoreRepository.updateUserStatus(uId, st) }
                                        },
                                        onToggleUserVerify = { uId ->
                                            coroutineScope.launch { firestoreRepository.toggleUserVerification(uId) }
                                        },
                                        onResetPassword = { uId ->
                                            coroutineScope.launch { firestoreRepository.resetUserPassword(uId) }
                                        },
                                        onDeleteUser = { uId ->
                                            coroutineScope.launch { firestoreRepository.deleteUser(uId) }
                                        },
                                        onVerifyCompany = { cId ->
                                            coroutineScope.launch { firestoreRepository.verifyCompany(cId) }
                                        },
                                        onApproveMachine = { mId, app ->
                                            coroutineScope.launch { firestoreRepository.updateMachineApproval(mId, app) }
                                        },
                                        onProcessRefund = { txId ->
                                            coroutineScope.launch { firestoreRepository.processPaymentRefund(txId) }
                                        },
                                        onSendNotification = { grp, ttl, msg ->
                                            coroutineScope.launch { firestoreRepository.sendPushNotificationToGroup(grp, ttl, msg) }
                                        },
                                        onReplyTicket = { tId, text ->
                                            coroutineScope.launch { firestoreRepository.replySupportTicket(tId, text) }
                                        },
                                        onUpdateSettings = { setts ->
                                            coroutineScope.launch { firestoreRepository.updateSystemSettings(setts) }
                                        }
                                    )

                                    ScreenTab.USER_PANEL -> when (currentRole) {
                                        UserRole.MACHINE_OWNER -> OwnerPanelScreen(
                                            country = currentCountry,
                                            machines = machineryList,
                                            bookings = bookingsList,
                                            firestoreRepository = firestoreRepository,
                                            onToggleAvailability = { id, isAvail ->
                                                machineryList = machineryList.map {
                                                    if (it.id == id) it.copy(isAvailable = isAvail) else it
                                                }
                                            },
                                            onAddMachine = { newM ->
                                                machineryList = listOf(newM) + machineryList
                                            },
                                            onUpdateMachine = { updatedM ->
                                                machineryList = machineryList.map { if (it.id == updatedM.id) updatedM else it }
                                            },
                                            onDeleteMachine = { deletedId ->
                                                machineryList = machineryList.filter { it.id != deletedId }
                                            }
                                        )
                                        UserRole.ADMINISTRATOR -> AdminPanelScreen(
                                            country = currentCountry
                                        )
                                        else -> WalletScreen(
                                            country = currentCountry,
                                            balance = walletBalance,
                                            firestoreRepository = firestoreRepository,
                                            onDeposit = { amt -> roadRentRepository.depositWallet(amt) },
                                            onWithdraw = { amt -> roadRentRepository.withdrawWallet(amt) }
                                        )
                                    }

                                    ScreenTab.PROFILE -> UserProfileScreen(
                                        currentCountry = currentCountry,
                                        currentLanguage = currentLanguage,
                                        isDarkTheme = isDarkTheme,
                                        firestoreRepository = firestoreRepository,
                                        onSelectCountry = { c -> roadRentRepository.selectCountry(c) },
                                        onSelectLanguage = { l -> roadRentRepository.selectLanguage(l) },
                                        onToggleDarkTheme = { isDarkTheme = !isDarkTheme },
                                        onSwitchRole = { role -> roadRentRepository.setUserRole(role) },
                                        onNavigateToRolePanel = { role ->
                                            roadRentRepository.setUserRole(role)
                                            currentTab = ScreenTab.USER_PANEL
                                        },
                                        onLogout = {
                                            authState = AppAuthState.AUTH
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
