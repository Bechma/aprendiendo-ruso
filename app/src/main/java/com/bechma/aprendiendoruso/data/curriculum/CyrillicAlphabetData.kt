package com.bechma.aprendiendoruso.data.curriculum

import com.bechma.aprendiendoruso.data.model.CyrillicGroup
import com.bechma.aprendiendoruso.data.model.CyrillicLetter

/**
 * Las 33 letras oficiales del alfabeto cirílico ruso con transcripción AFI (IPA),
 * guía fonética para hispanohablantes, ejemplos acentuados y trazabilidad a fuentes.
 */
object CyrillicAlphabetData {

    private val alphabetSources = listOf(
        ReferenceRegistry.WIKIPEDIA_ALPHABET,
        ReferenceRegistry.WIKIPEDIA_PHONOLOGY,
        ReferenceRegistry.WIKTIONARY_PRON,
        ReferenceRegistry.GRAMOTA_RU
    )

    val letters: List<CyrillicLetter> = listOf(
        CyrillicLetter(
            order = 1, upper = "А", lower = "а", nameRu = "а",
            ipa = "[a]", spanishApproximation = "a (como en 'casa')",
            isVowel = true, group = CyrillicGroup.TRUE_FRIENDS,
            exampleWordStressed = "ма́ма", exampleWordPlain = "мама",
            exampleIpa = "[ˈmamə]", exampleSpanish = "mamá",
            spanishSpeakerTip = "Letra amiga. Idéntica a la 'a' española cuando lleva acento.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 2, upper = "Б", lower = "б", nameRu = "бэ",
            ipa = "[b] / [bʲ]", spanishApproximation = "b (como en 'barco')",
            isVowel = false, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "брат", exampleWordPlain = "брат",
            exampleIpa = "[brat]", exampleSpanish = "hermano",
            spanishSpeakerTip = "Se parece a un '6' con techo. Al final de palabra suena como 'p' (хлеб -> jlep).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 3, upper = "В", lower = "в", nameRu = "вэ",
            ipa = "[v] / [vʲ]", spanishApproximation = "v labiodental (dientes sobre labio inferior)",
            isVowel = false, group = CyrillicGroup.FALSE_FRIENDS,
            exampleWordStressed = "вода́", exampleWordPlain = "вода",
            exampleIpa = "[vɐˈda]", exampleSpanish = "agua",
            spanishSpeakerTip = "¡Falso amigo! Parece 'B', pero suena como 'V' (como en inglés 'very'). Al final suena 'f'.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 4, upper = "Г", lower = "г", nameRu = "гэ",
            ipa = "[ɡ] / [ɡʲ]", spanishApproximation = "g suave (como en 'gato', nunca como 'j')",
            isVowel = false, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "го́род", exampleWordPlain = "город",
            exampleIpa = "[ˈɡorət]", exampleSpanish = "ciudad",
            spanishSpeakerTip = "Siempre suena suave como en 'gato' o 'guerra'. Al final de palabra se ensordece a 'k' (друг -> druk).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 5, upper = "Д", lower = "д", nameRu = "дэ",
            ipa = "[d] / [dʲ]", spanishApproximation = "d (como en 'dado')",
            isVowel = false, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "дом", exampleWordPlain = "дом",
            exampleIpa = "[dom]", exampleSpanish = "casa",
            spanishSpeakerTip = "Tiene dos patitas abajo. Al final de palabra se pronuncia como 't' (го́род -> górat).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 6, upper = "Е", lower = "е", nameRu = "е",
            ipa = "[je] / [ʲe]", spanishApproximation = "ye (al inicio o tras vocal) / e suavizando la consonante previa",
            isVowel = true, group = CyrillicGroup.TRUE_FRIENDS,
            exampleWordStressed = "нет", exampleWordPlain = "нет",
            exampleIpa = "[nʲet]", exampleSpanish = "no",
            spanishSpeakerTip = "Suena 'ye' al empezar palabra (есть -> yest). Sin acento suena cercano a 'i' (íkaniye).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 7, upper = "Ё", lower = "ё", nameRu = "ё",
            ipa = "[jo] / [ʲo]", spanishApproximation = "yo (siempre tónica)",
            isVowel = true, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "ёлка", exampleWordPlain = "ёлка",
            exampleIpa = "[ˈjoɫkə]", exampleSpanish = "abeto / árbol de Navidad",
            spanishSpeakerTip = "Regla de oro: la 'ё' SIEMPRE lleva el acento tónico de la palabra.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 8, upper = "Ж", lower = "ж", nameRu = "жэ",
            ipa = "[ʐ]", spanishApproximation = "como la 'j' francesa (bonjour) o 'll' rioplatense sonora",
            isVowel = false, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "жить", exampleWordPlain = "жить",
            exampleIpa = "[ʐɨtʲ]", exampleSpanish = "vivir",
            spanishSpeakerTip = "Consonante SIEMPRE dura. Haz vibrar las cuerdas vocales con la lengua ligeramente retraída.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 9, upper = "З", lower = "з", nameRu = "зэ",
            ipa = "[z] / [zʲ]", spanishApproximation = "z sonora (como zumbido de abeja, inglés 'zoo')",
            isVowel = false, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "здесь", exampleWordPlain = "здесь",
            exampleIpa = "[zdʲesʲ]", exampleSpanish = "aquí",
            spanishSpeakerTip = "Parece un número 3, pero es una 's' sonora vibrante (nunca como la 'z' de España).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 10, upper = "И", lower = "и", nameRu = "и",
            ipa = "[i]", spanishApproximation = "i (como en 'sí')",
            isVowel = true, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "и́мя", exampleWordPlain = "имя",
            exampleIpa = "[ˈimʲə]", exampleSpanish = "nombre",
            spanishSpeakerTip = "Parece una 'N' al revés. Suena igual que nuestra 'i' y suaviza la consonante anterior.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 11, upper = "Й", lower = "й", nameRu = "и кра́ткое",
            ipa = "[j]", spanishApproximation = "i semivocálica breve (como la 'y' en 'hoy' o 'rey')",
            isVowel = false, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "мой", exampleWordPlain = "мой",
            exampleIpa = "[moj]", exampleSpanish = "mi / mío",
            spanishSpeakerTip = "Se llama 'i breve'. Forma diptongos rápidos como 'мой' (moi) o 'чай' (chai).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 12, upper = "К", lower = "к", nameRu = "ка",
            ipa = "[k] / [kʲ]", spanishApproximation = "k / c fuerte (como en 'casa')",
            isVowel = false, group = CyrillicGroup.TRUE_FRIENDS,
            exampleWordStressed = "кот", exampleWordPlain = "кот",
            exampleIpa = "[kot]", exampleSpanish = "gato",
            spanishSpeakerTip = "Letra amiga. Igual que en español y sin aspiración fuerte como en inglés.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 13, upper = "Л", lower = "л", nameRu = "эль",
            ipa = "[ɫ] / [lʲ]", spanishApproximation = "l (oscura cuando es dura, como 'l' catalana/inglesa en 'all')",
            isVowel = false, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "ла́мпа", exampleWordPlain = "лампа",
            exampleIpa = "[ˈɫampə]", exampleSpanish = "lámpara",
            spanishSpeakerTip = "Puede aparecer en fuentes con punta arriba (Л) o techo plano. Suena más grave que la 'l' española salvo ante vocal suave.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 14, upper = "М", lower = "м", nameRu = "эм",
            ipa = "[m] / [mʲ]", spanishApproximation = "m (como en 'mano')",
            isVowel = false, group = CyrillicGroup.TRUE_FRIENDS,
            exampleWordStressed = "мо́ре", exampleWordPlain = "море",
            exampleIpa = "[ˈmorʲe]", exampleSpanish = "mar",
            spanishSpeakerTip = "Letra amiga. Exactamente igual que nuestra 'm'.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 15, upper = "Н", lower = "н", nameRu = "эн",
            ipa = "[n] / [nʲ]", spanishApproximation = "n (como en 'nube')",
            isVowel = false, group = CyrillicGroup.FALSE_FRIENDS,
            exampleWordStressed = "нос", exampleWordPlain = "нос",
            exampleIpa = "[nos]", exampleSpanish = "nariz",
            spanishSpeakerTip = "¡Falso amigo! Parece una 'H', pero SIEMPRE se pronuncia 'N'.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 16, upper = "О", lower = "о", nameRu = "о",
            ipa = "[o] (tónica) / [ɐ]~[ə] (átona)", spanishApproximation = "o (si lleva acento) / a corta (si es átona)",
            isVowel = true, group = CyrillicGroup.TRUE_FRIENDS,
            exampleWordStressed = "окно́", exampleWordPlain = "окно",
            exampleIpa = "[ɐkˈno]", exampleSpanish = "ventana",
            spanishSpeakerTip = "Clave del acento ruso (ákaniye): 'окно́' se pronuncia 'aknó', porque la primera 'о' no lleva acento.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 17, upper = "П", lower = "п", nameRu = "пэ",
            ipa = "[p] / [pʲ]", spanishApproximation = "p (como en 'pan')",
            isVowel = false, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "парк", exampleWordPlain = "парк",
            exampleIpa = "[park]", exampleSpanish = "parque",
            spanishSpeakerTip = "Igual que la letra griega Pi (Π). Recuérdala como una 'Puerta'.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 18, upper = "Р", lower = "р", nameRu = "эр",
            ipa = "[r] / [rʲ]", spanishApproximation = "r vibrante (como la 'r/rr' española)",
            isVowel = false, group = CyrillicGroup.FALSE_FRIENDS,
            exampleWordStressed = "ру́сский", exampleWordPlain = "русский",
            exampleIpa = "[ˈruskʲɪj]", exampleSpanish = "ruso (idioma / nacionalidad)",
            spanishSpeakerTip = "¡Falso amigo! Parece una 'P', pero es la 'R'. ¡Ventaja para hispanohablantes: ya dominamos este sonido!",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 19, upper = "С", lower = "с", nameRu = "эс",
            ipa = "[s] / [sʲ]", spanishApproximation = "s (como en 'sol')",
            isVowel = false, group = CyrillicGroup.FALSE_FRIENDS,
            exampleWordStressed = "спаси́бо", exampleWordPlain = "спасибо",
            exampleIpa = "[spɐˈsʲibə]", exampleSpanish = "gracias",
            spanishSpeakerTip = "¡Falso amigo! Parece una 'C', pero SIEMPRE suena como 'S', nunca como 'k'.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 20, upper = "Т", lower = "т", nameRu = "тэ",
            ipa = "[t] / [tʲ]", spanishApproximation = "t (como en 'taza')",
            isVowel = false, group = CyrillicGroup.TRUE_FRIENDS,
            exampleWordStressed = "там", exampleWordPlain = "там",
            exampleIpa = "[tam]", exampleSpanish = "allí",
            spanishSpeakerTip = "Letra amiga en imprenta. Ojo: en cursiva manuscrita la 'т' minúscula parece una 'm'.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 21, upper = "У", lower = "у", nameRu = "у",
            ipa = "[u]", spanishApproximation = "u (como en 'luna')",
            isVowel = true, group = CyrillicGroup.FALSE_FRIENDS,
            exampleWordStressed = "у́тро", exampleWordPlain = "утро",
            exampleIpa = "[ˈutrə]", exampleSpanish = "mañana (parte del día)",
            spanishSpeakerTip = "¡Falso amigo! Parece una 'Y', pero SIEMPRE es la vocal 'U'.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 22, upper = "Ф", lower = "ф", nameRu = "эф",
            ipa = "[f] / [fʲ]", spanishApproximation = "f (como en 'fuego')",
            isVowel = false, group = CyrillicGroup.NEW_CONSONANTS,
            exampleWordStressed = "фо́то", exampleWordPlain = "фото",
            exampleIpa = "[ˈfotə]", exampleSpanish = "foto",
            spanishSpeakerTip = "Letra griega Fi (Φ). Suena exactamente como la 'f' española.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 23, upper = "Х", lower = "х", nameRu = "ха",
            ipa = "[x] / [xʲ]", spanishApproximation = "j española (como en 'jamón' o 'ojo')",
            isVowel = false, group = CyrillicGroup.FALSE_FRIENDS,
            exampleWordStressed = "хорошо́", exampleWordPlain = "хорошо",
            exampleIpa = "[xərɐˈʂo]", exampleSpanish = "bien",
            spanishSpeakerTip = "¡Falso amigo y ventaja hispana! Parece 'X', pero suena como nuestra 'J' (algo más suave).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 24, upper = "Ц", lower = "ц", nameRu = "цэ",
            ipa = "[ts]", spanishApproximation = "ts (como en 'pizza' o 'tsunami')",
            isVowel = false, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "центр", exampleWordPlain = "центр",
            exampleIpa = "[tsɛntr]", exampleSpanish = "centro",
            spanishSpeakerTip = "Se pronuncia en un solo golpe 'ts'. Es siempre consonante dura.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 25, upper = "Ч", lower = "ч", nameRu = "че",
            ipa = "[tɕ]", spanishApproximation = "ch suave (como en 'chico')",
            isVowel = false, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "чай", exampleWordPlain = "чай",
            exampleIpa = "[tɕaj]", exampleSpanish = "té",
            spanishSpeakerTip = "Parece un número 4. Suena como nuestra 'ch', pero siempre suave (palatalizada).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 26, upper = "Ш", lower = "ш", nameRu = "ша",
            ipa = "[ʂ]", spanishApproximation = "sh dura (como pedir silencio 'shhh', con lengua atrás)",
            isVowel = false, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "шко́ла", exampleWordPlain = "школа",
            exampleIpa = "[ˈʂkoɫə]", exampleSpanish = "escuela",
            spanishSpeakerTip = "Consonante SIEMPRE dura. Suena más grave que la 'sh' inglesa.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 27, upper = "Щ", lower = "щ", nameRu = "ща",
            ipa = "[ɕː]", spanishApproximation = "sh larga y suave (sonriendo, lengua hacia el paladar)",
            isVowel = false, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "борщ", exampleWordPlain = "борщ",
            exampleIpa = "[borɕː]", exampleSpanish = "borsch (sopa tradicional)",
            spanishSpeakerTip = "Es como 'Ш' con una colita, pero más larga, suave y aguda (siempre palatal).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 28, upper = "Ъ", lower = "ъ", nameRu = "твёрдый знак",
            ipa = "[-]", spanishApproximation = "(sin sonido propio; separa y mantiene dura la consonante)",
            isVowel = false, isSign = true, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "объе́кт", exampleWordPlain = "объект",
            exampleIpa = "[ɐbˈjekt]", exampleSpanish = "objeto / proyecto",
            spanishSpeakerTip = "Signo duro: aparece entre un prefijo y una vocal iotizada (е, ё, ю, я) para hacer una breve pausa y evitar suavizar la consonante.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 29, upper = "Ы", lower = "ы", nameRu = "ы",
            ipa = "[ɨ]", spanishApproximation = "entre 'i' y 'u' (di 'i' retirando la lengua hacia atrás)",
            isVowel = true, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "сыр", exampleWordPlain = "сыр",
            exampleIpa = "[sɨr]", exampleSpanish = "queso",
            spanishSpeakerTip = "El sonido más célebre del ruso: coloca los labios como para 'i' pero echa el cuerpo de la lengua atrás como para 'u'.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 30, upper = "Ь", lower = "ь", nameRu = "мя́гкий знак",
            ipa = "[ʲ]", spanishApproximation = "(sin sonido propio; suaviza/palataliza la consonante anterior)",
            isVowel = false, isSign = true, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "мать", exampleWordPlain = "мать",
            exampleIpa = "[matʲ]", exampleSpanish = "madre",
            spanishSpeakerTip = "Signo blando: pega el centro de la lengua al paladar al pronunciar la consonante previa (como la diferencia entre 'n' y 'ñ').",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 31, upper = "Э", lower = "э", nameRu = "э",
            ipa = "[ɛ]", spanishApproximation = "e abierta y seca (como en 'era', sin 'y' delante)",
            isVowel = true, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "э́то", exampleWordPlain = "это",
            exampleIpa = "[ˈɛtə]", exampleSpanish = "esto / eso",
            spanishSpeakerTip = "A diferencia de 'Е' (ye), la 'Э' siempre suena simplemente 'e'. Muy frecuente en 'э́то' (esto).",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 32, upper = "Ю", lower = "ю", nameRu = "ю",
            ipa = "[ju] / [ʲu]", spanishApproximation = "yu (como en 'yuca') / u suavizando la consonante",
            isVowel = true, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "люблю́", exampleWordPlain = "люблю",
            exampleIpa = "[lʲʊbˈlʲu]", exampleSpanish = "amo / me encanta",
            spanishSpeakerTip = "Suena 'yu' al inicio (юг -> yug, sur) y suaviza la consonante cuando va detrás de una.",
            sourceIds = alphabetSources
        ),
        CyrillicLetter(
            order = 33, upper = "Я", lower = "я", nameRu = "я",
            ipa = "[ja] / [ʲa]", spanishApproximation = "ya (como en 'llave') / a suavizando la consonante",
            isVowel = true, group = CyrillicGroup.SIBILANTS_PALATALS,
            exampleWordStressed = "я", exampleWordPlain = "я",
            exampleIpa = "[ja]", exampleSpanish = "yo",
            spanishSpeakerTip = "Parece una 'R' al revés. Por sí sola es el pronombre 'yo' (я).",
            sourceIds = alphabetSources
        )
    )
}
