package com.bechma.aprendiendoruso.util

import android.content.Context
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.annotation.VisibleForTesting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Detecta si el dispositivo tiene habilitado al menos un teclado / subtipo en idioma ruso (ru / ru-RU)
 * y muestra una recomendación discreta mediante Toast cuando no se detecta ninguno.
 */
object RussianKeyboardDetector {

    const val MISSING_KEYBOARD_TOAST_MESSAGE =
        "No se ha detectado un teclado en ruso. Por favor, habilítalo en los ajustes de teclado de tu dispositivo."

    @VisibleForTesting
    @Volatile
    var lastDetectionResult: Boolean? = null
        private set

    @VisibleForTesting
    @Volatile
    var lastWarningShownCount: Int = 0
        private set

    @VisibleForTesting
    @Volatile
    var lastWarningMessage: String? = null
        private set

    @VisibleForTesting
    fun resetDiagnosticsForTest() {
        lastDetectionResult = null
        lastWarningShownCount = 0
        lastWarningMessage = null
    }

    /**
     * Comprueba si alguna etiqueta de idioma corresponde a ruso (p. ej. "ru", "ru-RU", "ru_RU").
     */
    fun hasRussianLocaleTags(localeTags: Iterable<String>): Boolean {
        return localeTags.any { raw ->
            val normalized = raw.trim().lowercase().replace('_', '-')
            normalized == "ru" || normalized.startsWith("ru-")
        }
    }

    /**
     * Inspecciona los métodos de entrada y subtipos habilitados en Android (sin requerir permisos especiales).
     */
    fun hasRussianKeyboardEnabled(context: Context): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return false

        val detectedTags = mutableListOf<String>()
        val enabledImes = try {
            imm.enabledInputMethodList.orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        for (ime in enabledImes) {
            val subtypes = try {
                imm.getEnabledInputMethodSubtypeList(ime, true).orEmpty()
            } catch (_: Exception) {
                emptyList()
            }
            for (subtype in subtypes) {
                if (subtype.mode.equals("keyboard", ignoreCase = true) || subtype.mode.isBlank()) {
                    val langTag = subtype.languageTag
                    if (!langTag.isNullOrBlank()) {
                        detectedTags += langTag
                    }
                    @Suppress("DEPRECATION")
                    val legacyLocale = subtype.locale
                    if (!legacyLocale.isNullOrBlank()) {
                        detectedTags += legacyLocale
                    }
                }
            }
        }
        return hasRussianLocaleTags(detectedTags)
    }

    /**
     * Muestra un Toast recomendando habilitar el teclado ruso si no se detecta ninguno activo.
     * Devuelve `true` si se detectó teclado ruso, `false` si se mostró la recomendación.
     */
    fun warnIfMissingRussianKeyboard(context: Context): Boolean {
        val hasRussian = hasRussianKeyboardEnabled(context)
        recordAndWarnOnMain(context, hasRussian)
        return hasRussian
    }

    /**
     * Versión suspendida que ejecuta la consulta IPC a `InputMethodManager` fuera del hilo principal
     * para evitar caídas de fotogramas durante transiciones de navegación.
     */
    suspend fun warnIfMissingRussianKeyboardAsync(context: Context): Boolean {
        val appContext = context.applicationContext
        val hasRussian = withContext(Dispatchers.IO) {
            hasRussianKeyboardEnabled(appContext)
        }
        withContext(Dispatchers.Main) {
            recordAndWarnOnMain(appContext, hasRussian)
        }
        return hasRussian
    }

    private fun recordAndWarnOnMain(context: Context, hasRussian: Boolean) {
        lastDetectionResult = hasRussian
        if (!hasRussian) {
            lastWarningShownCount += 1
            lastWarningMessage = MISSING_KEYBOARD_TOAST_MESSAGE
            Toast.makeText(
                context.applicationContext,
                MISSING_KEYBOARD_TOAST_MESSAGE,
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
