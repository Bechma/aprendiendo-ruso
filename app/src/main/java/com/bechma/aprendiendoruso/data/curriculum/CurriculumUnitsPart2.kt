package com.bechma.aprendiendoruso.data.curriculum

import com.bechma.aprendiendoruso.data.model.CefrLevel
import com.bechma.aprendiendoruso.data.model.GrammarChallengeSpec
import com.bechma.aprendiendoruso.data.model.GrammarConcept
import com.bechma.aprendiendoruso.data.model.GrammarTableRow
import com.bechma.aprendiendoruso.data.model.LearningUnit
import com.bechma.aprendiendoruso.data.model.PartOfSpeech
import com.bechma.aprendiendoruso.data.model.VocabItem

/**
 * Unidades 6 a 10: verbos en presente (conjugaciones I y II), caso prepositivo,
 * caso acusativo, caso genitivo, números, pasado, futuro y aspecto verbal básico (A1 -> A1+).
 */
object CurriculumUnitsPart2 {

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
        ReferenceRegistry.GRAMOTA_RU,
        ReferenceRegistry.OPEN_RUSSIAN
    )

    val units: List<LearningUnit> = listOf(
        // ============================================================
        // UNIDAD 6: Primeros Verbos y Conjugación en Presente (A1)
        // ============================================================
        LearningUnit(
            id = "u6_present_verbs",
            order = 6,
            title = "Verbos en Presente",
            subtitle = "Conjugaciones I (-ать) y II (-ить), negación con «не» y preguntas",
            level = CefrLevel.A1,
            estimatedMinutes = 15,
            learningGoals = listOf(
                "Conjugar verbos regulares de la 1ª conjugación (чита́ть, рабо́тать, знать) y la 2ª (говори́ть, люби́ть).",
                "Formar oraciones negativas anteponiendo la partícula 'не' al verbo.",
                "Hacer preguntas cerradas usando solo la entonación ascendente (ИК-3) sobre la palabra clave."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g6_conj1",
                    title = "1ª Conjugación (modelo: чита́ть — leer)",
                    summaryEs = "La mayoría de verbos terminados en -ать/-ять pertenecen a la 1ª conjugación. Se quita '-ть' y se añaden: -ю, -ешь, -ет, -ем, -ете, -ют (o -у/-ут tras consonante).",
                    spanishContrastTip = "En ruso hay solo UN presente (sin distinción entre 'leo' y 'estoy leyendo'): «Я чита́ю» significa ambas cosas.",
                    tableHeaders = listOf("Pronombre", "чита́ть (leer)", "рабо́тать (trabajar)"),
                    tableRows = listOf(
                        GrammarTableRow("я (yo)", "чита́ю", "рабо́таю"),
                        GrammarTableRow("ты (tú)", "чита́ешь", "рабо́таешь"),
                        GrammarTableRow("он / она́ (él/ella)", "чита́ет", "рабо́тает"),
                        GrammarTableRow("мы (nosotros)", "чита́ем", "рабо́таем"),
                        GrammarTableRow("вы (usted/vosotros)", "чита́ете", "рабо́таете"),
                        GrammarTableRow("они́ (ellos)", "чита́ют", "рабо́тают")
                    ),
                    sourceIds = a1GramRefs
                ),
                GrammarConcept(
                    id = "g6_conj2",
                    title = "2ª Conjugación (modelo: говори́ть — hablar) y negación",
                    summaryEs = "La mayoría de verbos terminados en -ить pertenecen a la 2ª conjugación: se quita '-ить' y se añade -ю/-у, -ишь, -ит, -им, -ите, -ят/-ат. Para negar, basta poner 'не' justo antes del verbo.",
                    spanishContrastTip = "Fíjate en la mutación consonántica en 1ª persona de 'люби́ть' (amar): б → бл → 'я люблю́', pero 'ты лю́бишь'.",
                    tableHeaders = listOf("Pronombre", "говори́ть (hablar)", "люби́ть (amar)"),
                    tableRows = listOf(
                        GrammarTableRow("я", "говорю́", "люблю́ (б→бл)"),
                        GrammarTableRow("ты", "говори́шь", "лю́бишь"),
                        GrammarTableRow("он / она́", "говори́т", "лю́бит"),
                        GrammarTableRow("мы", "говори́м", "лю́бим"),
                        GrammarTableRow("вы", "говори́те", "лю́бите"),
                        GrammarTableRow("они́", "говоря́т", "лю́бят")
                    ),
                    sourceIds = a1GramRefs
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v6_govorit", unitId = "u6_present_verbs",
                    russianStressed = "говори́ть", russianPlain = "говорить",
                    transliterationEs = "gavarít'", ipa = "[ɡəvɐˈrʲitʲ]",
                    spanish = "hablar / decir", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я говорю́ по-испа́нски.", exampleRuPlain = "Я говорю по-испански.",
                    exampleEs = "Hablo español.",
                    grammarNote = "2ª conjugación (говорю́, говори́шь, говоря́т). Con idiomas se usa 'по-ру́сски', 'по-испа́нски'.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v6_chitat", unitId = "u6_present_verbs",
                    russianStressed = "чита́ть", russianPlain = "читать",
                    transliterationEs = "chitát'", ipa = "[tɕɪˈtatʲ]",
                    spanish = "leer", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Она́ чита́ет кни́гу.", exampleRuPlain = "Она читает книгу.",
                    exampleEs = "Ella lee un libro.",
                    grammarNote = "1ª conjugación regular (чита́ю, чита́ешь, чита́ют).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v6_rabotat", unitId = "u6_present_verbs",
                    russianStressed = "рабо́тать", russianPlain = "работать",
                    transliterationEs = "rabótat'", ipa = "[rɐˈbotətʲ]",
                    spanish = "trabajar", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Мы рабо́таем здесь.", exampleRuPlain = "Мы работаем здесь.",
                    exampleEs = "Nosotros trabajamos aquí.",
                    grammarNote = "1ª conjugación regular (рабо́таю, рабо́таешь, рабо́тают).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v6_znat", unitId = "u6_present_verbs",
                    russianStressed = "знать", russianPlain = "знать",
                    transliterationEs = "znat'", ipa = "[znatʲ]",
                    spanish = "saber / conocer", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я не зна́ю.", exampleRuPlain = "Я не знаю.",
                    exampleEs = "No lo sé.",
                    grammarNote = "1ª conjugación regular (зна́ю, зна́ешь, зна́ют).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v6_ponimat", unitId = "u6_present_verbs",
                    russianStressed = "понима́ть", russianPlain = "понимать",
                    transliterationEs = "panimát'", ipa = "[pənʲɪˈmatʲ]",
                    spanish = "entender / comprender", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Вы понима́ете по-ру́сски?", exampleRuPlain = "Вы понимаете по-русски?",
                    exampleEs = "¿Entiende usted ruso?",
                    grammarNote = "1ª conjugación regular (понима́ю, понима́ешь, понима́ют).",
                    sourceIds = a1LexRefs + ReferenceRegistry.TATOEBA
                ),
                VocabItem(
                    id = "v6_lyubit", unitId = "u6_present_verbs",
                    russianStressed = "люби́ть", russianPlain = "любить",
                    transliterationEs = "liubít'", ipa = "[lʲʊˈbʲitʲ]",
                    spanish = "amar / gustar mucho", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я люблю́ му́зыку.", exampleRuPlain = "Я люблю музыку.",
                    exampleEs = "Me encanta la música.",
                    grammarNote = "2ª conjugación con mutación en 1ª pers.: люблю́, лю́бишь, лю́бят.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v6_zhit", unitId = "u6_present_verbs",
                    russianStressed = "жить", russianPlain = "жить",
                    transliterationEs = "zhit'", ipa = "[ʐɨtʲ]",
                    spanish = "vivir", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Где ты живёшь?", exampleRuPlain = "Где ты живёшь?",
                    exampleEs = "¿Dónde vives?",
                    grammarNote = "1ª conjugación con raíz 'жив-': живу́, живёшь, живёт, живём, живёте, живу́т.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v6_po_russki", unitId = "u6_present_verbs",
                    russianStressed = "по-ру́сски", russianPlain = "по-русски",
                    transliterationEs = "pa-rúski", ipa = "[pɐˈruskʲɪ]",
                    spanish = "en ruso", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Я немно́го говорю́ по-ру́сски.", exampleRuPlain = "Я немного говорю по-русски.",
                    exampleEs = "Hablo un poco de ruso.",
                    grammarNote = "Adverbio de idioma; se escribe con guion. Igualmente: 'по-испа́нски' (en español).",
                    sourceIds = a1LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc6_1", unitId = "u6_present_verbs",
                    promptEs = "Conjuga 'говори́ть' (hablar) para «yo hablo ruso»:",
                    russianTemplate = "Я ___ по-ру́сски.",
                    correctAnswer = "говорю́",
                    acceptedAnswers = listOf("говорю"),
                    distractors = listOf("говори́т", "говори́шь", "говоря́т"),
                    explanationEs = "En 2ª conjugación la 1ª persona singular de 'говори́ть' es 'говорю́'.",
                    audioPhraseRu = "Я говорю по-русски.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc6_2", unitId = "u6_present_verbs",
                    promptEs = "Completa «¿Dónde vives?» usando el verbo 'жить' (raíz жив-):",
                    russianTemplate = "Где ты ___?",
                    correctAnswer = "живёшь",
                    acceptedAnswers = listOf("живешь"),
                    distractors = listOf("живу́", "живёт", "живу́т"),
                    explanationEs = "Con 'ты' el verbo 'жить' se conjuga 'живёшь' (1ª conjugación tónica en -ёшь).",
                    audioPhraseRu = "Где ты живёшь?",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc6_3", unitId = "u6_present_verbs",
                    promptEs = "Conjuga 'понима́ть' (entender) para «ellos no entienden»:",
                    russianTemplate = "Они́ не ___.",
                    correctAnswer = "понима́ют",
                    acceptedAnswers = listOf("понимают"),
                    distractors = listOf("понима́ем", "понима́ет", "понима́ете"),
                    explanationEs = "1ª conjugación, 3ª persona plural ('они́'): raíz понима- + -ют = понима́ют.",
                    audioPhraseRu = "Они не понимают.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc6_4", unitId = "u6_present_verbs",
                    promptEs = "Conjuga 'люби́ть' en 1ª persona singular («Me gusta mucho el té»):",
                    russianTemplate = "Я ___ чай.",
                    correctAnswer = "люблю́",
                    acceptedAnswers = listOf("люблю"),
                    distractors = listOf("любю́", "лю́бишь", "лю́бит"),
                    explanationEs = "Los verbos en -бить/-пить/-вить/-мить insertan 'л' en la 1ª persona singular: люби́ть → люблю́.",
                    audioPhraseRu = "Я люблю чай.",
                    sourceIds = a1GramRefs
                )
            ),
            sourceIds = a1GramRefs + ReferenceRegistry.RUSO_GRATIS
        ),

        // ============================================================
        // UNIDAD 7: Caso Prepositivo (Где? — Dónde) y la Ciudad (A1)
        // ============================================================
        LearningUnit(
            id = "u7_prepositional_case",
            order = 7,
            title = "Caso Prepositivo: ¿Dónde?",
            subtitle = "Preposiciones «в / на / о» y ubicaciones en la ciudad",
            level = CefrLevel.A1,
            estimatedMinutes = 15,
            learningGoals = listOf(
                "Entender cómo funcionan los casos gramaticales rusos empezando por el Prepositivo.",
                "Indicar ubicación (Где?) con las preposiciones 'в' (en/dentro) y 'на' (en/sobre).",
                "Aplicar las terminaciones '-е' y '-и' (en sustantivos terminados en -ия, -ие, -ий)."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g7_prep_endings",
                    title = "Terminaciones del Caso Prepositivo (Предло́жный паде́ж)",
                    summaryEs = "El caso prepositivo SIEMPRE va acompañado de una preposición: 'в' (en/dentro de), 'на' (en/sobre/eventos) u 'о' (acerca de). Responde a «Где?» (¿Dónde?) y «О ком / О чём?» (¿Sobre quién/qué?).",
                    spanishContrastTip = "En español la palabra 'Madrid' o 'España' nunca cambia al decir 'en Madrid / en España'. En ruso cambia la terminación del sustantivo: Мадри́д → в Мадри́де, Испа́ния → в Испа́нии.",
                    tableHeaders = listOf("Nominativo", "Regla Prepositivo", "Ejemplo con в / на"),
                    tableRows = listOf(
                        GrammarTableRow("Masculino (cons.)", "+ -е", "дом → в до́ме, Мадри́д → в Мадри́де"),
                        GrammarTableRow("Femenino (-а / -я)", "-а/-я → -е", "Москва́ → в Москве́, рабо́та → на рабо́те"),
                        GrammarTableRow("Neutro (-о)", "-о → -е", "окно́ → на окне́"),
                        GrammarTableRow("-ия / -ие / -ий / f. -ь", "→ -и", "Испа́ния → в Испа́нии, Росси́я → в Росси́и")
                    ),
                    sourceIds = a1GramRefs + ReferenceRegistry.RUSSIAN_FOR_FREE
                ),
                GrammarConcept(
                    id = "g7_v_vs_na",
                    title = "¿Cuándo usar «в» y cuándo «на»?",
                    summaryEs = "Usa 'в' para espacios cerrados, edificios, ciudades y países (в до́ме, в шко́ле, в Росси́и). Usa 'на' para superficies, espacios abiertos, eventos y algunas palabras fijas (на столе́, на у́лице, на рабо́те, на концерте).",
                    spanishContrastTip = "Memoriza especialmente 'на рабо́те' (en el trabajo) y 'на у́лице' (en la calle), porque en español ambos se dicen simplemente 'en'.",
                    tableHeaders = listOf("Con «в»", "Con «на»", "Significado"),
                    tableRows = listOf(
                        GrammarTableRow("в го́роде", "на у́лице", "en la ciudad / en la calle"),
                        GrammarTableRow("в шко́ле", "на рабо́те", "en la escuela / en el trabajo"),
                        GrammarTableRow("в Испа́нии", "на вокза́ле", "en España / en la estación")
                    ),
                    sourceIds = a1GramRefs
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v7_gde", unitId = "u7_prepositional_case",
                    russianStressed = "где", russianPlain = "где",
                    transliterationEs = "gdie", ipa = "[ɡdʲe]",
                    spanish = "¿dónde?", partOfSpeech = PartOfSpeech.PRONOUN,
                    exampleRuStressed = "Где ты рабо́таешь?", exampleRuPlain = "Где ты работаешь?",
                    exampleEs = "¿Dónde trabajas?",
                    grammarNote = "Siempre pide respuesta en caso Prepositivo (ubicación estática).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v7_rabota", unitId = "u7_prepositional_case",
                    russianStressed = "рабо́та", russianPlain = "работа",
                    transliterationEs = "rabóta", ipa = "[rɐˈbotə]",
                    spanish = "trabajo", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Я сейчас на рабо́те.", exampleRuPlain = "Я сейчас на работе.",
                    exampleEs = "Ahora estoy en el trabajo.",
                    grammarNote = "Femenino (-а). Prepositivo con 'на': на рабо́те.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v7_ulitsa", unitId = "u7_prepositional_case",
                    russianStressed = "у́лица", russianPlain = "улица",
                    transliterationEs = "úlitsa", ipa = "[ˈulʲɪtsə]",
                    spanish = "calle", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Мы на у́лице.", exampleRuPlain = "Мы на улице.",
                    exampleEs = "Estamos en la calle.",
                    grammarNote = "Usa la preposición 'на': на у́лице.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v7_ispaniya", unitId = "u7_prepositional_case",
                    russianStressed = "Испа́ния", russianPlain = "Испания",
                    transliterationEs = "Ispániya", ipa = "[ɪˈspanʲɪjə]",
                    spanish = "España", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Я живу́ в Испа́нии.", exampleRuPlain = "Я живу в Испании.",
                    exampleEs = "Vivo en España.",
                    grammarNote = "Acaba en -ия → prepositivo en -ии: в Испа́нии.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v7_rossiya", unitId = "u7_prepositional_case",
                    russianStressed = "Росси́я", russianPlain = "Россия",
                    transliterationEs = "Rasíya", ipa = "[rɐˈsʲijə]",
                    spanish = "Rusia", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Она́ живёт в Росси́и.", exampleRuPlain = "Она живёт в России.",
                    exampleEs = "Ella vive en Rusia.",
                    grammarNote = "Acaba en -ия → prepositivo en -ии: в Росси́и.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v7_moskva", unitId = "u7_prepositional_case",
                    russianStressed = "Москва́", russianPlain = "Москва",
                    transliterationEs = "Maskvá", ipa = "[mɐskˈva]",
                    spanish = "Moscú", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Мой друг в Москве́.", exampleRuPlain = "Мой друг в Москве.",
                    exampleEs = "Mi amigo está en Moscú.",
                    grammarNote = "Femenino (-а) → prepositivo: в Москве́.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v7_stol", unitId = "u7_prepositional_case",
                    russianStressed = "стол", russianPlain = "стол",
                    transliterationEs = "stol", ipa = "[stoɫ]",
                    spanish = "mesa", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Кни́га на столе́.", exampleRuPlain = "Книга на столе.",
                    exampleEs = "El libro está sobre la mesa.",
                    grammarNote = "Masculino → prepositivo: на столе́ (sobre la mesa).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v7_magazin", unitId = "u7_prepositional_case",
                    russianStressed = "магази́н", russianPlain = "магазин",
                    transliterationEs = "magazín", ipa = "[məɡɐˈzʲin]",
                    spanish = "tienda", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Ма́ма в магази́не.", exampleRuPlain = "Мама в магазине.",
                    exampleEs = "Mamá está en la tienda.",
                    grammarNote = "Falso amigo léxico con el inglés 'magazine': en ruso significa 'tienda'.",
                    sourceIds = a1LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc7_1", unitId = "u7_prepositional_case",
                    promptEs = "Declina 'Испа́ния' en caso Prepositivo: «Vivo en España».",
                    russianTemplate = "Я живу́ в ___.",
                    correctAnswer = "Испа́нии",
                    acceptedAnswers = listOf("Испании"),
                    distractors = listOf("Испа́ния", "Испа́ние", "Испа́нию"),
                    explanationEs = "Los sustantivos femeninos terminados en -ия forman el prepositivo en -ии: в Испа́нии.",
                    audioPhraseRu = "Я живу в Испании.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc7_2", unitId = "u7_prepositional_case",
                    promptEs = "Declina 'Москва́' en caso Prepositivo: «Mi amigo vive en Moscú».",
                    russianTemplate = "Мой друг живёт в ___.",
                    correctAnswer = "Москве́",
                    acceptedAnswers = listOf("Москве"),
                    distractors = listOf("Москва́", "Москву́", "Москвы́"),
                    explanationEs = "'Москва́' termina en -а → cambia a -е en prepositivo: в Москве́.",
                    audioPhraseRu = "Мой друг живёт в Москве.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc7_3", unitId = "u7_prepositional_case",
                    promptEs = "Elige la preposición y forma correctas para «en el trabajo»:",
                    russianTemplate = "Я сейчас ___.",
                    correctAnswer = "на рабо́те",
                    acceptedAnswers = listOf("на работе"),
                    distractors = listOf("в рабо́та", "на рабо́ту", "в рабо́ты"),
                    explanationEs = "'Рабо́та' siempre usa la preposición 'на' y en prepositivo toma -е: на рабо́те.",
                    audioPhraseRu = "Я сейчас на работе.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc7_4", unitId = "u7_prepositional_case",
                    promptEs = "Completa «El libro está sobre la mesa» (стол):",
                    russianTemplate = "Кни́га на ___.",
                    correctAnswer = "столе́",
                    acceptedAnswers = listOf("столе"),
                    distractors = listOf("стол", "стола́", "столу́"),
                    explanationEs = "Masculino acabado en consonante + -е en prepositivo: на столе́.",
                    audioPhraseRu = "Книга на столе.",
                    sourceIds = a1GramRefs
                )
            ),
            sourceIds = a1GramRefs + ReferenceRegistry.RUSSIAN_FOR_FREE
        ),

        // ============================================================
        // UNIDAD 8: Caso Acusativo (Objeto Directo y Dirección) y Comida (A1)
        // ============================================================
        LearningUnit(
            id = "u8_accusative_case",
            order = 8,
            title = "Caso Acusativo: Objeto y Destino",
            subtitle = "Qué comes, qué lees y adónde vas (Куда́?)",
            level = CefrLevel.A1,
            estimatedMinutes = 15,
            learningGoals = listOf(
                "Formar el objeto directo en femenino (-а → -у, -я → -ю).",
                "Distinguir que los sustantivos masculinos inanimados y neutros NO cambian en acusativo.",
                "Contrastar ubicación estática (Где? + Prepositivo) frente a dirección (Куда́? + Acusativo)."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g8_acc_direct_object",
                    title = "El Caso Acusativo (Вини́тельный паде́ж)",
                    summaryEs = "Indica el objeto directo de verbos como 'чита́ть' (leer), 'люби́ть' (amar), 'пить' (beber), 'есть' (comer), 'ви́деть' (ver). En singular, los sustantivos femeninos en -а/-я cambian a -у/-ю; los masculinos inanimados y neutros quedan igual.",
                    spanishContrastTip = "Si dices «Я чита́ю кни́га» suena incorrecto para un ruso porque ambos parecen sujetos. Al cambiar a «Я чита́ю кни́гу», queda clarísimo que 'кни́гу' es el objeto directo.",
                    tableHeaders = listOf("Tipo de sustantivo", "Nominativo", "Acusativo (¿Qué? / ¿A quién?)"),
                    tableRows = listOf(
                        GrammarTableRow("Femenino -а → -у", "вода́, кни́га", "Я пью во́ду. Я чита́ю кни́гу."),
                        GrammarTableRow("Femenino -я → -ю", "Испа́ния, пе́сня", "Я люблю́ Испа́нию."),
                        GrammarTableRow("Masc. inanimado (=)", "чай, хлеб, суп", "Я люблю́ чай и хлеб."),
                        GrammarTableRow("Neutro (=)", "письмо́, я́блоко", "Я пишу́ письмо́.")
                    ),
                    sourceIds = a1GramRefs + ReferenceRegistry.OPEN_RUSSIAN
                ),
                GrammarConcept(
                    id = "g8_gde_vs_kuda",
                    title = "Где? (Prepositivo) vs. Куда́? (Acusativo)",
                    summaryEs = "Con 'в' y 'на', el caso distingue reposo de movimiento: 'Я в Москве́' (estoy en Moscú, Prepositivo) vs. 'Я е́ду в Москву́' (voy a Moscú, Acusativo).",
                    spanishContrastTip = "En español cambiamos la preposición ('en' vs 'a'). En ruso se mantiene 'в/на' y cambia la terminación del sustantivo.",
                    tableHeaders = listOf("Reposo (Где? + Prep.)", "Movimiento (Куда́? + Acus.)", "Traducción"),
                    tableRows = listOf(
                        GrammarTableRow("в шко́ле", "в шко́лу", "en la escuela / a la escuela"),
                        GrammarTableRow("на рабо́те", "на рабо́ту", "en el trabajo / al trabajo"),
                        GrammarTableRow("в Москве́", "в Москву́", "en Moscú / a Moscú")
                    ),
                    sourceIds = a1GramRefs
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v8_pit", unitId = "u8_accusative_case",
                    russianStressed = "пить", russianPlain = "пить",
                    transliterationEs = "pit'", ipa = "[pʲitʲ]",
                    spanish = "beber", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я пью во́ду.", exampleRuPlain = "Я пью воду.",
                    exampleEs = "Bebo agua.",
                    grammarNote = "Presente: пью, пьёшь, пьёт, пьём, пьёте, пьют.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v8_kofe", unitId = "u8_accusative_case",
                    russianStressed = "ко́фе", russianPlain = "кофе",
                    transliterationEs = "kófe", ipa = "[ˈkofʲe]",
                    spanish = "café", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "У́тром я пью ко́фе.", exampleRuPlain = "Утром я пью кофе.",
                    exampleEs = "Por la mañana bebo café.",
                    grammarNote = "Sustantivo indeclinable (nunca cambia su forma) y tradicionalmente masculino (чёрный ко́фе).",
                    sourceIds = a1LexRefs + ReferenceRegistry.GRAMOTA_RU
                ),
                VocabItem(
                    id = "v8_muzyka", unitId = "u8_accusative_case",
                    russianStressed = "му́зыка", russianPlain = "музыка",
                    transliterationEs = "múzyka", ipa = "[ˈmuzɨkə]",
                    spanish = "música", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Я слу́шаю му́зыку.", exampleRuPlain = "Я слушаю музыку.",
                    exampleEs = "Escucho música.",
                    grammarNote = "Femenino (-а) → acusativo: му́зыку.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v8_pisat", unitId = "u8_accusative_case",
                    russianStressed = "писа́ть", russianPlain = "писать",
                    transliterationEs = "pisát'", ipa = "[pʲɪˈsatʲ]",
                    spanish = "escribir", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я пишу́ письмо́.", exampleRuPlain = "Я пишу письмо.",
                    exampleEs = "Escribo una carta.",
                    grammarNote = "1ª conj. con mutación с → ш: пишу́, пи́шешь, пи́шет, пи́шут.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v8_yabloko", unitId = "u8_accusative_case",
                    russianStressed = "я́блоко", russianPlain = "яблоко",
                    transliterationEs = "yáblaka", ipa = "[ˈjabɫəkə]",
                    spanish = "manzana", partOfSpeech = PartOfSpeech.NOUN_N,
                    exampleRuStressed = "Я ем я́блоко.", exampleRuPlain = "Я ем яблоко.",
                    exampleEs = "Como una manzana.",
                    grammarNote = "Neutro (-о) → igual en acusativo (я́блоко). Plural: я́блоки.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v8_idti", unitId = "u8_accusative_case",
                    russianStressed = "идти́", russianPlain = "идти",
                    transliterationEs = "ittí", ipa = "[ɪˈtʲːi]",
                    spanish = "ir (a pie, ahora)", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я иду́ на рабо́ту.", exampleRuPlain = "Я иду на работу.",
                    exampleEs = "Voy al trabajo (a pie).",
                    grammarNote = "Presente: иду́, идёшь, идёт, идём, идёте, иду́т. Rige acusativo con в/на.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v8_gazeta", unitId = "u8_accusative_case",
                    russianStressed = "газе́та", russianPlain = "газета",
                    transliterationEs = "gaziéta", ipa = "[ɡɐˈzʲetə]",
                    spanish = "periódico", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Он чита́ет газе́ту.", exampleRuPlain = "Он читает газету.",
                    exampleEs = "Él lee el periódico.",
                    grammarNote = "Femenino (-а) → acusativo: газе́ту.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v8_kuda", unitId = "u8_accusative_case",
                    russianStressed = "куда́", russianPlain = "куда",
                    transliterationEs = "kudá", ipa = "[kʊˈda]",
                    spanish = "¿adónde?", partOfSpeech = PartOfSpeech.PRONOUN,
                    exampleRuStressed = "Куда́ ты идёшь?", exampleRuPlain = "Куда ты идёшь?",
                    exampleEs = "¿Adónde vas?",
                    grammarNote = "Pide dirección en caso Acusativo (в шко́лу, на рабо́ту).",
                    sourceIds = a1LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc8_1", unitId = "u8_accusative_case",
                    promptEs = "Pon 'вода́' (agua) en Acusativo: «Yo bebo agua».",
                    russianTemplate = "Я пью ___.",
                    correctAnswer = "во́ду",
                    acceptedAnswers = listOf("воду"),
                    distractors = listOf("вода́", "воде́", "воды́"),
                    explanationEs = "'Вода́' es femenino en -а → cambia a -у en acusativo (con salto de acento: во́ду).",
                    audioPhraseRu = "Я пью воду.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc8_2", unitId = "u8_accusative_case",
                    promptEs = "Indica dirección (Куда́?): «Voy a la escuela (шко́ла)».",
                    russianTemplate = "Я иду́ в ___.",
                    correctAnswer = "шко́лу",
                    acceptedAnswers = listOf("школу"),
                    distractors = listOf("шко́ле", "шко́ла", "шко́лы"),
                    explanationEs = "Movimiento hacia un destino (Куда́?) usa 'в' + Acusativo: в шко́лу.",
                    audioPhraseRu = "Я иду в школу.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc8_3", unitId = "u8_accusative_case",
                    promptEs = "Completa «Él lee el periódico (газе́та)»:",
                    russianTemplate = "Он чита́ет ___.",
                    correctAnswer = "газе́ту",
                    acceptedAnswers = listOf("газету"),
                    distractors = listOf("газе́та", "газе́те", "газе́ты"),
                    explanationEs = "Objeto directo femenino en -а → terminación -у: газе́ту.",
                    audioPhraseRu = "Он читает газету.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc8_4", unitId = "u8_accusative_case",
                    promptEs = "Completa «Amo España (Испа́ния)»:",
                    russianTemplate = "Я люблю́ ___.",
                    correctAnswer = "Испа́нию",
                    acceptedAnswers = listOf("Испанию"),
                    distractors = listOf("Испа́нии", "Испа́ния", "Испа́ние"),
                    explanationEs = "Los sustantivos femeninos terminados en -я cambian a -ю en acusativo: Испа́нию.",
                    audioPhraseRu = "Я люблю Испанию.",
                    sourceIds = a1GramRefs
                )
            ),
            sourceIds = a1GramRefs + ReferenceRegistry.TATOEBA
        ),

        // ============================================================
        // UNIDAD 9: Caso Genitivo (Posesión, Negación y Números) (A1)
        // ============================================================
        LearningUnit(
            id = "u9_genitive_numbers",
            order = 9,
            title = "Caso Genitivo y Números",
            subtitle = "«У меня́ есть / нет...», ausencia y números básicos 1–10",
            level = CefrLevel.A1,
            estimatedMinutes = 16,
            learningGoals = listOf(
                "Expresar posesión en ruso con «У меня́ есть...» (Tengo...).",
                "Expresar ausencia con «нет + Genitivo» (У меня́ нет вре́мени / кни́ги).",
                "Contar del 1 al 10 y reconocer las terminaciones del genitivo singular."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g9_possession",
                    title = "Cómo decir «tener» y «no tener» en ruso",
                    summaryEs = "Para expresar posesión, el ruso casi siempre usa la construcción «У + [persona en genitivo] + есть + [objeto en nominativo]». Al negar, 'есть' se sustituye por 'нет' y el objeto pasa OBLIGATORIAMENTE a caso Genitivo.",
                    spanishContrastTip = "Piensa literalmente: 'У меня́ есть брат' = 'Junto a mí hay un hermano' (Tengo un hermano). 'У меня́ нет бра́та' = 'Junto a mí no hay de-hermano' (No tengo hermano).",
                    tableHeaders = listOf("Afirmativo (Nominativo)", "Negativo (нет + Genitivo)", "Significado"),
                    tableRows = listOf(
                        GrammarTableRow("У меня́ есть брат.", "У меня́ нет бра́та.", "Tengo / No tengo hermano."),
                        GrammarTableRow("У меня́ есть кни́га.", "У меня́ нет кни́ги.", "Tengo / No tengo libro."),
                        GrammarTableRow("У тебя́ есть вре́мя?", "У меня́ нет вре́мени.", "¿Tienes tiempo? / No tengo tiempo.")
                    ),
                    sourceIds = a1GramRefs
                ),
                GrammarConcept(
                    id = "g9_gen_endings",
                    title = "Terminaciones del Genitivo Singular (Роди́тельный паде́ж)",
                    summaryEs = "Masculino y neutro añaden '-а' (duro) o '-я' (blando). Femenino cambia '-а' a '-ы' (o '-и' tras las 7 letras г, к, х, ж, ч, ш, щ) y '-я / -ь' a '-и'.",
                    spanishContrastTip = "El genitivo también se usa después de los números 2, 3 y 4 (два бра́та, две кни́ги) y para expresar 'de' (дом бра́та = la casa del hermano).",
                    tableHeaders = listOf("Género", "Nominativo → Genitivo", "Ejemplo con «нет»"),
                    tableRows = listOf(
                        GrammarTableRow("Masc. (cons. / -й)", "+ -а / -я", "нет хле́ба, нет ча́я"),
                        GrammarTableRow("Neutro (-о / -е)", "-о→-а, -е→-я", "нет окна́, нет мо́ря"),
                        GrammarTableRow("Fem. (-а)", "-а → -ы (-и tras 7 letras)", "нет воды́, нет кни́ги"),
                        GrammarTableRow("Fem. (-я / -ь)", "-я/-ь → -и", "нет семьи́, нет но́чи")
                    ),
                    sourceIds = a1GramRefs + ReferenceRegistry.GRAMOTA_RU
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v9_u_menya_est", unitId = "u9_genitive_numbers",
                    russianStressed = "у меня́ есть", russianPlain = "у меня есть",
                    transliterationEs = "u meniá yest'", ipa = "[ʊ mʲɪˈnʲa jesʲtʲ]",
                    spanish = "tengo (lit. junto a mí hay)", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "У меня́ есть кот.", exampleRuPlain = "У меня есть кот.",
                    exampleEs = "Tengo un gato.",
                    grammarNote = "Con otras personas: у тебя́ (tienes), у него́ (él tiene), у неё (ella tiene), у нас (tenemos).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v9_vremya", unitId = "u9_genitive_numbers",
                    russianStressed = "вре́мя", russianPlain = "время",
                    transliterationEs = "vriémia", ipa = "[ˈvrʲemʲə]",
                    spanish = "tiempo", partOfSpeech = PartOfSpeech.NOUN_N,
                    exampleRuStressed = "У меня́ нет вре́мени.", exampleRuPlain = "У меня нет времени.",
                    exampleEs = "No tengo tiempo.",
                    grammarNote = "Neutro en -мя. Genitivo irregular muy frecuente: вре́мени.",
                    sourceIds = a1LexRefs + ReferenceRegistry.GRAMOTA_RU
                ),
                VocabItem(
                    id = "v9_odin", unitId = "u9_genitive_numbers",
                    russianStressed = "оди́н / одна́ / одно́", russianPlain = "один",
                    transliterationEs = "adín / adná / adnó", ipa = "[ɐˈdʲin]",
                    spanish = "uno / una", partOfSpeech = PartOfSpeech.NUMBER,
                    exampleRuStressed = "Оди́н дом, одна́ кни́га.", exampleRuPlain = "Один дом, одна книга.",
                    exampleEs = "Una casa, un libro.",
                    grammarNote = "'1' concuerda en género: оди́н (m.), одна́ (f.), одно́ (n.).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v9_dva", unitId = "u9_genitive_numbers",
                    russianStressed = "два / две", russianPlain = "два",
                    transliterationEs = "dva / dvie", ipa = "[dva]",
                    spanish = "dos", partOfSpeech = PartOfSpeech.NUMBER,
                    exampleRuStressed = "Два бра́та и две сестры́.", exampleRuPlain = "Два брата и две сестры.",
                    exampleEs = "Dos hermanos y dos hermanas.",
                    grammarNote = "'два' (m./n.) y 'две' (f.) rigen Genitivo singular.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v9_tri", unitId = "u9_genitive_numbers",
                    russianStressed = "три", russianPlain = "три",
                    transliterationEs = "tri", ipa = "[trʲi]",
                    spanish = "tres", partOfSpeech = PartOfSpeech.NUMBER,
                    exampleRuStressed = "Три кни́ги.", exampleRuPlain = "Три книги.",
                    exampleEs = "Tres libros.",
                    grammarNote = "Rige Genitivo singular (2, 3, 4 + gen. sing.).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v9_chetyre", unitId = "u9_genitive_numbers",
                    russianStressed = "четы́ре", russianPlain = "четыре",
                    transliterationEs = "chitýrie", ipa = "[tɕɪˈtɨrʲe]",
                    spanish = "cuatro", partOfSpeech = PartOfSpeech.NUMBER,
                    exampleRuStressed = "Четы́ре дня.", exampleRuPlain = "Четыре дня.",
                    exampleEs = "Cuatro días.",
                    grammarNote = "Rige Genitivo singular.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v9_pyat", unitId = "u9_genitive_numbers",
                    russianStressed = "пять", russianPlain = "пять",
                    transliterationEs = "piat'", ipa = "[pʲætʲ]",
                    spanish = "cinco", partOfSpeech = PartOfSpeech.NUMBER,
                    exampleRuStressed = "Пять мину́т.", exampleRuPlain = "Пять минут.",
                    exampleEs = "Cinco minutos.",
                    grammarNote = "Del 5 al 20 los números rigen Genitivo plural.",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v9_desyat", unitId = "u9_genitive_numbers",
                    russianStressed = "де́сять", russianPlain = "десять",
                    transliterationEs = "diésiat'", ipa = "[ˈdʲesʲɪtʲ]",
                    spanish = "diez", partOfSpeech = PartOfSpeech.NUMBER,
                    exampleRuStressed = "Де́сять рубле́й.", exampleRuPlain = "Десять рублей.",
                    exampleEs = "Diez rublos.",
                    grammarNote = "6 шесть, 7 семь, 8 во́семь, 9 де́вять, 10 де́сять.",
                    sourceIds = a1LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc9_1", unitId = "u9_genitive_numbers",
                    promptEs = "Niega la posesión usando Genitivo: «No tengo libro (кни́га)».",
                    russianTemplate = "У меня́ нет ___.",
                    correctAnswer = "кни́ги",
                    acceptedAnswers = listOf("книги"),
                    distractors = listOf("кни́га", "кни́гу", "кни́ге"),
                    explanationEs = "'нет' exige caso Genitivo. 'Кни́га' → 'кни́ги' (regla de las 7 letras tras 'г').",
                    audioPhraseRu = "У меня нет книги.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc9_2", unitId = "u9_genitive_numbers",
                    promptEs = "Completa «No tengo hermano (брат)»:",
                    russianTemplate = "У меня́ нет ___.",
                    correctAnswer = "бра́та",
                    acceptedAnswers = listOf("брата"),
                    distractors = listOf("брат", "бра́те", "бра́ты"),
                    explanationEs = "Los sustantivos masculinos acabados en consonante añaden '-а' en Genitivo singular.",
                    audioPhraseRu = "У меня нет брата.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc9_3", unitId = "u9_genitive_numbers",
                    promptEs = "Completa la frase muy común «No tengo tiempo (вре́мя)»:",
                    russianTemplate = "У меня́ нет ___.",
                    correctAnswer = "вре́мени",
                    acceptedAnswers = listOf("времени"),
                    distractors = listOf("вре́мя", "вре́ме", "вре́мю"),
                    explanationEs = "'Вре́мя' tiene un genitivo irregular imprescindible en A1: вре́мени.",
                    audioPhraseRu = "У меня нет времени.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc9_4", unitId = "u9_genitive_numbers",
                    promptEs = "Elige la forma correcta de «dos hermanas» (сестра́ es femenino):",
                    russianTemplate = "___ сестры́",
                    correctAnswer = "две",
                    distractors = listOf("два", "оди́н", "одно́"),
                    explanationEs = "Con sustantivos femeninos se usa 'две' (+ genitivo singular): две сестры́.",
                    audioPhraseRu = "две сестры",
                    sourceIds = a1GramRefs
                )
            ),
            sourceIds = a1GramRefs + ReferenceRegistry.PUSHKIN_TORFL
        ),

        // ============================================================
        // UNIDAD 10: Pasado, Futuro y Aspecto Verbal Básico (A1+)
        // ============================================================
        LearningUnit(
            id = "u10_past_future_aspect",
            order = 10,
            title = "Pasado, Futuro y Aspecto",
            subtitle = "Habla del ayer y del mañana con los pares imperfectivo/perfectivo",
            level = CefrLevel.A1_PLUS,
            estimatedMinutes = 16,
            learningGoals = listOf(
                "Formar el tiempo pasado ruso según el género/número del sujeto (-л, -ла, -ло, -ли).",
                "Construir el futuro compuesto con «быть» (бу́ду + infinitivo imperfectivo).",
                "Comprender la idea central del aspecto verbal (imperfectivo = proceso vs. perfectivo = resultado)."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g10_past_tense",
                    title = "El Pasado Ruso: ¡más sencillo que el español!",
                    summaryEs = "El pasado NO se conjuga por persona (yo/tú/él), sino únicamente por género y número del sujeto. Se quita '-ть' del infinitivo y se añade: -л (masculino), -ла (femenino), -ло (neutro) o -ли (plural).",
                    spanishContrastTip = "Si eres hombre dices «Я чита́л» (yo leía/leí); si eres mujer dices «Я чита́ла». Tanto 'ты' como 'он' usan 'чита́л' si se refieren a un hombre.",
                    tableHeaders = listOf("Sujeto", "Terminación", "чита́ть (leer) / быть (estar)"),
                    tableRows = listOf(
                        GrammarTableRow("Masculino (я/ты/он)", "-л", "чита́л / был"),
                        GrammarTableRow("Femenino (я/ты/она́)", "-ла", "чита́ла / была́"),
                        GrammarTableRow("Neutro (оно́)", "-ло", "чита́ло / бы́ло"),
                        GrammarTableRow("Plural (мы/вы/они́)", "-ли", "чита́ли / бы́ли")
                    ),
                    sourceIds = a1GramRefs
                ),
                GrammarConcept(
                    id = "g10_future_aspect",
                    title = "Futuro y Aspecto Verbal (Imperfectivo vs. Perfectivo)",
                    summaryEs = "Casi cada verbo ruso viene en pareja: Imperfectivo (proceso, hábito, acción en curso: чита́ть, де́лать) y Perfectivo (acción completada con resultado: прочита́ть, сде́лать). El futuro imperfectivo usa «бу́ду + infinitivo»; el perfectivo se conjuga directamente con sentido futuro.",
                    spanishContrastTip = "Para hispanohablantes es muy intuitivo compararlo con 'leía' (proceso → imperfectivo 'чита́л') vs. 'leí / terminé de leer' (resultado → perfectivo 'прочита́л').",
                    tableHeaders = listOf("Tiempo", "Imperfectivo (proceso)", "Perfectivo (resultado)"),
                    tableRows = listOf(
                        GrammarTableRow("Pasado", "Я чита́л кни́гу (estaba leyendo)", "Я прочита́л кни́гу (la terminé)"),
                        GrammarTableRow("Presente", "Я чита́ю (leo ahora)", "(No tiene presente)"),
                        GrammarTableRow("Futuro", "Я бу́ду чита́ть (estaré leyendo)", "Я прочита́ю (la leeré entera)")
                    ),
                    sourceIds = a1GramRefs + ReferenceRegistry.OPEN_RUSSIAN
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v10_vchera", unitId = "u10_past_future_aspect",
                    russianStressed = "вчера́", russianPlain = "вчера",
                    transliterationEs = "fcherá", ipa = "[ftɕɪˈra]",
                    spanish = "ayer", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Вчера́ я рабо́тал.", exampleRuPlain = "Вчера я работал.",
                    exampleEs = "Ayer trabajé / estuve trabajando.",
                    grammarNote = "Asimilación sonora: 'в' ante 'ч' sorda suena como [f].",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v10_segodnya", unitId = "u10_past_future_aspect",
                    russianStressed = "сего́дня", russianPlain = "сегодня",
                    transliterationEs = "sivódnia", ipa = "[sʲɪˈvodʲnʲə]",
                    spanish = "hoy", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Сего́дня я учу́ ру́сский язы́к.", exampleRuPlain = "Сегодня я учу русский язык.",
                    exampleEs = "Hoy estudio idioma ruso.",
                    grammarNote = "¡Pronunciación clave! La 'г' en 'сего́дня' se pronuncia como 'в' ([v]): sivódnia.",
                    sourceIds = a1LexRefs + ReferenceRegistry.WIKTIONARY_PRON
                ),
                VocabItem(
                    id = "v10_zavtra", unitId = "u10_past_future_aspect",
                    russianStressed = "за́втра", russianPlain = "завтра",
                    transliterationEs = "záftra", ipa = "[ˈzaftrə]",
                    spanish = "mañana (día siguiente)", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "За́втра я бу́ду чита́ть.", exampleRuPlain = "Завтра я буду читать.",
                    exampleEs = "Mañana voy a leer.",
                    grammarNote = "La 'в' ante 'т' suena [f]. No confundir con 'у́тро' (la mañana).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v10_byt", unitId = "u10_past_future_aspect",
                    russianStressed = "быть", russianPlain = "быть",
                    transliterationEs = "byt'", ipa = "[bɨtʲ]",
                    spanish = "ser / estar", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Вчера́ я был до́ма.", exampleRuPlain = "Вчера я был дома.",
                    exampleEs = "Ayer estuve en casa.",
                    grammarNote = "Aunque se omite en presente, SIEMPRE se usa en pasado (был/была́/бы́ли) y futuro (бу́ду/бу́дешь).",
                    sourceIds = a1LexRefs
                ),
                VocabItem(
                    id = "v10_delat", unitId = "u10_past_future_aspect",
                    russianStressed = "де́лать / сде́лать", russianPlain = "делать",
                    transliterationEs = "diélat' / sdiélat'", ipa = "[ˈdʲeɫətʲ]",
                    spanish = "hacer (impf. / perf.)", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я сде́лал э́то!", exampleRuPlain = "Я сделал это!",
                    exampleEs = "¡Lo hice (lo completé)!",
                    grammarNote = "Par aspectual clásico: де́лать (imperfectivo) / сде́лать (perfectivo).",
                    sourceIds = a1LexRefs + ReferenceRegistry.OPEN_RUSSIAN
                ),
                VocabItem(
                    id = "v10_prochitat", unitId = "u10_past_future_aspect",
                    russianStressed = "прочита́ть", russianPlain = "прочитать",
                    transliterationEs = "prachitát'", ipa = "[prətɕɪˈtatʲ]",
                    spanish = "leer por completo (perf.)", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Она́ прочита́ла кни́гу.", exampleRuPlain = "Она прочитала книгу.",
                    exampleEs = "Ella terminó de leer el libro.",
                    grammarNote = "Pareja perfectiva de 'чита́ть'. Futuro: прочита́ю (leeré por completo).",
                    sourceIds = a1LexRefs + ReferenceRegistry.OPEN_RUSSIAN
                ),
                VocabItem(
                    id = "v10_uchit", unitId = "u10_past_future_aspect",
                    russianStressed = "учи́ть", russianPlain = "учить",
                    transliterationEs = "uchít'", ipa = "[ʊˈtɕitʲ]",
                    spanish = "estudiar / aprender / enseñar", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Мы у́чим ру́сский язы́к.", exampleRuPlain = "Мы учим русский язык.",
                    exampleEs = "Estudiamos lengua rusa.",
                    grammarNote = "2ª conj.: учу́, у́чишь, у́чит, у́чим, у́чите, у́чат (regla de 8 letras: у/а tras ч).",
                    sourceIds = a1LexRefs + ReferenceRegistry.GRAMOTA_RU
                ),
                VocabItem(
                    id = "v10_yazyk", unitId = "u10_past_future_aspect",
                    russianStressed = "язы́к", russianPlain = "язык",
                    transliterationEs = "yazýk", ipa = "[jɪˈzɨk]",
                    spanish = "idioma / lengua", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Ру́сский язы́к о́чень интере́сный.", exampleRuPlain = "Русский язык очень интересный.",
                    exampleEs = "El idioma ruso es muy interesante.",
                    grammarNote = "Masculino. También significa 'lengua' anatómica, igual que en español.",
                    sourceIds = a1LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc10_1", unitId = "u10_past_future_aspect",
                    promptEs = "Forma el pasado femenino de 'чита́ть': «Ayer ella estuvo leyendo».",
                    russianTemplate = "Вчера́ она́ ___ кни́гу.",
                    correctAnswer = "чита́ла",
                    acceptedAnswers = listOf("читала"),
                    distractors = listOf("чита́л", "чита́ли", "чита́ет"),
                    explanationEs = "En pasado ruso el verbo concuerda en género con el sujeto: она́ (femenino) → -ла (чита́ла).",
                    audioPhraseRu = "Вчера она читала книгу.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc10_2", unitId = "u10_past_future_aspect",
                    promptEs = "Forma el futuro compuesto imperfectivo: «Mañana voy a trabajar».",
                    russianTemplate = "За́втра я ___ рабо́тать.",
                    correctAnswer = "бу́ду",
                    acceptedAnswers = listOf("буду"),
                    distractors = listOf("был", "бу́дет", "бу́дут"),
                    explanationEs = "Futuro imperfectivo = 'быть' conjugado (я бу́ду) + infinitivo imperfectivo (рабо́тать).",
                    audioPhraseRu = "Завтра я буду работать.",
                    sourceIds = a1GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc10_3", unitId = "u10_past_future_aspect",
                    promptEs = "Quieres enfatizar que TERMINASTE de leer el libro ayer. ¿Qué verbo eliges?",
                    russianTemplate = "Вчера́ я ___ э́ту кни́гу.",
                    correctAnswer = "прочита́л",
                    acceptedAnswers = listOf("прочитал", "прочитала", "прочита́ла"),
                    distractors = listOf("чита́ю", "бу́ду чита́ть", "чита́ть"),
                    explanationEs = "El aspecto perfectivo ('прочита́ть') expresa una acción completada con resultado final.",
                    audioPhraseRu = "Вчера я прочитал эту книгу.",
                    sourceIds = a1GramRefs + ReferenceRegistry.OPEN_RUSSIAN
                ),
                GrammarChallengeSpec(
                    id = "gc10_4", unitId = "u10_past_future_aspect",
                    promptEs = "¿Cómo se pronuncia la letra 'г' en la palabra 'сего́дня' (hoy)?",
                    russianTemplate = "сего́дня → [sʲɪˈ___odʲnʲə]",
                    correctAnswer = "Como una 'v' [v] (sivódnia)",
                    distractors = listOf("Como una 'g' de gato", "Como una 'k'", "Es muda"),
                    explanationEs = "Por evolución histórica del genitivo masculino (-ого/-его), la 'г' en 'сего́дня' suena siempre [v].",
                    audioPhraseRu = "сегодня",
                    sourceIds = listOf(ReferenceRegistry.WIKTIONARY_PRON, ReferenceRegistry.GRAMOTA_RU)
                )
            ),
            sourceIds = a1GramRefs + ReferenceRegistry.PUSHKIN_TORFL
        )
    )
}
