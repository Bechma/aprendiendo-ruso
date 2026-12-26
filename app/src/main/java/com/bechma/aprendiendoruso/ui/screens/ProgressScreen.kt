package com.bechma.aprendiendoruso.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.model.UserProgress
import com.bechma.aprendiendoruso.domain.SrsEngine
import com.bechma.aprendiendoruso.ui.theme.ForestSuccess

@Composable
fun ProgressScreen(
    progress: UserProgress,
    onToggleSlowAudio: () -> Unit,
    onToggleKeyboardHints: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rank = remember(progress.totalXp) { SrsEngine.calculateRank(progress.totalXp) }
    val achievements = remember(progress) { SrsEngine.computeAchievements(progress) }
    val totalVocab = CurriculumRepository.allVocabItems.size
    val seenVocab = progress.srsItems.size
    val masteredVocab = progress.srsItems.values.count { it.box >= 3 }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Tu Progreso y Logros",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        // Resumen numérico
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    label = "Experiencia",
                    value = "${progress.totalXp} XP",
                    sub = "Nivel ${rank.levelNumber}",
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Racha",
                    value = "${progress.streakDays} d",
                    sub = "${progress.completedGameSessions} sesiones",
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "Vocabulario",
                    value = "$seenVocab/$totalVocab",
                    sub = "$masteredVocab firmes",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Distribución de cajas SRS (Repetición Espaciada)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Memoria a largo plazo (Sistema Leitner SRS)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Cada palabra sube de caja al acertar y vuelve a repasarse cuando está a punto de olvidarse.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val boxLabels = listOf(
                        0 to "Caja 0 · Recién vista / reforzar",
                        1 to "Caja 1 · Repaso en 1 día",
                        2 to "Caja 2 · Repaso en 3 días",
                        3 to "Caja 3 · Afianzada (7 días)",
                        4 to "Caja 4 · Sólida (14 días)",
                        5 to "Caja 5 · Dominada (30 días)"
                    )
                    boxLabels.forEach { (boxIdx, label) ->
                        val count = progress.srsItems.values.count { it.box == boxIdx }
                        val fraction = if (totalVocab == 0) 0f else count.toFloat() / totalVocab.toFloat()
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    "$count",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = if (boxIdx >= 3) ForestSuccess else MaterialTheme.colorScheme.primary,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        // Logros
        item {
            Text(
                text = "Logros",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(achievements, key = { it.id }) { ach ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (ach.unlocked) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ),
                border = BorderStroke(
                    1.dp,
                    if (ach.unlocked) ForestSuccess.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (ach.unlocked) MaterialTheme.colorScheme.tertiaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Icon(
                            imageVector = if (ach.unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (ach.unlocked) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ach.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            ach.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = ach.progressLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (ach.unlocked) ForestSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Preferencias de aprendizaje
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Preferencias de estudio",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Audio lento por defecto (0.65x)", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Facilita distinguir sílabas y palatalización al inicio.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = progress.slowAudioDefault,
                            onCheckedChange = { onToggleSlowAudio() }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pistas fonéticas en el teclado cirílico", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Desactívalas cuando ya memorices las teclas ЙЦУКЕН.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = progress.showPhoneticHintsOnKeyboard,
                            onCheckedChange = { onToggleKeyboardHints() }
                        )
                    }
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reiniciar todo el progreso")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("¿Reiniciar progreso?") },
            text = { Text("Se borrarán tus XP, racha, unidades completadas y el historial de repetición espaciada.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    }
                ) { Text("Sí, reiniciar") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
