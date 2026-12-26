package com.bechma.aprendiendoruso.domain

import kotlin.math.max
import kotlin.math.min

/**
 * Resultado de evaluar una respuesta escrita o hablada en ruso.
 */
data class RussianMatchResult(
    val isMatch: Boolean,
    val similarityPercent: Int,
    val normalizedInput: String,
    val normalizedExpected: String,
    val usedYoFallback: Boolean = false
)

/**
 * Utilidades lingüísticas puras para normalizar texto cirílico, quitar marcas de acento
 * tónico (combining acute U+0301), evaluar escritura/habla y mapear el teclado ЙЦУКЕН.
 */
object CyrillicTextEvaluator {

    private const val COMBINING_ACUTE = '\u0301'
    private val PUNCTUATION_REGEX = Regex("[.,!?;:—\\-\"'«»()¿¡]+")
    private val MULTISPACE_REGEX = Regex("\\s+")

    /**
     * Elimina tildes didácticas (ударение) conservando las letras cirílicas exactas.
     */
    fun stripStressMarks(text: String): String =
        text.replace(COMBINING_ACUTE.toString(), "")

    /**
     * Normaliza para comparación estricta (minúsculas, sin acentos didácticos ni signos de puntuación).
     */
    fun normalize(text: String, foldYoToYe: Boolean = false): String {
        val cleaned = stripStressMarks(text)
            .lowercase()
            .replace(PUNCTUATION_REGEX, " ")
            .replace(MULTISPACE_REGEX, " ")
            .trim()
        return if (foldYoToYe) cleaned.replace('ё', 'е') else cleaned
    }

    /**
     * Evalúa una respuesta escrita en cirílico frente a la respuesta esperada y variantes válidas.
     */
    fun evaluateWrittenAnswer(
        userInput: String,
        expected: String,
        acceptedAlternatives: List<String> = emptyList()
    ): RussianMatchResult {
        val candidates = (listOf(expected) + acceptedAlternatives).distinct()
        val normInputExact = normalize(userInput, foldYoToYe = false)
        val normInputFolded = normalize(userInput, foldYoToYe = true)

        var bestSimilarity = 0
        var bestExpectedNorm = normalize(expected, foldYoToYe = false)

        for (candidate in candidates) {
            val normCandExact = normalize(candidate, foldYoToYe = false)
            if (normInputExact == normCandExact && normCandExact.isNotEmpty()) {
                return RussianMatchResult(
                    isMatch = true,
                    similarityPercent = 100,
                    normalizedInput = normInputExact,
                    normalizedExpected = normCandExact,
                    usedYoFallback = false
                )
            }
            val normCandFolded = normalize(candidate, foldYoToYe = true)
            if (normInputFolded == normCandFolded && normCandFolded.isNotEmpty()) {
                return RussianMatchResult(
                    isMatch = true,
                    similarityPercent = 100,
                    normalizedInput = normInputExact,
                    normalizedExpected = normCandExact,
                    usedYoFallback = true
                )
            }
            val sim = similarityPercent(normInputFolded, normCandFolded)
            if (sim > bestSimilarity) {
                bestSimilarity = sim
                bestExpectedNorm = normCandExact
            }
        }

        return RussianMatchResult(
            isMatch = false,
            similarityPercent = bestSimilarity,
            normalizedInput = normInputExact,
            normalizedExpected = bestExpectedNorm,
            usedYoFallback = false
        )
    }

    /**
     * Evalúa reconocimiento de voz ruso (acepta >= 72% de similitud para tolerar acento de principiante).
     */
    fun evaluateSpokenHypotheses(
        hypotheses: List<String>,
        expectedPhrase: String
    ): RussianMatchResult {
        val expectedNorm = normalize(expectedPhrase, foldYoToYe = true)
        if (hypotheses.isEmpty()) {
            return RussianMatchResult(false, 0, "", expectedNorm)
        }

        var bestResult = RussianMatchResult(false, 0, "", expectedNorm)
        for (hypothesis in hypotheses) {
            val normHyp = normalize(hypothesis, foldYoToYe = true)
            val sim = similarityPercent(normHyp, expectedNorm)
            if (sim > bestResult.similarityPercent) {
                bestResult = RussianMatchResult(
                    isMatch = sim >= 72,
                    similarityPercent = sim,
                    normalizedInput = normHyp,
                    normalizedExpected = expectedNorm
                )
            }
        }
        return bestResult
    }

    /**
     * Similitud porcentual (0..100) basada en distancia de Levenshtein.
     */
    fun similarityPercent(a: String, b: String): Int {
        if (a.isEmpty() && b.isEmpty()) return 100
        if (a.isEmpty() || b.isEmpty()) return 0
        val dist = levenshteinDistance(a, b)
        val maxLen = max(a.length, b.length)
        return (((maxLen - dist).toDouble() / maxLen.toDouble()) * 100.0)
            .toInt()
            .coerceIn(0, 100)
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        var prev = IntArray(n + 1) { it }
        var curr = IntArray(n + 1)

        for (i in 1..m) {
            curr[0] = i
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[n]
    }

    /**
     * Teclado ruso estándar ЙЦУКЕН con pistas fonéticas orientadas a hispanohablantes.
     */
    data class CyrillicKey(val char: String, val hintEs: String)

    val keyboardRows: List<List<CyrillicKey>> = listOf(
        listOf(
            CyrillicKey("й", "i"),
            CyrillicKey("ц", "ts"),
            CyrillicKey("у", "u"),
            CyrillicKey("к", "k"),
            CyrillicKey("е", "ye"),
            CyrillicKey("н", "n"),
            CyrillicKey("г", "g"),
            CyrillicKey("ш", "sh"),
            CyrillicKey("щ", "sh'"),
            CyrillicKey("з", "z"),
            CyrillicKey("х", "j")
        ),
        listOf(
            CyrillicKey("ф", "f"),
            CyrillicKey("ы", "y"),
            CyrillicKey("в", "v"),
            CyrillicKey("а", "a"),
            CyrillicKey("п", "p"),
            CyrillicKey("р", "r"),
            CyrillicKey("о", "o"),
            CyrillicKey("л", "l"),
            CyrillicKey("д", "d"),
            CyrillicKey("ж", "zh"),
            CyrillicKey("э", "e")
        ),
        listOf(
            CyrillicKey("я", "ya"),
            CyrillicKey("ч", "ch"),
            CyrillicKey("с", "s"),
            CyrillicKey("м", "m"),
            CyrillicKey("и", "i"),
            CyrillicKey("т", "t"),
            CyrillicKey("ь", "´"),
            CyrillicKey("б", "b"),
            CyrillicKey("ю", "yu"),
            CyrillicKey("ё", "yo"),
            CyrillicKey("ъ", "·")
        )
    )
}
