package com.bechma.aprendiendoruso.data.curriculum

import com.bechma.aprendiendoruso.data.model.GlossaryCategory
import com.bechma.aprendiendoruso.data.model.GlossaryExample
import com.bechma.aprendiendoruso.data.model.GlossaryTerm
import java.util.concurrent.ConcurrentHashMap

/**
 * Coincidencia de un término del glosario dentro de un texto educativo.
 */
data class GlossaryMatch(
    val start: Int,
    val end: Int,
    val term: GlossaryTerm
)

/**
 * Glosario lingüístico interactivo para hispanohablantes que estudian ruso.
 * Detecta conceptos técnicos dentro de los textos teóricos y permite abrir
 * una tarjeta informativa con definición clara, analogía en español y ejemplos con audio.
 */
object LinguisticGlossary {

    val terms: List<GlossaryTerm> = listOf(
        // ============================================================
        // FONÉTICA Y PRONUNCIACIÓN
        // ============================================================
        GlossaryTerm(
            id = "iotized_vowels",
            title = "Vocales iotizadas",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Las vocales Я, Ё, Ю, Е: añaden un sonido «y-» o suavizan la consonante que va delante.",
            detailedExplanation = "El nombre viene de la letra griega «iota» (el sonido semivocálico [j], como nuestra «y» en «yate»). " +
                "En ruso las vocales iotizadas son Я (ya), Ё (yo), Ю (yu) y Е (ye), y junto con И forman la serie de vocales suaves.\n\n" +
                "Tienen una doble función según su posición:\n" +
                "• Al inicio de palabra, tras otra vocal o tras Ь/Ъ: se pronuncian con «y-» delante (я́блоко = yáblaka, ёлка = yólka).\n" +
                "• Justo después de una consonante: NO se añade una «y» separada, sino que palatalizan (suavizan) esa consonante.",
            spanishAnalogy = "Piensa en pasar de «a» a «ya» (como en «llave» o «yate»). Cuando van tras consonante, ese gesto de «y/i» se funde con la consonante anterior: compáralo con pasar de «n» a «ñ».",
            examples = listOf(
                GlossaryExample("я́блоко", "яблоко", "Al inicio suena «ya-» [ˈjabɫəkə] (manzana)."),
                GlossaryExample("мя́со", "мясо", "Tras «м», la «я» suaviza la «м» [ˈmʲasə] (carne)."),
                GlossaryExample("ёлка", "ёлка", "Al inicio suena «yo-» [ˈjoɫkə] (abeto)."),
                GlossaryExample("нет", "нет", "Tras «н», la «е» suaviza la «н» [nʲet] (no).")
            ),
            relatedTermIds = listOf("palatalization", "soft_sign", "hard_sign"),
            matchPatterns = listOf(
                "vocales iotizadas",
                "vocal iotizada",
                "iotizadas",
                "iotizada"
            )
        ),
        GlossaryTerm(
            id = "palatalization",
            title = "Palatalización (consonante blanda)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Pronunciar una consonante acercando el centro de la lengua al paladar duro, dándole un sonido más suave y agudo.",
            detailedExplanation = "En ruso casi todas las consonantes tienen dos versiones: una «dura» (normal, lengua relajada) y otra «blanda» o palatalizada (elevando la parte media de la lengua hacia el techo de la boca, el paladar duro).\n\n" +
                "Una consonante se palataliza cuando va seguida de las vocales suaves (Я, Ё, Ю, И, Е) o del signo blando (Ь). " +
                "En la transcripción AFI se indica con una pequeña «ʲ» arriba (ej. [nʲ], [tʲ]). Cambiar una consonante dura por una blanda puede cambiar por completo el significado de la palabra.",
            spanishAnalogy = "En español ya haces una palatalización sin darte cuenta: es exactamente la diferencia entre «n» (dura, en «cano») y «ñ» (palatalizada, en «caño»). En ruso ese mismo movimiento al paladar se aplica a casi cualquier consonante.",
            examples = listOf(
                GlossaryExample("брат", "брат", "«т» dura al final [brat] = hermano."),
                GlossaryExample("брать", "брать", "«т» palatalizada por el Ь [bratʲ] = tomar/coger."),
                GlossaryExample("мать", "мать", "«т» suave al final [matʲ] = madre.")
            ),
            relatedTermIds = listOf("iotized_vowels", "soft_sign", "hard_sign", "ipa"),
            matchPatterns = listOf(
                "palatalización",
                "palatalizadas",
                "palatalizada",
                "palatalizados",
                "palatalizado",
                "palatalizan",
                "palataliza",
                "palatales",
                "palatal"
            )
        ),
        GlossaryTerm(
            id = "soft_sign",
            title = "Signo blando (Ь · мя́гкий знак)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Letra sin sonido propio que suaviza (palataliza) la consonante justo anterior.",
            detailedExplanation = "El signo blando (Ь) nunca se pronuncia por sí solo. Su función principal es indicar que la consonante anterior debe pronunciarse blanda (con la lengua elevada hacia el paladar).\n\n" +
                "Cuando aparece antes de una vocal iotizada (е, ё, ю, я, и), además separa ambos sonidos para que la vocal suene con «y-» (como en семья́ = semiá).",
            spanishAnalogy = "Actúa como un modificador visual, parecido a la tilde «~» que transforma una «n» en «ñ».",
            examples = listOf(
                GlossaryExample("день", "день", "Suaviza la «н» final [dʲenʲ] (día)."),
                GlossaryExample("семья́", "семья", "Suaviza «м» y separa la «я» [sʲɪˈmʲja] (familia).")
            ),
            relatedTermIds = listOf("palatalization", "hard_sign", "iotized_vowels"),
            matchPatterns = listOf(
                "signo blando",
                "мя́гкий знак"
            )
        ),
        GlossaryTerm(
            id = "hard_sign",
            title = "Signo duro (Ъ · твёрдый знак)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Letra sin sonido propio que impide suavizar la consonante anterior y separa el sonido de la vocal siguiente.",
            detailedExplanation = "El signo duro (Ъ) es poco frecuente y aparece casi siempre entre un prefijo acabado en consonante y una vocal iotizada (е, ё, ю, я).\n\n" +
                "Hace una brevísima pausa para que la consonante se mantenga dura y la vocal siguiente suene con «y-» completa.",
            spanishAnalogy = "Es como un pequeño guion invisible que te obliga a cortar un instante: «объе́кт» se lee «ab-yékt», no «abiékt».",
            examples = listOf(
                GlossaryExample("объе́кт", "объект", "Mantiene la «б» dura antes de «е» [ɐbˈjekt] (objeto)."),
                GlossaryExample("съесть", "съесть", "Separa el prefijo «с-» de «есть» [sjesʲtʲ] (comerse).")
            ),
            relatedTermIds = listOf("iotized_vowels", "soft_sign", "palatalization"),
            matchPatterns = listOf(
                "signo duro",
                "signos duro/blando",
                "твёрдый знак"
            )
        ),
        GlossaryTerm(
            id = "akanye",
            title = "Ákaniye (reducción de la «о» átona)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Regla por la cual la letra «о» sin acento tónico se pronuncia como una «a» breve.",
            detailedExplanation = "En ruso estándar (especialmente el habla de Moscú), las vocales cambian de timbre cuando no llevan el acento tónico (reducción vocálica).\n\n" +
                "El ákaniye es la regla más importante: la letra «о» solo suena [o] cuando es tónica; cuando es átona, suena como una «a» corta y relajada ([ɐ] justo antes del acento, o [ə] en otras sílabas).",
            spanishAnalogy = "En español todas las «o» suenan siempre claras («coco»). En ruso, «молоко́» tiene tres «о», pero solo la última suena «o»: se pronuncia «malakó».",
            examples = listOf(
                GlossaryExample("молоко́", "молоко", "Suena «malakó» [məɫɐˈko] (leche)."),
                GlossaryExample("окно́", "окно", "Suena «aknó» [ɐkˈno] (ventana)."),
                GlossaryExample("хорошо́", "хорошо", "Suena «jarashó» [xərɐˈʂo] (bien).")
            ),
            relatedTermIds = listOf("tonic_stress", "ikanye", "ipa"),
            matchPatterns = listOf(
                "reducción vocálica",
                "ákaniye",
                "akanye"
            )
        ),
        GlossaryTerm(
            id = "ikanye",
            title = "Íkaniye (reducción de «е» y «я» átonas)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Debilitamiento de las vocales «е» y «я» cuando no llevan acento, acercándolas a una «i» breve.",
            detailedExplanation = "De forma paralela al ákaniye con la «о», cuando las vocales «е» o «я» aparecen en una sílaba sin acento tónico, su sonido se cierra y se parece a una «i» corta ([ɪ]).",
            spanishAnalogy = "Por eso «сестра́» (hermana) se oye parecido a «sistrá» y «сего́дня» (hoy) suena «sivódnia».",
            examples = listOf(
                GlossaryExample("сестра́", "сестра", "La «е» átona suena casi «i» [sʲɪˈstra] (hermana)."),
                GlossaryExample("приве́т", "привет", "La primera «и» y las «е» átonas se acortan [prʲɪˈvʲet] (hola).")
            ),
            relatedTermIds = listOf("akanye", "tonic_stress"),
            matchPatterns = listOf(
                "íkaniye",
                "ikanye"
            )
        ),
        GlossaryTerm(
            id = "tonic_stress",
            title = "Acento tónico (sílaba tónica y átona)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "La sílaba tónica lleva el golpe de voz principal; las átonas no llevan acento y se pronuncian más suaves.",
            detailedExplanation = "En cada palabra rusa hay una sílaba tónica (más larga y fuerte) y el resto son átonas (más débiles).\n\n" +
                "A diferencia del español, el acento ruso es libre (no sigue reglas fijas de última/penúltima sílaba), puede moverse al cambiar de caso o plural, y NO se marca con tilde en libros reales. En esta app lo mostramos con «´» para entrenar tu oído. Además, la letra «ё» es siempre tónica.",
            spanishAnalogy = "Como la diferencia entre «papa» y «papá», con el extra de que en ruso las vocales átonas como «о» y «е» cambian de sonido.",
            examples = listOf(
                GlossaryExample("коме́та", "комета", "Acento en «е»: la «о» átona suena «a» [kɐˈmʲetə]."),
                GlossaryExample("всё", "всё", "La «ё» siempre lleva el acento tónico [fsʲo].")
            ),
            relatedTermIds = listOf("akanye", "ikanye"),
            matchPatterns = listOf(
                "acento tónico",
                "sílaba tónica",
                "vocal tónica",
                "tónicas",
                "tónica",
                "tónico",
                "átonas",
                "átona",
                "átono"
            )
        ),
        GlossaryTerm(
            id = "final_devoicing",
            title = "Ensordecimiento final",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Al final de una palabra, las consonantes sonoras (б, в, г, д, ж, з) suenan como su pareja sorda (п, ф, к, т, ш, с).",
            detailedExplanation = "En ruso, las cuerdas vocales dejan de vibrar al terminar una palabra en consonante sonora. Por eso la escritura conserva la letra original, pero al hablar suena su pareja sorda:\n" +
                "б → [p], в → [f], г → [k], д → [t], ж → [ʂ], з → [s].",
            spanishAnalogy = "Algo parecido ocurre cuando en español muchos hablantes pronuncian la «d» final de «Madrid» casi como una «z/t» suave, pero en ruso la regla es 100% sistemática.",
            examples = listOf(
                GlossaryExample("го́род", "город", "La «д» final suena [t]: «górat» [ˈɡorət] (ciudad)."),
                GlossaryExample("друг", "друг", "La «г» final suena [k]: «druk» [druk] (amigo)."),
                GlossaryExample("хлеб", "хлеб", "La «б» final suena [p]: «jlep» [xlʲep] (pan).")
            ),
            relatedTermIds = listOf("voiced_voiceless", "voicing_assimilation"),
            matchPatterns = listOf(
                "ensordecimiento final",
                "ensordecimiento",
                "se ensordecen",
                "se ensordece"
            )
        ),
        GlossaryTerm(
            id = "voiced_voiceless",
            title = "Consonantes sonoras y sordas",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Las sonoras hacen vibrar las cuerdas vocales (б, в, г, д, ж, з); las sordas salen solo con aire (п, ф, к, т, ш, с).",
            detailedExplanation = "Si colocas los dedos suavemente sobre la garganta y dices «zzzz», notarás vibración: eso es una consonante sonora. Si dices «ssss», no vibra: es sorda.\n\n" +
                "En ruso estas consonantes forman 6 parejas exactas (б/п, в/ф, г/к, д/т, ж/ш, з/с) que intercambian su sonido al final de palabra o cuando se chocan entre sí.",
            spanishAnalogy = "Igual que en español «b/p» (beso/peso), «d/t» (dos/tos) y «g/k» (gota/cota): la boca hace la misma forma, solo cambia si vibran las cuerdas vocales.",
            relatedTermIds = listOf("final_devoicing", "voicing_assimilation"),
            matchPatterns = listOf(
                "consonantes sonoras",
                "consonante sonora",
                "consonantes sordas",
                "consonante sorda",
                "pareja sorda"
            )
        ),
        GlossaryTerm(
            id = "voicing_assimilation",
            title = "Asimilación sonora",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Cuando dos consonantes van juntas, la primera se adapta al tipo (sonora o sorda) de la segunda.",
            detailedExplanation = "Si una consonante sonora va justo antes de una sorda, se vuelve sorda automáticamente (por ejemplo, «в» ante «ч» o «т» suena [f]). Al revés, una sorda antes de una sonora (excepto «в») se sonoriza.",
            examples = listOf(
                GlossaryExample("вчера́", "вчера", "«в» + «ч» sorda → suena «fcherá» [ftɕɪˈra] (ayer)."),
                GlossaryExample("за́втра", "завтра", "«в» + «т» sorda → suena «záftra» [ˈzaftrə] (mañana).")
            ),
            relatedTermIds = listOf("voiced_voiceless", "final_devoicing"),
            matchPatterns = listOf(
                "asimilación sonora",
                "asimilación consonántica"
            )
        ),
        GlossaryTerm(
            id = "sibilants",
            title = "Consonantes sibilantes",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Consonantes con sonido silbante o de fricción característico: Ж, Ш, Щ, Ч (y Ц, С, З).",
            detailedExplanation = "En fonética y ortografía rusa destacan las sibilantes «chicheantes» (Ж, Ш, Ч, Щ) porque tienen dureza fija:\n" +
                "• Ж y Ш son SIEMPRE duras (aunque lleven «и» o «ь» detrás).\n" +
                "• Ч y Щ son SIEMPRE blandas (palatalizadas).\n\n" +
                "Además, activan reglas ortográficas especiales como la regla de las 7 y 8 letras.",
            examples = listOf(
                GlossaryExample("шко́ла", "школа", "Ш siempre dura [ˈʂkoɫə] (escuela)."),
                GlossaryExample("чай", "чай", "Ч siempre suave [tɕaj] (té)."),
                GlossaryExample("борщ", "борщ", "Щ larga y suave [borɕː] (sopa borsch).")
            ),
            relatedTermIds = listOf("palatalization", "seven_letter_rule", "eight_letter_rule"),
            matchPatterns = listOf(
                "sibilantes",
                "sibilante"
            )
        ),
        GlossaryTerm(
            id = "labiodental",
            title = "Sonido labiodental",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Se articula apoyando suavemente los dientes superiores sobre el labio inferior.",
            detailedExplanation = "En ruso, la letra В [v] es siempre labiodental (como la «f», pero haciendo vibrar la garganta). Es fundamental distinguirla de la Б [b], que es bilabial (juntando ambos labios).",
            spanishAnalogy = "En la mayoría del español pronunciamos igual «b» y «v» juntando los labios. Para la В rusa, coloca la boca exactamente como para decir «f» en «fuego», pero haz vibrar la voz (como en inglés «very»).",
            examples = listOf(
                GlossaryExample("вода́", "вода", "В labiodental [vɐˈda] (agua)."),
                GlossaryExample("брат", "брат", "Contraste con Б bilabial [brat] (hermano).")
            ),
            relatedTermIds = listOf("false_friends", "voiced_voiceless"),
            matchPatterns = listOf("labiodental")
        ),
        GlossaryTerm(
            id = "semivowel",
            title = "Semivocal (Й · и кра́ткое)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Sonido rapidísimo a medio camino entre vocal y consonante que se apoya en una vocal vecina.",
            detailedExplanation = "A diferencia de una vocal normal (И), la semivocal Й («i breve») no puede formar una sílaba por sí sola ni llevar acento: se pronuncia muy corta pegada a la vocal anterior o siguiente, formando diptongos.",
            spanishAnalogy = "Suena exactamente igual que la «y» final de «hoy», «rey» o «muy».",
            examples = listOf(
                GlossaryExample("мой", "мой", "Una sola sílaba: «moi» [moj] (mi/mío)."),
                GlossaryExample("чай", "чай", "Una sola sílaba: «chai» [tɕaj] (té).")
            ),
            relatedTermIds = listOf("diphthong"),
            matchPatterns = listOf(
                "semivocales",
                "semivocálica",
                "semivocal"
            )
        ),
        GlossaryTerm(
            id = "diphthong",
            title = "Diptongo",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Unión de una vocal y una semivocal pronunciadas en un solo golpe de voz (una misma sílaba).",
            detailedExplanation = "En ruso se forman diptongos muy claros cuando una vocal va seguida de la letra Й («ай, ой, ей, уй»). Se leen de corrido sin cortar en dos sílabas.",
            examples = listOf(
                GlossaryExample("мой", "мой", "Diptongo «ой» [moj] (mi)."),
                GlossaryExample("чай", "чай", "Diptongo «ай» [tɕaj] (té).")
            ),
            relatedTermIds = listOf("semivowel"),
            matchPatterns = listOf(
                "diptongos",
                "diptongo"
            )
        ),
        GlossaryTerm(
            id = "ipa",
            title = "AFI / IPA (Alfabeto Fonético Internacional)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Sistema universal de símbolos entre corchetes […] donde cada símbolo representa siempre el mismo sonido exacto.",
            detailedExplanation = "Las siglas significan Alfabeto Fonético Internacional (IPA en inglés). Te ayuda a leer la pronunciación real del ruso sin confundirte con la ortografía.\n\n" +
                "Símbolos que más verás en este curso:\n" +
                "• ˈ delante de una sílaba: indica dónde cae el acento tónico.\n" +
                "• ʲ tras una consonante: indica que está palatalizada (blanda).\n" +
                "• ɐ / ə: vocal reducida (ákaniye).\n" +
                "• ɨ: sonido de la vocal «ы».",
            relatedTermIds = listOf("palatalization", "akanye", "tonic_stress"),
            matchPatterns = listOf(
                "transcripción AFI",
                "AFI (IPA)",
                "AFI",
                "IPA"
            )
        ),
        GlossaryTerm(
            id = "ik3_intonation",
            title = "Entonación ascendente (ИК-3)",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Patrón de entonación ruso para hacer preguntas de sí/no subiendo mucho el tono en la palabra clave.",
            detailedExplanation = "«ИК» significa Интонацио́нная констру́кция (Construcción Entonativa). En ruso las preguntas cerradas no necesitan auxiliares (como «do» en inglés) ni cambiar el orden de la frase: basta aplicar la curva ИК-3.\n\n" +
                "El tono sube de golpe en la sílaba tónica de la palabra por la que preguntas y desciende después.",
            spanishAnalogy = "Como en español («¿Vives aquí?»), pero con un pico melódico más marcado exactamente sobre el término que quieres confirmar.",
            examples = listOf(
                GlossaryExample("Вы понима́ете по-ру́сски?", "Вы понимаете по-русски?", "El pico sube en «понима́ете»."),
                GlossaryExample("У тебя́ есть вре́мя?", "У тебя есть время?", "El pico sube en «есть».")
            ),
            relatedTermIds = listOf("tonic_stress"),
            matchPatterns = listOf(
                "entonación ascendente (ИК-3)",
                "entonación ascendente",
                "ИК-3"
            )
        ),
        GlossaryTerm(
            id = "false_friends",
            title = "Falsos amigos",
            category = GlossaryCategory.PHONETICS,
            shortDefinition = "Letras o palabras que parecen idénticas al español/inglés, pero tienen un sonido o significado distinto.",
            detailedExplanation = "Al aprender cirílico hay 6 falsos amigos visuales que engañan al principio:\n" +
                "• В suena [v] (no B)\n" +
                "• Н suena [n] (no H)\n" +
                "• Р suena [r] (no P)\n" +
                "• С suena [s] (no C/K)\n" +
                "• У suena [u] (no Y)\n" +
                "• Х suena [j] (no X)\n\n" +
                "También hay falsos amigos léxicos, como «магази́н», que significa «tienda» (no revista).",
            examples = listOf(
                GlossaryExample("нет", "нет", "Н = N → «niet» (no)."),
                GlossaryExample("рестора́н", "ресторан", "Р = R, С = S, Н = N → «restorán»."),
                GlossaryExample("магази́н", "магазин", "Falso amigo léxico: significa «tienda».")
            ),
            relatedTermIds = listOf("labiodental"),
            matchPatterns = listOf(
                "falsos amigos",
                "falso amigo"
            )
        ),

        // ============================================================
        // ORTOGRAFÍA Y MORFOLOGÍA
        // ============================================================
        GlossaryTerm(
            id = "seven_letter_rule",
            title = "Regla ortográfica de las 7 letras",
            category = GlossaryCategory.ORTHOGRAPHY,
            shortDefinition = "Después de г, к, х, ж, ч, ш, щ NUNCA se escribe «ы»; siempre se escribe «и».",
            detailedExplanation = "Es una de las reglas más útiles del ruso. Siempre que una terminación gramatical pida «-ы» (por ejemplo, en el plural nominativo o en el genitivo femenino) y la raíz acabe en una de estas 7 letras (г, к, х, ж, ч, ш, щ), debes escribir «-и» en su lugar.\n\n" +
                "Nota de pronunciación: tras ж y ш se escribe «и», aunque se pronuncia [ɨ] (como en жизнь).",
            examples = listOf(
                GlossaryExample("кни́ги", "книги", "Plural y genitivo de кни́га: «-и» tras «г» (no *кни́гы)."),
                GlossaryExample("жизнь", "жизнь", "Se escribe «жи» por la regla, aunque suena [ʐɨznʲ].")
            ),
            relatedTermIds = listOf("eight_letter_rule", "sibilants", "genitive_case"),
            matchPatterns = listOf(
                "regla ortográfica de las 7 letras",
                "regla de las 7 letras",
                "las 7 letras"
            )
        ),
        GlossaryTerm(
            id = "eight_letter_rule",
            title = "Regla ortográfica de las 8 letras",
            category = GlossaryCategory.ORTHOGRAPHY,
            shortDefinition = "Después de г, к, х, ж, ч, ш, щ, ц nunca se escribe «ю» ni «я»: se reemplazan por «у» y «а».",
            detailedExplanation = "Al conjugar verbos (sobre todo de 2ª conjugación), aunque la terminación normal sea «-ю» o «-ят», si la consonante anterior es una de esas 8 letras se escribe «-у» y «-ат».",
            examples = listOf(
                GlossaryExample("я учу́", "я учу", "Tras «ч» se escribe «у», no *учю́."),
                GlossaryExample("они́ у́чат", "они учат", "Tras «ч» se escribe «а», no *у́чят.")
            ),
            relatedTermIds = listOf("seven_letter_rule", "iotized_vowels", "conjugation"),
            matchPatterns = listOf(
                "regla de las 8 letras",
                "regla de 8 letras"
            )
        ),
        GlossaryTerm(
            id = "consonant_mutation",
            title = "Mutación consonántica",
            category = GlossaryCategory.ORTHOGRAPHY,
            shortDefinition = "Cambio predecible de la última consonante de la raíz de un verbo al conjugarlo.",
            detailedExplanation = "En muchos verbos rusos, la consonante final de la raíz cambia al unirse con ciertas terminaciones de presente. Ocurre en 1ª persona singular en la 2ª conjugación (б→бл, д→ж, т→ч) y en todas las personas en algunos verbos de 1ª conjugación (с→ш).",
            spanishAnalogy = "Parecido a cuando en español «tener» cambia a «tengo» o «pedir» cambia a «pido»: son patrones repetitivos que pronto se reconocen de oído.",
            examples = listOf(
                GlossaryExample("я люблю́", "я люблю", "люби́ть (б → бл en 1ª pers. sing.)."),
                GlossaryExample("я пишу́", "я пишу", "писа́ть (с → ш en todo el presente)."),
                GlossaryExample("я хожу́", "я хожу", "ходи́ть (д → ж en 1ª pers. sing.).")
            ),
            relatedTermIds = listOf("conjugation"),
            matchPatterns = listOf(
                "mutación consonántica",
                "mutación"
            )
        ),
        GlossaryTerm(
            id = "indeclinable",
            title = "Sustantivo indeclinable",
            category = GlossaryCategory.GRAMMAR,
            shortDefinition = "Palabra que mantiene siempre la misma forma sin cambiar de terminación en ningún caso ni en plural.",
            detailedExplanation = "Algunos sustantivos rusos —casi todos préstamos extranjeros acabados en -о, -е, -и, -у— no se declinan jamás. Su función en la oración se deduce por el contexto, las preposiciones o los adjetivos que los acompañan.",
            examples = listOf(
                GlossaryExample("на метро́", "на метро", "«метро́» nunca cambia (en metro)."),
                GlossaryExample("я пью ко́фе", "я пью кофе", "«ко́фе» es siempre invariable (café).")
            ),
            relatedTermIds = listOf("declension", "grammatical_cases"),
            matchPatterns = listOf(
                "indeclinables",
                "indeclinable"
            )
        ),
        GlossaryTerm(
            id = "declension",
            title = "Declinación (declinar)",
            category = GlossaryCategory.GRAMMAR,
            shortDefinition = "Cambiar la terminación de un sustantivo, adjetivo o pronombre según su función en la frase.",
            detailedExplanation = "Declinar es adaptar el final de una palabra para indicar si funciona como sujeto, objeto directo, poseedor, destinatario, lugar o instrumento, siguiendo el sistema de los 6 casos rusos.",
            spanishAnalogy = "En español solo conservamos declinación en los pronombres personales («yo / me / mí / conmigo»). En ruso, los sustantivos y adjetivos también cambian su final de forma parecida.",
            examples = listOf(
                GlossaryExample("Москва́", "Москва", "Nominativo: Moscú (sujeto)."),
                GlossaryExample("в Москве́", "в Москве", "Prepositivo: en Moscú (ubicación)."),
                GlossaryExample("в Москву́", "в Москву", "Acusativo: a Moscú (destino).")
            ),
            relatedTermIds = listOf("grammatical_cases", "indeclinable"),
            matchPatterns = listOf(
                "declinaciones",
                "declinación",
                "declinan",
                "declinar",
                "declina"
            )
        ),

        // ============================================================
        // CASOS GRAMATICALES
        // ============================================================
        GlossaryTerm(
            id = "grammatical_cases",
            title = "Los 6 casos gramaticales",
            category = GlossaryCategory.CASES,
            shortDefinition = "Sistema de 6 formas (terminaciones) que indican qué papel cumple cada palabra en la oración.",
            detailedExplanation = "El ruso utiliza 6 casos gramaticales: Nominativo (sujeto), Genitivo (posesión/ausencia/cantidades), Dativo (destinatario/gustos/edad), Acusativo (objeto directo/destino), Instrumental (compañía/herramienta/profesión) y Prepositivo (ubicación/tema).\n\n" +
                "Gracias a las terminaciones, el orden de palabras en ruso es más flexible que en español o inglés.",
            spanishAnalogy = "Es como llevar una etiqueta de color al final de cada palabra que dice «yo soy el sujeto», «yo soy el destino» o «yo soy la herramienta».",
            relatedTermIds = listOf(
                "nominative_case",
                "genitive_case",
                "dative_case",
                "accusative_case",
                "instrumental_case",
                "prepositional_case"
            ),
            matchPatterns = listOf(
                "casos gramaticales",
                "los 6 casos rusos",
                "los 6 casos",
                "casos rusos"
            )
        ),
        GlossaryTerm(
            id = "nominative_case",
            title = "Caso Nominativo (Имени́тельный)",
            category = GlossaryCategory.CASES,
            shortDefinition = "Forma base de diccionario; marca el sujeto de la oración (¿Quién? / ¿Qué?).",
            detailedExplanation = "Es el primer caso y el punto de partida para aprender cualquier palabra nueva. Responde a las preguntas Кто? (¿quién?) y Что? (¿qué?). Sirve para nombrar cosas («Э́то дом») y señalar quién realiza la acción.",
            examples = listOf(
                GlossaryExample("Ма́ма там.", "Мама там.", "«Ма́ма» es el sujeto en Nominativo."),
                GlossaryExample("Э́то мой друг.", "Это мой друг.", "Presentación en Nominativo.")
            ),
            relatedTermIds = listOf("grammatical_cases", "declension"),
            matchPatterns = listOf(
                "caso nominativo",
                "nominativo"
            )
        ),
        GlossaryTerm(
            id = "genitive_case",
            title = "Caso Genitivo (Роди́тельный)",
            category = GlossaryCategory.CASES,
            shortDefinition = "Expresa posesión («de»), ausencia tras «нет» y se usa con números y cantidades.",
            detailedExplanation = "Responde a Кого́? / Чего́? (¿de quién? / ¿de qué?). Sus usos más frecuentes en A1–A2 son:\n" +
                "• Negar existencia o posesión tras «нет» (У меня́ нет вре́мени).\n" +
                "• Indicar pertenencia (дом бра́та = la casa del hermano).\n" +
                "• Tras los números 2, 3 y 4 (en singular) y 5–20 (en plural).\n" +
                "• Con preposiciones como без (sin), у (junto a / tener) o из (desde).",
            examples = listOf(
                GlossaryExample("У меня́ нет кни́ги.", "У меня нет книги.", "Tras «нет», кни́га → кни́ги."),
                GlossaryExample("У меня́ нет вре́мени.", "У меня нет времени.", "No tengo tiempo (genitivo de вре́мя).")
            ),
            relatedTermIds = listOf("grammatical_cases", "seven_letter_rule", "governs_case"),
            matchPatterns = listOf(
                "caso genitivo",
                "genitivo"
            )
        ),
        GlossaryTerm(
            id = "dative_case",
            title = "Caso Dativo (Да́тельный)",
            category = GlossaryCategory.CASES,
            shortDefinition = "Marca el destinatario («a quién»), los gustos («me gusta»), la edad y necesidades.",
            detailedExplanation = "Responde a Кому́? / Чему́? (¿a quién? / ¿a qué?). Se usa para el complemento indirecto (dar, ayudar, llamar a alguien), para decir que algo te gusta (Мне нра́вится), tu edad (Мне 25 лет), necesidad (Мне ну́жно) y con las preposiciones «к» (hacia una persona) y «по» (por).",
            spanishAnalogy = "Muy parecido al «a mí me... / le...» del español: en «Мне нра́вится му́зыка» («A mí me gusta la música»), «мне» está en Dativo.",
            examples = listOf(
                GlossaryExample("Мне нра́вится Москва́.", "Мне нравится Москва.", "Me gusta Moscú (мне = dativo de я)."),
                GlossaryExample("Она́ звони́т ма́ме.", "Она звонит маме.", "Llama a mamá (ма́ма → ма́ме).")
            ),
            relatedTermIds = listOf("grammatical_cases", "impersonal_construction", "governs_case"),
            matchPatterns = listOf(
                "caso dativo",
                "dativo"
            )
        ),
        GlossaryTerm(
            id = "accusative_case",
            title = "Caso Acusativo (Вини́тельный)",
            category = GlossaryCategory.CASES,
            shortDefinition = "Marca el objeto directo (qué lees, qué comes) y el destino de un movimiento (¿Adónde?).",
            detailedExplanation = "Responde a Кого́? / Что? (objeto directo) y a Куда́? (¿adónde?) con las preposiciones «в / на».\n\n" +
                "En singular, los sustantivos femeninos cambian -а → -у y -я → -ю (кни́га → кни́гу). Los masculinos inanimados y neutros no cambian su forma.",
            examples = listOf(
                GlossaryExample("Я чита́ю кни́гу.", "Я читаю книгу.", "Objeto directo femenino: кни́га → кни́гу."),
                GlossaryExample("Я иду́ в шко́лу.", "Я иду в школу.", "Dirección con «в» + Acusativo: a la escuela.")
            ),
            relatedTermIds = listOf("grammatical_cases", "prepositional_case", "animacy"),
            matchPatterns = listOf(
                "caso acusativo",
                "acusativo"
            )
        ),
        GlossaryTerm(
            id = "instrumental_case",
            title = "Caso Instrumental (Твори́тельный)",
            category = GlossaryCategory.CASES,
            shortDefinition = "Indica con qué herramienta, con quién («с»), profesiones e intereses.",
            detailedExplanation = "Responde a Кем? / Чем? (¿con quién? / ¿con qué?). Se emplea:\n" +
                "• Con «с» para compañía o ingredientes (с дру́гом, с молоко́м).\n" +
                "• Sin preposición para el instrumento de una acción (писа́ть ру́чкой).\n" +
                "• Para profesiones tras «рабо́тать / быть» y aficiones tras «занима́ться / интересова́ться».",
            examples = listOf(
                GlossaryExample("Ко́фе с молоко́м.", "Кофе с молоком.", "Café con leche (молоко́ → молоко́м)."),
                GlossaryExample("Я пишу́ ру́чкой.", "Я пишу ручкой.", "Escribo con bolígrafo (ру́чка → ру́чкой).")
            ),
            relatedTermIds = listOf("grammatical_cases", "governs_case"),
            matchPatterns = listOf(
                "caso instrumental",
                "instrumental"
            )
        ),
        GlossaryTerm(
            id = "prepositional_case",
            title = "Caso Prepositivo (Предло́жный)",
            category = GlossaryCategory.CASES,
            shortDefinition = "Siempre va con preposición (в, на, о) para indicar dónde está algo en reposo o de qué tema se habla.",
            detailedExplanation = "Es el único caso que nunca aparece sin preposición. Responde a Где? (¿dónde?, ubicación estática) con «в / на», y a О ком? / О чём? (¿acerca de quién / qué?) con «о». La terminación típica es «-е» (o «-и» en palabras en -ия, -ие, -ий y fem. en -ь).",
            examples = listOf(
                GlossaryExample("Я живу́ в Испа́нии.", "Я живу в Испании.", "Испа́ния (-ия) → в Испа́нии."),
                GlossaryExample("Кни́га на столе́.", "Книга на столе.", "Ubicación estática: sobre la mesa.")
            ),
            relatedTermIds = listOf("grammatical_cases", "accusative_case"),
            matchPatterns = listOf(
                "caso prepositivo",
                "prepositivo"
            )
        ),
        GlossaryTerm(
            id = "animacy",
            title = "Sustantivos animados e inanimados",
            category = GlossaryCategory.GRAMMAR,
            shortDefinition = "Distingue seres vivos (personas y animales) frente a objetos, lugares o ideas.",
            detailedExplanation = "En ruso esta distinción afecta directamente a la gramática, sobre todo al Caso Acusativo:\n" +
                "• Masculino inanimado (стол, дом): su Acusativo es igual al Nominativo.\n" +
                "• Masculino animado (друг, брат, кот): su Acusativo copia la terminación del Genitivo (ви́жу дру́га).",
            relatedTermIds = listOf("accusative_case", "genitive_case"),
            matchPatterns = listOf(
                "inanimados",
                "inanimado",
                "animados",
                "animado"
            )
        ),

        // ============================================================
        // VERBOS Y SINTAXIS
        // ============================================================
        GlossaryTerm(
            id = "verbal_aspect",
            title = "Aspecto verbal (par aspectual)",
            category = GlossaryCategory.VERBS,
            shortDefinition = "Cada verbo ruso suele venir en pareja: imperfectivo (proceso/hábito) y perfectivo (acción terminada).",
            detailedExplanation = "En lugar de tener muchos tiempos verbales como el español, el ruso usa solo 3 tiempos (pasado, presente, futuro) combinados con 2 aspectos verbales: el imperfectivo y el perfectivo.",
            spanishAnalogy = "Piensa en «leía un libro» (proceso en curso → imperfectivo) frente a «me leí el libro entero» (resultado completado → perfectivo).",
            examples = listOf(
                GlossaryExample("чита́ть / прочита́ть", "читать, прочитать", "Leer (proceso) / terminar de leer (resultado)."),
                GlossaryExample("де́лать / сде́лать", "делать, сделать", "Hacer (proceso) / dejar hecho (resultado).")
            ),
            relatedTermIds = listOf("imperfective", "perfective"),
            matchPatterns = listOf(
                "aspecto verbal",
                "pares aspectuales",
                "par aspectual"
            )
        ),
        GlossaryTerm(
            id = "imperfective",
            title = "Aspecto imperfectivo",
            category = GlossaryCategory.VERBS,
            shortDefinition = "Enfoca la acción como proceso en curso, duración o hábito repetido, sin insistir en si terminó.",
            detailedExplanation = "Usa verbos imperfectivos para hablar de lo que haces habitualmente, lo que estás haciendo ahora mismo (es el único aspecto con presente) o lo que estarás haciendo en el futuro (бу́ду + infinitivo).",
            examples = listOf(
                GlossaryExample("Я чита́л кни́гу.", "Я читал книгу.", "Estaba leyendo / leía un libro (proceso)."),
                GlossaryExample("Я бу́ду чита́ть.", "Я буду читать.", "Voy a leer / estaré leyendo.")
            ),
            relatedTermIds = listOf("verbal_aspect", "perfective"),
            matchPatterns = listOf(
                "imperfectivos",
                "imperfectivo",
                "imperfectiva"
            )
        ),
        GlossaryTerm(
            id = "perfective",
            title = "Aspecto perfectivo",
            category = GlossaryCategory.VERBS,
            shortDefinition = "Enfoca una acción puntual y completada con resultado final.",
            detailedExplanation = "Usa verbos perfectivos cuando importa que la acción se completó (en pasado) o se completará (en futuro). Los verbos perfectivos NO tienen presente: cuando los conjugas, siempre expresan futuro.",
            examples = listOf(
                GlossaryExample("Она́ прочита́ла кни́гу.", "Она прочитала книгу.", "Terminó de leer el libro (resultado)."),
                GlossaryExample("Я сде́лал э́то!", "Я сделал это!", "¡Lo hice / lo completé!")
            ),
            relatedTermIds = listOf("verbal_aspect", "imperfective"),
            matchPatterns = listOf(
                "perfectivos",
                "perfectivo",
                "perfectiva"
            )
        ),
        GlossaryTerm(
            id = "unidirectional_verb",
            title = "Verbo de movimiento unidireccional",
            category = GlossaryCategory.VERBS,
            shortDefinition = "Desplazamiento en una única dirección y en un momento concreto (en marcha ahora mismo).",
            detailedExplanation = "En ruso los verbos de movimiento van por parejas. Los unidireccionales (идти́ = a pie, е́хать = en transporte) describen un trayecto concreto que va en un solo sentido, normalmente en curso ahora.",
            examples = listOf(
                GlossaryExample("Сейча́с я иду́ домо́й.", "Сейчас я иду домой.", "Ahora voy a casa (a pie, 1 dirección)."),
                GlossaryExample("Сейча́с я е́ду в центр.", "Сейчас я еду в центр.", "Ahora voy al centro (en transporte).")
            ),
            relatedTermIds = listOf("multidirectional_verb"),
            matchPatterns = listOf(
                "unidireccionales",
                "unidireccional"
            )
        ),
        GlossaryTerm(
            id = "multidirectional_verb",
            title = "Verbo de movimiento multidireccional",
            category = GlossaryCategory.VERBS,
            shortDefinition = "Desplazamiento habitual, repetido, de ida y vuelta o en varias direcciones.",
            detailedExplanation = "Los verbos multidireccionales (ходи́ть = a pie, е́здить = en transporte) se usan para rutinas («cada día voy al parque»), viajes de ida y vuelta («ayer fui al teatro») o moverse sin dirección fija.",
            examples = listOf(
                GlossaryExample("Ка́ждый день я хожу́ в парк.", "Каждый день я хожу в парк.", "Hábito diario a pie."),
                GlossaryExample("Ле́том мы е́здим на мо́ре.", "Летом мы ездим на море.", "Viaje habitual en transporte.")
            ),
            relatedTermIds = listOf("unidirectional_verb"),
            matchPatterns = listOf(
                "multidireccionales",
                "multidireccional"
            )
        ),
        GlossaryTerm(
            id = "conjugation",
            title = "Conjugación verbal (1ª y 2ª)",
            category = GlossaryCategory.VERBS,
            shortDefinition = "Patrón de terminaciones de presente del verbo ruso según la persona (yo, tú, él…).",
            detailedExplanation = "Los verbos rusos se dividen en dos grandes grupos en presente:\n" +
                "• 1ª conjugación (mayoría en -ать/-ять): usa vocal temática «е/ё» y termina en -ут/-ют (чита́ю, чита́ешь, чита́ют).\n" +
                "• 2ª conjugación (mayoría en -ить): usa vocal temática «и» y termina en -ат/-ят (говорю́, говори́шь, говоря́т).",
            examples = listOf(
                GlossaryExample("Я чита́ю", "Я читаю", "1ª conjugación (чита́ть)."),
                GlossaryExample("Я говорю́", "Я говорю", "2ª conjugación (говори́ть).")
            ),
            relatedTermIds = listOf("consonant_mutation", "verbal_aspect"),
            matchPatterns = listOf(
                "1ª conjugación",
                "2ª conjugación",
                "conjugaciones",
                "conjugación"
            )
        ),
        GlossaryTerm(
            id = "governs_case",
            title = "Regir un caso («rige»)",
            category = GlossaryCategory.GRAMMAR,
            shortDefinition = "Exigir obligatoriamente que la palabra que sigue vaya declinada en un caso concreto.",
            detailedExplanation = "Cuando en gramática lees que un verbo, una preposición o un número «rige Dativo» o «rige Genitivo», significa que obliga al sustantivo o pronombre que lo acompaña a adoptar las terminaciones de ese caso.",
            spanishAnalogy = "Es como decir en español que «depender» exige la preposición «de» («depender de algo»); en ruso esa exigencia afecta a la terminación de la palabra siguiente.",
            examples = listOf(
                GlossaryExample("помога́ть бра́ту", "помогать брату", "«помога́ть» rige Dativo (брат → бра́ту)."),
                GlossaryExample("с молоко́м", "с молоком", "«с» (con) rige Instrumental (молоко́ → молоко́м).")
            ),
            relatedTermIds = listOf("grammatical_cases", "declension"),
            matchPatterns = listOf(
                "rigen",
                "rige"
            )
        ),
        GlossaryTerm(
            id = "impersonal_construction",
            title = "Construcción impersonal",
            category = GlossaryCategory.GRAMMAR,
            shortDefinition = "Oración sin sujeto en Nominativo: la persona afectada va en Dativo o Acusativo.",
            detailedExplanation = "En ruso es muy común construir frases donde nadie figura como sujeto gramatical en Nominativo. Por ejemplo, para decir «me llamo» se usa literalmente «a mí me llaman» (Меня́ зову́т), y para «necesito» se dice «a mí me hace falta» (Мне ну́жно).",
            examples = listOf(
                GlossaryExample("Меня́ зову́т Ка́рлос.", "Меня зовут Карлос.", "Impersonal con Acusativo (меня́)."),
                GlossaryExample("Мне ну́жно рабо́тать.", "Мне нужно работать.", "Impersonal con Dativo (мне).")
            ),
            relatedTermIds = listOf("dative_case", "accusative_case"),
            matchPatterns = listOf(
                "construcción impersonal",
                "estructura impersonal"
            )
        ),

        // ============================================================
        // MÉTODO Y ESTÁNDARES
        // ============================================================
        GlossaryTerm(
            id = "torfl",
            title = "TORFL / ТРКИ",
            category = GlossaryCategory.METHOD,
            shortDefinition = "Estándar internacional oficial de certificación del ruso como lengua extranjera (A1–C2).",
            detailedExplanation = "TORFL (Test of Russian as a Foreign Language) o ТРКИ en ruso es el marco oficial que define el vocabulario, la fonética y la gramática que debe dominar un estudiante en cada nivel: Elemental (A1 / ТЭУ), Básico (A2 / ТБУ) y superiores.",
            matchPatterns = listOf(
                "TORFL / ТРКИ",
                "TORFL",
                "ТРКИ"
            )
        ),
        GlossaryTerm(
            id = "srs_leitner",
            title = "Sistema SRS (Repetición Espaciada)",
            category = GlossaryCategory.METHOD,
            shortDefinition = "Método de repaso inteligente que te vuelve a mostrar cada palabra justo antes de que la olvides.",
            detailedExplanation = "SRS (Spaced Repetition System) con cajas de Leitner clasifica tu vocabulario del nivel 0 al 5. Cuando aciertas una palabra, sube de caja y se espacia su siguiente repaso (1, 3, 7, 14 y 30 días); si fallas, baja para reforzarla antes.",
            matchPatterns = listOf(
                "Sistema Leitner SRS",
                "Repaso SRS",
                "SRS"
            )
        )
    )

    private val termsById: Map<String, GlossaryTerm> = terms.associateBy { it.id }

    // Mapa en minúsculas (Unicode) -> GlossaryTerm, priorizando patrones más largos primero.
    private val normalizedPatternToTerm: Map<String, GlossaryTerm>
    private val matcherRegex: Regex
    private val matchCache = ConcurrentHashMap<String, List<GlossaryMatch>>()

    init {
        val patternPairs = terms
            .flatMap { term -> term.matchPatterns.map { pattern -> pattern to term } }
            .sortedByDescending { (pattern, _) -> pattern.length }

        normalizedPatternToTerm = LinkedHashMap<String, GlossaryTerm>(patternPairs.size).apply {
            for ((pattern, term) in patternPairs) {
                putIfAbsent(pattern.lowercase(), term)
            }
        }

        val alternation = patternPairs
            .map { (pattern, _) -> Regex.escape(pattern) }
            .distinct()
            .joinToString("|")

        // (?iu): case-insensitive con soporte completo Unicode (acentos españoles y cirílico)
        // Límites de palabra Unicode: ni letra ni dígito inmediatamente antes o después.
        matcherRegex = Regex("(?iu)(?<![\\p{L}\\p{N}])(?:$alternation)(?![\\p{L}\\p{N}])")
    }

    fun getById(id: String): GlossaryTerm? = termsById[id]

    fun getRelatedTerms(term: GlossaryTerm): List<GlossaryTerm> =
        term.relatedTermIds.mapNotNull { termsById[it] }

    /**
     * Encuentra todas las apariciones no solapadas de términos del glosario en [text],
     * priorizando siempre frases más largas (p. ej. "vocales iotizadas" sobre "iotizadas").
     */
    fun findMatches(text: String): List<GlossaryMatch> {
        if (text.isBlank()) return emptyList()
        return matchCache.computeIfAbsent(text) { key ->
            matcherRegex.findAll(key).mapNotNull { result ->
                val term = normalizedPatternToTerm[result.value.lowercase()] ?: return@mapNotNull null
                GlossaryMatch(
                    start = result.range.first,
                    end = result.range.last + 1,
                    term = term
                )
            }.toList()
        }
    }
}
