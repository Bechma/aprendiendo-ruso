package com.bechma.aprendiendoruso.domain

import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.curriculum.ReferenceRegistry
import com.bechma.aprendiendoruso.data.model.ChallengeType
import com.bechma.aprendiendoruso.data.model.ImportedOpenEntry
import com.bechma.aprendiendoruso.data.model.LearningUnit
import com.bechma.aprendiendoruso.data.model.UserProgress
import com.bechma.aprendiendoruso.data.model.VocabItem
import kotlin.random.Random

/**
 * Pregunta jugable dentro de una sesión de juegos y retos.
 */
sealed interface ChallengeQuestion {
    val id: String
    val type: ChallengeType
    val trackedItemId: String?
    val audioTextRu: String
    val sourceIds: List<String>
    val explanationEs: String
    val feedbackExampleRu: String?
    val feedbackExampleTranslationEs: String?

    data class MultipleChoice(
        override val id: String,
        override val type: ChallengeType,
        override val trackedItemId: String?,
        val promptEs: String,
        val highlightRu: String?,
        val highlightIpa: String?,
        val hideWrittenRussianUntilAnswered: Boolean,
        val options: List<String>,
        val correctOption: String,
        override val audioTextRu: String,
        override val explanationEs: String,
        override val sourceIds: List<String>,
        override val feedbackExampleRu: String? = null,
        override val feedbackExampleTranslationEs: String? = null
    ) : ChallengeQuestion

    data class CyrillicWriting(
        override val id: String,
        override val trackedItemId: String?,
        val promptEs: String,
        val hintIpa: String,
        val hintTransliteration: String,
        val expectedRuStressed: String,
        val expectedRuPlain: String,
        val acceptedAnswers: List<String>,
        override val audioTextRu: String,
        override val explanationEs: String,
        override val sourceIds: List<String>,
        override val feedbackExampleRu: String? = null,
        override val feedbackExampleTranslationEs: String? = null
    ) : ChallengeQuestion {
        override val type: ChallengeType = ChallengeType.CYRILLIC_WRITING
    }

    data class SentenceBuilder(
        override val id: String,
        override val trackedItemId: String?,
        val promptSpanishSentence: String,
        val expectedTokens: List<String>,
        val scrambledTokens: List<String>,
        val fullRussianStressed: String,
        override val audioTextRu: String,
        override val explanationEs: String,
        override val sourceIds: List<String>,
        override val feedbackExampleRu: String? = null,
        override val feedbackExampleTranslationEs: String? = null
    ) : ChallengeQuestion {
        override val type: ChallengeType = ChallengeType.SENTENCE_BUILDER
    }

    data class SpeakingPractice(
        override val id: String,
        override val trackedItemId: String?,
        val phraseRuStressed: String,
        val phraseRuPlain: String,
        val ipa: String,
        val transliterationEs: String,
        val meaningEs: String,
        val pronunciationTipEs: String,
        override val audioTextRu: String,
        override val explanationEs: String,
        override val sourceIds: List<String>,
        override val feedbackExampleRu: String? = null,
        override val feedbackExampleTranslationEs: String? = null
    ) : ChallengeQuestion {
        override val type: ChallengeType = ChallengeType.SPEAKING_PRACTICE
    }
}

/**
 * Carta del juego de memoria cirílica.
 */
data class MemoryCard(
    val cardId: String,
    val pairId: String,
    val label: String,
    val subLabel: String?,
    val isRussian: Boolean,
    val audioRu: String
)

/**
 * Generador de sesiones interactivas de aprendizaje:
 * mezcla lectura, comprensión auditiva, escritura cirílica, construcción de frases,
 * duelo gramatical y práctica oral.
 */
object GameChallengeEngine {

    /**
     * Genera una sesión completa (8 retos variados) para una unidad específica.
     */
    fun buildUnitSession(
        unit: LearningUnit,
        random: Random = Random.Default
    ): List<ChallengeQuestion> {
        val questions = mutableListOf<ChallengeQuestion>()
        val vocab = unit.vocabItems.shuffled(random)
        val allVocabPool = CurriculumRepository.allVocabItems

        // 1. Traducción rápida (2 preguntas)
        vocab.take(2).forEach { item ->
            questions += createTranslationQuestion(item, allVocabPool, random)
        }

        // 2. Escucha y elige (1 pregunta de comprensión auditiva pura)
        vocab.getOrNull(2)?.let { item ->
            questions += createListeningQuestion(item, allVocabPool, random)
        }

        // 3. Duelo gramatical (hasta 2 preguntas específicas de la unidad)
        unit.grammarChallenges.shuffled(random).take(2).forEach { gc ->
            questions += ChallengeQuestion.MultipleChoice(
                id = "mc_${gc.id}",
                type = ChallengeType.GRAMMAR_DUEL,
                trackedItemId = null,
                promptEs = gc.promptEs,
                highlightRu = gc.russianTemplate,
                highlightIpa = null,
                hideWrittenRussianUntilAnswered = false,
                options = (listOf(gc.correctAnswer) + gc.distractors).shuffled(random),
                correctOption = gc.correctAnswer,
                audioTextRu = gc.audioPhraseRu,
                explanationEs = gc.explanationEs,
                sourceIds = gc.sourceIds
            )
        }

        // 4. Constructor de frases (1 pregunta con frase real en cirílico)
        val sentenceCandidate = vocab.firstOrNull {
            tokenizeSentence(it.exampleRuPlain).size in 2..5
        }
        if (sentenceCandidate != null) {
            questions += createSentenceBuilderQuestion(sentenceCandidate, random)
        }

        // 5. Escritura cirílica (1 pregunta para practicar teclado ruso)
        val writeCandidate = vocab.firstOrNull { !it.russianPlain.contains(' ') && it.russianPlain.length <= 10 }
            ?: vocab.firstOrNull()
        if (writeCandidate != null) {
            questions += createWritingQuestion(writeCandidate)
        }

        // 6. Práctica oral / Habla en voz alta (1 pregunta)
        val speakCandidate = vocab.lastOrNull()
        if (speakCandidate != null) {
            questions += createSpeakingQuestion(speakCandidate)
        }

        return questions
    }

    /**
     * Genera una sesión enfocada en un modo de juego específico (desde la Arena de Retos).
     */
    fun buildFocusedArenaSession(
        mode: ChallengeType,
        progress: UserProgress,
        random: Random = Random.Default
    ): List<ChallengeQuestion> {
        val unlockedUnits = CurriculumRepository.units.filter {
            CurriculumRepository.isUnitUnlocked(it, progress.completedUnitIds)
        }.ifEmpty { listOf(CurriculumRepository.units.first()) }

        val vocabPool = unlockedUnits.flatMap { it.vocabItems }.shuffled(random)
        val allPool = CurriculumRepository.allVocabItems

        return when (mode) {
            ChallengeType.TRANSLATION_CHOICE -> vocabPool.take(6).map {
                createTranslationQuestion(it, allPool, random)
            }
            ChallengeType.LISTENING_CHOICE -> vocabPool.take(6).map {
                createListeningQuestion(it, allPool, random)
            }
            ChallengeType.CYRILLIC_WRITING -> vocabPool
                .filter { !it.russianPlain.contains('/') }
                .take(6)
                .map { createWritingQuestion(it) }
            ChallengeType.SENTENCE_BUILDER -> vocabPool
                .filter { tokenizeSentence(it.exampleRuPlain).size in 2..6 }
                .take(5)
                .map { createSentenceBuilderQuestion(it, random) }
            ChallengeType.GRAMMAR_DUEL -> unlockedUnits
                .flatMap { it.grammarChallenges }
                .shuffled(random)
                .take(6)
                .map { gc ->
                    ChallengeQuestion.MultipleChoice(
                        id = "arena_${gc.id}",
                        type = ChallengeType.GRAMMAR_DUEL,
                        trackedItemId = null,
                        promptEs = gc.promptEs,
                        highlightRu = gc.russianTemplate,
                        highlightIpa = null,
                        hideWrittenRussianUntilAnswered = false,
                        options = (listOf(gc.correctAnswer) + gc.distractors).shuffled(random),
                        correctOption = gc.correctAnswer,
                        audioTextRu = gc.audioPhraseRu,
                        explanationEs = gc.explanationEs,
                        sourceIds = gc.sourceIds
                    )
                }
            ChallengeType.SPEAKING_PRACTICE -> vocabPool.take(5).map {
                createSpeakingQuestion(it)
            }
            ChallengeType.MEMORY_MATCH -> emptyList()
        }
    }

    /**
     * Genera el Reto Diario / Repaso Inteligente SRS priorizando palabras débiles o pendientes.
     */
    fun buildDailyReviewSession(
        progress: UserProgress,
        random: Random = Random.Default
    ): List<ChallengeQuestion> {
        val dueIds = SrsEngine.dueReviewItemIds(progress)
        val dueVocab = dueIds.mapNotNull { CurriculumRepository.getVocabItem(it) }
        val unlockedVocab = CurriculumRepository.units
            .filter { CurriculumRepository.isUnitUnlocked(it, progress.completedUnitIds) }
            .flatMap { it.vocabItems }

        val targetItems = (dueVocab + unlockedVocab.shuffled(random))
            .distinctBy { it.id }
            .take(6)

        val allPool = CurriculumRepository.allVocabItems
        return targetItems.mapIndexed { index, item ->
            when (index % 4) {
                0 -> createTranslationQuestion(item, allPool, random)
                1 -> createListeningQuestion(item, allPool, random)
                2 -> createWritingQuestion(item)
                else -> createSpeakingQuestion(item)
            }
        }
    }

    /**
     * Genera una sesión jugable a partir de entradas abiertas importadas de Tatoeba y OpenRussian.
     */
    fun buildImportedDeckSession(
        entries: List<ImportedOpenEntry>,
        random: Random = Random.Default
    ): List<ChallengeQuestion> {
        if (entries.isEmpty()) return emptyList()
        val selected = entries.shuffled(random).take(6)
        val fallbackSpanish = CurriculumRepository.allVocabItems.map { it.spanish }
        val allTranslations = (entries.map { it.translation } + fallbackSpanish).distinct()

        return selected.mapIndexed { idx, entry ->
            val srcId = if (entry.provider == "Tatoeba") {
                ReferenceRegistry.TATOEBA
            } else {
                ReferenceRegistry.OPEN_RUSSIAN
            }
            when (idx % 3) {
                0 -> {
                    val distractors = allTranslations
                        .filter { it != entry.translation }
                        .shuffled(random)
                        .take(3)
                    ChallengeQuestion.MultipleChoice(
                        id = "imp_tr_${entry.id}",
                        type = ChallengeType.TRANSLATION_CHOICE,
                        trackedItemId = entry.id,
                        promptEs = "Entrada abierta (${entry.provider}): ¿qué significa?",
                        highlightRu = entry.russianStressed,
                        highlightIpa = entry.metadataLabel,
                        hideWrittenRussianUntilAnswered = false,
                        options = (listOf(entry.translation) + distractors).shuffled(random),
                        correctOption = entry.translation,
                        audioTextRu = entry.russianPlain,
                        explanationEs = "Fuente abierta: ${entry.provider} · ${entry.license}.",
                        sourceIds = listOf(srcId),
                        feedbackExampleRu = entry.exampleSentenceRu,
                        feedbackExampleTranslationEs = entry.exampleSentenceTranslation
                    )
                }
                1 -> {
                    if (entry.russianPlain.length <= 16 && !entry.russianPlain.contains(' ')) {
                        ChallengeQuestion.CyrillicWriting(
                            id = "imp_wr_${entry.id}",
                            trackedItemId = entry.id,
                            promptEs = "Escribe en cirílico (${entry.provider}): «${entry.translation}»",
                            hintIpa = entry.metadataLabel,
                            hintTransliteration = entry.russianPlain.take(2) + "…",
                            expectedRuStressed = entry.russianStressed,
                            expectedRuPlain = entry.russianPlain,
                            acceptedAnswers = listOf(entry.russianPlain, entry.russianStressed),
                            audioTextRu = entry.russianPlain,
                            explanationEs = "Fuente abierta: ${entry.provider} · ${entry.license}.",
                            sourceIds = listOf(srcId),
                            feedbackExampleRu = entry.exampleSentenceRu,
                            feedbackExampleTranslationEs = entry.exampleSentenceTranslation
                        )
                    } else {
                        val tokens = tokenizeSentence(entry.russianPlain)
                        if (tokens.size in 2..6) {
                            val scrambled = tokens.shuffled(random).let { if (it == tokens) it.reversed() else it }
                            ChallengeQuestion.SentenceBuilder(
                                id = "imp_sb_${entry.id}",
                                trackedItemId = entry.id,
                                promptSpanishSentence = entry.translation,
                                expectedTokens = tokens,
                                scrambledTokens = scrambled,
                                fullRussianStressed = entry.russianStressed,
                                audioTextRu = entry.russianPlain,
                                explanationEs = "Fuente abierta: ${entry.provider} · ${entry.license}.",
                                sourceIds = listOf(srcId)
                            )
                        } else {
                            ChallengeQuestion.SpeakingPractice(
                                id = "imp_sp_${entry.id}",
                                trackedItemId = entry.id,
                                phraseRuStressed = entry.russianStressed,
                                phraseRuPlain = entry.russianPlain,
                                ipa = entry.metadataLabel,
                                transliterationEs = entry.provider,
                                meaningEs = entry.translation,
                                pronunciationTipEs = "Escucha el modelo de audio y repite respetando las sílabas tónicas.",
                                audioTextRu = entry.russianPlain,
                                explanationEs = "Fuente abierta: ${entry.provider} · ${entry.license}.",
                                sourceIds = listOf(srcId),
                                feedbackExampleRu = entry.exampleSentenceRu,
                                feedbackExampleTranslationEs = entry.exampleSentenceTranslation
                            )
                        }
                    }
                }
                else -> ChallengeQuestion.SpeakingPractice(
                    id = "imp_sp_${entry.id}",
                    trackedItemId = entry.id,
                    phraseRuStressed = entry.russianStressed,
                    phraseRuPlain = entry.russianPlain,
                    ipa = entry.metadataLabel,
                    transliterationEs = entry.provider,
                    meaningEs = entry.translation,
                    pronunciationTipEs = "Escucha el audio y repite en voz alta (${entry.provider}).",
                    audioTextRu = entry.russianPlain,
                    explanationEs = "Fuente abierta: ${entry.provider} · ${entry.license}.",
                    sourceIds = listOf(srcId),
                    feedbackExampleRu = entry.exampleSentenceRu,
                    feedbackExampleTranslationEs = entry.exampleSentenceTranslation
                )
            }
        }
    }

    /**
     * Genera un tablero de Memoria Cirílica (6 parejas = 12 cartas).
     */
    fun buildMemoryDeck(
        progress: UserProgress,
        unitId: String? = null,
        random: Random = Random.Default
    ): List<MemoryCard> {
        val pool = if (unitId != null) {
            CurriculumRepository.getUnit(unitId)?.vocabItems.orEmpty()
        } else {
            CurriculumRepository.units
                .filter { CurriculumRepository.isUnitUnlocked(it, progress.completedUnitIds) }
                .flatMap { it.vocabItems }
        }.ifEmpty { CurriculumRepository.units.first().vocabItems }

        val selected = pool.shuffled(random).take(6)
        val cards = selected.flatMap { item ->
            listOf(
                MemoryCard(
                    cardId = "ru_${item.id}",
                    pairId = item.id,
                    label = item.russianStressed,
                    subLabel = item.transliterationEs,
                    isRussian = true,
                    audioRu = item.russianPlain
                ),
                MemoryCard(
                    cardId = "es_${item.id}",
                    pairId = item.id,
                    label = item.spanish,
                    subLabel = item.partOfSpeech.labelEs,
                    isRussian = false,
                    audioRu = item.russianPlain
                )
            )
        }
        return cards.shuffled(random)
    }

    private fun createTranslationQuestion(
        item: VocabItem,
        pool: List<VocabItem>,
        random: Random
    ): ChallengeQuestion.MultipleChoice {
        val distractors = pool
            .filter { it.id != item.id && it.spanish != item.spanish }
            .shuffled(random)
            .take(3)
            .map { it.spanish }
        return ChallengeQuestion.MultipleChoice(
            id = "tr_${item.id}",
            type = ChallengeType.TRANSLATION_CHOICE,
            trackedItemId = item.id,
            promptEs = "¿Qué significa esta palabra o expresión en español?",
            highlightRu = item.russianStressed,
            highlightIpa = "${item.ipa} · ${item.transliterationEs}",
            hideWrittenRussianUntilAnswered = false,
            options = (listOf(item.spanish) + distractors).shuffled(random),
            correctOption = item.spanish,
            audioTextRu = item.russianPlain,
            explanationEs = item.grammarNote,
            sourceIds = item.sourceIds,
            feedbackExampleRu = item.exampleRuStressed,
            feedbackExampleTranslationEs = item.exampleEs
        )
    }

    private fun createListeningQuestion(
        item: VocabItem,
        pool: List<VocabItem>,
        random: Random
    ): ChallengeQuestion.MultipleChoice {
        val distractors = pool
            .filter { it.id != item.id && it.russianPlain != item.russianPlain }
            .shuffled(random)
            .take(3)
            .map { "${it.russianStressed} (${it.spanish})" }
        val correctLabel = "${item.russianStressed} (${item.spanish})"
        return ChallengeQuestion.MultipleChoice(
            id = "ls_${item.id}",
            type = ChallengeType.LISTENING_CHOICE,
            trackedItemId = item.id,
            promptEs = "Escucha el audio en ruso y elige la opción que corresponde:",
            highlightRu = item.russianStressed,
            highlightIpa = item.ipa,
            hideWrittenRussianUntilAnswered = true,
            options = (listOf(correctLabel) + distractors).shuffled(random),
            correctOption = correctLabel,
            audioTextRu = item.russianPlain,
            explanationEs = item.grammarNote,
            sourceIds = item.sourceIds,
            feedbackExampleRu = item.exampleRuStressed,
            feedbackExampleTranslationEs = item.exampleEs
        )
    }

    private fun createWritingQuestion(item: VocabItem): ChallengeQuestion.CyrillicWriting {
        val cleanTarget = item.russianPlain.substringBefore("/").trim()
        val cleanStressed = item.russianStressed.substringBefore("/").trim()
        return ChallengeQuestion.CyrillicWriting(
            id = "wr_${item.id}",
            trackedItemId = item.id,
            promptEs = "Escribe en cirílico: «${item.spanish}»",
            hintIpa = item.ipa,
            hintTransliteration = item.transliterationEs,
            expectedRuStressed = cleanStressed,
            expectedRuPlain = cleanTarget,
            acceptedAnswers = listOf(cleanTarget, cleanStressed),
            audioTextRu = cleanTarget,
            explanationEs = item.grammarNote,
            sourceIds = item.sourceIds,
            feedbackExampleRu = item.exampleRuStressed,
            feedbackExampleTranslationEs = item.exampleEs
        )
    }

    private fun createSentenceBuilderQuestion(
        item: VocabItem,
        random: Random
    ): ChallengeQuestion.SentenceBuilder {
        val tokens = tokenizeSentence(item.exampleRuPlain)
        val scrambled = if (tokens.size > 1) {
            var attempt = tokens.shuffled(random)
            if (attempt == tokens) attempt = tokens.reversed()
            attempt
        } else {
            tokens
        }
        return ChallengeQuestion.SentenceBuilder(
            id = "sb_${item.id}",
            trackedItemId = item.id,
            promptSpanishSentence = item.exampleEs,
            expectedTokens = tokens,
            scrambledTokens = scrambled,
            fullRussianStressed = item.exampleRuStressed,
            audioTextRu = item.exampleRuPlain,
            explanationEs = item.grammarNote,
            sourceIds = item.sourceIds
        )
    }

    private fun createSpeakingQuestion(item: VocabItem): ChallengeQuestion.SpeakingPractice {
        val useExample = item.exampleRuPlain.length <= 28
        val targetStressed = if (useExample) item.exampleRuStressed else item.russianStressed
        val targetPlain = if (useExample) item.exampleRuPlain else item.russianPlain
        val targetMeaning = if (useExample) item.exampleEs else item.spanish
        return ChallengeQuestion.SpeakingPractice(
            id = "sp_${item.id}",
            trackedItemId = item.id,
            phraseRuStressed = targetStressed,
            phraseRuPlain = targetPlain,
            ipa = item.ipa,
            transliterationEs = item.transliterationEs,
            meaningEs = targetMeaning,
            pronunciationTipEs = item.grammarNote,
            audioTextRu = targetPlain,
            explanationEs = "Practica la entonación y el acento tónico.",
            sourceIds = item.sourceIds,
            feedbackExampleRu = if (useExample) null else item.exampleRuStressed,
            feedbackExampleTranslationEs = if (useExample) null else item.exampleEs
        )
    }

    fun tokenizeSentence(sentence: String): List<String> =
        sentence
            .replace(Regex("[.!?,;:—\"«»]"), "")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
}
