package com.shashatarjim.app.model

import android.graphics.Rect

/**
 * Translation register mode controlling formal vs. colloquial/slang output.
 */
enum class TranslationMode(val labelAr: String, val labelEn: String, val descriptionAr: String) {
    AUTO_SMART(
        labelAr = "ذكي تلقائي",
        labelEn = "Smart Auto",
        descriptionAr = "يكتشف العامية والجلفية تلقائياً ويعرض المعنى الرسمي والعامي معاً"
    ),
    COL_TO_FORMAL(
        labelAr = "عامي ← رسمي (فصحى)",
        labelEn = "Slang → Formal",
        descriptionAr = "يحوّل اللهجات العامية والجلفية والمصطلحات الدارجة إلى لغة رسمية دقيقة"
    ),
    FORMAL_TO_COL(
        labelAr = "رسمي ← عامي (جلفي)",
        labelEn = "Formal → Slang",
        descriptionAr = "يترجم النص بالمصطلحات العامية اليومية (مع أولوية للجلفية العراقية)"
    )
}

enum class CaptureEngineMode(val labelAr: String, val descriptionAr: String) {
    HYBRID_AUTO("تلقائي ذكي", "يستخدم قارئ الشاشة أولاً للسرعة الفائقة ثم التصوير OCR للنصوص داخل الصور والألعاب"),
    ACCESSIBILITY_ONLY("قارئ الشاشة فقط", "أسرع استجابة وبدون نافذة إذن التقاط الشاشة"),
    OCR_SCREENSHOT("تصوير الشاشة OCR", "دقيق للنصوص داخل الصور والفيديوهات والألعاب")
}

data class LanguageInfo(
    val code: String,
    val nameAr: String,
    val nativeName: String,
    val flagEmoji: String,
    val mlKitCode: String? = null,
    val isFeatured: Boolean = false,
    val hasColloquialPack: Boolean = false,
    val colloquialPackLabel: String = "",
    val estimatedSizeMb: Int = 30
)

data class DialectEntry(
    val term: String = "",
    val variants: List<String> = emptyList(),
    val formal: String = "",
    val colloquial: String = "",
    val en: String = "",
    val de: String = "",
    val tr: String = "",
    val ku: String = "",
    val dialectTag: String = "",
    val category: String = "",
    val noteAr: String = "",
    val example: String = "",
    val sourcePackId: String = ""
)

data class DialectPack(
    val packId: String = "",
    val language: String = "",
    val dialect: String = "",
    val displayName: String = "",
    val version: Int = 1,
    val entries: List<DialectEntry> = emptyList()
)

data class MatchedDialectTerm(
    val originalSpan: String,
    val formalMeaning: String,
    val colloquialMeaning: String,
    val dialectTag: String,
    val noteAr: String,
    val category: String
)

data class TranslationResult(
    val sourceText: String,
    val sourceLang: String,
    val targetLang: String,
    val primaryTranslation: String,
    val formalTranslation: String,
    val colloquialTranslation: String,
    val normalizedSource: String,
    val detectedDialectTag: String? = null,
    val matchedTerms: List<MatchedDialectTerm> = emptyList(),
    val engineUsed: String = "offline_dialect",
    val latencyMs: Long = 0L,
    val fromCache: Boolean = false
)

data class ScreenTextBlock(
    val text: String,
    val bounds: Rect,
    val source: String = "accessibility" // "accessibility" or "ocr"
)

data class TranslatedOverlayBox(
    val originalText: String,
    val bounds: Rect,
    val translation: TranslationResult,
    val isColloquialMatch: Boolean
)

data class HistoryItem(
    val id: Long = System.currentTimeMillis(),
    val sourceText: String,
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String,
    val dialectTag: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class DownloadState(
    val isDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val error: String? = null
)

enum class SourceFilterMode(val labelAr: String, val descriptionAr: String) {
    AUTO_ALL(
        labelAr = "ترجمة تلقائية (كل اللغات)",
        descriptionAr = "يكتشف لغة كل نص تلقائياً ويترجم جميع النصوص الظاهرة"
    ),
    ONLY_SELECTED_LANGUAGE(
        labelAr = "هذه اللغة فقط",
        descriptionAr = "يترجم فقط النصوص المكتوبة بلغة المصدر المختارة ويتجاهل بقية اللغات"
    )
}

enum class ThemeMode(val labelAr: String) {
    SYSTEM("حسب النظام"),
    DARK("المظلم"),
    LIGHT("المشرق")
}

data class OverlayColorPreset(
    val id: String,
    val labelAr: String,
    val bgHex: String,
    val borderHex: String,
    val textHex: String,
    val slangBgHex: String,
    val slangBorderHex: String,
    val slangTextHex: String
)

object OverlayColorPresets {
    val presets: List<OverlayColorPreset> = listOf(
        OverlayColorPreset(
            id = "emerald",
            labelAr = "زمردي",
            bgHex = "#082F2D",
            borderHex = "#2DD4BF",
            textHex = "#FFFFFF",
            slangBgHex = "#45270A",
            slangBorderHex = "#F59E0B",
            slangTextHex = "#FDE68A"
        ),
        OverlayColorPreset(
            id = "royal_blue",
            labelAr = "أزرق ملكي",
            bgHex = "#0C2340",
            borderHex = "#38BDF8",
            textHex = "#FFFFFF",
            slangBgHex = "#3F2A08",
            slangBorderHex = "#FBBF24",
            slangTextHex = "#FEF08A"
        ),
        OverlayColorPreset(
            id = "violet",
            labelAr = "بنفسجي",
            bgHex = "#24163B",
            borderHex = "#C084FC",
            textHex = "#FFFFFF",
            slangBgHex = "#4A1D2C",
            slangBorderHex = "#FB7185",
            slangTextHex = "#FECDD3"
        ),
        OverlayColorPreset(
            id = "obsidian",
            labelAr = "أسود زجاجي",
            bgHex = "#111827",
            borderHex = "#94A3B8",
            textHex = "#F8FAFC",
            slangBgHex = "#3B2506",
            slangBorderHex = "#F59E0B",
            slangTextHex = "#FDE68A"
        ),
        OverlayColorPreset(
            id = "amber",
            labelAr = "ذهبي دافئ",
            bgHex = "#3A2206",
            borderHex = "#F59E0B",
            textHex = "#FEF3C7",
            slangBgHex = "#0F3D37",
            slangBorderHex = "#2DD4BF",
            slangTextHex = "#CCFBF1"
        ),
        OverlayColorPreset(
            id = "crisp_light",
            labelAr = "أبيض مشرق",
            bgHex = "#F8FAFC",
            borderHex = "#0D9488",
            textHex = "#0F172A",
            slangBgHex = "#FEF3C7",
            slangBorderHex = "#D97706",
            slangTextHex = "#78350F"
        )
    )

    val normalBgSwatches = listOf("#082F2D", "#0C2340", "#24163B", "#111827", "#3A2206", "#064E3B", "#F8FAFC")
    val borderSwatches = listOf("#2DD4BF", "#38BDF8", "#C084FC", "#F59E0B", "#FB7185", "#4ADE80", "#0D9488")
    val textSwatches = listOf("#FFFFFF", "#FDE68A", "#CCFBF1", "#E0F2FE", "#0F172A")
}

data class AppSettings(
    val sourceLang: String = "auto",
    val targetLang: String = "ar",
    val sourceFilterMode: SourceFilterMode = SourceFilterMode.AUTO_ALL,
    val translationMode: TranslationMode = TranslationMode.AUTO_SMART,
    val captureMode: CaptureEngineMode = CaptureEngineMode.HYBRID_AUTO,
    val preferIraqiJilfiOutput: Boolean = true,
    val highlightSlangOnOverlay: Boolean = true,
    val wifiOnlyDownloads: Boolean = false,
    val overlayOpacity: Float = 0.92f,
    val overlayFontScale: Float = 1.0f,
    val overlayBgColorHex: String = "#082F2D",
    val overlayBorderColorHex: String = "#2DD4BF",
    val overlayTextColorHex: String = "#FFFFFF",
    val overlaySlangBgColorHex: String = "#45270A",
    val overlaySlangBorderColorHex: String = "#F59E0B",
    val overlaySlangTextColorHex: String = "#FDE68A",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hasCompletedOnboarding: Boolean = false
)
