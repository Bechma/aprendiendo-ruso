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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.model.CyrillicGroup
import com.bechma.aprendiendoruso.data.model.CyrillicLetter
import com.bechma.aprendiendoruso.ui.components.GlossaryText
import com.bechma.aprendiendoruso.ui.components.RussianAudioControls
import com.bechma.aprendiendoruso.ui.components.RussianLineWithIcons
import com.bechma.aprendiendoruso.util.RussianKeyboardDetector

@Composable
fun AlphabetScreen(
    hideTranslationsByDefault: Boolean,
    onSpeakRussian: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGroup by remember { mutableStateOf<CyrillicGroup?>(null) }
    var selectedLetter by remember { mutableStateOf(CurriculumRepository.alphabet.first()) }
    var showWritingLab by remember { mutableStateOf(false) }
    var practiceText by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(showWritingLab) {
        if (showWritingLab) {
            RussianKeyboardDetector.warnIfMissingRussianKeyboardAsync(context)
        }
    }

    val filteredLetters = remember(selectedGroup) {
        if (selectedGroup == null) CurriculumRepository.alphabet
        else CurriculumRepository.alphabet.filter { it.group == selectedGroup }
    }
    val letterRows = remember(filteredLetters) { filteredLetters.chunked(4) }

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
                GlossaryText(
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
                onSpeakSentence = { onSpeakRussian(selectedLetter.exampleSentenceRuPlain, false) },
                onSpeakSentenceSlow = { onSpeakRussian(selectedLetter.exampleSentenceRuPlain, true) }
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
                        label = { Text("Pizarra libre") }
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
                            text = "Escribe palabras como «привет», «спасибо» o tu propio nombre con tu teclado ruso y escúchalas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = practiceText,
                            onValueChange = { practiceText = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Escribe en cirílico") },
                            textStyle = MaterialTheme.typography.titleLarge,
                            keyboardOptions = KeyboardOptions(
                                hintLocales = LocaleList("ru-RU"),
                                autoCorrectEnabled = false
                            )
                        )
                        if (practiceText.isNotBlank()) {
                            RussianAudioControls(
                                onPlayNormal = { onSpeakRussian(practiceText, false) },
                                onPlaySlow = { onSpeakRussian(practiceText, true) }
                            )
                        }
                    }
                }
            }
        } else {
            selectedGroup?.let { group ->
                item {
                    GlossaryText(
                        text = group.descriptionEs,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Rejilla en filas de 4 letras
            items(letterRows, key = { it.first().order }) { rowLetters ->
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
    onSpeakSentence: () -> Unit,
    onSpeakSentenceSlow: () -> Unit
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
                        GlossaryText(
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

            GlossaryText(
                text = "Aproximación en español: ${letter.spanishApproximation}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            val isCautionLetter = letter.group == CyrillicGroup.FALSE_FRIENDS || letter.isSign
            Surface(
                shape = RoundedCornerShape(12.dp),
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
                        imageVector = if (isCautionLetter) Icons.Rounded.WarningAmber else Icons.Outlined.Info,
                        contentDescription = null,
                        tint = if (isCautionLetter) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    GlossaryText(
                        text = "Consejo: ${letter.spanishSpeakerTip}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider()

            RussianLineWithIcons(
                russianText = letter.exampleWordStressed,
                subtitle = letter.exampleIpa,
                translation = "«${letter.exampleSpanish}»",
                resetKey = "letter_word_${letter.order}",
                hideTranslationByDefault = hideTranslationsByDefault,
                onPlayNormal = onSpeakNormal,
                onPlaySlow = onSpeakSlow,
                russianTextStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                russianColor = MaterialTheme.colorScheme.primary
            )

            RussianLineWithIcons(
                russianText = letter.exampleSentenceRuStressed,
                translation = letter.exampleSentenceEs,
                resetKey = "letter_sent_${letter.order}",
                hideTranslationByDefault = hideTranslationsByDefault,
                onPlayNormal = onSpeakSentence,
                onPlaySlow = onSpeakSentenceSlow,
                russianTextStyle = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                russianColor = MaterialTheme.colorScheme.onSurface
            )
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
