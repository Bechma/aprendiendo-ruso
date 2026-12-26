package com.bechma.aprendiendoruso.data.progress

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bechma.aprendiendoruso.data.model.UserProgress
import com.bechma.aprendiendoruso.domain.SrsEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aprendiendo_ruso_progress"
)

/**
 * Almacenamiento local persistente del progreso del estudiante usando Jetpack DataStore.
 */
class ProgressStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val progressKey = stringPreferencesKey("user_progress_json")

    val progressFlow: Flow<UserProgress> = context.progressDataStore.data.map { prefs ->
        val raw = prefs[progressKey]
        if (raw.isNullOrBlank()) {
            UserProgress()
        } else {
            runCatching { json.decodeFromString<UserProgress>(raw) }
                .getOrDefault(UserProgress())
        }
    }

    suspend fun updateProgress(transform: (UserProgress) -> UserProgress) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[progressKey]?.let { raw ->
                runCatching { json.decodeFromString<UserProgress>(raw) }.getOrNull()
            } ?: UserProgress()
            val updated = transform(current)
            prefs[progressKey] = json.encodeToString(updated)
        }
    }

    suspend fun recordItemAnswer(
        itemId: String,
        wasCorrect: Boolean,
        isWriting: Boolean = false,
        isSpeaking: Boolean = false
    ) {
        val today = SrsEngine.currentEpochDay()
        updateProgress { current ->
            val updatedItem = SrsEngine.recordReview(
                previous = current.srsItems[itemId],
                itemId = itemId,
                wasCorrect = wasCorrect,
                todayEpochDay = today
            )
            val xpGain = if (wasCorrect) 12 else 3
            current.copy(
                totalXp = current.totalXp + xpGain,
                streakDays = SrsEngine.updatedStreak(current.streakDays, current.lastStudyEpochDay, today),
                lastStudyEpochDay = today,
                writingChallengesCompleted = current.writingChallengesCompleted + if (isWriting && wasCorrect) 1 else 0,
                speakingChallengesCompleted = current.speakingChallengesCompleted + if (isSpeaking && wasCorrect) 1 else 0,
                srsItems = current.srsItems + (itemId to updatedItem)
            )
        }
    }

    suspend fun recordSessionComplete(
        unitId: String?,
        bonusXp: Int,
        isDailyChallenge: Boolean,
        passedUnitThreshold: Boolean
    ) {
        val today = SrsEngine.currentEpochDay()
        updateProgress { current ->
            val newCompletedUnits = if (unitId != null && passedUnitThreshold) {
                current.completedUnitIds + unitId
            } else {
                current.completedUnitIds
            }
            val newDailyDays = if (isDailyChallenge) {
                current.dailyChallengesCompletedEpochDays + today
            } else {
                current.dailyChallengesCompletedEpochDays
            }
            current.copy(
                totalXp = current.totalXp + bonusXp,
                streakDays = SrsEngine.updatedStreak(current.streakDays, current.lastStudyEpochDay, today),
                lastStudyEpochDay = today,
                completedUnitIds = newCompletedUnits,
                completedGameSessions = current.completedGameSessions + 1,
                dailyChallengesCompletedEpochDays = newDailyDays
            )
        }
    }

    suspend fun toggleSlowAudio() {
        updateProgress { it.copy(slowAudioDefault = !it.slowAudioDefault) }
    }

    suspend fun toggleKeyboardHints() {
        updateProgress { it.copy(showPhoneticHintsOnKeyboard = !it.showPhoneticHintsOnKeyboard) }
    }

    suspend fun resetProgress() {
        updateProgress { UserProgress() }
    }
}
