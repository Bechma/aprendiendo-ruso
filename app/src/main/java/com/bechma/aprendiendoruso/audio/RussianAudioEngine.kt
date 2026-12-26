package com.bechma.aprendiendoruso.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.bechma.aprendiendoruso.domain.CyrillicTextEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Voz rusa disponible en el motor TTS nativo de Android.
 */
data class RussianVoiceOption(
    val voiceName: String,
    val displayLabel: String,
    val isOffline: Boolean,
    val qualityLabel: String
)

/**
 * Estado del motor de audio ruso (síntesis de voz TTS y reconocimiento de voz).
 */
data class AudioEngineState(
    val ttsReady: Boolean = false,
    val russianVoiceAvailable: Boolean = false,
    val availableRussianVoices: List<RussianVoiceOption> = emptyList(),
    val activeVoiceName: String? = null,
    val activePlaybackKey: String? = null,
    val isListening: Boolean = false,
    val speechRecognizerAvailable: Boolean = false,
    val lastSpokenHypotheses: List<String> = emptyList(),
    val statusMessageEs: String? = null
)

/**
 * Controlador de audio nativo Android para ruso (ru-RU):
 * - TextToSpeech con modo normal (1.0x), modo lento (0.65x) y selección de voz rusa.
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
    private var pendingPreferredVoiceName: String? = null
    @Volatile
    private var currentUtteranceId: String? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == currentUtteranceId) {
                            _state.value = _state.value.copy(activePlaybackKey = null)
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (utteranceId == currentUtteranceId) {
                            _state.value = _state.value.copy(activePlaybackKey = null)
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (utteranceId == currentUtteranceId) {
                            _state.value = _state.value.copy(activePlaybackKey = null)
                        }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        if (!interrupted && utteranceId == currentUtteranceId) {
                            _state.value = _state.value.copy(activePlaybackKey = null)
                        }
                    }
                })
                val langResult = engine?.setLanguage(russianLocale)
                val available = langResult != TextToSpeech.LANG_MISSING_DATA &&
                    langResult != TextToSpeech.LANG_NOT_SUPPORTED
                val russianVoices = discoverRussianVoices(engine)

                _state.value = _state.value.copy(
                    ttsReady = true,
                    russianVoiceAvailable = available || russianVoices.isNotEmpty(),
                    availableRussianVoices = russianVoices,
                    activeVoiceName = engine?.voice?.name,
                    statusMessageEs = if (available || russianVoices.isNotEmpty()) {
                        null
                    } else {
                        "Instala un paquete de voz ruso (ru-RU) desde Ajustes → Voz rusa para escuchar pronunciación nativa."
                    }
                )
                pendingPreferredVoiceName?.let { applyVoiceByName(it) }
            } else {
                _state.value = _state.value.copy(
                    ttsReady = false,
                    statusMessageEs = "No se pudo iniciar el sintetizador de voz en este dispositivo."
                )
            }
        }
    }

    private fun discoverRussianVoices(engine: TextToSpeech?): List<RussianVoiceOption> {
        val rawVoices: Set<Voice> = try {
            engine?.voices.orEmpty()
        } catch (_: Exception) {
            emptySet()
        }
        return rawVoices
            .filter { it.locale?.language.equals("ru", ignoreCase = true) }
            .sortedWith(
                compareBy<Voice> { it.isNetworkConnectionRequired }
                    .thenByDescending { it.quality }
                    .thenBy { it.name }
            )
            .mapIndexed { index, voice ->
                val offline = !voice.isNetworkConnectionRequired
                val shortCode = voice.name
                    .substringAfterLast('-')
                    .replace('_', ' ')
                    .uppercase(Locale.ROOT)
                    .take(10)
                val qualityText = when {
                    voice.quality >= Voice.QUALITY_HIGH -> "Alta"
                    voice.quality >= Voice.QUALITY_NORMAL -> "Normal"
                    else -> "Básica"
                }
                val modeText = if (offline) "Offline" else "Online"
                RussianVoiceOption(
                    voiceName = voice.name,
                    displayLabel = "Voz rusa ${index + 1} ($shortCode · $modeText)",
                    isOffline = offline,
                    qualityLabel = qualityText
                )
            }
    }

    fun refreshVoices() {
        val engine = tts ?: return
        if (!_state.value.ttsReady) return
        val voices = discoverRussianVoices(engine)
        _state.value = _state.value.copy(
            availableRussianVoices = voices,
            russianVoiceAvailable = voices.isNotEmpty() || _state.value.russianVoiceAvailable
        )
    }

    fun applyVoiceByName(voiceName: String?) {
        pendingPreferredVoiceName = voiceName
        val engine = tts ?: return
        if (!_state.value.ttsReady) return

        if (voiceName.isNullOrBlank()) {
            engine.setLanguage(russianLocale)
            _state.value = _state.value.copy(activeVoiceName = engine.voice?.name)
            return
        }

        val target = try {
            engine.voices?.firstOrNull { it.name == voiceName }
        } catch (_: Exception) {
            null
        }
        if (target != null) {
            engine.voice = target
            _state.value = _state.value.copy(activeVoiceName = target.name)
        } else {
            engine.setLanguage(russianLocale)
        }
    }

    fun speakRussian(text: String, slow: Boolean = false) {
        val engine = tts ?: return
        if (!_state.value.ttsReady) return
        val cleanText = CyrillicTextEvaluator.stripStressMarks(text)
        val utteranceId = "ru_${System.nanoTime()}"
        val key = playbackKey(cleanText, slow)
        currentUtteranceId = utteranceId
        _state.value = _state.value.copy(activePlaybackKey = key)
        engine.setSpeechRate(if (slow) 0.65f else 0.98f)
        val result = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result != TextToSpeech.SUCCESS) {
            _state.value = _state.value.copy(activePlaybackKey = null)
        }
    }

    companion object {
        fun playbackKey(text: String, slow: Boolean): String {
            val clean = CyrillicTextEvaluator.stripStressMarks(text).trim()
            return "$clean|${if (slow) "slow" else "normal"}"
        }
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
