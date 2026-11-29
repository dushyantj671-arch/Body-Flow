package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.RoutineEntity
import com.example.data.RoutineItemEntity
import com.example.data.RoutineWithItems
import com.example.data.TrackingType
import com.example.domain.RoutinePdfPrinter
import com.example.domain.TrainingCalculators
import com.example.i18n.LocalStrings
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import java.util.UUID

@Composable
fun RoutinePlannerScreen(
    exercises: List<ExerciseEntity>,
    routines: List<RoutineWithItems>,
    preferences: AppPreferences,
    onOpenCustomStudio: (RoutineWithItems?) -> Unit,
    onSelectActiveRoutine: (String) -> Unit = {},
    onStartWorkout: (RoutineWithItems) -> Unit,
    onSaveRoutine: (RoutineEntity, List<RoutineItemEntity>) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onToggleDeload: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current
    val context = LocalContext.current

    val exById = remember(exercises) { exercises.associateBy { it.id } }
    val activeByCat = remember(exercises) {
        exercises.filter { !it.isCustom && it.isActiveLevel }.associateBy { it.categoryEnum() }
    }

    var selectedRoutineId by remember(routines, preferences.activeRoutineId) {
        mutableStateOf(
            routines.firstOrNull { it.routine.id == preferences.activeRoutineId }?.routine?.id
                ?: routines.firstOrNull()?.routine?.id.orEmpty()
        )
    }

    val currentRoutineWithItems = routines.firstOrNull { it.routine.id == selectedRoutineId } ?: routines.firstOrNull()

    var editName by remember(currentRoutineWithItems?.routine?.id) {
        mutableStateOf(currentRoutineWithItems?.routine?.name.orEmpty())
    }
    var editDesc by remember(currentRoutineWithItems?.routine?.id) {
        mutableStateOf(currentRoutineWithItems?.routine?.description.orEmpty())
    }
    var editAutoAdapt by remember(currentRoutineWithItems?.routine?.id) {
        mutableStateOf(currentRoutineWithItems?.routine?.autoAdaptLevels ?: false)
    }
    val editItems = remember(currentRoutineWithItems?.routine?.id) {
        mutableStateListOf<RoutineItemEntity>()
    }

    LaunchedEffect(currentRoutineWithItems) {
        currentRoutineWithItems?.let { rw ->
            editName = rw.routine.name
            editDesc = rw.routine.description
            editAutoAdapt = rw.routine.autoAdaptLevels
            editItems.clear()
            editItems.addAll(rw.items.sortedBy { it.orderIndex })
        }
    }

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showEditInfoDialog by remember { mutableStateOf(false) }

    val isDeload = preferences.moduleDeloads && preferences.deloadWeekActive
    val durationEst = TrainingCalculators.estimateRoutineDuration(
        items = editItems,
        autoAdaptLevels = editAutoAdapt,
        isDeload = isDeload,
        exercisesById = exById,
        activeByCategory = activeByCat
    )
    val flowScore = TrainingCalculators.calculateBodyFlowScore(
        items = editItems,
        autoAdaptLevels = editAutoAdapt,
        isDeload = isDeload,
        exercisesById = exById,
        activeByCategory = activeByCat
    )

    fun persistCurrentEdits() {
        val base = currentRoutineWithItems?.routine ?: return
        onSaveRoutine(
            base.copy(
                name = editName.ifBlank { base.name },
                description = editDesc.trim(),
                autoAdaptLevels = editAutoAdapt
            ),
            editItems.toList()
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header with prominent Custom Plan button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = s.routinePlanner,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { onOpenCustomStudio(null) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(42.dp)
                    .testTag("planner_new_routine_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Custom Studio")
            }
        }

        // Routine Selector Strip + Custom Plan chip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            items(routines, key = { it.routine.id }) { rw ->
                FilterChip(
                    selected = rw.routine.id == currentRoutineWithItems?.routine?.id,
                    onClick = {
                        selectedRoutineId = rw.routine.id
                        onSelectActiveRoutine(rw.routine.id)
                    },
                    label = {
                        Text(
                            text = if (!rw.routine.isStarter) "★ ${rw.routine.name}" else rw.routine.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("planner_tab_${rw.routine.id}")
                )
            }
            item(key = "chip_new_custom") {
                FilterChip(
                    selected = false,
                    onClick = { onOpenCustomStudio(null) },
                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(s.newRoutine) },
                    modifier = Modifier.testTag("planner_chip_new_custom")
                )
            }
        }

        // Sticky Live 20-Minute Duration Estimator Bar
        Surface(
            color = if (durationEst.isOverTwentyMinutes) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                1.dp,
                if (durationEst.isOverTwentyMinutes) ext.alertCoral else MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("live_duration_estimator_bar")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (durationEst.isOverTwentyMinutes) Icons.Rounded.Warning else Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (durationEst.isOverTwentyMinutes) ext.alertCoral else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = s.estDuration,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (durationEst.isOverTwentyMinutes) MaterialTheme.colorScheme.onErrorContainer
                            else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = "${TrainingCalculators.formatDurationMMSS(durationEst.totalSeconds)} / 20:00",
                        style = MonoMetricMedium,
                        color = if (durationEst.isOverTwentyMinutes) ext.alertCoral
                        else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                if (durationEst.isOverTwentyMinutes) {
                    Text(
                        text = s.overTwentyWarning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                } else {
                    Text(
                        text = "Work ${TrainingCalculators.formatDurationMMSS(durationEst.workingSeconds)} • Rest ${TrainingCalculators.formatDurationMMSS(durationEst.restSeconds)}",
                        style = MonoMetricSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        if (currentRoutineWithItems == null) return

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Live BodyFlow Score Card for the active routine
            item {
                BodyFlowScoreCard(
                    score = flowScore,
                    duration = durationEst,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Plan Info, Controls, Duplicate-as-Custom, PDF Print, Start Session
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.hairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                        text = editName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!currentRoutineWithItems.routine.isStarter) {
                                        Surface(
                                            color = ext.holdCyan.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(5.dp)
                                        ) {
                                            Text(
                                                text = "CUSTOM",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.holdCyan,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                if (editDesc.isNotBlank()) {
                                    Text(
                                        text = editDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = { showEditInfoDialog = true },
                                    modifier = Modifier.testTag("planner_edit_info_button")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Rename plan")
                                }
                                IconButton(
                                    onClick = {
                                        val copyId = "routine_${UUID.randomUUID().toString().take(8)}"
                                        val copyRoutine = currentRoutineWithItems.routine.copy(
                                            id = copyId,
                                            name = "$editName (Custom)",
                                            isStarter = false,
                                            rotationGroup = null,
                                            sortOrder = routines.size
                                        )
                                        val copyItems = editItems.mapIndexed { idx, it ->
                                            it.copy(
                                                id = "ri_${UUID.randomUUID().toString().take(8)}",
                                                routineId = copyId,
                                                orderIndex = idx
                                            )
                                        }
                                        onSaveRoutine(copyRoutine, copyItems)
                                        selectedRoutineId = copyId
                                        onSelectActiveRoutine(copyId)
                                    },
                                    modifier = Modifier.testTag("planner_duplicate_custom_button")
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate as custom plan")
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(s.autoAdapt, style = MaterialTheme.typography.titleSmall)
                            Switch(
                                checked = editAutoAdapt,
                                onCheckedChange = {
                                    editAutoAdapt = it
                                    persistCurrentEdits()
                                },
                                modifier = Modifier.testTag("planner_autoadapt_switch")
                            )
                        }

                        if (preferences.moduleDeloads) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(s.deloadWeek, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "-35% sets & target reps/holds",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = preferences.deloadWeekActive,
                                    onCheckedChange = onToggleDeload,
                                    modifier = Modifier.testTag("planner_deload_switch")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    persistCurrentEdits()
                                    val updated = RoutineWithItems(
                                        currentRoutineWithItems.routine.copy(
                                            name = editName.ifBlank { currentRoutineWithItems.routine.name },
                                            description = editDesc.trim(),
                                            autoAdaptLevels = editAutoAdapt
                                        ),
                                        editItems.toList()
                                    )
                                    onStartWorkout(updated)
                                },
                                enabled = editItems.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("planner_start_session_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(s.startRoutine)
                            }
                            OutlinedButton(
                                onClick = {
                                    persistCurrentEdits()
                                    onOpenCustomStudio(
                                        RoutineWithItems(
                                            currentRoutineWithItems.routine.copy(
                                                name = editName.ifBlank { currentRoutineWithItems.routine.name },
                                                description = editDesc.trim(),
                                                autoAdaptLevels = editAutoAdapt
                                            ),
                                            editItems.toList()
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("planner_open_studio_button")
                            ) {
                                Text("Studio")
                            }
                            OutlinedButton(
                                onClick = {
                                    RoutinePdfPrinter.printRoutine(
                                        context = context,
                                        routine = currentRoutineWithItems.routine.copy(
                                            name = editName.ifBlank { currentRoutineWithItems.routine.name },
                                            autoAdaptLevels = editAutoAdapt
                                        ),
                                        items = editItems.toList(),
                                        exercisesById = exById,
                                        activeByCategory = activeByCat,
                                        isDeload = isDeload
                                    )
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("planner_print_pdf_button")
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = s.printPdf)
                            }
                        }
                    }
                }
            }

            // Exercise Items List
            itemsIndexed(editItems, key = { _, item -> item.id }) { idx, item ->
                val resolved = TrainingCalculators.resolveExercise(item, editAutoAdapt, exById, activeByCat)
                val effSets = TrainingCalculators.deloadSets(item.workingSets, isDeload)
                val baseTarget = if (editAutoAdapt && resolved != null) resolved.masteryTarget else item.targetValue
                val effTarget = TrainingCalculators.deloadTarget(baseTarget, isDeload)
                val unit = when (resolved?.trackingTypeEnum()) {
                    TrackingType.HOLD_SECONDS -> "s"
                    TrackingType.UNILATERAL_REPS -> "/side"
                    else -> " reps"
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (item.supersetGroupId != null) ext.holdCyan.copy(alpha = 0.65f) else ext.hairlineBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                                    if (item.supersetGroupId != null) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "${s.supersetLink} ${item.supersetGroupId}",
                                                style = MonoMetricSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (resolved != null && resolved.level > 0) {
                                        Text(
                                            text = "L${resolved.level}",
                                            style = MonoMetricSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = resolved?.name ?: item.exerciseId,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        if (idx > 0) {
                                            val moved = editItems.removeAt(idx)
                                            editItems.add(idx - 1, moved)
                                            persistCurrentEdits()
                                        }
                                    },
                                    enabled = idx > 0
                                ) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up")
                                }
                                IconButton(
                                    onClick = {
                                        if (idx < editItems.lastIndex) {
                                            val moved = editItems.removeAt(idx)
                                            editItems.add(idx + 1, moved)
                                            persistCurrentEdits()
                                        }
                                    },
                                    enabled = idx < editItems.lastIndex
                                ) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down")
                                }
                                IconButton(
                                    onClick = {
                                        editItems.removeAt(idx)
                                        persistCurrentEdits()
                                    }
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = s.delete, tint = ext.alertCoral)
                                }
                            }
                        }

                        // Stepper Controls: Sets, Target, Warmup, Rest
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStepper(
                                label = s.setsLabel,
                                valueText = if (isDeload) "$effSets (${item.workingSets})" else "${item.workingSets}",
                                onMinus = {
                                    editItems[idx] = item.copy(workingSets = (item.workingSets - 1).coerceAtLeast(1))
                                    persistCurrentEdits()
                                },
                                onPlus = {
                                    editItems[idx] = item.copy(workingSets = (item.workingSets + 1).coerceAtMost(8))
                                    persistCurrentEdits()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            MiniStepper(
                                label = if (resolved?.trackingTypeEnum() == TrackingType.HOLD_SECONDS) "Hold" else "Target",
                                valueText = "$effTarget$unit",
                                onMinus = {
                                    val step = if (resolved?.trackingTypeEnum() == TrackingType.HOLD_SECONDS) 5 else 1
                                    editItems[idx] = item.copy(targetValue = (item.targetValue - step).coerceAtLeast(3))
                                    persistCurrentEdits()
                                },
                                onPlus = {
                                    val step = if (resolved?.trackingTypeEnum() == TrackingType.HOLD_SECONDS) 5 else 1
                                    editItems[idx] = item.copy(targetValue = (item.targetValue + step).coerceAtMost(180))
                                    persistCurrentEdits()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniStepper(
                                label = s.warmupShort,
                                valueText = "${item.warmupSets}",
                                onMinus = {
                                    editItems[idx] = item.copy(warmupSets = (item.warmupSets - 1).coerceAtLeast(0))
                                    persistCurrentEdits()
                                },
                                onPlus = {
                                    editItems[idx] = item.copy(warmupSets = (item.warmupSets + 1).coerceAtMost(3))
                                    persistCurrentEdits()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            MiniStepper(
                                label = s.restLabel,
                                valueText = "${item.restSeconds}s",
                                onMinus = {
                                    editItems[idx] = item.copy(restSeconds = (item.restSeconds - 10).coerceAtLeast(15))
                                    persistCurrentEdits()
                                },
                                onPlus = {
                                    editItems[idx] = item.copy(restSeconds = (item.restSeconds + 10).coerceAtMost(120))
                                    persistCurrentEdits()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (idx < editItems.lastIndex || item.supersetGroupId != null) {
                            val isPairedWithNext = idx < editItems.lastIndex &&
                                item.supersetGroupId != null &&
                                item.supersetGroupId == editItems[idx + 1].supersetGroupId
                            OutlinedButton(
                                onClick = {
                                    if (item.supersetGroupId != null) {
                                        val grp = item.supersetGroupId
                                        for (i in editItems.indices) {
                                            if (editItems[i].supersetGroupId == grp) {
                                                editItems[i] = editItems[i].copy(supersetGroupId = null)
                                            }
                                        }
                                    } else if (idx < editItems.lastIndex) {
                                        val nextGroupId = "SS${idx + 1}"
                                        editItems[idx] = item.copy(supersetGroupId = nextGroupId)
                                        editItems[idx + 1] = editItems[idx + 1].copy(supersetGroupId = nextGroupId)
                                    }
                                    persistCurrentEdits()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = if (item.supersetGroupId != null) Icons.Rounded.LinkOff else Icons.Rounded.Link,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (item.supersetGroupId != null) "Unlink ${s.supersetLink} (${item.supersetGroupId})"
                                    else if (isPairedWithNext) "Linked"
                                    else "Pair ${s.supersetLink} with Next Exercise"
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showAddExerciseDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("planner_add_exercise_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(s.addExercise)
                    }

                    if (!currentRoutineWithItems.routine.isStarter) {
                        OutlinedButton(
                            onClick = {
                                val nextFallback = routines.firstOrNull { it.routine.id != currentRoutineWithItems.routine.id }?.routine?.id.orEmpty()
                                onDeleteRoutine(currentRoutineWithItems.routine.id)
                                selectedRoutineId = nextFallback
                                if (nextFallback.isNotEmpty()) onSelectActiveRoutine(nextFallback)
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = s.delete, tint = ext.alertCoral)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    // Add single exercise to current plan
    if (showAddExerciseDialog) {
        var catFilter by remember { mutableStateOf<ExerciseCategory?>(null) }
        val filteredEx = remember(exercises, catFilter) {
            if (catFilter == null) exercises
            else if (catFilter == ExerciseCategory.CUSTOM) exercises.filter { it.isCustom }
            else exercises.filter { !it.isCustom && it.categoryEnum() == catFilter }
        }
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = { Text(s.addExercise) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(selected = catFilter == null, onClick = { catFilter = null }, label = { Text("All") })
                        }
                        items(ExerciseCategory.entries) { c ->
                            FilterChip(selected = catFilter == c, onClick = { catFilter = c }, label = { Text(c.name) })
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.height(310.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredEx, key = { it.id }) { ex ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editItems.add(
                                            RoutineItemEntity(
                                                id = "ri_${UUID.randomUUID().toString().take(8)}",
                                                routineId = currentRoutineWithItems?.routine?.id.orEmpty(),
                                                exerciseId = ex.id,
                                                categoryFallback = ex.category,
                                                orderIndex = editItems.size,
                                                warmupSets = 0,
                                                workingSets = 3,
                                                targetValue = ex.masteryTarget,
                                                restSeconds = preferences.defaultRestSeconds,
                                                supersetGroupId = null
                                            )
                                        )
                                        persistCurrentEdits()
                                        showAddExerciseDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ex.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = if (ex.level > 0) "${ex.category} • L${ex.level}" else "Custom",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(formatMasteryTarget(ex), style = MonoMetricSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) { Text(s.cancel) }
            }
        )
    }

    // Rename & Edit Description Dialog
    if (showEditInfoDialog) {
        var nameInput by remember(editName) { mutableStateOf(editName) }
        var descInput by remember(editDesc) { mutableStateOf(editDesc) }
        AlertDialog(
            onDismissRequest = { showEditInfoDialog = false },
            title = { Text("Edit Plan Details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Plan Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        label = { Text("Description (Optional)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            editName = nameInput.trim()
                            editDesc = descInput.trim()
                            persistCurrentEdits()
                            showEditInfoDialog = false
                        }
                    },
                    enabled = nameInput.isNotBlank()
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showEditInfoDialog = false }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun MiniStepper(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onMinus,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(34.dp)
            ) { Text("−", style = MaterialTheme.typography.titleMedium) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(valueText, style = MonoMetricSmall, color = MaterialTheme.colorScheme.onSurface)
            }
            TextButton(
                onClick = onPlus,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(34.dp)
            ) { Text("+", style = MaterialTheme.typography.titleMedium) }
        }
    }
}
