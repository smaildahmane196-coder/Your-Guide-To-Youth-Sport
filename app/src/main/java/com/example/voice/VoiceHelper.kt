package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class VoiceHelper(
    context: Context,
    private val isArabicProvider: () -> Boolean,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onSpeakingChanged: (Boolean) -> Unit,
    private val onSpeechResult: (text: String, isFinal: Boolean) -> Unit,
    private val onSpeechError: (String?) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false

    init {
        textToSpeech = TextToSpeech(appContext) { status ->
            isTtsReady = status == TextToSpeech.SUCCESS
            if (isTtsReady) {
                textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        mainHandler.post { onSpeakingChanged(true) }
                    }

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post { onSpeakingChanged(false) }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post { onSpeakingChanged(false) }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        mainHandler.post { onSpeakingChanged(false) }
                    }
                })
            }
        }
    }

    fun startListening(isArabic: Boolean): Boolean {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            mainHandler.post { onSpeechError(null) }
            return false
        }
        stopSpeaking()
        stopListening()

        val recognizer = try {
            SpeechRecognizer.createSpeechRecognizer(appContext).also {
                speechRecognizer = it
            }
        } catch (_: Exception) {
            mainHandler.post { onSpeechError(null) }
            return false
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                mainHandler.post { onListeningChanged(true) }
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                mainHandler.post { onListeningChanged(false) }
            }

            override fun onError(error: Int) {
                mainHandler.post {
                    onListeningChanged(false)
                    if (error != SpeechRecognizer.ERROR_CLIENT && error != SpeechRecognizer.ERROR_NO_MATCH) {
                        onSpeechError(mapSpeechError(error, isArabicProvider()))
                    }
                }
            }

            override fun onResults(results: Bundle?) {
                mainHandler.post {
                    onListeningChanged(false)
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spoken = matches?.firstOrNull()?.trim().orEmpty()
                    if (spoken.isNotEmpty()) {
                        onSpeechResult(spoken, true)
                    }
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                mainHandler.post {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spoken = matches?.firstOrNull()?.trim().orEmpty()
                    if (spoken.isNotEmpty()) {
                        onSpeechResult(spoken, false)
                    }
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val langTag = if (isArabic) "ar-DZ" else "en-US"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, if (isArabic) "ar" else "en")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        return try {
            mainHandler.post { onListeningChanged(true) }
            recognizer.startListening(intent)
            true
        } catch (_: Exception) {
            mainHandler.post {
                onListeningChanged(false)
                onSpeechError(null)
            }
            false
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            speechRecognizer = null
            mainHandler.post { onListeningChanged(false) }
        }
    }

    fun speak(text: String, isArabic: Boolean): Boolean {
        val tts = textToSpeech ?: return false
        if (!isTtsReady || text.isBlank()) return false
        val targetLocale = if (isArabic) Locale.forLanguageTag("ar") else Locale.US
        val langResult = tts.setLanguage(targetLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (isArabic) {
                val arSaResult = tts.setLanguage(Locale.forLanguageTag("ar-SA"))
                if (arSaResult == TextToSpeech.LANG_MISSING_DATA || arSaResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    return false
                }
            } else {
                return false
            }
        }
        val cleanText = text
            .replace(Regex("[*#`•]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "bechar_ai_${System.currentTimeMillis()}")
        return true
    }

    fun stopSpeaking() {
        try {
            textToSpeech?.stop()
        } catch (_: Exception) {
        } finally {
            mainHandler.post { onSpeakingChanged(false) }
        }
    }

    fun release() {
        stopListening()
        stopSpeaking()
        textToSpeech?.shutdown()
        textToSpeech = null
    }

    private fun mapSpeechError(error: Int, isArabic: Boolean): String = when (error) {
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            if (isArabic) "تعذر الاتصال بخدمة التعرف الصوتي عبر الشبكة."
            else "Voice recognition requires an active network connection."
        SpeechRecognizer.ERROR_AUDIO ->
            if (isArabic) "حدث خطأ في الميكروفون أثناء التسجيل."
            else "Audio recording error on microphone."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
            if (isArabic) "يرجى السماح بصلاحية الميكروفون أولاً."
            else "Microphone permission is required."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
            if (isArabic) "خدمة الصوت مشغولة حالياً، حاول بعد لحظة."
            else "Speech service is busy; please try again."
        else ->
            if (isArabic) "التعرف على الصوت غير متاح حالياً."
            else "Speech recognition is unavailable right now."
    }
}
