package com.example.data.model

data class Language(
    val code: String,
    val name: String,
    val nativeName: String,
    val isRtl: Boolean = false
) {
    companion object {
        val ALL_LANGUAGES = listOf(
            Language("fa", "Persian", "فارسی", isRtl = true),
            Language("az", "Azerbaijani", "Azərbaycan", isRtl = false),
            Language("tr", "Turkish", "Türkçe", isRtl = false),
            Language("ar", "Arabic", "العربية", isRtl = true),
            Language("en", "English", "English", isRtl = false),
            Language("ru", "Russian", "Русский", isRtl = false),
            Language("ku", "Kurdish", "Kurdî / کوردی", isRtl = true),
            Language("hy", "Armenian", "Հայերեն", isRtl = false),
            Language("ka", "Georgian", "ქართული", isRtl = false)
        )
        val DEFAULT = ALL_LANGUAGES[0]
    }
}
