package com.bechma.aprendiendoruso.data.model

import kotlinx.serialization.Serializable

/**
 * Categoría de una fuente bibliográfica o recurso abierto gratuito.
 */
enum class ReferenceCategory(val labelEs: String) {
    OFFICIAL_STANDARD("Estándar Oficial / Academia"),
    DICTIONARY_CORPUS("Diccionario y Corpus Abierto"),
    FREE_COURSE("Curso Gratuito en Línea"),
    PHONETICS_AUDIO("Fonética y Audio Nativo"),
    OPEN_GRAMMAR("Manual y Gramática Libre")
}

/**
 * Recurso verificado y gratuito que respalda los datos lingüísticos de la aplicación.
 */
data class LinguisticReference(
    val id: String,
    val title: String,
    val organization: String,
    val url: String,
    val language: String,
    val licenseOrAccess: String,
    val category: ReferenceCategory,
    val coverageSummary: String,
    val recommendedForSpanishSpeakers: String
)

enum class CyrillicGroup(val labelEs: String, val descriptionEs: String) {
    TRUE_FRIENDS(
        "Letras amigas",
        "Se parecen al alfabeto latino y suenan casi igual que en español."
    ),
    FALSE_FRIENDS(
        "Falsos amigos",
        "Parecen letras del español, pero representan sonidos completamente distintos."
    ),
    NEW_CONSONANTS(
        "Nuevas consonantes",
        "Formas cirílicas propias con sonidos familiares o fáciles de aprender."
    ),
    SIBILANTS_PALATALS(
        "Sibilantes, vocales y signos",
        "Sonidos distintivos del ruso, vocales iotizadas y signos duro/blando."
    )
}

/**
 * Representación completa de cada una de las 33 letras del alfabeto ruso moderno.
 */
data class CyrillicLetter(
    val order: Int,
    val upper: String,
    val lower: String,
    val nameRu: String,
    val ipa: String,
    val spanishApproximation: String,
    val isVowel: Boolean,
    val isSign: Boolean = false,
    val group: CyrillicGroup,
    val exampleWordStressed: String,
    val exampleWordPlain: String,
    val exampleIpa: String,
    val exampleSpanish: String,
    val exampleSentenceRuStressed: String,
    val exampleSentenceRuPlain: String,
    val exampleSentenceEs: String,
    val spanishSpeakerTip: String,
    val sourceIds: List<String>
)

enum class CefrLevel(val code: String, val labelEs: String) {
    A0("A0", "Pre-A1 · Alfabeto y Fonética"),
    A1("A1", "A1 · Elemental (ТЭУ)"),
    A1_PLUS("A1+", "A1+ · Transición a Básico"),
    A2("A2", "A2 · Básico (ТБУ)")
}

enum class PartOfSpeech(val labelEs: String) {
    LETTER("Letra"),
    NOUN_M("Sustantivo (m.)"),
    NOUN_F("Sustantivo (f.)"),
    NOUN_N("Sustantivo (n.)"),
    VERB("Verbo"),
    ADJECTIVE("Adjetivo"),
    PRONOUN("Pronombre"),
    PHRASE("Expresión / Frase"),
    NUMBER("Numeral"),
    PARTICLE("Partícula / Preposición")
}

/**
 * Elemento léxico o frase estudiable con acento tónico, IPA, explicación y referencias trazables.
 */
data class VocabItem(
    val id: String,
    val unitId: String,
    val russianStressed: String,
    val russianPlain: String,
    val transliterationEs: String,
    val ipa: String,
    val spanish: String,
    val partOfSpeech: PartOfSpeech,
    val exampleRuStressed: String,
    val exampleRuPlain: String,
    val exampleEs: String,
    val grammarNote: String,
    val sourceIds: List<String>
)

/**
 * Fila de tabla gramatical (conjugación, declinación o comparación).
 */
data class GrammarTableRow(
    val label: String,
    val russian: String,
    val explanation: String
)

/**
 * Concepto gramatical o fonológico explicado específicamente para hispanohablantes.
 */
data class GrammarConcept(
    val id: String,
    val title: String,
    val summaryEs: String,
    val spanishContrastTip: String,
    val tableHeaders: List<String>,
    val tableRows: List<GrammarTableRow>,
    val sourceIds: List<String>
)

enum class ChallengeType(val labelEs: String, val skillEs: String) {
    LISTENING_CHOICE("Escucha y elige", "Comprensión auditiva"),
    TRANSLATION_CHOICE("Traducción rápida", "Vocabulario y lectura"),
    CYRILLIC_WRITING("Escritura cirílica", "Escritura y ortografía"),
    SENTENCE_BUILDER("Constructor de frases", "Sintaxis y casos"),
    GRAMMAR_DUEL("Duelo gramatical", "Gramática aplicada"),
    SPEAKING_PRACTICE("Habla en voz alta", "Pronunciación y habla"),
    MEMORY_MATCH("Memoria cirílica", "Lectura veloz")
}

/**
 * Reto estructurado de gramática o frase definido manualmente con retroalimentación rigurosa.
 */
data class GrammarChallengeSpec(
    val id: String,
    val unitId: String,
    val promptEs: String,
    val russianTemplate: String = "",
    val correctAnswer: String,
    val acceptedAnswers: List<String> = emptyList(),
    val distractors: List<String>,
    val explanationEs: String,
    val audioPhraseRu: String = "",
    val showAudioBeforeAnswer: Boolean = false,
    val sourceIds: List<String>
)

/**
 * Unidad progresiva del currículo de ruso desde cero.
 */
data class LearningUnit(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val level: CefrLevel,
    val estimatedMinutes: Int,
    val learningGoals: List<String>,
    val grammarConcepts: List<GrammarConcept>,
    val vocabItems: List<VocabItem>,
    val grammarChallenges: List<GrammarChallengeSpec>,
    val sourceIds: List<String>
)

/**
 * Estado SRS (Repetición Espaciada estilo Leitner) para cada palabra o regla.
 */
@Serializable
data class SrsItemState(
    val itemId: String,
    val box: Int = 0, // 0..5
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val nextReviewEpochDay: Long = 0L,
    val lastReviewedEpochDay: Long = 0L
)

/**
 * Entrada importada directamente desde fuentes abiertas (Tatoeba CC BY 2.0 FR u OpenRussian CC BY-SA).
 */
@Serializable
data class ImportedOpenEntry(
    val id: String,
    val provider: String, // "Tatoeba" | "OpenRussian"
    val russianStressed: String,
    val russianPlain: String,
    val translation: String,
    val metadataLabel: String,
    val license: String,
    val sourceUrl: String,
    val exampleSentenceRu: String? = null,
    val exampleSentenceTranslation: String? = null
)

@Serializable
enum class AppThemeMode(val labelEs: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

/**
 * Progreso persistente completo del estudiante.
 */
@Serializable
data class UserProgress(
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val lastStudyEpochDay: Long = 0L,
    val completedUnitIds: Set<String> = emptySet(),
    val completedGameSessions: Int = 0,
    val speakingChallengesCompleted: Int = 0,
    val writingChallengesCompleted: Int = 0,
    val dailyChallengesCompletedEpochDays: Set<Long> = emptySet(),
    val srsItems: Map<String, SrsItemState> = emptyMap(),
    val importedEntries: List<ImportedOpenEntry> = emptyList(),
    val slowAudioDefault: Boolean = false,
    val hideTranslationsByDefault: Boolean = true,
    val hideXpGain: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val selectedRussianVoiceName: String? = null,
    val preferCloudStt: Boolean = false
)

/**
 * Logro desbloqueable para motivar la constancia.
 */
data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressLabel: String
)

/**
 * Categoría temática de un término lingüístico del glosario interactivo.
 */
enum class GlossaryCategory(val labelEs: String) {
    PHONETICS("Fonética"),
    ORTHOGRAPHY("Ortografía"),
    CASES("Casos rusos"),
    VERBS("Verbos"),
    GRAMMAR("Gramática"),
    METHOD("Método de estudio")
}

/**
 * Ejemplo ruso escuchable dentro de la ficha emergente de un concepto lingüístico.
 */
data class GlossaryExample(
    val russianStressed: String,
    val russianPlain: String,
    val explanationEs: String
)

/**
 * Definición pedagógica de un concepto lingüístico o gramatical (ej. iotizadas, palatalización, ákaniye).
 */
data class GlossaryTerm(
    val id: String,
    val title: String,
    val category: GlossaryCategory,
    val shortDefinition: String,
    val detailedExplanation: String,
    val spanishAnalogy: String? = null,
    val examples: List<GlossaryExample> = emptyList(),
    val relatedTermIds: List<String> = emptyList(),
    val matchPatterns: List<String>
)
