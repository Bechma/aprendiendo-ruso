package com.bechma.aprendiendoruso.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.bechma.aprendiendoruso.audio.AudioEngineState
import com.bechma.aprendiendoruso.data.model.ChallengeType
import com.bechma.aprendiendoruso.domain.ChallengeQuestion
import com.bechma.aprendiendoruso.domain.CyrillicTextEvaluator
import com.bechma.aprendiendoruso.ui.components.GlossaryText
import com.bechma.aprendiendoruso.ui.components.RussianAudioControls
import com.bechma.aprendiendoruso.ui.components.RussianLineWithIcons
import com.bechma.aprendiendoruso.ui.theme.LocalAppSemanticColors
import com.bechma.aprendiendoruso.ui.viewmodel.ActiveSessionState
import com.bechma.aprendiendoruso.util.RussianKeyboardDetector
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChallengeSessionScreen(
    session: ActiveSessionState?,
    audioState: AudioEngineState,
    hideTranslationsByDefault: Boolean,
    hideXpGain: Boolean = true,
    onSpeakRussian: (String, Boolean) -> Unit,
    onStartListening: ((List<String>) -> Unit) -> Unit,
    onStopListening: () -> Unit,
    onCancelListening: () -> Unit = onStopListening,
    onClearAudioMessage: () -> Unit = {},
    onSubmitAnswer: (ChallengeQuestion, Boolean) -> Unit,
    onAdvance: () -> Unit,
    onClose: () -> Unit
) {
    if (session == null || session.questions.isEmpty()) {
        onClose()
        return
    }

    if (session.isCompleted) {
        SessionSummaryScreen(session = session, hideXpGain = hideXpGain, onDone = onClose)
        return
    }

    val question = session.questions[session.currentIndex]
    val progressFraction = (session.currentIndex.toFloat()) / session.questions.size.toFloat()
    val semantic = LocalAppSemanticColors.current

    // Estados locales por pregunta (se reinician al cambiar de pregunta)
    var answered by remember(question.id) { mutableStateOf(false) }
    var wasCorrect by remember(question.id) { mutableStateOf(false) }
    var selectedOption by remember(question.id) { mutableStateOf<String?>(null) }
    var feedbackBannerText by remember(question.id) { mutableStateOf<String?>(null) }
    var feedbackDetailNote by remember(question.id) { mutableStateOf<String?>(null) }
    var feedbackTranslationRevealed by remember(question.id, hideTranslationsByDefault) {
        mutableStateOf(!hideTranslationsByDefault)
    }

    // Estado para escritura
    var typedText by remember(question.id) { mutableStateOf("") }
    var showHint by remember(question.id) { mutableStateOf(false) }

    // Estado para constructor de frases (índices seleccionados de scrambledTokens)
    val selectedIndices = remember(question.id) { mutableStateListOf<Int>() }

    // Estado para reconocimiento de voz
    var spokenTranscript by remember(question.id) { mutableStateOf<String?>(null) }
    var spokenScore by remember(question.id) { mutableStateOf<Int?>(null) }

    val context = LocalContext.current
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && question is ChallengeQuestion.SpeakingPractice) {
            onStartListening { hypotheses ->
                val result = CyrillicTextEvaluator.evaluateSpokenHypotheses(hypotheses, question.phraseRuPlain)
                spokenTranscript = hypotheses.firstOrNull()
                spokenScore = result.similarityPercent
                if (result.isMatch && !answered) {
                    answered = true
                    wasCorrect = true
                    feedbackBannerText = null
                    feedbackDetailNote = "Coincidencia del ${result.similarityPercent}%."
                    onSubmitAnswer(question, true)
                } else {
                    feedbackBannerText = "Escuchado: «${hypotheses.firstOrNull().orEmpty()}» · ${result.similarityPercent}%. Inténtalo otra vez o autoevalúate."
                }
            }
        }
    }

    // Avisar una sola vez por sesión si no se detecta teclado ruso al llegar a un reto de escritura
    var warnedMissingKeyboard by remember(session.title) { mutableStateOf(false) }

    // Liberar reconocedor al salir de la pantalla
    DisposableEffect(Unit) {
        onDispose {
            onCancelListening()
            onClearAudioMessage()
        }
    }

    // Reproducir automáticamente en preguntas de escucha pura, vocabulario/lectura o práctica oral
    var autoPlayedForQuestion by remember(question.id) { mutableStateOf(false) }

    LaunchedEffect(question.id) {
        onCancelListening()
        onClearAudioMessage()
        if (question is ChallengeQuestion.CyrillicWriting && !warnedMissingKeyboard) {
            warnedMissingKeyboard = true
            RussianKeyboardDetector.warnIfMissingRussianKeyboardAsync(context)
        }
    }

    LaunchedEffect(question.id, audioState.ttsReady) {
        if (!autoPlayedForQuestion && audioState.ttsReady && shouldAutoPlayQuestionAudio(question)) {
            autoPlayedForQuestion = true
            onSpeakRussian(question.audioTextRu, false)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${session.title} · ${session.currentIndex + 1}/${session.questions.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        onCancelListening()
                        onClearAudioMessage()
                        onClose()
                    }) {
                        Icon(Icons.Filled.Close, contentDescription = "Salir")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tipo de reto
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "${question.type.labelEs} · ${question.type.skillEs}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            when (question) {
                is ChallengeQuestion.MultipleChoice -> {
                    GlossaryText(
                        text = question.promptEs,
                        style = MaterialTheme.typography.titleLarge
                    )

                    val showPromptAudio = question.audioTextRu.isNotBlank() && question.showAudioBeforeAnswer
                    val hasPromptCardContent = question.hideWrittenRussianUntilAnswered ||
                        !question.highlightRu.isNullOrBlank() ||
                        !question.highlightIpa.isNullOrBlank() ||
                        showPromptAudio

                    if (hasPromptCardContent) {
                        Card(
                            modifier = Modifier.testTag("multiple_choice_prompt_card"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!question.hideWrittenRussianUntilAnswered) {
                                    question.highlightRu?.takeIf { it.isNotBlank() }?.let { ru ->
                                        Text(
                                            text = ru,
                                            modifier = Modifier.testTag("prompt_highlight_ru"),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    question.highlightIpa?.takeIf { it.isNotBlank() }?.let { ipa ->
                                        Text(
                                            text = ipa,
                                            modifier = Modifier.testTag("prompt_highlight_ipa"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Pulsa para escuchar la palabra rusa",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (showPromptAudio) {
                                    RussianAudioControls(
                                        onPlayNormal = { onSpeakRussian(question.audioTextRu, false) },
                                        onPlaySlow = { onSpeakRussian(question.audioTextRu, true) }
                                    )
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEach { option ->
                            val isCorrectOpt = option == question.correctOption
                            val isWrongSelection = answered && option == selectedOption && !isCorrectOpt
                            val btnColors = when {
                                answered && isCorrectOpt -> ButtonDefaults.outlinedButtonColors(
                                    containerColor = semantic.successContainer,
                                    contentColor = semantic.onSuccessContainer,
                                    disabledContainerColor = semantic.successContainer,
                                    disabledContentColor = semantic.onSuccessContainer
                                )
                                isWrongSelection -> ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                    disabledContainerColor = MaterialTheme.colorScheme.errorContainer,
                                    disabledContentColor = MaterialTheme.colorScheme.onErrorContainer
                                )
                                else -> ButtonDefaults.outlinedButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val btnBorder = when {
                                answered && isCorrectOpt -> BorderStroke(1.5.dp, semantic.success)
                                isWrongSelection -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
                                else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            }
                            OutlinedButton(
                                onClick = {
                                    if (!answered) {
                                        val ok = option == question.correctOption
                                        selectedOption = option
                                        answered = true
                                        wasCorrect = ok
                                        feedbackBannerText = if (ok) null
                                        else "Respuesta correcta: ${question.correctOption}"
                                        feedbackDetailNote = null
                                        onSubmitAnswer(question, ok)
                                    }
                                },
                                enabled = !answered,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = btnColors,
                                border = btnBorder,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (answered && (isCorrectOpt || isWrongSelection)) FontWeight.SemiBold else FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                is ChallengeQuestion.CyrillicWriting -> {
                    val focusRequester = remember(question.id) { FocusRequester() }
                    val submitWriting = {
                        val eval = CyrillicTextEvaluator.evaluateWrittenAnswer(
                            userInput = typedText,
                            expected = question.expectedRuPlain,
                            acceptedAlternatives = question.acceptedAnswers
                        )
                        answered = true
                        wasCorrect = eval.isMatch
                        feedbackBannerText = if (eval.isMatch) null
                        else "Se escribe: ${question.expectedRuStressed}"
                        feedbackDetailNote = if (eval.isMatch && eval.usedYoFallback) {
                            "Con «ё» se escribe: ${question.expectedRuStressed}."
                        } else {
                            null
                        }
                        onSubmitAnswer(question, eval.isMatch)
                    }

                    LaunchedEffect(question.id) {
                        focusRequester.requestFocus()
                    }

                    GlossaryText(
                        text = question.promptEs,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RussianAudioControls(
                            onPlayNormal = { onSpeakRussian(question.audioTextRu, false) },
                            onPlaySlow = { onSpeakRussian(question.audioTextRu, true) },
                            compact = true
                        )
                        OutlinedButton(
                            onClick = { showHint = !showHint },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(if (showHint) "Ocultar pista" else "Ver pista fonética", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (showHint) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                GlossaryText(
                                    text = "Pronunciación: ${question.hintTransliteration} · ${question.hintIpa} · Empieza por «${question.expectedRuPlain.firstOrNull() ?: ""}»",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = typedText,
                        onValueChange = { if (!answered) typedText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        label = { Text("Escribe en cirílico") },
                        singleLine = true,
                        enabled = !answered,
                        textStyle = MaterialTheme.typography.titleLarge,
                        keyboardOptions = KeyboardOptions(
                            hintLocales = LocaleList("ru-RU"),
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (!answered && typedText.isNotBlank()) {
                                    submitWriting()
                                }
                            }
                        )
                    )

                    if (!answered) {
                        Button(
                            onClick = { submitWriting() },
                            enabled = typedText.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Text("Comprobar escritura", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                is ChallengeQuestion.SentenceBuilder -> {
                    Text(
                        text = "Construye la frase en ruso:",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "«${question.promptSpanishSentence}»",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    RussianAudioControls(
                        onPlayNormal = { onSpeakRussian(question.audioTextRu, false) },
                        onPlaySlow = { onSpeakRussian(question.audioTextRu, true) },
                        compact = true
                    )

                    // Zona de frase ensamblada
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        if (selectedIndices.isEmpty()) {
                            Text(
                                text = "Toca las palabras correctas en orden para formar la frase...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        } else {
                            FlowRow(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                selectedIndices.forEach { tokenIdx ->
                                    FilledTonalButton(
                                        onClick = { if (!answered) selectedIndices.remove(tokenIdx) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(question.scrambledTokens[tokenIdx], style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }
                    }

                    // Fichas disponibles
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        question.scrambledTokens.forEachIndexed { idx, token ->
                            val used = idx in selectedIndices
                            OutlinedButton(
                                onClick = { if (!answered && !used) selectedIndices.add(idx) },
                                enabled = !used && !answered,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(token, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    if (!answered) {
                        Button(
                            onClick = {
                                val built = selectedIndices.map { question.scrambledTokens[it] }.joinToString(" ")
                                val expected = question.expectedTokens.joinToString(" ")
                                val eval = CyrillicTextEvaluator.evaluateWrittenAnswer(built, expected)
                                answered = true
                                wasCorrect = eval.isMatch
                                feedbackBannerText = if (eval.isMatch) null
                                else "Frase correcta: ${question.fullRussianStressed}"
                                feedbackDetailNote = null
                                onSubmitAnswer(question, eval.isMatch)
                            },
                            enabled = selectedIndices.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Text("Comprobar frase", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                is ChallengeQuestion.SpeakingPractice -> {
                    Text(
                        text = "Escucha y pronuncia en voz alta:",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RussianLineWithIcons(
                                russianText = question.phraseRuStressed,
                                subtitle = "${question.ipa} · ${question.transliterationEs}",
                                translation = "«${question.meaningEs}»",
                                resetKey = "speak_tr_${question.id}",
                                hideTranslationByDefault = hideTranslationsByDefault,
                                onPlayNormal = { onSpeakRussian(question.audioTextRu, false) },
                                onPlaySlow = { onSpeakRussian(question.audioTextRu, true) },
                                russianTextStyle = MaterialTheme.typography.headlineMedium,
                                russianColor = MaterialTheme.colorScheme.primary,
                                translationTextStyle = MaterialTheme.typography.titleMedium
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(18.dp)
                                    )
                                    GlossaryText(
                                        text = "Consejo fonético: ${question.pronunciationTipEs}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    if (!answered) {
                        Button(
                            onClick = {
                                if (audioState.isListening) {
                                    onStopListening()
                                } else {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        onStartListening { hypotheses ->
                                            val result = CyrillicTextEvaluator.evaluateSpokenHypotheses(
                                                hypotheses,
                                                question.phraseRuPlain
                                            )
                                            spokenTranscript = hypotheses.firstOrNull()
                                            spokenScore = result.similarityPercent
                                            if (result.isMatch && !answered) {
                                                answered = true
                                                wasCorrect = true
                                                feedbackBannerText = null
                                                feedbackDetailNote = "Coincidencia del ${result.similarityPercent}%."
                                                onSubmitAnswer(question, true)
                                            } else {
                                                feedbackBannerText = "Escuchado: «${hypotheses.firstOrNull().orEmpty()}» · ${result.similarityPercent}%. Inténtalo otra vez o autoevalúate."
                                            }
                                        }
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = if (audioState.isListening) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                )
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = if (audioState.isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (audioState.isListening) "Detener escucha..." else "Hablar en ruso ahora",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        audioState.livePartialTranscript?.let { live ->
                            Text(
                                text = "Escuchado en vivo: «$live»",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        audioState.statusMessageEs?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (audioState.isListening || msg.startsWith("Procesando")) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }

                        if (spokenTranscript != null && !answered) {
                            Text(
                                text = "Reconocido: «$spokenTranscript» (similitud ${spokenScore ?: 0}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Respaldo de autoevaluación oral (útil offline o sin Google Speech)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    answered = true
                                    wasCorrect = false
                                    feedbackBannerText = "Guardado para repasar en SRS"
                                    feedbackDetailNote = null
                                    onSubmitAnswer(question, false)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Necesito repasar", style = MaterialTheme.typography.labelMedium)
                            }
                            FilledTonalButton(
                                onClick = {
                                    answered = true
                                    wasCorrect = true
                                    feedbackBannerText = null
                                    feedbackDetailNote = null
                                    onSubmitAnswer(question, true)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Lo pronuncié bien", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Panel de retroalimentación lingüística + botón Siguiente
            if (answered) {
                val panelContainer = if (wasCorrect) semantic.successContainer
                else MaterialTheme.colorScheme.errorContainer
                val panelContent = if (wasCorrect) semantic.onSuccessContainer
                else MaterialTheme.colorScheme.onErrorContainer
                val panelIconTint = if (wasCorrect) semantic.success
                else MaterialTheme.colorScheme.error
                val hasExampleTranslation = !question.feedbackExampleRu.isNullOrBlank() &&
                    !question.feedbackExampleTranslationEs.isNullOrBlank()
                val headerText = if (wasCorrect) {
                    if (hideXpGain) "¡Correcto!" else "¡Correcto! +12 XP"
                } else {
                    feedbackBannerText ?: "Revisa la regla"
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = panelContainer,
                        contentColor = panelContent
                    ),
                    border = BorderStroke(1.dp, panelIconTint.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (wasCorrect) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = panelIconTint
                                )
                                Text(
                                    text = headerText,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = panelContent
                                )
                            }
                            if (hasExampleTranslation && hideTranslationsByDefault) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (feedbackTranslationRevealed) panelIconTint.copy(alpha = 0.16f)
                                            else Color.Transparent
                                        )
                                        .clickable { feedbackTranslationRevealed = !feedbackTranslationRevealed }
                                        .testTag("feedback_translate_icon"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Translate,
                                        contentDescription = if (feedbackTranslationRevealed) "Ocultar traducción" else "Mostrar traducción",
                                        tint = if (feedbackTranslationRevealed) panelIconTint
                                        else panelContent.copy(alpha = 0.8f),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }

                        feedbackDetailNote?.let { note ->
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = panelContent
                            )
                        }

                        question.feedbackExampleRu?.takeIf { it.isNotBlank() }?.let { exampleRu ->
                            val showExampleTranslation = !hideTranslationsByDefault || feedbackTranslationRevealed
                            val formattedExample = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                    append("Ej.: ")
                                }
                                append(exampleRu)
                                if (showExampleTranslation && !question.feedbackExampleTranslationEs.isNullOrBlank()) {
                                    append(" — ")
                                    append(question.feedbackExampleTranslationEs)
                                }
                            }
                            Text(
                                text = formattedExample,
                                style = MaterialTheme.typography.bodyMedium,
                                color = panelContent
                            )
                        }

                        if (question is ChallengeQuestion.MultipleChoice &&
                            !question.showAudioBeforeAnswer &&
                            question.audioTextRu.isNotBlank()
                        ) {
                            RussianLineWithIcons(
                                russianText = question.audioTextRu,
                                onPlayNormal = { onSpeakRussian(question.audioTextRu, false) },
                                onPlaySlow = { onSpeakRussian(question.audioTextRu, true) },
                                modifier = Modifier.testTag("feedback_grammar_audio"),
                                resetKey = "feedback_audio_${question.id}",
                                hideTranslationByDefault = false,
                                russianTextStyle = MaterialTheme.typography.titleMedium,
                                russianColor = panelContent,
                                iconTint = panelContent,
                                secondaryIconTint = panelContent.copy(alpha = 0.85f)
                            )
                        }

                        if (question.explanationEs.isNotBlank()) {
                            GlossaryText(
                                text = question.explanationEs,
                                style = MaterialTheme.typography.bodyMedium,
                                color = panelContent
                            )
                        }

                        Button(
                            onClick = {
                                onCancelListening()
                                onClearAudioMessage()
                                onAdvance()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (session.currentIndex + 1 == session.questions.size) "Ver resumen" else "Siguiente reto",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

internal fun shouldAutoPlayQuestionAudio(question: ChallengeQuestion): Boolean {
    if (question.audioTextRu.isBlank()) return false
    return when (question) {
        is ChallengeQuestion.MultipleChoice ->
            question.hideWrittenRussianUntilAnswered ||
                question.type == ChallengeType.TRANSLATION_CHOICE
        is ChallengeQuestion.SpeakingPractice -> true
        is ChallengeQuestion.CyrillicWriting,
        is ChallengeQuestion.SentenceBuilder -> false
    }
}

private enum class ConfettiShape { RECT, CIRCLE, DIAMOND }

private data class ConfettiParticle(
    val angleRad: Float,
    val initialRadiusDp: Float,
    val maxSpreadDp: Float,
    val upwardLiftDp: Float,
    val gravityDp: Float,
    val swayAmplitudeDp: Float,
    val swayFrequency: Float,
    val swayPhase: Float,
    val widthDp: Float,
    val heightDp: Float,
    val initialRotationDeg: Float,
    val spinDeg: Float,
    val tumbleSpeed: Float,
    val colorIndex: Int,
    val shape: ConfettiShape
)

private fun buildConfettiParticles(seed: Int, count: Int = 34): List<ConfettiParticle> {
    val random = Random(seed)
    val shapes = ConfettiShape.entries
    return List(count) { index ->
        val baseAngle = (index.toFloat() / count.toFloat()) * (2f * PI.toFloat())
        val jitter = (random.nextFloat() - 0.5f) * 0.34f
        ConfettiParticle(
            angleRad = baseAngle + jitter,
            initialRadiusDp = 30f + random.nextFloat() * 14f,
            maxSpreadDp = 82f + random.nextFloat() * 112f,
            upwardLiftDp = 18f + random.nextFloat() * 34f,
            gravityDp = 78f + random.nextFloat() * 64f,
            swayAmplitudeDp = 4f + random.nextFloat() * 7f,
            swayFrequency = 5f + random.nextFloat() * 4f,
            swayPhase = random.nextFloat() * (2f * PI.toFloat()),
            widthDp = 6.5f + random.nextFloat() * 4.5f,
            heightDp = 3.5f + random.nextFloat() * 3f,
            initialRotationDeg = random.nextFloat() * 360f,
            spinDeg = (if (random.nextBoolean()) 1f else -1f) * (150f + random.nextFloat() * 240f),
            tumbleSpeed = 6f + random.nextFloat() * 7f,
            colorIndex = index % 5,
            shape = shapes[random.nextInt(shapes.size)]
        )
    }
}

@Composable
private fun SessionSummaryScreen(
    session: ActiveSessionState,
    hideXpGain: Boolean,
    onDone: () -> Unit
) {
    val total = (session.correctCount + session.wrongCount).coerceAtLeast(1)
    val accuracy = ((session.correctCount * 100) / total)
    val passed = accuracy >= 60
    val semantic = LocalAppSemanticColors.current

    var celebrationTrigger by remember { mutableIntStateOf(1) }
    val trophyScale = remember { Animatable(1f) }
    val confettiProgress = remember { Animatable(0f) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var trophyCenter by remember { mutableStateOf<Offset?>(null) }

    val confettiColors = listOf(
        semantic.success,
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.secondary,
        Color(0xFFFF8A80)
    )
    val particles = remember(celebrationTrigger) {
        buildConfettiParticles(seed = celebrationTrigger * 97 + 13)
    }

    LaunchedEffect(celebrationTrigger) {
        launch {
            trophyScale.snapTo(1f)
            trophyScale.animateTo(
                targetValue = 0.80f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
            trophyScale.animateTo(
                targetValue = 1.16f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            trophyScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            confettiProgress.snapTo(0f)
            confettiProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1_650, easing = LinearEasing)
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    rootOrigin = coords.positionInRoot()
                }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("summary_confetti")
            ) {
                val t = confettiProgress.value
                if (t > 0.001f && t < 0.999f) {
                    val origin = trophyCenter ?: Offset(size.width / 2f, size.height * 0.34f)
                    val fadeIn = (t / 0.07f).coerceIn(0f, 1f)
                    val fadeOut = ((1f - t) / 0.36f).coerceIn(0f, 1f)
                    val alpha = (fadeIn * fadeOut).coerceIn(0f, 1f)
                    val burstCurve = 1f - exp(-3.4f * t)

                    particles.forEach { p ->
                        val radialPx = p.initialRadiusDp.dp.toPx() + p.maxSpreadDp.dp.toPx() * burstCurve
                        val swayPx = sin(t * p.swayFrequency + p.swayPhase) * p.swayAmplitudeDp.dp.toPx() * t
                        val dx = cos(p.angleRad) * radialPx + swayPx
                        val dy = sin(p.angleRad) * radialPx -
                            p.upwardLiftDp.dp.toPx() * burstCurve +
                            p.gravityDp.dp.toPx() * t * t
                        val center = Offset(origin.x + dx, origin.y + dy)
                        val color = confettiColors[p.colorIndex % confettiColors.size].copy(alpha = alpha)

                        when (p.shape) {
                            ConfettiShape.CIRCLE -> {
                                drawCircle(
                                    color = color,
                                    radius = (p.widthDp * 0.42f).dp.toPx(),
                                    center = center
                                )
                            }
                            ConfettiShape.RECT -> {
                                val w = p.widthDp.dp.toPx()
                                val tumble = abs(cos(t * p.tumbleSpeed + p.swayPhase)).coerceAtLeast(0.28f)
                                val h = p.heightDp.dp.toPx() * tumble
                                rotate(
                                    degrees = p.initialRotationDeg + p.spinDeg * t,
                                    pivot = center
                                ) {
                                    drawRoundRect(
                                        color = color,
                                        topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                                        size = Size(w, h),
                                        cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                                    )
                                }
                            }
                            ConfettiShape.DIAMOND -> {
                                val s = (p.widthDp * 0.72f).dp.toPx()
                                rotate(
                                    degrees = 45f + p.initialRotationDeg + p.spinDeg * t,
                                    pivot = center
                                ) {
                                    drawRoundRect(
                                        color = color,
                                        topLeft = Offset(center.x - s / 2f, center.y - s / 2f),
                                        size = Size(s, s),
                                        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            val rel = coords.positionInRoot() - rootOrigin
                            trophyCenter = Offset(
                                x = rel.x + coords.size.width / 2f,
                                y = rel.y + coords.size.height / 2f
                            )
                        }
                        .graphicsLayer {
                            scaleX = trophyScale.value
                            scaleY = trophyScale.value
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Repetir celebración"
                        ) {
                            celebrationTrigger += 1
                        }
                        .semantics {
                            stateDescription = "Celebración #$celebrationTrigger"
                        }
                        .testTag("summary_trophy"),
                    shape = RoundedCornerShape(24.dp),
                    color = semantic.successContainer
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Repetir celebración del trofeo",
                        tint = semantic.success,
                        modifier = Modifier
                            .padding(20.dp)
                            .size(56.dp)
                    )
                }
                Spacer(Modifier.height(20.dp))
                if (passed) {
                    Text(
                        text = "Молоде́ц!",
                        modifier = Modifier.testTag("summary_russian_title"),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "¡Bien hecho!",
                        modifier = Modifier.testTag("summary_spanish_subtitle"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "¡Buen entrenamiento!",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryStat("Precisión", "$accuracy%", Modifier.weight(1f))
                    SummaryStat("Aciertos", "${session.correctCount}/$total", Modifier.weight(1f))
                    if (!hideXpGain) {
                        SummaryStat("Ganado", "+${session.earnedXp} XP", Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (session.unitId != null) {
                    Text(
                        text = if (passed) "Unidad completada: se ha desbloqueado la siguiente etapa de tu ruta."
                        else "Consigue al menos 60% de precisión para desbloquear la siguiente unidad.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Text("Continuar aprendiendo", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}
