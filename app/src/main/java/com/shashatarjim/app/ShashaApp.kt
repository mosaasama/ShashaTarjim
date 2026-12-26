package com.shashatarjim.app

import android.app.Application
import com.shashatarjim.app.data.AppPreferences
import com.shashatarjim.app.engine.DialectDictionaryRepository
import com.shashatarjim.app.engine.HybridTranslationEngine
import com.shashatarjim.app.engine.OfflineModelManager
import com.shashatarjim.app.engine.TtsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ShashaApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var preferences: AppPreferences
        private set
    lateinit var dictionaryRepository: DialectDictionaryRepository
        private set
    lateinit var offlineModelManager: OfflineModelManager
        private set
    lateinit var translationEngine: HybridTranslationEngine
        private set
    lateinit var ttsManager: TtsManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        preferences = AppPreferences(this)
        dictionaryRepository = DialectDictionaryRepository(this)
        offlineModelManager = OfflineModelManager()
        translationEngine = HybridTranslationEngine(dictionaryRepository, offlineModelManager)
        ttsManager = TtsManager(this)

        appScope.launch {
            dictionaryRepository.loadAll()
            offlineModelManager.refreshDownloadedModels()
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        offlineModelManager.closeAll()
        ttsManager.shutdown()
    }

    companion object {
        @Volatile
        lateinit var instance: ShashaApp
            private set
    }
}
