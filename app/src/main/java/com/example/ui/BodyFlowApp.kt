package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.data.ExerciseCategory
import com.example.data.RoutineWithItems
import com.example.domain.TrainingCalculators
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.i18n.stringsForLanguage
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.CustomRoutineStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelSelectionScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ProgressionsScreen
import com.example.ui.screens.RoutinePlannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BodyFlowTheme
import com.example.ui.theme.LocalBodyFlowColors

private data class NavDest(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun BodyFlowApp(
    viewModel: MainViewModel = viewModel(),
    startSessionTrigger: Int = 0,
    openMuscleMapTrigger: Int = 0,
    onDarkModeChanged: (Boolean) -> Unit = {}
) {
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val bodyWeights by viewModel.bodyWeights.collectAsStateWithLifecycle()
    val photos by viewModel.progressPhotos.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val levelUpCandidates by viewModel.levelUpCandidates.collectAsStateWithLifecycle()
    val deletedSetUndo by viewModel.deletedSetUndo.collectAsStateWithLifecycle()
    val restFlashEvent by viewModel.restFlashEvent.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val csvImportResult by viewModel.csvImportResult.collectAsStateWithLifecycle()

    LaunchedEffect(preferences.darkMode) {
        onDarkModeChanged(preferences.darkMode)
    }

    val language = remember(preferences.languageCode) { AppLanguage.fromCode(preferences.languageCode) }
    val strings = remember(language) { stringsForLanguage(language) }
    val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    var progressionInitialCategory by remember { mutableStateOf(ExerciseCategory.PUSH) }
    var showCustomStudio by remember { mutableStateOf(false) }
    var studioEditingRoutine by remember { mutableStateOf<RoutineWithItems?>(null) }
    var showLevelSelection by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        if (selectedTab != AppTab.SETTINGS) {
            showLevelSelection = false
        }
    }

    LaunchedEffect(startSessionTrigger) {
        if (startSessionTrigger > 0) {
            showCustomStudio = false
            studioEditingRoutine = null
            showLevelSelection = false
            viewModel.startTodaysTwentyMinSession()
        }
    }

    LaunchedEffect(openMuscleMapTrigger) {
        if (openMuscleMapTrigger > 0) {
            showCustomStudio = false
            studioEditingRoutine = null
            showLevelSelection = false
            viewModel.selectTab(AppTab.PROGRESS)
        }
    }

    val personalRecords = remember(sessions) {
        TrainingCalculators.computePersonalRecords(sessions.flatMap { it.sets })
    }
    val widgetStreakDays = remember(sessions) {
        TrainingCalculators.computeDailyStreak(sessions.map { it.session })
    }
    val widgetRecoveryPercent = remember(sessions, exercises) {
        val exById = exercises.associateBy { it.id }
        val stats = TrainingCalculators.computeMuscleStats(
            sessions = sessions.map { it.session },
            sets = sessions.flatMap { it.sets },
            exercisesById = exById
        )
        TrainingCalculators.computeOverallRecoveryPercent(stats)
    }

    // Back press on non-Home tabs returns cleanly to Home
    if (selectedTab != AppTab.HOME && !showLevelSelection && !(selectedTab == AppTab.WORKOUT && activeWorkout.isActive)) {
        BackHandler { viewModel.selectTab(AppTab.HOME) }
    }

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalLayoutDirection provides layoutDir
    ) {
        BodyFlowTheme(darkTheme = preferences.darkMode) {
            val ext = LocalBodyFlowColors.current
            val destinations = listOf(
                NavDest(AppTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
                NavDest(AppTab.PROGRESSIONS, strings.navProgressions, Icons.Rounded.AccountTree, Icons.Outlined.AccountTree, "nav_progressions"),
                NavDest(AppTab.WORKOUT, strings.navWorkout, Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_workout"),
                NavDest(AppTab.PROGRESS, strings.navProgress, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_progress"),
                NavDest(AppTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
            )

            val showNavBar = !showCustomStudio && !showLevelSelection && !(selectedTab == AppTab.WORKOUT && activeWorkout.isActive)

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showNavBar && !useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars,
                                tonalElevation = 0.dp
                            ) {
                                destinations.forEach { dest ->
                                    val selected = selectedTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            if (dest.tab == AppTab.WORKOUT && activeWorkout.isActive) {
                                                BadgedBox(badge = { Badge(containerColor = ext.accentLime) }) {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = dest.label
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(dest.tag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showNavBar && useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(Modifier.height(12.dp))
                                destinations.forEach { dest ->
                                    val selected = selectedTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label, maxLines = 1) },
                                        modifier = Modifier.testTag(dest.tag)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            val contentMod = Modifier
                                .fillMaxHeight()
                                .widthIn(max = 760.dp)

                            if (showCustomStudio) {
                                CustomRoutineStudioScreen(
                                    existingRoutine = studioEditingRoutine,
                                    exercises = exercises,
                                    preferences = preferences,
                                    nextSortOrder = routines.size,
                                    onSave = { routine, items, startNow ->
                                        viewModel.saveRoutine(routine, items)
                                        viewModel.selectActiveRoutine(routine.id)
                                        showCustomStudio = false
                                        studioEditingRoutine = null
                                        if (startNow) {
                                            viewModel.startRoutineWorkout(RoutineWithItems(routine, items))
                                        } else {
                                            viewModel.selectTab(AppTab.WORKOUT)
                                        }
                                    },
                                    onCancel = {
                                        showCustomStudio = false
                                        studioEditingRoutine = null
                                    },
                                    modifier = contentMod
                                )
                            } else when (selectedTab) {
                                AppTab.HOME -> HomeScreen(
                                    exercises = exercises,
                                    routines = routines,
                                    sessions = sessions,
                                    preferences = preferences,
                                    activeWorkout = activeWorkout,
                                    onStartWorkout = { viewModel.startRoutineWorkout(it) },
                                    onResumeWorkout = { viewModel.selectTab(AppTab.WORKOUT) },
                                    onSelectRoutine = { viewModel.selectActiveRoutine(it) },
                                    onOpenProgressions = { cat ->
                                        progressionInitialCategory = cat
                                        viewModel.selectTab(AppTab.PROGRESSIONS)
                                    },
                                    onOpenPlanner = { viewModel.selectTab(AppTab.WORKOUT) },
                                    onCreateCustomPlan = {
                                        studioEditingRoutine = null
                                        showCustomStudio = true
                                    },
                                    onOpenProgress = { viewModel.selectTab(AppTab.PROGRESS) },
                                    modifier = contentMod
                                )

                                AppTab.PROGRESSIONS -> ProgressionsScreen(
                                    exercises = exercises,
                                    personalRecords = personalRecords,
                                    initialCategory = progressionInitialCategory,
                                    onSetActiveLevel = { viewModel.setActiveLevel(it) },
                                    onToggleMastered = { viewModel.toggleMastered(it) },
                                    onAddCustomExercise = { n, c, t, st, tg, m, cue, uri ->
                                        viewModel.addCustomExercise(n, c, t, st, tg, m, cue, uri)
                                    },
                                    onDeleteCustomExercise = { viewModel.deleteCustomExercise(it) },
                                    modifier = contentMod
                                )

                                AppTab.WORKOUT -> {
                                    if (activeWorkout.isActive) {
                                        ActiveWorkoutScreen(
                                            state = activeWorkout,
                                            exercises = exercises,
                                            preferences = preferences,
                                            deletedSetUndo = deletedSetUndo,
                                            restFlashEvent = restFlashEvent,
                                            onUpdateReps = { b, sId, l, r -> viewModel.updateSetReps(b, sId, l, r) },
                                            onToggleSyncLR = { b, sId -> viewModel.toggleSetSyncLR(b, sId) },
                                            onUpdateHoldSec = { b, sId, sec -> viewModel.updateSetHoldSeconds(b, sId, sec) },
                                            onUpdateFormQuality = { b, sId, fq -> viewModel.updateSetFormQuality(b, sId, fq) },
                                            onToggleCompleted = { b, sId -> viewModel.toggleSetCompleted(b, sId) },
                                            onToggleHoldTimer = { b, sId -> viewModel.startOrToggleHoldTimer(b, sId) },
                                            onResetHoldTimer = { b, sId -> viewModel.resetHoldTimer(b, sId) },
                                            onAdjustRestTimer = { viewModel.adjustRestTimer(it) },
                                            onSkipRestTimer = { viewModel.skipRestTimer() },
                                            onDuplicateSet = { b, sId -> viewModel.duplicateSet(b, sId) },
                                            onDeleteSet = { b, sId -> viewModel.deleteSetWithUndo(b, sId) },
                                            onUndoDeleteSet = { viewModel.undoDeleteSet() },
                                            onDismissUndoSet = { viewModel.dismissUndoSet() },
                                            onAddSet = { b, w -> viewModel.addSetToBlock(b, w) },
                                            onSwapLevel = { b, d -> viewModel.swapBlockLevel(b, d) },
                                            onSetBlockLevel = { b, lvl -> viewModel.setBlockLevel(b, lvl) },
                                            onUpdatePreferences = { viewModel.updatePreferences(it) },
                                            onUpdateNotes = { viewModel.updateActiveWorkoutNotes(it) },
                                            onFinish = { viewModel.finishActiveWorkout() },
                                            onDiscard = { viewModel.discardActiveWorkout() },
                                            onNavigateBack = { viewModel.selectTab(AppTab.HOME) },
                                            modifier = contentMod
                                        )
                                    } else {
                                        RoutinePlannerScreen(
                                            exercises = exercises,
                                            routines = routines,
                                            preferences = preferences,
                                            onOpenCustomStudio = { editing ->
                                                studioEditingRoutine = editing
                                                showCustomStudio = true
                                            },
                                            onSelectActiveRoutine = { viewModel.selectActiveRoutine(it) },
                                            onStartWorkout = { viewModel.startRoutineWorkout(it) },
                                            onSaveRoutine = { r, items -> viewModel.saveRoutine(r, items) },
                                            onDeleteRoutine = { viewModel.deleteRoutine(it) },
                                            onToggleDeload = { active ->
                                                viewModel.updatePreferences { it.copy(deloadWeekActive = active) }
                                            },
                                            modifier = contentMod
                                        )
                                    }
                                }

                                AppTab.PROGRESS -> ProgressScreen(
                                    exercises = exercises,
                                    sessions = sessions,
                                    bodyWeights = bodyWeights,
                                    photos = photos,
                                    preferences = preferences,
                                    onAddBodyWeight = { kg, note -> viewModel.addBodyWeight(kg, note) },
                                    onDeleteBodyWeight = { viewModel.deleteBodyWeight(it) },
                                    onSetGoalWeightKg = { kg ->
                                        viewModel.updatePreferences { it.copy(goalWeightKg = kg) }
                                    },
                                    onAddProgressPhoto = { uri, lbl, note -> viewModel.addProgressPhoto(uri, lbl, note) },
                                    onDeleteProgressPhoto = { viewModel.deleteProgressPhoto(it) },
                                    onUpdateSession = { viewModel.updateHistorySession(it) },
                                    onUpdateSet = { viewModel.updateHistorySet(it) },
                                    onDeleteSession = { viewModel.deleteHistorySession(it) },
                                    modifier = contentMod
                                )

                                AppTab.SETTINGS -> {
                                    if (showLevelSelection) {
                                        LevelSelectionScreen(
                                            exercises = exercises,
                                            onSetCategoryLevel = { cat, lvl -> viewModel.setCategoryLevel(cat, lvl) },
                                            onApplyLevelPreset = { lvl -> viewModel.applyAllCategoriesLevelPreset(lvl) },
                                            onBack = { showLevelSelection = false },
                                            modifier = contentMod
                                        )
                                    } else {
                                        SettingsScreen(
                                            preferences = preferences,
                                            exercises = exercises,
                                            streakDays = widgetStreakDays,
                                            recoveryPercent = widgetRecoveryPercent,
                                            onOpenLevelSelection = { showLevelSelection = true },
                                            onStartQuickSession = { viewModel.startTodaysTwentyMinSession() },
                                            onWidgetStatusMessage = { viewModel.showMessage(it) },
                                            onUpdatePreferences = { viewModel.updatePreferences(it) },
                                            onExportJson = { viewModel.exportJsonToUri(it) },
                                            onImportJson = { viewModel.importJsonFromUri(it) },
                                            onExportCsv = { viewModel.exportCsvToUri(it) },
                                            onImportCsv = { viewModel.importCsvFromUri(it) },
                                            modifier = contentMod
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Auto Level-Up Mastery Dialog
            levelUpCandidates.firstOrNull()?.let { candidate ->
                AlertDialog(
                    onDismissRequest = { viewModel.dismissLevelUp(candidate) },
                    icon = {
                        Icon(
                            Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = ext.masteryGold
                        )
                    },
                    title = { Text(strings.levelUpTitle) },
                    text = {
                        Column {
                            Text(strings.levelUpMessage)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Mastered: L${candidate.masteredExercise.level} ${candidate.masteredExercise.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ext.masteryGold
                            )
                            Text(
                                text = "Next Level: L${candidate.nextExercise.level} ${candidate.nextExercise.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    confirmButton = {
                        Button(onClick = { viewModel.acceptLevelUp(candidate) }) {
                            Text(strings.unlockAndSwap)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissLevelUp(candidate) }) {
                            Text(strings.keepCurrent)
                        }
                    }
                )
            }

            // CSV Import Summary Dialog
            csvImportResult?.let { summary ->
                AlertDialog(
                    onDismissRequest = { viewModel.dismissCsvImportResult() },
                    title = { Text("CSV Import Complete (${summary.detectedFormat})") },
                    text = {
                        Column {
                            Text("Sessions imported: ${summary.sessionsImported}")
                            Text("Bodyweight sets imported: ${summary.setsImported}")
                            Text("Custom exercises created: ${summary.customExercisesCreated}")
                        }
                    },
                    confirmButton = {
                        Button(onClick = { viewModel.dismissCsvImportResult() }) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }
}
