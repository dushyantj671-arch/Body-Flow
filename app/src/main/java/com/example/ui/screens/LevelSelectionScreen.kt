package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.TrackingType
import com.example.i18n.LocalStrings
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall

/**
 * Dedicated Settings sub-screen allowing users to independently adjust the starting
 * calisthenics progression level (L1–L6) for each of the 5 zero-equipment categories.
 */
@Composable
fun LevelSelectionScreen(
    exercises: List<ExerciseEntity>,
    onSetCategoryLevel: (ExerciseCategory, Int) -> Unit,
    onApplyLevelPreset: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current

    BackHandler(onBack = onBack)

    val byCategory = remember(exercises) {
        ExerciseCategory.coreCategories.associateWith { cat ->
            exercises
                .filter { !it.isCustom && it.categoryEnum() == cat }
                .sortedBy { it.level }
        }
    }

    val activeByCategory = remember(exercises) {
        ExerciseCategory.coreCategories.associateWith { cat ->
            exercises.firstOrNull { !it.isCustom && it.categoryEnum() == cat && it.isActiveLevel }
                ?: exercises.firstOrNull { !it.isCustom && it.categoryEnum() == cat && it.level == 1 }
        }
    }

    val averageLevel = remember(activeByCategory) {
        val levels = ExerciseCategory.coreCategories.map { activeByCategory[it]?.level ?: 1 }
        levels.average()
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sticky Top Header with Back Button
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.hairlineBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("level_selection_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Settings"
                        )
                    }
                    Column {
                        Text(
                            text = "Level Selection",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Starting level (L1–L6) per category",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "AVG L%.1f".format(averageLevel),
                        style = MonoMetricSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Quick Global Presets Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text("Quick Presets", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Set all 5 pillars at once, or fine-tune each category independently below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                1 to "Beginner L1",
                                3 to "Interm. L3",
                                5 to "Advanced L5"
                            ).forEach { (presetLvl, label) ->
                                val allMatch = ExerciseCategory.coreCategories.all {
                                    activeByCategory[it]?.level == presetLvl
                                }
                                FilterChip(
                                    selected = allMatch,
                                    onClick = { onApplyLevelPreset(presetLvl) },
                                    label = {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("level_selection_preset_l$presetLvl")
                                )
                            }
                        }
                    }
                }
            }

            // 5 Independent Category Level Selector Cards
            items(ExerciseCategory.coreCategories, key = { it.name }) { category ->
                val catExercises = byCategory[category].orEmpty()
                val activeEx = activeByCategory[category]
                val currentLevel = activeEx?.level ?: 1

                val categoryLabel = when (category) {
                    ExerciseCategory.PUSH -> s.catPush
                    ExerciseCategory.LEGS -> s.catLegs
                    ExerciseCategory.BACK -> s.catBack
                    ExerciseCategory.SHOULDERS -> s.catShoulders
                    ExerciseCategory.CORE -> s.catCore
                    ExerciseCategory.CUSTOM -> s.catCustom
                }

                CategoryLevelCard(
                    category = category,
                    categoryLabel = categoryLabel,
                    icon = categoryIcon(category),
                    currentLevel = currentLevel,
                    activeExercise = activeEx,
                    categoryExercises = catExercises,
                    onSelectLevel = { lvl -> onSetCategoryLevel(category, lvl) }
                )
            }

            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun CategoryLevelCard(
    category: ExerciseCategory,
    categoryLabel: String,
    icon: ImageVector,
    currentLevel: Int,
    activeExercise: ExerciseEntity?,
    categoryExercises: List<ExerciseEntity>,
    onSelectLevel: (Int) -> Unit
) {
    val ext = LocalBodyFlowColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = (currentLevel / 6f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 240),
        label = "level_progress_${category.name}"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.hairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("level_card_${category.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Category Title + Active Level Badge + Stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = categoryLabel,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = categoryLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "L$currentLevel",
                                    style = MonoMetricSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            if (activeExercise?.isMastered == true) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Mastered",
                                    tint = ext.masteryGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = activeExercise?.name ?: "Level $currentLevel",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Quick -1 / +1 buttons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onSelectLevel((currentLevel - 1).coerceAtLeast(1)) },
                        enabled = currentLevel > 1,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("level_minus_${category.name.lowercase()}")
                    ) {
                        Text("−", style = MaterialTheme.typography.titleMedium)
                    }
                    OutlinedButton(
                        onClick = { onSelectLevel((currentLevel + 1).coerceAtMost(6)) },
                        enabled = currentLevel < 6,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("level_plus_${category.name.lowercase()}")
                    ) {
                        Text("+", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            // Preview Strip: Animated Vector Demo + Target & Form Cue
            if (activeExercise != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, ext.hairlineBorder),
                            modifier = Modifier.size(64.dp)
                        ) {
                            ExerciseDemoCanvas(
                                animationKey = activeExercise.animationKey,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val targetLabel = when (activeExercise.trackingTypeEnum()) {
                                TrackingType.HOLD_SECONDS -> "${activeExercise.masterySets} × ${activeExercise.masteryTarget}s hold"
                                TrackingType.UNILATERAL_REPS -> "${activeExercise.masterySets} × ${activeExercise.masteryTarget}/side"
                                TrackingType.REPS -> "${activeExercise.masterySets} × ${activeExercise.masteryTarget} reps"
                            }
                            Text(
                                text = "Mastery Target: $targetLabel",
                                style = MonoMetricSmall,
                                color = ext.holdCyan
                            )
                            Text(
                                text = activeExercise.formCue,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 6-Level Direct Selector Buttons (L1..L6)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..6).forEach { lvl ->
                    val isSelected = lvl == currentLevel
                    val exForLvl = categoryExercises.firstOrNull { it.level == lvl }
                    val isMastered = exForLvl?.isMastered == true
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            isMastered -> ext.masteryGold.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.primary
                                isMastered -> ext.masteryGold.copy(alpha = 0.6f)
                                else -> ext.hairlineBorder
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectLevel(lvl) }
                            .testTag("level_select_${category.name.lowercase()}_l$lvl")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "L$lvl",
                                style = MonoMetricMedium,
                                color = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    isMastered -> ext.masteryGold
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            // Progression Level Bar
            LinearProgressIndicator(
                progress = { animatedProgress },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}

private fun categoryIcon(category: ExerciseCategory): ImageVector = when (category) {
    ExerciseCategory.PUSH -> Icons.Rounded.FitnessCenter
    ExerciseCategory.LEGS -> Icons.Rounded.DirectionsRun
    ExerciseCategory.BACK -> Icons.Rounded.SelfImprovement
    ExerciseCategory.SHOULDERS -> Icons.Rounded.AccessibilityNew
    ExerciseCategory.CORE -> Icons.Rounded.Shield
    ExerciseCategory.CUSTOM -> Icons.Rounded.Tune
}
