package com.shashatarjim.app.engine

/**
 * High-speed normalizer for Arabic (including Iraqi Jilfi characters چ / گ / پ),
 * Kurdish Sorani/Kurmanji, English, German, and Turkish colloquial text.
 */
object TextNormalizer {

    private val arabicDiacritics = Regex("[\\u064B-\\u065F\\u0670\\u0640]")
    private val repeatedLetters = Regex("(.)\\1{2,}")
    private val extraSpaces = Regex("\\s+")
    private val outerPunctuation = Regex("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$")

    private val kurdishSpecificChars = Regex("[ۆێڵڕژڤ]")
    private val arabicScriptRegex = Regex("[\\u0600-\\u06FF]")
    private val turkishSpecificRegex = Regex("[ğıİşŞğüöçĞÜÖÇ]")
    private val germanSpecificRegex = Regex("[äöüßÄÖÜ]")

    /**
     * Normalizes text for fast dictionary lookup while preserving word boundaries.
     * Collapses elongated slang like "شلوووونك" -> "شلوونك"/"شلونك" and strips tashkeel/tatweel.
     */
    fun normalizeForLookup(input: String): String {
        var s = input.trim().lowercase()
        // Remove Arabic diacritics & tatweel
        s = arabicDiacritics.replace(s, "")
        // Normalize Arabic letter variants
        s = s.replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ئ', 'ي')
            .replace('ؤ', 'و')
            .replace('ـ', ' ')
            // Normalize Iraqi/Persian phonetic variants for fuzzy lookup
            .replace('گ', 'ك')
            .replace('چ', 'ج')
            .replace('پ', 'ب')
            .replace('ڤ', 'ف')
            // Normalize Turkish/curly apostrophes
            .replace('’', '\'')
            .replace('‘', '\'')
        // Collapse 3+ repeated characters (e.g., "هلااااا" -> "هلا", "broooo" -> "bro")
        s = repeatedLetters.replace(s, "$1")
        // Normalize punctuation inside edges
        s = s.replace(Regex("[,!?.،؛؟:\"]+"), " ")
        s = extraSpaces.replace(s, " ").trim()
        return s
    }

    /**
     * Alternative aggressive normalization collapsing even double letters (e.g., "كللش" -> "كلش").
     */
    fun normalizeAggressive(input: String): String {
        val base = normalizeForLookup(input)
        return base.replace(Regex("(.)\\1+"), "$1")
    }

    fun stripOuterPunctuation(token: String): String {
        return outerPunctuation.replace(token.trim(), "")
    }

    /**
     * Fast offline script + dialect-hint language detector.
     */
    fun detectLanguage(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return "ar"

        // Check Kurdish Sorani distinctive characters first
        if (kurdishSpecificChars.containsMatchIn(trimmed)) return "ku"

        val lower = trimmed.lowercase()
        val hasArabicScript = arabicScriptRegex.containsMatchIn(trimmed)
        if (hasArabicScript) {
            val kuWords = listOf("چۆن", "سلاو", "دەست", "باش", "نازان", "سوپاس", "خوش", "ئە")
            if (kuWords.any { lower.contains(it) && !lower.contains("خوش ولد") }) {
                if (lower.contains("ە") || lower.contains("ڕ") || lower.contains("ڵ") || lower.contains("ۆ")) {
                    return "ku"
                }
            }
            return "ar"
        }

        // Distinctive script-level Latin characters first (avoids substring collisions like "naber" vs "aber")
        if (turkishSpecificRegex.containsMatchIn(lower) && !lower.contains('ä') && !lower.contains('ß')) {
            if (Regex("[ğıİşŞ]").containsMatchIn(trimmed)) return "tr"
        }
        if (germanSpecificRegex.containsMatchIn(lower) && !Regex("[ğıİşŞ]").containsMatchIn(trimmed)) {
            if (lower.contains('ä') || lower.contains('ß')) return "de"
        }

        // Kurdish Kurmanji latin indicators
        val kurmanjiWords = listOf("çawa yî", "spas", "sipas", "silav", "dest xweş", "ser çavan", "nizanim")
        if (kurmanjiWords.any { lower.contains(it) }) {
            return "ku"
        }

        // Turkish word-boundary indicators
        val turkishWordRegex = Regex("\\b(naber|kanka|eyvallah|boş ver|bosver|hadi|harbiden|helal|kolay gelsin|tamam|napıyon|sıkıntı|valla|bir|çok|değil)\\b")
        if (turkishWordRegex.containsMatchIn(lower) || Regex("[ğıİşŞ]").containsMatchIn(trimmed)) {
            return "tr"
        }

        // German word-boundary indicators
        val germanWordRegex = Regex("\\b(ich|nicht|was geht|digga|alter|krass|kein bock|keinen|und|das|aber|geht klar|mach|läuft)\\b")
        if (germanWordRegex.containsMatchIn(lower) || germanSpecificRegex.containsMatchIn(lower)) {
            return "de"
        }

        return "en"
    }
}
