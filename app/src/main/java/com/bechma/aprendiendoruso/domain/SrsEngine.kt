package com.bechma.aprendiendoruso.domain

import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.model.Achievement
import com.bechma.aprendiendoruso.data.model.SrsItemState
import com.bechma.aprendiendoruso.data.model.UserProgress
import java.time.LocalDate

/**
 * Motor de Repetición Espaciada (Leitner), rachas diarias, niveles de experiencia y logros.
 */
object SrsEngine {

    // Intervalos en días para las cajas Leitner 0..5
    private val boxIntervalsDays = intArrayOf(0, 1, 3, 7, 14, 30)

    fun currentEpochDay(): Long = LocalDate.now().toEpochDay()

    /**
     * Actualiza el estado SRS de un elemento según si el usuario acertó o falló.
     */
    fun recordReview(
        previous: SrsItemState?,
        itemId: String,
        wasCorrect: Boolean,
        todayEpochDay: Long = currentEpochDay()
    ): SrsItemState {
        val current = previous ?: SrsItemState(itemId = itemId)
        val newBox = if (wasCorrect) {
            (current.box + 1).coerceAtMost(boxIntervalsDays.lastIndex)
        } else {
            (current.box - 1).coerceAtLeast(1).let { if (current.box <= 1) 0 else it }
        }
        val interval = boxIntervalsDays[newBox].toLong()
        return current.copy(
            box = newBox,
            correctCount = current.correctCount + if (wasCorrect) 1 else 0,
            wrongCount = current.wrongCount + if (wasCorrect) 0 else 1,
            lastReviewedEpochDay = todayEpochDay,
            nextReviewEpochDay = todayEpochDay + interval
        )
    }

    /**
     * Calcula la racha diaria de estudio.
     */
    fun updatedStreak(
        currentStreak: Int,
        lastStudyEpochDay: Long,
        todayEpochDay: Long = currentEpochDay()
    ): Int {
        return when {
            lastStudyEpochDay == 0L -> 1
            lastStudyEpochDay == todayEpochDay -> currentStreak.coerceAtLeast(1)
            lastStudyEpochDay == todayEpochDay - 1L -> currentStreak + 1
            else -> 1
        }
    }

    /**
     * Devuelve los IDs de palabras que requieren repaso hoy (priorizando las más débiles).
     */
    fun dueReviewItemIds(
        progress: UserProgress,
        todayEpochDay: Long = currentEpochDay()
    ): List<String> {
        return progress.srsItems.values
            .filter { it.nextReviewEpochDay <= todayEpochDay || it.box <= 1 }
            .sortedWith(compareBy<SrsItemState> { it.box }.thenBy { it.nextReviewEpochDay })
            .map { it.itemId }
    }

    /**
     * Porcentaje de dominio de una unidad (0f..1f) basado en las cajas SRS de sus vocabItems.
     */
    fun unitMasteryFraction(unitId: String, progress: UserProgress): Float {
        val unit = CurriculumRepository.getUnit(unitId) ?: return 0f
        if (unit.vocabItems.isEmpty()) return 0f
        val maxScore = unit.vocabItems.size * 3.0 // Caja 3+ cuenta como dominado para A1
        val currentScore = unit.vocabItems.sumOf { item ->
            val box = progress.srsItems[item.id]?.box ?: 0
            box.coerceAtMost(3)
        }
        val baseFraction = (currentScore / maxScore).toFloat().coerceIn(0f, 1f)
        return if (unitId in progress.completedUnitIds) maxOf(baseFraction, 0.5f) else baseFraction
    }

    data class LearnerRank(
        val levelNumber: Int,
        val titleEs: String,
        val currentLevelXp: Int,
        val nextLevelXp: Int
    ) {
        val progressFraction: Float
            get() = if (nextLevelXp <= 0) 1f else (currentLevelXp.toFloat() / nextLevelXp.toFloat()).coerceIn(0f, 1f)
    }

    fun calculateRank(totalXp: Int): LearnerRank {
        val xpPerLevel = 150
        val level = (totalXp / xpPerLevel) + 1
        val remainder = totalXp % xpPerLevel
        val title = when {
            level == 1 -> "Iniciado Cirílico (A0)"
            level == 2 -> "Lector de Letras (A0)"
            level == 3 -> "Viajero de Moscú (A1)"
            level == 4 -> "Conversador Inicial (A1)"
            level == 5 -> "Domador de Casos (A1)"
            level == 6 -> "Estratega Gramatical (A1+)"
            else -> "Embajador del Ruso (A1+)"
        }
        return LearnerRank(
            levelNumber = level,
            titleEs = title,
            currentLevelXp = remainder,
            nextLevelXp = xpPerLevel
        )
    }

    fun computeAchievements(progress: UserProgress): List<Achievement> {
        val masteredWords = progress.srsItems.values.count { it.box >= 2 }
        val alphabetUnitsDone = listOf("u1_cyrillic_friends", "u2_cyrillic_false_friends", "u3_cyrillic_complete")
            .count { it in progress.completedUnitIds }
        return listOf(
            Achievement(
                id = "ach_first_step",
                title = "Primer paso (Пе́рвый шаг)",
                description = "Completa tu primera sesión de juegos o retos.",
                unlocked = progress.completedGameSessions >= 1,
                progressLabel = "${progress.completedGameSessions.coerceAtMost(1)}/1"
            ),
            Achievement(
                id = "ach_alphabet",
                title = "Maestro del Cirílico",
                description = "Completa las 3 unidades del alfabeto ruso (33 letras).",
                unlocked = alphabetUnitsDone >= 3,
                progressLabel = "$alphabetUnitsDone/3 unidades"
            ),
            Achievement(
                id = "ach_writer",
                title = "Escriba en Cirílico",
                description = "Resuelve 10 retos de escritura en teclado cirílico.",
                unlocked = progress.writingChallengesCompleted >= 10,
                progressLabel = "${progress.writingChallengesCompleted.coerceAtMost(10)}/10"
            ),
            Achievement(
                id = "ach_speaker",
                title = "Voz en Ruso",
                description = "Completa 5 retos de pronunciación hablando en voz alta.",
                unlocked = progress.speakingChallengesCompleted >= 5,
                progressLabel = "${progress.speakingChallengesCompleted.coerceAtMost(5)}/5"
            ),
            Achievement(
                id = "ach_vocab",
                title = "Léxico A1 en Marcha",
                description = "Afianza 25 palabras rusas en repetición espaciada (caja ≥ 2).",
                unlocked = masteredWords >= 25,
                progressLabel = "${masteredWords.coerceAtMost(25)}/25 palabras"
            ),
            Achievement(
                id = "ach_streak",
                title = "Constancia Diaria",
                description = "Alcanza una racha de 3 días seguidos estudiando.",
                unlocked = progress.streakDays >= 3,
                progressLabel = "${progress.streakDays.coerceAtMost(3)}/3 días"
            ),
            Achievement(
                id = "ach_six_cases",
                title = "Maestro de los 6 Casos (A2)",
                description = "Completa las unidades de Prepositivo, Acusativo, Genitivo, Dativo e Instrumental.",
                unlocked = listOf(
                    "u7_prepositional_case",
                    "u8_accusative_case",
                    "u9_genitive_numbers",
                    "u11_dative_case",
                    "u12_instrumental_case"
                ).all { it in progress.completedUnitIds },
                progressLabel = "${
                    listOf(
                        "u7_prepositional_case",
                        "u8_accusative_case",
                        "u9_genitive_numbers",
                        "u11_dative_case",
                        "u12_instrumental_case"
                    ).count { it in progress.completedUnitIds }
                }/5 casos"
            ),
            Achievement(
                id = "ach_open_corpus",
                title = "Investigador de Corpus Abierto",
                description = "Importa al menos 3 entradas de Tatoeba u OpenRussian a tu mazo personal.",
                unlocked = progress.importedEntries.size >= 3,
                progressLabel = "${progress.importedEntries.size.coerceAtMost(3)}/3 entradas"
            )
        )
    }
}
