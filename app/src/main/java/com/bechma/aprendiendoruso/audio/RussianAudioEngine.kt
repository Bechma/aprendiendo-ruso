package com.bechma.aprendiendoruso.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import com.bechma.aprendiendoruso.domain.CyrillicTextEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Estado del motor de audio ruso (síntesis de voz TTS y reconocimiento de voz).
 */
data class AudioEngineState(
    val ttsReady: Boolean = false,
    val russianVoiceAvailable: Boolean = false,
    val isListening: Boolean = false,
    val speechRecognizerAvailable: Boolean = false,
    val lastSpokenHypotheses: List<String> = emptyList(),
    val statusMessageEs: String? = null
)

/**
 * Controlador de audio nativo Android para ruso (ru-RU):
 * - TextToSpeech con modo normal (1.0x) y modo aprendizaje lento (0.65x).
 * - SpeechRecognizer para retos de pronunciación hablando en voz alta.
 */
class RussianAudioEngine(private val context: Context) {

    private val russianLocale = Locale.Builder().setLanguage("ru").setRegion("RU").build()
    private val _state = MutableStateFlow(
        AudioEngineState(
            speechRecognizerAvailable = SpeechRecognizer.isRecognitionAvailable(context)
        )
    )
    val state: StateFlow<AudioEngineState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var onSpeechCallback: ((List<String>) -> Unit)? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val langResult = tts?.setLanguage(russianLocale)
                val available = langResult != TextToSpeech.LANG_MISSING_DATA &&
                    langResult != TextToSpeech.LANG_NOT_SUPPORTED
                _state.value = _state.value.copy(
                    ttsReady = true,
                    russianVoiceAvailable = available,
                    statusMessageEs = if (available) {
                        null
                    } else {
                        "Instala el paquete de voz ruso (ru-RU) en Ajustes de Android → Síntesis de voz para escuchar pronunciación nativa offline."
                    }
                )
            } else {
                _state.value = _state.value.copy(
                    ttsReady = false,
                    statusMessageEs = "No se pudo iniciar el sintetizador de voz en este dispositivo."
                )
            }
        }
    }

    fun speakRussian(text: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (!_state.value.ttsReady) return
        val cleanText = CyrillicTextEvaluator.stripStressMarks(text)
        engine.setSpeechRate(if (slow) 0.65f else 0.98f)
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "ru_${System.currentTimeMillis()}")
    }

    fun startListeningRussian(onResults: (List<String>) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = _state.value.copy(
                isListening = false,
                statusMessageEs = "Este dispositivo no dispone de reconocimiento de voz instalado. Puedes usar la autoevaluación oral."
            )
            return
        }
        stopListening()
        onSpeechCallback = onResults

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = _state.value.copy(
                    isListening = true,
                    statusMessageEs = "Escuchando en ruso... habla ahora."
                )
            }

            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                _state.value = _state.value.copy(isListening = false)
            }

            override fun onError(error: Int) {
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No se reconoció voz clara en ruso. Inténtalo más despacio."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No se detectó sonido. Pulsa el micrófono y vuelve a hablar."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Necesitas conceder permiso de micrófono para el reto oral."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "El reconocimiento de voz requiere conexión o paquete offline de ruso."
                    else -> "No se pudo completar la captura de voz (código $error)."
                }
                _state.value = _state.value.copy(isListening = false, statusMessageEs = msg)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                _state.value = _state.value.copy(
                    isListening = false,
                    lastSpokenHypotheses = matches,
                    statusMessageEs = null
                )
                onSpeechCallback?.invoke(matches)
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ru-RU")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        recognizer.startListening(intent)
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
            // Ignorado al liberar recursos del reconocedor
        }
        speechRecognizer = null
        _state.value = _state.value.copy(isListening = false)
    }

    fun clearStatusMessage() {
        _state.value = _state.value.copy(statusMessageEs = null)
    }

    fun release() {
        stopListening()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
            // Ignorado al liberar recursos de TTS
        }
        tts = null
    }
}
