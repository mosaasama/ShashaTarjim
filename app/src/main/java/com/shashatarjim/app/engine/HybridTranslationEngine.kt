package com.shashatarjim.app.engine

import com.shashatarjim.app.model.DialectEntry
import com.shashatarjim.app.model.MatchedDialectTerm
import com.shashatarjim.app.model.TranslationMode
import com.shashatarjim.app.model.TranslationResult
import java.util.Collections
import java.util.concurrent.atomic.AtomicInteger

/**
 * Ultra-fast hybrid offline translation pipeline:
 * 1. Sub-millisecond LRU cache check
 * 2. Exact & greedy longest-match colloquial/slang dictionary matching (with Iraqi Jilfi priority!)
 * 3. Pre-normalization of colloquial source words into formal equivalents before ML Kit offline translation
 * 4. Optional ML Kit On-Device Translation for full sentence accuracy across 50+ languages
 * 5. Dual output generation: Formal (فصحى/رسمي) + Colloquial (عامي/جلفي عراقي)
 */
class HybridTranslationEngine(
    private val dictionaryRepo: DialectDictionaryRepository,
    private val modelManager: OfflineModelManager? = null
) {
    private val maxCacheEntries = 500
    private val cache: MutableMap<String, TranslationResult> = Collections.synchronizedMap(
        object : LinkedHashMap<String, TranslationResult>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, TranslationResult>?): Boolean {
                return size > maxCacheEntries
            }
        }
    )
    val cacheHits = AtomicInteger(0)

    fun clearCache() {
        cache.clear()
        cacheHits.set(0)
    }

    suspend fun translate(
        rawText: String,
        requestedSourceLang: String = "auto",
        targetLang: String = "ar",
        mode: TranslationMode = TranslationMode.AUTO_SMART,
        preferIraqiJilfi: Boolean = true
    ): TranslationResult {
        val startNs = System.nanoTime()
        val text = rawText.trim()
        if (text.isEmpty()) {
            return TranslationResult(
                sourceText = "",
                sourceLang = requestedSourceLang,
                targetLang = targetLang,
                primaryTranslation = "",
                formalTranslation = "",
                colloquialTranslation = "",
                normalizedSource = ""
            )
        }

        val resolvedSource = if (requestedSourceLang == "auto") {
            TextNormalizer.detectLanguage(text)
        } else {
            requestedSourceLang
        }

        val cacheKey = "${resolvedSource}|${targetLang}|${mode.name}|${preferIraqiJilfi}|${text.lowercase()}"
        cache.get(cacheKey)?.let { cached ->
            cacheHits.incrementAndGet()
            return cached.copy(fromCache = true, latencyMs = 0L)
        }

        // Step 1: Check direct exact / variant / reverse match (highest accuracy for idioms & slang)
        val exactEntry = dictionaryRepo.lookupExact(text)
        if (exactEntry != null) {
            val isForeignToArabic = targetLang == "ar" &&
                exactEntry.sourcePackId !in listOf("iraqi_jilfi", "arabic_other_dialects", "kurdish_phrases")
            val formalOut = if (isForeignToArabic) {
                val formalSourcePhrase = exactEntry.formal.split('/').first().trim()
                val sourceCodeForMl = entrySourceLang(exactEntry)
                modelManager?.translateOfflineIfReady(formalSourcePhrase, sourceCodeForMl, "ar")
                    ?: exactEntry.colloquial.ifEmpty { exactEntry.formal }
            } else {
                pickFormalForTarget(exactEntry, targetLang)
            }
            val colOut = pickColloquialForTarget(exactEntry, targetLang, preferIraqiJilfi)
            val primary = when (mode) {
                TranslationMode.COL_TO_FORMAL -> formalOut
                TranslationMode.FORMAL_TO_COL -> colOut
                TranslationMode.AUTO_SMART -> if (preferIraqiJilfi && targetLang == "ar") colOut else formalOut
            }
            val matched = listOf(
                MatchedDialectTerm(
                    originalSpan = text,
                    formalMeaning = formalOut,
                    colloquialMeaning = colOut,
                    dialectTag = exactEntry.dialectTag,
                    noteAr = exactEntry.noteAr,
                    category = exactEntry.category
                )
            )
            val result = TranslationResult(
                sourceText = text,
                sourceLang = resolvedSource,
                targetLang = targetLang,
                primaryTranslation = primary,
                formalTranslation = formalOut,
                colloquialTranslation = colOut,
                normalizedSource = TextNormalizer.normalizeForLookup(text),
                detectedDialectTag = exactEntry.dialectTag,
                matchedTerms = matched,
                engineUsed = "offline_dialect_exact",
                latencyMs = elapsedMs(startNs)
            )
            cache.put(cacheKey, result)
            return result
        }

        // Step 2: Greedy longest-match phrase scanning inside full sentences
        val tokens = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val phraseMatches = dictionaryRepo.findMatchesInSentence(tokens)
        val matchedTerms = phraseMatches.map { pm ->
            MatchedDialectTerm(
                originalSpan = pm.surface,
                formalMeaning = pickFormalForTarget(pm.entry, targetLang),
                colloquialMeaning = pickColloquialForTarget(pm.entry, targetLang, preferIraqiJilfi),
                dialectTag = pm.entry.dialectTag,
                noteAr = pm.entry.noteAr,
                category = pm.entry.category
            )
        }
        val detectedTag = phraseMatches.firstOrNull()?.entry?.dialectTag

        // Build pre-normalized sentence (slang -> formal in source language) for dramatically better ML Kit accuracy
        val normalizedFormalSentence = buildReplacedSentence(tokens, phraseMatches) { entry ->
            if (resolvedSource == targetLang) {
                pickFormalForTarget(entry, targetLang)
            } else {
                entry.formal.split('/').first().trim().ifEmpty { entry.term }
            }
        }

        val colloquialReplacedSentence = buildReplacedSentence(tokens, phraseMatches) { entry ->
            pickColloquialForTarget(entry, targetLang, preferIraqiJilfi)
        }

        val formalReplacedSentence = buildReplacedSentence(tokens, phraseMatches) { entry ->
            pickFormalForTarget(entry, targetLang)
        }

        // Step 3: If same language (e.g., Iraqi Jilfi -> MSA Arabic, or English Slang -> Formal English)
        if (resolvedSource == targetLang) {
            val formalOut = if (phraseMatches.isNotEmpty()) formalReplacedSentence else text
            val colOut = if (phraseMatches.isNotEmpty()) colloquialReplacedSentence else text
            val primary = if (mode == TranslationMode.FORMAL_TO_COL) colOut else formalOut
            val result = TranslationResult(
                sourceText = text,
                sourceLang = resolvedSource,
                targetLang = targetLang,
                primaryTranslation = primary,
                formalTranslation = formalOut,
                colloquialTranslation = colOut,
                normalizedSource = normalizedFormalSentence,
                detectedDialectTag = detectedTag,
                matchedTerms = matchedTerms,
                engineUsed = if (phraseMatches.isNotEmpty()) "offline_dialect_normalize" else "passthrough",
                latencyMs = elapsedMs(startNs)
            )
            cache.put(cacheKey, result)
            return result
        }

        // Step 4: Try ML Kit On-Device Translation on the pre-normalized sentence (offline only!)
        val mlKitInput = if (phraseMatches.isNotEmpty()) normalizedFormalSentence else text
        val mlKitResult = modelManager?.translateOfflineIfReady(mlKitInput, resolvedSource, targetLang)

        val finalFormal: String
        val finalColloquial: String
        val engineUsed: String

        if (mlKitResult != null) {
            finalFormal = mlKitResult
            // Light target colloquialization if user wants Iraqi Jilfi or slang output
            finalColloquial = if (phraseMatches.isNotEmpty() && phraseMatches.size == 1 && tokens.size <= 4) {
                pickColloquialForTarget(phraseMatches.first().entry, targetLang, preferIraqiJilfi)
            } else {
                colloquializeTarget(mlKitResult, targetLang, preferIraqiJilfi)
            }
            engineUsed = if (phraseMatches.isNotEmpty()) "hybrid_dialect_mlkit" else "offline_mlkit"
        } else if (phraseMatches.isNotEmpty()) {
            // Instant offline dictionary substitution even before downloading ML Kit packs!
            finalFormal = formalReplacedSentence
            finalColloquial = colloquialReplacedSentence
            engineUsed = "offline_dialect_partial"
        } else {
            // Graceful guidance when neither dialect entry nor ML Kit pack is available offline yet
            finalFormal = "[حمّل حزمة ${targetLang.uppercase()} للعمل أوفلاين] $text"
            finalColloquial = finalFormal
            engineUsed = "model_missing"
        }

        val primary = when (mode) {
            TranslationMode.COL_TO_FORMAL -> finalFormal
            TranslationMode.FORMAL_TO_COL -> finalColloquial
            TranslationMode.AUTO_SMART -> {
                if (detectedTag != null && phraseMatches.size == 1 && tokens.size <= 3) {
                    if (preferIraqiJilfi && targetLang == "ar") finalColloquial else finalFormal
                } else {
                    finalFormal
                }
            }
        }

        val result = TranslationResult(
            sourceText = text,
            sourceLang = resolvedSource,
            targetLang = targetLang,
            primaryTranslation = primary,
            formalTranslation = finalFormal,
            colloquialTranslation = finalColloquial,
            normalizedSource = normalizedFormalSentence,
            detectedDialectTag = detectedTag,
            matchedTerms = matchedTerms,
            engineUsed = engineUsed,
            latencyMs = elapsedMs(startNs)
        )
        cache.put(cacheKey, result)
        return result
    }

    private fun buildReplacedSentence(
        tokens: List<String>,
        matches: List<DialectDictionaryRepository.PhraseMatch>,
        selector: (DialectEntry) -> String
    ): String {
        if (matches.isEmpty()) return tokens.joinToString(" ")
        val out = StringBuilder()
        var i = 0
        var mIdx = 0
        while (i < tokens.size) {
            val match = matches.getOrNull(mIdx)
            if (match != null && match.startIndex == i) {
                val replacement = selector(match.entry).split('/').first().trim()
                if (out.isNotEmpty()) out.append(' ')
                out.append(replacement)
                i = match.endExclusive
                mIdx++
            } else {
                if (out.isNotEmpty()) out.append(' ')
                out.append(tokens[i])
                i++
            }
        }
        return out.toString()
    }

    private fun pickFormalForTarget(entry: DialectEntry, targetLang: String): String {
        val raw = when (targetLang) {
            "ar" -> if (entry.sourcePackId in listOf("iraqi_jilfi", "arabic_other_dialects", "kurdish_phrases")) {
                entry.formal
            } else {
                // For foreign slang packs, 'colloquial' is Iraqi Arabic and 'formal' is source formal
                entry.formal.ifEmpty { entry.colloquial }
            }
            "en" -> entry.en.ifEmpty { entry.formal }
            "de" -> entry.de.ifEmpty { entry.formal }
            "tr" -> entry.tr.ifEmpty { entry.formal }
            "ku" -> entry.ku.ifEmpty { entry.formal }
            else -> entry.en.ifEmpty { entry.formal }
        }
        return raw.split('/').first().trim().ifEmpty { entry.term }
    }

    private fun pickColloquialForTarget(
        entry: DialectEntry,
        targetLang: String,
        preferIraqiJilfi: Boolean
    ): String {
        val raw = when (targetLang) {
            "ar" -> if (preferIraqiJilfi) {
                entry.colloquial.ifEmpty { entry.formal }
            } else {
                entry.formal.ifEmpty { entry.colloquial }
            }
            "en" -> entry.en.ifEmpty { entry.formal }
            "de" -> entry.de.ifEmpty { entry.formal }
            "tr" -> entry.tr.ifEmpty { entry.formal }
            "ku" -> entry.ku.ifEmpty { entry.formal }
            else -> entry.en.ifEmpty { entry.formal }
        }
        return raw.split('/').first().trim().ifEmpty { entry.term }
    }

    /**
     * Converts common MSA formal phrases output by ML Kit into authentic Iraqi Jilfi expressions
     * when the user enables colloquial Iraqi output!
     */
    private fun colloquializeTarget(text: String, targetLang: String, preferIraqiJilfi: Boolean): String {
        if (targetLang != "ar" || !preferIraqiJilfi) return text
        var s = text
        val msaToIraqi = listOf(
            "كيف حالك" to "شلونك",
            "ماذا تفعل" to "شدتسوي",
            "لا أعلم" to "مدري",
            "لا أعرف" to "مدري",
            "لا بأس" to "ما يخالف",
            "لا مشكلة" to "ماكو مشكلة",
            "لا يوجد" to "ماكو",
            "لا تقلق" to "لا تشيل هم",
            "الآن" to "هسة",
            "غداً" to "باجر",
            "غدا" to "باجر",
            "أريد" to "أريد",
            "لا أريد" to "ما أريد",
            "قليلاً" to "شوية",
            "قليلا" to "شوية",
            "كثيراً" to "هواية",
            "كثيرا" to "هواية",
            "جداً" to "كلش",
            "جدا" to "كلش",
            "اتركني" to "عوفني",
            "أعطني" to "انطيني",
            "انتبه" to "دير بالك",
            "على مهلك" to "على كيفك",
            "شكراً لك" to "تسلم",
            "شكرا لك" to "تسلم",
            "ما الجديد" to "شكو ماكو",
            "ما الأمر" to "شالسالفة"
        )
        for ((msa, jilfi) in msaToIraqi) {
            if (s.contains(msa)) {
                s = s.replace(msa, jilfi)
            }
        }
        return s
    }

    private fun entrySourceLang(entry: DialectEntry): String = when (entry.sourcePackId) {
        "english_slang" -> "en"
        "german_slang" -> "de"
        "turkish_slang" -> "tr"
        "kurdish_phrases" -> "ku"
        else -> "ar"
    }

    private fun elapsedMs(startNs: Long): Long {
        return ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(0L)
    }
}
