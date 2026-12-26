package com.bechma.aprendiendoruso.data.curriculum

import com.bechma.aprendiendoruso.data.model.LinguisticReference
import com.bechma.aprendiendoruso.data.model.ReferenceCategory

/**
 * Registro centralizado de fuentes lingüísticas gratuitas, abiertas y verificadas.
 * Cada letra, palabra, regla gramatical y ejercicio de la app referencia uno o más IDs de aquí.
 */
object ReferenceRegistry {

    const val PUSHKIN_TORFL = "pushkin_torfl"
    const val GRAMOTA_RU = "gramota_ru"
    const val OPEN_RUSSIAN = "open_russian"
    const val WIKTIONARY_PRON = "wiktionary_pron"
    const val WIKTIONARY_ES = "wiktionary_es"
    const val WIKIBOOKS_ES = "wikibooks_es"
    const val WIKIPEDIA_ALPHABET = "wikipedia_alphabet"
    const val WIKIPEDIA_PHONOLOGY = "wikipedia_phonology"
    const val WIKIPEDIA_GRAMMAR = "wikipedia_grammar"
    const val TATOEBA = "tatoeba"
    const val RUSO_GRATIS = "ruso_gratis"
    const val LOECSEN = "loecsen"
    const val FORVO_RU = "forvo_ru"
    const val RUSSIAN_FOR_FREE = "russian_for_free"

    val allReferences: List<LinguisticReference> = listOf(
        LinguisticReference(
            id = PUSHKIN_TORFL,
            title = "Instituto Estatal de la Lengua Rusa A. S. Pushkin (Estándar TORFL / ТРКИ A1–C2)",
            organization = "Pushkin State Russian Language Institute",
            url = "https://pushkininstitute.ru/",
            language = "Ruso / Multilingüe",
            licenseOrAccess = "Portal educativo estatal gratuito",
            category = ReferenceCategory.OFFICIAL_STANDARD,
            coverageSummary = "Marco curricular oficial de ruso como lengua extranjera (ТЭУ/A1 ~780 unidades léxicas, ТБУ/A2, fonética, 6 casos gramaticales y destrezas comunicativas).",
            recommendedForSpanishSpeakers = "Referencia principal para estructurar el temario desde cero siguiendo el estándar internacional oficial."
        ),
        LinguisticReference(
            id = GRAMOTA_RU,
            title = "Gramota.ru — Portal Normativo de Ortografía y Gramática Rusa",
            organization = "Portal de referencia avalado por el Instituto de la Lengua Rusa V. V. Vinográdov (RAN)",
            url = "https://gramota.ru/",
            language = "Ruso",
            licenseOrAccess = "Acceso público gratuito",
            category = ReferenceCategory.OFFICIAL_STANDARD,
            coverageSummary = "Diccionario ortográfico, reglas de acento tónico (ударение), puntuación y consultas normativas oficiales del ruso moderno.",
            recommendedForSpanishSpeakers = "Fuente definitiva para comprobar acentos tónicos, excepciones ortográficas (regla de las 7 y 8 letras) y formas correctas."
        ),
        LinguisticReference(
            id = OPEN_RUSSIAN,
            title = "OpenRussian — Diccionario Morfológico Abierto",
            organization = "OpenRussian.org",
            url = "https://openrussian.org/",
            language = "Ruso / Inglés / Alemán (datos abiertos)",
            licenseOrAccess = "Gratuito · Base de datos abierta CC BY-SA",
            category = ReferenceCategory.DICTIONARY_CORPUS,
            coverageSummary = "Cerca de 100.000 lemas rusos con acentos tónicos, listas de frecuencia, tablas completas de declinación y conjugación, pares aspectuales y audio.",
            recommendedForSpanishSpeakers = "Ideal para consultar declinaciones, conjugaciones y pares de aspecto verbal (imperfectivo/perfectivo) verificados."
        ),
        LinguisticReference(
            id = WIKTIONARY_PRON,
            title = "Wiktionary — Appendix: Russian Pronunciation & Declension/Conjugation",
            organization = "Fundación Wikimedia",
            url = "https://en.wiktionary.org/wiki/Appendix:Russian_pronunciation",
            language = "Inglés / Ruso (IPA estándar)",
            licenseOrAccess = "Licencia libre CC BY-SA 4.0",
            category = ReferenceCategory.PHONETICS_AUDIO,
            coverageSummary = "Transcripción fonética AFI (IPA) detallada: palatalización, reducción vocálica (ákaniye, íkaniye), ensordecimiento final y asimilación consonántica.",
            recommendedForSpanishSpeakers = "Base rigurosa para las transcripciones AFI (IPA) y la pronunciación exacta de cada letra y palabra."
        ),
        LinguisticReference(
            id = WIKTIONARY_ES,
            title = "Wikcionario en Español — Entradas de Ruso",
            organization = "Fundación Wikimedia",
            url = "https://es.wiktionary.org/wiki/Wikcionario:Portada",
            language = "Español / Ruso",
            licenseOrAccess = "Licencia libre CC BY-SA 4.0",
            category = ReferenceCategory.DICTIONARY_CORPUS,
            coverageSummary = "Definiciones en español, género gramatical, etimologías y flexión de sustantivos, adjetivos y verbos rusos.",
            recommendedForSpanishSpeakers = "Excelente para validar traducciones precisas entre ruso y español con contexto gramatical."
        ),
        LinguisticReference(
            id = WIKIBOOKS_ES,
            title = "Wikilibros — Curso de Ruso en Español",
            organization = "Fundación Wikimedia",
            url = "https://es.wikibooks.org/wiki/Ruso",
            language = "Español",
            licenseOrAccess = "Licencia libre CC BY-SA 4.0",
            category = ReferenceCategory.OPEN_GRAMMAR,
            coverageSummary = "Manual abierto en español: alfabeto cirílico, pronunciación, pronombres, casos gramaticales, verbos y vocabulario temático.",
            recommendedForSpanishSpeakers = "Manual gratuito escrito directamente para hispanohablantes sin pasar por el inglés."
        ),
        LinguisticReference(
            id = WIKIPEDIA_ALPHABET,
            title = "Wikipedia — Alfabeto Ruso",
            organization = "Fundación Wikimedia",
            url = "https://es.wikipedia.org/wiki/Alfabeto_ruso",
            language = "Español",
            licenseOrAccess = "Licencia libre CC BY-SA 4.0",
            category = ReferenceCategory.OPEN_GRAMMAR,
            coverageSummary = "Inventario oficial de las 33 letras del alfabeto cirílico ruso, nombres tradicionales, valores fonéticos AFI y clasificación en vocales, consonantes y signos.",
            recommendedForSpanishSpeakers = "Referencia clara y verificable del orden alfabético y equivalencias fonéticas."
        ),
        LinguisticReference(
            id = WIKIPEDIA_PHONOLOGY,
            title = "Wikipedia — Fonología del Ruso",
            organization = "Fundación Wikimedia",
            url = "https://es.wikipedia.org/wiki/Fonolog%C3%ADa_del_ruso",
            language = "Español",
            licenseOrAccess = "Licencia libre CC BY-SA 4.0",
            category = ReferenceCategory.PHONETICS_AUDIO,
            coverageSummary = "Descripción académica del sistema vocálico y consonántico del ruso, oposición duro/blando (palatalización), ákaniye y ensordecimiento de obstruyentes.",
            recommendedForSpanishSpeakers = "Explica en español por qué la 'о' átona suena como 'а' y cómo producir la vocal 'ы'."
        ),
        LinguisticReference(
            id = WIKIPEDIA_GRAMMAR,
            title = "Wikipedia — Gramática del Ruso",
            organization = "Fundación Wikimedia",
            url = "https://es.wikipedia.org/wiki/Gram%C3%A1tica_del_ruso",
            language = "Español",
            licenseOrAccess = "Licencia libre CC BY-SA 4.0",
            category = ReferenceCategory.OPEN_GRAMMAR,
            coverageSummary = "Síntesis completa de los 6 casos gramaticales, géneros, conjugaciones I y II, tiempos verbales y sistema de aspecto perfectivo/imperfectivo.",
            recommendedForSpanishSpeakers = "Guía de consulta rápida en español para entender la morfología rusa."
        ),
        LinguisticReference(
            id = TATOEBA,
            title = "Tatoeba — Corpus Colaborativo de Oraciones Ruso-Español",
            organization = "Asociación Tatoeba",
            url = "https://tatoeba.org/es/",
            language = "Español / Ruso",
            licenseOrAccess = "Gratuito · Corpus abierto CC BY 2.0 FR",
            category = ReferenceCategory.DICTIONARY_CORPUS,
            coverageSummary = "Miles de oraciones naturales paralelas ruso-español revisadas por la comunidad, muchas con grabaciones de hablantes nativos.",
            recommendedForSpanishSpeakers = "Permite ver vocabulario y casos en frases auténticas de uso cotidiano."
        ),
        LinguisticReference(
            id = RUSO_GRATIS,
            title = "RusoGratis.com — Curso Estructurado en Español",
            organization = "RusoGratis.com",
            url = "https://www.rusogratis.com/",
            language = "Español",
            licenseOrAccess = "Acceso web gratuito",
            category = ReferenceCategory.FREE_COURSE,
            coverageSummary = "Tres bloques progresivos en español: cómo leer (alfabeto cirílico), ruso básico (presente, pasado, futuro) y los casos rusos con diálogos y audio.",
            recommendedForSpanishSpeakers = "Uno de los mejores cursos gratuitos en español orientados específicamente a principiantes absolutos."
        ),
        LinguisticReference(
            id = LOECSEN,
            title = "Loecsen — Curso Gratuito de Ruso A1 con Audio Nativo",
            organization = "Loecsen",
            url = "https://www.loecsen.com/es/curso-ruso",
            language = "Español",
            licenseOrAccess = "Acceso web gratuito",
            category = ReferenceCategory.FREE_COURSE,
            coverageSummary = "Módulo interactivo de alfabeto cirílico y frases esenciales de supervivencia A1 con pronunciación nativa y reconocimiento visual.",
            recommendedForSpanishSpeakers = "Muy útil como refuerzo auditivo de saludos, cortesía y frases cotidianas desde el primer día."
        ),
        LinguisticReference(
            id = FORVO_RU,
            title = "Forvo — Diccionario de Pronunciación Rusa por Nativos",
            organization = "Forvo Media",
            url = "https://forvo.com/languages/ru/",
            language = "Ruso (interfaz en español)",
            licenseOrAccess = "Consulta web gratuita",
            category = ReferenceCategory.PHONETICS_AUDIO,
            coverageSummary = "Grabaciones reales de hablantes nativos rusos para cientos de miles de palabras y frases, mostrando entonación y acento natural.",
            recommendedForSpanishSpeakers = "Complemento imprescindible para afinar el oído con voces reales de distintas regiones de Rusia."
        ),
        LinguisticReference(
            id = RUSSIAN_FOR_FREE,
            title = "RussianForFree — Gramática, Diálogos y Ejercicios",
            organization = "RussianForFree.com",
            url = "https://www.russianforfree.com/",
            language = "Inglés / Ruso",
            licenseOrAccess = "Acceso web gratuito",
            category = ReferenceCategory.FREE_COURSE,
            coverageSummary = "Tablas visuales de casos, declinaciones, diálogos con audio lento/normal y ejercicios temáticos desde nivel inicial.",
            recommendedForSpanishSpeakers = "Excelente complemento visual para tablas de casos y práctica adicional de lectura."
        )
    )

    private val byId: Map<String, LinguisticReference> = allReferences.associateBy { it.id }

    fun getById(id: String): LinguisticReference? = byId[id]

    fun getByIds(ids: List<String>): List<LinguisticReference> = ids.mapNotNull { byId[it] }
}
