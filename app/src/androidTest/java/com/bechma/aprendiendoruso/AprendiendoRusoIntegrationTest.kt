package com.bechma.aprendiendoruso

import android.app.UiAutomation
import android.content.Context
import android.os.ParcelFileDescriptor
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performFirstLinkClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.progress.ProgressStore
import com.bechma.aprendiendoruso.util.RussianKeyboardDetector
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

/**
 * Regla que reinicia DataStore en memoria y en disco antes de cada test
 * para garantizar ejecución completamente aislada y determinista.
 */
class ClearDataStoreRule : ExternalResource() {
    override fun before() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        runBlocking {
            ProgressStore(context).resetProgress()
        }
        RussianKeyboardDetector.resetDiagnosticsForTest()
    }
}

/**
 * Controlador de sistema para habilitar y deshabilitar realmente el subtipo de teclado ruso
 * del emulador/dispositivo durante las pruebas instrumentadas, permitiendo pruebas positivas
 * y negativas reales contra `InputMethodManager` y restaurando siempre la configuración al terminar.
 */
class RussianKeyboardDeviceRule : ExternalResource() {
    private var originalEnabledInputMethods: String? = null
    private var primaryImeId: String? = null
    private var russianSubtypeHashesByIme: Map<String, Set<String>> = emptyMap()
    private var preferredRussianSubtypeHash: String? = null

    override fun before() {
        originalEnabledInputMethods = null
    }

    override fun after() {
        val saved = originalEnabledInputMethods
        if (!saved.isNullOrBlank()) {
            writeEnabledInputMethods(saved)
        }
        RussianKeyboardDetector.resetDiagnosticsForTest()
    }

    /**
     * Habilita o deshabilita el teclado ruso real en los ajustes del sistema Android del emulador.
     */
    fun setRussianKeyboardEnabled(enabled: Boolean) {
        if (originalEnabledInputMethods == null) {
            originalEnabledInputMethods = readEnabledInputMethods()
            discoverRussianSubtypes()
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val currentSetting = readEnabledInputMethods()
        val entries = currentSetting.split(':').filter { it.isNotBlank() }

        val updated = if (enabled) {
            // Si el estado original ya tenía ruso, restaurarlo directamente preserva el subtipo nativo exacto de Gboard
            val original = originalEnabledInputMethods
            if (!original.isNullOrBlank() && containsAnyRussianHash(original)) {
                original
            } else {
                val targetIme = primaryImeId
                val targetHash = preferredRussianSubtypeHash
                require(!targetIme.isNullOrBlank() && !targetHash.isNullOrBlank()) {
                    "No se encontró ningún subtipo ruso instalado en los IMEs del emulador."
                }
                val hasTargetEntry = entries.any { entry ->
                    entry.split(';').firstOrNull() == targetIme
                }
                if (hasTargetEntry) {
                    entries.joinToString(":") { entry ->
                        val parts = entry.split(';').filter { it.isNotBlank() }
                        if (parts.firstOrNull() == targetIme) {
                            if (parts.contains(targetHash)) entry else "$entry;$targetHash"
                        } else {
                            entry
                        }
                    }
                } else {
                    (entries + "$targetIme;$targetHash").joinToString(":")
                }
            }
        } else {
            entries.joinToString(":") { entry ->
                val parts = entry.split(';').filter { it.isNotBlank() }
                val imeId = parts.firstOrNull() ?: return@joinToString entry
                val russianHashes = russianSubtypeHashesByIme[imeId].orEmpty()
                if (russianHashes.isEmpty()) {
                    entry
                } else {
                    val remaining = parts.drop(1).filterNot { it in russianHashes }
                    if (remaining.isEmpty()) imeId else "$imeId;${remaining.joinToString(";")}"
                }
            }
        }

        writeEnabledInputMethods(updated)
        waitForRussianKeyboardState(context, expectedEnabled = enabled)
    }

    private fun discoverRussianSubtypes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val map = mutableMapOf<String, MutableSet<String>>()

        val candidateImes = (imm.enabledInputMethodList.orEmpty() + imm.inputMethodList.orEmpty())
            .distinctBy { it.id }

        for (ime in candidateImes) {
            val hashes = mutableSetOf<String>()
            var bestCandidate: String? = null
            var bestScore = -1

            for (index in 0 until ime.subtypeCount) {
                val subtype = ime.getSubtypeAt(index)
                if (!subtype.mode.equals("keyboard", ignoreCase = true) && subtype.mode.isNotBlank()) {
                    continue
                }
                @Suppress("DEPRECATION")
                val tags = listOfNotNull(subtype.languageTag, subtype.locale)
                if (RussianKeyboardDetector.hasRussianLocaleTags(tags)) {
                    val hash = subtype.hashCode().toString()
                    hashes += hash
                    val score = when {
                        !subtype.languageTag.isNullOrBlank() && subtype.languageTag.equals("ru-RU", ignoreCase = true) -> 3
                        !subtype.languageTag.isNullOrBlank() -> 2
                        else -> 1
                    }
                    if (score > bestScore) {
                        bestScore = score
                        bestCandidate = hash
                    }
                }
            }
            if (hashes.isNotEmpty()) {
                map[ime.id] = hashes
                if (primaryImeId == null) {
                    primaryImeId = ime.id
                    preferredRussianSubtypeHash = bestCandidate
                }
            }
        }
        russianSubtypeHashesByIme = map
    }

    private fun containsAnyRussianHash(settingValue: String): Boolean {
        val entries = settingValue.split(':').filter { it.isNotBlank() }
        return entries.any { entry ->
            val parts = entry.split(';').filter { it.isNotBlank() }
            val imeId = parts.firstOrNull() ?: return@any false
            val russianHashes = russianSubtypeHashesByIme[imeId].orEmpty()
            parts.drop(1).any { it in russianHashes }
        }
    }

    private fun waitForRussianKeyboardState(context: Context, expectedEnabled: Boolean) {
        val deadline = System.currentTimeMillis() + 5_000L
        while (System.currentTimeMillis() < deadline) {
            if (RussianKeyboardDetector.hasRussianKeyboardEnabled(context) == expectedEnabled) {
                return
            }
            Thread.sleep(100L)
        }
        assertEquals(
            "El estado real del teclado ruso en el emulador no cambió al valor esperado ($expectedEnabled).",
            expectedEnabled,
            RussianKeyboardDetector.hasRussianKeyboardEnabled(context)
        )
    }

    private fun readEnabledInputMethods(): String {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        // En Android 14+ (targetSdk > 33) Settings.Secure.getString("enabled_input_methods") está restringido;
        // reconstruimos la lista exacta de IMEs y subtipos explícitos desde InputMethodManager (API pública).
        return imm.enabledInputMethodList.orEmpty().joinToString(":") { ime ->
            val explicitSubtypes = imm.getEnabledInputMethodSubtypeList(ime, false).orEmpty()
            if (explicitSubtypes.isEmpty()) {
                ime.id
            } else {
                "${ime.id};${explicitSubtypes.joinToString(";") { it.hashCode().toString() }}"
            }
        }
    }

    private fun writeEnabledInputMethods(value: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Nivel 1: Settings.Secure.putString directo (con WRITE_SECURE_SETTINGS en build debug; sin conflictos de UiAutomation)
        try {
            val updated = Settings.Secure.putString(
                context.contentResolver,
                Settings.Secure.ENABLED_INPUT_METHODS,
                value
            )
            if (updated) {
                return
            }
        } catch (_: SecurityException) {
            // Nivel 2: fallback via UiAutomation shell si el test se lanzó sin pre-otorgar WRITE_SECURE_SETTINGS
        }

        runShell("settings put secure enabled_input_methods $value")
        if (readEnabledInputMethods() != value) {
            runShell("settings put secure enabled_input_methods '$value'")
        }
    }

    private fun runShell(command: String): String {
        val uiAutomation = InstrumentationRegistry.getInstrumentation()
            .getUiAutomation(UiAutomation.FLAG_DONT_USE_ACCESSIBILITY)
        val pfd = uiAutomation.executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(pfd).bufferedReader().use { it.readText().trim() }
    }
}

/**
 * Pruebas de integración instrumentadas (Jetpack Compose UI + DataStore + navegación real + IME del sistema)
 * que verifican todos los casos de uso solicitados por el usuario en un dispositivo/emulador Android.
 */
@RunWith(AndroidJUnit4::class)
class AprendiendoRusoIntegrationTest {

    private val tabContentScrollMatcher = hasScrollAction() and !hasTestTag("main_tab_pager")

    @get:Rule(order = 0)
    val clearDataStoreRule = ClearDataStoreRule()

    @get:Rule(order = 1)
    val russianKeyboardRule = RussianKeyboardDeviceRule()

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigationHousesProgressAndReferencesInsideSettings() {
        // Barra inferior de 4 pestañas (sin Fuentes ni Progreso en primer nivel)
        composeRule.onNodeWithText("Ruta").assertIsDisplayed()
        composeRule.onNodeWithText("Cirílico").assertIsDisplayed()
        composeRule.onNodeWithText("Retos").assertIsDisplayed()
        composeRule.onNodeWithText("Ajustes").assertIsDisplayed()

        // No debe haber etiquetas verbosas de "fuentes verificadas" en la pantalla principal
        assertEquals(
            0,
            composeRule.onAllNodesWithText("fuentes verificadas", substring = true).fetchSemanticsNodes().size
        )

        // Abrir Ajustes y comprobar que Progreso y Fuentes están dentro
        composeRule.onNodeWithText("Ajustes").performClick()
        composeRule.onNodeWithText("Progreso y Logros").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Memoria a largo plazo (Sistema Leitner SRS)").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Volver").performClick()

        composeRule.onNodeWithText("Fuentes Verificadas y Open Data").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Fuentes (14)").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Volver").performClick()
    }

    @Test
    fun vocabShowsExampleSentenceWithMinimalLeftIconsAndRevealsTranslationOnTap() {
        // Abrir Unidad 1 -> pestaña Vocabulario
        composeRule.onAllNodesWithText("Estudiar").onFirst().performClick()
        composeRule.onNodeWithText("Vocabulario (7)").performClick()

        // Palabra principal y frase de ejemplo visibles, sin etiquetas verbosas
        composeRule.onNodeWithText("ма́ма").assertIsDisplayed()
        composeRule.onNodeWithText("Ма́ма там.").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Uso en una frase", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Traducción oculta", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("fuentes verificadas", substring = true).fetchSemanticsNodes().size)

        // Las traducciones NO deben mostrarse automáticamente por defecto
        assertEquals(0, composeRule.onAllNodesWithText("mamá").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Mamá está allí.").fetchSemanticsNodes().size)

        // Iconos de escucha 1x, 0.5x y traducción presentes
        assertTrue(composeRule.onAllNodesWithContentDescription("Escuchar 1x").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithContentDescription("Escuchar despacio 0.5x").fetchSemanticsNodes().isNotEmpty())

        // Pulsar el icono de traducción de la palabra (1º) y de la frase (2º)
        composeRule.onAllNodesWithContentDescription("Mostrar traducción")[0].performClick()
        composeRule.onNodeWithText("mamá").assertIsDisplayed()

        // Al revelar el 1º, el siguiente "Mostrar traducción" corresponde a la frase "Ма́ма там."
        composeRule.onAllNodesWithContentDescription("Mostrar traducción").onFirst().performClick()
        composeRule.onNodeWithText("Mamá está allí.").assertIsDisplayed()
    }

    @Test
    fun disablingHideTranslationsRemovesTranslateIconAndShowsTranslationsAutomatically() {
        // Ir a Ajustes y desactivar "Ocultar traducciones por defecto"
        composeRule.onNodeWithText("Ajustes").performClick()
        scrollToSettingsNode(hasTestTag("switch_hide_translations"))
        composeRule.onNodeWithTag("switch_hide_translations").assertIsOn().performClick()

        // Esperar emisión asíncrona de DataStore
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val node = composeRule.onNodeWithTag("switch_hide_translations").fetchSemanticsNode()
            node.config[SemanticsProperties.ToggleableState] == ToggleableState.Off
        }
        composeRule.onNodeWithTag("switch_hide_translations").assertIsOff()

        // Ir a Cirílico: las traducciones deben mostrarse automáticamente y el icono de traducción debe desaparecer
        composeRule.onNodeWithText("Cirílico").performClick()
        composeRule.onNodeWithText("«mamá»").assertIsDisplayed()
        composeRule.onNodeWithText("Mi mamá está ahora en casa.").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Mostrar traducción").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Ocultar traducción").fetchSemanticsNodes().size)

        // Verificar lo mismo en Unidad 1 -> Vocabulario
        composeRule.onNodeWithText("Ruta").performClick()
        composeRule.onAllNodesWithText("Estudiar").onFirst().performClick()
        composeRule.onNodeWithText("Vocabulario (7)").performClick()
        composeRule.onNodeWithText("mamá").assertIsDisplayed()
        composeRule.onNodeWithText("Mamá está allí.").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Mostrar traducción").fetchSemanticsNodes().size)
    }

    @Test
    fun settingsSupportsDarkModeTtsVoiceSelectionAndRemovesKeyboardHintsOption() {
        composeRule.onNodeWithText("Ajustes").performClick()

        // Los botones de apariencia son solo iconos (sin etiquetas de texto "Sistema"/"Claro"/"Oscuro")
        assertEquals(0, composeRule.onAllNodesWithText("Sistema").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Claro").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Oscuro").fetchSemanticsNodes().size)

        // Activar Modo Oscuro mediante el chip de icono y esperar persistencia DataStore
        composeRule.onNodeWithTag("theme_chip_dark").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val node = composeRule.onNodeWithTag("theme_chip_dark").fetchSemanticsNode()
            node.config.getOrElse(SemanticsProperties.Selected) { false }
        }
        composeRule.onNodeWithTag("theme_chip_dark").assertIsSelected()

        // Verificar tarjeta de Voz rusa (TTS nativo), icono de prueba por voz y ausencia del botón "Probar voz"
        composeRule.onAllNodes(tabContentScrollMatcher).onFirst().performScrollToNode(hasText("Voces del sistema"))
        composeRule.onNodeWithText("Voz rusa (TTS nativo)").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Probar voz predeterminada").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Probar voz").fetchSemanticsNodes().size)

        // La antigua opción de pistas del teclado integrado ya no debe existir
        composeRule.onAllNodes(tabContentScrollMatcher).onFirst()
            .performScrollToNode(hasText("Reiniciar todo el progreso"))
        assertEquals(
            0,
            composeRule.onAllNodesWithText("Pistas fonéticas en el teclado cirílico").fetchSemanticsNodes().size
        )
    }

    @Test
    fun settingsListsHumanNamedRussianVoicesAndPreviewsWithoutChangingSelection() {
        composeRule.onNodeWithText("Ajustes").performClick()

        // Esperar a que las voces TTS rusas se carguen con nombres humanos identificables
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Anna (Femenina · Offline)").fetchSemanticsNodes().isNotEmpty()
        }

        // Verificar que no aparezcan etiquetas técnicas opacas ni el alias duplicado
        listOf("(DFC", "(RUC", "(RUD", "(RUE", "(RUF", "(LOCAL", "Ruso del sistema").forEach { badTag ->
            assertEquals(
                "No debería mostrarse la etiqueta técnica '$badTag'",
                0,
                composeRule.onAllNodesWithText(badTag, substring = true).fetchSemanticsNodes().size
            )
        }

        // Desplazar hasta ver las 5 voces offline con nombres humanos y género
        composeRule.onAllNodes(tabContentScrollMatcher).onFirst()
            .performScrollToNode(hasText("Alekséi (Masculina · Offline)"))
        composeRule.onNodeWithText("Anna (Femenina · Offline)").assertIsDisplayed()
        composeRule.onNodeWithText("Elena (Femenina · Offline)").assertIsDisplayed()
        composeRule.onNodeWithText("Dmitri (Masculina · Offline)").assertIsDisplayed()
        composeRule.onNodeWithText("Irina (Femenina · Offline)").assertIsDisplayed()
        composeRule.onNodeWithText("Alekséi (Masculina · Offline)").assertIsDisplayed()

        // Predeterminada está seleccionada inicialmente
        composeRule.onNodeWithText("Predeterminada").assertIsSelected()

        // Pulsar el icono de altavoz junto a Irina reproduce muestra SIN cambiar la selección actual
        composeRule.onNodeWithContentDescription("Probar Irina (Femenina · Offline)")
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithText("Predeterminada").assertIsSelected()

        // Seleccionar Dmitri sí actualiza y persiste la voz elegida
        composeRule.onNodeWithText("Dmitri (Masculina · Offline)").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val node = composeRule.onNodeWithText("Dmitri (Masculina · Offline)").fetchSemanticsNode()
            node.config.getOrElse(SemanticsProperties.Selected) { false }
        }
        composeRule.onNodeWithText("Dmitri (Masculina · Offline)").assertIsSelected()
    }

    @Test
    fun settingsShowsSttOfflineDeleteAndCloudToggleFlow() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeRule.onNodeWithText("Ajustes").performClick()

        // Desplazar hasta la sección de preferencias para garantizar que el bloque STT quede completamente visible
        composeRule.onAllNodes(tabContentScrollMatcher).onFirst()
            .performScrollToNode(hasText("Preferencias de estudio"))

        // Esperar a que Android resuelva el estado del paquete offline ru-RU
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Eliminar modelo STT y volver a la nube").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Descargar ruso offline (STT)").fetchSemanticsNodes().isNotEmpty()
        }

        val hasOfflineInstalled = composeRule
            .onAllNodesWithText("Eliminar modelo STT y volver a la nube")
            .fetchSemanticsNodes()
            .isNotEmpty()

        if (hasOfflineInstalled) {
            // 1) Estado offline activo: muestra estado y botón para eliminar modelo y volver a la nube
            composeRule.onAllNodes(tabContentScrollMatcher).onFirst()
                .performScrollToNode(hasText("Eliminar modelo STT y volver a la nube"))
            composeRule.onNodeWithText("usando modelo offline ru-RU instalado", substring = true)
                .assertIsDisplayed()
            composeRule.onNodeWithText("Eliminar modelo STT y volver a la nube")
                .assertIsDisplayed()

            // 2) Al cambiar a modo nube, la UI refleja modo nube y ofrece "Usar offline" + "Eliminar modelo"
            runBlocking {
                ProgressStore(context).setPreferCloudStt(true)
            }
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithText("Usar offline").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onAllNodes(tabContentScrollMatcher).onFirst()
                .performScrollToNode(hasText("Usar offline"))
            composeRule.onNodeWithText("usando la nube (online)", substring = true).assertIsDisplayed()
            composeRule.onNodeWithText("Usar offline").assertIsDisplayed()
            composeRule.onNodeWithText("Eliminar modelo").assertIsDisplayed()

            // 3) Pulsar "Usar offline" vuelve a activar el modelo offline persistido en DataStore
            composeRule.onNodeWithText("Usar offline").performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithText("Eliminar modelo STT y volver a la nube").fetchSemanticsNodes().isNotEmpty()
            }
            val preferCloudAfter = runBlocking { ProgressStore(context).progressFlow.first().preferCloudStt }
            assertFalse("preferCloudStt debe volver a false al pulsar Usar offline", preferCloudAfter)
        } else {
            // En un emulador sin paquete offline instalado, ofrece descargarlo
            composeRule.onAllNodes(tabContentScrollMatcher).onFirst()
                .performScrollToNode(hasText("Descargar ruso offline (STT)"))
            composeRule.onNodeWithText("Descargar ruso offline (STT)").assertIsDisplayed()
        }
    }

    @Test
    fun cyrillicWritingChallengeUsesNativeKeyboardWithoutIntegratedKeyboard() {
        // Entrar a Retos -> Taller de Escritura Cirílica
        composeRule.onNodeWithText("Retos").performClick()
        composeRule.onNodeWithText("Taller de Escritura Cirílica").performClick()

        // Debe aparecer el campo nativo y NO el antiguo teclado integrado ("Borrar todo" / "Espacio")
        composeRule.onNodeWithText("Escribe en cirílico").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Borrar todo").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Espacio").fetchSemanticsNodes().size)

        // Escribir en cirílico y comprobar respuesta
        composeRule.onNodeWithText("Escribe en cirílico").performTextInput("мама")
        composeRule.onNodeWithText("Comprobar escritura").performClick()

        // Aparece la tarjeta de resultado y el botón Siguiente reto
        composeRule.onNodeWithText("Siguiente reto").assertIsDisplayed()
    }

    @Test
    fun openDataStarterPackImportsAndLaunchesPlayableSession() {
        composeRule.onNodeWithText("Ajustes").performClick()
        composeRule.onNodeWithText("Fuentes Verificadas y Open Data").performClick()
        composeRule.onNodeWithText("Open Data (0)").performClick()

        composeRule.onNodeWithText("Importar paquete inicial verificado (offline)").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Open Data (6)").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Open Data (6)").assertIsDisplayed()

        // Desplazar en el LazyColumn principal (primer scrollable) hasta Mi Mazo Abierto y pulsar Jugar
        composeRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasText("Jugar"))
        composeRule.onNodeWithText("Jugar").performClick()
        composeRule.onNodeWithContentDescription("Salir").assertIsDisplayed()
    }

    @Test
    fun russianKeyboardDisabledShowsToastWarningInWritingChallengeAndFreeLab() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Caso negativo: deshabilitar realmente el teclado ruso en el emulador
        russianKeyboardRule.setRussianKeyboardEnabled(false)
        assertFalse(RussianKeyboardDetector.hasRussianKeyboardEnabled(context))
        RussianKeyboardDetector.resetDiagnosticsForTest()

        // 1) Abrir Taller de Escritura Cirílica -> debe disparar el Toast de recomendación
        composeRule.onNodeWithText("Retos").performClick()
        composeRule.onNodeWithText("Taller de Escritura Cirílica").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            RussianKeyboardDetector.lastDetectionResult != null
        }

        assertEquals(false, RussianKeyboardDetector.lastDetectionResult)
        assertEquals(1, RussianKeyboardDetector.lastWarningShownCount)
        assertEquals(
            RussianKeyboardDetector.MISSING_KEYBOARD_TOAST_MESSAGE,
            RussianKeyboardDetector.lastWarningMessage
        )

        // 2) Salir y abrir Cirílico -> Pizarra libre -> también debe avisar si sigue deshabilitado
        composeRule.onNodeWithContentDescription("Salir").performClick()
        composeRule.onNodeWithText("Cirílico").performClick()
        composeRule.onAllNodes(tabContentScrollMatcher)[1].performScrollToNode(hasText("Pizarra libre"))
        composeRule.onNodeWithText("Pizarra libre").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            RussianKeyboardDetector.lastWarningShownCount >= 2
        }
        assertEquals(2, RussianKeyboardDetector.lastWarningShownCount)
    }

    @Test
    fun russianKeyboardEnabledDoesNotShowToastWarningInWritingChallenge() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Caso positivo: habilitar realmente el teclado ruso en el emulador
        russianKeyboardRule.setRussianKeyboardEnabled(true)
        assertTrue(RussianKeyboardDetector.hasRussianKeyboardEnabled(context))
        RussianKeyboardDetector.resetDiagnosticsForTest()

        // Abrir Taller de Escritura Cirílica -> NO debe mostrar Toast de advertencia
        composeRule.onNodeWithText("Retos").performClick()
        composeRule.onNodeWithText("Taller de Escritura Cirílica").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            RussianKeyboardDetector.lastDetectionResult != null
        }

        assertEquals(true, RussianKeyboardDetector.lastDetectionResult)
        assertEquals(0, RussianKeyboardDetector.lastWarningShownCount)
        assertNull(RussianKeyboardDetector.lastWarningMessage)
    }

    @Test
    fun glossaryUnderlinedTermsOpenInformativePopupAndNavigateRelatedConcepts() {
        // Desplazar en Ruta hasta la Unidad 3 (Alfabeto III: Cirílico Completo) y pulsar su botón "Estudiar"
        composeRule.onAllNodes(tabContentScrollMatcher).onFirst()
            .performScrollToNode(hasTestTag("study_unit_u3_cyrillic_complete"))
        composeRule.onNodeWithTag("study_unit_u3_cyrillic_complete")
            .assertIsDisplayed()
            .performClick()

        // El concepto de vocales iotizadas debe mostrarse con enlace interactivo
        composeRule.onNodeWithText("Parejas de vocales: duras vs. suaves (iotizadas)")
            .assertIsDisplayed()
            .performFirstLinkClick()

        // Se abre el pop-up informativo con la definición de "Vocales iotizadas"
        composeRule.onNodeWithTag("glossary_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Vocales iotizadas").assertIsDisplayed()
        composeRule.onNodeWithText("Comparación con el español").assertIsDisplayed()

        // Desplazar dentro del pop-up y navegar al concepto relacionado "Palatalización"
        composeRule.onNodeWithText("Palatalización")
            .performScrollTo()
            .performClick()
        composeRule.onNodeWithText("Palatalización (consonante blanda)").assertIsDisplayed()

        // Volver al concepto anterior y cerrar con "Entendido"
        composeRule.onNodeWithContentDescription("Concepto anterior").performClick()
        composeRule.onNodeWithText("Vocales iotizadas").assertIsDisplayed()

        composeRule.onNodeWithText("Entendido").performClick()
        assertEquals(0, composeRule.onAllNodesWithText("Entendido").fetchSemanticsNodes().size)
    }

    @Test
    fun mainScreenHidesProgressCardAndDailyChallengeForNow() {
        // La pantalla principal (Ruta) no debe mostrar el cuadrado de progreso ni el Reto Diario duplicado
        composeRule.onNodeWithText("Ruta de aprendizaje desde cero").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("XP totales", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Iniciado Cirílico", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Reto Diario", substring = true).fetchSemanticsNodes().size)

        // El Reto Diario sigue disponible en la parte superior de la pestaña Retos
        composeRule.onNodeWithText("Retos").performClick()
        composeRule.onNodeWithText("Reto Diario Inteligente (SRS)").assertIsDisplayed()
    }

    private fun scrollToSettingsNode(matcher: androidx.compose.ui.test.SemanticsMatcher) {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodes(tabContentScrollMatcher).onFirst().performScrollToNode(matcher)
            composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun enablingSlowAudioDefaultHidesSlowButtonsAndUsesSlowModeOnMainSpeaker() {
        // Ir a Ajustes y activar "Audio lento por defecto (0.5x)"
        composeRule.onNodeWithText("Ajustes").performClick()
        scrollToSettingsNode(hasTestTag("switch_slow_audio"))
        composeRule.onNodeWithTag("switch_slow_audio").assertIsOff().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            val node = composeRule.onNodeWithTag("switch_slow_audio").fetchSemanticsNode()
            node.config[SemanticsProperties.ToggleableState] == ToggleableState.On
        }
        composeRule.onNodeWithTag("switch_slow_audio").assertIsOn()

        // En Cirílico: desaparece el botón 0.5x y el altavoz principal reproduce a 0.5x
        composeRule.onNodeWithText("Cirílico").performClick()
        assertTrue(composeRule.onAllNodesWithContentDescription("Escuchar 0.5x").fetchSemanticsNodes().isNotEmpty())
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Escuchar 1x").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Escuchar despacio 0.5x").fetchSemanticsNodes().size)

        // En Unidad 1 -> Vocabulario: tampoco aparece el botón 0.5x
        composeRule.onNodeWithText("Ruta").performClick()
        composeRule.onAllNodesWithText("Estudiar").onFirst().performClick()
        composeRule.onNodeWithText("Vocabulario (7)").performClick()
        assertTrue(composeRule.onAllNodesWithContentDescription("Escuchar 0.5x").fetchSemanticsNodes().isNotEmpty())
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Escuchar despacio 0.5x").fetchSemanticsNodes().size)

        // En un reto (Taller de Escritura): RussianAudioControls muestra solo el altavoz (0.5x), sin botón 0.5x adicional
        composeRule.onNodeWithContentDescription("Volver").performClick()
        composeRule.onNodeWithText("Retos").performClick()
        composeRule.onNodeWithText("Taller de Escritura Cirílica").performClick()
        composeRule.onNodeWithContentDescription("Escuchar en ruso (0.5x)").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithContentDescription("Escuchar despacio 0.5x").fetchSemanticsNodes().size)
    }

    @Test
    fun challengeFeedbackHidesXpByDefaultAndTogglesExampleTranslationFromCornerIcon() {
        val unit1Vocab = CurriculumRepository.getUnit("u1_cyrillic_friends")!!.vocabItems
        fun clickCorrectUnit1Option() {
            val item = unit1Vocab.firstOrNull { vocab ->
                composeRule.onAllNodesWithText(vocab.russianStressed).fetchSemanticsNodes().isNotEmpty()
            }
            assertTrue("Se esperaba una palabra de la Unidad 1 visible", item != null)
            composeRule.onNodeWithText(item!!.spanish).performClick()
        }

        // Abrir Reto de la Unidad 1 (comienza con preguntas de Traducción rápida)
        composeRule.onAllNodesWithText("Reto").onFirst().performClick()
        clickCorrectUnit1Option()

        // Por defecto: oculta "+12 XP", muestra "Ej.: " sin la traducción (" — "), y muestra el icono de traducción arriba a la derecha
        composeRule.onNodeWithText("¡Correcto!").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("+12 XP", substring = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Ej.: ", substring = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText(" — ", substring = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("feedback_translate_icon").assertIsDisplayed().performClick()

        // Al pulsar el icono de traducción aparece la traducción al lado tras " — "
        composeRule.onNodeWithText(" — ", substring = true).assertIsDisplayed()

        // Salir, ir a Ajustes y desactivar "Ocultar ganancia de experiencia (XP)"
        composeRule.onNodeWithContentDescription("Salir").performClick()
        composeRule.onNodeWithText("Ajustes").performClick()
        scrollToSettingsNode(hasTestTag("switch_hide_xp_gain"))
        composeRule.onNodeWithTag("switch_hide_xp_gain").assertIsOn().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            val node = composeRule.onNodeWithTag("switch_hide_xp_gain").fetchSemanticsNode()
            node.config[SemanticsProperties.ToggleableState] == ToggleableState.Off
        }

        // Volver a abrir Reto de Unidad 1 y acertar: ahora debe mostrar "+12 XP"
        composeRule.onNodeWithText("Ruta").performClick()
        composeRule.onAllNodesWithText("Reto").onFirst().performClick()
        clickCorrectUnit1Option()
        composeRule.onNodeWithText("¡Correcto! +12 XP").assertIsDisplayed()
    }

    @Test
    fun mainTabsSupportHorizontalSwipeGesturesAcrossAllFourTabs() {
        // Inicio en Ruta
        composeRule.onNodeWithText("Ruta de aprendizaje desde cero").assertIsDisplayed()

        // Arrastrar a la izquierda: Ruta -> Cirílico
        composeRule.onNodeWithTag("main_tab_pager").performTouchInput { swipeLeft() }
        composeRule.onNodeWithText("Laboratorio Cirílico (33 letras)").assertIsDisplayed()

        // Arrastrar a la izquierda: Cirílico -> Retos
        composeRule.onNodeWithTag("main_tab_pager").performTouchInput { swipeLeft() }
        composeRule.onNodeWithText("Arena de Juegos y Retos").assertIsDisplayed()

        // Arrastrar a la izquierda: Retos -> Ajustes
        composeRule.onNodeWithTag("main_tab_pager").performTouchInput { swipeLeft() }
        composeRule.onNodeWithText("Configuración").assertIsDisplayed()

        // Arrastrar a la derecha: Ajustes -> Retos
        composeRule.onNodeWithTag("main_tab_pager").performTouchInput { swipeRight() }
        composeRule.onNodeWithText("Arena de Juegos y Retos").assertIsDisplayed()
    }

    @Test
    fun phoneticHintAndAlphabetOmitRedundantAfiPrefix() {
        // En Cirílico no debe aparecer el prefijo "AFI:" antes de la transcripción fonética
        composeRule.onNodeWithText("Cirílico").performClick()
        assertEquals(0, composeRule.onAllNodesWithText("AFI:", substring = true).fetchSemanticsNodes().size)

        // En Taller de Escritura Cirílica -> Ver pista fonética, la pista no debe prefijar "AFI "
        composeRule.onNodeWithText("Retos").performClick()
        composeRule.onNodeWithText("Taller de Escritura Cirílica").performClick()
        composeRule.onNodeWithText("Ver pista fonética").performClick()

        composeRule.onNodeWithText("Pronunciación:", substring = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("AFI ", substring = true).fetchSemanticsNodes().size)
    }

    @Test
    fun listeningChallengeKeepsAudioControlsWithoutRevealingWordAtTopAfterAnswering() {
        // Abrir Retos -> Entrenamiento Auditivo
        composeRule.onNodeWithText("Retos").performClick()
        composeRule.onAllNodes(tabContentScrollMatcher).onFirst()
            .performScrollToNode(hasText("Entrenamiento Auditivo"))
        composeRule.onNodeWithText("Entrenamiento Auditivo").performClick()

        // Antes de responder: se muestra el aviso de escucha y el icono de audio, sin palabra revelada arriba
        composeRule.onNodeWithText("Pulsa para escuchar la palabra rusa").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Escuchar en ruso").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodes(hasTestTag("prompt_highlight_ru")).fetchSemanticsNodes().size)

        // Pulsar una opción cualquiera (los botones de opción contienen paréntesis con la traducción)
        composeRule.onAllNodesWithText("(", substring = true).onFirst().performClick()
        composeRule.onNodeWithText("Siguiente reto").assertIsDisplayed()

        // Tras responder: sigue mostrándose el icono de escuchar y NO se revela la palabra arriba
        composeRule.onNodeWithText("Pulsa para escuchar la palabra rusa").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Escuchar en ruso").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodes(hasTestTag("prompt_highlight_ru")).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodes(hasTestTag("prompt_highlight_ipa")).fetchSemanticsNodes().size)
    }

    @Test
    fun sessionSummaryShowsRussianWithoutOpeningExclamationAndSpanishOnSecondLineWithoutParentheses() {
        // Completar Reto de Voz y Pronunciación (5 preguntas) marcando "Lo pronuncié bien"
        composeRule.onNodeWithText("Retos").performClick()
        composeRule.onNodeWithText("Reto de Voz y Pronunciación").performClick()

        repeat(5) { idx ->
            composeRule.onNodeWithText("Lo pronuncié bien").performScrollTo().performClick()
            val nextLabel = if (idx == 4) "Ver resumen" else "Siguiente reto"
            composeRule.onNodeWithText(nextLabel).performScrollTo().performClick()
        }

        // Verificar pantalla de resumen: ruso sin "¡" en línea 1, español sin paréntesis en línea 2, trofeo y confeti
        composeRule.onNodeWithTag("summary_confetti").assertIsDisplayed()
        composeRule.onNodeWithTag("summary_trophy").assertIsDisplayed()
        assertEquals(
            "Celebración #1",
            composeRule.onNodeWithTag("summary_trophy").fetchSemanticsNode()
                .config[SemanticsProperties.StateDescription]
        )
        composeRule.onNodeWithTag("summary_russian_title").assertIsDisplayed()
        composeRule.onNodeWithText("Молоде́ц!").assertIsDisplayed()
        composeRule.onNodeWithTag("summary_spanish_subtitle").assertIsDisplayed()
        composeRule.onNodeWithText("¡Bien hecho!").assertIsDisplayed()

        // Pulsar el trofeo vuelve a reproducir la animación de celebración (confeti + zoom del trofeo)
        composeRule.onNodeWithTag("summary_trophy").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule.onNodeWithTag("summary_trophy").fetchSemanticsNode()
                .config[SemanticsProperties.StateDescription] == "Celebración #2"
        }

        // No debe aparecer el formato antiguo con "¡" ruso ni paréntesis
        assertEquals(0, composeRule.onAllNodesWithText("¡Молоде́ц!", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("(¡Bien hecho!)", substring = true).fetchSemanticsNodes().size)
    }
}
