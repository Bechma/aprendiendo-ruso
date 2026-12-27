package com.bechma.aprendiendoruso

import com.bechma.aprendiendoruso.audio.RussianAudioEngine
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.curriculum.LinguisticGlossary
import com.bechma.aprendiendoruso.data.curriculum.ReferenceRegistry
import com.bechma.aprendiendoruso.data.model.CefrLevel
import com.bechma.aprendiendoruso.data.model.ChallengeType
import com.bechma.aprendiendoruso.data.model.UserProgress
import com.bechma.aprendiendoruso.data.opendata.OpenDataClient
import com.bechma.aprendiendoruso.domain.CyrillicTextEvaluator
import com.bechma.aprendiendoruso.domain.GameChallengeEngine
import com.bechma.aprendiendoruso.domain.SrsEngine
import com.bechma.aprendiendoruso.util.RussianKeyboardDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CurriculumAndDomainTest {

    @Test
    fun alphabetHasExact33OrderedRussianLettersWithVerifiedSources() {
        val letters = CurriculumRepository.alphabet
        assertEquals(33, letters.size)
        assertEquals((1..33).toList(), letters.map { it.order })
        assertEquals("А", letters.first().upper)
        assertEquals("Я", letters.last().upper)

        letters.forEach { letter ->
            assertTrue("IPA vacío en ${letter.upper}", letter.ipa.isNotBlank())
            assertTrue("Ejemplo vacío en ${letter.upper}", letter.exampleWordPlain.isNotBlank())
            assertTrue(
                "Frase de ejemplo vacía o demasiado corta en ${letter.upper}",
                GameChallengeEngine.tokenizeSentence(letter.exampleSentenceRuPlain).size >= 2
            )
            assertTrue("Traducción de frase vacía en ${letter.upper}", letter.exampleSentenceEs.isNotBlank())
            assertTrue("Sin fuentes en ${letter.upper}", letter.sourceIds.isNotEmpty())
            letter.sourceIds.forEach { srcId ->
                assertNotNull("Fuente inexistente '$srcId' en ${letter.upper}", ReferenceRegistry.getById(srcId))
            }
        }
    }

    @Test
    fun everyCurriculumEntityHasValidVerifiableReferences() {
        assertTrue(CurriculumRepository.references.size >= 10)
        CurriculumRepository.references.forEach { ref ->
            assertTrue("URL inválida en ${ref.id}", ref.url.startsWith("https://"))
            assertTrue(ref.title.isNotBlank())
        }

        assertEquals(13, CurriculumRepository.units.size)
        assertEquals(3, CurriculumRepository.units.count { it.level == CefrLevel.A2 })
        CurriculumRepository.units.forEach { unit ->
            assertTrue("Unidad sin fuentes: ${unit.id}", unit.sourceIds.isNotEmpty())
            unit.sourceIds.forEach { assertNotNull(ReferenceRegistry.getById(it)) }

            assertTrue("Unidad sin gramática: ${unit.id}", unit.grammarConcepts.isNotEmpty())
            unit.grammarConcepts.forEach { concept ->
                assertTrue(concept.sourceIds.isNotEmpty())
                concept.sourceIds.forEach { assertNotNull(ReferenceRegistry.getById(it)) }
            }

            assertTrue("Unidad sin vocabulario: ${unit.id}", unit.vocabItems.isNotEmpty())
            unit.vocabItems.forEach { item ->
                assertTrue(item.sourceIds.isNotEmpty())
                item.sourceIds.forEach { assertNotNull(ReferenceRegistry.getById(it)) }
                assertTrue(
                    "Frase de ejemplo demasiado corta en ${item.id}: ${item.exampleRuPlain}",
                    GameChallengeEngine.tokenizeSentence(item.exampleRuPlain).size >= 2
                )
                assertTrue("Traducción de frase vacía en ${item.id}", item.exampleEs.isNotBlank())
            }

            assertTrue("Unidad sin retos gramaticales: ${unit.id}", unit.grammarChallenges.isNotEmpty())
            unit.grammarChallenges.forEach { gc ->
                assertTrue(gc.sourceIds.isNotEmpty())
                gc.sourceIds.forEach { assertNotNull(ReferenceRegistry.getById(it)) }
            }
        }
    }

    @Test
    fun cyrillicEvaluatorHandlesStressMarksPunctuationAndYoFallback() {
        assertEquals("мама", CyrillicTextEvaluator.stripStressMarks("ма́ма"))

        val exact = CyrillicTextEvaluator.evaluateWrittenAnswer("  Спаси́бо! ", "спасибо")
        assertTrue(exact.isMatch)
        assertEquals(100, exact.similarityPercent)
        assertFalse(exact.usedYoFallback)

        val yoFallback = CyrillicTextEvaluator.evaluateWrittenAnswer("живешь", "живёшь")
        assertTrue(yoFallback.isMatch)
        assertTrue(yoFallback.usedYoFallback)

        val wrong = CyrillicTextEvaluator.evaluateWrittenAnswer("кот", "собака")
        assertFalse(wrong.isMatch)
        assertTrue(wrong.similarityPercent < 50)
    }

    @Test
    fun spokenEvaluatorAcceptsClosePronunciation() {
        val good = CyrillicTextEvaluator.evaluateSpokenHypotheses(
            hypotheses = listOf("я живу в испании"),
            expectedPhrase = "Я живу в Испании."
        )
        assertTrue(good.isMatch)
        assertEquals(100, good.similarityPercent)

        val miss = CyrillicTextEvaluator.evaluateSpokenHypotheses(
            hypotheses = listOf("привет"),
            expectedPhrase = "До свидания"
        )
        assertFalse(miss.isMatch)
    }

    @Test
    fun srsEngineAdvancesDemotesAndCalculatesStreak() {
        val day100 = 100L
        val firstPass = SrsEngine.recordReview(null, "v1_mama", wasCorrect = true, todayEpochDay = day100)
        assertEquals(1, firstPass.box)
        assertEquals(101L, firstPass.nextReviewEpochDay)

        val secondPass = SrsEngine.recordReview(firstPass, "v1_mama", wasCorrect = true, todayEpochDay = 101L)
        assertEquals(2, secondPass.box)
        assertEquals(104L, secondPass.nextReviewEpochDay)

        val failAfter = SrsEngine.recordReview(secondPass, "v1_mama", wasCorrect = false, todayEpochDay = 104L)
        assertEquals(1, failAfter.box)

        assertEquals(1, SrsEngine.updatedStreak(0, 0L, todayEpochDay = 100L))
        assertEquals(2, SrsEngine.updatedStreak(1, 100L, todayEpochDay = 101L))
        assertEquals(1, SrsEngine.updatedStreak(5, 90L, todayEpochDay = 101L))
    }

    @Test
    fun challengeEngineBuildsSessionsAndMemoryDeckForEveryUnit() {
        val random = Random(42)
        CurriculumRepository.units.forEach { unit ->
            val session = GameChallengeEngine.buildUnitSession(unit, random)
            assertTrue("Sesión vacía para ${unit.id}", session.size >= 6)
        }

        val progress = UserProgress(completedUnitIds = setOf("u1_cyrillic_friends"))
        ChallengeType.entries.filter { it != ChallengeType.MEMORY_MATCH }.forEach { mode ->
            val arena = GameChallengeEngine.buildFocusedArenaSession(mode, progress, random)
            assertTrue("Arena vacía para $mode", arena.isNotEmpty())
        }

        val deck = GameChallengeEngine.buildMemoryDeck(progress, random = random)
        assertEquals(12, deck.size)
        assertEquals(6, deck.map { it.pairId }.toSet().size)
    }

    @Test
    fun openDataClientParsesTatoebaAndOpenRussianAndBuildsPlayableDeck() {
        assertEquals("до\u0301ма", OpenDataClient.convertOpenRussianStress("до'ма"))

        val sampleTatoeba = """
            {
              "results": [
                {
                  "id": 1418818,
                  "text": "Спасибо.",
                  "lang": "rus",
                  "license": "CC BY 2.0 FR",
                  "translations": [
                    [{"id": 999, "text": "Gracias.", "lang": "spa"}]
                  ]
                }
              ]
            }
        """.trimIndent()
        val tatoebaEntries = OpenDataClient.parseTatoebaResponse(sampleTatoeba)
        assertEquals(1, tatoebaEntries.size)
        assertEquals("Спасибо.", tatoebaEntries.first().russianPlain)
        assertEquals("Gracias.", tatoebaEntries.first().translation)
        assertEquals("https://tatoeba.org/es/sentences/show/1418818", tatoebaEntries.first().sourceUrl)

        val sampleOpenRussian = """
            {
              "result": {
                "words": [
                  {
                    "word": {
                      "id": 53,
                      "ru": "говори'ть",
                      "type": "verb",
                      "rank": 38,
                      "level": "A1",
                      "tls": [["to speak", "to talk"]],
                      "tls2": [
                        {
                          "translation": ["to speak"],
                          "examples": [
                            {
                              "native": "Он хорошо' говори'т по-ру'сски.",
                              "translated": "He speaks Russian well."
                            }
                          ]
                        }
                      ]
                    }
                  }
                ]
              }
            }
        """.trimIndent()
        val openRussianEntries = OpenDataClient.parseOpenRussianResponse(sampleOpenRussian)
        assertEquals(1, openRussianEntries.size)
        assertEquals("говори\u0301ть", openRussianEntries.first().russianStressed)
        assertEquals("говорить", openRussianEntries.first().russianPlain)
        assertTrue(openRussianEntries.first().metadataLabel.contains("verbo"))
        assertFalse(openRussianEntries.first().metadataLabel.contains("A1"))
        assertEquals("Он хорошо\u0301 говори\u0301т по-ру\u0301сски.", openRussianEntries.first().exampleSentenceRu)
        assertEquals("He speaks Russian well.", openRussianEntries.first().exampleSentenceTranslation)

        val session = GameChallengeEngine.buildImportedDeckSession(
            OpenDataClient.curatedStarterPack,
            Random(7)
        )
        assertEquals(6, session.size)
    }

    @Test
    fun russianKeyboardDetectorRecognizesRussianLocalesOnly() {
        assertTrue(RussianKeyboardDetector.hasRussianLocaleTags(listOf("es-ES", "ru-RU")))
        assertTrue(RussianKeyboardDetector.hasRussianLocaleTags(listOf("ru")))
        assertTrue(RussianKeyboardDetector.hasRussianLocaleTags(listOf("RU_ru")))
        assertFalse(RussianKeyboardDetector.hasRussianLocaleTags(listOf("es-ES", "en-US", "fr-FR")))
        assertFalse(RussianKeyboardDetector.hasRussianLocaleTags(emptyList()))
    }

    @Test
    fun audioEngineResolvesFinalSegmentAndPartialHypothesesAndRussianTags() {
        assertEquals(
            listOf("Привет как дела"),
            RussianAudioEngine.resolveBestHypotheses(
                finalResults = listOf("Привет как дела"),
                segmentResults = listOf("ignored"),
                partialResults = listOf("ignored")
            )
        )
        assertEquals(
            listOf("Привет Как дела"),
            RussianAudioEngine.resolveBestHypotheses(
                finalResults = emptyList(),
                segmentResults = emptyList(),
                partialResults = listOf("Привет Как дела")
            )
        )
        assertEquals(
            listOf("Мама там"),
            RussianAudioEngine.resolveBestHypotheses(
                finalResults = listOf("  "),
                segmentResults = listOf("Мама", "там"),
                partialResults = listOf("Мама")
            )
        )
        assertTrue(RussianAudioEngine.isRussianTag("ru-RU"))
        assertTrue(RussianAudioEngine.isRussianTag("ru_RU"))
        assertTrue(RussianAudioEngine.isRussianTag("ru"))
        assertFalse(RussianAudioEngine.isRussianTag("es-ES"))
    }

    @Test
    fun audioEngineUsesAssignedVoiceNamesWhenAvailable() {
        assertEquals(
            "Milena · Offline",
            RussianAudioEngine.formatVoiceDisplayLabel(
                rawName = "ru-ru-x-custom-local",
                features = setOf("name=Milena"),
                index = 0,
                isOffline = true
            )
        )
        assertEquals(
            "Irina · Offline",
            RussianAudioEngine.formatVoiceDisplayLabel(
                rawName = "ru_RU-irina-medium",
                features = emptySet(),
                index = 1,
                isOffline = true
            )
        )
        assertEquals(
            "Maxim · Online",
            RussianAudioEngine.formatVoiceDisplayLabel(
                rawName = "ru-RU-Maxim",
                features = emptySet(),
                index = 2,
                isOffline = false
            )
        )
        assertEquals(
            "Ruso del sistema · Offline",
            RussianAudioEngine.formatVoiceDisplayLabel(
                rawName = "ru-RU-language",
                features = emptySet(),
                index = 0,
                isOffline = true
            )
        )
        assertEquals(
            "Irina (Femenina · Offline)",
            RussianAudioEngine.formatVoiceDisplayLabel(
                rawName = "ru-ru-x-rue-local",
                features = emptySet(),
                index = 3,
                isOffline = true
            )
        )
        assertEquals(
            "Dmitri (Masculina · Online)",
            RussianAudioEngine.formatVoiceDisplayLabel(
                rawName = "ru-ru-x-rud-network",
                features = emptySet(),
                index = 2,
                isOffline = false
            )
        )
        assertEquals(
            "Voz rusa 1 · Offline",
            RussianAudioEngine.formatVoiceDisplayLabel(
                rawName = "ru-ru-x-xyz-local",
                features = emptySet(),
                index = 0,
                isOffline = true
            )
        )
    }

    @Test
    fun linguisticGlossaryMatchesKeyConceptsWithoutFalsePositives() {
        assertTrue(LinguisticGlossary.terms.size >= 30)
        val ids = LinguisticGlossary.terms.map { it.id }
        assertEquals("IDs duplicados en LinguisticGlossary", ids.size, ids.toSet().size)

        LinguisticGlossary.terms.forEach { term ->
            assertTrue(term.title.isNotBlank())
            assertTrue(term.shortDefinition.isNotBlank())
            assertTrue(term.detailedExplanation.isNotBlank())
            assertTrue("Sin patrones en ${term.id}", term.matchPatterns.isNotEmpty())
            term.relatedTermIds.forEach { relId ->
                assertNotNull("relatedTermId inexistente '$relId' en ${term.id}", LinguisticGlossary.getById(relId))
            }
        }

        // Prioriza coincidencia más larga ("vocales iotizadas" sobre "iotizadas")
        val unit3Goal = "Distinguir vocales duras de vocales iotizadas y versión blanda (palatalizada)."
        val matches = LinguisticGlossary.findMatches(unit3Goal)
        assertEquals(2, matches.size)
        assertEquals("iotized_vowels", matches[0].term.id)
        assertEquals("vocales iotizadas", unit3Goal.substring(matches[0].start, matches[0].end))
        assertEquals("palatalization", matches[1].term.id)
        assertEquals("palatalizada", unit3Goal.substring(matches[1].start, matches[1].end))

        // Insensible a mayúsculas/minúsculas con acentos Unicode y cirílico
        val unicodeSample = "Ákaniye, ÍKANIYE, entonación ascendente (ИК-3) y Caso Genitivo."
        val unicodeIds = LinguisticGlossary.findMatches(unicodeSample).map { it.term.id }
        assertEquals(listOf("akanye", "ikanye", "ik3_intonation", "genitive_case"), unicodeIds)

        // Protección por límites de palabra Unicode: no falsos positivos dentro de otras palabras
        assertTrue(LinguisticGlossary.findMatches("El origen dirige la palabra normal.").isEmpty())
    }
}
