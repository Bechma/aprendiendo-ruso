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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.model.CyrillicGroup
import com.bechma.aprendiendoruso.data.model.CyrillicLetter
import com.bechma.aprendiendoruso.ui.components.IntegratedCyrillicKeyboard
import com.bechma.aprendiendoruso.ui.components.RevealableTranslationRow
import com.bechma.aprendiendoruso.ui.components.RussianAudioControls

@Composable
fun AlphabetScreen(
    showKeyboardHints: Boolean,
    hideTranslationsByDefault: Boolean,
    onSpeakRussian: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGroup by remember { mutableStateOf<CyrillicGroup?>(null) }
    var selectedLetter by remember { mutableStateOf(CurriculumRepository.alphabet.first()) }
    var showWritingLab by remember { mutableStateOf(false) }
    var practiceText by remember { mutableStateOf("") }

    val filteredLetters = remember(selectedGroup) {
        if (selectedGroup == null) CurriculumRepository.alphabet
        else CurriculumRepository.alphabet.filter { it.group == selectedGroup }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Laboratorio Cirílico (33 letras)",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Pulsa cualquier letra para escuchar su sonido, ver su transcripción AFI y practicar escritura.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tarjeta destacada de la letra seleccionada
        item {
            SelectedLetterSpotlightCard(
                letter = selectedLetter,
                hideTranslationsByDefault = hideTranslationsByDefault,
                onSpeakNormal = { onSpeakRussian(selectedLetter.exampleWordPlain, false) },
                onSpeakSlow = { onSpeakRussian(selectedLetter.exampleWordPlain, true) },
                onSpeakSentence = { onSpeakRussian(selectedLetter.exampleSentenceRuPlain, false) }
            )
        }

        // Filtros por grupo pedagógico + botón pizarra
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = !showWritingLab && selectedGroup == null,
                        onClick = {
                            showWritingLab = false
                            selectedGroup = null
                        },
                        label = { Text("Todas (33)") }
                    )
                }
                items(CyrillicGroup.entries) { group ->
                    FilterChip(
                        selected = !showWritingLab && selectedGroup == group,
                        onClick = {
                            showWritingLab = false
                            selectedGroup = group
                        },
                        label = { Text(group.labelEs) }
                    )
                }
                item {
                    FilterChip(
                        selected = showWritingLab,
                        onClick = { showWritingLab = !showWritingLab },
                        label = { Text("Pizarra teclado") }
                    )
                }
            }
        }

        if (showWritingLab) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Pizarra libre de escritura cirílica",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Prueba a escribir palabras como «привет», «спасибо» o tu propio nombre y pulsa Escuchar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = practiceText.ifBlank { "Escribe aquí usando el teclado ruso..." },
                                style = MaterialTheme.typography.titleLarge,
                                color = if (practiceText.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        if (practiceText.isNotBlank()) {
                            RussianAudioControls(
                                onPlayNormal = { onSpeakRussian(practiceText, false) },
                                onPlaySlow = { onSpeakRussian(practiceText, true) }
                            )
                        }
                        IntegratedCyrillicKeyboard(
                            showPhoneticHints = showKeyboardHints,
                            onCharTyped = { practiceText += it },
                            onBackspace = { if (practiceText.isNotEmpty()) practiceText = practiceText.dropLast(1) },
                            onSpace = { practiceText += " " },
                            onClear = { practiceText = "" }
                        )
                    }
                }
            }
        } else {
            selectedGroup?.let { group ->
                item {
                    Text(
                        text = group.descriptionEs,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Rejilla en filas de 4 letras
            val rows = filteredLetters.chunked(4)
            items(rows) { rowLetters ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowLetters.forEach { letter ->
                        val isSelected = letter.order == selectedLetter.order
                        LetterTile(
                            letter = letter,
                            selected = isSelected,
                            onClick = {
                                selectedLetter = letter
                                onSpeakRussian(letter.exampleWordPlain, false)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(4 - rowLetters.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SelectedLetterSpotlightCard(
    letter: CyrillicLetter,
    hideTranslationsByDefault: Boolean,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onSpeakSentence: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (letter.isVowel) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${letter.upper} ${letter.lower}",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (letter.isVowel) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "#${letter.order} · ${letter.group.labelEs}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "AFI: ${letter.ipa}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Nombre ruso: ${letter.nameRu}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Aproximación en español: ${letter.spanishApproximation}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Text(
                    text = "Consejo: ${letter.spanishSpeakerTip}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(10.dp)
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Palabra: ${letter.exampleWordStressed}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = letter.exampleIpa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RussianAudioControls(
                    onPlayNormal = onSpeakNormal,
                    onPlaySlow = onSpeakSlow,
                    compact = true
                )
            }

            RevealableTranslationRow(
                translation = "«${letter.exampleSpanish}»",
                resetKey = "letter_word_${letter.order}",
                hideByDefault = hideTranslationsByDefault,
                placeholder = "Traducción de la palabra oculta"
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                onClick = onSpeakSentence
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Escuchar frase de ejemplo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.height(16.dp)
                        )
                        Text(
                            text = "Uso en una frase (pulsa para escuchar):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = letter.exampleSentenceRuStressed,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    RevealableTranslationRow(
                        translation = letter.exampleSentenceEs,
                        resetKey = "letter_sent_${letter.order}",
                        hideByDefault = hideTranslationsByDefault,
                        placeholder = "Traducción de la frase oculta"
                    )
                }
            }
        }
    }
}

@Composable
private fun LetterTile(
    letter: CyrillicLetter,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        selected -> MaterialTheme.colorScheme.primary
        letter.isVowel -> MaterialTheme.colorScheme.secondaryContainer
        letter.isSign -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val fg = when {
        selected -> MaterialTheme.colorScheme.onPrimary
        letter.isVowel -> MaterialTheme.colorScheme.onSecondaryContainer
        letter.isSign -> MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "${letter.upper}${letter.lower}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = fg
            )
            Text(
                text = letter.ipa.substringBefore(" "),
                style = MaterialTheme.typography.labelMedium,
                color = fg.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}
