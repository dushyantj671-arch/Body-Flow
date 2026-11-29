package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.AppPreferences
import com.example.data.BodyWeightEntity
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.MuscleGroup
import com.example.data.MuscleMapMode
import com.example.data.ProgressPhotoEntity
import com.example.data.TrackingType
import com.example.data.WorkoutSessionEntity
import com.example.data.WorkoutSessionWithSets
import com.example.data.WorkoutSetEntity
import com.example.domain.TrainingCalculators
import com.example.i18n.LocalStrings
import com.example.ui.components.ActivityHeatmapGrid
import com.example.ui.components.BeforeAfterPhotoSlider
import com.example.ui.components.BodyWeightTrendChart
import com.example.ui.components.MuscleMapCanvas
import com.example.ui.components.muscleDisplayName
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    exercises: List<ExerciseEntity>,
    sessions: List<WorkoutSessionWithSets>,
    bodyWeights: List<BodyWeightEntity>,
    photos: List<ProgressPhotoEntity>,
    preferences: AppPreferences,
    onAddBodyWeight: (Double, String) -> Unit,
    onDeleteBodyWeight: (String) -> Unit,
    onSetGoalWeightKg: (Double?) -> Unit,
    onAddProgressPhoto: (Uri, String, String) -> Unit,
    onDeleteProgressPhoto: (ProgressPhotoEntity) -> Unit,
    onUpdateSession: (WorkoutSessionEntity) -> Unit,
    onUpdateSet: (WorkoutSetEntity) -> Unit,
    onDeleteSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current
    val exById = remember(exercises) { exercises.associateBy { it.id } }
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.getDefault()) }

    var mapMode by remember { mutableStateOf(MuscleMapMode.VOLUME) }
    var isBackView by remember { mutableStateOf(false) }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(MuscleGroup.CHEST) }

    var showLogWeightDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<WorkoutSessionWithSets?>(null) }

    var beforePhotoId by remember(photos) { mutableStateOf(photos.lastOrNull()?.id) }
    var afterPhotoId by remember(photos) { mutableStateOf(photos.firstOrNull()?.id) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddProgressPhoto(uri, "Check-in", "")
        }
    }

    val muscleStats = remember(sessions, exercises) {
        TrainingCalculators.computeMuscleStats(
            sessions.map { it.session },
            sessions.flatMap { it.sets },
            exById
        )
    }
    val overallRecoveryPct = remember(muscleStats) {
        TrainingCalculators.computeOverallRecoveryPercent(muscleStats)
    }
    val streak = remember(sessions) { TrainingCalculators.computeDailyStreak(sessions.map { it.session }) }
    val heatmap = remember(sessions) { TrainingCalculators.computeActivityHeatmap(sessions.map { it.session }, 84) }
    val weeklyRateKg = remember(bodyWeights) { TrainingCalculators.computeWeeklyWeightRateKg(bodyWeights) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = s.navProgress,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 1. INTERACTIVE SVG/CANVAS MUSCLE MAP (Toggleable Module)
        if (preferences.moduleMuscleMap) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.hairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(s.muscleMapTitle, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "Body Recovery: $overallRecoveryPct%",
                                    style = MonoMetricSmall,
                                    color = when {
                                        overallRecoveryPct >= 85 -> ext.recoveryGreen
                                        overallRecoveryPct >= 55 -> ext.recoveryAmber
                                        else -> ext.alertCoral
                                    }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = !isBackView,
                                    onClick = { isBackView = false },
                                    label = { Text(s.frontView) },
                                    modifier = Modifier.testTag("muscle_front_chip")
                                )
                                FilterChip(
                                    selected = isBackView,
                                    onClick = { isBackView = true },
                                    label = { Text(s.backView) },
                                    modifier = Modifier.testTag("muscle_back_chip")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                MuscleMapMode.VOLUME to s.modeVolume,
                                MuscleMapMode.RECOVERY to s.modeRecovery,
                                MuscleMapMode.UNTRAINED to s.modeUntrained
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = mapMode == mode,
                                    onClick = { mapMode = mode },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag("muscle_mode_${mode.name.lowercase()}")
                                )
                            }
                        }

                        MuscleMapCanvas(
                            isBackView = isBackView,
                            mode = mapMode,
                            stats = muscleStats,
                            selectedMuscle = selectedMuscle,
                            onSelectMuscle = { selectedMuscle = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                        )

                        // Dynamic state legend for active mode
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val legendStops = when (mapMode) {
                                MuscleMapMode.VOLUME -> listOf(
                                    ext.muscleBase to "0 sets",
                                    ext.accentLime.copy(alpha = 0.42f) to "1–3 sets",
                                    ext.accentLime.copy(alpha = 0.72f) to "4–8 sets",
                                    ext.accentLime to "9+ sets"
                                )
                                MuscleMapMode.RECOVERY -> listOf(
                                    ext.alertCoral to "Fatigued",
                                    ext.recoveryAmber to "Recovering",
                                    ext.recoveryGreen to "Ready 85%+"
                                )
                                MuscleMapMode.UNTRAINED -> listOf(
                                    ext.muscleBase to "Active <14d",
                                    ext.alertCoral to "Untrained 14d+"
                                )
                            }
                            legendStops.forEach { (swatchColor, label) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Selected Muscle Telemetry Strip
                        selectedMuscle?.let { m ->
                            val st = muscleStats[m]
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(muscleDisplayName(m), style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = if (st?.isUntrained14Days == true) "Untrained for 14+ days"
                                            else "Last trained: ${st?.hoursSinceTrained ?: 0}h ago",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("7d Sets", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("%.1f".format(st?.setsLast7Days ?: 0f), style = MonoMetricSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Recovery", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("${st?.recoveryPercent ?: 100}%", style = MonoMetricSmall, color = ext.recoveryGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. STREAK, HEATMAP & CATEGORY MASTERY
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.hairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.activityHeatmap, style = MaterialTheme.typography.titleLarge)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = ext.alertCoral)
                            Text("$streak ${s.dailyStreak}", style = MonoMetricSmall, color = ext.alertCoral)
                        }
                    }

                    ActivityHeatmapGrid(dayCounts = heatmap)

                    Spacer(Modifier.height(4.dp))
                    Text(s.categoryMastery, style = MaterialTheme.typography.titleMedium)

                    ExerciseCategory.coreCategories.forEach { cat ->
                        val catEx = exercises.filter { !it.isCustom && it.categoryEnum() == cat }
                        val activeLvl = catEx.firstOrNull { it.isActiveLevel }?.level ?: 1
                        val mastered = catEx.count { it.isMastered }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.width(86.dp)
                            )
                            LinearProgressIndicator(
                                progress = { (activeLvl / 6f).coerceIn(0f, 1f) },
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = "L$activeLvl ($mastered★)",
                                style = MonoMetricSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 3. BODY WEIGHT TRACKER (Toggleable Module)
        if (preferences.moduleBodyWeight) {
            item {
                val unitKg = preferences.weightUnitKg
                val unitStr = if (unitKg) "kg" else "lb"
                val latestWeight = bodyWeights.lastOrNull()?.weightKg
                val latestDisp = latestWeight?.let { if (unitKg) it else it * 2.20462 }
                val rateDisp = weeklyRateKg?.let { if (unitKg) it else it * 2.20462 }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.hairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(s.bodyWeightTitle, style = MaterialTheme.typography.titleLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = if (latestDisp != null) "%.1f %s".format(latestDisp, unitStr) else "—",
                                        style = MonoMetricMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (rateDisp != null) {
                                        val sign = if (rateDisp >= 0) "+" else ""
                                        Text(
                                            text = "${s.weeklyRate}: %s%.2f %s/wk".format(sign, rateDisp, unitStr),
                                            style = MonoMetricSmall,
                                            color = ext.holdCyan
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { showGoalDialog = true }) { Text(s.goalLine) }
                                Button(
                                    onClick = { showLogWeightDialog = true },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("log_bodyweight_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text(s.logWeight)
                                }
                            }
                        }

                        BodyWeightTrendChart(
                            entries = bodyWeights,
                            goalWeightKg = preferences.goalWeightKg,
                            unitKg = unitKg
                        )

                        if (bodyWeights.isNotEmpty()) {
                            bodyWeights.takeLast(4).reversed().forEach { bw ->
                                val valDisp = if (unitKg) bw.weightKg else bw.weightKg * 2.20462
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(bw.timestampMillis)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "%.1f %s".format(valDisp, unitStr),
                                        style = MonoMetricSmall
                                    )
                                    IconButton(
                                        onClick = { onDeleteBodyWeight(bw.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = s.delete, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. PROGRESS PHOTOS & BEFORE/AFTER SLIDER (Toggleable Module)
        if (preferences.moduleProgressPhotos) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.hairlineBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(s.progressPhotosTitle, style = MaterialTheme.typography.titleLarge)
                            Button(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("add_progress_photo_button")
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.addPhoto)
                            }
                        }

                        if (photos.size >= 2) {
                            val before = photos.firstOrNull { it.id == beforePhotoId } ?: photos.last()
                            val after = photos.firstOrNull { it.id == afterPhotoId } ?: photos.first()
                            Text(s.beforeAfterTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            BeforeAfterPhotoSlider(beforePhoto = before, afterPhoto = after)
                        } else if (photos.isEmpty()) {
                            Text(
                                text = "Photos are stored privately on your device. Add at least 2 photos to unlock the Before / After comparison slider.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (photos.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(photos, key = { it.id }) { ph ->
                                    val isBefore = ph.id == beforePhotoId
                                    val isAfter = ph.id == afterPhotoId
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box {
                                            AsyncImage(
                                                model = File(ph.filePath),
                                                contentDescription = ph.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(92.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        if (!isBefore && !isAfter) {
                                                            beforePhotoId = afterPhotoId
                                                            afterPhotoId = ph.id
                                                        }
                                                    }
                                            )
                                            IconButton(
                                                onClick = { onDeleteProgressPhoto(ph) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(28.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Delete,
                                                    contentDescription = s.delete,
                                                    tint = ext.alertCoral,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(ph.timestampMillis)),
                                            style = MonoMetricSmall,
                                            color = if (isAfter) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. EDITABLE WORKOUT HISTORY
        item {
            Text(s.workoutHistory, style = MaterialTheme.typography.titleLarge)
        }

        if (sessions.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = s.noWorkoutsYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(sessions, key = { it.session.id }) { sw ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ext.hairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingSession = sw }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(sw.session.routineName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = dateFmt.format(Date(sw.session.startedAtMillis)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${sw.sets.size} sets • ${TrainingCalculators.formatDurationMMSS(sw.session.durationSeconds)}" +
                                    if (sw.session.isDeload) " • Deload" else "",
                                style = MonoMetricSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { editingSession = sw }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit workout")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Log Body Weight Dialog
    if (showLogWeightDialog) {
        var input by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        val unitLabel = if (preferences.weightUnitKg) "kg" else "lb"
        AlertDialog(
            onDismissRequest = { showLogWeightDialog = false },
            title = { Text("${s.logWeight} ($unitLabel)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        label = { Text("Weight ($unitLabel)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = input.toDoubleOrNull()
                        if (raw != null && raw in 20.0..350.0) {
                            val kg = if (preferences.weightUnitKg) raw else raw / 2.20462
                            onAddBodyWeight(kg, note)
                            showLogWeightDialog = false
                        }
                    }
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showLogWeightDialog = false }) { Text(s.cancel) }
            }
        )
    }

    // Goal Weight Dialog
    if (showGoalDialog) {
        val unitLabel = if (preferences.weightUnitKg) "kg" else "lb"
        val curGoal = preferences.goalWeightKg?.let { if (preferences.weightUnitKg) it else it * 2.20462 }
        var goalStr by remember { mutableStateOf(curGoal?.let { "%.1f".format(it) }.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("${s.goalLine} ($unitLabel)") },
            text = {
                OutlinedTextField(
                    value = goalStr,
                    onValueChange = { goalStr = it },
                    label = { Text("Target Weight ($unitLabel)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = goalStr.toDoubleOrNull()
                        if (parsed == null) {
                            onSetGoalWeightKg(null)
                        } else {
                            onSetGoalWeightKg(if (preferences.weightUnitKg) parsed else parsed / 2.20462)
                        }
                        showGoalDialog = false
                    }
                ) { Text(s.save) }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text(s.cancel) }
            }
        )
    }

    // Editable Workout History Detail Dialog
    editingSession?.let { sw ->
        var noteEdit by remember(sw.session.id) { mutableStateOf(sw.session.notes) }
        AlertDialog(
            onDismissRequest = { editingSession = null },
            title = { Text(sw.session.routineName) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = noteEdit,
                            onValueChange = { noteEdit = it },
                            label = { Text("Notes") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(sw.sets, key = { it.id }) { st ->
                        val isHold = st.trackingType == TrackingType.HOLD_SECONDS.name
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.exerciseName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (isHold) "${st.holdSeconds}s hold"
                                    else if (st.trackingType == TrackingType.UNILATERAL_REPS.name) "L ${st.repsLeft} / R ${st.repsRight}"
                                    else "${st.repsLeft} reps",
                                    style = MonoMetricSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row {
                                TextButton(onClick = {
                                    val updated = if (isHold) st.copy(holdSeconds = (st.holdSeconds - 5).coerceAtLeast(1))
                                    else st.copy(repsLeft = (st.repsLeft - 1).coerceAtLeast(1), repsRight = (st.repsRight - 1).coerceAtLeast(1))
                                    onUpdateSet(updated)
                                }) { Text("−") }
                                TextButton(onClick = {
                                    val updated = if (isHold) st.copy(holdSeconds = st.holdSeconds + 5)
                                    else st.copy(repsLeft = st.repsLeft + 1, repsRight = st.repsRight + 1)
                                    onUpdateSet(updated)
                                }) { Text("+") }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateSession(sw.session.copy(notes = noteEdit))
                    editingSession = null
                }) { Text(s.save) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onDeleteSession(sw.session.id)
                        editingSession = null
                    }) { Text(s.delete, color = ext.alertCoral) }
                    TextButton(onClick = { editingSession = null }) { Text(s.cancel) }
                }
            }
        )
    }
}
