package com.shashatarjim.app.model

import com.google.mlkit.nl.translate.TranslateLanguage

/**
 * Curated global language catalog featuring Arabic (with deep Iraqi Jilfi support),
 * English, German, Turkish, Kurdish (Sorani/Kurmanji), and 45+ world languages
 * supported offline by ML Kit On-Device Translation.
 */
object LanguageCatalog {

    val AUTO_DETECT = LanguageInfo(
        code = "auto",
        nameAr = "كشف تلقائي",
        nativeName = "Auto Detect",
        flagEmoji = "🌐",
        mlKitCode = null
    )

    val allLanguages: List<LanguageInfo> = listOf(
        // Featured core languages
        LanguageInfo(
            code = "ar",
            nameAr = "العربية",
            nativeName = "العربية (فصحى + جلفية عراقية)",
            flagEmoji = "🇮🇶",
            mlKitCode = TranslateLanguage.ARABIC,
            isFeatured = true,
            hasColloquialPack = true,
            colloquialPackLabel = "جلفية عراقية + مصري + خليجي + شامي + مغاربي",
            estimatedSizeMb = 32
        ),
        LanguageInfo(
            code = "en",
            nameAr = "الإنكليزية",
            nativeName = "English (Formal + Slang)",
            flagEmoji = "🇺🇸",
            mlKitCode = TranslateLanguage.ENGLISH,
            isFeatured = true,
            hasColloquialPack = true,
            colloquialPackLabel = "Slang + Chat Abbreviations + Idioms",
            estimatedSizeMb = 30
        ),
        LanguageInfo(
            code = "de",
            nameAr = "الألمانية",
            nativeName = "Deutsch (Hochdeutsch + Slang)",
            flagEmoji = "🇩🇪",
            mlKitCode = TranslateLanguage.GERMAN,
            isFeatured = true,
            hasColloquialPack = true,
            colloquialPackLabel = "Umgangssprache + Jugendslang",
            estimatedSizeMb = 31
        ),
        LanguageInfo(
            code = "tr",
            nameAr = "التركية",
            nativeName = "Türkçe (Resmi + Günlük/Argo)",
            flagEmoji = "🇹🇷",
            mlKitCode = TranslateLanguage.TURKISH,
            isFeatured = true,
            hasColloquialPack = true,
            colloquialPackLabel = "Günlük Konuşma + Sokak Dili",
            estimatedSizeMb = 30
        ),
        LanguageInfo(
            code = "ku",
            nameAr = "الكردية",
            nativeName = "کوردی (سۆرانی / کۆرمانجی)",
            flagEmoji = "☀️",
            mlKitCode = null, // Handled by bundled offline Kurdish dictionary engine
            isFeatured = true,
            hasColloquialPack = true,
            colloquialPackLabel = "قاموس مدمج سۆرانی + کۆرمانجی أوفلاين",
            estimatedSizeMb = 2
        ),

        // Global languages (ML Kit downloadable offline packs)
        LanguageInfo("fr", "الفرنسية", "Français", "🇫🇷", TranslateLanguage.FRENCH, estimatedSizeMb = 31),
        LanguageInfo("es", "الإسبانية", "Español", "🇪🇸", TranslateLanguage.SPANISH, estimatedSizeMb = 30),
        LanguageInfo("ru", "الروسية", "Русский", "🇷🇺", TranslateLanguage.RUSSIAN, estimatedSizeMb = 33),
        LanguageInfo("it", "الإيطالية", "Italiano", "🇮🇹", TranslateLanguage.ITALIAN, estimatedSizeMb = 30),
        LanguageInfo("fa", "الفارسية", "فارسی", "🇮🇷", TranslateLanguage.PERSIAN, estimatedSizeMb = 32),
        LanguageInfo("ur", "الأردية", "اردو", "🇵🇰", TranslateLanguage.URDU, estimatedSizeMb = 31),
        LanguageInfo("zh", "الصينية", "中文", "🇨🇳", TranslateLanguage.CHINESE, estimatedSizeMb = 36),
        LanguageInfo("ja", "اليابانية", "日本語", "🇯🇵", TranslateLanguage.JAPANESE, estimatedSizeMb = 34),
        LanguageInfo("ko", "الكورية", "한국어", "🇰🇷", TranslateLanguage.KOREAN, estimatedSizeMb = 33),
        LanguageInfo("pt", "البرتغالية", "Português", "🇵🇹", TranslateLanguage.PORTUGUESE, estimatedSizeMb = 30),
        LanguageInfo("nl", "الهولندية", "Nederlands", "🇳🇱", TranslateLanguage.DUTCH, estimatedSizeMb = 30),
        LanguageInfo("sv", "السويدية", "Svenska", "🇸🇪", TranslateLanguage.SWEDISH, estimatedSizeMb = 29),
        LanguageInfo("pl", "البولندية", "Polski", "🇵🇱", TranslateLanguage.POLISH, estimatedSizeMb = 31),
        LanguageInfo("uk", "الأوكرانية", "Українська", "🇺🇦", TranslateLanguage.UKRAINIAN, estimatedSizeMb = 32),
        LanguageInfo("el", "اليونانية", "Ελληνικά", "🇬🇷", TranslateLanguage.GREEK, estimatedSizeMb = 31),
        LanguageInfo("hi", "الهندية", "हिन्दी", "🇮🇳", TranslateLanguage.HINDI, estimatedSizeMb = 33),
        LanguageInfo("bn", "البنغالية", "বাংলা", "🇧🇩", TranslateLanguage.BENGALI, estimatedSizeMb = 32),
        LanguageInfo("id", "الإندونيسية", "Bahasa Indonesia", "🇮🇩", TranslateLanguage.INDONESIAN, estimatedSizeMb = 29),
        LanguageInfo("ms", "الملايوية", "Bahasa Melayu", "🇲🇾", TranslateLanguage.MALAY, estimatedSizeMb = 29),
        LanguageInfo("th", "التايلاندية", "ไทย", "🇹🇭", TranslateLanguage.THAI, estimatedSizeMb = 32),
        LanguageInfo("vi", "الفيتنامية", "Tiếng Việt", "🇻🇳", TranslateLanguage.VIETNAMESE, estimatedSizeMb = 30),
        LanguageInfo("ro", "الرومانية", "Română", "🇷🇴", TranslateLanguage.ROMANIAN, estimatedSizeMb = 30),
        LanguageInfo("cs", "التشيكية", "Čeština", "🇨🇿", TranslateLanguage.CZECH, estimatedSizeMb = 30),
        LanguageInfo("hu", "المجرية", "Magyar", "🇭🇺", TranslateLanguage.HUNGARIAN, estimatedSizeMb = 30),
        LanguageInfo("fi", "الفنلندية", "Suomi", "🇫🇮", TranslateLanguage.FINNISH, estimatedSizeMb = 30),
        LanguageInfo("da", "الدنماركية", "Dansk", "🇩🇰", TranslateLanguage.DANISH, estimatedSizeMb = 29),
        LanguageInfo("no", "النرويجية", "Norsk", "🇳🇴", TranslateLanguage.NORWEGIAN, estimatedSizeMb = 29),
        LanguageInfo("bg", "البلغارية", "Български", "🇧🇬", TranslateLanguage.BULGARIAN, estimatedSizeMb = 30),
        LanguageInfo("hr", "الكرواتية", "Hrvatski", "🇭🇷", TranslateLanguage.CROATIAN, estimatedSizeMb = 30),
        LanguageInfo("sk", "السلوفاكية", "Slovenčina", "🇸🇰", TranslateLanguage.SLOVAK, estimatedSizeMb = 30),
        LanguageInfo("sl", "السلوفينية", "Slovenščina", "🇸🇮", TranslateLanguage.SLOVENIAN, estimatedSizeMb = 29),
        LanguageInfo("ca", "الكتالونية", "Català", "🇪🇸", TranslateLanguage.CATALAN, estimatedSizeMb = 29),
        LanguageInfo("he", "العبرية", "עברית", "🇮🇱", TranslateLanguage.HEBREW, estimatedSizeMb = 31),
        LanguageInfo("sw", "السواحيلية", "Kiswahili", "🇰🇪", TranslateLanguage.SWAHILI, estimatedSizeMb = 28),
        LanguageInfo("tl", "الفلبينية", "Tagalog", "🇵🇭", TranslateLanguage.TAGALOG, estimatedSizeMb = 28),
        LanguageInfo("sq", "الألبانية", "Shqip", "🇦🇱", TranslateLanguage.ALBANIAN, estimatedSizeMb = 29),
        LanguageInfo("ka", "الجورجية", "ქართული", "🇬🇪", TranslateLanguage.GEORGIAN, estimatedSizeMb = 31),
        LanguageInfo("lt", "الليتوانية", "Lietuvių", "🇱🇹", TranslateLanguage.LITHUANIAN, estimatedSizeMb = 29),
        LanguageInfo("lv", "اللاتفية", "Latviešu", "🇱🇻", TranslateLanguage.LATVIAN, estimatedSizeMb = 29),
        LanguageInfo("et", "الإستونية", "Eesti", "🇪🇪", TranslateLanguage.ESTONIAN, estimatedSizeMb = 29),
        LanguageInfo("af", "الأفريقانية", "Afrikaans", "🇿🇦", TranslateLanguage.AFRIKAANS, estimatedSizeMb = 28),
        LanguageInfo("be", "البيلاروسية", "Беларуская", "🇧🇾", TranslateLanguage.BELARUSIAN, estimatedSizeMb = 30),
        LanguageInfo("is", "الأيسلندية", "Íslenska", "🇮🇸", TranslateLanguage.ICELANDIC, estimatedSizeMb = 29),
        LanguageInfo("ga", "الأيرلندية", "Gaeilge", "🇮🇪", TranslateLanguage.IRISH, estimatedSizeMb = 29),
        LanguageInfo("ta", "التاميلية", "தமிழ்", "🇮🇳", TranslateLanguage.TAMIL, estimatedSizeMb = 32),
        LanguageInfo("te", "التيلوغوية", "తెలుగు", "🇮🇳", TranslateLanguage.TELUGU, estimatedSizeMb = 32),
        LanguageInfo("mr", "الماراثية", "मराठी", "🇮🇳", TranslateLanguage.MARATHI, estimatedSizeMb = 31),
        LanguageInfo("gu", "الغوجاراتية", "ગુજરાતી", "🇮🇳", TranslateLanguage.GUJARATI, estimatedSizeMb = 31),
        LanguageInfo("kn", "الكانادا", "ಕನ್ನಡ", "🇮🇳", TranslateLanguage.KANNADA, estimatedSizeMb = 31)
    )

    val featuredLanguages: List<LanguageInfo> get() = allLanguages.filter { it.isFeatured }
    val worldLanguages: List<LanguageInfo> get() = allLanguages.filter { !it.isFeatured }

    fun findByCode(code: String): LanguageInfo {
        if (code == "auto") return AUTO_DETECT
        return allLanguages.firstOrNull { it.code == code } ?: allLanguages.first()
    }
}
