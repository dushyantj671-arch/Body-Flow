package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // ExerciseCategory.name
    val level: Int, // 1..6 (0 for custom)
    val trackingType: String, // TrackingType.name
    val masterySets: Int,
    val masteryTarget: Int, // reps or seconds
    val primaryMusclesCsv: String, // comma-separated MuscleGroup.name
    val secondaryMusclesCsv: String,
    val formCue: String,
    val animationKey: String,
    val isCustom: Boolean = false,
    val customImagePath: String? = null,
    val isUnlocked: Boolean = true,
    val isMastered: Boolean = false,
    val isActiveLevel: Boolean = false
) {
    fun categoryEnum(): ExerciseCategory =
        runCatching { ExerciseCategory.valueOf(category) }.getOrDefault(ExerciseCategory.CUSTOM)

    fun trackingTypeEnum(): TrackingType =
        runCatching { TrackingType.valueOf(trackingType) }.getOrDefault(TrackingType.REPS)

    fun primaryMuscles(): List<MuscleGroup> =
        primaryMusclesCsv.split(",").mapNotNull { runCatching { MuscleGroup.valueOf(it.trim()) }.getOrNull() }

    fun secondaryMuscles(): List<MuscleGroup> =
        secondaryMusclesCsv.split(",").mapNotNull { runCatching { MuscleGroup.valueOf(it.trim()) }.getOrNull() }
}

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val autoAdaptLevels: Boolean = false,
    val rotationGroup: String? = null, // "ABC" for Push/Legs/Core rotation
    val rotationDay: Int = 0, // 0=A, 1=B, 2=C
    val isStarter: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "routine_items")
data class RoutineItemEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val exerciseId: String,
    val categoryFallback: String, // used when autoAdaptLevels == true
    val orderIndex: Int,
    val warmupSets: Int = 0,
    val workingSets: Int = 3,
    val targetValue: Int = 10, // reps or seconds
    val restSeconds: Int = 45,
    val supersetGroupId: String? = null
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val routineName: String,
    val startedAtMillis: Long,
    val finishedAtMillis: Long,
    val durationSeconds: Int,
    val isDeload: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "workout_sets")
data class WorkoutSetEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String,
    val category: String,
    val level: Int,
    val trackingType: String,
    val setIndex: Int,
    val isWarmup: Boolean = false,
    val repsLeft: Int = 0,
    val repsRight: Int = 0,
    val holdSeconds: Int = 0,
    val formQuality: String = FormQuality.CLEAN.name,
    val isPr: Boolean = false
)

@Entity(tableName = "body_weights")
data class BodyWeightEntity(
    @PrimaryKey val id: String,
    val timestampMillis: Long,
    val weightKg: Double,
    val note: String = ""
)

@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey val id: String,
    val timestampMillis: Long,
    val filePath: String,
    val label: String = "",
    val note: String = ""
)
