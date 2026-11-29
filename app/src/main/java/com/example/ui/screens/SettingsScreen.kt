package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.MonoMetricSmall
import com.example.widget.BodyFlowWidgetProvider

@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    exercises: List<ExerciseEntity> = emptyList(),
    streakDays: Int = 0,
    recoveryPercent: Int = 100,
    onSetCategoryLevel: (ExerciseCategory, Int) -> Unit = { _, _ -> },
    onApplyLevelPreset: (Int) -> Unit = {},
    onStartQuickSession: () -> Unit = {},
    onWidgetStatusMessage: (String) -> Unit = {},
    onUpdatePreferences: ((AppPreferences) -> AppPreferences) -> Unit,
    onExportJson: (Uri) -> Unit,
    onImportJson: (Uri) -> Unit,
    onExportCsv: (Uri) -> Unit,
    onImportCsv: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalBodyFlowColors.current
    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var levelPickerCategory by remember { mutableStateOf<ExerciseCategory?>(null) }

    val activeByCategory = remember(exercises) {
        exercises.filter { !it.isCustom && it.isActiveLevel }.associateBy { it.categoryEnum() }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportJson(uri) }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportJson(uri) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) onExportCsv(uri) }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportCsv(uri) }

    val activeLanguage = remember(preferences.languageCode) { AppLanguage.fromCode(preferences.languageCode) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = s.navSettings,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 0. Change Exercise Levels (L1-L6) & Quick Difficulty Presets
        if (exercises.isNotEmpty()) {
            item {
                SettingsCard(
                    title = "Change Exercise Levels",
                    subtitle = "Adjust your active calisthenics level (L1–L6) per category or pick a difficulty preset."
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_preset_l$presetLvl")
                            )
                        }
                    }

                    ExerciseCategory.coreCategories.forEach { cat ->
                        val active = activeByCategory[cat]
                        val curLvl = active?.level ?: 1
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { levelPickerCategory = cat }
                                .testTag("settings_level_row_${cat.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = when (cat) {
                                                ExerciseCategory.PUSH -> s.catPush
                                                ExerciseCategory.LEGS -> s.catLegs
                                                ExerciseCategory.BACK -> s.catBack
                                                ExerciseCategory.SHOULDERS -> s.catShoulders
                                                ExerciseCategory.CORE -> s.catCore
                                                ExerciseCategory.CUSTOM -> s.catCustom
                                            },
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "L$curLvl",
                                                style = MonoMetricSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = active?.name ?: "Tap to choose level",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onSetCategoryLevel(cat, (curLvl - 1).coerceAtLeast(1)) },
                                        enabled = curLvl > 1,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .height(36.dp)
                                            .testTag("settings_level_minus_${cat.name.lowercase()}")
                                    ) { Text("−") }

                                    OutlinedButton(
                                        onClick = { onSetCategoryLevel(cat, (curLvl + 1).coerceAtMost(6)) },
                                        enabled = curLvl < 6,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier
                                            .height(36.dp)
                                            .testTag("settings_level_plus_${cat.name.lowercase()}")
                                    ) { Text("+") }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Appearance & Workout Controls
        item {
            SettingsCard(title = s.appearanceSection) {
                ToggleRow(
                    title = s.darkMode,
                    checked = preferences.darkMode,
                    testTag = "settings_dark_mode_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(darkMode = v) } }
                )
                ToggleRow(
                    title = s.keepScreenOn,
                    checked = preferences.keepScreenOn,
                    testTag = "settings_wakelock_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(keepScreenOn = v) } }
                )
                ToggleRow(
                    title = s.restAudioBeep,
                    checked = preferences.restAudioBeep,
                    testTag = "settings_rest_beep_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(restAudioBeep = v) } }
                )
                ToggleRow(
                    title = s.restScreenFlash,
                    checked = preferences.restScreenFlash,
                    testTag = "settings_rest_flash_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(restScreenFlash = v) } }
                )

                // Default Rest Duration
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(s.defaultRest, style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(30, 45, 60, 75, 90).forEach { sec ->
                            FilterChip(
                                selected = preferences.defaultRestSeconds == sec,
                                onClick = { onUpdatePreferences { it.copy(defaultRestSeconds = sec) } },
                                label = { Text("${sec}s", style = MonoMetricSmall) }
                            )
                        }
                    }
                }

                // Body Weight Unit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.weightUnit, style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = preferences.weightUnitKg,
                            onClick = { onUpdatePreferences { it.copy(weightUnitKg = true) } },
                            label = { Text("kg") }
                        )
                        FilterChip(
                            selected = !preferences.weightUnitKg,
                            onClick = { onUpdatePreferences { it.copy(weightUnitKg = false) } },
                            label = { Text("lb") }
                        )
                    }
                }
            }
        }

        // 2. Modules Menu (Non-destructive toggles)
        item {
            SettingsCard(title = s.modulesSection, subtitle = s.modulesSubtitle) {
                ToggleRow(
                    title = s.muscleMapTitle,
                    checked = preferences.moduleMuscleMap,
                    testTag = "module_muscle_map_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(moduleMuscleMap = v) } }
                )
                ToggleRow(
                    title = s.bodyWeightTitle,
                    checked = preferences.moduleBodyWeight,
                    testTag = "module_body_weight_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(moduleBodyWeight = v) } }
                )
                ToggleRow(
                    title = s.progressPhotosTitle,
                    checked = preferences.moduleProgressPhotos,
                    testTag = "module_progress_photos_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(moduleProgressPhotos = v) } }
                )
                ToggleRow(
                    title = "Form Quality Tags",
                    checked = preferences.moduleFormQuality,
                    testTag = "module_form_quality_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(moduleFormQuality = v) } }
                )
                ToggleRow(
                    title = s.deloadWeek,
                    checked = preferences.moduleDeloads,
                    testTag = "module_deloads_switch",
                    onCheckedChange = { v -> onUpdatePreferences { it.copy(moduleDeloads = v) } }
                )
            }
        }

        // 3. Language Picker (26 Languages + Auto RTL)
        item {
            SettingsCard(title = s.languageSection) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLanguageDialog = true }
                        .testTag("settings_language_picker")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(activeLanguage.nativeName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = activeLanguage.englishName + if (activeLanguage.isRtl) " • Auto RTL" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text("26", style = MonoMetricSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // 3b. Android Home Screen Widget Preview & Pin
        item {
            val recoveryColor = when {
                recoveryPercent >= 85 -> ext.recoveryGreen
                recoveryPercent >= 55 -> ext.recoveryAmber
                else -> ext.alertCoral
            }
            SettingsCard(
                title = "Home Screen Widget",
                subtitle = "Glance at your streak, muscle recovery %, and launch a 20-min session in one tap."
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ext.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "BODYFLOW",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "0 EQUIP • 20M",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.hairlineBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "Streak",
                                            tint = ext.alertCoral
                                        )
                                        Text("${streakDays}d", style = MonoMetricMedium)
                                    }
                                    Text(
                                        "Streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.hairlineBorder),
                                modifier = Modifier.weight(1.15f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Bolt,
                                            contentDescription = "Recovery",
                                            tint = recoveryColor
                                        )
                                        Text("$recoveryPercent%", style = MonoMetricMedium, color = recoveryColor)
                                    }
                                    LinearProgressIndicator(
                                        progress = { (recoveryPercent / 100f).coerceIn(0f, 1f) },
                                        color = recoveryColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Text(
                                        "Muscle Recovery",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onStartQuickSession,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("settings_widget_preview_start")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Start 20-Min Session")
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val pinned = BodyFlowWidgetProvider.requestPinWidget(context)
                        if (pinned) {
                            BodyFlowWidgetProvider.requestWidgetUpdate(context)
                            onWidgetStatusMessage("Confirm on your home screen to pin the BodyFlow widget.")
                        } else {
                            onWidgetStatusMessage("Long-press your Android home screen → Widgets → BodyFlow to add.")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_pin_widget_button")
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pin Widget to Home Screen")
                }
            }
        }

        // 4. Data Ownership: JSON & CSV Import/Export (Strong, Hevy, FitNotes)
        item {
            SettingsCard(title = s.dataOwnershipSection) {
                Button(
                    onClick = { exportJsonLauncher.launch("bodyflow_backup.json") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_export_json_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(s.exportJson)
                }

                OutlinedButton(
                    onClick = { importJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_import_json_button")
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(s.importJson)
                }

                OutlinedButton(
                    onClick = { exportCsvLauncher.launch("bodyflow_workouts.csv") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_export_csv_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(s.exportCsv)
                }

                OutlinedButton(
                    onClick = { importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_import_csv_button")
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(s.importCsv)
                }

                Text(
                    text = "100% offline local storage. Zero accounts, zero cloud lock-in.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showLanguageDialog) {
        var search by remember { mutableStateOf("") }
        val filtered = remember(search) {
            if (search.isBlank()) AppLanguage.entries
            else AppLanguage.entries.filter {
                it.nativeName.contains(search, ignoreCase = true) ||
                    it.englishName.contains(search, ignoreCase = true) ||
                    it.code.contains(search, ignoreCase = true)
            }
        }

        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(s.languageSection) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search language...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier.height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { it.code }) { lang ->
                            val selected = lang == activeLanguage
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdatePreferences { it.copy(languageCode = lang.code) }
                                        showLanguageDialog = false
                                    }
                                    .testTag("lang_option_${lang.code}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = lang.nativeName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = lang.englishName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (lang.isRtl) {
                                        Surface(
                                            color = ext.holdCyan.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "RTL",
                                                style = MonoMetricSmall,
                                                color = ext.holdCyan,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                TextButton(onClick = { showLanguageDialog = false }) { Text(s.cancel) }
            }
        )
    }

    levelPickerCategory?.let { cat ->
        val catExercises = remember(exercises, cat) {
            exercises.filter { !it.isCustom && it.categoryEnum() == cat }.sortedBy { it.level }
        }
        val activeId = activeByCategory[cat]?.id
        AlertDialog(
            onDismissRequest = { levelPickerCategory = null },
            icon = { Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = {
                Text(
                    text = "Select ${
                        when (cat) {
                            ExerciseCategory.PUSH -> s.catPush
                            ExerciseCategory.LEGS -> s.catLegs
                            ExerciseCategory.BACK -> s.catBack
                            ExerciseCategory.SHOULDERS -> s.catShoulders
                            ExerciseCategory.CORE -> s.catCore
                            ExerciseCategory.CUSTOM -> s.catCustom
                        }
                    } Level"
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(catExercises, key = { it.id }) { ex ->
                        val selected = ex.id == activeId
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else ext.hairlineBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetCategoryLevel(cat, ex.level)
                                    levelPickerCategory = null
                                }
                                .testTag("settings_pick_${cat.name.lowercase()}_l${ex.level}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "L${ex.level}",
                                        style = MonoMetricSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = ex.formCue,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { levelPickerCategory = null }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    val ext = LocalBodyFlowColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.hairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
