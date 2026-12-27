package com.bechma.aprendiendoruso.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.bechma.aprendiendoruso.audio.AudioEngineState
import com.bechma.aprendiendoruso.audio.OfflineSttStatus
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.model.AppThemeMode
import com.bechma.aprendiendoruso.data.model.UserProgress
import com.bechma.aprendiendoruso.domain.SrsEngine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    progress: UserProgress,
    audioState: AudioEngineState,
    onOpenProgress: () -> Unit,
    onOpenReferences: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectRussianVoice: (String?) -> Unit,
    onRefreshVoices: () -> Unit,
    onTestVoice: () -> Unit,
    onDownloadOfflineRussianStt: () -> Unit = {},
    onToggleHideTranslations: () -> Unit,
    onToggleSlowAudio: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rank = remember(progress.totalXp) { SrsEngine.calculateRank(progress.totalXp) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Configuración",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Accede a tu progreso, fuentes lingüísticas verificadas, modo oscuro y preferencias de estudio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Accesos directos: Progreso y Fuentes
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SettingsNavigationCard(
                    icon = Icons.Filled.BarChart,
                    title = "Progreso y Logros",
                    subtitle = "Nivel ${rank.levelNumber} · ${progress.totalXp} XP · Racha ${progress.streakDays} d · Cajas SRS",
                    onClick = onOpenProgress
                )
                SettingsNavigationCard(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "Fuentes Verificadas y Open Data",
                    subtitle = "${CurriculumRepository.references.size} fuentes gratuitas · ${progress.importedEntries.size} entradas en tu mazo abierto",
                    onClick = onOpenReferences
                )
            }
        }

        // Apariencia y Modo Oscuro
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Apariencia",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Elige entre modo claro, modo oscuro o el tema del dispositivo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val icon = when (mode) {
                                AppThemeMode.SYSTEM -> Icons.Filled.PhoneAndroid
                                AppThemeMode.LIGHT -> Icons.Filled.LightMode
                                AppThemeMode.DARK -> Icons.Filled.DarkMode
                            }
                            FilterChip(
                                selected = progress.themeMode == mode,
                                onClick = { onSelectThemeMode(mode) },
                                label = { Text(mode.labelEs) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Voz rusa (TTS nativo de Android)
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Voz rusa (TTS nativo)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        IconButton(onClick = onRefreshVoices, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Actualizar voces",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = when {
                            !audioState.ttsReady ->
                                "No se detectó un motor TTS activo. En emulador usa una imagen con Google Play (Google Speech Services)."
                            audioState.availableRussianVoices.isNotEmpty() ->
                                "Elige la voz nativa rusa instalada en tu dispositivo (${audioState.availableRussianVoices.size} disponibles)."
                            audioState.russianVoiceAvailable ->
                                "Se usará la voz rusa predeterminada de Android. Puedes descargar voces rusas adicionales en los ajustes TTS del sistema."
                            else ->
                                "Falta el paquete de voz ruso (ru-RU). Pulsa «Voces del sistema» para instalarlo."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (!audioState.ttsReady || !audioState.russianVoiceAvailable) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = progress.selectedRussianVoiceName == null,
                            onClick = { onSelectRussianVoice(null) },
                            label = { Text("Predeterminada") }
                        )
                        audioState.availableRussianVoices.take(8).forEach { voice ->
                            FilterChip(
                                selected = progress.selectedRussianVoiceName == voice.voiceName,
                                onClick = { onSelectRussianVoice(voice.voiceName) },
                                label = { Text(voice.displayLabel) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onTestVoice,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Probar voz", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent("com.android.settings.TTS_SETTINGS")
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } catch (_: Exception) {
                                    // Ajustes TTS no disponibles en este dispositivo
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Voces del sistema", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val sttStatusText = when {
                            !audioState.speechRecognizerAvailable ->
                                "Reconocimiento de voz (STT): no disponible en este dispositivo/emulador."
                            audioState.offlineRussianSttStatus == OfflineSttStatus.INSTALLED ->
                                "Reconocimiento de voz ruso (STT): listo (online y offline ru-RU instalado)."
                            audioState.offlineRussianSttStatus == OfflineSttStatus.DOWNLOADING ->
                                "Reconocimiento de voz ruso (STT): descargando paquete offline ru-RU" +
                                    (audioState.offlineSttDownloadProgress?.let { " ($it%)" } ?: "...")
                            audioState.offlineRussianSttStatus == OfflineSttStatus.DOWNLOADABLE ->
                                "Reconocimiento de voz ruso (STT): activo online. Puedes descargar el paquete offline ru-RU."
                            else ->
                                "Reconocimiento de voz ruso (STT): activo (requiere conexión si no hay paquete offline)."
                        }
                        Text(
                            text = sttStatusText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (!audioState.speechRecognizerAvailable) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        if (audioState.offlineRussianSttStatus == OfflineSttStatus.DOWNLOADABLE) {
                            OutlinedButton(
                                onClick = onDownloadOfflineRussianStt,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Descargar ruso offline (STT)", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        audioState.statusMessageEs?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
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

                    SettingsSwitchRow(
                        title = "Ocultar traducciones por defecto",
                        subtitle = "Usa el icono de traducción junto a cada frase para revelarla solo cuando quieras comprobarla.",
                        checked = progress.hideTranslationsByDefault,
                        onCheckedChange = { onToggleHideTranslations() },
                        switchTestTag = "switch_hide_translations"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    SettingsSwitchRow(
                        title = "Audio lento por defecto (0.65x)",
                        subtitle = "Facilita distinguir sílabas, acento tónico y palatalización.",
                        checked = progress.slowAudioDefault,
                        onCheckedChange = { onToggleSlowAudio() },
                        switchTestTag = "switch_slow_audio"
                    )
                }
            }
        }

        // Gestión de datos locales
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Datos locales",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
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
            text = { Text("Se borrarán tus XP, racha, unidades completadas, mazo abierto importado y el historial de repetición espaciada.") },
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
private fun SettingsNavigationCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTestTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier
        )
    }
}
