package com.shashatarjim.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.shashatarjim.app.model.AppSettings
import com.shashatarjim.app.model.CaptureEngineMode
import com.shashatarjim.app.model.HistoryItem
import com.shashatarjim.app.model.TranslationMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists user settings and translation history locally with zero external dependencies.
 */
class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("shasha_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _history = MutableStateFlow(loadHistory())
    val history: StateFlow<List<HistoryItem>> = _history.asStateFlow()

    private fun loadSettings(): AppSettings {
        val raw = prefs.getString("settings", null) ?: return AppSettings()
        return runCatching { gson.fromJson(raw, AppSettings::class.java) }.getOrNull() ?: AppSettings()
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit().putString("settings", gson.toJson(next)).apply()
    }

    fun setSourceLang(code: String) = updateSettings { it.copy(sourceLang = code) }
    fun setTargetLang(code: String) = updateSettings { it.copy(targetLang = code) }
    fun setTranslationMode(mode: TranslationMode) = updateSettings { it.copy(translationMode = mode) }
    fun setCaptureMode(mode: CaptureEngineMode) = updateSettings { it.copy(captureMode = mode) }

    fun swapLanguages() {
        val s = _settings.value
        val newSrc = if (s.sourceLang == "auto") "en" else s.targetLang
        val newDst = if (s.sourceLang == "auto") "ar" else s.sourceLang
        updateSettings { it.copy(sourceLang = newSrc, targetLang = newDst) }
    }

    private fun loadHistory(): List<HistoryItem> {
        val raw = prefs.getString("history", null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<HistoryItem>>() {}.type
            gson.fromJson<List<HistoryItem>>(raw, type)
        }.getOrNull() ?: emptyList()
    }

    fun addHistoryItem(item: HistoryItem) {
        val updated = (_history.value.filterNot {
            it.sourceText == item.sourceText && it.targetLang == item.targetLang
        }).toMutableList()
        updated.add(0, item)
        val trimmed = updated.take(60)
        _history.value = trimmed
        prefs.edit().putString("history", gson.toJson(trimmed)).apply()
    }

    fun clearHistory() {
        _history.value = emptyList()
        prefs.edit().remove("history").apply()
    }
}
