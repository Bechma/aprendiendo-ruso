package com.bechma.aprendiendoruso.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bechma.aprendiendoruso.data.curriculum.CurriculumRepository
import com.bechma.aprendiendoruso.data.model.ImportedOpenEntry
import com.bechma.aprendiendoruso.data.model.LinguisticReference
import com.bechma.aprendiendoruso.data.model.ReferenceCategory
import com.bechma.aprendiendoruso.ui.components.InlineAudioIcons
import com.bechma.aprendiendoruso.ui.components.RevealableTranslationRow
import com.bechma.aprendiendoruso.ui.theme.LocalAppSemanticColors
import com.bechma.aprendiendoruso.ui.viewmodel.OpenDataUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferencesScreen(
    openDataState: OpenDataUiState,
    importedEntries: List<ImportedOpenEntry>,
    hideTranslationsByDefault: Boolean,
    onSelectProvider: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: (String?) -> Unit,
    onImportEntry: (ImportedOpenEntry) -> Unit,
    onImportStarterPack: () -> Unit,
    onRemoveImportedEntry: (String) -> Unit,
    onPracticeImportedDeck: () -> Unit,
    onSpeakRussian: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Fuentes y Open Data") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Fuentes (${CurriculumRepository.references.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Open Data (${importedEntries.size})") }
                )
            }

            if (selectedTab == 0) {
                VerifiedReferencesTab()
            } else {
                OpenDataImportTab(
                    state = openDataState,
                    importedEntries = importedEntries,
                    hideTranslationsByDefault = hideTranslationsByDefault,
                    onSelectProvider = onSelectProvider,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    onImportEntry = onImportEntry,
                    onImportStarterPack = onImportStarterPack,
                    onRemoveImportedEntry = onRemoveImportedEntry,
                    onPracticeImportedDeck = onPracticeImportedDeck,
                    onSpeakRussian = onSpeakRussian
                )
            }
        }
    }
}

@Composable
private fun VerifiedReferencesTab() {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<ReferenceCategory?>(null) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == null) CurriculumRepository.references
        else CurriculumRepository.references.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Fuentes y Recursos Gratuitos",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                Text(
                    text = "Todos los datos de la app (alfabeto, acento tónico, IPA, conjugaciones, los 6 casos y ejemplos) están contrastados con estas ${CurriculumRepository.references.size} fuentes gratuitas y verificables.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Todas (${CurriculumRepository.references.size})") }
                    )
                }
                items(ReferenceCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category.labelEs) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { ref ->
            ReferenceCard(
                reference = ref,
                onOpenUrl = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ref.url)))
                    } catch (_: Exception) {
                        // Sin navegador disponible
                    }
                }
            )
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun OpenDataImportTab(
    state: OpenDataUiState,
    importedEntries: List<ImportedOpenEntry>,
    hideTranslationsByDefault: Boolean,
    onSelectProvider: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: (String?) -> Unit,
    onImportEntry: (ImportedOpenEntry) -> Unit,
    onImportStarterPack: () -> Unit,
    onRemoveImportedEntry: (String) -> Unit,
    onPracticeImportedDeck: () -> Unit,
    onSpeakRussian: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val importedIds = remember(importedEntries) { importedEntries.map { it.id }.toSet() }
    val quickQueries = listOf("спасибо", "привет", "дом", "говорить", "нравится", "поезд")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Importador de Datos Abiertos",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Consulta en tiempo real las APIs públicas de Tatoeba (frases ruso ↔ español, CC BY 2.0 FR) y OpenRussian (morfología, acentos y frecuencia, CC BY-SA) para ampliar tu mazo jugable.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Selector de proveedor
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.selectedProvider == "Tatoeba",
                    onClick = { onSelectProvider("Tatoeba") },
                    label = { Text("Tatoeba (Frases RU↔ES)") }
                )
                FilterChip(
                    selected = state.selectedProvider == "OpenRussian",
                    onClick = { onSelectProvider("OpenRussian") },
                    label = { Text("OpenRussian (Léxico)") }
                )
            }
        }

        // Buscador + botón buscar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    label = { Text("Buscar palabra en ruso (ej. спасибо)") },
                    singleLine = true
                )
                Button(
                    onClick = { onSearch(null) },
                    enabled = !state.isLoading && state.query.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(Icons.Filled.Search, contentDescription = "Buscar")
                    }
                }
            }
        }

        // Chips de consulta rápida + paquete inicial
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickQueries) { term ->
                        OutlinedButton(
                            onClick = { onSearch(term) },
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(term, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                FilledTonalButton(
                    onClick = onImportStarterPack,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Importar paquete inicial verificado (offline)")
                }
            }
        }

        state.statusMessage?.let { msg ->
            item {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Resultados de búsqueda en vivo
        if (state.results.isNotEmpty()) {
            item {
                Text(
                    text = "Resultados de ${state.selectedProvider}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(state.results, key = { it.id }) { entry ->
                val alreadySaved = entry.id in importedIds
                OpenEntryCard(
                    entry = entry,
                    isSaved = alreadySaved,
                    hideTranslationsByDefault = hideTranslationsByDefault,
                    onSpeakNormal = { onSpeakRussian(entry.russianPlain, false) },
                    onSpeakSlow = { onSpeakRussian(entry.russianPlain, true) },
                    onSpeakSentence = entry.exampleSentenceRu?.let { ex ->
                        { onSpeakRussian(ex, false) }
                    },
                    onSpeakSentenceSlow = entry.exampleSentenceRu?.let { ex ->
                        { onSpeakRussian(ex, true) }
                    },
                    onImport = { onImportEntry(entry) },
                    onRemove = null,
                    onOpenSource = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(entry.sourceUrl)))
                        } catch (_: Exception) {
                            // Sin navegador disponible
                        }
                    }
                )
            }
        }

        // Mi Mazo Abierto guardado localmente
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mi Mazo Abierto (${importedEntries.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (importedEntries.isEmpty()) {
                                "Importa palabras o frases arriba para practicarlas en juegos."
                            } else {
                                "Guardado localmente con atribución y listo para entrenar lectura, escritura y voz."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    if (importedEntries.isNotEmpty()) {
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = onPracticeImportedDeck,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Jugar")
                        }
                    }
                }
            }
        }

        items(importedEntries, key = { "saved_${it.id}" }) { entry ->
            OpenEntryCard(
                entry = entry,
                isSaved = true,
                hideTranslationsByDefault = hideTranslationsByDefault,
                onSpeakNormal = { onSpeakRussian(entry.russianPlain, false) },
                onSpeakSlow = { onSpeakRussian(entry.russianPlain, true) },
                onSpeakSentence = entry.exampleSentenceRu?.let { ex ->
                    { onSpeakRussian(ex, false) }
                },
                onSpeakSentenceSlow = entry.exampleSentenceRu?.let { ex ->
                    { onSpeakRussian(ex, true) }
                },
                onImport = null,
                onRemove = { onRemoveImportedEntry(entry.id) },
                onOpenSource = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(entry.sourceUrl)))
                    } catch (_: Exception) {
                        // Sin navegador disponible
                    }
                }
            )
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun OpenEntryCard(
    entry: ImportedOpenEntry,
    isSaved: Boolean,
    hideTranslationsByDefault: Boolean,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onSpeakSentence: (() -> Unit)?,
    onSpeakSentenceSlow: (() -> Unit)?,
    onImport: (() -> Unit)?,
    onRemove: (() -> Unit)?,
    onOpenSource: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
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
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = "${entry.provider} · ${entry.license}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                IconButton(onClick = onOpenSource, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Ver fuente original",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InlineAudioIcons(
                    onPlayNormal = onSpeakNormal,
                    onPlaySlow = onSpeakSlow
                )
                Text(
                    text = entry.russianStressed,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
            RevealableTranslationRow(
                translation = entry.translation,
                resetKey = "open_tr_${entry.id}",
                hideByDefault = hideTranslationsByDefault,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = entry.metadataLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            entry.exampleSentenceRu?.let { exRu ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    onClick = { onSpeakSentence?.invoke() }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InlineAudioIcons(
                                onPlayNormal = { onSpeakSentence?.invoke() },
                                onPlaySlow = { onSpeakSentenceSlow?.invoke() }
                            )
                            Text(
                                text = exRu,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        entry.exampleSentenceTranslation?.let { tr ->
                            RevealableTranslationRow(
                                translation = tr,
                                resetKey = "open_sent_${entry.id}",
                                hideByDefault = hideTranslationsByDefault
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onImport != null) {
                    FilledTonalButton(
                        onClick = onImport,
                        enabled = !isSaved,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        val semantic = LocalAppSemanticColors.current
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Check else Icons.Filled.Add,
                            contentDescription = null,
                            tint = if (isSaved) semantic.success else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isSaved) "Guardado" else "Importar", style = MaterialTheme.typography.labelMedium)
                    }
                } else if (onRemove != null) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Quitar del mazo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReferenceCard(
    reference: LinguisticReference,
    onOpenUrl: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenUrl() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = reference.category.labelEs,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Abrir recurso",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = reference.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${reference.organization} · ${reference.licenseOrAccess}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.tertiary
            )

            Text(
                text = reference.coverageSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Por qué es útil para hispanohablantes:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = reference.recommendedForSpanishSpeakers,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Text(
                text = reference.url,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
