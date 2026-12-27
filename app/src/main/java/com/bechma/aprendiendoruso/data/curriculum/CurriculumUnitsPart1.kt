package com.bechma.aprendiendoruso.data.curriculum

import com.bechma.aprendiendoruso.data.model.CefrLevel
import com.bechma.aprendiendoruso.data.model.GrammarChallengeSpec
import com.bechma.aprendiendoruso.data.model.GrammarConcept
import com.bechma.aprendiendoruso.data.model.GrammarTableRow
import com.bechma.aprendiendoruso.data.model.LearningUnit
import com.bechma.aprendiendoruso.data.model.PartOfSpeech
import com.bechma.aprendiendoruso.data.model.VocabItem

/**
 * Unidades 1 a 5: desde cero absoluto (alfabeto cirílico, fonética) hasta
 * saludos, género gramatical, posesivos y plural básico (TORFL A0 -> A1).
 */
object CurriculumUnitsPart1 {

    private val alphaRefs = listOf(
        ReferenceRegistry.WIKIPEDIA_ALPHABET,
        ReferenceRegistry.WIKIPEDIA_PHONOLOGY,
        ReferenceRegistry.WIKTIONARY_PRON,
        ReferenceRegistry.RUSO_GRATIS
    )

    private val a1LexRefs = listOf(
        ReferenceRegistry.PUSHKIN_TORFL,
        ReferenceRegistry.OPEN_RUSSIAN,
        ReferenceRegistry.GRAMOTA_RU,
        ReferenceRegistry.TATOEBA
    )

    private val a1GramRefs = listOf(
        ReferenceRegistry.PUSHKIN_TORFL,
        ReferenceRegistry.WIKIPEDIA_GRAMMAR,
        ReferenceRegistry.WIKIBOOKS_ES,
        ReferenceRegistry.GRAMOTA_RU
    )

    val units: List<LearningUnit> = listOf(
        // ============================================================
        // UNIDAD 1: Alfabeto Cirílico I (Letras amigas y ákaniye)
        // ============================================================
        LearningUnit(
            id = "u1_cyrillic_friends",
            order = 1,
            title = "Alfabeto I: Letras Amigas",
            subtitle = "А, Е, К, М, О, Т y tus primeras palabras en cirílico",
            level = CefrLevel.A0,
            estimatedMinutes = 8,
            learningGoals = listOf(
                "Leer tus primeras palabras en cirílico usando las 6 letras amigas (А, Е, К, М, О, Т).",
                "Entender la regla del ákaniye: cómo cambia la 'о' cuando no lleva acento tónico.",
                "Reconocer que el acento tónico en ruso es libre y cambia la pronunciación vocálica."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g1_true_friends",
                    title = "Las 6 letras amigas del cirílico",
                    summaryEs = "Seis letras rusas tienen forma y sonido prácticamente idénticos al español: А (a), Е (ye/e), К (k), М (m), О (o/a), Т (t). Solo con ellas ya puedes leer palabras rusas reales.",
                    spanishContrastTip = "A diferencia del español, el acento en ruso NO se escribe en textos normales (aquí lo marcamos con tilde ´ para ayudarte), pero determina cómo suenan las vocales.",
                    tableHeaders = listOf("Cirílico", "Sonido", "Ejemplo"),
                    tableRows = listOf(
                        GrammarTableRow("А а / О о", "[a] / [o] o [ɐ]", "ма́ма (mamá), кот (gato)"),
                        GrammarTableRow("К к / М м / Т т", "[k] / [m] / [t]", "там (allí), кто (quién)"),
                        GrammarTableRow("Е е", "[je] / [ʲe]", "те́ма (tema), нет (no)")
                    ),
                    sourceIds = alphaRefs
                ),
                GrammarConcept(
                    id = "g1_akanye",
                    title = "Reducción vocálica: Ákaniye (А́канье)",
                    summaryEs = "Cuando la letra 'О' lleva el acento tónico, suena claramente [o] (кот, том). Cuando NO lleva acento, se reduce a un sonido cercano a una 'a' breve [ɐ] o [ə].",
                    spanishContrastTip = "En español todas las 'o' suenan siempre igual (como en 'coco'). En ruso, 'молоко́' (leche) suena 'malakó', y 'окно́' (ventana) suena 'aknó'.",
                    tableHeaders = listOf("Palabra", "AFI (IPA)", "Cómo suena"),
                    tableRows = listOf(
                        GrammarTableRow("кот", "[kot]", "kot (о tónica = o)"),
                        GrammarTableRow("окно́", "[ɐkˈno]", "aknó (1ª о átona = a)"),
                        GrammarTableRow("молоко́", "[məɫɐˈko]", "malakó (solo la última о suena o)")
                    ),
                    sourceIds = listOf(ReferenceRegistry.WIKIPEDIA_PHONOLOGY, ReferenceRegistry.WIKTIONARY_PRON)
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v1_mama", unitId = "u1_cyrillic_friends",
                    russianStressed = "ма́ма", russianPlain = "мама",
                    transliterationEs = "máma", ipa = "[ˈmamə]",
                    spanish = "mamá", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Ма́ма там.", exampleRuPlain = "Мама там.",
                    exampleEs = "Mamá está allí.",
                    grammarNote = "En ruso no se usa el verbo 'ser/estar' en presente.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v1_kot", unitId = "u1_cyrillic_friends",
                    russianStressed = "кот", russianPlain = "кот",
                    transliterationEs = "kot", ipa = "[kot]",
                    spanish = "gato (macho)", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Там кот.", exampleRuPlain = "Там кот.",
                    exampleEs = "Allí hay un gato.",
                    grammarNote = "Sustantivo masculino (termina en consonante). El ruso no tiene artículos 'el/un'.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v1_tam", unitId = "u1_cyrillic_friends",
                    russianStressed = "там", russianPlain = "там",
                    transliterationEs = "tam", ipa = "[tam]",
                    spanish = "allí", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Кот там.", exampleRuPlain = "Кот там.",
                    exampleEs = "El gato está allí.",
                    grammarNote = "Adverbio de lugar. Indica una posición alejada (opuesto a 'тут / здесь', aquí).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v1_kto", unitId = "u1_cyrillic_friends",
                    russianStressed = "кто", russianPlain = "кто",
                    transliterationEs = "kto", ipa = "[kto]",
                    spanish = "¿quién?", partOfSpeech = PartOfSpeech.PRONOUN,
                    exampleRuStressed = "Кто там?", exampleRuPlain = "Кто там?",
                    exampleEs = "¿Quién está allí?",
                    grammarNote = "Pronombre interrogativo para seres animados (personas y animales).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v1_tak", unitId = "u1_cyrillic_friends",
                    russianStressed = "так", russianPlain = "так",
                    transliterationEs = "tak", ipa = "[tak]",
                    spanish = "así / tan", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Так хорошо́!", exampleRuPlain = "Так хорошо!",
                    exampleEs = "¡Así está bien!",
                    grammarNote = "Partícula muy frecuente en ruso conversacional.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v1_tema", unitId = "u1_cyrillic_friends",
                    russianStressed = "те́ма", russianPlain = "тема",
                    transliterationEs = "tiéma", ipa = "[ˈtʲemə]",
                    spanish = "tema", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Э́то те́ма.", exampleRuPlain = "Это тема.",
                    exampleEs = "Esto es un tema.",
                    grammarNote = "La vocal 'е' suaviza la 'т' anterior ([tʲe]).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v1_kometa", unitId = "u1_cyrillic_friends",
                    russianStressed = "коме́та", russianPlain = "комета",
                    transliterationEs = "kamiéta", ipa = "[kɐˈmʲetə]",
                    spanish = "cometa", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Там коме́та!", exampleRuPlain = "Там комета!",
                    exampleEs = "¡Allí hay un cometa!",
                    grammarNote = "Ejemplo perfecto de ákaniye: la 'о' átona suena 'a' (kamiéta).",
                    sourceIds = alphaRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc1_1", unitId = "u1_cyrillic_friends",
                    promptEs = "¿Cómo se pronuncia la 'о' en la palabra 'коме́та' (donde el acento recae en 'е')?",
                    russianTemplate = "коме́та → [k___ˈmʲetə]",
                    correctAnswer = "Como una 'a' breve (ákaniye)",
                    distractors = listOf("Como una 'o' larga y fuerte", "Es muda y no se pronuncia", "Como una 'u'"),
                    explanationEs = "Por la regla del ákaniye, toda 'о' no acentuada se pronuncia como una 'a' breve [ɐ]/[ə].",
                    audioPhraseRu = "комета",
                    sourceIds = listOf(ReferenceRegistry.WIKIPEDIA_PHONOLOGY, ReferenceRegistry.WIKTIONARY_PRON)
                ),
                GrammarChallengeSpec(
                    id = "gc1_2", unitId = "u1_cyrillic_friends",
                    promptEs = "Completa la pregunta «¿Quién está allí?» en ruso:",
                    russianTemplate = "___ там?",
                    correctAnswer = "Кто",
                    distractors = listOf("Кот", "Так", "Мама"),
                    explanationEs = "'Кто' significa 'quién' y en ruso no hace falta añadir el verbo 'está' en presente.",
                    audioPhraseRu = "Кто там?",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc1_3", unitId = "u1_cyrillic_friends",
                    promptEs = "¿Qué palabra cirílica corresponde a «gato»?",
                    russianTemplate = "gato = ___",
                    correctAnswer = "кот",
                    distractors = listOf("кто", "там", "так"),
                    explanationEs = "к (k) + о (o) + т (t) = кот [kot]. ¡Cuidado con invertir las letras con 'кто' (quién)!",
                    audioPhraseRu = "кот",
                    sourceIds = alphaRefs
                )
            ),
            sourceIds = alphaRefs + ReferenceRegistry.PUSHKIN_TORFL
        ),

        // ============================================================
        // UNIDAD 2: Alfabeto Cirílico II (Falsos amigos y nuevas consonantes)
        // ============================================================
        LearningUnit(
            id = "u2_cyrillic_false_friends",
            order = 2,
            title = "Alfabeto II: Falsos Amigos",
            subtitle = "Domina В, Н, Р, С, У, Х y las nuevas consonantes Б, Г, Д, З, И, Й, Л, П, Ф",
            level = CefrLevel.A0,
            estimatedMinutes = 12,
            learningGoals = listOf(
                "Superar los 6 falsos amigos del cirílico: В (v), Н (n), Р (r), С (s), У (u), Х (j).",
                "Reconocer las consonantes Б, Г, Д, З, Л, П, Ф y las vocales/semivocales И, Й.",
                "Aplicar el ensordecimiento de consonantes al final de palabra (го́род -> górat)."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g2_false_friends",
                    title = "Los 6 falsos amigos críticos para hispanohablantes",
                    summaryEs = "Estas seis letras se ven como letras latinas conocidas, pero tienen un valor fonético diferente. Memorizarlas bien desbloquea el 70% de la lectura en ruso.",
                    spanishContrastTip = "Dos grandes ventajas del español: la 'Р' rusa es nuestra 'r' vibrante y la 'Х' rusa es nuestra 'j' (jamón). ¡Los angloparlantes sufren mucho con ellas, tú ya las sabes pronunciar!",
                    tableHeaders = listOf("Cirílico", "NO es...", "En realidad es..."),
                    tableRows = listOf(
                        GrammarTableRow("В в", "B", "V labiodental (вода́ = vadá)"),
                        GrammarTableRow("Н н", "H", "N (нос = nos, нет = niet)"),
                        GrammarTableRow("Р р", "P", "R vibrante (парк = park)"),
                        GrammarTableRow("С с", "C / K", "S siempre (спаси́бо = spasíba)"),
                        GrammarTableRow("У у", "Y", "U vocal (у́тро = útra)"),
                        GrammarTableRow("Х х", "X", "J española (хлеб = jlep)")
                    ),
                    sourceIds = alphaRefs
                ),
                GrammarConcept(
                    id = "g2_final_devoicing",
                    title = "Ensordecimiento final de consonantes",
                    summaryEs = "Cuando una consonante sonora (б, в, г, д, ж, з) aparece al final absoluto de una palabra, se pronuncia como su pareja sorda (п, ф, к, т, ш, с).",
                    spanishContrastTip = "Lo notarás muchísimo al escuchar nativos: 'го́род' (ciudad) suena 'górat', 'друг' (amigo) suena 'druk' y 'хлеб' (pan) suena 'jlep', aunque se escriban con д, г y б.",
                    tableHeaders = listOf("Sonora → Sorda", "Escritura", "Pronunciación AFI"),
                    tableRows = listOf(
                        GrammarTableRow("д → т", "го́род (ciudad)", "[ˈɡorət]"),
                        GrammarTableRow("г → к", "друг (amigo)", "[druk]"),
                        GrammarTableRow("б → п", "хлеб (pan)", "[xlʲep]")
                    ),
                    sourceIds = listOf(ReferenceRegistry.WIKIPEDIA_PHONOLOGY, ReferenceRegistry.WIKTIONARY_PRON)
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v2_da", unitId = "u2_cyrillic_false_friends",
                    russianStressed = "да", russianPlain = "да",
                    transliterationEs = "da", ipa = "[da]",
                    spanish = "sí", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Да, э́то дом.", exampleRuPlain = "Да, это дом.",
                    exampleEs = "Sí, esto es una casa.",
                    grammarNote = "Partícula afirmativa esencial.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v2_net", unitId = "u2_cyrillic_false_friends",
                    russianStressed = "нет", russianPlain = "нет",
                    transliterationEs = "niet", ipa = "[nʲet]",
                    spanish = "no / no hay", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Нет, э́то не кот.", exampleRuPlain = "Нет, это не кот.",
                    exampleEs = "No, esto no es un gato.",
                    grammarNote = "Falso amigo: 'Н' = N. También significa 'no hay' (con genitivo).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v2_dom", unitId = "u2_cyrillic_false_friends",
                    russianStressed = "дом", russianPlain = "дом",
                    transliterationEs = "dom", ipa = "[dom]",
                    spanish = "casa / edificio", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Мой дом там.", exampleRuPlain = "Мой дом там.",
                    exampleEs = "Mi casa está allí.",
                    grammarNote = "Masculino. Plural irregular frecuente: дома́ (casas).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v2_voda", unitId = "u2_cyrillic_false_friends",
                    russianStressed = "вода́", russianPlain = "вода",
                    transliterationEs = "vadá", ipa = "[vɐˈda]",
                    spanish = "agua", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Там вода́.", exampleRuPlain = "Там вода.",
                    exampleEs = "Allí hay agua.",
                    grammarNote = "Femenino (-а). Combina falso amigo В=[v] y ákaniye en 'о'.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v2_gorod", unitId = "u2_cyrillic_false_friends",
                    russianStressed = "го́род", russianPlain = "город",
                    transliterationEs = "górat", ipa = "[ˈɡorət]",
                    spanish = "ciudad", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Мадри́д — го́род.", exampleRuPlain = "Мадрид — город.",
                    exampleEs = "Madrid es una ciudad.",
                    grammarNote = "Ensordecimiento final: la 'д' final suena [t].",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v2_drug", unitId = "u2_cyrillic_false_friends",
                    russianStressed = "друг", russianPlain = "друг",
                    transliterationEs = "druk", ipa = "[druk]",
                    spanish = "amigo", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Он мой друг.", exampleRuPlain = "Он мой друг.",
                    exampleEs = "Él es mi amigo.",
                    grammarNote = "Ensordecimiento final: la 'г' final suena [k]. Plural: друзья́.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v2_hleb", unitId = "u2_cyrillic_false_friends",
                    russianStressed = "хлеб", russianPlain = "хлеб",
                    transliterationEs = "jlep", ipa = "[xlʲep]",
                    spanish = "pan", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Э́то хлеб.", exampleRuPlain = "Это хлеб.",
                    exampleEs = "Esto es pan.",
                    grammarNote = "Х = j española; б final se ensordece a [p].",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v2_park", unitId = "u2_cyrillic_false_friends",
                    russianStressed = "парк", russianPlain = "парк",
                    transliterationEs = "park", ipa = "[park]",
                    spanish = "parque", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Парк здесь.", exampleRuPlain = "Парк здесь.",
                    exampleEs = "El parque está aquí.",
                    grammarNote = "П = p, Р = r. Excelente para practicar falsos amigos.",
                    sourceIds = a1LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc2_1", unitId = "u2_cyrillic_false_friends",
                    promptEs = "¿Qué sonido representa la letra cirílica 'Н' en palabras como 'нет' o 'нос'?",
                    russianTemplate = "Н → ___",
                    correctAnswer = "N (como en 'nube')",
                    distractors = listOf("H muda", "I vocal", "P"),
                    explanationEs = "'Н' es un falso amigo clásico: parece una H pero siempre suena como 'N'.",
                    audioPhraseRu = "нет",
                    sourceIds = alphaRefs
                ),
                GrammarChallengeSpec(
                    id = "gc2_2", unitId = "u2_cyrillic_false_friends",
                    promptEs = "Si lees 'РЕСТОРАН' en un cartel en Rusia, ¿qué significa?",
                    russianTemplate = "РЕСТОРАН = ___",
                    correctAnswer = "Restaurante",
                    distractors = listOf("Estación de tren", "Farmacia", "Biblioteca"),
                    explanationEs = "Р(r) Е(e) С(s) Т(t) О(o) Р(r) А(a) Н(n) → restorán.",
                    audioPhraseRu = "ресторан",
                    sourceIds = alphaRefs
                ),
                GrammarChallengeSpec(
                    id = "gc2_3", unitId = "u2_cyrillic_false_friends",
                    promptEs = "¿Cómo se pronuncia realmente la consonante final de 'друг' (amigo)?",
                    russianTemplate = "друг → [dru___]",
                    correctAnswer = "k (ensordecimiento final)",
                    distractors = listOf("g fuerte", "j española", "No se pronuncia"),
                    explanationEs = "En ruso las consonantes sonoras al final de palabra se ensordecen: г → [k], д → [t], б → [p].",
                    audioPhraseRu = "друг",
                    sourceIds = listOf(ReferenceRegistry.WIKIPEDIA_PHONOLOGY, ReferenceRegistry.WIKTIONARY_PRON)
                )
            ),
            sourceIds = alphaRefs + ReferenceRegistry.LOECSEN
        ),

        // ============================================================
        // UNIDAD 3: Alfabeto III (Sibilantes, vocales iotizadas y signos)
        // ============================================================
        LearningUnit(
            id = "u3_cyrillic_complete",
            order = 3,
            title = "Alfabeto III: Cirílico Completo",
            subtitle = "Ё, Ж, Ц, Ч, Ш, Щ, Ы, Э, Ю, Я y los signos Ъ y Ь",
            level = CefrLevel.A0,
            estimatedMinutes = 12,
            learningGoals = listOf(
                "Completar las 33 letras del alfabeto ruso moderno.",
                "Distinguir vocales duras (А, О, У, Ы, Э) de vocales suaves/iotizadas (Я, Ё, Ю, И, Е).",
                "Entender la función del signo blando (Ь) y el signo duro (Ъ)."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g3_vowel_pairs",
                    title = "Parejas de vocales: duras vs. suaves (iotizadas)",
                    summaryEs = "Las 10 vocales del ruso forman 5 parejas exactas. La fila superior mantiene dura la consonante anterior; la fila inferior la suaviza (palataliza) o añade un sonido 'y-' al inicio.",
                    spanishContrastTip = "Piensa en la diferencia en español entre 'n' y 'ñ': en ruso casi TODA consonante tiene versión dura (normal) y versión blanda (palatalizada, marcada por я, ё, ю, и, е o ь).",
                    tableHeaders = listOf("Vocal dura", "Pareja suave", "Ejemplo de contraste"),
                    tableRows = listOf(
                        GrammarTableRow("А [a]", "Я [ja / ʲa]", "мать (madre) / мя́со (carne)"),
                        GrammarTableRow("О [o]", "Ё [jo / ʲo]", "нос (nariz) / нёс (llevaba)"),
                        GrammarTableRow("У [u]", "Ю [ju / ʲu]", "лук (cebolla) / люблю́ (amo)"),
                        GrammarTableRow("Ы [ɨ]", "И [i]", "сыр (queso) / мир (mundo/paz)"),
                        GrammarTableRow("Э [ɛ]", "Е [je / ʲe]", "э́то (esto) / нет (no)")
                    ),
                    sourceIds = listOf(ReferenceRegistry.WIKIPEDIA_ALPHABET, ReferenceRegistry.WIKIPEDIA_PHONOLOGY, ReferenceRegistry.GRAMOTA_RU)
                ),
                GrammarConcept(
                    id = "g3_soft_hard_signs",
                    title = "Los dos signos sin sonido: Ь (blando) y Ъ (duro)",
                    summaryEs = "El signo blando (Ь) es muy común y palataliza la consonante que lo precede (мать, жить, день). El signo duro (Ъ) es menos frecuente y separa un prefijo de una vocal iotizada sin suavizar la consonante (объе́кт, съесть).",
                    spanishContrastTip = "Cambiar un signo blando puede cambiar completamente el significado de una palabra: 'брат' (hermano) vs 'брать' (tomar/coger).",
                    tableHeaders = listOf("Signo", "Nombre ruso", "Función principal"),
                    tableRows = listOf(
                        GrammarTableRow("Ь ь", "мя́гкий знак", "Suaviza la consonante anterior (день = día)"),
                        GrammarTableRow("Ъ ъ", "твёрдый знак", "Separa y mantiene dura la consonante (съесть = comerse)")
                    ),
                    sourceIds = alphaRefs
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v3_ya", unitId = "u3_cyrillic_complete",
                    russianStressed = "я", russianPlain = "я",
                    transliterationEs = "ya", ipa = "[ja]",
                    spanish = "yo", partOfSpeech = PartOfSpeech.PRONOUN,
                    exampleRuStressed = "Я здесь.", exampleRuPlain = "Я здесь.",
                    exampleEs = "Yo estoy aquí.",
                    grammarNote = "Última letra del alfabeto (n.º 33) y pronombre personal 'yo'.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v3_eto", unitId = "u3_cyrillic_complete",
                    russianStressed = "э́то", russianPlain = "это",
                    transliterationEs = "éta", ipa = "[ˈɛtə]",
                    spanish = "esto / es", partOfSpeech = PartOfSpeech.PRONOUN,
                    exampleRuStressed = "Э́то чай.", exampleRuPlain = "Это чай.",
                    exampleEs = "Esto es té.",
                    grammarNote = "Se usa para presentar cosas y personas: 'Э́то мой друг'.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v3_chai", unitId = "u3_cyrillic_complete",
                    russianStressed = "чай", russianPlain = "чай",
                    transliterationEs = "chai", ipa = "[tɕaj]",
                    spanish = "té", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Э́то чай, не ко́фе.", exampleRuPlain = "Это чай, не кофе.",
                    exampleEs = "Esto es té, no café.",
                    grammarNote = "Ч siempre suave + й (i breve). Masculino.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v3_syr", unitId = "u3_cyrillic_complete",
                    russianStressed = "сыр", russianPlain = "сыр",
                    transliterationEs = "syr", ipa = "[sɨr]",
                    spanish = "queso", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Хлеб и сыр.", exampleRuPlain = "Хлеб и сыр.",
                    exampleEs = "Pan y queso.",
                    grammarNote = "Palabra ideal para entrenar la vocal 'ы' [ɨ].",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v3_shkola", unitId = "u3_cyrillic_complete",
                    russianStressed = "шко́ла", russianPlain = "школа",
                    transliterationEs = "shkóla", ipa = "[ˈʂkoɫə]",
                    spanish = "escuela", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Там шко́ла.", exampleRuPlain = "Там школа.",
                    exampleEs = "Allí hay una escuela.",
                    grammarNote = "Ш es siempre consonante dura. Femenino (-а).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v3_zhizn", unitId = "u3_cyrillic_complete",
                    russianStressed = "жизнь", russianPlain = "жизнь",
                    transliterationEs = "zhizn'", ipa = "[ʐɨznʲ]",
                    spanish = "vida", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Э́то жизнь.", exampleRuPlain = "Это жизнь.",
                    exampleEs = "Así es la vida.",
                    grammarNote = "Regla ortográfica: tras Ж y Ш se escribe 'И' (жи, ши), aunque suena [ɨ]. Femenino acabado en -ь.",
                    sourceIds = a1LexRefs + ReferenceRegistry.GRAMOTA_RU
                ),
                VocabItem(
                    id = "v3_horosho", unitId = "u3_cyrillic_complete",
                    russianStressed = "хорошо́", russianPlain = "хорошо",
                    transliterationEs = "jarashó", ipa = "[xərɐˈʂo]",
                    spanish = "bien / de acuerdo", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Всё хорошо́!", exampleRuPlain = "Всё хорошо!",
                    exampleEs = "¡Todo está bien!",
                    grammarNote = "Las dos primeras 'о' son átonas (suenan 'a'); solo la última suena 'o'.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v3_vsyo", unitId = "u3_cyrillic_complete",
                    russianStressed = "всё", russianPlain = "всё",
                    transliterationEs = "fsio", ipa = "[fsʲo]",
                    spanish = "todo", partOfSpeech = PartOfSpeech.PRONOUN,
                    exampleRuStressed = "Всё хорошо́.", exampleRuPlain = "Всё хорошо.",
                    exampleEs = "Todo está bien.",
                    grammarNote = "La 'ё' siempre es tónica. No confundir con 'все' (todos).",
                    sourceIds = a1LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc3_1", unitId = "u3_cyrillic_complete",
                    promptEs = "¿Qué vocal del ruso lleva SIEMPRE el acento tónico de la palabra?",
                    russianTemplate = "Siempre tónica: ___",
                    correctAnswer = "Ё ё",
                    distractors = listOf("О о", "Ы ы", "Э э"),
                    explanationEs = "En palabras nativas rusas, 'ё' es siempre la sílaba acentuada (всё, живёшь, моё).",
                    audioPhraseRu = "всё хорошо",
                    sourceIds = listOf(ReferenceRegistry.GRAMOTA_RU, ReferenceRegistry.WIKIPEDIA_ALPHABET)
                ),
                GrammarChallengeSpec(
                    id = "gc3_2", unitId = "u3_cyrillic_complete",
                    promptEs = "¿Cuál es la función del signo blando 'Ь' en palabras como 'мать' o 'жизнь'?",
                    russianTemplate = "Ь (мя́гкий знак) = ___",
                    correctAnswer = "Suaviza (palataliza) la consonante anterior",
                    distractors = listOf("Se pronuncia como una 'i' larga", "Convierte la palabra en plural", "Alarga la vocal siguiente"),
                    explanationEs = "El signo blando no tiene sonido propio: indica que la consonante anterior se pronuncia con la lengua elevada al paladar.",
                    audioPhraseRu = "жизнь",
                    sourceIds = alphaRefs
                ),
                GrammarChallengeSpec(
                    id = "gc3_3", unitId = "u3_cyrillic_complete",
                    promptEs = "Ordena el significado correcto de la frase «Всё хорошо́»:",
                    russianTemplate = "Всё хорошо́ = ___",
                    correctAnswer = "Todo está bien",
                    distractors = listOf("Todos están aquí", "Buenos días", "Hasta pronto"),
                    explanationEs = "'Всё' = todo, 'хорошо́' = bien. Recuerda que 'все' (sin puntos) significa 'todos'.",
                    audioPhraseRu = "Всё хорошо",
                    sourceIds = a1LexRefs
                )
            ),
            sourceIds = alphaRefs + ReferenceRegistry.GRAMOTA_RU
        ),

        // ============================================================
        // UNIDAD 4: Saludos, Cortesía y Presentaciones (A1)
        // ============================================================
        LearningUnit(
            id = "u4_greetings",
            order = 4,
            title = "Saludos y Presentaciones",
            subtitle = "Habla desde el día 1: cortesía, tú/usted y presentarse",
            level = CefrLevel.A1,
            estimatedMinutes = 12,
            learningGoals = listOf(
                "Saludar de manera formal (Здра́вствуйте) e informal (Приве́т).",
                "Presentarte y preguntar el nombre (Меня́ зову́т... / Как вас зову́т?).",
                "Usar expresiones esenciales de cortesía (спаси́бо, пожа́луйста, извини́те)."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g4_ty_vy",
                    title = "Trato informal (ты) vs. formal (вы)",
                    summaryEs = "Al igual que en español (tú / usted), el ruso distingue claramente entre el trato cercano 'ты' y el cortés o plural 'вы'. Con desconocidos, mayores o en tiendas usa siempre 'вы'.",
                    spanishContrastTip = "En español tenemos 'tú / usted / vosotros / ustedes'. En ruso 'вы' sirve tanto para 'usted' (singular formal) como para 'vosotros/ustedes' (plural).",
                    tableHeaders = listOf("Contexto", "Informal (ты)", "Formal / Plural (вы)"),
                    tableRows = listOf(
                        GrammarTableRow("Saludar", "Приве́т!", "Здра́вствуйте!"),
                        GrammarTableRow("¿Cómo te/se llama?", "Как тебя́ зову́т?", "Как вас зову́т?"),
                        GrammarTableRow("Perdón / Disculpa", "Извини́", "Извини́те"),
                        GrammarTableRow("Despedida", "Пока́!", "До свида́ния!")
                    ),
                    sourceIds = listOf(ReferenceRegistry.PUSHKIN_TORFL, ReferenceRegistry.LOECSEN, ReferenceRegistry.RUSO_GRATIS)
                ),
                GrammarConcept(
                    id = "g4_menya_zovut",
                    title = "Cómo decir tu nombre: «Меня́ зову́т...»",
                    summaryEs = "Literalmente significa «Me llaman...». 'Меня́' es el acusativo de 'я' (a mí) y 'зову́т' es la 3ª persona plural del verbo 'звать' (llamar).",
                    spanishContrastTip = "No traduzcas palabra por palabra «Я есть...». En ruso natural siempre se dice 'Меня́ зову́т [tu nombre]'.",
                    tableHeaders = listOf("Expresión rusa", "Traducción literal", "Significado real"),
                    tableRows = listOf(
                        GrammarTableRow("Меня́ зову́т А́на.", "A mí llaman Ana.", "Me llamo Ana."),
                        GrammarTableRow("Как тебя́ зову́т?", "¿Cómo a ti llaman?", "¿Cómo te llamas?"),
                        GrammarTableRow("О́чень прия́тно!", "¡Muy agradable!", "¡Mucho gusto!")
                    ),
                    sourceIds = a1GramRefs + ReferenceRegistry.TATOEBA
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v4_privet", unitId = "u4_greetings",
                    russianStressed = "приве́т", russianPlain = "привет",
                    transliterationEs = "priviét", ipa = "[prʲɪˈvʲet]",
                    spanish = "hola (informal)", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Приве́т! Как дела́?", exampleRuPlain = "Привет! Как дела?",
                    exampleEs = "¡Hola! ¿Qué tal?",
                    grammarNote = "Solo con amigos, familia o gente de tu edad.",
                    sourceIds = a1LexRefs + ReferenceRegistry.LOECSEN
                ),
                VocabItem(
                    id = "v4_zdravstvuyte", unitId = "u4_greetings",
                    russianStressed = "здра́вствуйте", russianPlain = "здравствуйте",
                    transliterationEs = "zdrástvuite", ipa = "[ˈzdrastvʊjtʲe]",
                    spanish = "hola / buenos días (formal)", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Здра́вствуйте! Как вас зову́т?", exampleRuPlain = "Здравствуйте! Как вас зовут?",
                    exampleEs = "¡Buenos días! ¿Cómo se llama usted?",
                    grammarNote = "La primera 'в' no se pronuncia en el habla normal. Deriva de 'здоро́вье' (salud).",
                    sourceIds = a1LexRefs + ReferenceRegistry.FORVO_RU
                ),
                VocabItem(
                    id = "v4_dobroe_utro", unitId = "u4_greetings",
                    russianStressed = "до́брое у́тро", russianPlain = "доброе утро",
                    transliterationEs = "dóbraye útra", ipa = "[ˈdobrəje ˈutrə]",
                    spanish = "buenos días (por la mañana)", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "До́брое у́тро, ма́ма!", exampleRuPlain = "Доброе утро, мама!",
                    exampleEs = "¡Buenos días, mamá!",
                    grammarNote = "'у́тро' es neutro, por eso el adjetivo lleva terminación neutra '-ое'.",
                    sourceIds = a1LexRefs + ReferenceRegistry.LOECSEN
                ),
                VocabItem(
                    id = "v4_spasibo", unitId = "u4_greetings",
                    russianStressed = "спаси́бо", russianPlain = "спасибо",
                    transliterationEs = "spasíba", ipa = "[spɐˈsʲibə]",
                    spanish = "gracias", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Большо́е спаси́бо!", exampleRuPlain = "Большое спасибо!",
                    exampleEs = "¡Muchas gracias!",
                    grammarNote = "Fíjate en las dos 'о' átonas? Solo la final es 'о' y suena 'a' (spasíba).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v4_pozhaluysta", unitId = "u4_greetings",
                    russianStressed = "пожа́луйста", russianPlain = "пожалуйста",
                    transliterationEs = "pazhálusta", ipa = "[pɐˈʐaɫʊstə]",
                    spanish = "por favor / de nada", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Чай, пожа́луйста.", exampleRuPlain = "Чай, пожалуйста.",
                    exampleEs = "Un té, por favor.",
                    grammarNote = "Sirve tanto para pedir 'por favor' como para responder 'de nada' tras 'спаси́бо'.",
                    sourceIds = a1LexRefs + ReferenceRegistry.LOECSEN
                ),
                VocabItem(
                    id = "v4_menya_zovut", unitId = "u4_greetings",
                    russianStressed = "меня́ зову́т", russianPlain = "меня зовут",
                    transliterationEs = "meniá zavút", ipa = "[mʲɪˈnʲa zɐˈvut]",
                    spanish = "me llamo", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Меня́ зову́т Ка́рлос.", exampleRuPlain = "Меня зовут Карлос.",
                    exampleEs = "Me llamo Carlos.",
                    grammarNote = "Construcción impersonal con acusativo: literalmente 'me llaman'.",
                    sourceIds = a1LexRefs + ReferenceRegistry.TATOEBA
                ),
                VocabItem(
                    id = "v4_kak_dela", unitId = "u4_greetings",
                    russianStressed = "как дела́?", russianPlain = "как дела?",
                    transliterationEs = "kak delá", ipa = "[kaɡ dʲɪˈɫa]",
                    spanish = "¿cómo estás? / ¿qué tal?", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Как дела́? — Спаси́бо, хорошо́!", exampleRuPlain = "Как дела? — Спасибо, хорошо!",
                    exampleEs = "¿Qué tal? — ¡Gracias, bien!",
                    grammarNote = "Literalmente '¿cómo (van) los asuntos?'. Respuesta típica: Хорошо́ / Норма́льно.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v4_do_svidaniya", unitId = "u4_greetings",
                    russianStressed = "до свида́ния", russianPlain = "до свидания",
                    transliterationEs = "da svidániya", ipa = "[də svʲɪˈdanʲɪjə]",
                    spanish = "adiós / hasta la vista (formal)", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Спаси́бо, до свида́ния!", exampleRuPlain = "Спасибо, до свидания!",
                    exampleEs = "¡Gracias, hasta la vista!",
                    grammarNote = "Informal: 'пока́!' (¡chao!).",
                    sourceIds = a1LexRefs + ReferenceRegistry.LOECSEN
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc4_1", unitId = "u4_greetings",
                    promptEs = "Entras en una cafetería en Moscú y saludas educadamente al camarero. ¿Qué dices?",
                    russianTemplate = "___! Чай, пожа́луйста.",
                    correctAnswer = "Здра́вствуйте",
                    distractors = listOf("Приве́т", "Пока́", "Как тебя́ зову́т"),
                    explanationEs = "Con desconocidos y en comercios se usa el saludo formal 'Здра́вствуйте'.",
                    audioPhraseRu = "Здравствуйте! Чай, пожалуйста.",
                    sourceIds = listOf(ReferenceRegistry.PUSHKIN_TORFL, ReferenceRegistry.LOECSEN)
                ),
                GrammarChallengeSpec(
                    id = "gc4_2", unitId = "u4_greetings",
                    promptEs = "Completa la frase para presentarte: «Me llamo Elena».",
                    russianTemplate = "___ зову́т Еле́на.",
                    correctAnswer = "Меня́",
                    acceptedAnswers = listOf("Меня"),
                    distractors = listOf("Я", "Мой", "Тебя́"),
                    explanationEs = "En ruso siempre se dice 'Меня́ зову́т...' (no 'Я зову́т').",
                    audioPhraseRu = "Меня зовут Елена.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc4_3", unitId = "u4_greetings",
                    promptEs = "Alguien te dice «Спаси́бо!» (¡Gracias!). ¿Cómo respondes «De nada»?",
                    russianTemplate = "Спаси́бо! — ___!",
                    correctAnswer = "Пожа́луйста",
                    acceptedAnswers = listOf("Пожалуйста"),
                    distractors = listOf("Извини́те", "До свида́ния", "Приве́т"),
                    explanationEs = "'Пожа́луйста' cumple dos funciones clave en ruso: 'por favor' y 'de nada'.",
                    audioPhraseRu = "Пожалуйста!",
                    sourceIds = a1LexRefs
                )
            ),
            sourceIds = listOf(ReferenceRegistry.PUSHKIN_TORFL, ReferenceRegistry.LOECSEN, ReferenceRegistry.RUSO_GRATIS, ReferenceRegistry.FORVO_RU)
        ),

        // ============================================================
        // UNIDAD 5: Género Gramatical, Pronombres, Posesivos y Plural (A1)
        // ============================================================
        LearningUnit(
            id = "u5_gender_possessives",
            order = 5,
            title = "Género, Posesivos y Plural",
            subtitle = "Masculino, femenino, neutro, мой/моя́/моё y la regla de las 7 letras",
            level = CefrLevel.A1,
            estimatedMinutes = 14,
            learningGoals = listOf(
                "Identificar el género de un sustantivo ruso (masculino, femenino o neutro) solo por su terminación.",
                "Concordar pronombres posesivos (мой, моя́, моё, мои́) con el género y número.",
                "Formar el plural nominativo básico y aplicar la regla ortográfica de las 7 letras."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g5_gender",
                    title = "Los 3 géneros del ruso por su terminación",
                    summaryEs = "A diferencia del español (2 géneros), el ruso tiene 3 géneros: masculino, femenino y neutro. La buena noticia es que casi siempre se reconocen a simple vista por la última letra en nominativo singular.",
                    spanishContrastTip = "Cuidado: el género en ruso NO siempre coincide con el español. 'Дом' (casa) y 'чай' (té) son masculinos; 'окно́' (ventana) y 'мо́ре' (mar) son neutros.",
                    tableHeaders = listOf("Género", "Terminaciones típicas", "Ejemplos"),
                    tableRows = listOf(
                        GrammarTableRow("Masculino", "Consonante, -й, (algunos -ь)", "дом, брат, чай, слова́рь"),
                        GrammarTableRow("Femenino", "-а, -я, (algunos -ь)", "кни́га, страна́, неде́ля, ночь"),
                        GrammarTableRow("Neutro", "-о, -е, -мя", "окно́, письмо́, мо́ре, и́мя")
                    ),
                    sourceIds = a1GramRefs
                ),
                GrammarConcept(
                    id = "g5_possessives",
                    title = "Posesivos y la regla ortográfica de las 7 letras",
                    summaryEs = "Los posesivos 'mi' y 'tu' cambian según el género del objeto poseído: мой / моя́ / моё / мои́. Para el plural de sustantivos masculinos y femeninos se añade '-ы', PERO tras г, к, х, ж, ч, ш, щ SIEMPRE se escribe '-и' (regla de las 7 letras).",
                    spanishContrastTip = "En español decimos 'mi casa / mi libro' igual. En ruso: 'мой дом' (m.), 'моя́ кни́га' (f.), 'моё окно́' (n.), 'мои́ кни́ги' (pl.).",
                    tableHeaders = listOf("Forma", "Mi / Mis", "Tu / Tus"),
                    tableRows = listOf(
                        GrammarTableRow("Masculino", "мой друг", "твой дом"),
                        GrammarTableRow("Femenino", "моя́ кни́га", "твоя́ семья́"),
                        GrammarTableRow("Neutro", "моё письмо́", "твоё и́мя"),
                        GrammarTableRow("Plural", "мои́ кни́ги (-и tras г!)", "твои́ друзья́")
                    ),
                    sourceIds = a1GramRefs + ReferenceRegistry.GRAMOTA_RU
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v5_kniga", unitId = "u5_gender_possessives",
                    russianStressed = "кни́га", russianPlain = "книга",
                    transliterationEs = "kníga", ipa = "[ˈknʲiɡə]",
                    spanish = "libro", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Э́то моя́ кни́га.", exampleRuPlain = "Это моя книга.",
                    exampleEs = "Este es mi libro.",
                    grammarNote = "Femenino (-а). Plural: кни́ги (lleva -и por la regla de las 7 letras tras 'г').",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v5_pismo", unitId = "u5_gender_possessives",
                    russianStressed = "письмо́", russianPlain = "письмо",
                    transliterationEs = "pismó", ipa = "[pʲɪsʲˈmo]",
                    spanish = "carta / correo", partOfSpeech = PartOfSpeech.NOUN_N,
                    exampleRuStressed = "Э́то моё письмо́.", exampleRuPlain = "Это моё письмо.",
                    exampleEs = "Esta es mi carta.",
                    grammarNote = "Neutro (-о). Plural: пи́сьма.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v5_semya", unitId = "u5_gender_possessives",
                    russianStressed = "семья́", russianPlain = "семья",
                    transliterationEs = "semiá", ipa = "[sʲɪˈmʲja]",
                    spanish = "familia", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Моя́ семья́ в Испа́нии.", exampleRuPlain = "Моя семья в Испании.",
                    exampleEs = "Mi familia está en España.",
                    grammarNote = "Femenino (-я). El signo blando separa 'м' de 'я'.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v5_brat", unitId = "u5_gender_possessives",
                    russianStressed = "брат", russianPlain = "брат",
                    transliterationEs = "brat", ipa = "[brat]",
                    spanish = "hermano", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Э́то мой брат.", exampleRuPlain = "Это мой брат.",
                    exampleEs = "Este es mi hermano.",
                    grammarNote = "Masculino. Plural irregular: бра́тья.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v5_sestra", unitId = "u5_gender_possessives",
                    russianStressed = "сестра́", russianPlain = "сестра",
                    transliterationEs = "sistrá", ipa = "[sʲɪˈstra]",
                    spanish = "hermana", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Э́то моя́ сестра́.", exampleRuPlain = "Это моя сестра.",
                    exampleEs = "Esta es mi hermana.",
                    grammarNote = "Femenino (-а). Plural: сёстры.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v5_imya", unitId = "u5_gender_possessives",
                    russianStressed = "и́мя", russianPlain = "имя",
                    transliterationEs = "ímia", ipa = "[ˈimʲə]",
                    spanish = "nombre", partOfSpeech = PartOfSpeech.NOUN_N,
                    exampleRuStressed = "Моё и́мя — Луи́с.", exampleRuPlain = "Моё имя — Луис.",
                    exampleEs = "Mi nombre es Luis.",
                    grammarNote = "¡Atención! Aunque acaba en -я, los 10 sustantivos en -мя (и́мя, вре́мя) son NEUTROS.",
                    sourceIds = a1LexRefs + ReferenceRegistry.GRAMOTA_RU
                ),
                VocabItem(
                    id = "v5_strana", unitId = "u5_gender_possessives",
                    russianStressed = "страна́", russianPlain = "страна",
                    transliterationEs = "straná", ipa = "[strɐˈna]",
                    spanish = "país", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Испа́ния — краси́вая страна́.", exampleRuPlain = "Испания — красивая страна.",
                    exampleEs = "España es un país bonito.",
                    grammarNote = "Femenino (-а). Plural: стра́ны.",
                    sourceIds = a1LexRefs + ReferenceRegistry.TATOEBA
                ),
                VocabItem(
                    id = "v5_okno", unitId = "u5_gender_possessives",
                    russianStressed = "окно́", russianPlain = "окно",
                    transliterationEs = "aknó", ipa = "[ɐkˈno]",
                    spanish = "ventana", partOfSpeech = PartOfSpeech.NOUN_N,
                    exampleRuStressed = "Э́то большо́е окно́.", exampleRuPlain = "Это большое окно.",
                    exampleEs = "Esta es una ventana grande.",
                    grammarNote = "Neutro (-о). Plural: о́кна (el acento salta a la primera sílaba).",
                    sourceIds = a1LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc5_1", unitId = "u5_gender_possessives",
                    promptEs = "Elige el posesivo correcto para «mi libro» (кни́га es femenino en ruso):",
                    russianTemplate = "Э́то ___ кни́га.",
                    correctAnswer = "моя́",
                    acceptedAnswers = listOf("моя"),
                    distractors = listOf("мой", "моё", "мои́"),
                    explanationEs = "'Кни́га' termina en -а (femenino), por lo que requiere el posesivo femenino 'моя́'.",
                    audioPhraseRu = "Это моя книга.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc5_2", unitId = "u5_gender_possessives",
                    promptEs = "Elige el posesivo correcto para «mi ventana» (окно́ es neutro):",
                    russianTemplate = "Э́то ___ окно́.",
                    correctAnswer = "моё",
                    acceptedAnswers = listOf("мое"),
                    distractors = listOf("мой", "моя́", "мои́"),
                    explanationEs = "Los sustantivos terminados en -о/-е son neutros y concuerdan con 'моё'.",
                    audioPhraseRu = "Это моё окно.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc5_3", unitId = "u5_gender_possessives",
                    promptEs = "¿Cuál es el plural correcto de 'кни́га' (libro) aplicando la regla de las 7 letras?",
                    russianTemplate = "кни́га → ___",
                    correctAnswer = "кни́ги",
                    acceptedAnswers = listOf("книги"),
                    distractors = listOf("кни́гы", "кни́гас", "кни́ге"),
                    explanationEs = "Tras г, к, х, ж, ч, ш, щ NUNCA se escribe 'ы', sino 'и': кни́ги.",
                    audioPhraseRu = "книги",
                    sourceIds = listOf(ReferenceRegistry.GRAMOTA_RU, ReferenceRegistry.WIKIPEDIA_GRAMMAR)
                ),
                GrammarChallengeSpec(
                    id = "gc5_4", unitId = "u5_gender_possessives",
                    promptEs = "¿Qué género tiene el sustantivo 'и́мя' (nombre)?",
                    russianTemplate = "___ и́мя",
                    correctAnswer = "моё (neutro)",
                    distractors = listOf("моя́ (femenino)", "мой (masculino)", "мои́ (plural)"),
                    explanationEs = "Los sustantivos terminados en -мя (como и́мя y вре́мя) pertenecen a un pequeño grupo neutro especial.",
                    audioPhraseRu = "моё имя",
                    sourceIds = listOf(ReferenceRegistry.GRAMOTA_RU, ReferenceRegistry.PUSHKIN_TORFL)
                )
            ),
            sourceIds = a1GramRefs + ReferenceRegistry.OPEN_RUSSIAN
        )
    )
}
