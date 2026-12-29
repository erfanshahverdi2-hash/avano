package com.avano.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Offline narration via the device's built-in Text-to-Speech engine.
 * No network and no bundled audio assets are required — it uses the on-device TTS,
 * which keeps the app fully offline while still providing "audio lessons".
 *
 * Persian ("fa") is requested first; if the installed engine has no Persian voice
 * the engine falls back to the system default so playback still works.
 */
class TtsManager(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ready = true
                val fa = tts?.setLanguage(Locale.forLanguageTag("fa"))
                if (fa == TextToSpeech.LANG_MISSING_DATA || fa == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale.getDefault())
                }
            }
        }
    }

    /** Queue [text] for immediate playback, replacing anything currently speaking. */
    fun speak(text: String) {
        if (!ready || text.isBlank()) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "avano-narration")
    }

    fun stop() { tts?.stop() }

    fun isSpeaking(): Boolean = tts?.isSpeaking == true

    fun shutdown() {
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        ready = false
    }
}
