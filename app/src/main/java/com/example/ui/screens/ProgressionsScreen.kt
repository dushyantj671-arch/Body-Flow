package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.MuscleGroup
import com.example.data.TrackingType
import com.example.i18n.LocalStrings
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.components.muscleDisplayName
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricSmall
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProgressionsScreen(
    exercises: List<ExerciseEntity>,
    personalRecords: Map<String, Int>,
    initialCategory: ExerciseCategory,
    onSetActiveLevel: (ExerciseEntity) -> Unit,
    onToggleMastered: (ExerciseEntity) -> Unit,
    onAddCustomExercise: (String, ExerciseCategory, TrackingType, Int, Int, List<MuscleGroup>, String, Uri?) -> Unit,
    onDeleteCustomExercise: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current

    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var inspectedExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showCustomDialog by remember { mutableStateOf(false) }

    val filtered = remember(exercises, selectedCategory) {
        if (selectedCategory == ExerciseCategory.CUSTOM) {
            exercises.filter { it.isCustom }
        } else {
            exercises.filter { !it.isCustom && it.categoryEnum() == selectedCategory }.sortedBy { it.level }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = s.navProgressions,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "L1 → L6 • Zero Equipment",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Category Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(ExerciseCategory.entries, key = { it.name }) { cat ->
                    val label = when (cat) {
                        ExerciseCategory.PUSH -> s.catPush
                        ExerciseCategory.LEGS -> s.catLegs
                        ExerciseCategory.BACK -> s.catBack
                        ExerciseCategory.SHOULDERS -> s.catShoulders
                        ExerciseCategory.CORE -> s.catCore
                        ExerciseCategory.CUSTOM -> s.catCustom
                    }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(label) },
                        modifier = Modifier.testTag("prog_cat_${cat.name.lowercase()}")
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "No custom exercises yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { showCustomDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(s.addCustomExercise)
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        val pr = personalRecords[ex.id]
                        ProgressionNodeCard(
                            exercise = ex,
                            pr = pr,
                            onClick = { inspectedExercise = ex }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCustomDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_custom_exercise_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = s.addCustomExercise)
        }
    }

    // Exercise Detail Bottom Sheet
    inspectedExercise?.let { currentRaw ->
        val ex = exercises.firstOrNull { it.id == currentRaw.id } ?: currentRaw
        ModalBottomSheet(
            onDismissRequest = { inspectedExercise = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (ex.isCustom) s.catCustom.uppercase() else "${s.levelPrefix}${ex.level} • ${ex.category}",
                            style = MonoMetricSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = ex.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (ex.isCustom) {
                        IconButton(
                            onClick = {
                                onDeleteCustomExercise(ex.id)
                                inspectedExercise = null
                            }
                        ) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = s.delete,
                                tint = ext.alertCoral
                            )
                        }
                    }
                }

                // Large Animated Demo OR Custom Photo
                if (ex.customImagePath != null && File(ex.customImagePath).exists()) {
                    AsyncImage(
                        model = File(ex.customImagePath),
                        contentDescription = ex.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    ExerciseDemoCanvas(
                        animationKey = ex.animationKey,
                        compact = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                }

                // Mastery Target + PR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = s.masteryTarget,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatMasteryTarget(ex),
                                style = MonoMetricSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Best PR",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val prVal = personalRecords[ex.id]
                            Text(
                                text = if (prVal != null) formatUnitValue(prVal, ex.trackingTypeEnum()) else "—",
                                style = MonoMetricSmall,
                                color = ext.masteryGold
                            )
                        }
                    }
                }

                // Form Cue
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = s.formCueTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = ex.formCue,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Target Muscles
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = s.targetMuscles,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ex.primaryMuscles().forEach { m ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = muscleDisplayName(m),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        ex.secondaryMuscles().forEach { m ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = muscleDisplayName(m),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Action Buttons
                if (!ex.isCustom) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onSetActiveLevel(ex) },
                            enabled = !ex.isActiveLevel,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sheet_set_active_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (ex.isActiveLevel) s.activeBadge else s.setActiveLevel)
                        }
                        OutlinedButton(
                            onClick = { onToggleMastered(ex) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sheet_toggle_mastered_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(if (ex.isMastered) s.unmarkMastered else s.markMastered)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showCustomDialog) {
        AddCustomExerciseDialog(
            onDismiss = { showCustomDialog = false },
            onSave = { name, cat, type, sets, target, muscles, cue, uri ->
                onAddCustomExercise(name, cat, type, sets, target, muscles, cue, uri)
                showCustomDialog = false
            }
        )
    }
}

@Composable
private fun ProgressionNodeCard(
    exercise: ExerciseEntity,
    pr: Int?,
    onClick: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current

    val borderColor = when {
        exercise.isActiveLevel -> MaterialTheme.colorScheme.primary
        exercise.isMastered -> ext.masteryGold.copy(alpha = 0.6f)
        else -> ext.hairlineBorder
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (exercise.isActiveLevel) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("progression_card_${exercise.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (exercise.customImagePath != null && File(exercise.customImagePath).exists()) {
                AsyncImage(
                    model = File(exercise.customImagePath),
                    contentDescription = exercise.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                ExerciseDemoCanvas(
                    animationKey = exercise.animationKey,
                    compact = true,
                    modifier = Modifier.size(86.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!exercise.isCustom) {
                        Surface(
                            color = if (exercise.isActiveLevel) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${s.levelPrefix}${exercise.level}",
                                style = MonoMetricSmall,
                                color = if (exercise.isActiveLevel) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    when {
                        exercise.isMastered -> {
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = s.masteredBadge,
                                tint = ext.masteryGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = s.masteredBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.masteryGold
                            )
                        }
                        exercise.isActiveLevel -> {
                            Text(
                                text = s.activeBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        !exercise.isUnlocked -> {
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = s.lockedBadge,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = s.lockedBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "${s.masteryTarget}: ${formatMasteryTarget(exercise)}",
                    style = MonoMetricSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val typeChip = when (exercise.trackingTypeEnum()) {
                        TrackingType.REPS -> s.repsType
                        TrackingType.UNILATERAL_REPS -> s.unilateralType
                        TrackingType.HOLD_SECONDS -> s.holdType
                    }
                    Text(
                        text = typeChip,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (exercise.trackingTypeEnum() == TrackingType.HOLD_SECONDS) ext.holdCyan
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pr != null) {
                        Text(
                            text = "• PR ${formatUnitValue(pr, exercise.trackingTypeEnum())}",
                            style = MonoMetricSmall,
                            color = ext.masteryGold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCustomExerciseDialog(
    onDismiss: () -> Unit,
    onSave: (String, ExerciseCategory, TrackingType, Int, Int, List<MuscleGroup>, String, Uri?) -> Unit
) {
    val s = LocalStrings.current
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ExerciseCategory.PUSH) }
    var trackingType by remember { mutableStateOf(TrackingType.REPS) }
    var targetSets by remember { mutableStateOf("3") }
    var targetVal by remember { mutableStateOf("12") }
    var cue by remember { mutableStateOf("") }
    val selectedMuscles = remember { mutableStateListOf(MuscleGroup.CHEST) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) pickedUri = uri }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.addCustomExercise) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.customExerciseName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        TrackingType.REPS to s.repsType,
                        TrackingType.UNILATERAL_REPS to s.unilateralType,
                        TrackingType.HOLD_SECONDS to s.holdType
                    ).forEach { (type, label) ->
                        FilterChip(
                            selected = trackingType == type,
                            onClick = { trackingType = type },
                            label = { Text(label) }
                        )
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExerciseCategory.coreCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.name) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetSets,
                        onValueChange = { targetSets = it.filter(Char::isDigit).take(2) },
                        label = { Text(s.setsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetVal,
                        onValueChange = { targetVal = it.filter(Char::isDigit).take(3) },
                        label = { Text(if (trackingType == TrackingType.HOLD_SECONDS) "Sec" else "Reps") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(text = s.targetMuscles, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        MuscleGroup.CHEST, MuscleGroup.FRONT_DELTS, MuscleGroup.TRICEPS,
                        MuscleGroup.UPPER_BACK, MuscleGroup.GLUTES, MuscleGroup.QUADS,
                        MuscleGroup.HAMSTRINGS, MuscleGroup.ABS, MuscleGroup.OBLIQUES
                    ).forEach { m ->
                        val chosen = selectedMuscles.contains(m)
                        FilterChip(
                            selected = chosen,
                            onClick = {
                                if (chosen) selectedMuscles.remove(m) else selectedMuscles.add(m)
                            },
                            label = { Text(muscleDisplayName(m)) }
                        )
                    }
                }

                OutlinedTextField(
                    value = cue,
                    onValueChange = { cue = it },
                    label = { Text(s.formCueTitle) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (pickedUri != null) "Photo Attached ✓" else s.pickPhotoOptional)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name,
                            category,
                            trackingType,
                            targetSets.toIntOrNull() ?: 3,
                            targetVal.toIntOrNull() ?: 12,
                            selectedMuscles.toList(),
                            cue,
                            pickedUri
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

fun formatMasteryTarget(ex: ExerciseEntity): String =
    "${ex.masterySets} × ${formatUnitValue(ex.masteryTarget, ex.trackingTypeEnum())}"

fun formatUnitValue(value: Int, type: TrackingType): String = when (type) {
    TrackingType.HOLD_SECONDS -> "${value}s"
    TrackingType.UNILATERAL_REPS -> "${value}/side"
    TrackingType.REPS -> "$value reps"
}
