package com.bechma.aprendiendoruso.data.curriculum

import com.bechma.aprendiendoruso.data.model.CefrLevel
import com.bechma.aprendiendoruso.data.model.GrammarChallengeSpec
import com.bechma.aprendiendoruso.data.model.GrammarConcept
import com.bechma.aprendiendoruso.data.model.GrammarTableRow
import com.bechma.aprendiendoruso.data.model.LearningUnit
import com.bechma.aprendiendoruso.data.model.PartOfSpeech
import com.bechma.aprendiendoruso.data.model.VocabItem

/**
 * Unidades 11 a 13 (Nivel A2 · ТБУ):
 * Caso Dativo, Caso Instrumental, Verbos de Movimiento y Mapa Maestro de los 6 Casos Rusos.
 */
object CurriculumUnitsPart3 {

    private val a2LexRefs = listOf(
        ReferenceRegistry.PUSHKIN_TORFL,
        ReferenceRegistry.OPEN_RUSSIAN,
        ReferenceRegistry.GRAMOTA_RU,
        ReferenceRegistry.TATOEBA
    )

    private val a2GramRefs = listOf(
        ReferenceRegistry.PUSHKIN_TORFL,
        ReferenceRegistry.WIKIPEDIA_GRAMMAR,
        ReferenceRegistry.WIKIBOOKS_ES,
        ReferenceRegistry.GRAMOTA_RU,
        ReferenceRegistry.OPEN_RUSSIAN
    )

    val units: List<LearningUnit> = listOf(
        // ============================================================
        // UNIDAD 11: Caso Dativo (Кому́? — A quién, gustos y edad) (A2)
        // ============================================================
        LearningUnit(
            id = "u11_dative_case",
            order = 11,
            title = "Caso Dativo: Gustos y Edad",
            subtitle = "«Мне нра́вится», decir la edad y el complemento indirecto (Кому́?)",
            level = CefrLevel.A2,
            estimatedMinutes = 16,
            learningGoals = listOf(
                "Usar pronombres en dativo (мне, тебе́, ему́, ей, нам, вам, им) para expresar gustos, edad y sensaciones.",
                "Formar el dativo singular de sustantivos (-у/-ю en masc./neutro, -е/-и en femenino).",
                "Usar las preposiciones 'к' (ir hacia una persona) y 'по' (caminar por un lugar)."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g11_dative_pronouns",
                    title = "Dativo para gustos («Мне нра́вится») y edad",
                    summaryEs = "El Caso Dativo (Да́тельный паде́ж) responde a «Кому́? / Чему́?» (¿A quién? / ¿A qué?). Es clave para decir 'me gusta', 'necesito' (мне ну́жно), 'tengo frío/calor' y la edad.",
                    spanishContrastTip = "¡Muy parecido al español! En español decimos «A mí me gusta la música» (sujeto = la música, objeto indirecto = a mí). En ruso funciona idéntico: «Мне нра́вится му́зыка» (y en plural: «Мне нра́вятся кни́ги»).",
                    tableHeaders = listOf("Nominativo", "Dativo", "Ejemplo real"),
                    tableRows = listOf(
                        GrammarTableRow("я (yo)", "мне", "Мне нра́вится ру́сский язы́к."),
                        GrammarTableRow("ты (tú)", "тебе́", "Ско́лько тебе́ лет? (¿Cuántos años tienes?)"),
                        GrammarTableRow("он / она́", "ему́ / ей", "Ему́ два́дцать лет. Ей хорошо́."),
                        GrammarTableRow("мы / вы / они́", "нам / вам / им", "Нам ну́жно вре́мя. (Necesitamos tiempo.)")
                    ),
                    sourceIds = a2GramRefs + ReferenceRegistry.TATOEBA
                ),
                GrammarConcept(
                    id = "g11_dative_nouns",
                    title = "Terminaciones de sustantivos en Dativo singular",
                    summaryEs = "Masculino y neutro toman '-у' (duro) o '-ю' (blando). Femenino en '-а/-я' toma '-е', y femenino en '-ия/-ь' toma '-и'. Con la preposición 'к' indica acercarse a una persona (Я иду́ к дру́гу).",
                    spanishContrastTip = "Fíjate en la diferencia entre 'в/на + Acusativo' (ir a un lugar: в парк) y 'к + Dativo' (ir a casa de una persona o al médico: к врачу́, к ма́ме).",
                    tableHeaders = listOf("Género", "Nominativo → Dativo", "Ejemplo"),
                    tableRows = listOf(
                        GrammarTableRow("Masc. (cons. / -й)", "+ -у / -ю", "друг → дру́гу, брат → бра́ту"),
                        GrammarTableRow("Neutro (-о / -е)", "-о→-у, -е→-ю", "окно́ → окну́, мо́ре → мо́рю"),
                        GrammarTableRow("Fem. (-а / -я)", "-а/-я → -е", "ма́ма → ма́ме, сестра́ → сестре́"),
                        GrammarTableRow("Fem. (-ия / -ь)", "→ -и", "Мари́я → Мари́и, мать → ма́тери")
                    ),
                    sourceIds = a2GramRefs
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v11_nravitsya", unitId = "u11_dative_case",
                    russianStressed = "мне нра́вится", russianPlain = "мне нравится",
                    transliterationEs = "mnie nrávitsa", ipa = "[mnʲe ˈnravʲɪtsə]",
                    spanish = "me gusta", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Мне нра́вится э́тот го́род.", exampleRuPlain = "Мне нравится этот город.",
                    exampleEs = "Me gusta esta ciudad.",
                    grammarNote = "En plural cambia a 'нра́вятся': Мне нра́вятся ру́сские пе́сни.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v11_skolko_let", unitId = "u11_dative_case",
                    russianStressed = "ско́лько тебе́ лет?", russianPlain = "сколько тебе лет?",
                    transliterationEs = "skól'ka tibié liet", ipa = "[ˈskolʲkə tʲɪˈbʲe lʲet]",
                    spanish = "¿cuántos años tienes?", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Мне два́дцать пять лет.", exampleRuPlain = "Мне двадцать пять лет.",
                    exampleEs = "Tengo veinticinco años.",
                    grammarNote = "Formal: Ско́лько вам лет? (1 год, 2–4 го́да, 5–20 лет).",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v11_pomogat", unitId = "u11_dative_case",
                    russianStressed = "помога́ть", russianPlain = "помогать",
                    transliterationEs = "pamagát'", ipa = "[pəmɐˈɡatʲ]",
                    spanish = "ayudar (a alguien + Dativo)", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я помога́ю бра́ту.", exampleRuPlain = "Я помогаю брату.",
                    exampleEs = "Ayudo a mi hermano.",
                    grammarNote = "Rige Dativo sin preposición: помога́ть ма́ме, помога́ть дру́гу.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v11_zvonit", unitId = "u11_dative_case",
                    russianStressed = "звони́ть", russianPlain = "звонить",
                    transliterationEs = "zvanít'", ipa = "[zvɐˈnʲitʲ]",
                    spanish = "llamar por teléfono (+ Dativo)", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Она́ звони́т ма́ме.", exampleRuPlain = "Она звонит маме.",
                    exampleEs = "Ella llama a mamá.",
                    grammarNote = "2ª conjugación con acento en la terminación: звоню́, звони́шь, звони́т (norma Gramota.ru).",
                    sourceIds = a2LexRefs + ReferenceRegistry.GRAMOTA_RU
                ),
                VocabItem(
                    id = "v11_nuzhno", unitId = "u11_dative_case",
                    russianStressed = "ну́жно / на́до", russianPlain = "нужно",
                    transliterationEs = "núzhna / náda", ipa = "[ˈnuʐnə]",
                    spanish = "hace falta / necesito (+ Dativo)", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Мне ну́жно рабо́тать.", exampleRuPlain = "Мне нужно работать.",
                    exampleEs = "Necesito trabajar.",
                    grammarNote = "Estructura impersonal muy usada: Dativo + ну́жно + infinitivo.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v11_darit", unitId = "u11_dative_case",
                    russianStressed = "дари́ть", russianPlain = "дарить",
                    transliterationEs = "darít'", ipa = "[dɐˈrʲitʲ]",
                    spanish = "regalar", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я дарю́ кни́гу дру́гу.", exampleRuPlain = "Я дарю книгу другу.",
                    exampleEs = "Le regalo un libro a mi amigo.",
                    grammarNote = "Combina Acusativo (qué: кни́гу) + Dativo (a quién: дру́гу).",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v11_vrach", unitId = "u11_dative_case",
                    russianStressed = "врач", russianPlain = "врач",
                    transliterationEs = "vrach", ipa = "[vratɕ]",
                    spanish = "médico / doctora", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Я иду́ к врачу́.", exampleRuPlain = "Я иду к врачу.",
                    exampleEs = "Voy al médico.",
                    grammarNote = "Masculino. Con persona destino usa 'к + Dativo': к врачу́.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v11_po_ulitse", unitId = "u11_dative_case",
                    russianStressed = "по у́лице", russianPlain = "по улице",
                    transliterationEs = "pa úlitse", ipa = "[pɐ ˈulʲɪtsə]",
                    spanish = "por la calle", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Мы гуля́ем по па́рку.", exampleRuPlain = "Мы гуляем по парку.",
                    exampleEs = "Paseamos por el parque.",
                    grammarNote = "La preposición 'по' (a lo largo de / por) rige Caso Dativo.",
                    sourceIds = a2LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc11_1", unitId = "u11_dative_case",
                    promptEs = "Completa «Me gusta Moscú» usando el pronombre en Dativo:",
                    russianTemplate = "___ нра́вится Москва́.",
                    correctAnswer = "Мне",
                    distractors = listOf("Я", "Меня́", "Мой"),
                    explanationEs = "'Нра́виться' exige Dativo para la persona a quien le gusta algo: Мне нра́вится.",
                    audioPhraseRu = "Мне нравится Москва.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc11_2", unitId = "u11_dative_case",
                    promptEs = "Declina 'ма́ма' en Dativo: «Ella llama a mamá».",
                    russianTemplate = "Она́ звони́т ___.",
                    correctAnswer = "ма́ме",
                    acceptedAnswers = listOf("маме"),
                    distractors = listOf("ма́му", "ма́мы", "ма́мой"),
                    explanationEs = "'Звони́ть' rige Dativo. Los sustantivos femeninos en -а cambian a -е: ма́ме.",
                    audioPhraseRu = "Она звонит маме.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc11_3", unitId = "u11_dative_case",
                    promptEs = "Declina 'друг' en Dativo con 'к': «Voy a ver a mi amigo».",
                    russianTemplate = "Я иду́ к ___.",
                    correctAnswer = "дру́гу",
                    acceptedAnswers = listOf("другу"),
                    distractors = listOf("дру́га", "дру́ге", "дру́гом"),
                    explanationEs = "La preposición 'к' siempre rige Dativo; masculino en consonante añade -у: к дру́гу.",
                    audioPhraseRu = "Я иду к другу.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc11_4", unitId = "u11_dative_case",
                    promptEs = "Completa «¿Cuántos años tiene usted?» (formal):",
                    russianTemplate = "Ско́лько ___ лет?",
                    correctAnswer = "вам",
                    distractors = listOf("вы", "вас", "ва́ми"),
                    explanationEs = "El dativo de 'вы' es 'вам': Ско́лько вам лет?",
                    audioPhraseRu = "Сколько вам лет?",
                    sourceIds = a2GramRefs
                )
            ),
            sourceIds = a2GramRefs + ReferenceRegistry.RUSSIAN_FOR_FREE
        ),

        // ============================================================
        // UNIDAD 12: Caso Instrumental (Кем? Чем? — Con quién, profesiones) (A2)
        // ============================================================
        LearningUnit(
            id = "u12_instrumental_case",
            order = 12,
            title = "Caso Instrumental: Con qué y Profesión",
            subtitle = "Preposición «с» (café con leche), profesiones e intereses",
            level = CefrLevel.A2,
            estimatedMinutes = 16,
            learningGoals = listOf(
                "Expresar compañía o ingredientes con «с + Instrumental» (чай с лимо́ном, с дру́гом).",
                "Indicar profesión o rol tras 'рабо́тать' y 'быть' en pasado/futuro (рабо́тать врачо́м).",
                "Dominar las terminaciones del instrumental singular (-ом/-ем, -ой/-ей, -ью)."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g12_inst_endings",
                    title = "El Caso Instrumental (Твори́тельный паде́ж)",
                    summaryEs = "Responde a «Кем? Чем?» (¿Con quién? / ¿Con qué?). Se usa para el instrumento de una acción (писа́ть ру́чкой), acompañamiento con 'с' (с сестро́й) y profesiones tras 'рабо́тать / быть / стать'.",
                    spanishContrastTip = "En español decimos 'Trabajo de médico' o 'Bebo té con limón'. En ruso el sustantivo adopta la terminación instrumental: 'Я рабо́таю врачо́м' y 'Я пью чай с лимо́ном'.",
                    tableHeaders = listOf("Género", "Nominativo → Instrumental", "Ejemplo"),
                    tableRows = listOf(
                        GrammarTableRow("Masc. / Neutro", "+ -ом / -ем", "лимо́н → с лимо́ном, молоко́ → с молоко́м"),
                        GrammarTableRow("Fem. (-а / -я)", "-а→-ой, -я→-ей", "сестра́ → с сестро́й, ру́чка → ру́чкой"),
                        GrammarTableRow("Fem. (-ь)", "+ -ю (-ью)", "ночь → но́чью (por la noche)"),
                        GrammarTableRow("Pronombres", "со мно́й, с тобо́й, с ним, с ней", "Пойдём со мно́й! (¡Ven conmigo!)")
                    ),
                    sourceIds = a2GramRefs
                ),
                GrammarConcept(
                    id = "g12_professions_hobbies",
                    title = "Profesiones y aficiones («занима́ться + Instrumental»)",
                    summaryEs = "Los verbos 'рабо́тать' (trabajar de), 'быть' en pasado/futuro (ser/llegar a ser), 'занима́ться' (dedicarse a / practicar) e 'интересова́ться' (interesarse por) rigen Instrumental SIN preposición.",
                    spanishContrastTip = "Observa la diferencia de tiempo: en presente 'Он врач' (Nominativo), pero en pasado o con 'рабо́тать': 'Он был врачо́м / Он рабо́тает врачо́м' (Instrumental).",
                    tableHeaders = listOf("Verbo", "Ejemplo en Instrumental", "Traducción"),
                    tableRows = listOf(
                        GrammarTableRow("рабо́тать", "Она́ рабо́тает учи́телем.", "Ella trabaja de profesora."),
                        GrammarTableRow("занима́ться", "Я занима́юсь спо́ртом.", "Hago deporte."),
                        GrammarTableRow("интересова́ться", "Он интересу́ется му́зыкой.", "Él se interesa por la música.")
                    ),
                    sourceIds = a2GramRefs + ReferenceRegistry.OPEN_RUSSIAN
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v12_moloko", unitId = "u12_instrumental_case",
                    russianStressed = "молоко́", russianPlain = "молоко",
                    transliterationEs = "malakó", ipa = "[məɫɐˈko]",
                    spanish = "leche", partOfSpeech = PartOfSpeech.NOUN_N,
                    exampleRuStressed = "Ко́фе с молоко́м, пожа́луйста.", exampleRuPlain = "Кофе с молоком, пожалуйста.",
                    exampleEs = "Un café con leche, por favor.",
                    grammarNote = "Neutro (-о) → instrumental: с молоко́м.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v12_limon", unitId = "u12_instrumental_case",
                    russianStressed = "лимо́н", russianPlain = "лимон",
                    transliterationEs = "limón", ipa = "[lʲɪˈmon]",
                    spanish = "limón", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Я люблю́ чай с лимо́ном.", exampleRuPlain = "Я люблю чай с лимоном.",
                    exampleEs = "Me encanta el té con limón.",
                    grammarNote = "Masculino → instrumental: с лимо́ном.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v12_sahar", unitId = "u12_instrumental_case",
                    russianStressed = "са́хар", russianPlain = "сахар",
                    transliterationEs = "sájar", ipa = "[ˈsaxər]",
                    spanish = "azúcar", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Чай с са́харом или без?", exampleRuPlain = "Чай с сахаром или без?",
                    exampleEs = "¿Té con azúcar o sin?",
                    grammarNote = "'с' pide Instrumental (с са́харом); 'без' (sin) pide Genitivo (без са́хара).",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v12_ruchka", unitId = "u12_instrumental_case",
                    russianStressed = "ру́чка", russianPlain = "ручка",
                    transliterationEs = "rúchka", ipa = "[ˈrutɕkə]",
                    spanish = "bolígrafo", partOfSpeech = PartOfSpeech.NOUN_F,
                    exampleRuStressed = "Я пишу́ ру́чкой.", exampleRuPlain = "Я пишу ручкой.",
                    exampleEs = "Escribo con bolígrafo.",
                    grammarNote = "Femenino (-а) → instrumental sin preposición para herramienta: ру́чкой.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v12_inzhener", unitId = "u12_instrumental_case",
                    russianStressed = "инжене́р", russianPlain = "инженер",
                    transliterationEs = "inzheniér", ipa = "[ɪnʐɨˈnʲer]",
                    spanish = "ingeniero / ingeniera", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Мой брат рабо́тает инжене́ром.", exampleRuPlain = "Мой брат работает инженером.",
                    exampleEs = "Mi hermano trabaja de ingeniero.",
                    grammarNote = "Instrumental de profesión: инжене́ром.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v12_uchitel", unitId = "u12_instrumental_case",
                    russianStressed = "учи́тель", russianPlain = "учитель",
                    transliterationEs = "uchítel'", ipa = "[ʊˈtɕitʲɪlʲ]",
                    spanish = "profesor / maestro", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Она́ рабо́тает учи́телем.", exampleRuPlain = "Она работает учителем.",
                    exampleEs = "Ella trabaja como profesora.",
                    grammarNote = "Masculino en -ь blando → instrumental en -ем: учи́телем.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v12_sport", unitId = "u12_instrumental_case",
                    russianStressed = "спорт", russianPlain = "спорт",
                    transliterationEs = "sport", ipa = "[sport]",
                    spanish = "deporte", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Я занима́юсь спо́ртом.", exampleRuPlain = "Я занимаюсь спортом.",
                    exampleEs = "Practico deporte.",
                    grammarNote = "'Занима́ться' (dedicarse a / practicar) siempre rige Instrumental.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v12_so_mnoy", unitId = "u12_instrumental_case",
                    russianStressed = "со мно́й", russianPlain = "со мной",
                    transliterationEs = "sa mnói", ipa = "[sɐ mnoj]",
                    spanish = "conmigo", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Он говори́т со мно́й по-ру́сски.", exampleRuPlain = "Он говорит со мной по-русски.",
                    exampleEs = "Él habla en ruso conmigo.",
                    grammarNote = "'с' añade una 'о' ('со') antes de 'мной' para facilitar la pronunciación.",
                    sourceIds = a2LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc12_1", unitId = "u12_instrumental_case",
                    promptEs = "Pide «un café con leche (молоко́)» en caso Instrumental:",
                    russianTemplate = "Ко́фе с ___, пожа́луйста.",
                    correctAnswer = "молоко́м",
                    acceptedAnswers = listOf("молоком"),
                    distractors = listOf("молоко́", "молока́", "молоке́"),
                    explanationEs = "'с' (con) rige Instrumental; neutro en -о cambia a -ом: с молоко́м.",
                    audioPhraseRu = "Кофе с молоком, пожалуйста.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc12_2", unitId = "u12_instrumental_case",
                    promptEs = "Completa la profesión en Instrumental: «Mi hermana trabaja de médico (врач)».",
                    russianTemplate = "Моя́ сестра́ рабо́тает ___.",
                    correctAnswer = "врачо́м",
                    acceptedAnswers = listOf("врачом"),
                    distractors = listOf("врач", "врача́", "врачу́"),
                    explanationEs = "Tras 'рабо́тать', la profesión va en Instrumental: врач → врачо́м.",
                    audioPhraseRu = "Моя сестра работает врачом.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc12_3", unitId = "u12_instrumental_case",
                    promptEs = "Declina 'ру́чка' (bolígrafo) en Instrumental: «Escribo con bolígrafo».",
                    russianTemplate = "Я пишу́ ___.",
                    correctAnswer = "ру́чкой",
                    acceptedAnswers = listOf("ручкой"),
                    distractors = listOf("ру́чку", "ру́чке", "ру́чки"),
                    explanationEs = "Femenino en -а toma -ой en Instrumental (sin preposición cuando indica instrumento): ру́чкой.",
                    audioPhraseRu = "Я пишу ручкой.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc12_4", unitId = "u12_instrumental_case",
                    promptEs = "Completa «Ella pasea con su amigo (друг)»:",
                    russianTemplate = "Она́ гуля́ет с ___.",
                    correctAnswer = "дру́гом",
                    acceptedAnswers = listOf("другом"),
                    distractors = listOf("дру́гу", "дру́га", "дру́ге"),
                    explanationEs = "Acompañamiento con 'с' exige Instrumental: друг → с дру́гом.",
                    audioPhraseRu = "Она гуляет с другом.",
                    sourceIds = a2GramRefs
                )
            ),
            sourceIds = a2GramRefs + ReferenceRegistry.TATOEBA
        ),

        // ============================================================
        // UNIDAD 13: Verbos de Movimiento y Mapa de los 6 Casos (A2)
        // ============================================================
        LearningUnit(
            id = "u13_motion_and_six_cases",
            order = 13,
            title = "Movimiento y los 6 Casos",
            subtitle = "идти́/ходи́ть, е́хать/е́здить y tabla maestra completa del ruso",
            level = CefrLevel.A2,
            estimatedMinutes = 18,
            learningGoals = listOf(
                "Distinguir desplazamiento a pie (идти́ / ходи́ть) frente a desplazamiento en transporte (е́хать / е́здить).",
                "Elegir entre verbo unidireccional (en marcha ahora) y multidireccional (hábito / ida y vuelta).",
                "Integrar los 6 casos gramaticales del ruso en un mapa mental completo."
            ),
            grammarConcepts = listOf(
                GrammarConcept(
                    id = "g13_motion_verbs",
                    title = "Verbos de movimiento: a pie vs. en transporte",
                    summaryEs = "El ruso distingue siempre si te mueves a pie o en vehículo, y además si vas en una dirección concreta ahora mismo (unidireccional) o si es un hábito / viaje de ida y vuelta (multidireccional).",
                    spanishContrastTip = "En español usamos 'ir' para todo ('voy al trabajo andando', 'voy a Madrid en tren', 'voy al gimnasio cada día'). En ruso elegirás exactamente entre идти́, ходи́ть, е́хать y е́здить.",
                    tableHeaders = listOf("Medio", "Ahora / 1 dirección", "Hábito / Ida y vuelta"),
                    tableRows = listOf(
                        GrammarTableRow("A pie", "идти́ (иду́, идёшь)", "ходи́ть (хожу́, хо́дишь)"),
                        GrammarTableRow("En transporte", "е́хать (е́ду, е́дешь)", "е́здить (е́зжу, е́здишь)"),
                        GrammarTableRow("Ejemplo", "Сейчас я е́ду в центр.", "Ка́ждый день я хожу́ в парк.")
                    ),
                    sourceIds = a2GramRefs + ReferenceRegistry.PUSHKIN_TORFL
                ),
                GrammarConcept(
                    id = "g13_six_cases_master",
                    title = "Tabla Maestra de los 6 Casos del Ruso",
                    summaryEs = "¡Enhorabuena! Al llegar aquí ya conoces el sistema completo de los 6 casos rusos. Esta tabla resume la función y las terminaciones de «друг» (m.) y «кни́га» (f.) en todos los casos.",
                    spanishContrastTip = "Cada caso responde a una pareja de preguntas concretas (animado / inanimado). Memorizar las 6 preguntas te permite deducir el caso en cualquier frase real.",
                    tableHeaders = listOf("Caso (Preguntas)", "друг / кни́га", "Uso principal"),
                    tableRows = listOf(
                        GrammarTableRow("1. Nominativo (Кто? Что?)", "друг / кни́га", "Sujeto de la oración"),
                        GrammarTableRow("2. Genitivo (Кого́? Чего́?)", "дру́га / кни́ги", "Posesión (de), negación 'нет', cantidades"),
                        GrammarTableRow("3. Dativo (Кому́? Чему́?)", "дру́гу / кни́ге", "Destinatario (a quién), edad, 'мне нра́вится'"),
                        GrammarTableRow("4. Acusativo (Кого́? Что?)", "дру́га / кни́гу", "Objeto directo, dirección (Куда́?)"),
                        GrammarTableRow("5. Instrumental (Кем? Чем?)", "дру́гом / кни́гой", "Compañía ('с'), herramienta, profesión"),
                        GrammarTableRow("6. Prepositivo (О ком? Где?)", "о дру́ге / в кни́ге", "Ubicación estática ('в/на'), tema ('о')")
                    ),
                    sourceIds = a2GramRefs + ReferenceRegistry.GRAMOTA_RU
                )
            ),
            vocabItems = listOf(
                VocabItem(
                    id = "v13_hodit", unitId = "u13_motion_and_six_cases",
                    russianStressed = "ходи́ть", russianPlain = "ходить",
                    transliterationEs = "jadít'", ipa = "[xɐˈdʲitʲ]",
                    spanish = "ir a pie (habitualmente / ida y vuelta)", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Я ча́сто хожу́ в парк.", exampleRuPlain = "Я часто хожу в парк.",
                    exampleEs = "Voy a menudo al parque (a pie).",
                    grammarNote = "2ª conj. con mutación д→ж en 1ª pers.: хожу́, хо́дишь, хо́дят.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v13_ehat", unitId = "u13_motion_and_six_cases",
                    russianStressed = "е́хать", russianPlain = "ехать",
                    transliterationEs = "yéjat'", ipa = "[ˈjexətʲ]",
                    spanish = "ir en transporte (ahora, 1 dirección)", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Мы е́дем в Мадри́д на по́езде.", exampleRuPlain = "Мы едем в Мадрид на поезде.",
                    exampleEs = "Vamos a Madrid en tren.",
                    grammarNote = "Presente: е́ду, е́дешь, е́дет, е́дем, е́дете, е́дут.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v13_ezdit", unitId = "u13_motion_and_six_cases",
                    russianStressed = "е́здить", russianPlain = "ездить",
                    transliterationEs = "yézdit'", ipa = "[ˈjezʲdʲɪtʲ]",
                    spanish = "viajar / ir en transporte (habitualmente)", partOfSpeech = PartOfSpeech.VERB,
                    exampleRuStressed = "Ле́том мы е́здим на мо́ре.", exampleRuPlain = "Летом мы ездим на море.",
                    exampleEs = "En verano vamos al mar.",
                    grammarNote = "2ª conj.: е́зжу, е́здишь, е́здит, е́здят.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v13_poezd", unitId = "u13_motion_and_six_cases",
                    russianStressed = "по́езд", russianPlain = "поезд",
                    transliterationEs = "póyezd", ipa = "[ˈpojɪst]",
                    spanish = "tren", partOfSpeech = PartOfSpeech.NOUN_M,
                    exampleRuStressed = "Я е́ду на по́езде.", exampleRuPlain = "Я еду на поезде.",
                    exampleEs = "Viajo en tren.",
                    grammarNote = "Para indicar medio de transporte se usa 'на + Prepositivo': на по́езде, на авто́бусе.",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v13_metro", unitId = "u13_motion_and_six_cases",
                    russianStressed = "метро́", russianPlain = "метро",
                    transliterationEs = "mitró", ipa = "[mʲɪˈtro]",
                    spanish = "metro", partOfSpeech = PartOfSpeech.NOUN_N,
                    exampleRuStressed = "Я е́ду на работу на метро́.", exampleRuPlain = "Я еду на работу на метро.",
                    exampleEs = "Voy al trabajo en metro.",
                    grammarNote = "Sustantivo neutro indeclinable (nunca cambia en ningún caso).",
                    sourceIds = a2LexRefs + ReferenceRegistry.GRAMOTA_RU
                ),
                VocabItem(
                    id = "v13_kazhdy_den", unitId = "u13_motion_and_six_cases",
                    russianStressed = "ка́ждый день", russianPlain = "каждый день",
                    transliterationEs = "kázhdyi dien'", ipa = "[ˈkaʐdɨj dʲenʲ]",
                    spanish = "cada día / todos los días", partOfSpeech = PartOfSpeech.PHRASE,
                    exampleRuStressed = "Ка́ждый день я учу́ но́вые слова́.", exampleRuPlain = "Каждый день я учу новые слова.",
                    exampleEs = "Cada día aprendo palabras nuevas.",
                    grammarNote = "Indicador clásico para elegir verbos multidireccionales (ходи́ть / е́здить).",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v13_chasto", unitId = "u13_motion_and_six_cases",
                    russianStressed = "ча́сто", russianPlain = "часто",
                    transliterationEs = "chásta", ipa = "[ˈtɕastə]",
                    spanish = "a menudo / frecuentemente", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Она́ ча́сто хо́дит в теа́тр.", exampleRuPlain = "Она часто ходит в театр.",
                    exampleEs = "Ella va a menudo al teatro.",
                    grammarNote = "Antónimo: ре́дко (raramente).",
                    sourceIds = a2LexRefs
                ),
                VocabItem(
                    id = "v13_seychas", unitId = "u13_motion_and_six_cases",
                    russianStressed = "сейча́с", russianPlain = "сейчас",
                    transliterationEs = "sichás", ipa = "[sʲɪjˈtɕas]",
                    spanish = "ahora", partOfSpeech = PartOfSpeech.PARTICLE,
                    exampleRuStressed = "Сейча́с я иду́ домо́й.", exampleRuPlain = "Сейчас я иду домой.",
                    exampleEs = "Ahora voy a casa.",
                    grammarNote = "Con 'сейча́с' (en curso ahora) se usan verbos unidireccionales (идти́ / е́хать).",
                    sourceIds = a2LexRefs
                )
            ),
            grammarChallenges = listOf(
                GrammarChallengeSpec(
                    id = "gc13_1", unitId = "u13_motion_and_six_cases",
                    promptEs = "Estás en el tren camino a Moscú AHORA MISMO. ¿Qué verbo usas?",
                    russianTemplate = "Сейча́с я ___ в Москву́ на по́езде.",
                    correctAnswer = "е́ду",
                    acceptedAnswers = listOf("еду"),
                    distractors = listOf("иду́", "хожу́", "е́зжу"),
                    explanationEs = "Transporte + dirección única en curso ahora → verbo unidireccional 'е́хать' (я е́ду).",
                    audioPhraseRu = "Сейчас я еду в Москву на поезде.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc13_2", unitId = "u13_motion_and_six_cases",
                    promptEs = "Expresa un hábito a pie: «Cada día voy al parque».",
                    russianTemplate = "Ка́ждый день я ___ в парк.",
                    correctAnswer = "хожу́",
                    acceptedAnswers = listOf("хожу"),
                    distractors = listOf("иду́", "е́ду", "е́зжу"),
                    explanationEs = "'Ка́ждый день' (hábito repetido) + a pie → verbo multidireccional 'ходи́ть' (я хожу́).",
                    audioPhraseRu = "Каждый день я хожу в парк.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc13_3", unitId = "u13_motion_and_six_cases",
                    promptEs = "Indica el medio de transporte con «на + Prepositivo»: «en tren (по́езд)».",
                    russianTemplate = "Мы е́дем на ___.",
                    correctAnswer = "по́езде",
                    acceptedAnswers = listOf("поезде"),
                    distractors = listOf("по́езд", "по́езду", "по́ездом"),
                    explanationEs = "Los medios de transporte con 'на' van en Prepositivo: на по́езде, на авто́бусе, на маши́не.",
                    audioPhraseRu = "Мы едем на поезде.",
                    sourceIds = a2GramRefs
                ),
                GrammarChallengeSpec(
                    id = "gc13_4", unitId = "u13_motion_and_six_cases",
                    promptEs = "Repaso de los 6 casos: ¿qué caso responde a «Кому́? Чему́?» (destinatario, gustos y edad)?",
                    russianTemplate = "Кому́? Чему́? → Caso ___",
                    correctAnswer = "Dativo (Да́тельный)",
                    distractors = listOf("Genitivo (Роди́тельный)", "Instrumental (Твори́тельный)", "Prepositivo (Предло́жный)"),
                    explanationEs = "El Caso Dativo responde a Кому́?/Чему́? y se usa en 'Мне нра́вится' y 'Мне 25 лет'.",
                    audioPhraseRu = "Дательный падеж",
                    sourceIds = a2GramRefs
                )
            ),
            sourceIds = a2GramRefs + ReferenceRegistry.PUSHKIN_TORFL
        )
    )
}
