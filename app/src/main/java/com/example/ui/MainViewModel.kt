package com.example.ui

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveExerciseBlock
import com.example.data.ActiveSetEntry
import com.example.data.ActiveWorkoutState
import com.example.data.AppDatabase
import com.example.data.AppPreferences
import com.example.data.AppTab
import com.example.data.BodyFlowRepository
import com.example.data.BodyWeightEntity
import com.example.data.CsvImportSummary
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.FormQuality
import com.example.data.HoldTimerState
import com.example.data.LevelUpCandidate
import com.example.data.PreferencesStore
import com.example.data.ProgressPhotoEntity
import com.example.data.RestTimerState
import com.example.data.RoutineEntity
import com.example.data.RoutineItemEntity
import com.example.data.RoutineWithItems
import com.example.data.TrackingType
import com.example.data.WorkoutSessionEntity
import com.example.data.WorkoutSessionWithSets
import com.example.data.WorkoutSetEntity
import com.example.domain.TrainingCalculators
import com.example.widget.BodyFlowWidgetProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class DeletedSetUndo(
    val blockId: String,
    val index: Int,
    val entry: ActiveSetEntry
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = BodyFlowRepository(
        context = application,
        db = AppDatabase.getInstance(application),
        prefs = PreferencesStore(application)
    )

    val exercises: StateFlow<List<ExerciseEntity>> = repo.exercises.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val routines: StateFlow<List<RoutineWithItems>> = repo.routinesWithItems.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val sessions: StateFlow<List<WorkoutSessionWithSets>> = repo.sessionsWithSets.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val bodyWeights: StateFlow<List<BodyWeightEntity>> = repo.bodyWeights.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val progressPhotos: StateFlow<List<ProgressPhotoEntity>> = repo.progressPhotos.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )
    val preferences: StateFlow<AppPreferences> = repo.preferences.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences()
    )

    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _activeWorkout = MutableStateFlow(ActiveWorkoutState())
    val activeWorkout: StateFlow<ActiveWorkoutState> = _activeWorkout.asStateFlow()

    private val _levelUpCandidates = MutableStateFlow<List<LevelUpCandidate>>(emptyList())
    val levelUpCandidates: StateFlow<List<LevelUpCandidate>> = _levelUpCandidates.asStateFlow()

    private val _deletedSetUndo = MutableStateFlow<DeletedSetUndo?>(null)
    val deletedSetUndo: StateFlow<DeletedSetUndo?> = _deletedSetUndo.asStateFlow()

    private val _restFlashEvent = MutableStateFlow(0)
    val restFlashEvent: StateFlow<Int> = _restFlashEvent.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _csvImportResult = MutableStateFlow<CsvImportSummary?>(null)
    val csvImportResult: StateFlow<CsvImportSummary?> = _csvImportResult.asStateFlow()

    private var tickerJob: Job? = null

    init {
        viewModelScope.launch {
            repo.seedIfEmpty()
            BodyFlowWidgetProvider.requestWidgetUpdate(getApplication())
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun dismissCsvImportResult() {
        _csvImportResult.value = null
    }

    fun updatePreferences(transform: (AppPreferences) -> AppPreferences) {
        viewModelScope.launch { repo.updatePreferences(transform) }
    }

    // ==================== PROGRESSIONS ====================

    fun setActiveLevel(exercise: ExerciseEntity) {
        viewModelScope.launch { repo.setActiveExerciseLevel(exercise) }
    }

    fun setCategoryLevel(category: ExerciseCategory, targetLevel: Int) {
        val clamped = targetLevel.coerceIn(1, 6)
        val target = exercises.value.firstOrNull {
            !it.isCustom && it.categoryEnum() == category && it.level == clamped
        } ?: return
        viewModelScope.launch {
            repo.setActiveExerciseLevel(target)
            _statusBanner.value = "${category.name.lowercase().replaceFirstChar { it.uppercase() }} set to L${target.level}: ${target.name}"
        }
    }

    fun applyAllCategoriesLevelPreset(targetLevel: Int) {
        val clamped = targetLevel.coerceIn(1, 6)
        val allEx = exercises.value
        viewModelScope.launch {
            ExerciseCategory.coreCategories.forEach { cat ->
                val target = allEx.firstOrNull {
                    !it.isCustom && it.categoryEnum() == cat && it.level == clamped
                }
                if (target != null) {
                    repo.setActiveExerciseLevel(target)
                }
            }
            val label = when (clamped) {
                1 -> "Beginner (L1)"
                3 -> "Intermediate (L3)"
                5 -> "Advanced (L5)"
                else -> "Level $clamped"
            }
            _statusBanner.value = "All 5 categories updated to $label"
        }
    }

    fun toggleMastered(exercise: ExerciseEntity) {
        viewModelScope.launch { repo.setExerciseMastered(exercise.id, !exercise.isMastered) }
    }

    fun addCustomExercise(
        name: String,
        category: ExerciseCategory,
        trackingType: TrackingType,
        masterySets: Int,
        masteryTarget: Int,
        primaryMuscles: List<com.example.data.MuscleGroup>,
        formCue: String,
        imageUri: Uri?
    ) {
        viewModelScope.launch {
            repo.addCustomExercise(
                name, category, trackingType, masterySets, masteryTarget, primaryMuscles, formCue, imageUri
            )
            _statusBanner.value = "Added custom exercise: $name"
        }
    }

    fun deleteCustomExercise(id: String) {
        viewModelScope.launch { repo.deleteCustomExercise(id) }
    }

    // ==================== ROUTINES ====================

    fun saveRoutine(routine: RoutineEntity, items: List<RoutineItemEntity>) {
        viewModelScope.launch {
            repo.saveRoutine(routine, items)
            _statusBanner.value = "Saved routine: ${routine.name}"
        }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch { repo.deleteRoutine(routineId) }
    }

    fun selectActiveRoutine(routineId: String) {
        updatePreferences { it.copy(activeRoutineId = routineId) }
    }

    // ==================== ACTIVE 20-MIN WORKOUT ====================

    /**
     * One-tap launch used by the Android Home Screen Widget "Start 20-Min Session" button.
     * Resumes if a workout is already active, otherwise ensures Room data is ready and starts
     * the user's selected 20-minute routine immediately.
     */
    fun startTodaysTwentyMinSession() {
        if (_activeWorkout.value.isActive) {
            _selectedTab.value = AppTab.WORKOUT
            return
        }
        viewModelScope.launch {
            repo.seedIfEmpty()
            val allExercises = exercises.value.ifEmpty { repo.exercises.first { it.isNotEmpty() } }
            val allRoutines = routines.value.ifEmpty { repo.routinesWithItems.first { it.isNotEmpty() } }
            val prefs = repo.preferences.first()
            val targetRoutine = allRoutines.firstOrNull { it.routine.id == prefs.activeRoutineId }
                ?: allRoutines.firstOrNull()
                ?: return@launch
            startRoutineWorkoutWithData(targetRoutine, allExercises, prefs)
        }
    }

    fun startRoutineWorkout(routineWithItems: RoutineWithItems) {
        startRoutineWorkoutWithData(routineWithItems, exercises.value, preferences.value)
    }

    private fun startRoutineWorkoutWithData(
        routineWithItems: RoutineWithItems,
        exList: List<ExerciseEntity>,
        prefs: AppPreferences
    ) {
        val isDeload = prefs.moduleDeloads && prefs.deloadWeekActive
        val exById = exList.associateBy { it.id }
        val activeByCat = exList.filter { !it.isCustom && it.isActiveLevel }
            .associateBy { it.categoryEnum() }

        val blocks = routineWithItems.items.sortedBy { it.orderIndex }.mapNotNull { item ->
            val resolved = TrainingCalculators.resolveExercise(
                item, routineWithItems.routine.autoAdaptLevels, exById, activeByCat
            ) ?: return@mapNotNull null

            val workSetsCount = TrainingCalculators.deloadSets(item.workingSets, isDeload)
            val baseTarget = if (routineWithItems.routine.autoAdaptLevels) resolved.masteryTarget else item.targetValue
            val scaledTarget = TrainingCalculators.deloadTarget(baseTarget, isDeload)
            val warmupTarget = (scaledTarget * 0.5f).toInt().coerceAtLeast(3)

            val entries = mutableListOf<ActiveSetEntry>()
            repeat(item.warmupSets) {
                entries.add(
                    ActiveSetEntry(
                        localId = UUID.randomUUID().toString(),
                        isWarmup = true,
                        targetValue = warmupTarget,
                        repsLeft = warmupTarget,
                        repsRight = warmupTarget,
                        syncLeftRight = true,
                        holdSeconds = if (resolved.trackingTypeEnum() == TrackingType.HOLD_SECONDS) warmupTarget else 0
                    )
                )
            }
            repeat(workSetsCount) {
                entries.add(
                    ActiveSetEntry(
                        localId = UUID.randomUUID().toString(),
                        isWarmup = false,
                        targetValue = scaledTarget,
                        repsLeft = scaledTarget,
                        repsRight = scaledTarget,
                        syncLeftRight = true,
                        holdSeconds = if (resolved.trackingTypeEnum() == TrackingType.HOLD_SECONDS) scaledTarget else 0
                    )
                )
            }

            ActiveExerciseBlock(
                blockId = UUID.randomUUID().toString(),
                exerciseId = resolved.id,
                supersetGroupId = item.supersetGroupId,
                restSeconds = item.restSeconds,
                sets = entries
            )
        }

        _activeWorkout.value = ActiveWorkoutState(
            isActive = true,
            routineId = routineWithItems.routine.id,
            routineName = routineWithItems.routine.name,
            isDeload = isDeload,
            startedAtMillis = System.currentTimeMillis(),
            elapsedSeconds = 0,
            blocks = blocks
        )
        _deletedSetUndo.value = null
        _selectedTab.value = AppTab.WORKOUT
        startWorkoutTicker()
    }

    private fun startWorkoutTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (_activeWorkout.value.isActive) {
                delay(1000L)
                var playAlert = false
                _activeWorkout.update { state ->
                    if (!state.isActive) return@update state
                    val nextElapsed = state.elapsedSeconds + 1

                    val nextHold = state.holdTimer?.let { ht ->
                        if (ht.isRunning) ht.copy(elapsedSeconds = ht.elapsedSeconds + 1) else ht
                    }

                    val nextRest = state.restTimer?.let { rt ->
                        if (rt.isRunning) {
                            val rem = rt.remainingSeconds - 1
                            if (rem <= 0) {
                                playAlert = true
                                null
                            } else {
                                rt.copy(remainingSeconds = rem)
                            }
                        } else rt
                    }

                    state.copy(
                        elapsedSeconds = nextElapsed,
                        holdTimer = nextHold,
                        restTimer = nextRest
                    )
                }
                if (playAlert) {
                    triggerTimerCompletionAlert()
                }
            }
        }
    }

    private fun triggerTimerCompletionAlert() {
        val prefs = preferences.value
        if (prefs.restAudioBeep) {
            runCatching {
                val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
            }
        }
        if (prefs.restScreenFlash) {
            _restFlashEvent.update { it + 1 }
        }
    }

    fun updateSetReps(blockId: String, setLocalId: String, left: Int? = null, right: Int? = null) {
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else block.copy(sets = block.sets.map { s ->
                    if (s.localId != setLocalId) s
                    else {
                        val newL = (left ?: s.repsLeft).coerceIn(0, 999)
                        val newR = when {
                            right != null -> right.coerceIn(0, 999)
                            s.syncLeftRight && left != null -> newL
                            else -> s.repsRight
                        }
                        s.copy(repsLeft = newL, repsRight = newR)
                    }
                })
            })
        }
    }

    fun toggleSetSyncLR(blockId: String, setLocalId: String) {
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else block.copy(sets = block.sets.map { s ->
                    if (s.localId != setLocalId) s
                    else {
                        val nextSync = !s.syncLeftRight
                        s.copy(
                            syncLeftRight = nextSync,
                            repsRight = if (nextSync) s.repsLeft else s.repsRight
                        )
                    }
                })
            })
        }
    }

    fun updateSetHoldSeconds(blockId: String, setLocalId: String, seconds: Int) {
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else block.copy(sets = block.sets.map { s ->
                    if (s.localId != setLocalId) s else s.copy(holdSeconds = seconds.coerceIn(0, 3600))
                })
            })
        }
    }

    fun updateSetFormQuality(blockId: String, setLocalId: String, quality: FormQuality) {
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else block.copy(sets = block.sets.map { s ->
                    if (s.localId != setLocalId) s else s.copy(formQuality = quality)
                })
            })
        }
    }

    fun toggleSetCompleted(blockId: String, setLocalId: String) {
        val allHistoricalSets = sessions.value.flatMap { it.sets }
        val prByExercise = TrainingCalculators.computePersonalRecords(allHistoricalSets)
        val exById = exercises.value.associateBy { it.id }

        var shouldStartRestSeconds: Int? = null

        _activeWorkout.update { state ->
            val updatedBlocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else {
                    val ex = exById[block.exerciseId]
                    val prevBest = prByExercise[block.exerciseId] ?: 0
                    val updatedSets = block.sets.map { s ->
                        if (s.localId != setLocalId) s
                        else {
                            val nowDone = !s.completed
                            val score = when (ex?.trackingTypeEnum()) {
                                TrackingType.HOLD_SECONDS -> s.holdSeconds
                                TrackingType.UNILATERAL_REPS -> minOf(s.repsLeft, s.repsRight)
                                else -> s.repsLeft
                            }
                            val isPr = nowDone && !s.isWarmup && score > 0 && score > prevBest
                            if (nowDone) {
                                shouldStartRestSeconds = block.restSeconds.coerceIn(15, 180)
                            }
                            s.copy(completed = nowDone, isPr = isPr)
                        }
                    }
                    block.copy(sets = updatedSets)
                }
            }

            val nextRest = shouldStartRestSeconds?.let { sec ->
                RestTimerState(remainingSeconds = sec, totalSeconds = sec, isRunning = true)
            } ?: state.restTimer

            state.copy(blocks = updatedBlocks, restTimer = nextRest)
        }
    }

    fun startOrToggleHoldTimer(blockId: String, setLocalId: String) {
        _activeWorkout.update { state ->
            val current = state.holdTimer
            when {
                current != null && current.blockId == blockId && current.setLocalId == setLocalId && current.isRunning -> {
                    // Pause & commit elapsed seconds into the set
                    val committedBlocks = state.blocks.map { b ->
                        if (b.blockId != blockId) b
                        else b.copy(sets = b.sets.map { s ->
                            if (s.localId != setLocalId) s else s.copy(holdSeconds = current.elapsedSeconds)
                        })
                    }
                    state.copy(
                        blocks = committedBlocks,
                        holdTimer = current.copy(isRunning = false)
                    )
                }
                current != null && current.blockId == blockId && current.setLocalId == setLocalId && !current.isRunning -> {
                    state.copy(holdTimer = current.copy(isRunning = true))
                }
                else -> {
                    state.copy(
                        holdTimer = HoldTimerState(
                            blockId = blockId,
                            setLocalId = setLocalId,
                            elapsedSeconds = 0,
                            isRunning = true
                        )
                    )
                }
            }
        }
    }

    fun resetHoldTimer(blockId: String, setLocalId: String) {
        _activeWorkout.update { state ->
            if (state.holdTimer?.blockId == blockId && state.holdTimer.setLocalId == setLocalId) {
                state.copy(holdTimer = null)
            } else state
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        _activeWorkout.update { state ->
            val rt = state.restTimer ?: return@update state
            val next = (rt.remainingSeconds + deltaSeconds).coerceAtLeast(5)
            state.copy(restTimer = rt.copy(remainingSeconds = next, totalSeconds = maxOf(rt.totalSeconds, next)))
        }
    }

    fun skipRestTimer() {
        _activeWorkout.update { it.copy(restTimer = null) }
    }

    fun duplicateSet(blockId: String, setLocalId: String) {
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else {
                    val idx = block.sets.indexOfFirst { it.localId == setLocalId }
                    if (idx < 0) block
                    else {
                        val clone = block.sets[idx].copy(
                            localId = UUID.randomUUID().toString(),
                            completed = false,
                            isPr = false
                        )
                        val mutable = block.sets.toMutableList()
                        mutable.add(idx + 1, clone)
                        block.copy(sets = mutable)
                    }
                }
            })
        }
    }

    fun deleteSetWithUndo(blockId: String, setLocalId: String) {
        var removed: DeletedSetUndo? = null
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else {
                    val idx = block.sets.indexOfFirst { it.localId == setLocalId }
                    if (idx < 0) block
                    else {
                        removed = DeletedSetUndo(blockId, idx, block.sets[idx])
                        block.copy(sets = block.sets.filterNot { it.localId == setLocalId })
                    }
                }
            })
        }
        _deletedSetUndo.value = removed
    }

    fun undoDeleteSet() {
        val undo = _deletedSetUndo.value ?: return
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != undo.blockId) block
                else {
                    val mutable = block.sets.toMutableList()
                    mutable.add(undo.index.coerceIn(0, mutable.size), undo.entry)
                    block.copy(sets = mutable)
                }
            })
        }
        _deletedSetUndo.value = null
    }

    fun dismissUndoSet() {
        _deletedSetUndo.value = null
    }

    fun addSetToBlock(blockId: String, isWarmup: Boolean = false) {
        val exById = exercises.value.associateBy { it.id }
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else {
                    val last = block.sets.lastOrNull()
                    val ex = exById[block.exerciseId]
                    val target = last?.targetValue ?: ex?.masteryTarget ?: 10
                    val newEntry = ActiveSetEntry(
                        localId = UUID.randomUUID().toString(),
                        isWarmup = isWarmup,
                        targetValue = target,
                        repsLeft = last?.repsLeft ?: target,
                        repsRight = last?.repsRight ?: target,
                        syncLeftRight = last?.syncLeftRight ?: true,
                        holdSeconds = if (ex?.trackingTypeEnum() == TrackingType.HOLD_SECONDS) target else 0
                    )
                    block.copy(sets = block.sets + newEntry)
                }
            })
        }
    }

    /**
     * Mid-workout quick -1 Level / +1 Level swap on an exercise card.
     */
    fun swapBlockLevel(blockId: String, deltaLevel: Int) {
        val byId = exercises.value.associateBy { it.id }
        val block = _activeWorkout.value.blocks.firstOrNull { it.blockId == blockId } ?: return
        val cur = byId[block.exerciseId] ?: return
        if (cur.isCustom) return
        setBlockLevel(blockId, (cur.level + deltaLevel).coerceIn(1, 6))
    }

    /**
     * Mid-workout direct level selector (L1-L6) from the session options menu.
     */
    fun setBlockLevel(blockId: String, targetLevel: Int) {
        val clamped = targetLevel.coerceIn(1, 6)
        val allEx = exercises.value
        val byId = allEx.associateBy { it.id }
        _activeWorkout.update { state ->
            state.copy(blocks = state.blocks.map { block ->
                if (block.blockId != blockId) block
                else {
                    val cur = byId[block.exerciseId] ?: return@map block
                    if (cur.isCustom) return@map block
                    val next = allEx.firstOrNull {
                        !it.isCustom && it.category == cur.category && it.level == clamped
                    } ?: return@map block
                    block.copy(
                        exerciseId = next.id,
                        sets = block.sets.map { s ->
                            if (s.completed) s
                            else s.copy(
                                targetValue = next.masteryTarget,
                                repsLeft = next.masteryTarget,
                                repsRight = next.masteryTarget,
                                holdSeconds = if (next.trackingTypeEnum() == TrackingType.HOLD_SECONDS) next.masteryTarget else 0
                            )
                        }
                    )
                }
            })
        }
    }

    fun updateActiveWorkoutNotes(notes: String) {
        _activeWorkout.update { it.copy(notes = notes) }
    }

    fun finishActiveWorkout() {
        val state = _activeWorkout.value
        if (!state.isActive) return
        tickerJob?.cancel()

        val exById = exercises.value.associateBy { it.id }
        val sessionId = "sess_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val completedSets = mutableListOf<WorkoutSetEntity>()
        var idxCounter = 0

        state.blocks.forEach { block ->
            val ex = exById[block.exerciseId] ?: return@forEach
            block.sets.filter { it.completed }.forEach { s ->
                completedSets.add(
                    WorkoutSetEntity(
                        id = "set_${UUID.randomUUID().toString().take(10)}",
                        sessionId = sessionId,
                        exerciseId = ex.id,
                        exerciseName = ex.name,
                        category = ex.category,
                        level = ex.level,
                        trackingType = ex.trackingType,
                        setIndex = idxCounter++,
                        isWarmup = s.isWarmup,
                        repsLeft = s.repsLeft,
                        repsRight = if (ex.trackingTypeEnum() == TrackingType.UNILATERAL_REPS) s.repsRight else s.repsLeft,
                        holdSeconds = s.holdSeconds,
                        formQuality = s.formQuality.name,
                        isPr = s.isPr
                    )
                )
            }
        }

        if (completedSets.isNotEmpty()) {
            val session = WorkoutSessionEntity(
                id = sessionId,
                routineId = state.routineId,
                routineName = state.routineName,
                startedAtMillis = state.startedAtMillis,
                finishedAtMillis = now,
                durationSeconds = state.elapsedSeconds.coerceAtLeast(10),
                isDeload = state.isDeload,
                notes = state.notes.trim()
            )
            val levelUps = TrainingCalculators.detectMasteryLevelUps(completedSets, exercises.value)
            viewModelScope.launch {
                repo.saveCompletedWorkout(session, completedSets)
                // Also mark any L6 mastered directly even if no L7 exists
                completedSets.filter { !it.isWarmup }.groupBy { it.exerciseId }.forEach { (exId, setsForEx) ->
                    val ex = exById[exId] ?: return@forEach
                    if (!ex.isCustom && !ex.isMastered) {
                        val qualified = setsForEx.count { TrainingCalculators.scoreForSet(it) >= ex.masteryTarget }
                        if (qualified >= ex.masterySets && ex.level == 6) {
                            repo.setExerciseMastered(ex.id, true)
                        }
                    }
                }
                if (levelUps.isNotEmpty()) {
                    _levelUpCandidates.value = levelUps
                }
                BodyFlowWidgetProvider.requestWidgetUpdate(getApplication())
                _statusBanner.value = "Session saved! ${completedSets.size} sets logged."
            }
        }

        _activeWorkout.value = ActiveWorkoutState()
        _deletedSetUndo.value = null
    }

    fun discardActiveWorkout() {
        tickerJob?.cancel()
        _activeWorkout.value = ActiveWorkoutState()
        _deletedSetUndo.value = null
    }

    fun acceptLevelUp(candidate: LevelUpCandidate) {
        viewModelScope.launch {
            repo.unlockAndSwapToNextLevel(candidate.masteredExercise, candidate.nextExercise)
            _levelUpCandidates.update { list -> list.filterNot { it.masteredExercise.id == candidate.masteredExercise.id } }
            _statusBanner.value = "Unlocked L${candidate.nextExercise.level}: ${candidate.nextExercise.name}!"
        }
    }

    fun dismissLevelUp(candidate: LevelUpCandidate) {
        viewModelScope.launch {
            repo.setExerciseMastered(candidate.masteredExercise.id, true)
            _levelUpCandidates.update { list -> list.filterNot { it.masteredExercise.id == candidate.masteredExercise.id } }
        }
    }

    // ==================== HISTORY, BODY WEIGHT, PHOTOS ====================

    fun updateHistorySession(session: WorkoutSessionEntity) {
        viewModelScope.launch {
            repo.updateWorkoutSession(session)
            BodyFlowWidgetProvider.requestWidgetUpdate(getApplication())
        }
    }

    fun updateHistorySet(set: WorkoutSetEntity) {
        viewModelScope.launch {
            repo.updateWorkoutSet(set)
            BodyFlowWidgetProvider.requestWidgetUpdate(getApplication())
        }
    }

    fun deleteHistorySession(sessionId: String) {
        viewModelScope.launch {
            repo.deleteWorkoutSession(sessionId)
            BodyFlowWidgetProvider.requestWidgetUpdate(getApplication())
        }
    }

    fun addBodyWeight(weightKg: Double, note: String) {
        viewModelScope.launch { repo.addBodyWeight(weightKg, note) }
    }

    fun deleteBodyWeight(id: String) {
        viewModelScope.launch { repo.deleteBodyWeight(id) }
    }

    fun addProgressPhoto(uri: Uri, label: String, note: String) {
        viewModelScope.launch {
            val ok = repo.addProgressPhoto(uri, label, note)
            _statusBanner.value = if (ok) "Progress photo saved offline." else "Could not save photo."
        }
    }

    fun deleteProgressPhoto(photo: ProgressPhotoEntity) {
        viewModelScope.launch { repo.deleteProgressPhoto(photo) }
    }

    // ==================== IMPORT / EXPORT ====================

    fun exportJsonToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = repo.buildFullJsonExport(preferences.value)
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                _statusBanner.value = "Full JSON backup exported."
            }.onFailure {
                _statusBanner.value = "JSON export failed: ${it.message}"
            }
        }
    }

    fun importJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Empty file")
                repo.restoreFromFullJson(raw)
            }.onSuccess { count ->
                BodyFlowWidgetProvider.requestWidgetUpdate(getApplication())
                _statusBanner.value = "Backup restored ($count sessions)."
            }.onFailure {
                _statusBanner.value = "JSON import failed: ${it.message}"
            }
        }
    }

    fun exportCsvToUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val csv = repo.buildCsvExport()
                getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                _statusBanner.value = "Workout logs CSV exported."
            }.onFailure {
                _statusBanner.value = "CSV export failed: ${it.message}"
            }
        }
    }

    fun importCsvFromUri(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Empty file")
                repo.importCsvWorkouts(raw)
            }.onSuccess { summary ->
                BodyFlowWidgetProvider.requestWidgetUpdate(getApplication())
                _csvImportResult.value = summary
            }.onFailure {
                _statusBanner.value = "CSV import failed: ${it.message}"
            }
        }
    }

    fun showMessage(message: String) {
        _statusBanner.value = message
    }
}
