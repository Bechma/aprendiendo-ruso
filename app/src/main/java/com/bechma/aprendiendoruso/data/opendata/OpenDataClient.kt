package com.bechma.aprendiendoruso.data.opendata

import com.bechma.aprendiendoruso.data.model.ImportedOpenEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Cliente ligero de datos abiertos para consultar e importar vocabulario y frases reales desde:
 * - Tatoeba API pública (oraciones paralelas ruso ↔ español, licencia CC BY 2.0 FR)
 * - OpenRussian API pública (diccionario morfológico, acentos tónicos, frecuencia y nivel CEFR, CC BY-SA)
 */
object OpenDataClient {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Convierte la notación de acento con apóstrofo de OpenRussian (p. ej. "до'ма", "говори'ть")
     * en tilde académica Unicode (combining acute U+0301: "до́ма", "говори́ть").
     */
    fun convertOpenRussianStress(raw: String): String {
        val sb = StringBuilder(raw.length)
        for (ch in raw) {
            if (ch == '\'') {
                sb.append('\u0301')
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Busca oraciones paralelas reales ruso ↔ español en la API pública de Tatoeba.
     */
    suspend fun searchTatoeba(query: String, limit: Int = 10): Result<List<ImportedOpenEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(query.trim(), "UTF-8")
                val url =
                    "https://tatoeba.org/en/api_v0/search?from=rus&to=spa&query=$encoded&trans_filter=limit&sort=relevance"
                val body = httpGet(url)
                parseTatoebaResponse(body, limit)
            }
        }

    /**
     * Parsea la respuesta JSON de Tatoeba API v0 (expuesto como función pura para tests unitarios).
     */
    fun parseTatoebaResponse(rawJson: String, limit: Int = 10): List<ImportedOpenEntry> {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val results = root["results"]?.jsonArray ?: return emptyList()
        val parsed = mutableListOf<ImportedOpenEntry>()

        for (element in results) {
            if (parsed.size >= limit) break
            val obj = element.jsonObject
            val id = obj["id"]?.jsonPrimitive?.intOrNull ?: continue
            val ruText = obj["text"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (ruText.isBlank()) continue
            val license = obj["license"]?.jsonPrimitive?.contentOrNull ?: "CC BY 2.0 FR"
            val translations = obj["translations"]?.jsonArray ?: continue

            val spaText = extractSpanishTranslation(translations) ?: continue
            parsed += ImportedOpenEntry(
                id = "tatoeba_$id",
                provider = "Tatoeba",
                russianStressed = ruText,
                russianPlain = ruText,
                translation = spaText,
                metadataLabel = "Oración real #$id · Ruso ↔ Español",
                license = license,
                sourceUrl = "https://tatoeba.org/es/sentences/show/$id"
            )
        }
        return parsed
    }

    private fun extractSpanishTranslation(translations: JsonArray): String? {
        for (bucket in translations) {
            val list = bucket as? JsonArray ?: continue
            for (item in list) {
                val tObj = item as? JsonObject ?: continue
                if (tObj["lang"]?.jsonPrimitive?.contentOrNull == "spa") {
                    val txt = tObj["text"]?.jsonPrimitive?.contentOrNull?.trim()
                    if (!txt.isNullOrBlank()) return txt
                }
            }
        }
        return null
    }

    /**
     * Busca entradas léxicas en la API pública de OpenRussian con acento tónico, frecuencia y nivel CEFR.
     */
    suspend fun searchOpenRussian(query: String, limit: Int = 10): Result<List<ImportedOpenEntry>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(query.trim(), "UTF-8")
                val url = "https://api.openrussian.org/suggestions?q=$encoded&lang=en"
                val body = httpGet(url)
                parseOpenRussianResponse(body, limit)
            }
        }

    /**
     * Parsea la respuesta JSON de OpenRussian suggestions (expuesto como función pura para tests).
     */
    fun parseOpenRussianResponse(rawJson: String, limit: Int = 10): List<ImportedOpenEntry> {
        val root = json.parseToJsonElement(rawJson).jsonObject
        val words = root["result"]?.jsonObject?.get("words")?.jsonArray ?: return emptyList()
        val parsed = mutableListOf<ImportedOpenEntry>()

        for (element in words) {
            if (parsed.size >= limit) break
            val w = element.jsonObject["word"]?.jsonObject ?: continue
            val id = w["id"]?.jsonPrimitive?.intOrNull ?: continue
            val rawRu = w["ru"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            if (rawRu.isBlank()) continue

            val stressed = convertOpenRussianStress(rawRu)
            val plain = rawRu.replace("'", "")
            val type = w["type"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val level = w["level"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val rank = w["rank"]?.jsonPrimitive?.intOrNull
            val gender = w["noun"]?.jsonObject?.get("gender")?.jsonPrimitive?.contentOrNull

            val translationsList = mutableListOf<String>()
            w["tls"]?.jsonArray?.forEach { group ->
                (group as? JsonArray)?.forEach { item ->
                    item.jsonPrimitive.contentOrNull?.let { if (it.isNotBlank()) translationsList += it }
                }
            }
            val translationStr = translationsList.distinct().take(3).joinToString(", ")
                .ifBlank { "Entrada léxica OpenRussian" }

            val metaParts = buildList {
                if (level.isNotBlank()) add("Nivel $level")
                if (type.isNotBlank()) {
                    val typeEs = when (type) {
                        "noun" -> if (gender != null) "sustantivo ($gender.)" else "sustantivo"
                        "verb" -> "verbo"
                        "adjective" -> "adjetivo"
                        "adverb" -> "adverbio"
                        else -> type
                    }
                    add(typeEs)
                }
                if (rank != null) add("Frecuencia #$rank")
            }

            var exRu: String? = null
            var exTr: String? = null
            w["tls2"]?.jsonArray?.forEach { tlObj ->
                if (exRu == null) {
                    val examples = (tlObj as? JsonObject)?.get("examples")?.jsonArray
                    val firstEx = examples?.firstOrNull() as? JsonObject
                    val nativeRaw = firstEx?.get("native")?.jsonPrimitive?.contentOrNull?.trim()
                    val translatedRaw = firstEx?.get("translated")?.jsonPrimitive?.contentOrNull?.trim()
                    if (!nativeRaw.isNullOrBlank()) {
                        exRu = convertOpenRussianStress(nativeRaw)
                        exTr = translatedRaw
                    }
                }
            }

            val urlSlug = URLEncoder.encode(plain, "UTF-8")
            parsed += ImportedOpenEntry(
                id = "openrussian_$id",
                provider = "OpenRussian",
                russianStressed = stressed,
                russianPlain = plain,
                translation = translationStr,
                metadataLabel = metaParts.joinToString(" · ").ifBlank { "Diccionario OpenRussian" },
                license = "CC BY-SA (OpenRussian)",
                sourceUrl = "https://en.openrussian.org/ru/$urlSlug",
                exampleSentenceRu = exRu,
                exampleSentenceTranslation = exTr
            )
        }
        return parsed
    }

    /**
     * Paquete inicial verificado offline (frases reales Tatoeba CC BY 2.0 FR y lemas A2 OpenRussian)
     * para poder importar y practicar incluso sin conexión.
     */
    val curatedStarterPack: List<ImportedOpenEntry> = listOf(
        ImportedOpenEntry(
            id = "tatoeba_pack_1",
            provider = "Tatoeba",
            russianStressed = "Я учу́ ру́сский язы́к.",
            russianPlain = "Я учу русский язык.",
            translation = "Estoy aprendiendo ruso.",
            metadataLabel = "Paquete inicial · Ruso ↔ Español",
            license = "CC BY 2.0 FR",
            sourceUrl = "https://tatoeba.org/es/sentences/search?from=rus&to=spa&query=%D1%80%D1%83%D1%81%D1%81%D0%BA%D0%B8%D0%B9"
        ),
        ImportedOpenEntry(
            id = "tatoeba_pack_2",
            provider = "Tatoeba",
            russianStressed = "Извини́те, где метро́?",
            russianPlain = "Извините, где метро?",
            translation = "Disculpe, ¿dónde está el metro?",
            metadataLabel = "Paquete inicial · Supervivencia A1",
            license = "CC BY 2.0 FR",
            sourceUrl = "https://tatoeba.org/es/sentences/search?from=rus&to=spa&query=%D0%BC%D0%B5%D1%82%D1%80%D0%BE"
        ),
        ImportedOpenEntry(
            id = "tatoeba_pack_3",
            provider = "Tatoeba",
            russianStressed = "Мне о́чень нра́вится эта кни́га.",
            russianPlain = "Мне очень нравится эта книга.",
            translation = "Me gusta mucho este libro.",
            metadataLabel = "Paquete inicial · Caso Dativo A2",
            license = "CC BY 2.0 FR",
            sourceUrl = "https://tatoeba.org/es/sentences/search?from=rus&to=spa&query=%D0%BD%D1%80%D0%B0%D0%B2%D0%B8%D1%82%D1%81%D1%8F"
        ),
        ImportedOpenEntry(
            id = "openrussian_pack_1",
            provider = "OpenRussian",
            russianStressed = "до́ма",
            russianPlain = "дома",
            translation = "en casa (adverbio)",
            metadataLabel = "Nivel A1 · adverbio · Frecuencia #261",
            license = "CC BY-SA (OpenRussian)",
            sourceUrl = "https://en.openrussian.org/ru/%D0%B4%D0%BE%D0%BC%D0%B0",
            exampleSentenceRu = "Сего́дня ве́чером я бу́ду до́ма.",
            exampleSentenceTranslation = "Esta tarde estaré en casa."
        ),
        ImportedOpenEntry(
            id = "openrussian_pack_2",
            provider = "OpenRussian",
            russianStressed = "домо́й",
            russianPlain = "домой",
            translation = "hacia casa (dirección)",
            metadataLabel = "Nivel A1 · adverbio · Frecuencia #294",
            license = "CC BY-SA (OpenRussian)",
            sourceUrl = "https://en.openrussian.org/ru/%D0%B4%D0%BE%D0%BC%D0%BE%D0%B9",
            exampleSentenceRu = "По́сле рабо́ты я иду́ домо́й.",
            exampleSentenceTranslation = "Después del trabajo voy a casa."
        ),
        ImportedOpenEntry(
            id = "openrussian_pack_3",
            provider = "OpenRussian",
            russianStressed = "путеше́ствовать",
            russianPlain = "путешествовать",
            translation = "viajar",
            metadataLabel = "Nivel A2 · verbo · Vocabulario de viaje",
            license = "CC BY-SA (OpenRussian)",
            sourceUrl = "https://en.openrussian.org/ru/%D0%BF%D1%83%D1%82%D0%B5%D1%88%D0%B5%D1%81%D1%82%D0%B2%D0%BE%D0%B2%D0%B0%D1%82%D1%8C",
            exampleSentenceRu = "Я о́чень люблю́ путеше́ствовать на по́езде.",
            exampleSentenceTranslation = "Me encanta viajar en tren."
        )
    )

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 9_000
            readTimeout = 10_000
            setRequestProperty("User-Agent", "AprendiendoRusoAndroid/1.1 (+https://github.com/Bechma/aprendiendo-ruso)")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code al consultar $urlStr")
            }
            text
        } finally {
            conn.disconnect()
        }
    }
}
