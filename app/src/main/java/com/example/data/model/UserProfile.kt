package com.example.data.model

data class UserProfile(
    val id: String = "user_84920",
    val fullName: String = "Alireza Hosseini",
    val mobileNumber: String = "+98 912 345 6789",
    val email: String = "alireza.h@roadrent.io",
    val companyName: String = "Atlas Heavy Logistics Ltd.",
    val role: UserRole = UserRole.CUSTOMER,
    val countryCode: String = "IR",
    val nationalIdOrTax: String = "0012948572",
    val isNationalIdVerified: Boolean = true,
    val idCardPhotoUrl: String? = null,
    val profilePhotoUrl: String? = null,
    val preferredLanguageCode: String = "fa",
    val createdAtTimestamp: Long = System.currentTimeMillis()
)
