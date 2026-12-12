package com.shuijiao.app.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.shuijiao.app.model.AppLanguage

class TextToSpeechHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
        }
    }

    fun speak(text: String, language: AppLanguage) {
        if (!isReady || text.isBlank()) return
        val engine = tts ?: return
        engine.language = language.locale
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shuijiao_tts")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
