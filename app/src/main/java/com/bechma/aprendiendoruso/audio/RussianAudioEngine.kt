package com.bechma.aprendiendoruso.audio

import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.speech.ModelDownloadListener
import android.speech.RecognitionListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.annotation.VisibleForTesting
import com.bechma.aprendiendoruso.domain.CyrillicTextEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors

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
 * Estado del paquete offline de reconocimiento de voz ruso (ru-RU) en el dispositivo.
 */
enum class OfflineSttStatus {
    UNKNOWN,
    INSTALLED,
    DOWNLOADABLE,
    DOWNLOADING,
    UNSUPPORTED
}

/**
 * Estado del motor de audio ruso (síntesis de voz TTS y reconocimiento de voz STT).
 */
data class AudioEngineState(
    val ttsReady: Boolean = false,
    val russianVoiceAvailable: Boolean = false,
    val availableRussianVoices: List<RussianVoiceOption> = emptyList(),
    val activeVoiceName: String? = null,
    val activePlaybackKey: String? = null,
    val isListening: Boolean = false,
    val speechRecognizerAvailable: Boolean = false,
    val onDeviceRecognizerAvailable: Boolean = false,
    val offlineRussianSttStatus: OfflineSttStatus = OfflineSttStatus.UNKNOWN,
    val offlineSttDownloadProgress: Int? = null,
    val preferCloudStt: Boolean = false,
    val livePartialTranscript: String? = null,
    val lastSpokenHypotheses: List<String> = emptyList(),
    val statusMessageEs: String? = null
)

/**
 * Controlador de audio nativo Android para ruso (ru-RU):
 * - TextToSpeech con modo normal (0.98x), modo lento (0.5x) y selección de voz rusa.
 * - SpeechRecognizer para retos de pronunciación hablando en voz alta (con captura de resultados
 *   parciales/segmentados y soporte para consulta/descarga de modelo offline ru-RU en Android 13+).
 */
class RussianAudioEngine(private val context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val supportExecutor = Executors.newSingleThreadExecutor()
    private val russianLocale = Locale.Builder().setLanguage("ru").setRegion("RU").build()

    private val _state = MutableStateFlow(
        AudioEngineState(
            speechRecognizerAvailable = checkAnyRecognizerAvailable(),
            onDeviceRecognizerAvailable = checkOnDeviceRecognizerAvailable()
        )
    )
    val state: StateFlow<AudioEngineState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var onSpeechCallback: ((List<String>) -> Unit)? = null
    private var pendingPreferredVoiceName: String? = null
    @Volatile
    private var cachedVoicesByName: Map<String, Voice> = emptyMap()
    @Volatile
    private var appliedVoiceName: String? = null
    @Volatile
    private var hasAppliedVoice: Boolean = false
    private var lastPartialHypotheses: List<String> = emptyList()
    private val accumulatedSegmentHypotheses = mutableListOf<String>()
    private var callbackDelivered = false

    @Volatile
    private var currentUtteranceId: String? = null

    init {
        tts = TextToSpeech(appContext) { status ->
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
                            _state.value = _state.value.copy(
                                activePlaybackKey = null,
                                statusMessageEs = "No se pudo reproducir la voz rusa. Revisa los ajustes TTS del sistema."
                            )
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (utteranceId == currentUtteranceId) {
                            _state.value = _state.value.copy(
                                activePlaybackKey = null,
                                statusMessageEs = "Error de síntesis TTS (código $errorCode). Verifica que la voz rusa esté instalada."
                            )
                        }
                    }

                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        if (!interrupted && utteranceId == currentUtteranceId) {
                            _state.value = _state.value.copy(activePlaybackKey = null)
                        }
                    }
                })
                val langResult = engine?.setLanguage(russianLocale)
                val available = langResult != null &&
                    langResult != TextToSpeech.LANG_MISSING_DATA &&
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
                        "Instala un paquete de voz ruso (ru-RU) desde Ajustes → Voces del sistema para escuchar pronunciación nativa."
                    }
                )
                pendingPreferredVoiceName?.let { applyVoiceByName(it) }
            } else {
                _state.value = _state.value.copy(
                    ttsReady = false,
                    russianVoiceAvailable = false,
                    statusMessageEs = "No se pudo iniciar el sintetizador de voz (TTS). Instala Google Speech Services en este dispositivo o usa un emulador con Google Play."
                )
            }
        }
        refreshSpeechRecognitionSupport()
    }

    private fun checkOnDeviceRecognizerAvailable(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(appContext)
    }

    private fun checkAnyRecognizerAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(appContext) || checkOnDeviceRecognizerAvailable()
    }

    private fun discoverRussianVoices(engine: TextToSpeech?): List<RussianVoiceOption> {
        val rawVoices: Set<Voice> = try {
            engine?.voices.orEmpty()
        } catch (_: Exception) {
            emptySet()
        }
        val installedRussianVoices = rawVoices.filter { voice ->
            voice.locale?.language.equals("ru", ignoreCase = true) &&
                !voice.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        }
        cachedVoicesByName = installedRussianVoices.associateBy { it.name }
        val concreteVoices = installedRussianVoices.filterNot {
            it.name.equals("ru-RU-language", ignoreCase = true) ||
                it.name.equals("ru_RU_language", ignoreCase = true)
        }
        val targetVoices = if (concreteVoices.isNotEmpty()) concreteVoices else installedRussianVoices
        return targetVoices
            .sortedWith(
                compareBy<Voice> { it.isNetworkConnectionRequired }
                    .thenByDescending { it.quality }
                    .thenBy { it.name }
            )
            .mapIndexed { index, voice ->
                val offline = !voice.isNetworkConnectionRequired
                val qualityText = when {
                    voice.quality >= Voice.QUALITY_HIGH -> "Alta"
                    voice.quality >= Voice.QUALITY_NORMAL -> "Normal"
                    else -> "Básica"
                }
                RussianVoiceOption(
                    voiceName = voice.name,
                    displayLabel = formatVoiceDisplayLabel(
                        rawName = voice.name,
                        features = voice.features.orEmpty(),
                        index = index,
                        isOffline = offline
                    ),
                    isOffline = offline,
                    qualityLabel = qualityText
                )
            }
    }

    fun refreshVoices() {
        if (supportExecutor.isShutdown) return
        try {
            supportExecutor.execute {
                val engine = tts
                val sttAvailable = checkAnyRecognizerAvailable()
                val onDeviceAvailable = checkOnDeviceRecognizerAvailable()
                if (engine != null && _state.value.ttsReady) {
                    val langResult = engine.setLanguage(russianLocale)
                    hasAppliedVoice = false
                    val langAvailable = langResult != TextToSpeech.LANG_MISSING_DATA &&
                        langResult != TextToSpeech.LANG_NOT_SUPPORTED
                    val voices = discoverRussianVoices(engine)
                    _state.value = _state.value.copy(
                        availableRussianVoices = voices,
                        russianVoiceAvailable = langAvailable || voices.isNotEmpty(),
                        speechRecognizerAvailable = sttAvailable,
                        onDeviceRecognizerAvailable = onDeviceAvailable
                    )
                    applyVoiceToEngine(engine, pendingPreferredVoiceName)
                    _state.value = _state.value.copy(activeVoiceName = engine.voice?.name)
                } else {
                    _state.value = _state.value.copy(
                        speechRecognizerAvailable = sttAvailable,
                        onDeviceRecognizerAvailable = onDeviceAvailable
                    )
                }
                refreshSpeechRecognitionSupport()
            }
        } catch (_: Exception) {
            // Ignorado si el motor se está liberando
        }
    }

    /**
     * Consulta en Android 13+ si el paquete de reconocimiento offline ruso (ru-RU)
     * ya está instalado, disponible para descargar o no soportado.
     */
    fun refreshSpeechRecognitionSupport() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (!checkOnDeviceRecognizerAvailable()) {
            _state.value = _state.value.copy(offlineRussianSttStatus = OfflineSttStatus.UNSUPPORTED)
            return
        }
        runOnMainThread {
            val checker = try {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
            } catch (_: Exception) {
                return@runOnMainThread
            }
            try {
                val intent = buildRecognitionIntent(preferOffline = true)
                checker.checkRecognitionSupport(intent, supportExecutor, object : RecognitionSupportCallback {
                    override fun onSupportResult(recognitionSupport: RecognitionSupport) {
                        val isInstalled = recognitionSupport.installedOnDeviceLanguages.any { isRussianTag(it) }
                        val isPending = recognitionSupport.pendingOnDeviceLanguages.any { isRussianTag(it) }
                        val isSupported = recognitionSupport.supportedOnDeviceLanguages.any { isRussianTag(it) }
                        val newStatus = when {
                            isInstalled -> OfflineSttStatus.INSTALLED
                            isPending -> OfflineSttStatus.DOWNLOADING
                            isSupported -> OfflineSttStatus.DOWNLOADABLE
                            else -> OfflineSttStatus.UNSUPPORTED
                        }
                        _state.value = _state.value.copy(
                            offlineRussianSttStatus = newStatus,
                            offlineSttDownloadProgress = if (newStatus == OfflineSttStatus.INSTALLED) 100 else null
                        )
                        runOnMainThread {
                            try {
                                checker.destroy()
                            } catch (_: Exception) {
                            }
                        }
                    }

                    override fun onError(error: Int) {
                        _state.value = _state.value.copy(offlineRussianSttStatus = OfflineSttStatus.UNKNOWN)
                        runOnMainThread {
                            try {
                                checker.destroy()
                            } catch (_: Exception) {
                            }
                        }
                    }
                })
            } catch (_: Exception) {
                try {
                    checker.destroy()
                } catch (_: Exception) {
                }
            }
        }
    }

    /**
     * Solicita a Android (API 33+) la descarga del paquete offline de reconocimiento de voz en ruso (ru-RU).
     */
    fun downloadOfflineRussianSttModel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !checkOnDeviceRecognizerAvailable()) {
            _state.value = _state.value.copy(
                statusMessageEs = "La descarga del paquete offline de voz requiere Android 13+ y Google Speech Services."
            )
            return
        }
        runOnMainThread {
            val downloader = try {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
            } catch (_: Exception) {
                _state.value = _state.value.copy(
                    offlineRussianSttStatus = OfflineSttStatus.UNKNOWN,
                    offlineSttDownloadProgress = null,
                    statusMessageEs = "No se pudo iniciar la descarga del paquete offline ruso."
                )
                return@runOnMainThread
            }
            try {
                val intent = buildRecognitionIntent(preferOffline = true)
                _state.value = _state.value.copy(
                    offlineRussianSttStatus = OfflineSttStatus.DOWNLOADING,
                    offlineSttDownloadProgress = 0,
                    statusMessageEs = "Descargando paquete de reconocimiento ruso (ru-RU)..."
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    downloader.triggerModelDownload(intent, supportExecutor, object : ModelDownloadListener {
                        override fun onProgress(completedPercent: Int) {
                            _state.value = _state.value.copy(
                                offlineRussianSttStatus = OfflineSttStatus.DOWNLOADING,
                                offlineSttDownloadProgress = completedPercent.coerceIn(0, 100)
                            )
                        }

                        override fun onSuccess() {
                            _state.value = _state.value.copy(
                                offlineRussianSttStatus = OfflineSttStatus.INSTALLED,
                                offlineSttDownloadProgress = 100,
                                statusMessageEs = "Paquete offline de reconocimiento ruso (ru-RU) instalado."
                            )
                            runOnMainThread {
                                try {
                                    downloader.destroy()
                                } catch (_: Exception) {
                                }
                            }
                        }

                        override fun onScheduled() {
                            _state.value = _state.value.copy(
                                offlineRussianSttStatus = OfflineSttStatus.DOWNLOADING,
                                statusMessageEs = "Descarga de paquete ruso (ru-RU) programada en segundo plano."
                            )
                            runOnMainThread {
                                try {
                                    downloader.destroy()
                                } catch (_: Exception) {
                                }
                            }
                        }

                        override fun onError(error: Int) {
                            _state.value = _state.value.copy(
                                offlineRussianSttStatus = OfflineSttStatus.DOWNLOADABLE,
                                offlineSttDownloadProgress = null,
                                statusMessageEs = "No se pudo descargar el paquete offline ruso (código $error). Puedes seguir usando reconocimiento online."
                            )
                            runOnMainThread {
                                try {
                                    downloader.destroy()
                                } catch (_: Exception) {
                                }
                            }
                        }
                    })
                } else {
                    @Suppress("DEPRECATION")
                    downloader.triggerModelDownload(intent)
                    _state.value = _state.value.copy(
                        statusMessageEs = "Descarga de paquete ruso (ru-RU) solicitada al sistema."
                    )
                    mainHandler.postDelayed({
                        try {
                            downloader.destroy()
                        } catch (_: Exception) {
                        }
                        refreshSpeechRecognitionSupport()
                    }, 3_000L)
                }
            } catch (_: Exception) {
                try {
                    downloader.destroy()
                } catch (_: Exception) {
                }
                _state.value = _state.value.copy(
                    offlineRussianSttStatus = OfflineSttStatus.UNKNOWN,
                    offlineSttDownloadProgress = null,
                    statusMessageEs = "No se pudo iniciar la descarga del paquete offline ruso."
                )
            }
        }
    }

    fun applyVoiceByName(voiceName: String?) {
        pendingPreferredVoiceName = voiceName
        val engine = tts ?: return
        if (!_state.value.ttsReady) return
        if (hasAppliedVoice && appliedVoiceName == voiceName) return
        applyVoiceToEngine(engine, voiceName)
        _state.value = _state.value.copy(activeVoiceName = engine.voice?.name)
    }

    private fun applyVoiceToEngine(engine: TextToSpeech, voiceName: String?) {
        if (hasAppliedVoice && appliedVoiceName == voiceName) return
        if (voiceName.isNullOrBlank()) {
            engine.setLanguage(russianLocale)
            appliedVoiceName = null
            hasAppliedVoice = true
            return
        }
        val target = cachedVoicesByName[voiceName] ?: try {
            engine.voices?.firstOrNull { it.name == voiceName }
        } catch (_: Exception) {
            null
        }
        if (target != null) {
            engine.voice = target
        } else {
            engine.setLanguage(russianLocale)
        }
        appliedVoiceName = voiceName
        hasAppliedVoice = true
    }

    fun setPreferCloudStt(preferCloud: Boolean) {
        _state.value = _state.value.copy(preferCloudStt = preferCloud)
    }

    fun speakRussian(text: String, slow: Boolean = false) {
        val engine = tts
        if (engine == null || !_state.value.ttsReady) {
            _state.value = _state.value.copy(
                statusMessageEs = "El sintetizador de voz (TTS) aún no está listo o no está disponible en este dispositivo."
            )
            return
        }
        if (!_state.value.russianVoiceAvailable) {
            _state.value = _state.value.copy(
                statusMessageEs = "Instala una voz rusa (ru-RU) desde Ajustes → Voces del sistema."
            )
            return
        }
        applyVoiceToEngine(engine, pendingPreferredVoiceName)
        val cleanText = CyrillicTextEvaluator.stripStressMarks(text)
        val utteranceId = "ru_${System.nanoTime()}"
        val key = playbackKey(cleanText, slow)
        currentUtteranceId = utteranceId
        _state.value = _state.value.copy(activePlaybackKey = key)
        engine.setSpeechRate(if (slow) 0.5f else 0.98f)
        val result = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result != TextToSpeech.SUCCESS) {
            _state.value = _state.value.copy(
                activePlaybackKey = null,
                statusMessageEs = "No se pudo reproducir el audio en ruso."
            )
        }
    }

    /**
     * Reproduce una frase de prueba usando una voz rusa concreta sin alterar la selección guardada.
     */
    fun previewVoice(voiceName: String?, sampleText: String = "Привет! Как дела?") {
        val engine = tts
        if (engine == null || !_state.value.ttsReady) {
            _state.value = _state.value.copy(
                statusMessageEs = "El sintetizador de voz (TTS) aún no está listo o no está disponible en este dispositivo."
            )
            return
        }
        if (!_state.value.russianVoiceAvailable) {
            _state.value = _state.value.copy(
                statusMessageEs = "Instala una voz rusa (ru-RU) desde Ajustes → Voces del sistema."
            )
            return
        }
        applyVoiceToEngine(engine, voiceName)
        val cleanText = CyrillicTextEvaluator.stripStressMarks(sampleText)
        val utteranceId = "ru_preview_${System.nanoTime()}"
        val key = voicePreviewKey(voiceName)
        currentUtteranceId = utteranceId
        _state.value = _state.value.copy(activePlaybackKey = key)
        engine.setSpeechRate(0.98f)
        val result = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result != TextToSpeech.SUCCESS) {
            _state.value = _state.value.copy(
                activePlaybackKey = null,
                statusMessageEs = "No se pudo reproducir la muestra de voz rusa."
            )
        }
    }

    @VisibleForTesting
    internal fun synthesizeRussianToFile(
        text: String,
        outputFile: File,
        slow: Boolean = false,
        onComplete: (Boolean) -> Unit
    ) {
        val engine = tts
        if (engine == null || !_state.value.ttsReady) {
            onComplete(false)
            return
        }
        val cleanText = CyrillicTextEvaluator.stripStressMarks(text)
        val utteranceId = "ru_file_${System.nanoTime()}"
        val previousListener = object : UtteranceProgressListener() {
            override fun onStart(id: String?) = Unit
            override fun onDone(id: String?) {
                if (id == utteranceId) onComplete(true)
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                if (id == utteranceId) onComplete(false)
            }

            override fun onError(id: String?, errorCode: Int) {
                if (id == utteranceId) onComplete(false)
            }
        }
        engine.setOnUtteranceProgressListener(previousListener)
        engine.setSpeechRate(if (slow) 0.5f else 0.98f)
        val callResult = engine.synthesizeToFile(cleanText, Bundle(), outputFile, utteranceId)
        if (callResult != TextToSpeech.SUCCESS) {
            onComplete(false)
        }
    }

    companion object {
        private val TECHNICAL_VOICE_TOKENS = setOf(
            "ru", "rus", "russian", "x", "local", "network", "default", "language",
            "low", "medium", "high", "normal", "neural", "standard", "wavenet",
            "studio", "smt", "tts", "voice", "android", "google", "samsung",
            "multi", "seanet", "embedded", "offline", "online", "v1", "v2", "v3"
        )

        /**
         * Nombres identificables y género para los códigos internos opacos de Google TTS ruso (ru-RU),
         * ya que Google TTS no expone nombres propios en la API `TextToSpeech.Voice`.
         */
        private val KNOWN_GOOGLE_RU_VOICES = mapOf(
            "dfc" to ("Anna" to "Femenina"),
            "ruc" to ("Elena" to "Femenina"),
            "rud" to ("Dmitri" to "Masculina"),
            "rue" to ("Irina" to "Femenina"),
            "ruf" to ("Alekséi" to "Masculina")
        )

        fun playbackKey(text: String, slow: Boolean): String {
            val clean = CyrillicTextEvaluator.stripStressMarks(text).trim()
            return "$clean|${if (slow) "slow" else "normal"}"
        }

        fun voicePreviewKey(voiceName: String?): String {
            return "voice_preview|${voiceName ?: "default"}"
        }

        /**
         * Genera una etiqueta legible e identificable para una voz rusa TTS:
         * 1. Si el motor asigna un nombre propio (en `features` o en el ID, p. ej. "Milena", "Irina", "Maxim"), lo usa.
         * 2. Si es un código interno conocido de Google TTS (`dfc`, `ruc`, `rud`, `rue`, `ruf`), asigna un nombre
         *    ruso memorable y su género real en lugar del código técnico.
         * 3. Si es la voz genérica del sistema o un código desconocido, usa una etiqueta limpia sin códigos crípticos.
         */
        internal fun formatVoiceDisplayLabel(
            rawName: String,
            features: Set<String>,
            index: Int,
            isOffline: Boolean
        ): String {
            val modeText = if (isOffline) "Offline" else "Online"

            // 1. Buscar nombre asignado en features (p. ej. "name=Milena" o "displayName=Irina")
            val featureAssignedName = features.firstNotNullOfOrNull { entry ->
                val idx = entry.indexOf('=')
                if (idx <= 0) return@firstNotNullOfOrNull null
                val key = entry.substring(0, idx).trim().lowercase(Locale.ROOT)
                val value = entry.substring(idx + 1).trim()
                if (key in setOf("name", "voicename", "displayname", "speaker") && value.isNotBlank()) {
                    value
                } else {
                    null
                }
            }
            if (!featureAssignedName.isNullOrBlank()) {
                return "${toTitleWord(featureAssignedName)} · $modeText"
            }

            // 2. Voz genérica de idioma del sistema
            if (rawName.equals("ru-RU-language", ignoreCase = true) ||
                rawName.equals("ru_RU_language", ignoreCase = true)
            ) {
                return "Ruso del sistema · $modeText"
            }

            // 3. Extraer tokens del nombre técnico
            val tokens = rawName
                .split('-', '_', '.', ' ', '/', '#')
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            // 4. Códigos internos conocidos de Google TTS ruso -> nombre humano + género real
            val knownGoogleVoice = tokens.firstNotNullOfOrNull { token ->
                KNOWN_GOOGLE_RU_VOICES[token.lowercase(Locale.ROOT)]
            }
            if (knownGoogleVoice != null) {
                val (humanName, gender) = knownGoogleVoice
                return "$humanName ($gender · $modeText)"
            }

            // 5. Detectar nombres propios asignados por otros motores (>= 4 letras no técnicos)
            val assignedNameTokens = tokens.filter { token ->
                val lower = token.lowercase(Locale.ROOT)
                lower !in TECHNICAL_VOICE_TOKENS &&
                    lower.length >= 4 &&
                    lower.all { it.isLetter() }
            }
            if (assignedNameTokens.isNotEmpty()) {
                val friendlyName = assignedNameTokens.joinToString(" ") { toTitleWord(it) }
                return "$friendlyName · $modeText"
            }

            // 6. Fallback limpio sin códigos técnicos opacos
            return "Voz rusa ${index + 1} · $modeText"
        }

        private fun toTitleWord(word: String): String {
            val trimmed = word.trim()
            if (trimmed.isEmpty()) return trimmed
            return trimmed.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase(Locale.ROOT) else ch.toString()
            }
        }

        internal fun isRussianTag(tag: String): Boolean {
            val normalized = tag.trim().lowercase(Locale.ROOT).replace('_', '-')
            return normalized == "ru" || normalized.startsWith("ru-")
        }

        internal fun resolveBestHypotheses(
            finalResults: List<String>,
            segmentResults: List<String>,
            partialResults: List<String>
        ): List<String> {
            val cleanFinal = finalResults.map { it.trim() }.filter { it.isNotEmpty() }
            if (cleanFinal.isNotEmpty()) return cleanFinal.distinct()
            val cleanSegments = segmentResults.map { it.trim() }.filter { it.isNotEmpty() }
            if (cleanSegments.isNotEmpty()) return listOf(cleanSegments.joinToString(" ")).distinct()
            return partialResults.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        }
    }

    fun startListeningRussian(onResults: (List<String>) -> Unit) {
        val useOfflineOnDevice = !_state.value.preferCloudStt &&
            _state.value.offlineRussianSttStatus == OfflineSttStatus.INSTALLED &&
            checkOnDeviceRecognizerAvailable()
        startListeningInternal(
            audioSource = null,
            audioSampleRate = 16000,
            preferOffline = useOfflineOnDevice,
            onResults = onResults
        )
    }

    @VisibleForTesting
    internal fun startListeningRussianWithAudioSource(
        audioSource: ParcelFileDescriptor,
        sampleRateHz: Int = 16000,
        preferOffline: Boolean = false,
        onResults: (List<String>) -> Unit
    ) {
        startListeningInternal(
            audioSource = audioSource,
            audioSampleRate = sampleRateHz,
            preferOffline = preferOffline,
            onResults = onResults
        )
    }

    private fun startListeningInternal(
        audioSource: ParcelFileDescriptor?,
        audioSampleRate: Int,
        preferOffline: Boolean,
        onResults: (List<String>) -> Unit
    ) {
        val defaultAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)
        val onDeviceAvailable = checkOnDeviceRecognizerAvailable()
        if (!defaultAvailable && !onDeviceAvailable) {
            _state.value = _state.value.copy(
                isListening = false,
                speechRecognizerAvailable = false,
                onDeviceRecognizerAvailable = false,
                statusMessageEs = "Este dispositivo no dispone de reconocimiento de voz instalado. Usa un emulador con Google Play o la autoevaluación oral."
            )
            return
        }

        runOnMainThread {
            destroyActiveRecognizer()
            onSpeechCallback = onResults
            lastPartialHypotheses = emptyList()
            accumulatedSegmentHypotheses.clear()
            callbackDelivered = false

            val recognizer = when {
                preferOffline && onDeviceAvailable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                    SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
                defaultAvailable ->
                    SpeechRecognizer.createSpeechRecognizer(appContext)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                    SpeechRecognizer.createOnDeviceSpeechRecognizer(appContext)
                else ->
                    SpeechRecognizer.createSpeechRecognizer(appContext)
            }
            speechRecognizer = recognizer

            _state.value = _state.value.copy(
                isListening = true,
                speechRecognizerAvailable = true,
                onDeviceRecognizerAvailable = onDeviceAvailable,
                livePartialTranscript = null,
                statusMessageEs = "Iniciando micrófono en ruso..."
            )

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
                    _state.value = _state.value.copy(
                        isListening = false,
                        statusMessageEs = "Procesando pronunciación..."
                    )
                }

                override fun onError(error: Int) {
                    val fallbackMatches = resolveBestHypotheses(
                        finalResults = emptyList(),
                        segmentResults = accumulatedSegmentHypotheses,
                        partialResults = lastPartialHypotheses
                    )
                    if (fallbackMatches.isNotEmpty() && !callbackDelivered) {
                        deliverFinalMatches(fallbackMatches)
                        return
                    }
                    val msg = mapRecognitionErrorEs(error)
                    _state.value = _state.value.copy(
                        isListening = false,
                        livePartialTranscript = null,
                        statusMessageEs = msg
                    )
                    destroyActiveRecognizer()
                }

                override fun onResults(results: Bundle?) {
                    val rawMatches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    val bestMatches = resolveBestHypotheses(
                        finalResults = rawMatches,
                        segmentResults = accumulatedSegmentHypotheses,
                        partialResults = lastPartialHypotheses
                    )
                    if (bestMatches.isNotEmpty()) {
                        deliverFinalMatches(bestMatches)
                    } else {
                        _state.value = _state.value.copy(
                            isListening = false,
                            livePartialTranscript = null,
                            statusMessageEs = "No se reconoció voz clara en ruso. Inténtalo más despacio."
                        )
                        destroyActiveRecognizer()
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partials = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        .orEmpty()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    if (partials.isNotEmpty()) {
                        lastPartialHypotheses = partials
                        _state.value = _state.value.copy(livePartialTranscript = partials.first())
                    }
                }

                override fun onSegmentResults(segmentResults: Bundle) {
                    val segments = segmentResults
                        .getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        .orEmpty()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    if (segments.isNotEmpty()) {
                        accumulatedSegmentHypotheses += segments.first()
                        _state.value = _state.value.copy(
                            livePartialTranscript = accumulatedSegmentHypotheses.joinToString(" ")
                        )
                    }
                }

                override fun onEndOfSegmentedSession() {
                    if (!callbackDelivered) {
                        val bestMatches = resolveBestHypotheses(
                            finalResults = emptyList(),
                            segmentResults = accumulatedSegmentHypotheses,
                            partialResults = lastPartialHypotheses
                        )
                        if (bestMatches.isNotEmpty()) {
                            deliverFinalMatches(bestMatches)
                        } else {
                            _state.value = _state.value.copy(isListening = false)
                            destroyActiveRecognizer()
                        }
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = buildRecognitionIntent(
                preferOffline = preferOffline,
                audioSource = audioSource,
                audioSampleRate = audioSampleRate
            )
            try {
                recognizer.startListening(intent)
            } catch (_: Exception) {
                _state.value = _state.value.copy(
                    isListening = false,
                    statusMessageEs = "No se pudo iniciar el reconocimiento de voz en este dispositivo."
                )
                destroyActiveRecognizer()
            }
        }
    }

    private fun deliverFinalMatches(matches: List<String>) {
        if (callbackDelivered) return
        callbackDelivered = true
        val callback = onSpeechCallback
        _state.value = _state.value.copy(
            isListening = false,
            livePartialTranscript = null,
            lastSpokenHypotheses = matches,
            statusMessageEs = null
        )
        destroyActiveRecognizer()
        callback?.invoke(matches)
    }

    private fun buildRecognitionIntent(
        preferOffline: Boolean,
        audioSource: ParcelFileDescriptor? = null,
        audioSampleRate: Int = 16000
    ): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ru-RU")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            if (preferOffline) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
            if (audioSource != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, audioSource)
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1)
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, audioSampleRate)
            }
        }
    }

    private fun mapRecognitionErrorEs(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_NO_MATCH ->
            "No se reconoció voz clara en ruso. Inténtalo más despacio."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
            "No se detectó sonido en el micrófono. Comprueba el micrófono del dispositivo o emulador."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
            "Necesitas conceder permiso de micrófono para el reto oral."
        SpeechRecognizer.ERROR_AUDIO ->
            "Error al capturar audio del micrófono. En el emulador asegúrate de habilitar el micrófono virtual."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            "El reconocimiento de voz requiere conexión a internet o el paquete offline de ruso (ru-RU)."
        SpeechRecognizer.ERROR_SERVER ->
            "El servicio de reconocimiento devolvió un error. Comprueba la conexión o descarga el paquete ruso offline."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
            "El reconocedor de voz está ocupado. Espera un instante e inténtalo de nuevo."
        SpeechRecognizer.ERROR_TOO_MANY_REQUESTS ->
            "Demasiadas peticiones seguidas. Espera unos segundos."
        SpeechRecognizer.ERROR_SERVER_DISCONNECTED ->
            "Se perdió la conexión con el servicio de reconocimiento de voz."
        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ->
            "El motor de reconocimiento no soporta ruso (ru-RU)."
        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
            "El paquete offline de ruso (ru-RU) aún no está descargado. Descárgalo desde Ajustes o conéctate a internet."
        else ->
            "No se pudo completar la captura de voz (código $error)."
    }

    /**
     * Finaliza la captura de audio dejando que el reconocedor entregue el resultado pendiente.
     */
    fun stopListening() {
        runOnMainThread {
            val active = speechRecognizer
            if (active != null) {
                try {
                    active.stopListening()
                } catch (_: Exception) {
                    destroyActiveRecognizer()
                }
                _state.value = _state.value.copy(
                    isListening = false,
                    statusMessageEs = if (lastPartialHypotheses.isNotEmpty() || accumulatedSegmentHypotheses.isNotEmpty()) {
                        "Procesando pronunciación..."
                    } else {
                        _state.value.statusMessageEs
                    }
                )
            } else {
                _state.value = _state.value.copy(isListening = false)
            }
        }
    }

    /**
     * Cancela inmediatamente cualquier reconocimiento activo y libera el SpeechRecognizer.
     */
    fun cancelListening() {
        runOnMainThread {
            destroyActiveRecognizer()
            _state.value = _state.value.copy(
                isListening = false,
                livePartialTranscript = null
            )
        }
    }

    private fun destroyActiveRecognizer() {
        val active = speechRecognizer
        speechRecognizer = null
        onSpeechCallback = null
        if (active != null) {
            try {
                active.cancel()
                active.destroy()
            } catch (_: Exception) {
                // Ignorado al liberar recursos del reconocedor
            }
        }
    }

    fun clearStatusMessage() {
        _state.value = _state.value.copy(statusMessageEs = null)
    }

    fun release() {
        cancelListening()
        supportExecutor.shutdownNow()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
            // Ignorado al liberar recursos de TTS
        }
        tts = null
    }

    private fun runOnMainThread(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }
}
