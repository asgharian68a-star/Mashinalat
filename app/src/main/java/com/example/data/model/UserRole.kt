package com.example.data.model

enum class UserRole(
    val titleKey: String,
    val description: String,
    val iconName: String,
    val displayName: String = titleKey
) {
    CUSTOMER("Customer", "Rent or buy machines & hire services", "person"),
    MACHINE_OWNER("Machine Owner", "List machinery fleet & accept bookings", "construction"),
    CONTRACTOR("Contractor", "General contractor & road project manager", "engineering"),
    COMPANY("Construction Company", "Corporate fleet & infrastructure contractor", "business"),
    WORKER("Site Worker", "Skilled road laborer & site worker", "engineering"),
    OPERATOR("Operator", "Certified heavy machinery operator", "agriculture"),
    MECHANIC("Mechanic", "Field service repair & maintenance technician", "build"),
    PARTS_SELLER("Parts Seller", "Sell OEM & used spare parts", "settings"),
    SPARE_PARTS_SELLER("Spare Parts Seller", "Sell OEM & used spare parts", "settings"),
    WORKSHOP("Workshop", "Provide repair & maintenance services", "build"),
    TRANSPORT_COMPANY("Transport Company", "Haul heavy equipment across borders", "local_shipping"),
    ADMINISTRATOR("Administrator", "Manage platform, users, tenders & verification", "admin_panel_settings")
}
