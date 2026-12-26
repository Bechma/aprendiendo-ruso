package com.bechma.aprendiendoruso.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bechma.aprendiendoruso.domain.MemoryCard
import com.bechma.aprendiendoruso.ui.theme.LocalAppSemanticColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryGameScreen(
    deck: List<MemoryCard>,
    onSpeakRussian: (String, Boolean) -> Unit,
    onRestart: () -> Unit,
    onGameFinished: (Int) -> Unit,
    onBack: () -> Unit
) {
    var revealedIds by remember(deck) { mutableStateOf(emptyList<String>()) }
    var matchedPairIds by remember(deck) { mutableStateOf(emptySet<String>()) }
    var moves by remember(deck) { mutableIntStateOf(0) }
    var elapsedSeconds by remember(deck) { mutableIntStateOf(0) }
    var finishedReported by remember(deck) { mutableStateOf(false) }
    val semantic = LocalAppSemanticColors.current

    val totalPairs = deck.size / 2
    val isWon = totalPairs > 0 && matchedPairIds.size == totalPairs

    // Cronómetro
    LaunchedEffect(deck, isWon) {
        while (!isWon) {
            delay(1_000L)
            elapsedSeconds += 1
        }
    }

    // Evaluar pareja cuando hay 2 cartas boca arriba
    LaunchedEffect(revealedIds) {
        if (revealedIds.size == 2) {
            val first = deck.firstOrNull { it.cardId == revealedIds[0] }
            val second = deck.firstOrNull { it.cardId == revealedIds[1] }
            moves += 1
            if (first != null && second != null && first.pairId == second.pairId) {
                matchedPairIds = matchedPairIds + first.pairId
                revealedIds = emptyList()
            } else {
                delay(750L)
                revealedIds = emptyList()
            }
        }
    }

    LaunchedEffect(isWon) {
        if (isWon && !finishedReported) {
            finishedReported = true
            onGameFinished(moves)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memoria Cirílica") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onRestart) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Nueva partida")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Parejas: ${matchedPairIds.size}/$totalPairs",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Intentos: $moves · ${elapsedSeconds}s",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isWon) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = semantic.successContainer,
                        contentColor = semantic.onSuccessContainer
                    ),
                    border = BorderStroke(1.dp, semantic.success.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "¡Отли́чно! Tablero completado",
                            style = MaterialTheme.typography.titleLarge,
                            color = semantic.onSuccessContainer
                        )
                        Text(
                            text = "Completaste las $totalPairs parejas en $moves intentos y $elapsedSeconds segundos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = semantic.onSuccessContainer,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = onRestart, shape = RoundedCornerShape(12.dp)) {
                                Text("Jugar otra vez")
                            }
                            Button(onClick = onBack, shape = RoundedCornerShape(12.dp)) {
                                Text("Volver")
                            }
                        }
                    }
                }
            }

            val rows = deck.chunked(3)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { rowCards ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowCards.forEach { card ->
                            val isMatched = card.pairId in matchedPairIds
                            val isRevealed = isMatched || card.cardId in revealedIds

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(106.dp)
                                    .clickable(enabled = !isRevealed && revealedIds.size < 2) {
                                        revealedIds = revealedIds + card.cardId
                                        if (card.isRussian) {
                                            onSpeakRussian(card.audioRu, false)
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    isMatched -> semantic.successContainer
                                    isRevealed && card.isRussian -> MaterialTheme.colorScheme.primaryContainer
                                    isRevealed -> MaterialTheme.colorScheme.tertiaryContainer
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isMatched) semantic.success else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isRevealed) {
                                        val titleColor = when {
                                            isMatched -> semantic.onSuccessContainer
                                            card.isRussian -> MaterialTheme.colorScheme.onPrimaryContainer
                                            else -> MaterialTheme.colorScheme.onTertiaryContainer
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = card.label,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                color = titleColor
                                            )
                                            card.subLabel?.let { sub ->
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = sub,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    textAlign = TextAlign.Center,
                                                    color = titleColor.copy(alpha = 0.82f)
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "РУ",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
