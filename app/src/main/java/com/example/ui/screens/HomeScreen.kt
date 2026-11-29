package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActiveWorkoutState
import com.example.data.AppPreferences
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.RoutineWithItems
import com.example.data.WorkoutSessionWithSets
import com.example.domain.TrainingCalculators
import com.example.i18n.LocalStrings
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall

@Composable
fun HomeScreen(
    exercises: List<ExerciseEntity>,
    routines: List<RoutineWithItems>,
    sessions: List<WorkoutSessionWithSets>,
    preferences: AppPreferences,
    activeWorkout: ActiveWorkoutState,
    onStartWorkout: (RoutineWithItems) -> Unit,
    onResumeWorkout: () -> Unit,
    onSelectRoutine: (String) -> Unit,
    onOpenProgressions: (ExerciseCategory) -> Unit,
    onOpenPlanner: () -> Unit,
    onCreateCustomPlan: () -> Unit,
    onOpenProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current

    val exById = remember(exercises) { exercises.associateBy { it.id } }
    val activeByCat = remember(exercises) {
        exercises.filter { !it.isCustom && it.isActiveLevel }.associateBy { it.categoryEnum() }
    }
    val selectedRoutine = remember(routines, preferences.activeRoutineId) {
        routines.firstOrNull { it.routine.id == preferences.activeRoutineId } ?: routines.firstOrNull()
    }
    val isDeload = preferences.moduleDeloads && preferences.deloadWeekActive
    val durationEst = remember(selectedRoutine, exercises, isDeload) {
        selectedRoutine?.let {
            TrainingCalculators.estimateRoutineDuration(
                it.items, it.routine.autoAdaptLevels, isDeload, exById, activeByCat
            )
        }
    }
    val streak = remember(sessions) { TrainingCalculators.computeDailyStreak(sessions.map { it.session }) }
    val masteredCount = remember(exercises) { exercises.count { !it.isCustom && it.isMastered } }
    val muscleStats = remember(sessions, exercises) {
        TrainingCalculators.computeMuscleStats(
            sessions.map { it.session },
            sessions.flatMap { it.sets },
            exById
        )
    }
    val avgRecovery = remember(muscleStats) {
        muscleStats.values.map { it.recoveryPercent }.average().toInt().coerceIn(0, 100)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(22.dp))
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xF00B0D10),
                                        Color(0xCC0B0D10),
                                        Color(0x660B0D10)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = ext.accentLime.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = s.heroTagline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.accentLime,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "BodyFlow",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color(0xFFF4F7FA)
                        )

                        if (selectedRoutine != null && durationEst != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = selectedRoutine.routine.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFDCE4EE),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    color = if (durationEst.isOverTwentyMinutes) ext.alertCoral.copy(alpha = 0.2f)
                                    else Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (durationEst.isOverTwentyMinutes) Icons.Rounded.Warning else Icons.Rounded.Timer,
                                            contentDescription = null,
                                            tint = if (durationEst.isOverTwentyMinutes) ext.alertCoral else ext.accentLime,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = TrainingCalculators.formatDurationMMSS(durationEst.totalSeconds),
                                            style = MonoMetricSmall,
                                            color = if (durationEst.isOverTwentyMinutes) ext.alertCoral else Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (activeWorkout.isActive) onResumeWorkout()
                                else selectedRoutine?.let(onStartWorkout)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.accentLime,
                                contentColor = Color(0xFF0B0D10)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("home_start_session_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (activeWorkout.isActive) s.resumeSession else s.startTodaySession,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Deload Active Banner (when enabled)
        if (isDeload) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ext.holdCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SelfImprovement,
                            contentDescription = null,
                            tint = ext.holdCyan
                        )
                        Text(
                            text = s.deloadBanner,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // 3 Telemetry Metric Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = s.dailyStreak,
                    value = "$streak",
                    icon = Icons.Rounded.LocalFireDepartment,
                    tint = ext.alertCoral,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = s.sessionsDone,
                    value = "${sessions.size}",
                    icon = Icons.Rounded.Bolt,
                    tint = ext.accentLime,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = s.masteredLevels,
                    value = "$masteredCount/30",
                    icon = Icons.Rounded.CheckCircle,
                    tint = ext.holdCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Quick Routine Picker Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.activeRoutine,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = s.routinePlanner,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenPlanner() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("home_open_planner")
                )
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(routines, key = { it.routine.id }) { rw ->
                    val isSelected = rw.routine.id == selectedRoutine?.routine?.id
                    val est = TrainingCalculators.estimateRoutineDuration(
                        rw.items, rw.routine.autoAdaptLevels, isDeload, exById, activeByCat
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else ext.hairlineBorder
                        ),
                        modifier = Modifier
                            .width(210.dp)
                            .clickable { onSelectRoutine(rw.routine.id) }
                            .testTag("routine_chip_${rw.routine.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = rw.routine.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (!rw.routine.isStarter) {
                                    Surface(
                                        color = ext.holdCyan.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "CUSTOM",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.holdCyan,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${rw.items.size} exercises",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = TrainingCalculators.formatDurationMMSS(est.totalSeconds),
                                    style = MonoMetricSmall,
                                    color = if (est.isOverTwentyMinutes) ext.alertCoral else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                item(key = "home_create_custom_plan") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .width(175.dp)
                            .clickable { onCreateCustomPlan() }
                            .testTag("home_create_custom_plan_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "+ Custom Plan",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Build your 20-min split",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5-Category Progression Ladder Overview
        item {
            Text(
                text = s.categoryMastery,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(ExerciseCategory.coreCategories, key = { it.name }) { cat ->
            val catExercises = exercises.filter { !it.isCustom && it.categoryEnum() == cat }.sortedBy { it.level }
            val activeEx = catExercises.firstOrNull { it.isActiveLevel } ?: catExercises.firstOrNull()
            val masteredInCat = catExercises.count { it.isMastered }
            val catLabel = when (cat) {
                ExerciseCategory.PUSH -> s.catPush
                ExerciseCategory.LEGS -> s.catLegs
                ExerciseCategory.BACK -> s.catBack
                ExerciseCategory.SHOULDERS -> s.catShoulders
                ExerciseCategory.CORE -> s.catCore
                ExerciseCategory.CUSTOM -> s.catCustom
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.hairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenProgressions(cat) }
                    .testTag("home_category_${cat.name.lowercase()}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = catLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = activeEx?.name ?: "-",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${s.levelPrefix}${activeEx?.level ?: 1} / 6",
                                style = MonoMetricSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { ((activeEx?.level ?: 1) / 6f).coerceIn(0f, 1f) },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )

                    Text(
                        text = "$masteredInCat/6 ${s.masteredLevels.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Muscle Readiness Quick Card (if Muscle Map module enabled)
        if (preferences.moduleMuscleMap) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.hairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenProgress() }
                        .testTag("home_muscle_readiness_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = s.muscleMapTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${s.modeRecovery}: $avgRecovery%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = ext.recoveryGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "$avgRecovery%",
                                style = MonoMetricMedium,
                                color = ext.recoveryGreen,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val ext = LocalBodyFlowColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.hairlineBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = value,
                style = MonoMetricMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
