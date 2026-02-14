package com.jarvis.chatbot.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.*

class JarvisTTS(context: Context) {
    companion object {
        private const val TAG = "JarvisTTS"
    }

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var isSpeaking = false
    private var onSpeakingStateChanged: ((Boolean) -> Unit)? = null

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                
                // Try to find a female voice
                val voices = tts?.voices
                val femaleVoice = voices?.find { voice ->
                    voice.name.contains("female", ignoreCase = true) ||
                    voice.name.contains("samantha", ignoreCase = true) ||
                    voice.name.contains("karen", ignoreCase = true) ||
                    voice.name.contains("zira", ignoreCase = true)
                }
                
                if (femaleVoice != null) {
                    tts?.voice = femaleVoice
                    Log.d(TAG, "Using voice: ${femaleVoice.name}")
                }
                
                // Adjust voice parameters for warmer, feminine sound
                tts?.setPitch(1.1f)  // Slightly higher pitch
                tts?.setSpeechRate(0.95f)  // Slightly slower, more elegant
                
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isSpeaking = true
                        onSpeakingStateChanged?.invoke(true)
                    }

                    override fun onDone(utteranceId: String?) {
                        isSpeaking = false
                        onSpeakingStateChanged?.invoke(false)
                    }

                    override fun onError(utteranceId: String?) {
                        isSpeaking = false
                        onSpeakingStateChanged?.invoke(false)
                    }
                })
                
                isReady = true
                Log.d(TAG, "JARVIS TTS initialized")
            } else {
                Log.e(TAG, "TTS initialization failed")
            }
        }
    }

    fun speak(text: String) {
        if (!isReady) {
            Log.w(TAG, "TTS not ready yet")
            return
        }

        // Clean text (remove markdown, code blocks, etc.)
        val cleanText = text
            .replace(Regex("```[\\s\\S]*?```"), " code block ")
            .replace(Regex("`([^`]+)`"), "$1")
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("\\*([^*]+)\\*"), "$1")
            .replace(Regex("#{1,6} "), "")
            .replace(Regex("\\[([^]]+)]\\([^)]+\\)"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (cleanText.isNotEmpty()) {
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "jarvis_utterance")
        }
    }

    fun stop() {
        tts?.stop()
        isSpeaking = false
        onSpeakingStateChanged?.invoke(false)
    }

    fun setOnSpeakingStateChanged(listener: (Boolean) -> Unit) {
        onSpeakingStateChanged = listener
    }

    fun isSpeaking(): Boolean = isSpeaking

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
