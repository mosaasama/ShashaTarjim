package com.shashatarjim.app.engine

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.shashatarjim.app.model.DialectEntry
import com.shashatarjim.app.model.DialectPack

/**
 * Loads all bundled offline dialect & slang JSON packs plus user-added custom slang entries.
 * Builds O(1) normalized lookup indexes supporting greedy longest-match phrase scanning.
 */
class DialectDictionaryRepository(
    private val context: Context? = null,
    private val gson: Gson = Gson()
) {
    private val packFiles = listOf(
        "dialects/iraqi_jilfi.json",
        "dialects/arabic_other_dialects.json",
        "dialects/english_slang.json",
        "dialects/german_slang.json",
        "dialects/turkish_slang.json",
        "dialects/kurdish_phrases.json"
    )

    private val customPrefsName = "shasha_custom_dictionary"
    private val customKey = "entries_json"

    private val _allEntries = mutableListOf<DialectEntry>()
    val allEntries: List<DialectEntry> get() = _allEntries

    // Normalized phrase -> DialectEntry (exact and aggressive keys)
    private val termIndex = HashMap<String, DialectEntry>(1024)
    private val aggressiveIndex = HashMap<String, DialectEntry>(1024)
    private var maxPhraseWords = 5

    // Reverse lookup: normalized formal / en / de / tr -> DialectEntry (for Formal -> Colloquial/Jilfi)
    private val reverseIndex = HashMap<String, DialectEntry>(1024)

    var loadedPackCount: Int = 0
        private set

    fun loadAll() {
        val ctx = context ?: return
        _allEntries.clear()
        termIndex.clear()
        aggressiveIndex.clear()
        reverseIndex.clear()
        loadedPackCount = 0

        for (assetPath in packFiles) {
            try {
                ctx.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { reader ->
                    val pack = gson.fromJson(reader, DialectPack::class.java)
                    if (pack != null && pack.entries.isNotEmpty()) {
                        loadedPackCount++
                        pack.entries.forEach { raw ->
                            val entry = raw.copy(sourcePackId = pack.packId)
                            registerEntry(entry)
                        }
                    }
                }
            } catch (_: Exception) {
                // Skip unreadable asset gracefully
            }
        }

        // Load user custom slang entries
        loadCustomEntries().forEach { entry ->
            registerEntry(entry)
        }
    }

    /**
     * Useful for JVM unit tests without an Android Context.
     */
    fun loadFromJsonStrings(jsonPacks: List<String>) {
        _allEntries.clear()
        termIndex.clear()
        aggressiveIndex.clear()
        reverseIndex.clear()
        loadedPackCount = 0

        for (rawJson in jsonPacks) {
            val pack = gson.fromJson(rawJson, DialectPack::class.java)
            if (pack != null && pack.entries.isNotEmpty()) {
                loadedPackCount++
                pack.entries.forEach { raw ->
                    registerEntry(raw.copy(sourcePackId = pack.packId))
                }
            }
        }
    }

    private fun registerEntry(entry: DialectEntry) {
        _allEntries.add(entry)
        val keys = mutableListOf(entry.term)
        keys.addAll(entry.variants)

        for (k in keys) {
            val norm = TextNormalizer.normalizeForLookup(k)
            if (norm.isNotEmpty()) {
                termIndex.putIfAbsent(norm, entry)
                val wordCount = norm.split(' ').size
                if (wordCount > maxPhraseWords) maxPhraseWords = wordCount
            }
            val agg = TextNormalizer.normalizeAggressive(k)
            if (agg.isNotEmpty()) {
                aggressiveIndex.putIfAbsent(agg, entry)
            }
        }

        // Register reverse keys for Formal -> Colloquial / Jilfi translation
        val reverseCandidates = listOf(entry.formal, entry.en, entry.de, entry.tr, entry.ku)
        for (candidate in reverseCandidates) {
            candidate.split('/', '؟', '?').forEach { part ->
                val norm = TextNormalizer.normalizeForLookup(part)
                if (norm.length >= 2) {
                    reverseIndex.putIfAbsent(norm, entry)
                }
            }
        }
    }

    fun lookupExact(text: String): DialectEntry? {
        val norm = TextNormalizer.normalizeForLookup(text)
        termIndex[norm]?.let { return it }
        val agg = TextNormalizer.normalizeAggressive(text)
        aggressiveIndex[agg]?.let { return it }
        reverseIndex[norm]?.let { return it }
        return null
    }

    fun lookupByReverse(text: String): DialectEntry? {
        val norm = TextNormalizer.normalizeForLookup(text)
        return reverseIndex[norm]
    }

    /**
     * Scans a sentence using greedy longest-match phrase detection (up to maxPhraseWords).
     * Returns list of (startWordIndex, endWordIndexExclusive, matchedSurface, DialectEntry).
     */
    fun findMatchesInSentence(words: List<String>): List<PhraseMatch> {
        val matches = mutableListOf<PhraseMatch>()
        var i = 0
        while (i < words.size) {
            var matched: PhraseMatch? = null
            val maxLen = minOf(maxPhraseWords, words.size - i)
            for (len in maxLen downTo 1) {
                val slice = words.subList(i, i + len).joinToString(" ")
                val norm = TextNormalizer.normalizeForLookup(slice)
                val entry = termIndex[norm]
                    ?: aggressiveIndex[TextNormalizer.normalizeAggressive(slice)]
                    ?: (if (len >= 2) reverseIndex[norm] else null)
                if (entry != null) {
                    matched = PhraseMatch(i, i + len, slice, entry)
                    break
                }
            }
            if (matched != null) {
                matches.add(matched)
                i = matched.endExclusive
            } else {
                i++
            }
        }
        return matches
    }

    data class PhraseMatch(
        val startIndex: Int,
        val endExclusive: Int,
        val surface: String,
        val entry: DialectEntry
    )

    fun addCustomEntry(entry: DialectEntry) {
        val custom = loadCustomEntries().toMutableList()
        custom.add(0, entry.copy(sourcePackId = "custom"))
        saveCustomEntries(custom)
        registerEntry(entry.copy(sourcePackId = "custom"))
    }

    fun getEntriesForPack(packId: String): List<DialectEntry> {
        if (packId == "all") return _allEntries
        return _allEntries.filter { it.sourcePackId == packId }
    }

    fun countByPack(): Map<String, Int> {
        return _allEntries.groupingBy { it.sourcePackId }.eachCount()
    }

    private fun loadCustomEntries(): List<DialectEntry> {
        val ctx = context ?: return emptyList()
        val prefs = ctx.getSharedPreferences(customPrefsName, Context.MODE_PRIVATE)
        val raw = prefs.getString(customKey, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<DialectEntry>>() {}.type
            gson.fromJson(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCustomEntries(list: List<DialectEntry>) {
        val ctx = context ?: return
        val prefs = ctx.getSharedPreferences(customPrefsName, Context.MODE_PRIVATE)
        prefs.edit().putString(customKey, gson.toJson(list)).apply()
    }
}
