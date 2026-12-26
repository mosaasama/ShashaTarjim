package com.shashatarjim.app.engine

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Lightweight offline Android Text-To-Speech helper for instant pronunciation
 * of translated words right from the app or screen overlay tooltip.
 */
class TtsManager(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    override fun onInit(status: Int) {
        isReady = (status == TextToSpeech.SUCCESS)
    }

    fun speak(text: String, langCode: String) {
        if (!isReady || text.isBlank()) return
        val locale = when (langCode) {
            "ar" -> Locale("ar", "IQ")
            "en" -> Locale.US
            "de" -> Locale.GERMANY
            "tr" -> Locale("tr", "TR")
            "ku" -> Locale("ar", "IQ")
            else -> Locale.forLanguageTag(langCode)
        }
        tts?.language = locale
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shasha_tts_${System.currentTimeMillis()}")
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isReady = false
    }
}
