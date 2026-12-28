package com.bechma.aprendiendoruso.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bechma.aprendiendoruso.audio.RussianAudioEngine
import com.bechma.aprendiendoruso.data.curriculum.LinguisticGlossary
import com.bechma.aprendiendoruso.data.model.GlossaryExample
import com.bechma.aprendiendoruso.data.model.GlossaryTerm

/**
 * Callback global para abrir el pop-up informativo de un término lingüístico del glosario.
 */
val LocalOpenGlossaryTerm = compositionLocalOf<((GlossaryTerm) -> Unit)?> { null }

/**
 * Texto enriquecido que subraya con una línea discontinua (rayas) los conceptos lingüísticos
 * del curso (p. ej. "iotizadas", "palatalizada", "ákaniye", "caso genitivo").
 * Al pulsar cualquier concepto subrayado se abre un pop-up informativo con su definición,
 * analogía en español y ejemplos rusos con audio.
 */
@Composable
fun GlossaryText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    underlineColor: Color = Color.Unspecified
) {
    val matches = remember(text) { LinguisticGlossary.findMatches(text) }
    if (matches.isEmpty()) {
        Text(
            text = text,
            modifier = modifier,
            color = color,
            style = style,
            fontWeight = fontWeight,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow
        )
        return
    }

    val globalOpener = LocalOpenGlossaryTerm.current
    var fallbackTerm by remember { mutableStateOf<GlossaryTerm?>(null) }
    val openTerm: (GlossaryTerm) -> Unit = remember(globalOpener) {
        { term ->
            if (globalOpener != null) {
                globalOpener(term)
            } else {
                fallbackTerm = term
            }
        }
    }

    val effectiveTextColor = color.takeOrElse {
        style.color.takeOrElse { LocalContentColor.current }
    }
    val isNeutralSurfaceText = effectiveTextColor == MaterialTheme.colorScheme.onSurface ||
        effectiveTextColor == MaterialTheme.colorScheme.onSurfaceVariant
    val resolvedUnderlineColor = underlineColor.takeOrElse {
        if (isNeutralSurfaceText) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
        } else {
            effectiveTextColor.copy(alpha = 0.75f)
        }
    }
    val baseWeight = fontWeight ?: style.fontWeight ?: FontWeight.Normal
    val termSpanStyle = remember(baseWeight) {
        SpanStyle(
            fontWeight = if (baseWeight.weight < FontWeight.Medium.weight) {
                FontWeight.Medium
            } else {
                null
            }
        )
    }

    val annotatedText = remember(text, matches, termSpanStyle, openTerm) {
        buildAnnotatedString {
            var cursor = 0
            for (match in matches) {
                if (match.start > cursor) {
                    append(text.substring(cursor, match.start))
                }
                val term = match.term
                val link = LinkAnnotation.Clickable(
                    tag = "glossary:${term.id}",
                    styles = TextLinkStyles(style = termSpanStyle),
                    linkInteractionListener = { openTerm(term) }
                )
                val linkStart = length
                append(text.substring(match.start, match.end))
                addLink(link, linkStart, length)
                cursor = match.end
            }
            if (cursor < text.length) {
                append(text.substring(cursor))
            }
        }
    }

    var textLayoutResult by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    val density = LocalDensity.current
    val dashParams = remember(density) {
        with(density) {
            val dashLength = 4.dp.toPx()
            val gapLength = 3.dp.toPx()
            Triple(
                1.5.dp.toPx(),
                3.dp.toPx(),
                PathEffect.dashPathEffect(floatArrayOf(dashLength, gapLength), 0f)
            )
        }
    }

    Text(
        text = annotatedText,
        modifier = modifier.drawBehind {
            val layout = textLayoutResult ?: return@drawBehind
            val (strokeWidth, baselineOffset, dashEffect) = dashParams

            for (match in matches) {
                if (match.start >= layout.layoutInput.text.length) continue
                val clampedEnd = match.end.coerceAtMost(layout.layoutInput.text.length)
                if (clampedEnd <= match.start) continue

                val startLine = layout.getLineForOffset(match.start)
                val endLine = layout.getLineForOffset((clampedEnd - 1).coerceAtLeast(match.start))

                for (line in startLine..endLine) {
                    var segStart = if (line == startLine) match.start else layout.getLineStart(line)
                    var segEnd = if (line == endLine) clampedEnd else layout.getLineEnd(line, visibleEnd = true)

                    while (segStart < segEnd && text[segStart].isWhitespace()) segStart++
                    while (segEnd > segStart && text[segEnd - 1].isWhitespace()) segEnd--
                    if (segStart >= segEnd) continue

                    val firstBox = layout.getBoundingBox(segStart)
                    val lastBox = layout.getBoundingBox(segEnd - 1)
                    val left = minOf(firstBox.left, lastBox.left)
                    val right = maxOf(firstBox.right, lastBox.right)
                    val y = (layout.getLineBaseline(line) + baselineOffset)
                        .coerceAtMost(layout.getLineBottom(line) - strokeWidth / 2f)

                    drawLine(
                        color = resolvedUnderlineColor,
                        start = Offset(left, y),
                        end = Offset(right, y),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                        pathEffect = dashEffect
                    )
                }
            }
        },
        color = color,
        style = style,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = overflow,
        onTextLayout = { textLayoutResult = it }
    )

    fallbackTerm?.let { term ->
        GlossaryTermDialog(
            term = term,
            canGoBack = false,
            onBack = { fallbackTerm = null },
            onSelectRelatedTerm = { fallbackTerm = it },
            onSpeakRussian = null,
            onDismiss = { fallbackTerm = null }
        )
    }
}

/**
 * Pop-up informativo que explica un concepto lingüístico con definición breve,
 * explicación detallada, comparación con el español, ejemplos escuchables y términos relacionados.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlossaryTermDialog(
    term: GlossaryTerm,
    canGoBack: Boolean,
    onBack: () -> Unit,
    onSelectRelatedTerm: (GlossaryTerm) -> Unit,
    onSpeakRussian: ((String, Boolean) -> Unit)?,
    onDismiss: () -> Unit
) {
    val relatedTerms = remember(term.id) { LinguisticGlossary.getRelatedTerms(term) }
    val scrollState = rememberScrollState()

    LaunchedEffect(term.id) {
        scrollState.scrollTo(0)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp)
                .heightIn(max = 640.dp)
                .testTag("glossary_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                // Cabecera: botón volver (si viene de término relacionado) + categoría + cerrar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (canGoBack) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Concepto anterior",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = term.category.labelEs,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar definición",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    text = term.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(10.dp))

                // Contenido desplazable
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Resumen rápido en 1 frase
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Text(
                                text = term.shortDefinition,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Explicación detallada
                    Text(
                        text = term.detailedExplanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Analogía con el español
                    term.spanishAnalogy?.let { analogy ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Comparación con el español",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Text(
                                    text = analogy,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    // Ejemplos en ruso con audio
                    if (term.examples.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Ejemplos en ruso",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            term.examples.forEach { example ->
                                GlossaryExampleRow(
                                    example = example,
                                    onSpeakRussian = onSpeakRussian
                                )
                            }
                        }
                    }

                    // Conceptos relacionados navegables
                    if (relatedTerms.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Ver también",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                relatedTerms.forEach { related ->
                                    SuggestionChip(
                                        onClick = { onSelectRelatedTerm(related) },
                                        label = {
                                            Text(
                                                text = related.title.substringBefore(" ("),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 11.dp)
                ) {
                    Text("Entendido", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun GlossaryExampleRow(
    example: GlossaryExample,
    onSpeakRussian: ((String, Boolean) -> Unit)?
) {
    val activeAudioKey = LocalActiveAudioKey.current
    val slowAudioDefault = LocalSlowAudioDefault.current
    val primaryAudioKey = remember(example.russianPlain, slowAudioDefault) {
        RussianAudioEngine.playbackKey(example.russianPlain, slow = slowAudioDefault)
    }
    val slowAudioKey = remember(example.russianPlain) {
        RussianAudioEngine.playbackKey(example.russianPlain, slow = true)
    }
    val isPrimaryPlaying = activeAudioKey == primaryAudioKey
    val isSlowPlaying = !slowAudioDefault && activeAudioKey == slowAudioKey

    val normalScale by animateFloatAsState(if (isPrimaryPlaying) 1.18f else 1f, label = "glossaryNormalScale")
    val slowScale by animateFloatAsState(if (isSlowPlaying) 1.18f else 1f, label = "glossarySlowScale")
    val normalBg by animateColorAsState(
        if (isPrimaryPlaying) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "glossaryNormalBg"
    )
    val slowBg by animateColorAsState(
        if (isSlowPlaying) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "glossarySlowBg"
    )

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (onSpeakRussian != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .scale(normalScale)
                            .clip(CircleShape)
                            .background(normalBg)
                            .clickable { onSpeakRussian(example.russianPlain, false) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Escuchar ${example.russianPlain}",
                            tint = if (isPrimaryPlaying) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    if (!slowAudioDefault) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .scale(slowScale)
                                .clip(CircleShape)
                                .background(slowBg)
                                .clickable { onSpeakRussian(example.russianPlain, true) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SlowMotionVideo,
                                contentDescription = "Escuchar despacio ${example.russianPlain}",
                                tint = if (isSlowPlaying) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = example.russianStressed,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = example.explanationEs,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
