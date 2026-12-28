package com.bechma.aprendiendoruso.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bechma.aprendiendoruso.audio.AudioEngineState
import com.bechma.aprendiendoruso.audio.RussianAudioEngine
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.model.AppThemeMode
import com.bechma.aprendiendoruso.data.model.ChallengeType
import com.bechma.aprendiendoruso.data.model.ImportedOpenEntry
import com.bechma.aprendiendoruso.data.model.UserProgress
import com.bechma.aprendiendoruso.data.opendata.OpenDataClient
import com.bechma.aprendiendoruso.data.progress.ProgressStore
import com.bechma.aprendiendoruso.domain.ChallengeQuestion
import com.bechma.aprendiendoruso.domain.GameChallengeEngine
import com.bechma.aprendiendoruso.domain.MemoryCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Estado de búsqueda en vivo sobre APIs abiertas (Tatoeba / OpenRussian).
 */
data class OpenDataUiState(
    val selectedProvider: String = "Tatoeba",
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<ImportedOpenEntry> = emptyList(),
    val statusMessage: String? = null
)

/**
 * Sesión activa de juegos o retos.
 */
data class ActiveSessionState(
    val title: String,
    val unitId: String? = null,
    val isDailyChallenge: Boolean = false,
    val questions: List<ChallengeQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val earnedXp: Int = 0,
    val isCompleted: Boolean = false
)

/**
 * ViewModel principal de la aplicación: coordina progreso persistente,
 * motor de audio ruso (TTS + SpeechRecognizer) y sesiones de juego.
 */
class LearningViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = ProgressStore(application.applicationContext)
    private val audioEngine = RussianAudioEngine(application.applicationContext)

    val progress: StateFlow<UserProgress> = progressStore.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserProgress()
    )

    val audioState: StateFlow<AudioEngineState> = audioEngine.state

    val activePlaybackKey: StateFlow<String?> = audioEngine.state
        .map { it.activePlaybackKey }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _activeSession = MutableStateFlow<ActiveSessionState?>(null)
    val activeSession: StateFlow<ActiveSessionState?> = _activeSession.asStateFlow()

    private val _memoryDeck = MutableStateFlow<List<MemoryCard>>(emptyList())
    val memoryDeck: StateFlow<List<MemoryCard>> = _memoryDeck.asStateFlow()

    private val _openDataState = MutableStateFlow(OpenDataUiState())
    val openDataState: StateFlow<OpenDataUiState> = _openDataState.asStateFlow()

    init {
        viewModelScope.launch {
            progress.collect { current ->
                audioEngine.applyVoiceByName(current.selectedRussianVoiceName)
                audioEngine.setPreferCloudStt(current.preferCloudStt)
            }
        }
    }

    fun selectRussianVoice(voiceName: String?) {
        audioEngine.applyVoiceByName(voiceName)
        viewModelScope.launch {
            progressStore.setSelectedRussianVoice(voiceName)
        }
    }

    fun previewRussianVoice(voiceName: String?) {
        audioEngine.previewVoice(voiceName)
    }

    fun setPreferCloudStt(preferCloud: Boolean) {
        audioEngine.setPreferCloudStt(preferCloud)
        viewModelScope.launch {
            progressStore.setPreferCloudStt(preferCloud)
        }
    }

    fun refreshRussianVoices() {
        audioEngine.refreshVoices()
    }

    fun speakRussian(text: String, forceSlow: Boolean? = null) {
        val slow = forceSlow ?: progress.value.slowAudioDefault
        audioEngine.speakRussian(text, slow = slow)
    }

    fun startSpeechRecognition(onResults: (List<String>) -> Unit) {
        audioEngine.startListeningRussian(onResults)
    }

    fun stopSpeechRecognition() {
        audioEngine.stopListening()
    }

    fun cancelSpeechRecognition() {
        audioEngine.cancelListening()
    }

    fun downloadOfflineRussianStt() {
        setPreferCloudStt(false)
        audioEngine.downloadOfflineRussianSttModel()
    }

    fun clearAudioMessage() {
        audioEngine.clearStatusMessage()
    }

    fun startUnitSession(unitId: String) {
        val unit = CurriculumRepository.getUnit(unitId) ?: return
        val questions = GameChallengeEngine.buildUnitSession(unit)
        _activeSession.value = ActiveSessionState(
            title = "Unidad ${unit.order}: ${unit.title}",
            unitId = unit.id,
            isDailyChallenge = false,
            questions = questions
        )
    }

    fun startDailyChallenge() {
        val questions = GameChallengeEngine.buildDailyReviewSession(progress.value)
        _activeSession.value = ActiveSessionState(
            title = "Reto Diario y Repaso SRS",
            unitId = null,
            isDailyChallenge = true,
            questions = questions
        )
    }

    fun startArenaMode(mode: ChallengeType) {
        if (mode == ChallengeType.MEMORY_MATCH) {
            startMemoryGame(null)
            return
        }
        val questions = GameChallengeEngine.buildFocusedArenaSession(mode, progress.value)
        _activeSession.value = ActiveSessionState(
            title = mode.labelEs,
            unitId = null,
            isDailyChallenge = false,
            questions = questions
        )
    }

    fun selectOpenDataProvider(provider: String) {
        _openDataState.value = _openDataState.value.copy(
            selectedProvider = provider,
            results = emptyList(),
            statusMessage = null
        )
    }

    fun updateOpenDataQuery(query: String) {
        _openDataState.value = _openDataState.value.copy(query = query)
    }

    fun searchOpenData(customQuery: String? = null) {
        val current = _openDataState.value
        val term = (customQuery ?: current.query).trim()
        if (term.isBlank()) return

        _openDataState.value = current.copy(
            query = term,
            isLoading = true,
            statusMessage = null
        )
        viewModelScope.launch {
            val result = if (current.selectedProvider == "Tatoeba") {
                OpenDataClient.searchTatoeba(term, limit = 10)
            } else {
                OpenDataClient.searchOpenRussian(term, limit = 10)
            }
            result.fold(
                onSuccess = { list ->
                    _openDataState.value = _openDataState.value.copy(
                        isLoading = false,
                        results = list,
                        statusMessage = if (list.isEmpty()) {
                            "No se encontraron resultados para «$term». Prueba con una palabra rusa como «привет», «дом» o «спасибо»."
                        } else {
                            "${list.size} resultados verificados de ${current.selectedProvider}."
                        }
                    )
                },
                onFailure = { err ->
                    _openDataState.value = _openDataState.value.copy(
                        isLoading = false,
                        statusMessage = "Sin conexión o error al consultar ${current.selectedProvider}: ${err.message ?: "revisa internet"}. Puedes importar el paquete inicial offline."
                    )
                }
            )
        }
    }

    fun importOpenEntry(entry: ImportedOpenEntry) {
        viewModelScope.launch {
            progressStore.importOpenEntries(listOf(entry))
        }
    }

    fun importCuratedStarterPack() {
        viewModelScope.launch {
            progressStore.importOpenEntries(OpenDataClient.curatedStarterPack)
            _openDataState.value = _openDataState.value.copy(
                statusMessage = "Paquete inicial importado (6 entradas verificadas de Tatoeba y OpenRussian)."
            )
        }
    }

    fun removeImportedEntry(entryId: String) {
        viewModelScope.launch {
            progressStore.removeImportedEntry(entryId)
        }
    }

    fun startImportedDeckSession(): Boolean {
        val entries = progress.value.importedEntries
        if (entries.isEmpty()) return false
        val questions = GameChallengeEngine.buildImportedDeckSession(entries)
        if (questions.isEmpty()) return false
        _activeSession.value = ActiveSessionState(
            title = "Mazo Abierto (Tatoeba / OpenRussian)",
            unitId = null,
            isDailyChallenge = false,
            questions = questions
        )
        return true
    }

    fun startMemoryGame(unitId: String?) {
        _memoryDeck.value = GameChallengeEngine.buildMemoryDeck(progress.value, unitId)
    }

    fun submitQuestionResult(
        question: ChallengeQuestion,
        wasCorrect: Boolean
    ) {
        val isWriting = question is ChallengeQuestion.CyrillicWriting
        val isSpeaking = question is ChallengeQuestion.SpeakingPractice
        val xpGain = if (wasCorrect) 12 else 3

        val session = _activeSession.value ?: return
        _activeSession.value = session.copy(
            correctCount = session.correctCount + if (wasCorrect) 1 else 0,
            wrongCount = session.wrongCount + if (wasCorrect) 0 else 1,
            earnedXp = session.earnedXp + xpGain
        )

        val itemId = question.trackedItemId
        viewModelScope.launch {
            if (itemId != null) {
                progressStore.recordItemAnswer(
                    itemId = itemId,
                    wasCorrect = wasCorrect,
                    isWriting = isWriting,
                    isSpeaking = isSpeaking
                )
            } else {
                progressStore.updateProgress { cur ->
                    val today = com.bechma.aprendiendoruso.domain.SrsEngine.currentEpochDay()
                    cur.copy(
                        totalXp = cur.totalXp + xpGain,
                        streakDays = com.bechma.aprendiendoruso.domain.SrsEngine.updatedStreak(
                            cur.streakDays, cur.lastStudyEpochDay, today
                        ),
                        lastStudyEpochDay = today,
                        writingChallengesCompleted = cur.writingChallengesCompleted + if (isWriting && wasCorrect) 1 else 0,
                        speakingChallengesCompleted = cur.speakingChallengesCompleted + if (isSpeaking && wasCorrect) 1 else 0
                    )
                }
            }
        }
    }

    fun advanceSession() {
        val session = _activeSession.value ?: return
        val nextIndex = session.currentIndex + 1
        if (nextIndex >= session.questions.size) {
            val total = session.questions.size.coerceAtLeast(1)
            val accuracy = session.correctCount.toFloat() / total.toFloat()
            val passedUnit = accuracy >= 0.6f
            val bonusXp = if (passedUnit) 35 else 15
            _activeSession.value = session.copy(
                isCompleted = true,
                earnedXp = session.earnedXp + bonusXp
            )
            viewModelScope.launch {
                progressStore.recordSessionComplete(
                    unitId = session.unitId,
                    bonusXp = bonusXp,
                    isDailyChallenge = session.isDailyChallenge,
                    passedUnitThreshold = passedUnit
                )
            }
        } else {
            _activeSession.value = session.copy(currentIndex = nextIndex)
        }
    }

    fun finishMemoryGame(moves: Int) {
        val bonusXp = when {
            moves <= 10 -> 45
            moves <= 15 -> 35
            else -> 25
        }
        viewModelScope.launch {
            progressStore.recordSessionComplete(
                unitId = null,
                bonusXp = bonusXp,
                isDailyChallenge = false,
                passedUnitThreshold = false
            )
        }
    }

    fun toggleSlowAudio() {
        viewModelScope.launch { progressStore.toggleSlowAudio() }
    }

    fun toggleHideTranslationsByDefault() {
        viewModelScope.launch { progressStore.toggleHideTranslationsByDefault() }
    }

    fun toggleHideXpGain() {
        viewModelScope.launch { progressStore.toggleHideXpGain() }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { progressStore.setThemeMode(mode) }
    }

    fun resetProgress() {
        viewModelScope.launch { progressStore.resetProgress() }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
