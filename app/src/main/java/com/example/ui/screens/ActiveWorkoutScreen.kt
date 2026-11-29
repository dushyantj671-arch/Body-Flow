package com.example.ui.screens

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.ActiveExerciseBlock
import com.example.data.ActiveSetEntry
import com.example.data.ActiveWorkoutState
import com.example.data.AppPreferences
import com.example.data.ExerciseEntity
import com.example.data.FormQuality
import com.example.data.HoldTimerState
import com.example.data.TrackingType
import com.example.domain.TrainingCalculators
import com.example.i18n.LocalStrings
import com.example.ui.DeletedSetUndo
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.ui.theme.MonoTimerLarge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    state: ActiveWorkoutState,
    exercises: List<ExerciseEntity>,
    preferences: AppPreferences,
    deletedSetUndo: DeletedSetUndo?,
    restFlashEvent: Int,
    onUpdateReps: (String, String, Int?, Int?) -> Unit,
    onToggleSyncLR: (String, String) -> Unit,
    onUpdateHoldSec: (String, String, Int) -> Unit,
    onUpdateFormQuality: (String, String, FormQuality) -> Unit,
    onToggleCompleted: (String, String) -> Unit,
    onToggleHoldTimer: (String, String) -> Unit,
    onResetHoldTimer: (String, String) -> Unit,
    onAdjustRestTimer: (Int) -> Unit,
    onSkipRestTimer: () -> Unit,
    onDuplicateSet: (String, String) -> Unit,
    onDeleteSet: (String, String) -> Unit,
    onUndoDeleteSet: () -> Unit,
    onDismissUndoSet: () -> Unit,
    onAddSet: (String, Boolean) -> Unit,
    onSwapLevel: (String, Int) -> Unit,
    onSetBlockLevel: (String, Int) -> Unit = { _, _ -> },
    onUpdatePreferences: ((AppPreferences) -> AppPreferences) -> Unit = {},
    onUpdateNotes: (String) -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current
    val context = LocalContext.current
    val exById = remember(exercises) { exercises.associateBy { it.id } }
    val expandedDemos = remember { mutableStateMapOf<String, Boolean>() }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showOptionsMenu by remember { mutableStateOf(false) }
    var showChangeLevelsDialog by remember { mutableStateOf(false) }

    // Back handler keeps session alive in background & returns to Home
    BackHandler { onNavigateBack() }

    // Native Android Screen Wake Lock while workout is active
    DisposableEffect(preferences.keepScreenOn, state.isActive) {
        val window = (context as? Activity)?.window
        if (preferences.keepScreenOn && state.isActive) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Screen flash animation when rest timer finishes
    val flashAlpha = remember { Animatable(0f) }
    LaunchedEffect(restFlashEvent) {
        if (restFlashEvent > 0 && preferences.restScreenFlash) {
            flashAlpha.snapTo(0.45f)
            flashAlpha.animateTo(0f, animationSpec = tween(durationMillis = 650))
        }
    }

    val progressFraction = (state.elapsedSeconds.toFloat() / TrainingCalculators.TWENTY_MINUTES_SECONDS.toFloat())
        .coerceIn(0f, 1f)
    val overTwenty = state.elapsedSeconds > TrainingCalculators.TWENTY_MINUTES_SECONDS

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky 20-Minute Session Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = TrainingCalculators.formatDurationMMSS(state.elapsedSeconds),
                                    style = MonoTimerLarge,
                                    color = if (overTwenty) ext.alertCoral else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "/ 20:00",
                                    style = MonoMetricSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (preferences.keepScreenOn) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbSunny,
                                        contentDescription = "Wake lock active",
                                        tint = ext.accentLime,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = state.routineName + if (state.isDeload) " • DELOAD" else "",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box {
                                IconButton(
                                    onClick = { showOptionsMenu = true },
                                    modifier = Modifier.testTag("workout_options_menu_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.MoreVert,
                                        contentDescription = "Session options",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                DropdownMenu(
                                    expanded = showOptionsMenu,
                                    onDismissRequest = { showOptionsMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Change Exercise Levels") },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.Tune,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        onClick = {
                                            showOptionsMenu = false
                                            showChangeLevelsDialog = true
                                        },
                                        modifier = Modifier.testTag("workout_menu_change_levels")
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (preferences.keepScreenOn) "Keep Screen On: ON"
                                                else "Keep Screen On: OFF"
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.WbSunny,
                                                contentDescription = null,
                                                tint = if (preferences.keepScreenOn) ext.accentLime
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        onClick = {
                                            showOptionsMenu = false
                                            onUpdatePreferences { it.copy(keepScreenOn = !it.keepScreenOn) }
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (preferences.restAudioBeep) "Rest Audio Beep: ON"
                                                else "Rest Audio Beep: OFF"
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                if (preferences.restAudioBeep) Icons.Rounded.VolumeUp
                                                else Icons.Rounded.VolumeOff,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            showOptionsMenu = false
                                            onUpdatePreferences { it.copy(restAudioBeep = !it.restAudioBeep) }
                                        }
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showDiscardDialog = true },
                                modifier = Modifier.testTag("workout_discard_button")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = s.discardWorkout, tint = ext.alertCoral)
                            }
                            Button(
                                onClick = onFinish,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("workout_finish_button")
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(s.finishWorkout)
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        color = if (overTwenty) ext.alertCoral else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }

            // Auto-Starting Rest Timer Banner
            AnimatedVisibility(visible = state.restTimer != null) {
                state.restTimer?.let { rt ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, ext.holdCyan),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("rest_timer_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = ext.holdCyan)
                                Column {
                                    Text(
                                        text = s.restTimer,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = TrainingCalculators.formatDurationMMSS(rt.remainingSeconds),
                                        style = MonoMetricMedium,
                                        color = ext.holdCyan
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                OutlinedButton(
                                    onClick = { onAdjustRestTimer(-15) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(38.dp)
                                ) { Text("-15s", style = MonoMetricSmall) }
                                OutlinedButton(
                                    onClick = { onAdjustRestTimer(15) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(38.dp)
                                ) { Text("+15s", style = MonoMetricSmall) }
                                Button(
                                    onClick = onSkipRestTimer,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .height(38.dp)
                                        .testTag("rest_skip_button")
                                ) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = s.skip, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Swipe Gesture Hint
            Text(
                text = s.swipeHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Exercise Cards
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(state.blocks, key = { it.blockId }) { block ->
                    val ex = exById[block.exerciseId] ?: return@items
                    val showDemo = expandedDemos[block.blockId] == true

                    ActiveExerciseCard(
                        block = block,
                        exercise = ex,
                        holdTimer = state.holdTimer,
                        showFormQuality = preferences.moduleFormQuality,
                        showDemo = showDemo,
                        onToggleDemo = { expandedDemos[block.blockId] = !showDemo },
                        onSwapLevel = { delta -> onSwapLevel(block.blockId, delta) },
                        onUpdateReps = { setId, l, r -> onUpdateReps(block.blockId, setId, l, r) },
                        onToggleSyncLR = { setId -> onToggleSyncLR(block.blockId, setId) },
                        onUpdateHoldSec = { setId, sec -> onUpdateHoldSec(block.blockId, setId, sec) },
                        onUpdateFormQuality = { setId, fq -> onUpdateFormQuality(block.blockId, setId, fq) },
                        onToggleCompleted = { setId -> onToggleCompleted(block.blockId, setId) },
                        onToggleHoldTimer = { setId -> onToggleHoldTimer(block.blockId, setId) },
                        onResetHoldTimer = { setId -> onResetHoldTimer(block.blockId, setId) },
                        onDuplicateSet = { setId -> onDuplicateSet(block.blockId, setId) },
                        onDeleteSet = { setId -> onDeleteSet(block.blockId, setId) },
                        onAddSet = { warmup -> onAddSet(block.blockId, warmup) }
                    )
                }

                item {
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = onUpdateNotes,
                        label = { Text("Session Notes") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Undo Delete Set Floating Snackbar
        AnimatedVisibility(
            visible = deletedSetUndo != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.inverseSurface,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Set removed",
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row {
                        TextButton(
                            onClick = onUndoDeleteSet,
                            modifier = Modifier.testTag("undo_delete_set_button")
                        ) {
                            Text(s.undo, color = ext.accentLime)
                        }
                        IconButton(onClick = onDismissUndoSet) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Dismiss",
                                tint = MaterialTheme.colorScheme.inverseOnSurface
                            )
                        }
                    }
                }
            }
        }

        // Rest Timer Screen Flash Overlay
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ext.accentLime.copy(alpha = flashAlpha.value))
            )
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("${s.discardWorkout}?") },
            text = { Text("Your active sets will not be saved.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        onDiscard()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.alertCoral)
                ) { Text(s.discardWorkout) }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text(s.cancel) }
            }
        )
    }

    if (showChangeLevelsDialog) {
        AlertDialog(
            onDismissRequest = { showChangeLevelsDialog = false },
            icon = { Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Change Session Levels") },
            text = {
                val swappable = state.blocks.mapNotNull { blk ->
                    val ex = exById[blk.exerciseId]
                    if (ex != null && !ex.isCustom) blk to ex else null
                }
                if (swappable.isEmpty()) {
                    Text(
                        text = "This session only contains custom exercises.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(swappable, key = { it.first.blockId }) { (blk, curEx) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${curEx.category} • ${curEx.name}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        (1..6).forEach { lvl ->
                                            val selected = curEx.level == lvl
                                            FilterChip(
                                                selected = selected,
                                                onClick = { onSetBlockLevel(blk.blockId, lvl) },
                                                label = { Text("L$lvl", style = MonoMetricSmall) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("session_level_${blk.blockId}_l$lvl")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showChangeLevelsDialog = false }) { Text("Done") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ActiveExerciseCard(
    block: ActiveExerciseBlock,
    exercise: ExerciseEntity,
    holdTimer: HoldTimerState?,
    showFormQuality: Boolean,
    showDemo: Boolean,
    onToggleDemo: () -> Unit,
    onSwapLevel: (Int) -> Unit,
    onUpdateReps: (String, Int?, Int?) -> Unit,
    onToggleSyncLR: (String) -> Unit,
    onUpdateHoldSec: (String, Int) -> Unit,
    onUpdateFormQuality: (String, FormQuality) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onToggleHoldTimer: (String) -> Unit,
    onResetHoldTimer: (String) -> Unit,
    onDuplicateSet: (String) -> Unit,
    onDeleteSet: (String) -> Unit,
    onAddSet: (Boolean) -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current
    val trackingType = exercise.trackingTypeEnum()

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (block.supersetGroupId != null) ext.holdCyan.copy(alpha = 0.65f) else ext.hairlineBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header + Mid-Workout -1 / +1 Level Swap
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (block.supersetGroupId != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = block.supersetGroupId,
                                    style = MonoMetricSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (!exercise.isCustom) {
                            Text(
                                text = "L${exercise.level} • ${exercise.category}",
                                style = MonoMetricSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(onClick = onToggleDemo) {
                    Icon(
                        imageVector = if (showDemo) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Toggle animation demo"
                    )
                }
            }

            // Quick -1 Level / +1 Level Mid-Workout Swap Controls
            if (!exercise.isCustom) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onSwapLevel(-1) },
                        enabled = exercise.level > 1,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("swap_level_down_${block.blockId}")
                    ) { Text("-1 Level", style = MonoMetricSmall) }

                    OutlinedButton(
                        onClick = { onSwapLevel(1) },
                        enabled = exercise.level < 6,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("swap_level_up_${block.blockId}")
                    ) { Text("+1 Level", style = MonoMetricSmall) }

                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Goal ${formatMasteryTarget(exercise)}",
                        style = MonoMetricSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Expandable Animated Demo & Form Cue
            AnimatedVisibility(visible = showDemo) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExerciseDemoCanvas(
                        animationKey = exercise.animationKey,
                        compact = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(155.dp)
                    )
                    Text(
                        text = exercise.formCue,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Set Rows with Swipe-Right Copy & Swipe-Left Delete
            block.sets.forEachIndexed { setIdx, setEntry ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        when (value) {
                            SwipeToDismissBoxValue.EndToStart -> {
                                onDeleteSet(setEntry.localId)
                                true
                            }
                            SwipeToDismissBoxValue.StartToEnd -> {
                                onDuplicateSet(setEntry.localId)
                                false // snap back after duplicating
                            }
                            else -> false
                        }
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {
                        val isCopy = dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd
                        val bg = if (isCopy) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.errorContainer
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .padding(horizontal = 16.dp),
                            contentAlignment = if (isCopy) Alignment.CenterStart else Alignment.CenterEnd
                        ) {
                            Icon(
                                imageVector = if (isCopy) Icons.Rounded.ContentCopy else Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = if (isCopy) ext.holdCyan else ext.alertCoral
                            )
                        }
                    }
                ) {
                    ActiveSetRow(
                        setIndex = setIdx + 1,
                        entry = setEntry,
                        trackingType = trackingType,
                        holdTimer = holdTimer?.takeIf { it.blockId == block.blockId && it.setLocalId == setEntry.localId },
                        showFormQuality = showFormQuality,
                        onUpdateReps = { l, r -> onUpdateReps(setEntry.localId, l, r) },
                        onToggleSyncLR = { onToggleSyncLR(setEntry.localId) },
                        onUpdateHoldSec = { sec -> onUpdateHoldSec(setEntry.localId, sec) },
                        onUpdateFormQuality = { fq -> onUpdateFormQuality(setEntry.localId, fq) },
                        onToggleCompleted = { onToggleCompleted(setEntry.localId) },
                        onToggleHoldTimer = { onToggleHoldTimer(setEntry.localId) },
                        onResetHoldTimer = { onResetHoldTimer(setEntry.localId) }
                    )
                }
            }

            // Add Set / Warm-up Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = { onAddSet(false) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.addSet)
                }
                TextButton(
                    onClick = { onAddSet(true) }
                ) {
                    Text("+ ${s.warmupShort}")
                }
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    setIndex: Int,
    entry: ActiveSetEntry,
    trackingType: TrackingType,
    holdTimer: HoldTimerState?,
    showFormQuality: Boolean,
    onUpdateReps: (Int?, Int?) -> Unit,
    onToggleSyncLR: () -> Unit,
    onUpdateHoldSec: (Int) -> Unit,
    onUpdateFormQuality: (FormQuality) -> Unit,
    onToggleCompleted: () -> Unit,
    onToggleHoldTimer: () -> Unit,
    onResetHoldTimer: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (entry.completed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (entry.completed) MaterialTheme.colorScheme.primary else ext.hairlineBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Set badge (W or number)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (entry.isWarmup) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = if (entry.isWarmup) "W" else "$setIndex",
                        style = MonoMetricSmall,
                        color = if (entry.isWarmup) ext.holdCyan else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                // Dynamic input area by tracking type
                when (trackingType) {
                    TrackingType.REPS -> {
                        CompactStepper(
                            label = "REPS",
                            value = entry.repsLeft,
                            onChange = { onUpdateReps(it, it) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    TrackingType.UNILATERAL_REPS -> {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CompactStepper(
                                label = "L",
                                value = entry.repsLeft,
                                onChange = { onUpdateReps(it, null) },
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = onToggleSyncLR,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("sync_lr_toggle_${entry.localId}")
                            ) {
                                Icon(
                                    imageVector = if (entry.syncLeftRight) Icons.Rounded.Link else Icons.Rounded.LinkOff,
                                    contentDescription = s.syncLR,
                                    tint = if (entry.syncLeftRight) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            CompactStepper(
                                label = "R",
                                value = entry.repsRight,
                                onChange = { onUpdateReps(null, it) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    TrackingType.HOLD_SECONDS -> {
                        val liveSec = if (holdTimer != null && holdTimer.isRunning) holdTimer.elapsedSeconds else entry.holdSeconds
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (holdTimer?.isRunning == true) ext.holdCyan else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .height(44.dp)
                                    .clickable { onToggleHoldTimer() }
                                    .testTag("hold_timer_toggle_${entry.localId}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (holdTimer?.isRunning == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = s.holdTimer,
                                        tint = if (holdTimer?.isRunning == true) Color(0xFF0B0D10) else ext.holdCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${liveSec}s",
                                        style = MonoMetricSmall,
                                        color = if (holdTimer?.isRunning == true) Color(0xFF0B0D10) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            if (holdTimer != null) {
                                IconButton(onClick = onResetHoldTimer, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset hold", modifier = Modifier.size(16.dp))
                                }
                            } else {
                                CompactStepper(
                                    label = "SEC",
                                    value = entry.holdSeconds,
                                    step = 5,
                                    onChange = onUpdateHoldSec,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Complete Set Check Button (48dp touch target)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (entry.completed) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onToggleCompleted() }
                        .testTag("complete_set_${entry.localId}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Complete set",
                            tint = if (entry.completed) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Optional Form Quality Selector + Live PR Badge
            if (showFormQuality || entry.isPr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (showFormQuality) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                FormQuality.CLEAN to s.formClean,
                                FormQuality.GRIND to s.formGrind,
                                FormQuality.BREAKDOWN to s.formBreakdown
                            ).forEach { (fq, label) ->
                                val selected = entry.formQuality == fq
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) {
                                        when (fq) {
                                            FormQuality.CLEAN -> ext.recoveryGreen.copy(alpha = 0.22f)
                                            FormQuality.GRIND -> ext.recoveryAmber.copy(alpha = 0.22f)
                                            FormQuality.BREAKDOWN -> ext.alertCoral.copy(alpha = 0.22f)
                                        }
                                    } else Color.Transparent,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) ext.hairlineBorder else ext.hairlineBorder.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.clickable { onUpdateFormQuality(fq) }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (entry.isPr) {
                        Surface(
                            color = ext.masteryGold.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = ext.masteryGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = s.prBadge,
                                    style = MonoMetricSmall,
                                    color = ext.masteryGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStepper(
    label: String,
    value: Int,
    step: Int = 1,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clickable { onChange((value - step).coerceAtLeast(0)) }
            ) {
                Text("−", style = MaterialTheme.typography.titleMedium)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$value", style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clickable { onChange((value + step).coerceAtMost(999)) }
            ) {
                Text("+", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
