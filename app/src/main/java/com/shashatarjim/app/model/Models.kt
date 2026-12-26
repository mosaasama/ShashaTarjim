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

data class AppSettings(
    val sourceLang: String = "auto",
    val targetLang: String = "ar",
    val translationMode: TranslationMode = TranslationMode.AUTO_SMART,
    val captureMode: CaptureEngineMode = CaptureEngineMode.HYBRID_AUTO,
    val preferIraqiJilfiOutput: Boolean = true,
    val highlightSlangOnOverlay: Boolean = true,
    val wifiOnlyDownloads: Boolean = false,
    val overlayOpacity: Float = 0.90f,
    val overlayFontScale: Float = 1.0f,
    val darkTheme: Boolean = true
)
