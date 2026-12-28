package com.bechma.aprendiendoruso.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bechma.aprendiendoruso.audio.RussianAudioEngine
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.model.LinguisticReference

/**
 * Clave de reproducción TTS actualmente activa (`texto|normal` o `texto|slow`).
 */
val LocalActiveAudioKey = compositionLocalOf<String?> { null }

/**
 * Indica si el usuario ha activado el audio lento (0.5x) por defecto en Ajustes.
 * Cuando es `true`, el icono principal de audio reproduce directamente a 0.5x y se oculta el botón adicional de 0.5x.
 */
val LocalSlowAudioDefault = compositionLocalOf { false }

/**
 * Línea de texto en ruso con iconos puros (sin fondo ni borde) siempre a la izquierda:
 * [Escuchar 1x] [Escuchar 0.5x] [Traducir] casi pegados.
 * Al pulsar el icono de traducción se revela u oculta el texto en español debajo.
 */
@Composable
fun RussianLineWithIcons(
    russianText: String,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    translation: String? = null,
    resetKey: Any = russianText,
    hideTranslationByDefault: Boolean = true,
    russianTextStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    russianColor: Color = MaterialTheme.colorScheme.onSurface,
    translationTextStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    trailingContent: (@Composable () -> Unit)? = null
) {
    var revealed by remember(resetKey, hideTranslationByDefault) {
        mutableStateOf(!hideTranslationByDefault)
    }
    val activeAudioKey = LocalActiveAudioKey.current
    val slowAudioDefault = LocalSlowAudioDefault.current
    val primaryAudioKey = remember(russianText, slowAudioDefault) {
        RussianAudioEngine.playbackKey(russianText, slow = slowAudioDefault)
    }
    val slowAudioKey = remember(russianText) { RussianAudioEngine.playbackKey(russianText, slow = true) }
    val isPrimaryPlaying = activeAudioKey == primaryAudioKey
    val isSlowPlaying = !slowAudioDefault && activeAudioKey == slowAudioKey

    val normalScale by animateFloatAsState(if (isPrimaryPlaying) 1.18f else 1f, label = "normalScale")
    val slowScale by animateFloatAsState(if (isSlowPlaying) 1.18f else 1f, label = "slowScale")
    val normalBg by animateColorAsState(
        if (isPrimaryPlaying) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "normalBg"
    )
    val slowBg by animateColorAsState(
        if (isSlowPlaying) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "slowBg"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Grupo de iconos minimalistas a la izquierda, casi pegados y sin apariencia de botón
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
                    .clickable(onClick = onPlayNormal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (slowAudioDefault) "Escuchar 0.5x" else "Escuchar 1x",
                    tint = if (isPrimaryPlaying) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
            if (!slowAudioDefault) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .scale(slowScale)
                        .clip(CircleShape)
                        .background(slowBg)
                        .clickable(onClick = onPlaySlow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SlowMotionVideo,
                        contentDescription = "Escuchar despacio 0.5x",
                        tint = if (isSlowPlaying) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (translation != null && hideTranslationByDefault) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { revealed = !revealed },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = if (revealed) "Ocultar traducción" else "Mostrar traducción",
                        tint = if (revealed) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(Modifier.width(6.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = russianText,
                style = russianTextStyle,
                color = russianColor
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (translation != null && (!hideTranslationByDefault || revealed)) {
                Text(
                    text = translation,
                    style = translationTextStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (trailingContent != null) {
            Spacer(Modifier.width(8.dp))
            trailingContent()
        }
    }
}

/**
 * Controles compactos solo con iconos para reproducir audio ruso a velocidad normal o lenta (0.5x).
 */
@Composable
fun RussianAudioControls(
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val slowAudioDefault = LocalSlowAudioDefault.current
    val iconSize = if (compact) 20.dp else 22.dp
    val buttonSize = if (compact) 40.dp else 44.dp
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalIconButton(
            onClick = onPlayNormal,
            modifier = Modifier.size(buttonSize),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (slowAudioDefault) "Escuchar en ruso (0.5x)" else "Escuchar en ruso",
                modifier = Modifier.size(iconSize)
            )
        }
        if (!slowAudioDefault) {
            OutlinedIconButton(
                onClick = onPlaySlow,
                modifier = Modifier.size(buttonSize),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.SlowMotionVideo,
                    contentDescription = "Escuchar despacio 0.5x",
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

/**
 * Insignia trazable que abre un panel con las referencias lingüísticas verificadas del elemento.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerifiedSourceChip(
    sourceIds: List<String>,
    modifier: Modifier = Modifier
) {
    val references = remember(sourceIds) { CurriculumRepository.getReferencesFor(sourceIds) }
    if (references.isEmpty()) return

    var showSheet by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.clickable { showSheet = true },
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (references.size == 1) "Fuente: ${references.first().organization}"
                else "${references.size} fuentes verificadas",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            ReferencesBottomSheetContent(
                references = references,
                onDismiss = { showSheet = false }
            )
        }
    }
}

@Composable
private fun ReferencesBottomSheetContent(
    references: List<LinguisticReference>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Referencias verificadas",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar")
            }
        }
        Text(
            text = "Todos los datos lingüísticos (ortografía, acentos, AFI y gramática) están respaldados por estas fuentes abiertas y gratuitas:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        references.forEachIndexed { idx, ref ->
            if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ref.url)))
                        } catch (_: Exception) {
                            // Sin navegador disponible
                        }
                    }
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ref.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Abrir enlace",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${ref.licenseOrAccess} · ${ref.language}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = ref.coverageSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

