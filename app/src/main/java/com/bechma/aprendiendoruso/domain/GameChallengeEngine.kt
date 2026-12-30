package com.bechma.aprendiendoruso.domain

import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.curriculum.ReferenceRegistry
import com.bechma.aprendiendoruso.data.model.CefrLevel
import com.bechma.aprendiendoruso.data.model.ChallengeType
import com.bechma.aprendiendoruso.data.model.GrammarChallengeSpec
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
        val showAudioBeforeAnswer: Boolean = true,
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
        val distractorTokens: List<String> = emptyList(),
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
            questions += createGrammarQuestion(id = "mc_${gc.id}", gc = gc, random = random)
        }

        // 4. Constructor de frases (1 pregunta con frase real en cirílico + palabras impostoras según dificultad)
        val sentenceCandidate = vocab.firstOrNull {
            tokenizeSentence(it.exampleRuPlain).size in 2..6
        }
        if (sentenceCandidate != null) {
            val seenUnits = CurriculumRepository.units.filter { it.order <= unit.order }
            questions += createSentenceBuilderQuestion(
                item = sentenceCandidate,
                preferredUnits = listOf(unit),
                seenUnits = seenUnits,
                level = unit.level,
                random = random
            )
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
                .map { item ->
                    val itemUnit = CurriculumRepository.getUnit(item.unitId)
                    val unitSeen = if (itemUnit != null) {
                        CurriculumRepository.units.filter { it.order <= itemUnit.order }
                    } else {
                        unlockedUnits
                    }
                    createSentenceBuilderQuestion(
                        item = item,
                        preferredUnits = listOfNotNull(itemUnit).ifEmpty { unlockedUnits },
                        seenUnits = unitSeen,
                        level = itemUnit?.level,
                        random = random
                    )
                }
            ChallengeType.GRAMMAR_DUEL -> unlockedUnits
                .flatMap { it.grammarChallenges }
                .shuffled(random)
                .take(6)
                .map { gc ->
                    createGrammarQuestion(id = "arena_${gc.id}", gc = gc, random = random)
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
                            val importedTokens = entries.flatMap { e ->
                                tokenizeSentence(e.russianPlain).mapIndexed { i, tok ->
                                    if (i == 0) tok.lowercase() else tok
                                }
                            }
                            val fallbackTokens = extractUnitCandidateTokens(CurriculumRepository.units)
                            val distractorCount = sentenceDistractorCount(tokens, level = null)
                            val distractors = pickSentenceDistractors(
                                expectedTokens = tokens,
                                preferredTokens = importedTokens,
                                fallbackTokens = fallbackTokens,
                                curatedLookalikes = RussianLookalikeLexicon.candidatesFor(tokens, allowedCyrillicLetters = null),
                                count = distractorCount,
                                random = random
                            )
                            val scrambled = shuffleSentenceTokens(tokens, distractors, random)
                            ChallengeQuestion.SentenceBuilder(
                                id = "imp_sb_${entry.id}",
                                trackedItemId = entry.id,
                                promptSpanishSentence = entry.translation,
                                expectedTokens = tokens,
                                distractorTokens = distractors,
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

    private fun createGrammarQuestion(
        id: String,
        gc: GrammarChallengeSpec,
        random: Random
    ): ChallengeQuestion.MultipleChoice =
        ChallengeQuestion.MultipleChoice(
            id = id,
            type = ChallengeType.GRAMMAR_DUEL,
            trackedItemId = null,
            promptEs = gc.promptEs,
            highlightRu = gc.russianTemplate.ifBlank { null },
            highlightIpa = null,
            hideWrittenRussianUntilAnswered = false,
            options = (listOf(gc.correctAnswer) + gc.distractors).shuffled(random),
            correctOption = gc.correctAnswer,
            audioTextRu = gc.audioPhraseRu,
            showAudioBeforeAnswer = gc.showAudioBeforeAnswer,
            explanationEs = gc.explanationEs,
            sourceIds = gc.sourceIds
        )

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
        preferredUnits: List<LearningUnit>,
        seenUnits: List<LearningUnit>,
        level: CefrLevel? = null,
        random: Random
    ): ChallengeQuestion.SentenceBuilder {
        val tokens = tokenizeSentence(item.exampleRuPlain)
        val seenTokens = extractUnitCandidateTokens(seenUnits)
        val preferredTokens = extractUnitCandidateTokens(preferredUnits)
        // En las unidades iniciales del alfabeto (antes de completar las 33 letras en la U3),
        // limitamos los parónimos a letras cirílicas ya introducidas.
        val maxSeenOrder = seenUnits.maxOfOrNull { it.order } ?: Int.MAX_VALUE
        val allowedLetters = if (maxSeenOrder < 3) {
            extractSeenCyrillicLetters(seenTokens + tokens)
        } else {
            null
        }
        val curatedLookalikes = RussianLookalikeLexicon.candidatesFor(
            expectedTokens = tokens,
            allowedCyrillicLetters = allowedLetters
        )
        val distractorCount = sentenceDistractorCount(tokens, level)
        val distractors = pickSentenceDistractors(
            expectedTokens = tokens,
            preferredTokens = preferredTokens,
            fallbackTokens = seenTokens,
            curatedLookalikes = curatedLookalikes,
            count = distractorCount,
            random = random
        )
        val scrambled = shuffleSentenceTokens(tokens, distractors, random)
        return ChallengeQuestion.SentenceBuilder(
            id = "sb_${item.id}",
            trackedItemId = item.id,
            promptSpanishSentence = item.exampleEs,
            expectedTokens = tokens,
            distractorTokens = distractors,
            scrambledTokens = scrambled,
            fullRussianStressed = item.exampleRuStressed,
            audioTextRu = item.exampleRuPlain,
            explanationEs = item.grammarNote,
            sourceIds = item.sourceIds
        )
    }

    /**
     * Determina cuántas palabras distractoras añadir según la dificultad de la frase
     * (longitud, complejidad media de las palabras y nivel CEFR cuando aplica):
     * - Fácil (2 palabras cortas / A0): 1 palabra distractora
     * - Media (3-4 palabras o 2 palabras largas A1+): 2 palabras distractoras
     * - Difícil (5-6 palabras o 4 palabras en A1+/A2): 3 palabras distractoras
     */
    internal fun sentenceDistractorCount(
        expectedTokens: List<String>,
        level: CefrLevel? = null
    ): Int {
        val wordCount = expectedTokens.size
        val avgWordLen = expectedTokens
            .map { normalizeTokenKey(it).length }
            .average()
            .takeIf { !it.isNaN() } ?: 0.0
        val levelWeight = when (level) {
            CefrLevel.A0 -> 0
            CefrLevel.A1 -> 1
            CefrLevel.A1_PLUS -> 2
            CefrLevel.A2 -> 2
            null -> if (avgWordLen >= 5.5) 1 else 0
        }
        return when {
            wordCount >= 5 || (wordCount == 4 && levelWeight >= 2) -> 3
            wordCount >= 3 || (wordCount == 2 && levelWeight >= 1 && avgWordLen >= 5.0) -> 2
            else -> 1
        }
    }

    internal fun extractSeenCyrillicLetters(tokens: List<String>): Set<Char> =
        tokens.asSequence()
            .flatMap { normalizeTokenKey(it).asSequence() }
            .filter { it in 'а'..'я' }
            .toSet()

    internal fun extractUnitCandidateTokens(units: List<LearningUnit>): List<String> {
        val vocabTokens = extractCandidateTokens(units.flatMap { it.vocabItems })
        val properNounKeys = vocabTokens
            .filter { it.firstOrNull()?.isUpperCase() == true }
            .map { normalizeTokenKey(it) }
            .toMutableSet()

        val grammarTokens = mutableListOf<String>()
        units.forEach { unit ->
            unit.grammarChallenges.forEach { gc ->
                val phraseTokens = tokenizeSentence(gc.audioPhraseRu)
                phraseTokens.drop(1).forEach { tok ->
                    if (tok.firstOrNull()?.isUpperCase() == true) {
                        properNounKeys += normalizeTokenKey(tok)
                    }
                }
                phraseTokens.forEachIndexed { idx, tok ->
                    val key = normalizeTokenKey(tok)
                    if (isPureCyrillicWord(key)) {
                        grammarTokens += if (idx == 0 && key !in properNounKeys) tok.lowercase() else tok
                    }
                }
                val answerTokens = tokenizeSentence(gc.correctAnswer)
                if (answerTokens.size == 1) {
                    val tok = answerTokens.first()
                    val key = normalizeTokenKey(tok)
                    if (isPureCyrillicWord(key)) {
                        grammarTokens += if (key in properNounKeys) tok else tok.lowercase()
                    }
                }
            }
        }
        return vocabTokens + grammarTokens
    }

    private fun isPureCyrillicWord(normalizedKey: String): Boolean =
        normalizedKey.isNotBlank() &&
            normalizedKey.any { it in 'а'..'я' } &&
            normalizedKey.all { it in 'а'..'я' || it == '-' }

    private fun shuffleSentenceTokens(
        expectedTokens: List<String>,
        distractorTokens: List<String>,
        random: Random
    ): List<String> {
        val combined = expectedTokens + distractorTokens
        if (combined.size <= 1) return combined
        var attempt = combined.shuffled(random)
        if (attempt.take(expectedTokens.size) == expectedTokens) {
            attempt = attempt.reversed()
        }
        return attempt
    }

    internal fun extractCandidateTokens(vocabItems: List<VocabItem>): List<String> {
        // Detectamos nombres propios (palabras que aparecen con mayúscula en vocabulario base o en mitad de una frase)
        val properNounKeys = mutableSetOf<String>()
        vocabItems.forEach { item ->
            tokenizeSentence(item.russianPlain.replace("/", " ")).forEach { token ->
                if (token.firstOrNull()?.isUpperCase() == true) {
                    properNounKeys += normalizeTokenKey(token)
                }
            }
            tokenizeSentence(item.exampleRuPlain).drop(1).forEach { token ->
                if (token.firstOrNull()?.isUpperCase() == true) {
                    properNounKeys += normalizeTokenKey(token)
                }
            }
        }

        val tokens = mutableListOf<String>()
        vocabItems.forEach { item ->
            tokenizeSentence(item.russianPlain.replace("/", " ")).forEach { token ->
                val key = normalizeTokenKey(token)
                if (isPureCyrillicWord(key)) {
                    tokens += if (key in properNounKeys) token else token.lowercase()
                }
            }
            tokenizeSentence(item.exampleRuPlain).forEachIndexed { idx, token ->
                val key = normalizeTokenKey(token)
                if (isPureCyrillicWord(key)) {
                    val normalizedCase = if (idx == 0 && key !in properNounKeys) {
                        token.lowercase()
                    } else {
                        token
                    }
                    tokens += normalizedCase
                }
            }
        }
        return tokens
    }

    internal fun pickSentenceDistractors(
        expectedTokens: List<String>,
        preferredTokens: List<String>,
        fallbackTokens: List<String>,
        curatedLookalikes: List<String> = emptyList(),
        count: Int = 2,
        random: Random = Random.Default
    ): List<String> {
        if (count <= 0) return emptyList()
        val expectedKeys = expectedTokens.map { normalizeTokenKey(it) }.toSet()
        val preferredKeys = preferredTokens.map { normalizeTokenKey(it) }.toSet()
        val curatedKeys = curatedLookalikes.map { normalizeTokenKey(it) }.toSet()

        // Conservamos un único representante por clave normalizada (priorizando parónimos y vocabulario de la unidad)
        val candidateByKey = LinkedHashMap<String, String>()
        (curatedLookalikes + preferredTokens + fallbackTokens).forEach { raw ->
            val cleaned = raw.trim()
            val key = normalizeTokenKey(cleaned)
            if (isPureCyrillicWord(key) &&
                key !in expectedKeys &&
                !candidateByKey.containsKey(key)
            ) {
                candidateByKey[key] = cleaned
            }
        }
        if (candidateByKey.isEmpty()) return emptyList()

        data class ScoredCandidate(
            val display: String,
            val bestTargetIdx: Int,
            val score: Double
        )

        val scored = candidateByKey.entries.map { (key, display) ->
            var bestIdx = 0
            var bestSim = -1.0
            expectedTokens.forEachIndexed { idx, target ->
                val sim = russianPhoneticSimilarity(display, target)
                if (sim > bestSim) {
                    bestSim = sim
                    bestIdx = idx
                }
            }
            val curatedBonus = if (key in curatedKeys) 0.16 else 0.0
            val preferredBonus = if (key in preferredKeys) 0.10 else 0.0
            ScoredCandidate(
                display = display,
                bestTargetIdx = bestIdx,
                score = bestSim + curatedBonus + preferredBonus
            )
        }.sortedByDescending { it.score }

        // Elegimos distractores muy parecidos procurando cubrir palabras distintas de la frase
        val picked = mutableListOf<String>()
        val coveredTargetIndices = mutableSetOf<Int>()
        val remaining = scored.toMutableList()

        while (picked.size < count && remaining.isNotEmpty()) {
            val uncovered = remaining.filter { it.bestTargetIdx !in coveredTargetIndices }
            val pool = if (uncovered.isNotEmpty() && uncovered.first().score >= remaining.first().score - 0.20) {
                uncovered
            } else {
                remaining
            }
            val windowSize = minOf(pool.size, if (picked.isEmpty()) 3 else 4)
            val chosen = pool[random.nextInt(windowSize)]
            picked += chosen.display
            coveredTargetIndices += chosen.bestTargetIdx
            remaining.remove(chosen)
        }
        return picked
    }

    internal fun normalizeTokenKey(token: String): String =
        CyrillicTextEvaluator.stripStressMarks(token)
            .lowercase()
            .replace('ё', 'е')
            .trim()

    /**
     * Calcula la similitud combinada fonética y ortográfica/visual entre dos palabras rusas en [0.0, 1.0].
     * Combina:
     * - Similitud fonética: ákaniye (о/а), ensordecimiento (г/к, д/т, б/п, в/ф, ж/ш, з/с, ц/с), signos mudos.
     * - Similitud ortográfica y visual: Damerau-Levenshtein (detecta transposiciones como кот/кто),
     *   letras visualmente próximas (ш/щ, и/й, б/в, з/э, д/л) y coincidencias de inicio/terminación.
     */
    internal fun russianPhoneticSimilarity(wordA: String, wordB: String): Double {
        val rawA = normalizeTokenKey(wordA)
        val rawB = normalizeTokenKey(wordB)
        if (rawA.isBlank() || rawB.isBlank()) return 0.0
        if (rawA == rawB) return 1.0

        val phonA = phoneticSkeleton(rawA)
        val phonB = phoneticSkeleton(rawB)
        val visA = visualSkeleton(rawA)
        val visB = visualSkeleton(rawB)

        val phonSim = normalizedDamerauSimilarity(phonA, phonB)
        val rawSim = normalizedDamerauSimilarity(rawA, rawB)
        val visSim = normalizedDamerauSimilarity(visA, visB)
        val orthoSim = maxOf(rawSim, visSim * 0.95)

        val sameStartBonus = if (rawA.firstOrNull() == rawB.firstOrNull()) {
            0.12
        } else if (phonA.firstOrNull() != null && phonA.firstOrNull() == phonB.firstOrNull()) {
            0.09
        } else {
            0.0
        }
        val sameEndBonus = when {
            rawA.length >= 2 && rawB.length >= 2 && rawA.takeLast(2) == rawB.takeLast(2) -> 0.12
            phonA.lastOrNull() != null && phonA.lastOrNull() == phonB.lastOrNull() -> 0.06
            else -> 0.0
        }
        val core = maxOf(phonSim, orthoSim) * 0.55 + ((phonSim + orthoSim) / 2.0) * 0.30
        return (core + sameStartBonus + sameEndBonus).coerceIn(0.0, 1.0)
    }

    private fun phoneticSkeleton(normalizedLower: String): String {
        val sb = StringBuilder(normalizedLower.length)
        for (ch in normalizedLower) {
            when (ch) {
                'о' -> sb.append('а')
                'э', 'я' -> sb.append('е')
                'ы', 'й' -> sb.append('и')
                'ю' -> sb.append('у')
                'б' -> sb.append('п')
                'в' -> sb.append('ф')
                'г' -> sb.append('к')
                'д' -> sb.append('т')
                'ж', 'щ', 'ч' -> sb.append('ш')
                'з', 'ц' -> sb.append('с')
                'ь', 'ъ' -> Unit
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun visualSkeleton(normalizedLower: String): String {
        val sb = StringBuilder(normalizedLower.length)
        for (ch in normalizedLower) {
            when (ch) {
                'щ', 'ц' -> sb.append('ш')
                'й' -> sb.append('и')
                'ъ' -> sb.append('ь')
                'э' -> sb.append('з')
                'б' -> sb.append('в')
                'д' -> sb.append('л')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Similitud normalizada basada en distancia de Damerau-Levenshtein (Optimal String Alignment),
     * que trata las transposiciones adyacentes (p. ej. кот ↔ кто) como coste 1.
     */
    private fun normalizedDamerauSimilarity(a: String, b: String): Double {
        val maxLen = maxOf(a.length, b.length)
        if (maxLen == 0) return 1.0
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var best = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    best = minOf(best, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = best
            }
        }
        return 1.0 - (dp[a.length][b.length].toDouble() / maxLen.toDouble())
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
