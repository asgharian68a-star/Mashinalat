package com.example.data.repository

import com.example.data.local.MachineDao
import com.example.data.local.MachineEntity
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RoadRentRepository(private val machineDao: MachineDao? = null) {

    private val _selectedCountry = MutableStateFlow(Country.DEFAULT)
    val selectedCountry: StateFlow<Country> = _selectedCountry.asStateFlow()

    private val _selectedLanguage = MutableStateFlow(Language.DEFAULT)
    val selectedLanguage: StateFlow<Language> = _selectedLanguage.asStateFlow()

    private val _currentUserRole = MutableStateFlow(UserRole.CUSTOMER)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _userWalletBalance = MutableStateFlow(48500.0)
    val userWalletBalance: StateFlow<Double> = _userWalletBalance.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(setOf("m1", "m3", "p2"))
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    fun selectCountry(country: Country) {
        _selectedCountry.value = country
        // Auto select country language
        val matchingLang = Language.ALL_LANGUAGES.find { it.code == country.defaultLanguageCode }
        if (matchingLang != null) {
            _selectedLanguage.value = matchingLang
        }
    }

    fun selectLanguage(language: Language) {
        _selectedLanguage.value = language
    }

    fun setUserRole(role: UserRole) {
        _currentUserRole.value = role
    }

    fun toggleFavorite(id: String) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(id)) {
            current.remove(id)
        } else {
            current.add(id)
        }
        _favorites.value = current
    }

    fun depositWallet(amount: Double) {
        _userWalletBalance.value += amount
    }

    fun withdrawWallet(amount: Double): Boolean {
        if (_userWalletBalance.value >= amount) {
            _userWalletBalance.value -= amount
            return true
        }
        return false
    }

    // Mock Heavy Equipment Fleet
    val sampleMachines = listOf(
        Machine(
            id = "m1",
            title = "CAT 330D Hydraulic Excavator",
            category = MachineCategory.CRAWLER_EXCAVATOR,
            brand = "Caterpillar",
            model = "330D L",
            year = 2021,
            workingHours = 2400,
            condition = MachineCondition.USED,
            listingType = ListingType.RENTAL,
            hourlyRate = 85.0,
            dailyRate = 580.0,
            weeklyRate = 3400.0,
            monthlyRate = 12500.0,
            salePrice = 165000.0,
            countryCode = "IR",
            city = "Tehran",
            lat = 35.6892,
            lng = 51.3890,
            ownerName = "Persia Heavy Fleet Co.",
            ownerPhone = "+98 912 345 6789",
            ownerRating = 4.9f,
            description = "Heavy duty 30-ton excavator equipped with quick coupler, rock bucket, and secondary breaker line. Inspected and ready for major road cutting projects.",
            specs = mapOf("Engine Power" to "200 kW", "Operating Weight" to "30,100 kg", "Bucket Capacity" to "1.8 m³")
        ),
        Machine(
            id = "m2",
            title = "Komatsu WA470 Wheel Loader",
            category = MachineCategory.WHEEL_LOADER,
            brand = "Komatsu",
            model = "WA470-8",
            year = 2022,
            workingHours = 1800,
            condition = MachineCondition.USED,
            listingType = ListingType.RENTAL,
            hourlyRate = 75.0,
            dailyRate = 520.0,
            weeklyRate = 3100.0,
            monthlyRate = 11000.0,
            salePrice = 148000.0,
            countryCode = "TR",
            city = "Istanbul",
            lat = 41.0082,
            lng = 28.9784,
            ownerName = "Anadolu Contracting A.Ş.",
            ownerPhone = "+90 532 123 4567",
            ownerRating = 4.8f,
            description = "High efficiency wheel loader with heavy duty rock bucket. Automatic power shift transmission and climate controlled cab.",
            specs = mapOf("Bucket Capacity" to "4.2 m³", "Engine Power" to "204 kW", "Operating Weight" to "24,500 kg")
        ),
        Machine(
            id = "m3",
            title = "Vögele Super 1800-3 Asphalt Paver",
            category = MachineCategory.ASPHALT_PAVER,
            brand = "Vögele",
            model = "Super 1800-3",
            year = 2023,
            workingHours = 950,
            condition = MachineCondition.USED,
            listingType = ListingType.SALE,
            salePrice = 245000.0,
            dailyRate = 890.0,
            countryCode = "AE",
            city = "Dubai",
            lat = 25.2048,
            lng = 55.2708,
            ownerName = "Gulf Infrastructure Machinery",
            ownerPhone = "+971 50 987 6543",
            ownerRating = 5.0f,
            description = "Universal paver with AB 500 TV screed. Paving width up to 10 meters. ErgoPlus 3 operating system.",
            specs = mapOf("Paving Width" to "2.55m - 10m", "Laying Capacity" to "700 tonnes/h", "Engine" to "Cummins 6-Cyl")
        ),
        Machine(
            id = "m4",
            title = "Liebherr LTM 1100 Mobile Crane 100T",
            category = MachineCategory.CRANE,
            brand = "Liebherr",
            model = "LTM 1100-5.2",
            year = 2020,
            workingHours = 3100,
            condition = MachineCondition.USED,
            listingType = ListingType.RENTAL,
            hourlyRate = 160.0,
            dailyRate = 1200.0,
            weeklyRate = 7200.0,
            monthlyRate = 26000.0,
            salePrice = 420000.0,
            countryCode = "SA",
            city = "Riyadh",
            lat = 24.7136,
            lng = 46.6753,
            ownerName = "Najd Heavy Lift Equipment",
            ownerPhone = "+966 55 444 3322",
            ownerRating = 4.9f,
            description = "100 Ton 5-axle all-terrain mobile crane. 60-meter telescopic boom plus 19m folding jib.",
            specs = mapOf("Max Lift Capacity" to "100 Tonnes", "Telescopic Boom" to "60 m", "Axles" to "5")
        ),
        Machine(
            id = "m5",
            title = "CAT 140K Motor Grader",
            category = MachineCategory.MOTOR_GRADER,
            brand = "Caterpillar",
            model = "140K",
            year = 2019,
            workingHours = 4200,
            condition = MachineCondition.USED,
            listingType = ListingType.RENTAL,
            hourlyRate = 70.0,
            dailyRate = 480.0,
            weeklyRate = 2800.0,
            monthlyRate = 9800.0,
            salePrice = 115000.0,
            countryCode = "AZ",
            city = "Baku",
            lat = 40.4093,
            lng = 49.8671,
            ownerName = "Caspian Road Maintenance MMC",
            ownerPhone = "+994 50 333 2211",
            ownerRating = 4.7f,
            description = "14 ft moldboard motor grader with ripper attachment. Ideal for highway levelling and road sub-base preparation.",
            specs = mapOf("Blade Width" to "4.3 m", "Engine" to "CAT C7 ACERT", "Operating Weight" to "17,500 kg")
        ),
        Machine(
            id = "m6",
            title = "Hamm HD+ 110i VV Road Roller",
            category = MachineCategory.ROAD_ROLLER,
            brand = "Hamm",
            model = "HD+ 110i VV",
            year = 2022,
            workingHours = 1100,
            condition = MachineCondition.USED,
            listingType = ListingType.RENTAL,
            hourlyRate = 55.0,
            dailyRate = 380.0,
            weeklyRate = 2200.0,
            monthlyRate = 7900.0,
            salePrice = 88000.0,
            countryCode = "IQ",
            city = "Baghdad",
            lat = 33.3152,
            lng = 44.3661,
            ownerName = "Al-Rafidain Heavy Engineering",
            ownerPhone = "+964 770 111 2233",
            ownerRating = 4.8f,
            description = "Tandem asphalt roller with vibration and oscillation. Crab steering for edge compaction precision.",
            specs = mapOf("Drum Width" to "1,680 mm", "Operating Weight" to "10,400 kg", "Compaction Force" to "120 kN")
        ),
        Machine(
            id = "m7",
            title = "JCB 3CX Backhoe Loader Eco",
            category = MachineCategory.BACKHOE_LOADER,
            brand = "JCB",
            model = "3CX Eco",
            year = 2024,
            workingHours = 450,
            condition = MachineCondition.NEW,
            listingType = ListingType.SALE,
            salePrice = 89000.0,
            dailyRate = 340.0,
            countryCode = "GE",
            city = "Tbilisi",
            lat = 41.7151,
            lng = 44.8271,
            ownerName = "Caucasus Construction Supply",
            ownerPhone = "+995 599 887 766",
            ownerRating = 5.0f,
            description = "Brand new 4WD backhoe loader with extensible dipper and 6-in-1 front loader bucket.",
            specs = mapOf("Engine Power" to "68 kW (91 hp)", "Dig Depth" to "4.37 m", "Loader Bucket" to "1.0 m³")
        ),
        Machine(
            id = "m8",
            title = "MAN TGS 33.400 6x4 Dump Truck 20m³",
            category = MachineCategory.DUMP_TRUCK,
            brand = "MAN",
            model = "TGS 33.400",
            year = 2021,
            workingHours = 3500,
            condition = MachineCondition.USED,
            listingType = ListingType.RENTAL,
            hourlyRate = 60.0,
            dailyRate = 420.0,
            weeklyRate = 2500.0,
            monthlyRate = 8800.0,
            salePrice = 98000.0,
            countryCode = "QA",
            city = "Doha",
            lat = 25.2854,
            lng = 51.5310,
            ownerName = "Doha Transport & Excavation",
            ownerPhone = "+974 66 554 433",
            ownerRating = 4.9f,
            description = "Heavy duty tipper truck for aggregate and earth transport. Reinforced steel tipper body.",
            specs = mapOf("Payload Capacity" to "26,000 kg", "Tipper Volume" to "20 m³", "Engine" to "400 HP Euro 5")
        )
    )

    // Spare Parts
    val sampleParts = listOf(
        PartItem(
            id = "p1",
            name = "CAT 320/330 Heavy Duty Bucket Tooth Set (5 Pcs)",
            category = PartCategory.BUCKETS,
            compatibleBrand = "Caterpillar",
            partNumber = "CAT-1U3352-HD",
            price = 420.0,
            currency = "USD",
            countryCode = "IR",
            sellerName = "Kaveh Machinery Parts Co.",
            sellerPhone = "+98 21 6677 8899",
            stockCount = 28,
            isOem = true,
            description = "Forged alloy steel bucket teeth with pins and retainers for extreme rock excavation."
        ),
        PartItem(
            id = "p2",
            name = "Rexroth A4VG125 Main Hydraulic Pump Assembly",
            category = PartCategory.HYDRAULIC,
            compatibleBrand = "Universal / Komatsu / CAT",
            partNumber = "REX-A4VG125-EP",
            price = 3850.0,
            currency = "USD",
            countryCode = "TR",
            sellerName = "Hidrolik Sanayi Ltd.",
            sellerPhone = "+90 212 444 5566",
            stockCount = 6,
            isOem = true,
            description = "Variable axial piston pump for heavy excavator main hydraulic drive circuits."
        ),
        PartItem(
            id = "p3",
            name = "Cummins QSB6.7 Diesel Engine Overhaul Kit",
            category = PartCategory.ENGINE,
            compatibleBrand = "Cummins",
            partNumber = "CUM-4089754-KIT",
            price = 1450.0,
            currency = "USD",
            countryCode = "AE",
            sellerName = "Emirates Diesel Spare Parts",
            sellerPhone = "+971 4 222 3344",
            stockCount = 14,
            isOem = true,
            description = "Complete overhaul kit including pistons, rings, main bearings, valves, and full gasket set."
        ),
        PartItem(
            id = "p4",
            name = "Bridgestone 23.5R25 OTR Wheel Loader Tyre",
            category = PartCategory.TYRES,
            compatibleBrand = "Komatsu / CAT / Volvo",
            partNumber = "BS-23.5R25-VJT",
            price = 1950.0,
            currency = "USD",
            countryCode = "SA",
            sellerName = "Saudi Industrial Rubber & Tyres",
            sellerPhone = "+966 11 234 5678",
            stockCount = 40,
            isOem = true,
            description = "Radial L3/E3 rock tread tyre for heavy loader cut resistance in quarry environments."
        )
    )

    // Tenders
    val sampleTenders = listOf(
        TenderItem(
            id = "t1",
            projectTitle = "Tabriz - Baku Highway Expansion Project (Section 4)",
            requiredMachineType = "3x Asphalt Pavers, 4x Road Rollers, 2x Motor Graders",
            locationCity = "Tabriz",
            countryCode = "IR",
            durationDays = 90,
            estimatedBudget = 145000.0,
            currency = "USD",
            deadlineDate = "2026-08-25",
            description = "Contractors needed to supply heavy paving equipment fleet with certified operators for 45 km dual carriageway asphalt laying.",
            offersCount = 5,
            bids = listOf(
                TenderOffer("o1", "Sahand Road Fleet", "Vögele Pavers & Hamm Rollers", 138000.0, 85, "Full fuel and operator crew included."),
                TenderOffer("o2", "Aras Equipment Co.", "CAT Graders & Dynapac Rollers", 142000.0, 90, "24/7 mobile mechanic support on site.")
            )
        ),
        TenderItem(
            id = "t2",
            projectTitle = "Riyadh Metro Extension Foundation Excavation",
            requiredMachineType = "5x 35-Ton Crawler Excavators, 10x 24m³ Tipper Trucks",
            locationCity = "Riyadh",
            countryCode = "SA",
            durationDays = 120,
            estimatedBudget = 320000.0,
            currency = "USD",
            deadlineDate = "2026-09-10",
            description = "Mass rock excavation contract in hard limestone formation. Daily throughput requirement 4,000 cubic meters.",
            offersCount = 8
        )
    )

    // Auctions
    val sampleAuctions = listOf(
        AuctionItem(
            id = "a1",
            machineTitle = "Volvo EC480E Heavy Mining Excavator",
            category = MachineCategory.CRAWLER_EXCAVATOR,
            brand = "Volvo",
            year = 2020,
            startingPrice = 120000.0,
            currentBid = 148500.0,
            minBidIncrement = 1000.0,
            currency = "USD",
            endTimestampMillis = System.currentTimeMillis() + (3600 * 1000 * 18), // 18 hours remaining
            totalBids = 14,
            topBidderName = "Kurd Heavy Industries"
        ),
        AuctionItem(
            id = "a2",
            machineTitle = "Dynapac CA302D Single Drum Roller",
            category = MachineCategory.ROAD_ROLLER,
            brand = "Dynapac",
            year = 2018,
            startingPrice = 28000.0,
            currentBid = 34500.0,
            minBidIncrement = 500.0,
            currency = "USD",
            endTimestampMillis = System.currentTimeMillis() + (3600 * 1000 * 42),
            totalBids = 9,
            topBidderName = "Baku Infrastructure"
        )
    )

    // Services
    val sampleServices = listOf(
        ServiceItem(
            id = "s1",
            serviceType = "24/7 Mobile Hydraulic & Heavy Engine Repair",
            providerName = "Al-Rehab Mobile Mechanics Unit",
            phone = "+971 50 112 2334",
            city = "Dubai / Abu Dhabi",
            countryCode = "AE",
            rating = 4.9f,
            isEmergency247 = true,
            description = "Fully equipped service truck with field diagnostic tools, hydraulic hose crimper, and instant site response.",
            hourlyCost = 75.0
        ),
        ServiceItem(
            id = "s2",
            serviceType = "Cross-Border Heavy Equipment Lowbed Transport",
            providerName = "TransCaucasus Heavy Haulage",
            phone = "+994 50 998 8776",
            city = "Baku / Tbilisi / Yerevan",
            countryCode = "AZ",
            rating = 5.0f,
            isEmergency247 = false,
            description = "80-ton expandable hydraulic lowbed trailers for moving excavators, cranes, and crushers across borders.",
            hourlyCost = 120.0
        ),
        ServiceItem(
            id = "s3",
            serviceType = "On-Site Diesel Fuel Delivery 24/7",
            providerName = "Sahara Fuel Services",
            phone = "+966 50 888 7766",
            city = "Riyadh / Jeddah",
            countryCode = "SA",
            rating = 4.8f,
            isEmergency247 = true,
            description = "Mobile fuel tankers delivering high grade low-sulfur diesel directly to jobsite equipment fuel tanks.",
            hourlyCost = 45.0
        )
    )

    // Bookings
    val sampleBookings = listOf(
        Booking(
            id = "b1",
            machineId = "m1",
            machineTitle = "CAT 330D Hydraulic Excavator",
            rentalType = "Daily (7 Days)",
            startDate = "2026-08-01",
            endDate = "2026-08-08",
            totalCost = 4060.0,
            currency = "USD",
            customerName = "Alborz Construction Co.",
            status = "CONFIRMED",
            gpsLat = 35.6980,
            gpsLng = 51.4100
        ),
        Booking(
            id = "b2",
            machineId = "m2",
            machineTitle = "Komatsu WA470 Wheel Loader",
            rentalType = "Monthly",
            startDate = "2026-08-10",
            endDate = "2026-09-10",
            totalCost = 11000.0,
            currency = "USD",
            customerName = "Marmara Infrastructure",
            status = "PENDING"
        )
    )
}
