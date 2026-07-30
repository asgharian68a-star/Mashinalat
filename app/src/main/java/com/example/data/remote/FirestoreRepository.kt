package com.example.data.remote

import com.example.data.model.Machine
import com.example.data.model.MachineCategory
import com.example.data.model.MachineCondition
import com.example.data.model.ListingType
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.OwnerReview
import com.example.data.model.OwnerNotification
import com.example.data.model.OwnerEarningsSummary
import com.example.data.model.Booking
import com.example.data.model.CouponCode
import com.example.data.model.CustomerNotificationLog
import com.example.data.model.MachineReport
import com.example.data.model.WalletTransaction
import com.example.data.model.FinancialTransaction
import com.example.data.model.EscrowHold
import com.example.data.model.FinancialDispute
import com.example.data.model.DigitalContract
import com.example.data.model.FinancialInvoice
import com.example.data.model.PaymentMethodType
import com.example.data.model.OnlineGatewayProvider
import com.example.data.model.WorkerCategory
import com.example.data.model.HireDurationType
import com.example.data.model.WorkerReview
import com.example.data.model.WorkerProfile
import com.example.data.model.DigitalWorkContract
import com.example.data.model.GpsAttendanceLog
import com.example.data.model.TimesheetEntry
import com.example.data.model.PayrollSummary
import com.example.data.model.WorkerChatMessage
import com.example.data.model.MaterialCategory
import com.example.data.model.MaterialOfferType
import com.example.data.model.MaterialReview
import com.example.data.model.MaterialProduct
import com.example.data.model.MaterialCartItem
import com.example.data.model.RFQRequest
import com.example.data.model.MaterialOrder
import com.example.data.model.MaintenanceCategory
import com.example.data.model.MaintenanceSparePartCategory
import com.example.data.model.MaintenanceTransportType
import com.example.data.model.ServiceProvider
import com.example.data.model.MaintenanceServiceRecord
import com.example.data.model.TransportBooking
import com.example.data.model.AiDiagnosisResult
import com.example.data.model.ProjectType
import com.example.data.model.ProjectStatus
import com.example.data.model.ProjectWorkerRole
import com.example.data.model.ProjectMaterialType
import com.example.data.model.ConstructionProject
import com.example.data.model.ProjectDailyReport
import com.example.data.model.ProjectMachineAssignment
import com.example.data.model.ProjectWorkerAssignment
import com.example.data.model.ProjectMaterialStock
import com.example.data.model.ProjectTaskSchedule
import com.example.data.model.ProjectDocument
import com.example.data.model.AiProjectInsight
import com.example.data.model.UserAccountStatus
import com.example.data.model.SystemUser
import com.example.data.model.CompanyProfile
import com.example.data.model.AdminPaymentTransaction
import com.example.data.model.SupportTicket
import com.example.data.model.AuditLogEntry
import com.example.data.model.AdminSystemSettings
import com.example.data.model.ChatRoom
import com.example.data.model.ChatMessage
import com.example.data.model.CallLog
import com.example.data.model.AppNotification
import com.example.data.model.AppAnnouncement
import com.example.data.model.UserOnlineStatus
import com.example.data.model.MessageType
import com.example.data.model.MessageDeliveryStatus
import com.example.data.model.CallType
import com.example.data.model.CallStatus
import com.example.data.model.UserPresence
import com.example.data.model.NotificationCategory
import com.example.data.model.AdminBanner
import com.example.data.model.AdminNewsItem
import com.example.data.model.FinancialExpense
import com.example.data.model.ExpenseCategory
import com.example.data.model.PayrollRecord
import com.example.data.model.ProjectBudget
import com.example.data.model.PlatformCommissionRecord
import com.example.data.model.FinancialReminder
import com.example.data.model.WalletType
import com.example.data.model.InvoiceCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class FirestoreRepository {

    private val _firestoreMachines = MutableStateFlow<List<Machine>>(emptyList())
    val firestoreMachines: StateFlow<List<Machine>> = _firestoreMachines.asStateFlow()

    private val _currentUserProfile = MutableStateFlow(UserProfile())
    val currentUserProfile: StateFlow<UserProfile> = _currentUserProfile.asStateFlow()

    private val _ownerEarnings = MutableStateFlow(OwnerEarningsSummary())
    val ownerEarnings: StateFlow<OwnerEarningsSummary> = _ownerEarnings.asStateFlow()

    private val _customerWalletBalance = MutableStateFlow(12500.0)
    val customerWalletBalance: StateFlow<Double> = _customerWalletBalance.asStateFlow()

    private val _pendingWalletBalance = MutableStateFlow(3200.0)
    val pendingWalletBalance: StateFlow<Double> = _pendingWalletBalance.asStateFlow()

    private val _financialTransactions = MutableStateFlow<List<FinancialTransaction>>(
        listOf(
            FinancialTransaction("ft1", "Deposit via Stripe Gateway", 15000.0, "DEPOSIT", "Online Payment Gateway (Stripe)", "2026-07-01 10:30", "COMPLETED", "STR-991240"),
            FinancialTransaction("ft2", "CAT 320D Rental Escrow Guarantee", 1550.0, "RENTAL_ESCROW_HOLD", "RoadRent Wallet", "2026-07-10 14:15", "HELD_IN_ESCROW", "ESC-2026-881"),
            FinancialTransaction("ft3", "Komatsu Wheel Loader Escrow Release", 1800.0, "ESCROW_RELEASE", "RoadRent Wallet", "2026-07-22 09:00", "COMPLETED", "ESC-2026-449"),
            FinancialTransaction("ft4", "Bank Wire Payout Withdrawal", -2000.0, "WITHDRAWAL", "Direct Bank Wire / IBAN", "2026-07-25 16:45", "COMPLETED", "BNK-771203")
        )
    )
    val financialTransactions: StateFlow<List<FinancialTransaction>> = _financialTransactions.asStateFlow()

    private val _escrowHolds = MutableStateFlow<List<EscrowHold>>(
        listOf(
            EscrowHold("esc1", "b1", "CAT 320D Hydraulic Excavator", "Mohammad Rahimi", "RoadRent Heavy Partner", 1250.0, 300.0, "HELD", "2026-07-28"),
            EscrowHold("esc2", "b2", "Komatsu WA380 Wheel Loader", "Mohammad Rahimi", "Global Heavy Fleet Ltd", 1800.0, 300.0, "RELEASED_TO_OWNER", "2026-07-22")
        )
    )
    val escrowHolds: StateFlow<List<EscrowHold>> = _escrowHolds.asStateFlow()

    private val _financialDisputes = MutableStateFlow<List<FinancialDispute>>(
        listOf(
            FinancialDispute("disp1", "b2", "Komatsu WA380 Wheel Loader", "Mohammad Rahimi", "Minor hydraulic oil leak during day 2 of rental.", 300.0, "RESOLVED_REFUND", "2026-07-24", "Owner agreed to refund $50 inspection deduction.")
        )
    )
    val financialDisputes: StateFlow<List<FinancialDispute>> = _financialDisputes.asStateFlow()

    private val _digitalContracts = MutableStateFlow<List<DigitalContract>>(
        listOf(
            DigitalContract(
                id = "cnt1",
                bookingId = "b1",
                machineTitle = "CAT 320D Hydraulic Excavator",
                serialNumber = "CAT-320D-2024-X891",
                customerName = "Mohammad Rahimi",
                ownerName = "RoadRent Heavy Partner",
                startDate = "2026-08-01",
                endDate = "2026-08-06",
                dailyRate = 250.0,
                rentalDays = 5,
                vatPercent = 9.0,
                totalAmount = 1550.0,
                customerSignature = "Mohammad Rahimi [Digital Auth]",
                isSignedByCustomer = true,
                isSignedByOwner = true,
                createdAt = "2026-07-28"
            )
        )
    )
    val digitalContracts: StateFlow<List<DigitalContract>> = _digitalContracts.asStateFlow()

    private val _financialInvoices = MutableStateFlow<List<FinancialInvoice>>(
        listOf(
            FinancialInvoice(
                id = "inv1",
                invoiceNumber = "INV-2026-0091",
                bookingId = "b1",
                customerName = "Mohammad Rahimi",
                billingAddress = "Tehran District 4, Site #82",
                machineTitle = "CAT 320D Hydraulic Excavator",
                rentalDays = 5,
                dailyRate = 250.0,
                baseSubtotal = 1250.0,
                vatPercent = 9.0,
                vatAmount = 112.5,
                securityDeposit = 300.0,
                totalAmount = 1662.5,
                paymentMethod = "RoadRent Wallet",
                status = "PAID",
                issueDate = "2026-07-28"
            )
        )
    )
    val financialInvoices: StateFlow<List<FinancialInvoice>> = _financialInvoices.asStateFlow()

    private val _walletTransactions = MutableStateFlow<List<WalletTransaction>>(
        listOf(
            WalletTransaction("wt1", "Initial Wallet Top-Up", 15000.0, "TOP_UP", "2026-07-01"),
            WalletTransaction("wt2", "CAT 320 Excavator Booking", -2500.0, "RENTAL_PAYMENT", "2026-07-10")
        )
    )
    val walletTransactions: StateFlow<List<WalletTransaction>> = _walletTransactions.asStateFlow()

    // Module 13: Multi-Wallets & Financial Accounting StateFlows
    private val _companyWalletBalance = MutableStateFlow(84500.0)
    val companyWalletBalance: StateFlow<Double> = _companyWalletBalance.asStateFlow()

    private val _contractorWalletBalance = MutableStateFlow(42000.0)
    val contractorWalletBalance: StateFlow<Double> = _contractorWalletBalance.asStateFlow()

    private val _workerWalletBalance = MutableStateFlow(9800.0)
    val workerWalletBalance: StateFlow<Double> = _workerWalletBalance.asStateFlow()

    private val _financialExpenses = MutableStateFlow<List<FinancialExpense>>(
        listOf(
            FinancialExpense("exp1", "Heavy Machinery Diesel Refueling", ExpenseCategory.FUEL, 1850.0, "2026-07-28", "PetroSite Refuel", true, "EXP-9821"),
            FinancialExpense("exp2", "Excavator Hydraulic Hose Repair", ExpenseCategory.REPAIRS, 420.0, "2026-07-26", "Tehran HydroParts", true, "EXP-9822"),
            FinancialExpense("exp3", "Site Operators Weekly Payroll", ExpenseCategory.SALARIES, 3600.0, "2026-07-25", "Bank Direct Transfer", true, "EXP-9823"),
            FinancialExpense("exp4", "Asphalt & Aggregate Supply", ExpenseCategory.MATERIALS, 5400.0, "2026-07-22", "National Quarry Co", true, "EXP-9824"),
            FinancialExpense("exp5", "Lowboy Heavy Transport Fee", ExpenseCategory.TRANSPORTATION, 750.0, "2026-07-20", "Express Heavy Haul", true, "EXP-9825")
        )
    )
    val financialExpenses: StateFlow<List<FinancialExpense>> = _financialExpenses.asStateFlow()

    private val _payrollRecords = MutableStateFlow<List<PayrollRecord>>(
        listOf(
            PayrollRecord("pay1", "w1", "Alireza Hosseini", "HEAVY_OPERATOR", 22, 180.0, 14.0, 1.5, 300.0, 50.0, 4578.0, true, "2026-07-25"),
            PayrollRecord("pay2", "w2", "Meysam Karimi", "SITE_SUPERVISOR", 24, 210.0, 8.0, 1.5, 500.0, 0.0, 5792.0, false, "2026-08-01"),
            PayrollRecord("pay3", "w3", "Davoud Moradi", "MECHANIC", 20, 160.0, 20.0, 1.5, 200.0, 100.0, 3780.0, false, "2026-08-01")
        )
    )
    val payrollRecords: StateFlow<List<PayrollRecord>> = _payrollRecords.asStateFlow()

    private val _projectBudgets = MutableStateFlow<List<ProjectBudget>>(
        listOf(
            ProjectBudget(
                id = "proj_fin_1",
                projectName = "Tehran North Highway Expansion - Section B",
                clientName = "Ministry of Urban Development",
                totalBudget = 150000.0,
                materialCost = 45000.0,
                fuelCost = 18000.0,
                equipmentCost = 35000.0,
                laborCost = 22000.0,
                maintenanceCost = 5000.0,
                totalActualCost = 125000.0,
                expectedProfit = 35000.0,
                actualProfit = 25000.0
            ),
            ProjectBudget(
                id = "proj_fin_2",
                projectName = "Tabriz Industrial Ring Road Paving",
                clientName = "East Azerbaijan Infrastructure Dept",
                totalBudget = 95000.0,
                materialCost = 32000.0,
                fuelCost = 11000.0,
                equipmentCost = 22000.0,
                laborCost = 14000.0,
                maintenanceCost = 3000.0,
                totalActualCost = 82000.0,
                expectedProfit = 20000.0,
                actualProfit = 13000.0
            )
        )
    )
    val projectBudgets: StateFlow<List<ProjectBudget>> = _projectBudgets.asStateFlow()

    private val _commissionRecords = MutableStateFlow<List<PlatformCommissionRecord>>(
        listOf(
            PlatformCommissionRecord("com1", "MACHINE_RENTAL", "b1", 1550.0, 10.0, 155.0, "2026-07-28"),
            PlatformCommissionRecord("com2", "WORKER_HIRING", "w1", 1100.0, 8.0, 88.0, "2026-07-25"),
            PlatformCommissionRecord("com3", "MAINTENANCE_SERVICE", "m1", 850.0, 5.0, 42.5, "2026-07-20")
        )
    )
    val commissionRecords: StateFlow<List<PlatformCommissionRecord>> = _commissionRecords.asStateFlow()

    private val _financialReminders = MutableStateFlow<List<FinancialReminder>>(
        listOf(
            FinancialReminder("rem1", "Invoice #INV-2026-0091 Due Payment", "INVOICE_DUE", "2026-08-05", 1662.5, false, true),
            FinancialReminder("rem2", "Monthly Operator Salaries Run", "SALARY_PAYMENT", "2026-08-01", 9572.0, false, true),
            FinancialReminder("rem3", "RoadRent Platform Subscription Renewal", "SUBSCRIPTION_RENEWAL", "2026-08-10", 250.0, false, false),
            FinancialReminder("rem4", "Site B Material Supplier Budget Warning", "BUDGET_WARNING", "2026-08-02", 45000.0, false, false)
        )
    )
    val financialReminders: StateFlow<List<FinancialReminder>> = _financialReminders.asStateFlow()

    // Module 7: Workforce Marketplace StateFlows
    private val _workerProfiles = MutableStateFlow<List<WorkerProfile>>(
        listOf(
            WorkerProfile(
                id = "w1",
                fullName = "Alireza Hosseini",
                category = WorkerCategory.EXCAVATOR_OPERATOR,
                phone = "+98 912 345 6789",
                city = "Tehran",
                latitude = 35.6892,
                longitude = 51.3890,
                bioResume = "Certified Senior Heavy Excavator Operator with 12 years experience in deep trenching, rock demolition, and site grading.",
                experienceYears = 12,
                hourlyRate = 25.0,
                dailyRate = 180.0,
                weeklyRate = 1100.0,
                monthlyRate = 4200.0,
                skills = listOf("Caterpillar 320/330", "GPS Trenching", "Hydraulic Hammer", "Pipe Trenching", "Slope Grading"),
                certificates = listOf("Grade 1 Heavy License", "HSE Level II Certified", "CAT Operator Master Certificate"),
                driverLicenses = listOf("Special Heavy Equipment License #8821", "Grade 1 Commercial"),
                languages = listOf("Persian", "English", "Azeri"),
                rating = 4.9,
                reviewCount = 28,
                reviews = listOf(
                    WorkerReview("Eng. Karimi", 5.0, "Outstanding precision in pipeline trenching near live gas lines.", "2026-07-15"),
                    WorkerReview("Reza Paving", 4.8, "Punctual, operates heavy excavators smoothly with low fuel consumption.", "2026-06-20")
                ),
                isAvailable = true,
                availabilityStatus = "Available Immediately"
            ),
            WorkerProfile(
                id = "w2",
                fullName = "Reza Farhadi",
                category = WorkerCategory.ASPHALT_FINISHER,
                phone = "+98 913 222 1100",
                city = "Esfahan",
                latitude = 32.6546,
                longitude = 51.6680,
                bioResume = "Master Asphalt Finisher (Maleh Kesh) with 15 years experience in highway surfacing, runway paving, and slope leveling.",
                experienceYears = 15,
                hourlyRate = 30.0,
                dailyRate = 220.0,
                weeklyRate = 1350.0,
                monthlyRate = 5000.0,
                skills = listOf("Vögele Super 1800", "Laser Screed Control", "Hot Joint Finishing", "Compaction Thermal Camera"),
                certificates = listOf("Asphalt Paving Master Diploma", "Road Construction Tech Cert"),
                driverLicenses = listOf("Special Machinery License #9910"),
                languages = listOf("Persian", "Arabic"),
                rating = 5.0,
                reviewCount = 35,
                reviews = listOf(
                    WorkerReview("Highway Corp", 5.0, "Seamless joint finishing on Tehran-Esfahan Freeway.", "2026-07-02")
                ),
                isAvailable = true,
                availabilityStatus = "Available Next Day"
            ),
            WorkerProfile(
                id = "w3",
                fullName = "Meysam Nazari",
                category = WorkerCategory.GRADER_OPERATOR,
                phone = "+98 912 777 4433",
                city = "Shiraz",
                latitude = 29.5926,
                longitude = 52.5836,
                bioResume = "Precision Motor Grader Operator specialized in sub-base crown preparation, highway embankment leveling, and ditch cutting.",
                experienceYears = 10,
                hourlyRate = 28.0,
                dailyRate = 200.0,
                weeklyRate = 1200.0,
                monthlyRate = 4500.0,
                skills = listOf("CAT 140M/160M Grader", "3D Laser Topography", "Sub-base Crown Leveling"),
                certificates = listOf("Grade 1 Heavy License", "Surveying Basics"),
                driverLicenses = listOf("Heavy Machinery Operator Pass #4412"),
                languages = listOf("Persian", "English"),
                rating = 4.8,
                reviewCount = 19,
                isAvailable = true
            ),
            WorkerProfile(
                id = "w4",
                fullName = "Farhad Taheri",
                category = WorkerCategory.CIVIL_ENGINEER,
                phone = "+98 912 888 9911",
                city = "Tehran",
                latitude = 35.7000,
                longitude = 51.4000,
                bioResume = "Senior Civil & Highway Engineer (PE) specialized in asphalt mix design, site supervision, and earthwork volume calculation.",
                experienceYears = 14,
                hourlyRate = 45.0,
                dailyRate = 320.0,
                weeklyRate = 2000.0,
                monthlyRate = 7500.0,
                skills = listOf("Civil3D", "Asphalt Marshall Test", "Project Scheduling", "Contract Claims"),
                certificates = listOf("Iranian Construction Engineers Organization (ICEO) Grade 1", "PMP Certified"),
                driverLicenses = listOf("B2 Standard License"),
                languages = listOf("Persian", "English", "German"),
                rating = 4.95,
                reviewCount = 42,
                isAvailable = true
            ),
            WorkerProfile(
                id = "w5",
                fullName = "Hassan Ghasemi",
                category = WorkerCategory.HSE_OFFICER,
                phone = "+98 915 555 3322",
                city = "Mashhad",
                latitude = 36.2972,
                longitude = 59.6067,
                bioResume = "Certified NEBOSH & OSHA Construction Safety Officer with 8 years enforcing site PPE, crane rigging safety, and hot-work permits.",
                experienceYears = 8,
                hourlyRate = 22.0,
                dailyRate = 160.0,
                weeklyRate = 950.0,
                monthlyRate = 3600.0,
                skills = listOf("NEBOSH IGC", "Hazardous Material Safety", "Crane Lift Plan Audit", "First Aid"),
                certificates = listOf("NEBOSH International General Cert", "OSHA 30-Hour Construction"),
                driverLicenses = listOf("B2 Standard License"),
                languages = listOf("Persian", "English"),
                rating = 4.7,
                reviewCount = 16,
                isAvailable = true
            )
        )
    )
    val workerProfiles: StateFlow<List<WorkerProfile>> = _workerProfiles.asStateFlow()

    private val _workContracts = MutableStateFlow<List<DigitalWorkContract>>(
        listOf(
            DigitalWorkContract(
                id = "wc1",
                workerId = "w1",
                workerName = "Alireza Hosseini",
                employerName = "RoadRent Main Site #4",
                categoryName = "Excavator Operator",
                hireDurationType = "DAILY",
                durationUnits = 5,
                ratePerUnit = 180.0,
                totalContractAmount = 900.0,
                startDate = "2026-08-01",
                endDate = "2026-08-06",
                jobsiteAddress = "Tehran Northern Highway Site B",
                employerSignature = "Site Admin [Signed]",
                workerSignature = "Alireza Hosseini [Digital Auth]",
                isSignedByEmployer = true,
                isSignedByWorker = true,
                status = "ACTIVE",
                createdAt = "2026-07-28"
            )
        )
    )
    val workContracts: StateFlow<List<DigitalWorkContract>> = _workContracts.asStateFlow()

    private val _attendanceLogs = MutableStateFlow<List<GpsAttendanceLog>>(
        listOf(
            GpsAttendanceLog("att1", "wc1", "Alireza Hosseini", "2026-07-28 07:30", "2026-07-28 16:30", 35.6892, 51.3890, 35.6895, 51.3892, "CHECKED_OUT", 9.0)
        )
    )
    val attendanceLogs: StateFlow<List<GpsAttendanceLog>> = _attendanceLogs.asStateFlow()

    private val _timesheets = MutableStateFlow<List<TimesheetEntry>>(
        listOf(
            TimesheetEntry("ts1", "w1", "Alireza Hosseini", "2026-07-28", 8.0, 1.0, "Deep trench excavation for storm drain line", true)
        )
    )
    val timesheets: StateFlow<List<TimesheetEntry>> = _timesheets.asStateFlow()

    private val _payrolls = MutableStateFlow<List<PayrollSummary>>(
        listOf(
            PayrollSummary("pr1", "w1", "Alireza Hosseini", "July 2026 Week 4", 45.0, 1000.0, 250.0, 1250.0, 80.0, 70.0, 1100.0, "PAID")
        )
    )
    val payrolls: StateFlow<List<PayrollSummary>> = _payrolls.asStateFlow()

    private val _workerChatMessages = MutableStateFlow<List<WorkerChatMessage>>(
        listOf(
            WorkerChatMessage("cm1", "Alireza Hosseini", false, "Hello! I am ready for dispatch with my CAT 320 certification.", "10:15 AM"),
            WorkerChatMessage("cm2", "Employer", true, "Great! We have a 5-day trenching job starting Monday in North Tehran.", "10:18 AM"),
            WorkerChatMessage("cm3", "Alireza Hosseini", false, "Understood. Digital work contract received and signed.", "10:20 AM")
        )
    )
    val workerChatMessages: StateFlow<List<WorkerChatMessage>> = _workerChatMessages.asStateFlow()

    // Module 8: Construction Materials Marketplace StateFlows
    private val _materialProducts = MutableStateFlow<List<MaterialProduct>>(
        listOf(
            MaterialProduct(
                id = "mat1",
                title = "Penetration Grade Bitumen 60/70",
                category = MaterialCategory.BITUMEN,
                offerTypes = listOf(MaterialOfferType.BUY, MaterialOfferType.BULK, MaterialOfferType.RFQ),
                description = "High quality refined asphalt binder 60/70 ideal for highway surface courses and heavy duty asphalt pavement.",
                specifications = mapOf("Penetration" to "60-70 dmm", "Softening Point" to "49-56 °C", "Ductility" to "> 100 cm", "Specific Gravity" to "1.01-1.06 g/cm3"),
                availableQuantity = 500.0,
                unit = "Tons",
                unitPrice = 450.0,
                bulkDiscountThreshold = 50.0,
                bulkUnitPrice = 410.0,
                deliveryTimeDays = 2,
                sellerName = "Pars Refined Bitumen Corp",
                sellerRating = 4.9,
                sellerReviewCount = 38,
                sellerCity = "Tehran",
                sellerPhone = "+98 21 8899 1100",
                sellerLat = 35.7150,
                sellerLng = 51.4150,
                reviews = listOf(
                    MaterialReview("Eng. Ahmadi", 5.0, "Excellent softening point consistency. Delivered 40 tons directly to hot mix plant.", "2026-07-20")
                )
            ),
            MaterialProduct(
                id = "mat2",
                title = "Hot Mix Asphalt (HMA 0-12mm Wearing Course)",
                category = MaterialCategory.ASPHALT,
                offerTypes = listOf(MaterialOfferType.BUY, MaterialOfferType.BULK),
                description = "Premixed hot asphalt wearing course aggregate with 5.2% bitumen content. Dispatched directly from heated asphalt batching plant.",
                specifications = mapOf("Aggregate Max Size" to "12.5 mm", "Bitumen Content" to "5.2%", "Marshall Stability" to "> 1100 kg", "Air Voids" to "4.0%"),
                availableQuantity = 1200.0,
                unit = "Tons",
                unitPrice = 65.0,
                bulkDiscountThreshold = 200.0,
                bulkUnitPrice = 58.0,
                deliveryTimeDays = 1,
                sellerName = "Tehran Highway Asphalt Plant #2",
                sellerRating = 4.8,
                sellerReviewCount = 52,
                sellerCity = "Tehran",
                sellerPhone = "+98 21 6655 4433",
                sellerLat = 35.6800,
                sellerLng = 51.3600
            ),
            MaterialProduct(
                id = "mat3",
                title = "Washed Concrete Sand (0-4mm River Aggregates)",
                category = MaterialCategory.SAND,
                offerTypes = listOf(MaterialOfferType.BUY, MaterialOfferType.BULK),
                description = "Double-washed natural river sand free of clay and organic matter. Perfect for structural concrete mixing and asphalt mortar.",
                specifications = mapOf("Fineness Modulus" to "2.6 - 2.9", "Silt Content" to "< 1.5%", "Moisture" to "3.2%"),
                availableQuantity = 3500.0,
                unit = "Tons",
                unitPrice = 18.0,
                bulkDiscountThreshold = 300.0,
                bulkUnitPrice = 15.0,
                deliveryTimeDays = 1,
                sellerName = "Alborz Sand & Gravel Quarry",
                sellerRating = 4.7,
                sellerReviewCount = 29,
                sellerCity = "Karaj",
                sellerPhone = "+98 26 3322 1100",
                sellerLat = 35.8300,
                sellerLng = 50.9900
            ),
            MaterialProduct(
                id = "mat4",
                title = "Crushed Stone Sub-Base Aggregate (0-40mm)",
                category = MaterialCategory.CRUSHED_STONE,
                offerTypes = listOf(MaterialOfferType.BUY, MaterialOfferType.BULK),
                description = "High CBR crushed dolomite stone aggregate for road foundation base course and heavy load pavement sub-base.",
                specifications = mapOf("CBR Ratio" to "> 80%", "Los Angeles Abrasion" to "< 24%", "Max Size" to "40 mm"),
                availableQuantity = 5000.0,
                unit = "Tons",
                unitPrice = 14.0,
                bulkDiscountThreshold = 500.0,
                bulkUnitPrice = 11.5,
                deliveryTimeDays = 1,
                sellerName = "Central Mountain Quarry",
                sellerRating = 4.85,
                sellerReviewCount = 44,
                sellerCity = "Esfahan",
                sellerPhone = "+98 31 3220 5500",
                sellerLat = 32.6500,
                sellerLng = 51.6700
            ),
            MaterialProduct(
                id = "mat5",
                title = "Deformed Steel Rebar Grade 60 (16mm & 20mm)",
                category = MaterialCategory.REBAR,
                offerTypes = listOf(MaterialOfferType.BUY, MaterialOfferType.BULK, MaterialOfferType.RFQ),
                description = "High tensile deformed rebar ASTM A615 Grade 60 for bridge piers, culverts, and heavy concrete slabs.",
                specifications = mapOf("Yield Strength" to "420 MPa (60 ksi)", "Tensile Strength" to "620 MPa", "Standard Length" to "12 Meters"),
                availableQuantity = 800.0,
                unit = "Tons",
                unitPrice = 720.0,
                bulkDiscountThreshold = 50.0,
                bulkUnitPrice = 680.0,
                deliveryTimeDays = 2,
                sellerName = "Isfahan Steel Complex Depot",
                sellerRating = 4.95,
                sellerReviewCount = 88,
                sellerCity = "Esfahan",
                sellerPhone = "+98 31 3660 1122",
                sellerLat = 32.6200,
                sellerLng = 51.6500
            ),
            MaterialProduct(
                id = "mat6",
                title = "Concrete New Jersey Safety Barriers (3 Meter)",
                category = MaterialCategory.JERSEY_BARRIERS,
                offerTypes = listOf(MaterialOfferType.BUY, MaterialOfferType.RENT, MaterialOfferType.BULK),
                description = "Heavy reinforced precast concrete crash barriers (3m length x 1m height). Essential for highway traffic diversion & site safety.",
                specifications = mapOf("Compressive Strength" to "C35 (35 MPa)", "Length" to "3.0 M", "Weight per Unit" to "3.8 Tons"),
                availableQuantity = 150.0,
                unit = "Pieces",
                unitPrice = 280.0,
                bulkDiscountThreshold = 20.0,
                bulkUnitPrice = 245.0,
                deliveryTimeDays = 3,
                sellerName = "RoadSafe Precast Concrete Ltd",
                sellerRating = 4.9,
                sellerReviewCount = 23,
                sellerCity = "Tehran",
                sellerPhone = "+98 21 4455 9988",
                sellerLat = 35.7300,
                sellerLng = 51.3100
            ),
            MaterialProduct(
                id = "mat7",
                title = "Thermoplastic Reflective Road Marking Paint (White)",
                category = MaterialCategory.ROAD_PAINT,
                offerTypes = listOf(MaterialOfferType.BUY, MaterialOfferType.BULK),
                description = "Premixed hot-applied thermoplastic paint with 30% retroreflective glass beads for highway lane markings.",
                specifications = mapOf("Drying Time" to "< 3 Minutes", "Softening Point" to "> 105 °C", "Glass Bead Content" to "30%"),
                availableQuantity = 400.0,
                unit = "Bags (25kg)",
                unitPrice = 38.0,
                bulkDiscountThreshold = 50.0,
                bulkUnitPrice = 32.0,
                deliveryTimeDays = 2,
                sellerName = "ReflectoCoat Chemical Industries",
                sellerRating = 4.75,
                sellerReviewCount = 17,
                sellerCity = "Shiraz",
                sellerPhone = "+98 71 3770 2211",
                sellerLat = 29.6000,
                sellerLng = 52.5300
            ),
            MaterialProduct(
                id = "mat8",
                title = "Biaxial Soil Stabilization Geogrid (40/40 kN)",
                category = MaterialCategory.GEOGRID,
                offerTypes = listOf(MaterialOfferType.BUY, MaterialOfferType.BULK),
                description = "High modulus polypropylene biaxial geogrid for subgrade stabilization and soft soil base reinforcement under heavy truck roads.",
                specifications = mapOf("Tensile Strength" to "40 x 40 kN/m", "Aperture Size" to "40 x 40 mm", "Roll Size" to "3.95m x 50m"),
                availableQuantity = 120.0,
                unit = "Rolls (197.5 sqm)",
                unitPrice = 320.0,
                bulkDiscountThreshold = 10.0,
                bulkUnitPrice = 285.0,
                deliveryTimeDays = 2,
                sellerName = "GeoSynthetics Iran Distributors",
                sellerRating = 4.85,
                sellerReviewCount = 31,
                sellerCity = "Tehran",
                sellerPhone = "+98 21 8833 4411",
                sellerLat = 35.7400,
                sellerLng = 51.4200
            )
        )
    )
    val materialProducts: StateFlow<List<MaterialProduct>> = _materialProducts.asStateFlow()

    private val _materialWishlist = MutableStateFlow<Set<String>>(setOf("mat1", "mat6"))
    val materialWishlist: StateFlow<Set<String>> = _materialWishlist.asStateFlow()

    private val _materialCart = MutableStateFlow<List<MaterialCartItem>>(
        listOf(
            MaterialCartItem(_materialProducts.value[0], 10.0, MaterialOfferType.BUY)
        )
    )
    val materialCart: StateFlow<List<MaterialCartItem>> = _materialCart.asStateFlow()

    private val _rfqRequests = MutableStateFlow<List<RFQRequest>>(
        listOf(
            RFQRequest("rfq1", "Eng. Mohammad Rahimi", "+98 912 111 2233", MaterialCategory.BITUMEN, 150.0, "Tons", 400.0, "Tehran", "Need delivery within 5 days for North Highway Paving Project Phase 2", "QUOTED", "2026-07-25")
        )
    )
    val rfqRequests: StateFlow<List<RFQRequest>> = _rfqRequests.asStateFlow()

    private val _materialOrders = MutableStateFlow<List<MaterialOrder>>(
        listOf(
            MaterialOrder(
                id = "mo1",
                orderNumber = "ORD-2026-9921",
                items = listOf(MaterialCartItem(_materialProducts.value[0], 20.0, MaterialOfferType.BUY)),
                subtotal = 9000.0,
                discountAmount = 900.0,
                totalAmount = 8100.0,
                paymentMethod = "RoadRent Wallet",
                jobsiteAddress = "Tehran Northern Expressway Site #3",
                languageUsed = "Persian",
                status = "IN_TRANSIT",
                deliveryDriverName = "Reza Maleki (Volvo Tanker #44-B)",
                trackingLat = 35.7050,
                trackingLng = 51.4050,
                estimatedArrival = "1.5 Hours",
                createdAt = "2026-07-29 08:30"
            )
        )
    )
    val materialOrders: StateFlow<List<MaterialOrder>> = _materialOrders.asStateFlow()

    // Module 9: Maintenance & Logistics StateFlows
    private val _serviceProviders = MutableStateFlow<List<ServiceProvider>>(
        listOf(
            ServiceProvider("sp1", "Alborz Heavy Mobile Hydraulic Tech", MaintenanceCategory.HYDRAULIC_REPAIR, 4.9, 58, "+98 912 444 5566", "Tehran", true, 3.5, 35.7300, 51.4100),
            ServiceProvider("sp2", "Tehran Diesel Engine Overhaul Workshop", MaintenanceCategory.ENGINE_REPAIR, 4.85, 74, "+98 21 6677 8899", "Tehran", true, 5.2, 35.6900, 51.3700),
            ServiceProvider("sp3", "QuickResponse Mobile Field Welding", MaintenanceCategory.WELDING, 4.75, 31, "+98 912 111 9988", "Karaj", true, 8.0, 35.8200, 50.9800),
            ServiceProvider("sp4", "Persian Gulf Heavy Tire & Track Mobile Unit", MaintenanceCategory.TIRE_REPAIR, 4.9, 46, "+98 912 888 7766", "Tehran", true, 2.8, 35.7100, 51.4300),
            ServiceProvider("sp5", "RoadRent Mobile Diesel Refueling Tanker #12", MaintenanceCategory.FUEL_DELIVERY, 5.0, 112, "+98 912 000 1122", "Tehran", true, 1.5, 35.7050, 51.4050)
        )
    )
    val serviceProviders: StateFlow<List<ServiceProvider>> = _serviceProviders.asStateFlow()

    private val _maintenanceServiceRecords = MutableStateFlow<List<MaintenanceServiceRecord>>(
        listOf(
            MaintenanceServiceRecord(
                id = "msr1",
                machineName = "CAT 320D Hydraulic Excavator",
                machineSerial = "CAT320D-2023-8891",
                serviceType = "500-Hour Scheduled Preventive Maintenance",
                date = "2026-07-20",
                operatingHours = 2450,
                technicianName = "Master Mechanic Reza Ghasemi",
                cost = 420.0,
                reportNotes = "Replaced main hydraulic oil filter, engine oil filter, 15W40 Cat DEO oil flush. Track tensioners greased.",
                partsReplaced = listOf("Hydraulic Return Filter (P/N 1R-0716)", "Engine Oil Filter 1R-1808", "20L Diesel Engine Oil 15W-40"),
                status = "COMPLETED"
            )
        )
    )
    val maintenanceServiceRecords: StateFlow<List<MaintenanceServiceRecord>> = _maintenanceServiceRecords.asStateFlow()

    private val _transportBookings = MutableStateFlow<List<TransportBooking>>(
        listOf(
            TransportBooking(
                id = "tb1",
                bookingNumber = "TRP-2026-4410",
                machineName = "Komatsu D155A Bulldozer (40 Tons)",
                transportType = MaintenanceTransportType.LOWBED_TRAILER,
                pickupLocation = "Karaj Quarry Depot",
                destinationLocation = "Tehran South Freeway Site Phase 1",
                distanceKm = 48.0,
                estimatedCost = 408.0,
                driverName = "Saeed Kazemi (Volvo FH16 750 Lowbed)",
                driverPhone = "+98 912 333 4455",
                currentLat = 35.7150,
                currentLng = 51.3850,
                eta = "35 Mins",
                status = "IN_TRANSIT",
                createdAt = "2026-07-29 09:15"
            )
        )
    )
    val transportBookings: StateFlow<List<TransportBooking>> = _transportBookings.asStateFlow()

    // Module 10: Road Construction Project Management StateFlows
    private val _projects = MutableStateFlow<List<ConstructionProject>>(
        listOf(
            ConstructionProject(
                id = "proj1",
                name = "Tehran-Pardis Highway Expansion Phase 3",
                client = "Ministry of Roads & Urban Development",
                contractor = "Khatam Road Construction Co.",
                location = "Tehran - Pardis Freeway Km 12-28",
                lat = 35.7400,
                lng = 51.5200,
                type = ProjectType.HIGHWAY_CONSTRUCTION,
                startDate = "2026-03-15",
                endDate = "2026-11-30",
                status = ProjectStatus.ACTIVE,
                progressPercent = 58.5f,
                totalBudget = 2500000.0,
                spentBudget = 1420000.0,
                activeMachinesCount = 18,
                activeWorkersCount = 42
            ),
            ConstructionProject(
                id = "proj2",
                name = "Karaj Ring Road Heavy Asphalt Paving",
                client = "Karaj Municipality Roads Dept",
                contractor = "Alborz Infrastructure Construction Ltd",
                location = "Karaj Northern Bypass Expressway",
                lat = 35.8300,
                lng = 50.9900,
                type = ProjectType.ASPHALT_PAVING,
                startDate = "2026-05-01",
                endDate = "2026-09-15",
                status = ProjectStatus.ACTIVE,
                progressPercent = 72.0f,
                totalBudget = 850000.0,
                spentBudget = 590000.0,
                activeMachinesCount = 10,
                activeWorkersCount = 22
            )
        )
    )
    val projects: StateFlow<List<ConstructionProject>> = _projects.asStateFlow()

    private val _projectDailyReports = MutableStateFlow<List<ProjectDailyReport>>(
        listOf(
            ProjectDailyReport(
                id = "pdr1",
                projectId = "proj1",
                date = "2026-07-28",
                workDescription = "Laid 450 Tons of SMA Asphalt Binder Course from Km 14+200 to 15+800. Heavy pneumatic rolling completed.",
                completedTasks = "Sub-base leveling (1.6 km), Tack coat spraying (12,000 m²), Final compaction.",
                progressPercentageDelta = 1.4f,
                workingHours = 10.5f,
                weatherCondition = "Clear & Warm 34°C",
                projectProblems = "Minor 30-min delay due to bitumen delivery truck traffic.",
                supervisorNotes = "Density test samples sent to lab. Density index achieved 99.1%. Approved for next lift.",
                imageCount = 6,
                videoCount = 2
            )
        )
    )
    val projectDailyReports: StateFlow<List<ProjectDailyReport>> = _projectDailyReports.asStateFlow()

    private val _projectMachines = MutableStateFlow<List<ProjectMachineAssignment>>(
        listOf(
            ProjectMachineAssignment("pm1", "proj1", "Vögele Super 1800-3 Tracked Finisher", "Asphalt Finisher", "Hamid Ghasemi", 185.0f, 1420.0f, 450.0, 83250.0, "OPERATIONAL"),
            ProjectMachineAssignment("pm2", "proj1", "HAMM HD 90 VV Heavy Tandem Steel Roller", "Steel Roller", "Ali Rezaei", 210.0f, 980.0f, 280.0, 58800.0, "OPERATIONAL"),
            ProjectMachineAssignment("pm3", "proj1", "CAT 140K Motor Grader (12ft Blade)", "Grader", "Morteza Moradi", 195.0f, 1310.0f, 320.0, 62400.0, "OPERATIONAL"),
            ProjectMachineAssignment("pm4", "proj1", "Komatsu PC300-8 Excavator", "Excavator", "Davood Tehrani", 240.0f, 2100.0f, 380.0, 91200.0, "NEEDS_SERVICE")
        )
    )
    val projectMachines: StateFlow<List<ProjectMachineAssignment>> = _projectMachines.asStateFlow()

    private val _projectWorkers = MutableStateFlow<List<ProjectWorkerAssignment>>(
        listOf(
            ProjectWorkerAssignment("pw1", "proj1", "Eng. Arash Kaviani", ProjectWorkerRole.SITE_ENGINEER, 85, 120.0, 10200.0, 4.9f),
            ProjectWorkerAssignment("pw2", "proj1", "Bahman Shahidi", ProjectWorkerRole.PROJECT_SUPERVISOR, 90, 100.0, 9000.0, 4.9f),
            ProjectWorkerAssignment("pw3", "proj1", "Hamid Ghasemi", ProjectWorkerRole.FINISHER_OPERATOR, 78, 75.0, 5850.0, 4.8f),
            ProjectWorkerAssignment("pw4", "proj1", "Reza Akbari", ProjectWorkerRole.ASPHALT_WORKER, 82, 50.0, 4100.0, 4.7f)
        )
    )
    val projectWorkers: StateFlow<List<ProjectWorkerAssignment>> = _projectWorkers.asStateFlow()

    private val _projectMaterials = MutableStateFlow<List<ProjectMaterialStock>>(
        listOf(
            ProjectMaterialStock("pmt1", "proj1", ProjectMaterialType.ASPHALT, 12500.0f, 450.0f, 3800.0f, "Tehran Asphalt Plant #2", 65.0, 812500.0),
            ProjectMaterialStock("pmt2", "proj1", ProjectMaterialType.BITUMEN, 45000.0f, 1200.0f, 14500.0f, "Pasargad Oil Refinery", 1.2, 54000.0),
            ProjectMaterialStock("pmt3", "proj1", ProjectMaterialType.FUEL, 28000.0f, 850.0f, 9200.0f, "National Diesel Logistics", 0.9, 25200.0)
        )
    )
    val projectMaterials: StateFlow<List<ProjectMaterialStock>> = _projectMaterials.asStateFlow()

    private val _projectTasks = MutableStateFlow<List<ProjectTaskSchedule>>(
        listOf(
            ProjectTaskSchedule("pt1", "proj1", "Sub-Grade Excavation & Compaction", "Earthwork Crew #1", "2026-03-15", "2026-05-30", "COMPLETED", 100.0f),
            ProjectTaskSchedule("pt2", "proj1", "Crushed Base Material Laying", "Grader & Roller Team", "2026-05-15", "2026-07-15", "COMPLETED", 100.0f),
            ProjectTaskSchedule("pt3", "proj1", "Binder Asphalt Course Paving", "Asphalt Finisher Crew", "2026-07-01", "2026-09-15", "IN_PROGRESS", 62.0f),
            ProjectTaskSchedule("pt4", "proj1", "Wearing Course & Surface Marking", "Specialized Marking Team", "2026-09-10", "2026-11-15", "NOT_STARTED", 0.0f)
        )
    )
    val projectTasks: StateFlow<List<ProjectTaskSchedule>> = _projectTasks.asStateFlow()

    private val _projectDocuments = MutableStateFlow<List<ProjectDocument>>(
        listOf(
            ProjectDocument("doc1", "proj1", "Main Ministry Contract & Bill of Quantities", "CONTRACT", "2026-03-10", 12.4),
            ProjectDocument("doc2", "proj1", "Geotechnical Soil & Compaction Lab Test Results", "TECHNICAL_DRAWING", "2026-04-02", 4.8),
            ProjectDocument("doc3", "proj1", "Environmental & Local Municipal Traffic Permit", "PERMIT", "2026-03-12", 2.1)
        )
    )
    val projectDocuments: StateFlow<List<ProjectDocument>> = _projectDocuments.asStateFlow()

    // Module 11: Admin Dashboard & User Management StateFlows
    private val _adminUsers = MutableStateFlow<List<SystemUser>>(
        listOf(
            SystemUser("u1", "Alireza Rahimi", "alireza@khatam-road.ir", "+98 912 111 2233", UserRole.CONTRACTOR, UserAccountStatus.ACTIVE, true, "2026-01-10", "2026-07-29 09:12", 4.9f, 15400.0, 32),
            SystemUser("u2", "Hamid Ghasemi", "hamid.operator@gmail.com", "+98 935 444 5566", UserRole.OPERATOR, UserAccountStatus.ACTIVE, true, "2026-02-14", "2026-07-28 14:30", 4.8f, 3200.0, 19),
            SystemUser("u3", "Aria Heavy Machinery Co.", "contact@ariamachinery.com", "+98 21 8899 0011", UserRole.COMPANY, UserAccountStatus.ACTIVE, true, "2025-11-20", "2026-07-29 08:45", 5.0f, 48500.0, 84),
            SystemUser("u4", "Saeed Moradi", "saeed.parts@yahoo.com", "+98 912 777 8899", UserRole.SPARE_PARTS_SELLER, UserAccountStatus.PENDING_VERIFICATION, false, "2026-07-25", "2026-07-25 11:00", 4.2f, 450.0, 2),
            SystemUser("u5", "Reza Akbari", "reza.worker@gmail.com", "+98 919 222 3344", UserRole.WORKER, UserAccountStatus.SUSPENDED, false, "2026-04-05", "2026-07-20 16:10", 3.9f, 120.0, 5),
            SystemUser("u6", "System Super Admin", "admin@roadrent.io", "+98 21 4400 1122", UserRole.ADMINISTRATOR, UserAccountStatus.ACTIVE, true, "2025-09-01", "2026-07-29 10:00", 5.0f, 99000.0, 150)
        )
    )
    val adminUsers: StateFlow<List<SystemUser>> = _adminUsers.asStateFlow()

    private val _adminCompanies = MutableStateFlow<List<CompanyProfile>>(
        listOf(
            CompanyProfile("c1", "Khatam Road Infrastructure Corp", "REG-884920", "Eng. Mahmoudi", 4.9f, true, 5, 24, 65, 12),
            CompanyProfile("c2", "Alborz Heavy Paving Ltd", "REG-771924", "Hassan Karimi", 4.8f, true, 3, 14, 38, 8),
            CompanyProfile("c3", "Caspian Transport & Lowbed Co", "REG-663810", "Mehdi Ghasemi", 4.7f, false, 2, 9, 18, 5)
        )
    )
    val adminCompanies: StateFlow<List<CompanyProfile>> = _adminCompanies.asStateFlow()

    private val _adminPayments = MutableStateFlow<List<AdminPaymentTransaction>>(
        listOf(
            AdminPaymentTransaction("tx101", "u1", "Alireza Rahimi", "RENTAL_PAYMENT", 4500.0, "COMPLETED", "2026-07-29 08:30"),
            AdminPaymentTransaction("tx102", "u3", "Aria Heavy Machinery Co.", "COMMISSION_PAYOUT", 1250.0, "COMPLETED", "2026-07-28 17:15"),
            AdminPaymentTransaction("tx103", "u2", "Hamid Ghasemi", "WITHDRAWAL", 800.0, "PENDING", "2026-07-29 09:40")
        )
    )
    val adminPayments: StateFlow<List<AdminPaymentTransaction>> = _adminPayments.asStateFlow()

    private val _adminSupportTickets = MutableStateFlow<List<SupportTicket>>(
        listOf(
            SupportTicket("st1", "TCK-8921", "Hamid Ghasemi", "Operator", "Delayed Daily Rental Payout for Vögele Finisher", "PAYMENT", "HIGH", "OPEN", "2026-07-29 07:45", 2),
            SupportTicket("st2", "TCK-8890", "Alireza Rahimi", "Contractor", "Need additional lowbed transport for CAT 140K Grader", "RENTAL", "MEDIUM", "IN_PROGRESS", "2026-07-28 15:20", 4),
            SupportTicket("st3", "TCK-8750", "Saeed Moradi", "Spare Parts Vendor", "Company document verification stuck in queue", "TECHNICAL", "LOW", "RESOLVED", "2026-07-27 10:15", 3)
        )
    )
    val adminSupportTickets: StateFlow<List<SupportTicket>> = _adminSupportTickets.asStateFlow()

    private val _adminAuditLogs = MutableStateFlow<List<AuditLogEntry>>(
        listOf(
            AuditLogEntry("log1", "Admin Super", "VERIFIED_USER_DOCUMENT", "User: Saeed Moradi (u4)", "2026-07-29 09:15"),
            AuditLogEntry("log2", "Admin Super", "APPROVED_RENTAL_BOOKING", "Booking ID: BK-1004", "2026-07-28 14:10"),
            AuditLogEntry("log3", "Admin Super", "UPDATED_PLATFORM_COMMISSION", "Commission set to 5.0%", "2026-07-27 11:30")
        )
    )
    val adminAuditLogs: StateFlow<List<AuditLogEntry>> = _adminAuditLogs.asStateFlow()

    private val _adminBanners = MutableStateFlow<List<AdminBanner>>(
        listOf(
            AdminBanner("b1", "Summer Heavy Fleet Discount - Up to 15% off Lowbed Transport", "https://example.com/banner1.jpg", "MACHINES", true),
            AdminBanner("b2", "RoadRent AI Project Manager 2.0 Now Live", "https://example.com/banner2.jpg", "PROJECTS", true)
        )
    )
    val adminBanners: StateFlow<List<AdminBanner>> = _adminBanners.asStateFlow()

    private val _adminNews = MutableStateFlow<List<AdminNewsItem>>(
        listOf(
            AdminNewsItem("n1", "New Road Paving Guidelines Issued by Ministry of Infrastructure", "ANNOUNCEMENT", "2026-07-25", 1890),
            AdminNewsItem("n2", "RoadRent Fleet Expansion: 50+ New Vögele Finishers Added", "FLEET_UPDATE", "2026-07-20", 2410)
        )
    )
    val adminNews: StateFlow<List<AdminNewsItem>> = _adminNews.asStateFlow()

    private val _adminSettings = MutableStateFlow(AdminSystemSettings())
    val adminSettings: StateFlow<AdminSystemSettings> = _adminSettings.asStateFlow()

    private val _customerBookings = MutableStateFlow<List<Booking>>(
        listOf(
            Booking(
                id = "b1",
                machineId = "m1",
                machineTitle = "CAT 320D Hydraulic Excavator",
                rentalType = "Daily",
                startDate = "2026-08-01",
                endDate = "2026-08-06",
                totalCost = 1250.0,
                currency = "USD",
                customerName = "Mohammad Rahimi",
                status = "CONFIRMED",
                gpsLat = 35.6892,
                gpsLng = 51.3890
            ),
            Booking(
                id = "b2",
                machineId = "m2",
                machineTitle = "Komatsu WA380 Wheel Loader",
                rentalType = "Weekly",
                startDate = "2026-07-15",
                endDate = "2026-07-22",
                totalCost = 1800.0,
                currency = "USD",
                customerName = "Mohammad Rahimi",
                status = "COMPLETED",
                gpsLat = 35.6900,
                gpsLng = 51.3900
            )
        )
    )
    val customerBookings: StateFlow<List<Booking>> = _customerBookings.asStateFlow()

    private val _customerNotifications = MutableStateFlow<List<CustomerNotificationLog>>(
        listOf(
            CustomerNotificationLog("cn1", "Booking Confirmed", "Your reservation for CAT 320D has been accepted by owner.", "PUSH", "10 mins ago"),
            CustomerNotificationLog("cn2", "SMS Alert", "Operator is en route to site Tehran District 3.", "SMS", "1 hour ago"),
            CustomerNotificationLog("cn3", "Invoice Emailed", "Official invoice #INV-9921 sentinel to your email.", "EMAIL", "1 day ago")
        )
    )
    val customerNotifications: StateFlow<List<CustomerNotificationLog>> = _customerNotifications.asStateFlow()

    private val _recentlyViewedMachineIds = MutableStateFlow<List<String>>(listOf("m1", "m2", "m3"))
    val recentlyViewedMachineIds: StateFlow<List<String>> = _recentlyViewedMachineIds.asStateFlow()

    private val _machineReports = MutableStateFlow<List<MachineReport>>(emptyList())
    val machineReports: StateFlow<List<MachineReport>> = _machineReports.asStateFlow()

    private val _availableCoupons = listOf(
        CouponCode("ROADRENT20", discountPercent = 0.20, description = "20% off heavy machinery rentals"),
        CouponCode("WELCOME10", discountPercent = 0.10, description = "10% welcome discount"),
        CouponCode("HEAVY50", fixedDiscount = 50.0, description = "$50 flat discount on weekly bookings")
    )
    val availableCoupons: List<CouponCode> get() = _availableCoupons

    private val _ownerNotifications = MutableStateFlow<List<OwnerNotification>>(
        listOf(
            OwnerNotification("n1", "New Rental Booking", "Customer Mohammad R. requested CAT 320 Excavator for 7 days.", "10 mins ago", false, "RENTAL_REQUEST"),
            OwnerNotification("n2", "Payment Received", "Escrow payout of $3,500 transferred to your wallet.", "2 hours ago", true, "PAYMENT"),
            OwnerNotification("n3", "5-Star Review Received", "Ahmad K. left a 5-star review: 'Extremely clean machine and prompt delivery!'", "1 day ago", true, "REVIEW")
        )
    )
    val ownerNotifications: StateFlow<List<OwnerNotification>> = _ownerNotifications.asStateFlow()

    private val _ownerReviews = MutableStateFlow<List<OwnerReview>>(
        listOf(
            OwnerReview("r1", "Mohammad Rahimi", "CAT 320D Hydraulic Excavator", 5.0f, "Machine was in peak mechanical condition with hydraulic breaker attachment included. Smooth rental!", "2026-07-20"),
            OwnerReview("r2", "Serdar Yilmaz", "Komatsu WA380 Wheel Loader", 4.8f, "Reliable operator provided. Fuel consumption was lower than expected.", "2026-07-15"),
            OwnerReview("r3", "Tural Aliyev", "Volvo EC220D Crawler Excavator", 5.0f, "Fast dispatch to project site in Baku. Highly recommended partner.", "2026-07-08")
        )
    )
    val ownerReviews: StateFlow<List<OwnerReview>> = _ownerReviews.asStateFlow()

    private val _isFirestoreSynced = MutableStateFlow(false)
    val isFirestoreSynced: StateFlow<Boolean> = _isFirestoreSynced.asStateFlow()

    suspend fun saveUserProfileToFirestore(profile: UserProfile): Boolean = withContext(Dispatchers.IO) {
        try {
            _currentUserProfile.value = profile
            _isFirestoreSynced.value = true
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getUserProfileFromFirestore(userId: String): UserProfile = withContext(Dispatchers.IO) {
        _currentUserProfile.value
    }

    suspend fun updateNationalIdVerificationStatus(isVerified: Boolean, idCardPhotoUrl: String? = null): Boolean = withContext(Dispatchers.IO) {
        try {
            val updated = _currentUserProfile.value.copy(
                isNationalIdVerified = isVerified,
                idCardPhotoUrl = idCardPhotoUrl ?: _currentUserProfile.value.idCardPhotoUrl
            )
            _currentUserProfile.value = updated
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateProfilePhoto(photoUrl: String): Boolean = withContext(Dispatchers.IO) {
        try {
            _currentUserProfile.value = _currentUserProfile.value.copy(profilePhotoUrl = photoUrl)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun fetchNearbyMachinesFromFirestore(
        cityQuery: String? = null,
        categoryFilter: MachineCategory? = null
    ): List<Machine> = withContext(Dispatchers.IO) {
        val all = _firestoreMachines.value
        var filtered = all

        if (!cityQuery.isNullOrBlank()) {
            filtered = filtered.filter { it.city.contains(cityQuery, ignoreCase = true) || it.countryCode.contains(cityQuery, ignoreCase = true) }
        }

        if (categoryFilter != null) {
            filtered = filtered.filter { it.category == categoryFilter }
        }

        filtered
    }

    suspend fun addMachineToFirestore(machine: Machine): Boolean = withContext(Dispatchers.IO) {
        try {
            val current = _firestoreMachines.value.toMutableList()
            current.add(0, machine)
            _firestoreMachines.value = current
            _isFirestoreSynced.value = true
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateMachineInFirestore(updatedMachine: Machine): Boolean = withContext(Dispatchers.IO) {
        try {
            val current = _firestoreMachines.value.map {
                if (it.id == updatedMachine.id) updatedMachine else it
            }
            _firestoreMachines.value = current
            _isFirestoreSynced.value = true
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteMachineFromFirestore(machineId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val current = _firestoreMachines.value.filter { it.id != machineId }
            _firestoreMachines.value = current
            _isFirestoreSynced.value = true
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun uploadFileToFirebaseStorage(fileName: String, folder: String): String = withContext(Dispatchers.IO) {
        // Simulates uploading photo, video, or document to Firebase Storage gs://roadrent-app.appspot.com/
        kotlinx.coroutines.delay(400)
        "https://firebasestorage.googleapis.com/v0/b/roadrent-app.appspot.com/o/$folder%2F$fileName?alt=media"
    }

    suspend fun withdrawOwnerEarnings(amount: Double): Boolean = withContext(Dispatchers.IO) {
        try {
            val current = _ownerEarnings.value
            if (current.availableWalletBalance >= amount) {
                _ownerEarnings.value = current.copy(
                    availableWalletBalance = current.availableWalletBalance - amount,
                    totalEarnings = current.totalEarnings - amount
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addCustomerBooking(booking: Booking): Boolean = withContext(Dispatchers.IO) {
        try {
            val current = _customerBookings.value.toMutableList()
            current.add(0, booking)
            _customerBookings.value = current

            // Generate Push, SMS, Email notifications
            val notifs = _customerNotifications.value.toMutableList()
            notifs.add(0, CustomerNotificationLog("cn_${System.currentTimeMillis()}", "Booking Request Sent", "Your request for ${booking.machineTitle} has been sent to owner.", "PUSH", "Just now"))
            notifs.add(0, CustomerNotificationLog("sms_${System.currentTimeMillis()}", "SMS Booking Confirmation", "RoadRent SMS: Booking #${booking.id.takeLast(6)} created. Total: ${booking.currency} ${booking.totalCost.toInt()}", "SMS", "Just now"))
            notifs.add(0, CustomerNotificationLog("email_${System.currentTimeMillis()}", "Invoice & Rental Contract", "RoadRent Email: Contract #${booking.id} generated & attached.", "EMAIL", "Just now"))
            _customerNotifications.value = notifs

            // Record wallet transaction if wallet used
            val transactions = _walletTransactions.value.toMutableList()
            transactions.add(0, WalletTransaction("wt_${System.currentTimeMillis()}", "Rental Payment: ${booking.machineTitle}", -booking.totalCost, "RENTAL_PAYMENT", "Just now"))
            _walletTransactions.value = transactions

            // Update wallet balance
            val updatedBal = _customerWalletBalance.value - booking.totalCost
            _customerWalletBalance.value = if (updatedBal > 0) updatedBal else 0.0

            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateCustomerBookingStatus(bookingId: String, newStatus: String): Boolean = withContext(Dispatchers.IO) {
        try {
            _customerBookings.value = _customerBookings.value.map {
                if (it.id == bookingId) it.copy(status = newStatus) else it
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun cancelCustomerBooking(bookingId: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val targetBooking = _customerBookings.value.find { it.id == bookingId }
            if (targetBooking != null) {
                _customerBookings.value = _customerBookings.value.map {
                    if (it.id == bookingId) it.copy(status = "CANCELLED") else it
                }
                // Refund 100% to customer wallet
                val refundAmt = targetBooking.totalCost
                _customerWalletBalance.value = _customerWalletBalance.value + refundAmt

                val transactions = _walletTransactions.value.toMutableList()
                transactions.add(0, WalletTransaction("wt_ref_${System.currentTimeMillis()}", "Refund: ${targetBooking.machineTitle}", refundAmt, "REFUND", "Just now"))
                _walletTransactions.value = transactions

                val notifs = _customerNotifications.value.toMutableList()
                notifs.add(0, CustomerNotificationLog("cn_can_${System.currentTimeMillis()}", "Booking Cancelled & Refunded", "Refund of ${targetBooking.currency} ${refundAmt.toInt()} added to your wallet.", "PUSH", "Just now"))
                _customerNotifications.value = notifs
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun reportMachineToAdmin(machineId: String, machineTitle: String, customerName: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val current = _machineReports.value.toMutableList()
            current.add(0, MachineReport("rep_${System.currentTimeMillis()}", machineId, machineTitle, customerName, reason, "Just now"))
            _machineReports.value = current
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addCustomerReview(review: OwnerReview): Boolean = withContext(Dispatchers.IO) {
        try {
            val current = _ownerReviews.value.toMutableList()
            current.add(0, review)
            _ownerReviews.value = current
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun topUpCustomerWallet(amount: Double): Boolean = topUpFinancialWallet(amount, "RoadRent Gateway")

    suspend fun topUpFinancialWallet(amount: Double, method: String): Boolean = withContext(Dispatchers.IO) {
        try {
            _customerWalletBalance.value = _customerWalletBalance.value + amount
            val fTxs = _financialTransactions.value.toMutableList()
            fTxs.add(0, FinancialTransaction("ft_${System.currentTimeMillis()}", "Deposit via $method", amount, "DEPOSIT", method, "Just now", "COMPLETED", "DEP-${System.currentTimeMillis().toString().takeLast(6)}"))
            _financialTransactions.value = fTxs

            val wTxs = _walletTransactions.value.toMutableList()
            wTxs.add(0, WalletTransaction("wt_top_${System.currentTimeMillis()}", "Wallet Deposit ($method)", amount, "TOP_UP", "Just now"))
            _walletTransactions.value = wTxs
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun withdrawFinancialWallet(amount: Double, bankDetails: String): Boolean = withContext(Dispatchers.IO) {
        try {
            if (_customerWalletBalance.value < amount) return@withContext false
            _customerWalletBalance.value = _customerWalletBalance.value - amount
            val fTxs = _financialTransactions.value.toMutableList()
            fTxs.add(0, FinancialTransaction("ft_${System.currentTimeMillis()}", "Bank Wire Payout ($bankDetails)", -amount, "WITHDRAWAL", "Bank Wire / IBAN", "Just now", "COMPLETED", "WTH-${System.currentTimeMillis().toString().takeLast(6)}"))
            _financialTransactions.value = fTxs
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun processBookingFinancials(booking: Booking, paymentMethodName: String, vatPercent: Double = 9.0): Boolean = withContext(Dispatchers.IO) {
        try {
            val vatAmt = booking.totalCost * (vatPercent / 100.0)
            val subtotal = booking.totalCost
            val grandTotal = subtotal + vatAmt + 300.0 // includes security deposit

            // 1. Escrow hold creation
            val escList = _escrowHolds.value.toMutableList()
            val newEsc = EscrowHold("esc_${System.currentTimeMillis()}", booking.id, booking.machineTitle, booking.customerName, "RoadRent Heavy Fleet", subtotal, 300.0, "HELD", "Just now")
            escList.add(0, newEsc)
            _escrowHolds.value = escList
            _pendingWalletBalance.value = _pendingWalletBalance.value + grandTotal

            // 2. Automatic Digital Contract generation
            val cntList = _digitalContracts.value.toMutableList()
            val newContract = DigitalContract(
                id = "cnt_${System.currentTimeMillis()}",
                bookingId = booking.id,
                machineTitle = booking.machineTitle,
                customerName = booking.customerName,
                ownerName = "RoadRent Heavy Partner",
                startDate = booking.startDate,
                endDate = booking.endDate,
                dailyRate = booking.totalCost / 5.0,
                rentalDays = 5,
                vatPercent = vatPercent,
                totalAmount = grandTotal,
                customerSignature = "${booking.customerName} [Authenticated Signature]",
                isSignedByCustomer = true,
                isSignedByOwner = true,
                createdAt = "Just now"
            )
            cntList.add(0, newContract)
            _digitalContracts.value = cntList

            // 3. Automatic Financial Invoice generation with VAT
            val invList = _financialInvoices.value.toMutableList()
            val newInvoice = FinancialInvoice(
                id = "inv_${System.currentTimeMillis()}",
                invoiceNumber = "INV-2026-${(1000..9999).random()}",
                bookingId = booking.id,
                customerName = booking.customerName,
                billingAddress = "Tehran Site #82, District 4",
                machineTitle = booking.machineTitle,
                rentalDays = 5,
                dailyRate = booking.totalCost / 5.0,
                baseSubtotal = subtotal,
                vatPercent = vatPercent,
                vatAmount = vatAmt,
                securityDeposit = 300.0,
                totalAmount = grandTotal,
                paymentMethod = paymentMethodName,
                status = "PAID",
                issueDate = "Just now"
            )
            invList.add(0, newInvoice)
            _financialInvoices.value = invList

            // 4. Financial Transaction log
            val fTxs = _financialTransactions.value.toMutableList()
            fTxs.add(0, FinancialTransaction("ft_${System.currentTimeMillis()}", "Escrow Hold: ${booking.machineTitle}", -grandTotal, "RENTAL_ESCROW_HOLD", paymentMethodName, "Just now", "HELD_IN_ESCROW", newEsc.id))
            _financialTransactions.value = fTxs

            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun releaseEscrowToOwner(escrowId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            _escrowHolds.value = _escrowHolds.value.map {
                if (it.id == escrowId) it.copy(status = "RELEASED_TO_OWNER") else it
            }
            val target = _escrowHolds.value.find { it.id == escrowId }
            if (target != null) {
                val releasedAmount = target.rentalAmount + target.securityDeposit
                _pendingWalletBalance.value = (_pendingWalletBalance.value - releasedAmount).coerceAtLeast(0.0)
                val fTxs = _financialTransactions.value.toMutableList()
                fTxs.add(0, FinancialTransaction("ft_rel_${System.currentTimeMillis()}", "Escrow Released to Owner (${target.machineTitle})", releasedAmount, "ESCROW_RELEASE", "Escrow System", "Just now", "COMPLETED", escrowId))
                _financialTransactions.value = fTxs
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun refundEscrowToCustomer(escrowId: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        try {
            _escrowHolds.value = _escrowHolds.value.map {
                if (it.id == escrowId) it.copy(status = "REFUNDED_TO_CUSTOMER") else it
            }
            val target = _escrowHolds.value.find { it.id == escrowId }
            if (target != null) {
                val refundAmt = target.rentalAmount + target.securityDeposit
                _customerWalletBalance.value = _customerWalletBalance.value + refundAmt
                _pendingWalletBalance.value = (_pendingWalletBalance.value - refundAmt).coerceAtLeast(0.0)

                val fTxs = _financialTransactions.value.toMutableList()
                fTxs.add(0, FinancialTransaction("ft_ref_${System.currentTimeMillis()}", "Escrow Refund: $reason", refundAmt, "REFUND", "Escrow System", "Just now", "COMPLETED", escrowId))
                _financialTransactions.value = fTxs
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun raiseFinancialDispute(bookingId: String, machineTitle: String, raisedBy: String, reason: String, amount: Double): Boolean = withContext(Dispatchers.IO) {
        try {
            val dispList = _financialDisputes.value.toMutableList()
            dispList.add(0, FinancialDispute("disp_${System.currentTimeMillis()}", bookingId, machineTitle, raisedBy, reason, amount, "PENDING_REVIEW", "Just now"))
            _financialDisputes.value = dispList
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun signDigitalContract(contractId: String, customerSignatureText: String): Boolean = withContext(Dispatchers.IO) {
        try {
            _digitalContracts.value = _digitalContracts.value.map {
                if (it.id == contractId) it.copy(customerSignature = customerSignatureText, isSignedByCustomer = true) else it
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun trackRecentlyViewed(machineId: String) {
        val current = _recentlyViewedMachineIds.value.toMutableList()
        current.remove(machineId)
        current.add(0, machineId)
        _recentlyViewedMachineIds.value = current.take(10)
    }

    suspend fun syncMachineToFirestore(machine: Machine): Boolean = addMachineToFirestore(machine)

    fun initializeWithFleet(initialFleet: List<Machine>) {
        if (_firestoreMachines.value.isEmpty()) {
            _firestoreMachines.value = initialFleet
            _isFirestoreSynced.value = true
        }
    }

    suspend fun createWorkContract(
        worker: WorkerProfile,
        durationType: HireDurationType,
        units: Int,
        jobsite: String,
        employerName: String = "Mohammad Rahimi"
    ): DigitalWorkContract = withContext(Dispatchers.IO) {
        val unitPrice = when (durationType) {
            HireDurationType.HOURLY -> worker.hourlyRate
            HireDurationType.DAILY -> worker.dailyRate
            HireDurationType.WEEKLY -> worker.weeklyRate
            HireDurationType.MONTHLY -> worker.monthlyRate
        }
        val total = unitPrice * units

        val newContract = DigitalWorkContract(
            id = "wc_${System.currentTimeMillis()}",
            workerId = worker.id,
            workerName = worker.fullName,
            employerName = employerName,
            categoryName = worker.category.displayName,
            hireDurationType = durationType.name,
            durationUnits = units,
            ratePerUnit = unitPrice,
            totalContractAmount = total,
            startDate = "2026-08-01",
            endDate = "2026-08-10",
            jobsiteAddress = jobsite,
            employerSignature = "$employerName [Digital Signature]",
            workerSignature = "${worker.fullName} [Digital Signature]",
            isSignedByEmployer = true,
            isSignedByWorker = true,
            status = "ACTIVE",
            createdAt = "Just now"
        )

        val contracts = _workContracts.value.toMutableList()
        contracts.add(0, newContract)
        _workContracts.value = contracts

        // Record financial escrow transaction for workforce hiring
        val fTxs = _financialTransactions.value.toMutableList()
        fTxs.add(0, FinancialTransaction("ft_wk_${System.currentTimeMillis()}", "Workforce Escrow: ${worker.fullName} (${worker.category.displayName})", -total, "RENTAL_ESCROW_HOLD", "RoadRent Wallet", "Just now", "HELD_IN_ESCROW", newContract.id))
        _financialTransactions.value = fTxs

        newContract
    }

    suspend fun recordGpsAttendance(
        contractId: String,
        workerName: String,
        lat: Double,
        lng: Double,
        isCheckIn: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val logs = _attendanceLogs.value.toMutableList()
            if (isCheckIn) {
                val newLog = GpsAttendanceLog(
                    id = "att_${System.currentTimeMillis()}",
                    contractId = contractId,
                    workerName = workerName,
                    checkInTime = "Today 08:00 AM",
                    checkInLat = lat,
                    checkInLng = lng,
                    status = "CHECKED_IN"
                )
                logs.add(0, newLog)
            } else {
                if (logs.isNotEmpty()) {
                    val head = logs[0]
                    logs[0] = head.copy(
                        checkOutTime = "Today 05:00 PM",
                        checkOutLat = lat,
                        checkOutLng = lng,
                        status = "CHECKED_OUT",
                        hoursWorked = 9.0
                    )
                }
            }
            _attendanceLogs.value = logs
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addTimesheetEntry(
        workerId: String,
        workerName: String,
        date: String,
        regHours: Double,
        otHours: Double,
        task: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val tsList = _timesheets.value.toMutableList()
            tsList.add(0, TimesheetEntry("ts_${System.currentTimeMillis()}", workerId, workerName, date, regHours, otHours, task, true))
            _timesheets.value = tsList
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun processWorkforcePayroll(
        workerId: String,
        workerName: String,
        period: String,
        grossPay: Double
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val ins = grossPay * 0.07
            val tax = grossPay * 0.05
            val net = grossPay - ins - tax
            val pyList = _payrolls.value.toMutableList()
            pyList.add(0, PayrollSummary("pr_${System.currentTimeMillis()}", workerId, workerName, period, 40.0, grossPay, 0.0, grossPay, ins, tax, net, "PAID"))
            _payrolls.value = pyList
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun sendWorkerChatMessage(text: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val msgs = _workerChatMessages.value.toMutableList()
            msgs.add(WorkerChatMessage("cm_${System.currentTimeMillis()}", "Employer", true, text, "Just now"))
            _workerChatMessages.value = msgs
            true
        } catch (e: Exception) {
            false
        }
    }

    // Material Marketplace Methods
    suspend fun toggleMaterialWishlist(productId: String) = withContext(Dispatchers.IO) {
        val currentSet = _materialWishlist.value.toMutableSet()
        if (currentSet.contains(productId)) {
            currentSet.remove(productId)
        } else {
            currentSet.add(productId)
        }
        _materialWishlist.value = currentSet
    }

    suspend fun addToMaterialCart(product: MaterialProduct, qty: Double, offerType: MaterialOfferType = MaterialOfferType.BUY) = withContext(Dispatchers.IO) {
        val currentCart = _materialCart.value.toMutableList()
        val existingIndex = currentCart.indexOfFirst { it.product.id == product.id && it.selectedOfferType == offerType }
        if (existingIndex >= 0) {
            val item = currentCart[existingIndex]
            currentCart[existingIndex] = item.copy(quantity = item.quantity + qty)
        } else {
            currentCart.add(MaterialCartItem(product, qty, offerType))
        }
        _materialCart.value = currentCart
    }

    suspend fun removeFromMaterialCart(productId: String) = withContext(Dispatchers.IO) {
        val currentCart = _materialCart.value.filter { it.product.id != productId }
        _materialCart.value = currentCart
    }

    suspend fun clearMaterialCart() = withContext(Dispatchers.IO) {
        _materialCart.value = emptyList()
    }

    suspend fun submitRFQ(rfq: RFQRequest): Boolean = withContext(Dispatchers.IO) {
        try {
            val current = _rfqRequests.value.toMutableList()
            current.add(0, rfq)
            _rfqRequests.value = current
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun placeMaterialOrder(
        items: List<MaterialCartItem>,
        subtotal: Double,
        discount: Double,
        netTotal: Double,
        paymentMethod: String,
        address: String,
        language: String
    ): MaterialOrder = withContext(Dispatchers.IO) {
        val newOrder = MaterialOrder(
            id = "mo_${System.currentTimeMillis()}",
            orderNumber = "ORD-2026-${(1000..9999).random()}",
            items = items,
            subtotal = subtotal,
            discountAmount = discount,
            totalAmount = netTotal,
            paymentMethod = paymentMethod,
            jobsiteAddress = address,
            languageUsed = language,
            status = "SUPPLIER_DISPATCHED",
            createdAt = "Just now"
        )
        val orders = _materialOrders.value.toMutableList()
        orders.add(0, newOrder)
        _materialOrders.value = orders

        // Record financial transaction in escrow/wallet
        val fTxs = _financialTransactions.value.toMutableList()
        fTxs.add(0, FinancialTransaction("ft_mat_${System.currentTimeMillis()}", "Materials Order ${newOrder.orderNumber}", -netTotal, "MATERIAL_PURCHASE", paymentMethod, "Just now", "PAID_COMPLETED", newOrder.id))
        _financialTransactions.value = fTxs

        _materialCart.value = emptyList()
        newOrder
    }

    suspend fun postMaterialForSale(product: MaterialProduct): Boolean = withContext(Dispatchers.IO) {
        try {
            val products = _materialProducts.value.toMutableList()
            products.add(0, product)
            _materialProducts.value = products
            true
        } catch (e: Exception) {
            false
        }
    }

    // Module 9: Maintenance & Logistics Methods
    suspend fun bookHeavyTransport(
        machineName: String,
        transportType: MaintenanceTransportType,
        pickup: String,
        destination: String,
        distanceKm: Double,
        cost: Double
    ): TransportBooking = withContext(Dispatchers.IO) {
        val newBooking = TransportBooking(
            id = "tb_${System.currentTimeMillis()}",
            bookingNumber = "TRP-2026-${(1000..9999).random()}",
            machineName = machineName,
            transportType = transportType,
            pickupLocation = pickup,
            destinationLocation = destination,
            distanceKm = distanceKm,
            estimatedCost = cost,
            status = "DISPATCHED",
            createdAt = "Just now"
        )
        val bookings = _transportBookings.value.toMutableList()
        bookings.add(0, newBooking)
        _transportBookings.value = bookings

        // Financial record
        val fTxs = _financialTransactions.value.toMutableList()
        fTxs.add(0, FinancialTransaction("ft_trp_${System.currentTimeMillis()}", "Transport Booking ${newBooking.bookingNumber}", -cost, "TRANSPORTATION", "RoadRent Wallet", "Just now", "PAID_COMPLETED", newBooking.id))
        _financialTransactions.value = fTxs

        newBooking
    }

    suspend fun requestEmergencyService(
        machineName: String,
        category: MaintenanceCategory,
        notes: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val newRecord = MaintenanceServiceRecord(
                id = "msr_${System.currentTimeMillis()}",
                machineName = machineName,
                machineSerial = "SN-${(100000..999999).random()}",
                serviceType = "EMERGENCY: ${category.displayName}",
                date = "Today",
                operatingHours = 2600,
                technicianName = "Dispatched Mobile Unit",
                cost = 180.0,
                reportNotes = notes.ifBlank { "Mobile response unit dispatched with diagnostics scanner and emergency tools." },
                partsReplaced = listOf("Initial Diagnostic & Service Call"),
                status = "IN_PROGRESS"
            )
            val records = _maintenanceServiceRecords.value.toMutableList()
            records.add(0, newRecord)
            _maintenanceServiceRecords.value = records
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addMaintenanceRecord(record: MaintenanceServiceRecord): Boolean = withContext(Dispatchers.IO) {
        try {
            val records = _maintenanceServiceRecords.value.toMutableList()
            records.add(0, record)
            _maintenanceServiceRecords.value = records
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun diagnoseMachineFaultWithAi(imageContext: String): AiDiagnosisResult = withContext(Dispatchers.IO) {
        val lower = imageContext.lowercase()
        if (lower.contains("hydraul") || lower.contains("leak") || lower.contains("hose")) {
            AiDiagnosisResult(
                machineModel = "CAT 320D Excavator",
                detectedFaults = listOf("High Pressure Main Boom Hose Rupture", "Hydraulic Fluid Contamination", "Low System Relief Pressure (220 bar vs 350 bar)"),
                recommendedParts = listOf("2-Wire Braided Hydraulic Hose 3/4\" (Cat P/N 243-1288)", "Main Hydraulic Oil Filter 1R-0716", "68-Grade Anti-Wear Hydraulic Fluid (20L)"),
                estimatedRepairCost = 350.0,
                estimatedRepairHours = 2.5,
                preventiveAdvice = listOf("Inspect all boom and stick flexible hoses every 250 operating hours.", "Check hydraulic oil cleanliness using inline particle counter.")
            )
        } else if (lower.contains("engin") || lower.contains("smoke") || lower.contains("overheat")) {
            AiDiagnosisResult(
                machineModel = "Komatsu D155A Dozer",
                detectedFaults = listOf("Cylinder Head Gasket Thermal Stress", "Radiator Fins Clogged with Dust", "Turbocharger Oil Seal Seepage"),
                recommendedParts = listOf("Komatsu Original Head Gasket Kit", "Engine Coolant Concentrate (10L)", "Air Filter Primary Element"),
                estimatedRepairCost = 680.0,
                estimatedRepairHours = 4.0,
                preventiveAdvice = listOf("Clean radiator core using compressed air every 100 hours in dusty quarries.", "Monitor coolant temperature gauge closely under full load.")
            )
        } else {
            AiDiagnosisResult(
                machineModel = "Volvo L180H Wheel Loader",
                detectedFaults = listOf("Transmission Clutch Pack Wear", "Brake Line Pressure Drop", "Alternator Voltage Regulator Fluctuation"),
                recommendedParts = listOf("Volvo Original Filter Kit (P/N 11110683)", "Heavy Duty 12V 180Ah Maintenance-Free Battery", "Chassis Greasing Cartridge Set"),
                estimatedRepairCost = 420.0,
                estimatedRepairHours = 3.0,
                preventiveAdvice = listOf("Perform daily 10-point walkaround inspection before engine start.", "Maintain automatic lube reservoir level above 50%.")
            )
        }
    }

    // Module 10: Road Construction Project Management Methods
    suspend fun createProject(project: ConstructionProject): Boolean = withContext(Dispatchers.IO) {
        try {
            val list = _projects.value.toMutableList()
            list.add(0, project)
            _projects.value = list
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun submitDailyReport(report: ProjectDailyReport): Boolean = withContext(Dispatchers.IO) {
        try {
            val list = _projectDailyReports.value.toMutableList()
            list.add(0, report)
            _projectDailyReports.value = list

            // Update project progress
            val projectList = _projects.value.toMutableList()
            val index = projectList.indexOfFirst { it.id == report.projectId }
            if (index != -1) {
                val current = projectList[index]
                val updated = current.copy(progressPercent = (current.progressPercent + report.progressPercentageDelta).coerceAtMost(100f))
                projectList[index] = updated
                _projects.value = projectList
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun assignMachineToProject(machine: ProjectMachineAssignment): Boolean = withContext(Dispatchers.IO) {
        try {
            val list = _projectMachines.value.toMutableList()
            list.add(0, machine)
            _projectMachines.value = list
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun assignWorkerToProject(worker: ProjectWorkerAssignment): Boolean = withContext(Dispatchers.IO) {
        try {
            val list = _projectWorkers.value.toMutableList()
            list.add(0, worker)
            _projectWorkers.value = list
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun analyzeProjectWithAi(project: ConstructionProject): AiProjectInsight = withContext(Dispatchers.IO) {
        AiProjectInsight(
            progressHealth = if (project.progressPercent > 50f) "ON_SCHEDULE" else "SLIGHT_DELAY",
            predictedCompletionDate = "2026-11-20 (10 Days ahead of deadline)",
            costOptimizationTips = listOf(
                "Consolidate diesel refueling schedule to bulk tankers for a 6% fuel cost saving.",
                "Deploy asphalt finisher with automated sonic grade sensor to reduce material over-lay thickness by 4mm.",
                "Optimize dump truck haul route via North Interchange to save 12 minutes per round trip."
            ),
            resourceRecommendations = listOf(
                "Reallocate 2 pneumatic rollers from Zone B to Zone A during peak afternoon asphalt laying.",
                "Schedule 500-hour oil flush for Komatsu PC300 excavator during night shift to prevent breakdown."
            ),
            detectedRisks = listOf(
                "Potential bitumen shortage expected next week due to refinery maintenance. Pre-order 20 Tons.",
                "High afternoon temperatures (38°C) may accelerate asphalt cooling. Maintain roller speed close to finisher."
            ),
            budgetEfficiencyPercent = 95.8f
        )
    }

    // Module 11: Admin Management Methods
    suspend fun updateUserStatus(userId: String, newStatus: UserAccountStatus): Boolean = withContext(Dispatchers.IO) {
        val list = _adminUsers.value.map {
            if (it.id == userId) it.copy(status = newStatus) else it
        }
        _adminUsers.value = list
        logAuditAction("UPDATED_USER_STATUS", "User $userId changed to ${newStatus.name}")
        true
    }

    suspend fun toggleUserVerification(userId: String): Boolean = withContext(Dispatchers.IO) {
        val list = _adminUsers.value.map {
            if (it.id == userId) it.copy(isVerified = !it.isVerified) else it
        }
        _adminUsers.value = list
        logAuditAction("TOGGLE_USER_VERIFICATION", "Toggled verification for User $userId")
        true
    }

    suspend fun resetUserPassword(userId: String): Boolean = withContext(Dispatchers.IO) {
        logAuditAction("RESET_USER_PASSWORD", "Password reset email sent for User $userId")
        true
    }

    suspend fun deleteUser(userId: String): Boolean = withContext(Dispatchers.IO) {
        val list = _adminUsers.value.filterNot { it.id == userId }
        _adminUsers.value = list
        logAuditAction("DELETED_USER", "Deleted User ID: $userId")
        true
    }

    suspend fun verifyCompany(companyId: String): Boolean = withContext(Dispatchers.IO) {
        val list = _adminCompanies.value.map {
            if (it.id == companyId) it.copy(isVerified = true) else it
        }
        _adminCompanies.value = list
        logAuditAction("VERIFIED_COMPANY", "Company $companyId verified by admin")
        true
    }

    suspend fun updateMachineApproval(machineId: String, isApproved: Boolean): Boolean = withContext(Dispatchers.IO) {
        logAuditAction("MACHINE_APPROVAL_CHANGE", "Machine $machineId set approved=$isApproved")
        true
    }

    suspend fun processPaymentRefund(transactionId: String): Boolean = withContext(Dispatchers.IO) {
        val list = _adminPayments.value.map {
            if (it.id == transactionId) it.copy(status = "REFUNDED") else it
        }
        _adminPayments.value = list
        logAuditAction("PROCESSED_REFUND", "Transaction $transactionId refunded")
        true
    }

    suspend fun sendPushNotificationToGroup(recipientGroup: String, title: String, message: String): Boolean = withContext(Dispatchers.IO) {
        logAuditAction("SENT_NOTIFICATION", "Sent $recipientGroup notification: '$title'")
        true
    }

    suspend fun replySupportTicket(ticketId: String, responseText: String): Boolean = withContext(Dispatchers.IO) {
        val list = _adminSupportTickets.value.map {
            if (it.id == ticketId) it.copy(status = "RESOLVED") else it
        }
        _adminSupportTickets.value = list
        logAuditAction("REPLIED_TICKET", "Replied & resolved ticket $ticketId")
        true
    }

    // Module 12: Communication, Messaging, Calls & Notifications StateFlows
    private val _chatRooms = MutableStateFlow<List<ChatRoom>>(
        listOf(
            ChatRoom(
                id = "room_1",
                name = "RoadRent Heavy Partner",
                isGroup = false,
                participantIds = listOf("user_1", "owner_1"),
                participantNames = listOf("Mohammad Rahimi", "RoadRent Heavy Partner"),
                participantRoles = listOf("Customer", "Machine Owner"),
                lastMessageText = "The CAT 320D excavator has been dispatched to site A.",
                lastMessageTimestamp = "10:42 AM",
                unreadCount = 2,
                isPinned = true
            ),
            ChatRoom(
                id = "room_2",
                name = "Tehran Highway Project Alpha",
                isGroup = true,
                participantIds = listOf("user_1", "owner_1", "worker_1", "contractor_1"),
                participantNames = listOf("Mohammad Rahimi", "RoadRent Partner", "Ali Rezaei", "Kaveh Engineering"),
                participantRoles = listOf("Customer", "Owner", "Site Operator", "Contractor"),
                lastMessageText = "Asphalt paving schedule updated for tomorrow 8:00 AM.",
                lastMessageTimestamp = "Yesterday",
                unreadCount = 0
            ),
            ChatRoom(
                id = "room_3",
                name = "Ali Rezaei (Certified Operator)",
                isGroup = false,
                participantIds = listOf("user_1", "worker_1"),
                participantNames = listOf("Mohammad Rahimi", "Ali Rezaei"),
                participantRoles = listOf("Customer", "Operator"),
                lastMessageText = "Fuel level checked. Ready for daily shift.",
                lastMessageTimestamp = "2 days ago",
                unreadCount = 0
            )
        )
    )
    val chatRooms: StateFlow<List<ChatRoom>> = _chatRooms.asStateFlow()

    private val _chatMessages = MutableStateFlow<Map<String, List<ChatMessage>>>(
        mapOf(
            "room_1" to listOf(
                ChatMessage(
                    id = "msg_1",
                    chatRoomId = "room_1",
                    senderId = "user_1",
                    senderName = "Mohammad Rahimi",
                    senderRole = "Customer",
                    text = "Hello! Is the CAT 320D ready for delivery tomorrow morning?",
                    timestamp = "10:30 AM",
                    status = MessageDeliveryStatus.READ
                ),
                ChatMessage(
                    id = "msg_2",
                    chatRoomId = "room_1",
                    senderId = "owner_1",
                    senderName = "RoadRent Heavy Partner",
                    senderRole = "Machine Owner",
                    text = "Yes Mohammad! Pre-inspection is complete and lowboy trailer is loaded.",
                    timestamp = "10:35 AM",
                    status = MessageDeliveryStatus.READ
                ),
                ChatMessage(
                    id = "msg_3",
                    chatRoomId = "room_1",
                    senderId = "owner_1",
                    senderName = "RoadRent Heavy Partner",
                    senderRole = "Machine Owner",
                    text = "The CAT 320D excavator has been dispatched to site A.",
                    timestamp = "10:42 AM",
                    status = MessageDeliveryStatus.DELIVERED
                )
            ),
            "room_2" to listOf(
                ChatMessage(
                    id = "msg_4",
                    chatRoomId = "room_2",
                    senderId = "contractor_1",
                    senderName = "Kaveh Engineering",
                    senderRole = "Contractor",
                    text = "Asphalt paving schedule updated for tomorrow 8:00 AM.",
                    timestamp = "Yesterday 4:15 PM",
                    status = MessageDeliveryStatus.READ
                )
            )
        )
    )
    val chatMessages: StateFlow<Map<String, List<ChatMessage>>> = _chatMessages.asStateFlow()

    private val _callLogs = MutableStateFlow<List<CallLog>>(
        listOf(
            CallLog(
                id = "call_1",
                peerId = "owner_1",
                peerName = "RoadRent Heavy Partner",
                peerRole = "Machine Owner",
                type = CallType.VOICE,
                status = CallStatus.COMPLETED,
                durationSeconds = 145,
                timestamp = "Today 09:15 AM"
            ),
            CallLog(
                id = "call_2",
                peerId = "worker_1",
                peerName = "Ali Rezaei",
                peerRole = "Certified Heavy Operator",
                type = CallType.VIDEO,
                status = CallStatus.MISSED,
                durationSeconds = 0,
                timestamp = "Yesterday 05:20 PM"
            ),
            CallLog(
                id = "call_3",
                peerId = "contractor_1",
                peerName = "Kaveh Engineering",
                peerRole = "Project Manager",
                type = CallType.VOICE,
                status = CallStatus.OUTGOING,
                durationSeconds = 320,
                timestamp = "Jul 27, 2026"
            )
        )
    )
    val callLogs: StateFlow<List<CallLog>> = _callLogs.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(
        listOf(
            AppNotification(
                id = "notif_1",
                title = "Booking Approved!",
                body = "Your booking request for CAT 320D Excavator has been approved by fleet manager.",
                category = NotificationCategory.BOOKING_APPROVED,
                timestamp = "10 mins ago",
                isRead = false
            ),
            AppNotification(
                id = "notif_2",
                title = "Payment Escrow Confirmed",
                body = "$1,550 payment successfully placed in secure escrow.",
                category = NotificationCategory.PAYMENT_RECEIVED,
                timestamp = "2 hours ago",
                isRead = false
            ),
            AppNotification(
                id = "notif_3",
                title = "Maintenance Inspection Due",
                body = "Hydraulic inspection scheduled for Komatsu Loader WA380.",
                category = NotificationCategory.MAINTENANCE_REMINDER,
                timestamp = "Yesterday",
                isRead = true
            )
        )
    )
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _announcements = MutableStateFlow<List<AppAnnouncement>>(
        listOf(
            AppAnnouncement(
                id = "ann_1",
                title = "RoadRent Highway Operations Protocol 2026",
                content = "All heavy machinery cross-border haulage now requires digital escrow validation and live GPS telemetry compliance.",
                author = "RoadRent HQ Admin",
                category = "NEWS",
                timestamp = "Today 08:00 AM",
                isEmergency = false
            ),
            AppAnnouncement(
                id = "ann_2",
                title = "SYSTEM MAINTENANCE ALERT: Server Upgrade",
                content = "Scheduled cloud database optimization on Aug 2, 2026 from 02:00 UTC to 04:00 UTC. Mobile dispatch will remain operational offline.",
                author = "System Ops Team",
                category = "MAINTENANCE_ALERT",
                timestamp = "Yesterday 11:00 AM",
                isEmergency = true
            )
        )
    )
    val announcements: StateFlow<List<AppAnnouncement>> = _announcements.asStateFlow()

    private val _userPresenceList = MutableStateFlow<List<UserOnlineStatus>>(
        listOf(
            UserOnlineStatus("user_1", "Mohammad Rahimi", UserPresence.ONLINE, "Active now"),
            UserOnlineStatus("owner_1", "RoadRent Heavy Partner", UserPresence.ONLINE, "Active now"),
            UserOnlineStatus("worker_1", "Ali Rezaei", UserPresence.AWAY, "15m ago"),
            UserOnlineStatus("contractor_1", "Kaveh Engineering", UserPresence.BUSY, "In meeting")
        )
    )
    val userPresenceList: StateFlow<List<UserOnlineStatus>> = _userPresenceList.asStateFlow()

    private val _blockedUsers = MutableStateFlow<List<String>>(emptyList())
    val blockedUsers: StateFlow<List<String>> = _blockedUsers.asStateFlow()

    suspend fun sendChatMessage(
        roomId: String,
        senderId: String,
        senderName: String,
        senderRole: String,
        text: String,
        type: MessageType = MessageType.TEXT,
        attachmentUrl: String? = null,
        attachmentName: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val newMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            chatRoomId = roomId,
            senderId = senderId,
            senderName = senderName,
            senderRole = senderRole,
            text = text,
            type = type,
            attachmentUrl = attachmentUrl,
            attachmentName = attachmentName,
            timestamp = "Just now",
            status = MessageDeliveryStatus.SENT
        )

        val currentMap = _chatMessages.value.toMutableMap()
        val roomMsgs = (currentMap[roomId] ?: emptyList()).toMutableList()
        roomMsgs.add(newMsg)
        currentMap[roomId] = roomMsgs
        _chatMessages.value = currentMap

        // Update room last message
        val updatedRooms = _chatRooms.value.map { room ->
            if (room.id == roomId) {
                room.copy(
                    lastMessageText = if (type == MessageType.TEXT) text else "[${type.name}] $text",
                    lastMessageTimestamp = "Just now"
                )
            } else room
        }
        _chatRooms.value = updatedRooms
        true
    }

    suspend fun markNotificationsAsRead(): Boolean = withContext(Dispatchers.IO) {
        val updated = _notifications.value.map { it.copy(isRead = true) }
        _notifications.value = updated
        true
    }

    suspend fun blockUser(userId: String): Boolean = withContext(Dispatchers.IO) {
        val current = _blockedUsers.value.toMutableList()
        if (!current.contains(userId)) {
            current.add(userId)
            _blockedUsers.value = current
        }
        logAuditAction("BLOCKED_USER", "Blocked user $userId")
        true
    }

    suspend fun reportUser(userId: String, reason: String): Boolean = withContext(Dispatchers.IO) {
        logAuditAction("REPORTED_USER", "Reported user $userId for reason: $reason")
        true
    }

    suspend fun addCallLog(
        peerId: String,
        peerName: String,
        peerRole: String,
        type: CallType,
        status: CallStatus,
        durationSeconds: Int
    ): Boolean = withContext(Dispatchers.IO) {
        val newLog = CallLog(
            id = "call_${System.currentTimeMillis()}",
            peerId = peerId,
            peerName = peerName,
            peerRole = peerRole,
            type = type,
            status = status,
            durationSeconds = durationSeconds,
            timestamp = "Just now"
        )
        val logs = _callLogs.value.toMutableList()
        logs.add(0, newLog)
        _callLogs.value = logs
        true
    }

    suspend fun createGroupChat(
        name: String,
        participantNames: List<String>,
        participantRoles: List<String>
    ): Boolean = withContext(Dispatchers.IO) {
        val newRoom = ChatRoom(
            id = "room_${System.currentTimeMillis()}",
            name = name,
            isGroup = true,
            participantIds = participantNames.indices.map { "user_$it" },
            participantNames = participantNames,
            participantRoles = participantRoles,
            lastMessageText = "Group created",
            lastMessageTimestamp = "Just now",
            unreadCount = 0
        )
        val list = _chatRooms.value.toMutableList()
        list.add(0, newRoom)
        _chatRooms.value = list
        true
    }

    suspend fun updateSystemSettings(newSettings: AdminSystemSettings): Boolean = withContext(Dispatchers.IO) {
        _adminSettings.value = newSettings
        logAuditAction("UPDATED_SYSTEM_SETTINGS", "Admin updated core system rates & rules")
        true
    }

    // Module 13: Financial Accounting Suspend Functions
    suspend fun addFinancialExpense(
        title: String,
        category: ExpenseCategory,
        amount: Double,
        merchant: String
    ): Boolean = withContext(Dispatchers.IO) {
        val newExp = FinancialExpense(
            id = "exp_${System.currentTimeMillis()}",
            title = title,
            category = category,
            amount = amount,
            date = "2026-07-30",
            merchant = merchant,
            isPaid = true,
            receiptRef = "EXP-${(1000..9999).random()}"
        )
        val list = _financialExpenses.value.toMutableList()
        list.add(0, newExp)
        _financialExpenses.value = list

        // Deduct from wallet balance
        _customerWalletBalance.value = (_customerWalletBalance.value - amount).coerceAtLeast(0.0)
        logAuditAction("ADDED_EXPENSE", "Expense $title ($amount USD) recorded")
        true
    }

    suspend fun processSalaryPayment(payrollId: String): Boolean = withContext(Dispatchers.IO) {
        val list = _payrollRecords.value.map {
            if (it.id == payrollId) {
                // Transfer salary to worker balance
                _workerWalletBalance.value += it.totalSalary
                _customerWalletBalance.value = (_customerWalletBalance.value - it.totalSalary).coerceAtLeast(0.0)
                it.copy(isPaid = true, payDate = "2026-07-30")
            } else it
        }
        _payrollRecords.value = list
        logAuditAction("PROCESSED_PAYROLL", "Payroll $payrollId paid")
        true
    }

    suspend fun resolveFinancialReminder(reminderId: String): Boolean = withContext(Dispatchers.IO) {
        val list = _financialReminders.value.map {
            if (it.id == reminderId) it.copy(isResolved = true) else it
        }
        _financialReminders.value = list
        true
    }

    suspend fun transferBetweenWallets(
        fromType: WalletType,
        toType: WalletType,
        amount: Double,
        recipient: String
    ): Boolean = withContext(Dispatchers.IO) {
        when (fromType) {
            WalletType.USER -> _customerWalletBalance.value = (_customerWalletBalance.value - amount).coerceAtLeast(0.0)
            WalletType.COMPANY -> _companyWalletBalance.value = (_companyWalletBalance.value - amount).coerceAtLeast(0.0)
            WalletType.CONTRACTOR -> _contractorWalletBalance.value = (_contractorWalletBalance.value - amount).coerceAtLeast(0.0)
            WalletType.WORKER -> _workerWalletBalance.value = (_workerWalletBalance.value - amount).coerceAtLeast(0.0)
        }

        when (toType) {
            WalletType.USER -> _customerWalletBalance.value += amount
            WalletType.COMPANY -> _companyWalletBalance.value += amount
            WalletType.CONTRACTOR -> _contractorWalletBalance.value += amount
            WalletType.WORKER -> _workerWalletBalance.value += amount
        }

        val tx = FinancialTransaction(
            id = "tx_${System.currentTimeMillis()}",
            title = "Transfer to $recipient (${toType.label})",
            amount = amount,
            type = "TRANSFER",
            paymentMethod = "Internal Digital Wallet",
            timestamp = "2026-07-30 11:45",
            status = "COMPLETED",
            referenceNo = "TRF-${(1000..9999).random()}"
        )
        val txList = _financialTransactions.value.toMutableList()
        txList.add(0, tx)
        _financialTransactions.value = txList
        logAuditAction("WALLET_TRANSFER", "Transferred $amount USD from ${fromType.name} to ${toType.name}")
        true
    }

    suspend fun createCustomInvoice(
        customerName: String,
        billingAddress: String,
        machineTitle: String,
        rentalDays: Int,
        dailyRate: Double,
        category: InvoiceCategory
    ): Boolean = withContext(Dispatchers.IO) {
        val subtotal = dailyRate * rentalDays
        val vat = subtotal * 0.09
        val total = subtotal + vat
        val inv = FinancialInvoice(
            id = "inv_${System.currentTimeMillis()}",
            invoiceNumber = "INV-2026-${(1000..9999).random()}",
            bookingId = "bk_${(100..999).random()}",
            customerName = customerName,
            billingAddress = billingAddress,
            machineTitle = machineTitle,
            rentalDays = rentalDays,
            dailyRate = dailyRate,
            baseSubtotal = subtotal,
            vatPercent = 9.0,
            vatAmount = vat,
            securityDeposit = 300.0,
            totalAmount = total,
            paymentMethod = "RoadRent Digital Wallet",
            status = "PAID",
            issueDate = "2026-07-30",
            category = category
        )
        val list = _financialInvoices.value.toMutableList()
        list.add(0, inv)
        _financialInvoices.value = list
        logAuditAction("CREATED_INVOICE", "Generated invoice ${inv.invoiceNumber} ($total USD)")
        true
    }

    private fun logAuditAction(action: String, target: String) {
        val newEntry = AuditLogEntry(
            id = "log_${System.currentTimeMillis()}",
            adminName = "System Super Admin",
            action = action,
            target = target,
            timestamp = "Today 10:15"
        )
        val logs = _adminAuditLogs.value.toMutableList()
        logs.add(0, newEntry)
        _adminAuditLogs.value = logs
    }
}
