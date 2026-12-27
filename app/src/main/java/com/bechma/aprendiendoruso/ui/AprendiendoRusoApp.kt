package com.bechma.aprendiendoruso.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bechma.aprendiendoruso.data.model.AppThemeMode
import com.bechma.aprendiendoruso.data.model.ChallengeType
import com.bechma.aprendiendoruso.ui.components.LocalActiveAudioKey
import com.bechma.aprendiendoruso.ui.screens.AlphabetScreen
import com.bechma.aprendiendoruso.ui.screens.ArenaScreen
import com.bechma.aprendiendoruso.ui.screens.ChallengeSessionScreen
import com.bechma.aprendiendoruso.ui.screens.MemoryGameScreen
import com.bechma.aprendiendoruso.ui.screens.ProgressScreen
import com.bechma.aprendiendoruso.ui.screens.ReferencesScreen
import com.bechma.aprendiendoruso.ui.screens.RutaScreen
import com.bechma.aprendiendoruso.ui.screens.SettingsScreen
import com.bechma.aprendiendoruso.ui.screens.UnitDetailScreen
import com.bechma.aprendiendoruso.ui.theme.AprendiendoRusoTheme
import com.bechma.aprendiendoruso.ui.viewmodel.LearningViewModel

private sealed class MainTab(val route: String, val label: String, val icon: ImageVector) {
    data object Ruta : MainTab("ruta", "Ruta", Icons.Filled.Explore)
    data object Alphabet : MainTab("alphabet", "Cirílico", Icons.Filled.Abc)
    data object Arena : MainTab("arena", "Retos", Icons.Filled.SportsEsports)
    data object Settings : MainTab("settings", "Ajustes", Icons.Filled.Settings)
}

private val mainTabs = listOf(
    MainTab.Ruta,
    MainTab.Alphabet,
    MainTab.Arena,
    MainTab.Settings
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AprendiendoRusoApp(viewModel: LearningViewModel = viewModel()) {
    val navController = rememberNavController()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val memoryDeck by viewModel.memoryDeck.collectAsStateWithLifecycle()
    val openDataState by viewModel.openDataState.collectAsStateWithLifecycle()

    val isDark = when (progress.themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    AprendiendoRusoTheme(darkTheme = isDark) {
        CompositionLocalProvider(LocalActiveAudioKey provides audioState.activePlaybackKey) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val isTopLevel = mainTabs.any { tab ->
            currentDestination?.hierarchy?.any { it.route == tab.route } == true
        }

        Scaffold(
            topBar = {
                if (isTopLevel) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = "Aprendiendo Ruso · Ру́сский",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    )
                }
            },
            bottomBar = {
                if (isTopLevel) {
                    NavigationBar {
                        mainTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = MainTab.Ruta.route,
                modifier = if (isTopLevel) Modifier.padding(innerPadding) else Modifier
            ) {
                composable(MainTab.Ruta.route) {
                    RutaScreen(
                        progress = progress,
                        onOpenUnit = { unitId -> navController.navigate("unit/$unitId") },
                        onPlayUnit = { unitId ->
                            viewModel.startUnitSession(unitId)
                            navController.navigate("session")
                        },
                        onStartDailyChallenge = {
                            viewModel.startDailyChallenge()
                            navController.navigate("session")
                        }
                    )
                }

                composable(MainTab.Alphabet.route) {
                    AlphabetScreen(
                        hideTranslationsByDefault = progress.hideTranslationsByDefault,
                        onSpeakRussian = { text, slow -> viewModel.speakRussian(text, forceSlow = slow) }
                    )
                }

                composable(MainTab.Arena.route) {
                    ArenaScreen(
                        onLaunchDailyChallenge = {
                            viewModel.startDailyChallenge()
                            navController.navigate("session")
                        },
                        onLaunchArenaMode = { mode ->
                            if (mode == ChallengeType.MEMORY_MATCH) {
                                viewModel.startMemoryGame(null)
                                navController.navigate("memory")
                            } else {
                                viewModel.startArenaMode(mode)
                                navController.navigate("session")
                            }
                        }
                    )
                }

                composable(MainTab.Settings.route) {
                    SettingsScreen(
                        progress = progress,
                        audioState = audioState,
                        onOpenProgress = { navController.navigate("progress") },
                        onOpenReferences = { navController.navigate("references") },
                        onSelectThemeMode = viewModel::setThemeMode,
                        onSelectRussianVoice = viewModel::selectRussianVoice,
                        onPreviewRussianVoice = viewModel::previewRussianVoice,
                        onRefreshVoices = viewModel::refreshRussianVoices,
                        onDownloadOfflineRussianStt = viewModel::downloadOfflineRussianStt,
                        onSetPreferCloudStt = viewModel::setPreferCloudStt,
                        onToggleHideTranslations = viewModel::toggleHideTranslationsByDefault,
                        onToggleSlowAudio = viewModel::toggleSlowAudio,
                        onResetProgress = viewModel::resetProgress
                    )
                }

                composable("references") {
                    ReferencesScreen(
                        openDataState = openDataState,
                        importedEntries = progress.importedEntries,
                        hideTranslationsByDefault = progress.hideTranslationsByDefault,
                        onSelectProvider = viewModel::selectOpenDataProvider,
                        onQueryChange = viewModel::updateOpenDataQuery,
                        onSearch = viewModel::searchOpenData,
                        onImportEntry = viewModel::importOpenEntry,
                        onImportStarterPack = viewModel::importCuratedStarterPack,
                        onRemoveImportedEntry = viewModel::removeImportedEntry,
                        onPracticeImportedDeck = {
                            if (viewModel.startImportedDeckSession()) {
                                navController.navigate("session")
                            }
                        },
                        onSpeakRussian = { text, slow -> viewModel.speakRussian(text, forceSlow = slow) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("progress") {
                    ProgressScreen(
                        progress = progress,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = "unit/{unitId}",
                    arguments = listOf(navArgument("unitId") { type = NavType.StringType })
                ) { entry ->
                    val unitId = entry.arguments?.getString("unitId").orEmpty()
                    UnitDetailScreen(
                        unitId = unitId,
                        progress = progress,
                        onBack = { navController.popBackStack() },
                        onPlayUnit = { id ->
                            viewModel.startUnitSession(id)
                            navController.navigate("session")
                        },
                        onSpeakRussian = { text, slow -> viewModel.speakRussian(text, forceSlow = slow) }
                    )
                }

                composable("session") {
                    ChallengeSessionScreen(
                        session = activeSession,
                        audioState = audioState,
                        hideTranslationsByDefault = progress.hideTranslationsByDefault,
                        onSpeakRussian = { text, slow -> viewModel.speakRussian(text, forceSlow = slow) },
                        onStartListening = { cb -> viewModel.startSpeechRecognition(cb) },
                        onStopListening = viewModel::stopSpeechRecognition,
                        onCancelListening = viewModel::cancelSpeechRecognition,
                        onClearAudioMessage = viewModel::clearAudioMessage,
                        onSubmitAnswer = { q, ok -> viewModel.submitQuestionResult(q, ok) },
                        onAdvance = viewModel::advanceSession,
                        onClose = { navController.popBackStack() }
                    )
                }

                composable("memory") {
                    MemoryGameScreen(
                        deck = memoryDeck,
                        onSpeakRussian = { text, slow -> viewModel.speakRussian(text, forceSlow = slow) },
                        onRestart = { viewModel.startMemoryGame(null) },
                        onGameFinished = { moves -> viewModel.finishMemoryGame(moves) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
        }
    }
}
