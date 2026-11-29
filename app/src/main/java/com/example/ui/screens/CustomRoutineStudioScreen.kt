package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.AppPreferences
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.RoutineEntity
import com.example.data.RoutineItemEntity
import com.example.data.RoutineWithItems
import com.example.data.TrackingType
import com.example.domain.TrainingCalculators
import com.example.i18n.LocalStrings
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun CustomRoutineStudioScreen(
    existingRoutine: RoutineWithItems?,
    exercises: List<ExerciseEntity>,
    preferences: AppPreferences,
    nextSortOrder: Int,
    onSave: (RoutineEntity, List<RoutineItemEntity>, Boolean) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current
    val density = LocalDensity.current

    BackHandler { onCancel() }

    val exById = remember(exercises) { exercises.associateBy { it.id } }
    val activeByCat = remember(exercises) {
        exercises.filter { !it.isCustom && it.isActiveLevel }.associateBy { it.categoryEnum() }
    }

    var planName by remember(existingRoutine?.routine?.id) {
        mutableStateOf(existingRoutine?.routine?.name ?: "")
    }
    val autoAdapt = existingRoutine?.routine?.autoAdaptLevels ?: false
    val routineId = remember(existingRoutine?.routine?.id) {
        existingRoutine?.routine?.id ?: "routine_${UUID.randomUUID().toString().take(8)}"
    }

    val draftItems = remember(existingRoutine?.routine?.id) {
        mutableStateListOf<RoutineItemEntity>().apply {
            existingRoutine?.items?.sortedBy { it.orderIndex }?.let { addAll(it) }
        }
    }

    var trayCategory by remember { mutableStateOf<ExerciseCategory?>(null) }
    val trayExercises = remember(exercises, trayCategory) {
        if (trayCategory == null) exercises
        else if (trayCategory == ExerciseCategory.CUSTOM) exercises.filter { it.isCustom }
        else exercises.filter { !it.isCustom && it.categoryEnum() == trayCategory }
    }

    // Drag-to-Add state (from Exercise Palette Tray -> Routine Drop Zone)
    var draggingTrayExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var dragFingerRootOffset by remember { mutableStateOf(Offset.Zero) }
    var dropZoneBounds by remember { mutableStateOf<Rect?>(null) }
    var rootBounds by remember { mutableStateOf<Rect?>(null) }
    val isHoveringDropZone = draggingTrayExercise != null &&
        dropZoneBounds?.contains(dragFingerRootOffset) == true

    // Drag-to-Reorder state inside Routine List
    var reorderingIndex by remember { mutableIntStateOf(-1) }
    var reorderDragOffsetY by remember { mutableFloatStateOf(0f) }
    val approxRowHeightPx = with(density) { 104.dp.toPx() }

    val isDeload = preferences.moduleDeloads && preferences.deloadWeekActive
    val durationEst = TrainingCalculators.estimateRoutineDuration(
        items = draftItems,
        autoAdaptLevels = autoAdapt,
        isDeload = isDeload,
        exercisesById = exById,
        activeByCategory = activeByCat
    )
    val flowScore = TrainingCalculators.calculateBodyFlowScore(
        items = draftItems,
        autoAdaptLevels = autoAdapt,
        isDeload = isDeload,
        exercisesById = exById,
        activeByCategory = activeByCat
    )

    fun appendExerciseToDraft(ex: ExerciseEntity) {
        draftItems.add(
            RoutineItemEntity(
                id = "ri_${UUID.randomUUID().toString().take(8)}",
                routineId = routineId,
                exerciseId = ex.id,
                categoryFallback = ex.category,
                orderIndex = draftItems.size,
                warmupSets = if (draftItems.isEmpty()) 1 else 0,
                workingSets = 3,
                targetValue = ex.masteryTarget,
                restSeconds = preferences.defaultRestSeconds,
                supersetGroupId = null
            )
        )
    }

    fun commitPlan(startImmediately: Boolean) {
        val finalName = planName.trim().ifBlank { "Custom Flow Plan" }
        val routine = existingRoutine?.routine?.copy(
            name = finalName,
            description = "BodyFlow Score ${flowScore.totalScore} • ${flowScore.tierLabel}"
        ) ?: RoutineEntity(
            id = routineId,
            name = finalName,
            description = "BodyFlow Score ${flowScore.totalScore} • ${flowScore.tierLabel}",
            autoAdaptLevels = false,
            isStarter = false,
            sortOrder = nextSortOrder
        )
        onSave(routine, draftItems.mapIndexed { idx, it -> it.copy(orderIndex = idx) }, startImmediately)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { rootBounds = it.boundsInRoot() }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Studio Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("studio_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.cancel)
                }
                OutlinedTextField(
                    value = planName,
                    onValueChange = { planName = it },
                    placeholder = { Text("Custom Plan Name...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("studio_plan_name_input")
                )
                Button(
                    onClick = { commitPlan(startImmediately = false) },
                    enabled = draftItems.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("studio_save_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(s.save)
                }
            }

            // Live BodyFlow Score Telemetry Card
            BodyFlowScoreCard(
                score = flowScore,
                duration = durationEst,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Routine Drop Zone + Drag-to-Reorder Canvas
            val dropBorderColor by animateColorAsState(
                targetValue = when {
                    isHoveringDropZone -> ext.accentLime
                    draggingTrayExercise != null -> ext.holdCyan
                    else -> ext.hairlineBorder
                },
                label = "drop_zone_border"
            )
            val dropBgColor by animateColorAsState(
                targetValue = if (isHoveringDropZone) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                label = "drop_zone_bg"
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(dropBgColor)
                    .border(
                        width = if (isHoveringDropZone) 2.dp else 1.dp,
                        color = dropBorderColor,
                        shape = RoundedCornerShape(18.dp)
                    )
                    .onGloballyPositioned { dropZoneBounds = it.boundsInRoot() }
                    .testTag("studio_routine_drop_zone")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHoveringDropZone) "Release to drop into session!"
                        else "Session Queue (${draftItems.size}) • Drag handle to reorder",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isHoveringDropZone) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (draftItems.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { commitPlan(startImmediately = true) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier
                                .height(32.dp)
                                .testTag("studio_save_and_start_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("Start", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                if (draftItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = "Drag exercises up from the tray below",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Or tap + on any move to watch your BodyFlow Score build live.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(draftItems, key = { _, it -> it.id }) { idx, item ->
                            val ex = TrainingCalculators.resolveExercise(item, autoAdapt, exById, activeByCat)
                            val isDraggingThis = reorderingIndex == idx
                            val targetScale by animateFloatAsState(
                                targetValue = if (isDraggingThis) 1.03f else 1f,
                                animationSpec = spring(),
                                label = "drag_scale"
                            )

                            StudioRoutineSlotCard(
                                index = idx,
                                totalCount = draftItems.size,
                                item = item,
                                exercise = ex,
                                isDragging = isDraggingThis,
                                modifier = Modifier
                                    .zIndex(if (isDraggingThis) 10f else 0f)
                                    .graphicsLayer {
                                        translationY = if (isDraggingThis) reorderDragOffsetY else 0f
                                        scaleX = targetScale
                                        scaleY = targetScale
                                        shadowElevation = if (isDraggingThis) 14f else 0f
                                    },
                                onReorderDragStart = {
                                    reorderingIndex = idx
                                    reorderDragOffsetY = 0f
                                },
                                onReorderDragDelta = { deltaY ->
                                    if (reorderingIndex in draftItems.indices) {
                                        reorderDragOffsetY += deltaY
                                        if (reorderDragOffsetY > approxRowHeightPx * 0.55f && reorderingIndex < draftItems.lastIndex) {
                                            val moved = draftItems.removeAt(reorderingIndex)
                                            draftItems.add(reorderingIndex + 1, moved)
                                            reorderingIndex += 1
                                            reorderDragOffsetY -= approxRowHeightPx * 0.55f
                                        } else if (reorderDragOffsetY < -approxRowHeightPx * 0.55f && reorderingIndex > 0) {
                                            val moved = draftItems.removeAt(reorderingIndex)
                                            draftItems.add(reorderingIndex - 1, moved)
                                            reorderingIndex -= 1
                                            reorderDragOffsetY += approxRowHeightPx * 0.55f
                                        }
                                    }
                                },
                                onReorderDragEnd = {
                                    reorderingIndex = -1
                                    reorderDragOffsetY = 0f
                                },
                                onAdjustSets = { delta ->
                                    draftItems[idx] = item.copy(workingSets = (item.workingSets + delta).coerceIn(1, 8))
                                },
                                onAdjustTarget = { delta ->
                                    val step = if (ex?.trackingTypeEnum() == TrackingType.HOLD_SECONDS) 5 else 1
                                    draftItems[idx] = item.copy(targetValue = (item.targetValue + delta * step).coerceIn(3, 180))
                                },
                                onToggleSuperset = {
                                    if (item.supersetGroupId != null) {
                                        val grp = item.supersetGroupId
                                        for (i in draftItems.indices) {
                                            if (draftItems[i].supersetGroupId == grp) {
                                                draftItems[i] = draftItems[i].copy(supersetGroupId = null)
                                            }
                                        }
                                    } else if (idx < draftItems.lastIndex) {
                                        val grp = "SS${idx + 1}"
                                        draftItems[idx] = item.copy(supersetGroupId = grp)
                                        draftItems[idx + 1] = draftItems[idx + 1].copy(supersetGroupId = grp)
                                    }
                                },
                                onRemove = {
                                    draftItems.removeAt(idx)
                                }
                            )
                        }
                    }
                }
            }

            // Bottom Draggable Exercise Palette Tray
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.hairlineBorder),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(top = 10.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Exercise Tray — Drag Up or Tap +",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${trayExercises.size} moves",
                            style = MonoMetricSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = trayCategory == null,
                                onClick = { trayCategory = null },
                                label = { Text("All") }
                            )
                        }
                        items(ExerciseCategory.entries) { cat ->
                            FilterChip(
                                selected = trayCategory == cat,
                                onClick = { trayCategory = cat },
                                label = { Text(cat.name) }
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("studio_exercise_tray")
                    ) {
                        items(trayExercises, key = { it.id }) { ex ->
                            DraggableTrayExerciseCard(
                                exercise = ex,
                                onDragStart = { startRoot ->
                                    draggingTrayExercise = ex
                                    dragFingerRootOffset = startRoot
                                },
                                onDragMove = { delta ->
                                    dragFingerRootOffset += delta
                                },
                                onDragEnd = {
                                    if (dropZoneBounds?.contains(dragFingerRootOffset) == true) {
                                        appendExerciseToDraft(ex)
                                    }
                                    draggingTrayExercise = null
                                },
                                onQuickAdd = { appendExerciseToDraft(ex) }
                            )
                        }
                    }
                }
            }
        }

        // Floating Drag Ghost Card following user's finger smoothly across the screen
        draggingTrayExercise?.let { ghostEx ->
            val rootTopLeft = rootBounds?.topLeft ?: Offset.Zero
            val localX = (dragFingerRootOffset.x - rootTopLeft.x - with(density) { 86.dp.toPx() }).roundToInt()
            val localY = (dragFingerRootOffset.y - rootTopLeft.y - with(density) { 36.dp.toPx() }).roundToInt()

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(2.dp, ext.accentLime),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .offset { IntOffset(localX, localY) }
                    .width(176.dp)
                    .zIndex(50f)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = null,
                        tint = ext.accentLime
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ghostEx.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (ghostEx.level > 0) "${ghostEx.category} • L${ghostEx.level}" else "Custom",
                            style = MonoMetricSmall,
                            color = ext.accentLime
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BodyFlowScoreCard(
    score: TrainingCalculators.BodyFlowScore,
    duration: com.example.data.DurationEstimate,
    modifier: Modifier = Modifier
) {
    val ext = LocalBodyFlowColors.current
    val animatedSweep by animateFloatAsState(
        targetValue = (score.totalScore / 100f) * 260f,
        animationSpec = spring(dampingRatio = 0.78f),
        label = "bodyflow_sweep"
    )
    val gaugeColor = when {
        score.totalScore >= 80 -> ext.accentLime
        score.totalScore >= 55 -> ext.holdCyan
        else -> ext.alertCoral
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.hairlineBorder),
        modifier = modifier.testTag("bodyflow_score_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Radial BodyFlow Score Arc Gauge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(84.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 8.dp.toPx()
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val topLeft = Offset(stroke / 2f, stroke / 2f)
                        drawArc(
                            color = trackColor,
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = gaugeColor,
                            startAngle = 140f,
                            sweepAngle = animatedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${score.totalScore}",
                            style = MonoMetricMedium,
                            color = gaugeColor,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "FLOW",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Sub-metrics: Tier, Intensity, Balance, Duration
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = score.tierLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = if (duration.isOverTwentyMinutes) ext.alertCoral else ext.holdCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = TrainingCalculators.formatDurationMMSS(duration.totalSeconds),
                                style = MonoMetricSmall,
                                color = if (duration.isOverTwentyMinutes) ext.alertCoral else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    ScoreMiniBar(label = "Intensity", value = score.intensityScore, color = ext.accentLime)
                    ScoreMiniBar(label = "Muscle Balance", value = score.balanceScore, color = ext.holdCyan)
                }
            }

            // 5-Pillar Muscle Group Balance Indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExerciseCategory.coreCategories.forEach { cat ->
                    val fill = score.categoryCoverage[cat] ?: 0f
                    val shortName = when (cat) {
                        ExerciseCategory.PUSH -> "PUSH"
                        ExerciseCategory.LEGS -> "LEGS"
                        ExerciseCategory.BACK -> "BACK"
                        ExerciseCategory.SHOULDERS -> "SHLDR"
                        ExerciseCategory.CORE -> "CORE"
                        ExerciseCategory.CUSTOM -> "CUST"
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { fill },
                            color = if (fill > 0f) ext.accentLime else trackColor,
                            trackColor = trackColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Text(
                            text = shortName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (fill > 0f) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Text(
                text = score.balanceTip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScoreMiniBar(label: String, value: Int, color: androidx.compose.ui.graphics.Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$value/100", style = MonoMetricSmall, color = color)
        }
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun StudioRoutineSlotCard(
    index: Int,
    totalCount: Int,
    item: RoutineItemEntity,
    exercise: ExerciseEntity?,
    isDragging: Boolean,
    modifier: Modifier = Modifier,
    onReorderDragStart: () -> Unit,
    onReorderDragDelta: (Float) -> Unit,
    onReorderDragEnd: () -> Unit,
    onAdjustSets: (Int) -> Unit,
    onAdjustTarget: (Int) -> Unit,
    onToggleSuperset: () -> Unit,
    onRemove: () -> Unit
) {
    val ext = LocalBodyFlowColors.current
    val unit = when (exercise?.trackingTypeEnum()) {
        TrackingType.HOLD_SECONDS -> "s"
        TrackingType.UNILATERAL_REPS -> "/side"
        else -> "r"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDragging) MaterialTheme.colorScheme.surfaceContainerHighest
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isDragging) 1.5.dp else 1.dp,
            color = when {
                isDragging -> ext.accentLime
                item.supersetGroupId != null -> ext.holdCyan.copy(alpha = 0.7f)
                else -> ext.hairlineBorder
            }
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Dedicated Drag-to-Reorder Handle (48dp touch target)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .pointerInput(item.id) {
                        detectDragGestures(
                            onDragStart = { onReorderDragStart() },
                            onDragEnd = { onReorderDragEnd() },
                            onDragCancel = { onReorderDragEnd() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                onReorderDragDelta(dragAmount.y)
                            }
                        )
                    }
                    .testTag("studio_drag_handle_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = "Drag to reorder",
                    tint = if (isDragging) ext.accentLime else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${index + 1}.",
                        style = MonoMetricSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = exercise?.name ?: item.exerciseId,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (exercise != null && exercise.level > 0) {
                        Text("L${exercise.level}", style = MonoMetricSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (item.supersetGroupId != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = item.supersetGroupId,
                                style = MonoMetricSmall,
                                color = ext.holdCyan,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                // Inline compact Sets / Target / Superset controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InlineAdjustPill(
                        text = "${item.workingSets} sets",
                        onMinus = { onAdjustSets(-1) },
                        onPlus = { onAdjustSets(1) }
                    )
                    InlineAdjustPill(
                        text = "${item.targetValue}$unit",
                        onMinus = { onAdjustTarget(-1) },
                        onPlus = { onAdjustTarget(1) }
                    )
                    if (index < totalCount - 1 || item.supersetGroupId != null) {
                        IconButton(
                            onClick = onToggleSuperset,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (item.supersetGroupId != null) Icons.Rounded.LinkOff else Icons.Rounded.Link,
                                contentDescription = "Toggle superset",
                                tint = if (item.supersetGroupId != null) ext.holdCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = "Remove exercise",
                    tint = ext.alertCoral,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun InlineAdjustPill(
    text: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onMinus() }
            ) { Text("−", style = MaterialTheme.typography.titleSmall) }
            Text(
                text = text,
                style = MonoMetricSmall,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onPlus() }
            ) { Text("+", style = MaterialTheme.typography.titleSmall) }
        }
    }
}

@Composable
private fun DraggableTrayExerciseCard(
    exercise: ExerciseEntity,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onQuickAdd: () -> Unit
) {
    val ext = LocalBodyFlowColors.current
    var cardTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, ext.hairlineBorder),
        modifier = Modifier
            .width(168.dp)
            .onGloballyPositioned { coords ->
                cardTopLeftInRoot = coords.boundsInRoot().topLeft
            }
            .pointerInput(exercise.id) {
                detectDragGestures(
                    onDragStart = { localOffset ->
                        onDragStart(cardTopLeftInRoot + localOffset)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragMove(dragAmount)
                    }
                )
            }
            .testTag("tray_exercise_${exercise.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExerciseDemoCanvas(
                    animationKey = exercise.animationKey,
                    compact = true,
                    modifier = Modifier.size(44.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (exercise.level > 0) "L${exercise.level} • ${exercise.category}" else "CUSTOM",
                        style = MonoMetricSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                    Text(
                        text = formatMasteryTarget(exercise),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onQuickAdd() }
                        .testTag("tray_quick_add_${exercise.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add ${exercise.name}",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
