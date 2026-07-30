package com.example.ui.components

import com.example.ui.components.AppLanguage

object AiLanguageHelper {
    private val translations = mapOf(
        "ai_title" to mapOf(
            AppLanguage.ENGLISH to "RoadRent AI Intelligence System",
            AppLanguage.PERSIAN to "سیستم هوش مصنوعی رودرنت",
            AppLanguage.AZERBAIJAN to "RoadRent AI Süni İntellekt Sistemi",
            AppLanguage.TURKISH to "RoadRent Yapay Zeka Sistemi",
            AppLanguage.ARABIC to "نظام الذكاء الاصطناعي روودرينت"
        ),
        "ai_subtitle" to mapOf(
            AppLanguage.ENGLISH to "Sizing, Costing, Worker Matching, Risk Analysis & Voice Assistant",
            AppLanguage.PERSIAN to "تخمین هزینه، پیشنهاد ماشین‌آلات، تطبیق نیرو، تحلیل پروژه و دستیار صوتی",
            AppLanguage.AZERBAIJAN to "Qiymətləndirmə, Texnika Təklifi, İşçi Uyğunlaşdırılması və Səsli Köməkçi",
            AppLanguage.TURKISH to "Maliyet Tahmini, Ekipman Önerisi, Personel Eşleştirme ve Sesli Asistan",
            AppLanguage.ARABIC to "تقدير التكاليف، توصيات المعدات، مطابقة العمال والتحليل والمساعد الصوتي"
        ),
        "tab_chatbot" to mapOf(
            AppLanguage.ENGLISH to "AI Assistant",
            AppLanguage.PERSIAN to "دستیار هوشمند",
            AppLanguage.AZERBAIJAN to "AI Köməkçi",
            AppLanguage.TURKISH to "AI Asistanı",
            AppLanguage.ARABIC to "المساعد الذكي"
        ),
        "tab_machines" to mapOf(
            AppLanguage.ENGLISH to "Machine Sizing",
            AppLanguage.PERSIAN to "پیشنهاد ماشین‌آلات",
            AppLanguage.AZERBAIJAN to "Texnika Seçimi",
            AppLanguage.TURKISH to "Ekipman Seçimi",
            AppLanguage.ARABIC to "توصية المعدات"
        ),
        "tab_workers" to mapOf(
            AppLanguage.ENGLISH to "Worker Matcher",
            AppLanguage.PERSIAN to "پیشنهاد نیروی کار",
            AppLanguage.AZERBAIJAN to "İşçi Seçimi",
            AppLanguage.TURKISH to "Personel Eşleme",
            AppLanguage.ARABIC to "مطابقة العمال"
        ),
        "tab_cost" to mapOf(
            AppLanguage.ENGLISH to "Cost Estimator",
            AppLanguage.PERSIAN to "تخمین هزینه",
            AppLanguage.AZERBAIJAN to "Xərc Qiymətləndirməsi",
            AppLanguage.TURKISH to "Maliyet Tahmini",
            AppLanguage.ARABIC to "تقدير التكلفة"
        ),
        "tab_project" to mapOf(
            AppLanguage.ENGLISH to "Project Health",
            AppLanguage.PERSIAN to "تحلیل پروژه",
            AppLanguage.AZERBAIJAN to "Layihə Təhlili",
            AppLanguage.TURKISH to "Proje Analizi",
            AppLanguage.ARABIC to "تحليل المشروع"
        ),
        "tab_search" to mapOf(
            AppLanguage.ENGLISH to "Natural Search",
            AppLanguage.PERSIAN to "جستجوی زبانی",
            AppLanguage.AZERBAIJAN to "Təbii Axtarış",
            AppLanguage.TURKISH to "Doğal Arama",
            AppLanguage.ARABIC to "البحث الطبيعي"
        ),
        "tab_translate" to mapOf(
            AppLanguage.ENGLISH to "AI Translator",
            AppLanguage.PERSIAN to "مترجم هوشمند",
            AppLanguage.AZERBAIJAN to "AI Tərcüməçi",
            AppLanguage.TURKISH to "AI Çevirmen",
            AppLanguage.ARABIC to "المترجم الذكي"
        ),
        "tab_voice" to mapOf(
            AppLanguage.ENGLISH to "Voice AI",
            AppLanguage.PERSIAN to "دستورات صوتی",
            AppLanguage.AZERBAIJAN to "Səsli AI",
            AppLanguage.TURKISH to "Sesli YZ",
            AppLanguage.ARABIC to "الذكاء الصوتي"
        ),
        "tab_notifications" to mapOf(
            AppLanguage.ENGLISH to "Smart Alerts",
            AppLanguage.PERSIAN to "هشدار‌های هوشمند",
            AppLanguage.AZERBAIJAN to "Ağıllı Bildirişlər",
            AppLanguage.TURKISH to "Akıllı Bildirimler",
            AppLanguage.ARABIC to "التنبيهات الذكية"
        ),
        "ask_placeholder" to mapOf(
            AppLanguage.ENGLISH to "Ask Gemini AI equipment or rental specs...",
            AppLanguage.PERSIAN to "سوال خود درباره ماشین‌آلات را از هوش مصنوعی بپرسید...",
            AppLanguage.AZERBAIJAN to "Texnika barədə AI-a sual verin...",
            AppLanguage.TURKISH to "Yapay zekaya ekipman sorusu sorun...",
            AppLanguage.ARABIC to "إسأل الذكاء الاصطناعي عن المعدات..."
        ),
        "btn_generate" to mapOf(
            AppLanguage.ENGLISH to "Generate AI Analysis",
            AppLanguage.PERSIAN to "تولید تحلیل هوشمند",
            AppLanguage.AZERBAIJAN to "AI Analizi Yaradın",
            AppLanguage.TURKISH to "YZ Analizi Oluştur",
            AppLanguage.ARABIC to "إنشاء تحليل الذكاء الاصطناعي"
        )
    )

    fun getTranslation(key: String, language: AppLanguage): String {
        val map = translations[key]
        return map?.get(language) ?: map?.get(AppLanguage.ENGLISH) ?: key
    }
}
