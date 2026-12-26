package com.bechma.aprendiendoruso.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.bechma.aprendiendoruso.data.model.ChallengeType

private data class ArenaGameTile(
    val mode: ChallengeType,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val badge: String
)

private val arenaGames = listOf(
    ArenaGameTile(
        mode = ChallengeType.CYRILLIC_WRITING,
        title = "Taller de Escritura Cirílica",
        description = "Escribe palabras y formas rusas con teclado cirílico integrado ЙЦУКЕН y pistas fonéticas.",
        icon = Icons.Filled.Keyboard,
        badge = "Escritura"
    ),
    ArenaGameTile(
        mode = ChallengeType.SPEAKING_PRACTICE,
        title = "Reto de Voz y Pronunciación",
        description = "Escucha la frase modelo en ruso, pronúnciala en voz alta y comprueba tu precisión.",
        icon = Icons.Filled.Mic,
        badge = "Habla"
    ),
    ArenaGameTile(
        mode = ChallengeType.MEMORY_MATCH,
        title = "Memoria Cirílica",
        description = "Empareja tarjetas ruso ↔ español contrarreloj para automatizar la lectura cirílica.",
        icon = Icons.Filled.GridView,
        badge = "Juego visual"
    ),
    ArenaGameTile(
        mode = ChallengeType.GRAMMAR_DUEL,
        title = "Duelo Gramatical",
        description = "Pon a prueba género, conjugaciones en presente/pasado y declinaciones de casos.",
        icon = Icons.Filled.Gavel,
        badge = "Gramática"
    ),
    ArenaGameTile(
        mode = ChallengeType.SENTENCE_BUILDER,
        title = "Constructor de Frases",
        description = "Ordena bloques cirílicos para formar oraciones reales y dominar la sintaxis rusa.",
        icon = Icons.Filled.Extension,
        badge = "Sintaxis"
    ),
    ArenaGameTile(
        mode = ChallengeType.LISTENING_CHOICE,
        title = "Entrenamiento Auditivo",
        description = "Identifica palabras rusas solo por oído (modo normal y lento 0.65x) sin ver el texto.",
        icon = Icons.Filled.Headphones,
        badge = "Oído"
    ),
    ArenaGameTile(
        mode = ChallengeType.TRANSLATION_CHOICE,
        title = "Sprint de Vocabulario",
        description = "Ronda ágil de vocabulario esencial A0–A1+ desbloqueado en tu ruta.",
        icon = Icons.Filled.Translate,
        badge = "Léxico"
    )
)

@Composable
fun ArenaScreen(
    onLaunchDailyChallenge: () -> Unit,
    onLaunchArenaMode: (ChallengeType) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Arena de Juegos y Retos",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Entrena todas las destrezas (leer, escuchar, hablar y escribir en cirílico) con retos dinámicos basados en tu progreso.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tarjeta destacada: Reto Diario SRS
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchDailyChallenge() },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reto Diario Inteligente (SRS)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Mezcla tus palabras pendientes en audio, escritura cirílica y voz.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        items(arenaGames, key = { it.mode.name }) { tile ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLaunchArenaMode(tile.mode) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = tile.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = tile.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = tile.badge,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = tile.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Jugar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
