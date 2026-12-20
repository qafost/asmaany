package com.qafost.asmaany.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.qafost.asmaany.data.ArabicText

/** الأوامر اللي التطبيق بيفهمها بالصوت. */
enum class VoiceCommand {
    PLAY, PAUSE, NEXT, PREVIOUS, VOLUME_UP, VOLUME_DOWN, RADIO, UNKNOWN
}

/**
 * تشغيل بالصوت: بيستخدم محرّك التعرف الموجود على التليفون نفسه،
 * مفيش أي حاجة بتتبعت لسيرفر بتاعنا.
 */
class VoiceController(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null

    fun start(
        onPartial: (String) -> Unit,
        onCommand: (VoiceCommand, String) -> Unit,
        onError: (String) -> Unit,
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("محرّك التعرف على الصوت مش متاح على الجهاز")
            return
        }
        stop()
        val engine = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = engine
        engine.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit

            override fun onError(error: Int) {
                onError(errorText(error))
            }

            override fun onResults(results: Bundle?) {
                val text = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                onCommand(parse(text), text)
            }

            override fun onPartialResults(partialResults: Bundle?) {
                partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.let(onPartial)
            }
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-EG")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        engine.startListening(intent)
    }

    fun stop() {
        recognizer?.destroy()
        recognizer = null
    }

    private fun errorText(code: Int): String = when (code) {
        SpeechRecognizer.ERROR_NO_MATCH -> "مسمعتش حاجة، جرّب تاني"
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "مفيش كلام"
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "محتاج إذن المايك"
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "مشكلة في الشبكة"
        else -> "مش قادر أسمع دلوقتي"
    }

    companion object {
        /** بيفهم أوامر عربي وإنجليزي، ومتسامح مع التشكيل والهمزات. */
        fun parse(raw: String): VoiceCommand {
            val text = ArabicText.normalize(raw)
            if (text.isBlank()) return VoiceCommand.UNKNOWN
            fun has(vararg keys: String) = keys.any { text.contains(ArabicText.normalize(it)) }

            return when {
                has("وقف", "ايقاف", "بطل", "اسكت", "pause", "stop") -> VoiceCommand.PAUSE
                has("التالي", "بعدين", "next") -> VoiceCommand.NEXT
                has("السابق", "اللي قبل", "previous", "back") -> VoiceCommand.PREVIOUS
                has("اعلي", "اعلى الصوت", "علي الصوت", "volume up") -> VoiceCommand.VOLUME_UP
                has("اوطي", "اوطى", "وطي الصوت", "volume down") -> VoiceCommand.VOLUME_DOWN
                has("راديو", "radio") -> VoiceCommand.RADIO
                has("شغل", "تشغيل", "كمل", "play") -> VoiceCommand.PLAY
                else -> VoiceCommand.UNKNOWN
            }
        }
    }
}
