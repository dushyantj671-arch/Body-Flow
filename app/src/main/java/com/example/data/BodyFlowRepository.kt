package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.domain.DataPortability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class BodyFlowRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val prefs: PreferencesStore
) {
    private val exerciseDao = db.exerciseDao()
    private val routineDao = db.routineDao()
    private val workoutDao = db.workoutDao()
    private val bodyDao = db.bodyTrackingDao()

    val exercises: Flow<List<ExerciseEntity>> = exerciseDao.observeAll()
    val routinesWithItems: Flow<List<RoutineWithItems>> =
        combine(routineDao.observeRoutines(), routineDao.observeAllItems()) { routines, items ->
            val grouped = items.groupBy { it.routineId }
            routines.map { r -> RoutineWithItems(r, grouped[r.id].orEmpty().sortedBy { it.orderIndex }) }
        }
    val sessionsWithSets: Flow<List<WorkoutSessionWithSets>> =
        combine(workoutDao.observeSessions(), workoutDao.observeAllSets()) { sessions, sets ->
            val grouped = sets.groupBy { it.sessionId }
            sessions.map { s -> WorkoutSessionWithSets(s, grouped[s.id].orEmpty().sortedBy { it.setIndex }) }
        }
    val bodyWeights: Flow<List<BodyWeightEntity>> = bodyDao.observeWeights()
    val progressPhotos: Flow<List<ProgressPhotoEntity>> = bodyDao.observePhotos()
    val preferences: Flow<AppPreferences> = prefs.preferencesFlow

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (exerciseDao.count() == 0) {
            exerciseDao.insertAll(ExerciseCatalog.defaultExercises)
        }
        if (routineDao.count() == 0) {
            routineDao.insertRoutines(ExerciseCatalog.defaultRoutines)
            routineDao.insertItems(ExerciseCatalog.defaultRoutineItems)
        }
    }

    suspend fun updatePreferences(transform: (AppPreferences) -> AppPreferences) {
        prefs.update(transform)
    }

    suspend fun setActiveExerciseLevel(exercise: ExerciseEntity) = withContext(Dispatchers.IO) {
        if (!exercise.isCustom) {
            exerciseDao.clearActiveInCategory(exercise.category)
        }
        exerciseDao.setActiveExercise(exercise.id)
    }

    suspend fun setExerciseMastered(exerciseId: String, mastered: Boolean) = withContext(Dispatchers.IO) {
        exerciseDao.setMastered(exerciseId, mastered)
    }

    suspend fun unlockAndSwapToNextLevel(mastered: ExerciseEntity, next: ExerciseEntity) =
        withContext(Dispatchers.IO) {
            exerciseDao.setMastered(mastered.id, true)
            exerciseDao.unlockExercise(next.id)
            exerciseDao.clearActiveInCategory(next.category)
            exerciseDao.setActiveExercise(next.id)
            routineDao.swapExerciseInRoutines(mastered.id, next.id, next.masteryTarget)
        }

    suspend fun addCustomExercise(
        name: String,
        category: ExerciseCategory,
        trackingType: TrackingType,
        masterySets: Int,
        masteryTarget: Int,
        primaryMuscles: List<MuscleGroup>,
        formCue: String,
        imageUri: Uri?
    ) = withContext(Dispatchers.IO) {
        val savedPath = imageUri?.let { saveDownscaledImageToInternal(it, "custom_exercises") }
        val entity = ExerciseEntity(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            category = category.name,
            level = 0,
            trackingType = trackingType.name,
            masterySets = masterySets.coerceIn(1, 10),
            masteryTarget = masteryTarget.coerceIn(1, 300),
            primaryMusclesCsv = primaryMuscles.ifEmpty { listOf(MuscleGroup.ABS) }.joinToString(",") { it.name },
            secondaryMusclesCsv = "",
            formCue = formCue.trim().ifBlank { "Controlled bodyweight tempo with full range of motion." },
            animationKey = "custom",
            isCustom = true,
            customImagePath = savedPath,
            isUnlocked = true,
            isMastered = false,
            isActiveLevel = false
        )
        exerciseDao.insert(entity)
    }

    suspend fun deleteCustomExercise(id: String) = withContext(Dispatchers.IO) {
        exerciseDao.deleteCustom(id)
    }

    suspend fun saveRoutine(routine: RoutineEntity, items: List<RoutineItemEntity>) =
        withContext(Dispatchers.IO) {
            routineDao.insertRoutine(routine)
            routineDao.deleteItemsForRoutine(routine.id)
            routineDao.insertItems(items.mapIndexed { idx, it -> it.copy(orderIndex = idx) })
        }

    suspend fun deleteRoutine(routineId: String) = withContext(Dispatchers.IO) {
        routineDao.deleteItemsForRoutine(routineId)
        routineDao.deleteRoutine(routineId)
    }

    suspend fun saveCompletedWorkout(
        session: WorkoutSessionEntity,
        sets: List<WorkoutSetEntity>
    ) = withContext(Dispatchers.IO) {
        workoutDao.insertSession(session)
        workoutDao.insertSets(sets)
    }

    suspend fun updateWorkoutSession(session: WorkoutSessionEntity) = withContext(Dispatchers.IO) {
        workoutDao.updateSession(session)
    }

    suspend fun updateWorkoutSet(set: WorkoutSetEntity) = withContext(Dispatchers.IO) {
        workoutDao.updateSet(set)
    }

    suspend fun deleteWorkoutSet(setId: String) = withContext(Dispatchers.IO) {
        workoutDao.deleteSet(setId)
    }

    suspend fun deleteWorkoutSession(sessionId: String) = withContext(Dispatchers.IO) {
        workoutDao.deleteSetsForSession(sessionId)
        workoutDao.deleteSession(sessionId)
    }

    suspend fun addBodyWeight(weightKg: Double, note: String) = withContext(Dispatchers.IO) {
        bodyDao.insertWeight(
            BodyWeightEntity(
                id = "bw_${UUID.randomUUID().toString().take(8)}",
                timestampMillis = System.currentTimeMillis(),
                weightKg = weightKg,
                note = note.trim()
            )
        )
    }

    suspend fun deleteBodyWeight(id: String) = withContext(Dispatchers.IO) {
        bodyDao.deleteWeight(id)
    }

    suspend fun addProgressPhoto(uri: Uri, label: String, note: String): Boolean =
        withContext(Dispatchers.IO) {
            val savedPath = saveDownscaledImageToInternal(uri, "progress_photos") ?: return@withContext false
            bodyDao.insertPhoto(
                ProgressPhotoEntity(
                    id = "photo_${UUID.randomUUID().toString().take(8)}",
                    timestampMillis = System.currentTimeMillis(),
                    filePath = savedPath,
                    label = label.trim().ifBlank { "Check-in" },
                    note = note.trim()
                )
            )
            true
        }

    suspend fun deleteProgressPhoto(photo: ProgressPhotoEntity) = withContext(Dispatchers.IO) {
        runCatching { File(photo.filePath).delete() }
        bodyDao.deletePhoto(photo.id)
    }

    private fun saveDownscaledImageToInternal(uri: Uri, folderName: String): String? {
        return runCatching {
            val dir = File(context.filesDir, folderName).apply { if (!exists()) mkdirs() }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val maxDim = 1280
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null

            val outFile = File(dir, "img_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}.jpg")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 86, fos)
            }
            bitmap.recycle()
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun buildFullJsonExport(currentPrefs: AppPreferences): String = withContext(Dispatchers.IO) {
        DataPortability.exportFullJson(
            exercises = exerciseDao.getAllSync(),
            routines = routineDao.getAllRoutinesSync(),
            routineItems = routineDao.getAllItemsSync(),
            sessions = workoutDao.getAllSessionsSync(),
            sets = workoutDao.getAllSetsSync(),
            bodyWeights = bodyDao.getAllWeightsSync(),
            preferences = currentPrefs
        )
    }

    suspend fun restoreFromFullJson(rawJson: String): Int = withContext(Dispatchers.IO) {
        val payload = DataPortability.parseFullJson(rawJson)
        if (payload.exercises.isNotEmpty()) exerciseDao.insertAll(payload.exercises)
        if (payload.routines.isNotEmpty()) routineDao.insertRoutines(payload.routines)
        if (payload.routineItems.isNotEmpty()) routineDao.insertItems(payload.routineItems)
        payload.sessions.forEach { workoutDao.insertSession(it) }
        if (payload.sets.isNotEmpty()) workoutDao.insertSets(payload.sets)
        if (payload.bodyWeights.isNotEmpty()) bodyDao.insertWeights(payload.bodyWeights)
        payload.preferences?.let { restored -> prefs.update { restored } }
        payload.sessions.size
    }

    suspend fun buildCsvExport(): String = withContext(Dispatchers.IO) {
        DataPortability.exportWorkoutsCsv(
            sessions = workoutDao.getAllSessionsSync(),
            sets = workoutDao.getAllSetsSync()
        )
    }

    suspend fun importCsvWorkouts(rawCsv: String): CsvImportSummary = withContext(Dispatchers.IO) {
        val existing = exerciseDao.getAllSync()
        val parsed = DataPortability.importExternalCsv(rawCsv, existing)
        if (parsed.newCustomExercises.isNotEmpty()) {
            exerciseDao.insertAll(parsed.newCustomExercises)
        }
        parsed.sessions.forEach { workoutDao.insertSession(it) }
        if (parsed.sets.isNotEmpty()) {
            workoutDao.insertSets(parsed.sets)
        }
        parsed.summary
    }
}
