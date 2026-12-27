package com.bechma.aprendiendoruso.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bechma.aprendiendoruso.data.model.AppThemeMode
import com.bechma.aprendiendoruso.data.model.ChallengeType
import com.bechma.aprendiendoruso.data.model.GlossaryTerm
import com.bechma.aprendiendoruso.ui.components.GlossaryTermDialog
import com.bechma.aprendiendoruso.ui.components.LocalActiveAudioKey
import com.bechma.aprendiendoruso.ui.components.LocalOpenGlossaryTerm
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

private const val ROUTE_MAIN = "main"
private val AndroidNavEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private const val NAV_ENTER_DURATION_MS = 300
private const val NAV_POP_DURATION_MS = 260
private const val TAB_FADE_DURATION_MS = 160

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

    val tabStateHolder = rememberSaveableStateHolder()
    var selectedTabRoute by rememberSaveable { mutableStateOf(MainTab.Ruta.route) }
    val glossaryHistory = remember { mutableStateListOf<GlossaryTerm>() }

    AprendiendoRusoTheme(darkTheme = isDark) {
        CompositionLocalProvider(
            LocalActiveAudioKey provides audioState.activePlaybackKey,
            LocalOpenGlossaryTerm provides { term ->
                glossaryHistory.clear()
                glossaryHistory.add(term)
            }
        ) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val isOnMain = navBackStackEntry?.destination?.route == ROUTE_MAIN

            BackHandler(enabled = isOnMain && selectedTabRoute != MainTab.Ruta.route) {
                selectedTabRoute = MainTab.Ruta.route
            }

            NavHost(
                navController = navController,
                startDestination = ROUTE_MAIN,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth },
                        animationSpec = tween(durationMillis = NAV_ENTER_DURATION_MS, easing = AndroidNavEasing)
                    )
                },
                exitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> -fullWidth / 4 },
                        animationSpec = tween(durationMillis = NAV_ENTER_DURATION_MS, easing = AndroidNavEasing)
                    ) + fadeOut(
                        animationSpec = tween(durationMillis = NAV_ENTER_DURATION_MS, easing = AndroidNavEasing),
                        targetAlpha = 0.88f
                    )
                },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> -fullWidth / 4 },
                        animationSpec = tween(durationMillis = NAV_POP_DURATION_MS, easing = AndroidNavEasing)
                    ) + fadeIn(
                        animationSpec = tween(durationMillis = NAV_POP_DURATION_MS, easing = AndroidNavEasing),
                        initialAlpha = 0.88f
                    )
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> fullWidth },
                        animationSpec = tween(durationMillis = NAV_POP_DURATION_MS, easing = AndroidNavEasing)
                    )
                },
                predictivePopEnterTransition = { _ ->
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> -fullWidth / 4 },
                        animationSpec = tween(durationMillis = NAV_POP_DURATION_MS, easing = AndroidNavEasing)
                    ) + fadeIn(
                        animationSpec = tween(durationMillis = NAV_POP_DURATION_MS, easing = AndroidNavEasing),
                        initialAlpha = 0.88f
                    )
                },
                predictivePopExitTransition = { _ ->
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> fullWidth },
                        animationSpec = tween(durationMillis = NAV_POP_DURATION_MS, easing = AndroidNavEasing)
                    )
                }
            ) {
                composable(ROUTE_MAIN) {
                    Scaffold(
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = "Aprendiendo Ruso · Ру́сский",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            )
                        },
                        bottomBar = {
                            NavigationBar {
                                mainTabs.forEach { tab ->
                                    val selected = selectedTabRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { selectedTabRoute = tab.route },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Crossfade(
                            targetState = selectedTabRoute,
                            animationSpec = tween(durationMillis = TAB_FADE_DURATION_MS),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            label = "mainTabCrossfade"
                        ) { tabRoute ->
                            tabStateHolder.SaveableStateProvider(key = tabRoute) {
                                when (tabRoute) {
                                    MainTab.Ruta.route -> RutaScreen(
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

                                    MainTab.Alphabet.route -> AlphabetScreen(
                                        hideTranslationsByDefault = progress.hideTranslationsByDefault,
                                        onSpeakRussian = { text, slow -> viewModel.speakRussian(text, forceSlow = slow) }
                                    )

                                    MainTab.Arena.route -> ArenaScreen(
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

                                    MainTab.Settings.route -> SettingsScreen(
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
                            }
                        }
                    }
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

            glossaryHistory.lastOrNull()?.let { activeTerm ->
                GlossaryTermDialog(
                    term = activeTerm,
                    canGoBack = glossaryHistory.size > 1,
                    onBack = {
                        if (glossaryHistory.size > 1) {
                            glossaryHistory.removeAt(glossaryHistory.lastIndex)
                        }
                    },
                    onSelectRelatedTerm = { nextTerm ->
                        if (glossaryHistory.lastOrNull()?.id != nextTerm.id) {
                            glossaryHistory.add(nextTerm)
                        }
                    },
                    onSpeakRussian = { text, slow -> viewModel.speakRussian(text, forceSlow = slow) },
                    onDismiss = { glossaryHistory.clear() }
                )
            }
        }
    }
}
