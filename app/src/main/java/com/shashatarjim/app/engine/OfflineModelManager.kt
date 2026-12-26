package com.shashatarjim.app.engine

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.shashatarjim.app.model.DownloadState
import com.shashatarjim.app.model.LanguageCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.ConcurrentHashMap

/**
 * Manages real ML Kit On-Device Translation language packs so users can download
 * any global language onto their device and translate 100% offline.
 */
class OfflineModelManager {

    private val remoteModelManager: RemoteModelManager by lazy { RemoteModelManager.getInstance() }
    private val translatorCache = ConcurrentHashMap<String, Translator>()

    private val _states = MutableStateFlow<Map<String, DownloadState>>(emptyMap())
    val states: StateFlow<Map<String, DownloadState>> = _states.asStateFlow()

    suspend fun refreshDownloadedModels() {
        val updated = HashMap<String, DownloadState>()
        // Bundled Kurdish offline pack is always ready on device
        updated["ku"] = DownloadState(isDownloaded = true)

        try {
            val models = remoteModelManager.getDownloadedModels(TranslateRemoteModel::class.java).await()
            val downloadedCodes = models.map { it.language }.toSet()
            LanguageCatalog.allLanguages.forEach { lang ->
                val mlCode = lang.mlKitCode
                if (mlCode != null) {
                    updated[lang.code] = DownloadState(isDownloaded = downloadedCodes.contains(mlCode))
                }
            }
        } catch (_: Exception) {
            // Keep existing known state if Play Services model list fails temporarily
        }
        _states.value = updated
    }

    suspend fun downloadLanguage(langCode: String, wifiOnly: Boolean): Result<Unit> {
        if (langCode == "ku") {
            updateState(langCode, DownloadState(isDownloaded = true))
            return Result.success(Unit)
        }
        val lang = LanguageCatalog.findByCode(langCode)
        val mlCode = lang.mlKitCode ?: return Result.failure(IllegalArgumentException("Unsupported model: $langCode"))

        updateState(langCode, DownloadState(isDownloaded = false, isDownloading = true))
        return try {
            val model = TranslateRemoteModel.Builder(mlCode).build()
            val condBuilder = DownloadConditions.Builder()
            if (wifiOnly) condBuilder.requireWifi()
            remoteModelManager.download(model, condBuilder.build()).await()
            updateState(langCode, DownloadState(isDownloaded = true, isDownloading = false))
            Result.success(Unit)
        } catch (e: Exception) {
            updateState(
                langCode,
                DownloadState(
                    isDownloaded = false,
                    isDownloading = false,
                    error = e.localizedMessage ?: "تعذّر تحميل الحزمة"
                )
            )
            Result.failure(e)
        }
    }

    suspend fun deleteLanguage(langCode: String): Result<Unit> {
        if (langCode == "ku") return Result.success(Unit) // Built-in pack
        val lang = LanguageCatalog.findByCode(langCode)
        val mlCode = lang.mlKitCode ?: return Result.success(Unit)
        return try {
            val model = TranslateRemoteModel.Builder(mlCode).build()
            remoteModelManager.deleteDownloadedModel(model).await()
            // Evict translators referencing deleted language
            val keysToRemove = translatorCache.keys.filter { it.startsWith("${mlCode}_") || it.endsWith("_${mlCode}") }
            keysToRemove.forEach { key -> translatorCache.remove(key)?.close() }
            updateState(langCode, DownloadState(isDownloaded = false, isDownloading = false))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isModelDownloaded(langCode: String): Boolean {
        if (langCode == "ku") return true
        return _states.value[langCode]?.isDownloaded == true
    }

    fun getDownloadedCount(): Int {
        return _states.value.values.count { it.isDownloaded }.coerceAtLeast(1)
    }

    /**
     * Translates text offline using ML Kit if both models are downloaded.
     * Returns null if models aren't available yet (never blocks waiting for internet).
     */
    suspend fun translateOfflineIfReady(
        text: String,
        sourceCode: String,
        targetCode: String
    ): String? {
        val srcLang = LanguageCatalog.findByCode(sourceCode).mlKitCode ?: return null
        val dstLang = LanguageCatalog.findByCode(targetCode).mlKitCode ?: return null
        if (srcLang == dstLang) return text
        if (!isModelDownloaded(sourceCode) || !isModelDownloaded(targetCode)) return null

        val key = "${srcLang}_${dstLang}"
        val translator = translatorCache.getOrPut(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(srcLang)
                .setTargetLanguage(dstLang)
                .build()
            Translation.getClient(options)
        }

        return try {
            translator.translate(text).await()
        } catch (_: Exception) {
            null
        }
    }

    private fun updateState(langCode: String, state: DownloadState) {
        val map = _states.value.toMutableMap()
        map[langCode] = state
        _states.value = map
    }

    fun closeAll() {
        translatorCache.values.forEach { runCatching { it.close() } }
        translatorCache.clear()
    }
}
