package com.example.data

enum class ExerciseCategory(val order: Int) {
    PUSH(0),
    LEGS(1),
    BACK(2),
    SHOULDERS(3),
    CORE(4),
    CUSTOM(5);

    companion object {
        val coreCategories = listOf(PUSH, LEGS, BACK, SHOULDERS, CORE)
    }
}

enum class TrackingType {
    REPS,
    UNILATERAL_REPS,
    HOLD_SECONDS
}

enum class FormQuality {
    CLEAN,
    GRIND,
    BREAKDOWN
}

enum class MuscleGroup(val isFront: Boolean, val isBack: Boolean, val recoveryHours: Int) {
    CHEST(true, false, 48),
    FRONT_DELTS(true, false, 42),
    SIDE_DELTS(true, true, 36),
    TRICEPS(true, true, 42),
    UPPER_BACK(false, true, 48),
    LATS(false, true, 54),
    LOWER_BACK(false, true, 60),
    GLUTES(false, true, 54),
    QUADS(true, false, 60),
    HAMSTRINGS(false, true, 60),
    CALVES(true, true, 36),
    ABS(true, false, 36),
    OBLIQUES(true, false, 36),
    HIP_FLEXORS(true, false, 36),
    FOREARMS(true, true, 30)
}

enum class MuscleMapMode {
    VOLUME,
    RECOVERY,
    UNTRAINED
}

enum class AppTab {
    HOME,
    PROGRESSIONS,
    WORKOUT,
    PROGRESS,
    SETTINGS
}

data class AppPreferences(
    val darkMode: Boolean = true,
    val languageCode: String = "en",
    val moduleBodyWeight: Boolean = true,
    val moduleProgressPhotos: Boolean = true,
    val moduleMuscleMap: Boolean = true,
    val moduleFormQuality: Boolean = true,
    val moduleDeloads: Boolean = true,
    val keepScreenOn: Boolean = true,
    val defaultRestSeconds: Int = 45,
    val restAudioBeep: Boolean = true,
    val restScreenFlash: Boolean = true,
    val deloadWeekActive: Boolean = false,
    val weightUnitKg: Boolean = true,
    val goalWeightKg: Double? = null,
    val activeRoutineId: String = "routine_full_body",
    val rotationDayIndex: Int = 0 // 0=A (Push), 1=B (Legs), 2=C (Core)
)

data class ActiveSetEntry(
    val localId: String,
    val isWarmup: Boolean = false,
    val targetValue: Int = 10,
    val repsLeft: Int = 10,
    val repsRight: Int = 10,
    val syncLeftRight: Boolean = true,
    val holdSeconds: Int = 0,
    val completed: Boolean = false,
    val formQuality: FormQuality = FormQuality.CLEAN,
    val isPr: Boolean = false
)

data class ActiveExerciseBlock(
    val blockId: String,
    val exerciseId: String,
    val supersetGroupId: String? = null,
    val restSeconds: Int = 45,
    val sets: List<ActiveSetEntry> = emptyList()
)

data class HoldTimerState(
    val blockId: String,
    val setLocalId: String,
    val elapsedSeconds: Int = 0,
    val isRunning: Boolean = false
)

data class RestTimerState(
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 45,
    val isRunning: Boolean = false
)

data class ActiveWorkoutState(
    val isActive: Boolean = false,
    val routineId: String = "",
    val routineName: String = "",
    val isDeload: Boolean = false,
    val startedAtMillis: Long = 0L,
    val elapsedSeconds: Int = 0,
    val blocks: List<ActiveExerciseBlock> = emptyList(),
    val holdTimer: HoldTimerState? = null,
    val restTimer: RestTimerState? = null,
    val notes: String = ""
)

data class LevelUpCandidate(
    val masteredExercise: ExerciseEntity,
    val nextExercise: ExerciseEntity
)

data class MuscleStats(
    val muscle: MuscleGroup,
    val setsLast7Days: Float,
    val recoveryPercent: Int,
    val hoursSinceTrained: Int?,
    val isUntrained14Days: Boolean
)

data class DurationEstimate(
    val totalSeconds: Int,
    val workingSeconds: Int,
    val restSeconds: Int,
    val isOverTwentyMinutes: Boolean
)

data class RoutineWithItems(
    val routine: RoutineEntity,
    val items: List<RoutineItemEntity>
)

data class WorkoutSessionWithSets(
    val session: WorkoutSessionEntity,
    val sets: List<WorkoutSetEntity>
)

data class CsvImportSummary(
    val detectedFormat: String,
    val sessionsImported: Int,
    val setsImported: Int,
    val customExercisesCreated: Int
)
