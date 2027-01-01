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
        val parsed = runCatching { gson.fromJson(raw, AppSettings::class.java) }.getOrNull() ?: return AppSettings()
        val defaults = AppSettings()
        return parsed.copy(
            sourceLang = parsed.sourceLang.ifBlank { defaults.sourceLang },
            targetLang = parsed.targetLang.ifBlank { defaults.targetLang },
            sourceFilterMode = parsed.sourceFilterMode ?: defaults.sourceFilterMode,
            translationMode = parsed.translationMode ?: defaults.translationMode,
            captureMode = parsed.captureMode ?: defaults.captureMode,
            overlayOpacity = if (parsed.overlayOpacity in 0.4f..1.0f) parsed.overlayOpacity else defaults.overlayOpacity,
            overlayFontScale = if (parsed.overlayFontScale in 0.75f..1.45f) parsed.overlayFontScale else defaults.overlayFontScale,
            overlayBgColorHex = parsed.overlayBgColorHex.ifBlank { defaults.overlayBgColorHex },
            overlayBorderColorHex = parsed.overlayBorderColorHex.ifBlank { defaults.overlayBorderColorHex },
            overlayTextColorHex = parsed.overlayTextColorHex.ifBlank { defaults.overlayTextColorHex },
            overlaySlangBgColorHex = parsed.overlaySlangBgColorHex.ifBlank { defaults.overlaySlangBgColorHex },
            overlaySlangBorderColorHex = parsed.overlaySlangBorderColorHex.ifBlank { defaults.overlaySlangBorderColorHex },
            overlaySlangTextColorHex = parsed.overlaySlangTextColorHex.ifBlank { defaults.overlaySlangTextColorHex },
            themeMode = parsed.themeMode ?: defaults.themeMode
        )
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit().putString("settings", gson.toJson(next)).apply()
    }

    fun setSourceLang(code: String) = updateSettings { s ->
        val nextFilter = if (code == "auto") com.shashatarjim.app.model.SourceFilterMode.AUTO_ALL else s.sourceFilterMode
        s.copy(sourceLang = code, sourceFilterMode = nextFilter)
    }

    fun setTargetLang(code: String) = updateSettings { it.copy(targetLang = code) }

    fun setSourceFilterMode(mode: com.shashatarjim.app.model.SourceFilterMode) = updateSettings { s ->
        if (mode == com.shashatarjim.app.model.SourceFilterMode.ONLY_SELECTED_LANGUAGE && s.sourceLang == "auto") {
            val fallbackSrc = if (s.targetLang == "en") "ar" else "en"
            s.copy(sourceFilterMode = mode, sourceLang = fallbackSrc)
        } else if (mode == com.shashatarjim.app.model.SourceFilterMode.AUTO_ALL) {
            s.copy(sourceFilterMode = mode, sourceLang = "auto")
        } else {
            s.copy(sourceFilterMode = mode)
        }
    }

    fun setThemeMode(mode: com.shashatarjim.app.model.ThemeMode) = updateSettings { it.copy(themeMode = mode) }

    fun applyOverlayPreset(preset: com.shashatarjim.app.model.OverlayColorPreset) = updateSettings {
        it.copy(
            overlayBgColorHex = preset.bgHex,
            overlayBorderColorHex = preset.borderHex,
            overlayTextColorHex = preset.textHex,
            overlaySlangBgColorHex = preset.slangBgHex,
            overlaySlangBorderColorHex = preset.slangBorderHex,
            overlaySlangTextColorHex = preset.slangTextHex
        )
    }

    fun setOnboardingCompleted(completed: Boolean) = updateSettings { it.copy(hasCompletedOnboarding = completed) }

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
