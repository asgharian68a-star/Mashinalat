package com.example.data.model

data class Country(
    val code: String,
    val name: String,
    val nativeName: String,
    val flag: String,
    val currencyCode: String,
    val currencySymbol: String,
    val phoneCode: String,
    val defaultLanguageCode: String,
    val isRtl: Boolean = false,
    val timeZone: String,
    val centerLat: Double,
    val centerLng: Double
) {
    val flagEmoji: String get() = flag
    companion object {
        val ALL_COUNTRIES = listOf(
            Country("IR", "Iran", "ایران", "🇮🇷", "IRR", "ریال", "+98", "fa", isRtl = true, "Asia/Tehran", 35.6892, 51.3890),
            Country("TR", "Turkey", "Türkiye", "🇹🇷", "TRY", "₺", "+90", "tr", isRtl = false, "Europe/Istanbul", 39.9334, 32.8597),
            Country("AZ", "Azerbaijan", "Azərbaycan", "🇦🇿", "AZN", "₼", "+994", "az", isRtl = false, "Asia/Baku", 40.4093, 49.8671),
            Country("IQ", "Iraq", "العراق", "🇮🇶", "IQD", "ع.د", "+964", "ar", isRtl = true, "Asia/Baghdad", 33.3152, 44.3661),
            Country("AE", "UAE", "الإمارات", "🇦🇪", "AED", "د.إ", "+971", "ar", isRtl = true, "Asia/Dubai", 25.2048, 55.2708),
            Country("SA", "Saudi Arabia", "السعودية", "🇸🇦", "SAR", "ر.س", "+966", "ar", isRtl = true, "Asia/Riyadh", 24.7136, 46.6753),
            Country("QA", "Qatar", "قطر", "🇶🇦", "QAR", "ر.ق", "+974", "ar", isRtl = true, "Asia/Qatar", 25.2854, 51.5310),
            Country("KW", "Kuwait", "الكويت", "🇰🇼", "KWD", "د.ك", "+965", "ar", isRtl = true, "Asia/Kuwait", 29.3759, 47.9774),
            Country("OM", "Oman", "عُمان", "🇴🇲", "OMR", "ر.ع.", "+968", "ar", isRtl = true, "Asia/Muscat", 23.5880, 58.3829),
            Country("GE", "Georgia", "საქართველო", "🇬🇪", "GEL", "₾", "+995", "ka", isRtl = false, "Asia/Tbilisi", 41.7151, 44.8271),
            Country("AM", "Armenia", "Հայաստան", "🇦🇲", "AMD", "֏", "+374", "hy", isRtl = false, "Asia/Yerevan", 40.1792, 44.4991)
        )
        val DEFAULT = ALL_COUNTRIES[0]
    }
}
