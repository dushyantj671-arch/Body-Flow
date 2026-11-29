package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY isCustom ASC, category ASC, level ASC, name ASC")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises")
    suspend fun getAllSync(): List<ExerciseEntity>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ExerciseEntity)

    @Update
    suspend fun update(item: ExerciseEntity)

    @Query("UPDATE exercises SET isActiveLevel = 0 WHERE category = :category AND isCustom = 0")
    suspend fun clearActiveInCategory(category: String)

    @Query("UPDATE exercises SET isActiveLevel = 1, isUnlocked = 1 WHERE id = :exerciseId")
    suspend fun setActiveExercise(exerciseId: String)

    @Query("UPDATE exercises SET isMastered = :mastered WHERE id = :exerciseId")
    suspend fun setMastered(exerciseId: String, mastered: Boolean)

    @Query("UPDATE exercises SET isUnlocked = 1 WHERE id = :exerciseId")
    suspend fun unlockExercise(exerciseId: String)

    @Query("DELETE FROM exercises WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: String)
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY sortOrder ASC, name ASC")
    fun observeRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routine_items ORDER BY orderIndex ASC")
    fun observeAllItems(): Flow<List<RoutineItemEntity>>

    @Query("SELECT * FROM routines ORDER BY sortOrder ASC")
    suspend fun getAllRoutinesSync(): List<RoutineEntity>

    @Query("SELECT * FROM routine_items ORDER BY orderIndex ASC")
    suspend fun getAllItemsSync(): List<RoutineItemEntity>

    @Query("SELECT COUNT(*) FROM routines")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(routines: List<RoutineEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<RoutineItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: RoutineItemEntity)

    @Query("DELETE FROM routine_items WHERE routineId = :routineId")
    suspend fun deleteItemsForRoutine(routineId: String)

    @Query("DELETE FROM routine_items WHERE id = :itemId")
    suspend fun deleteItem(itemId: String)

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: String)

    @Query("UPDATE routine_items SET exerciseId = :newExerciseId, targetValue = :newTarget WHERE exerciseId = :oldExerciseId")
    suspend fun swapExerciseInRoutines(oldExerciseId: String, newExerciseId: String, newTarget: Int)
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_sessions ORDER BY startedAtMillis DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY setIndex ASC")
    fun observeAllSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY startedAtMillis DESC")
    suspend fun getAllSessionsSync(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_sets ORDER BY setIndex ASC")
    suspend fun getAllSetsSync(): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Update
    suspend fun updateSet(set: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE sessionId = :sessionId")
    suspend fun deleteSetsForSession(sessionId: String)

    @Query("DELETE FROM workout_sets WHERE id = :setId")
    suspend fun deleteSet(setId: String)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: String)
}

@Dao
interface BodyTrackingDao {
    @Query("SELECT * FROM body_weights ORDER BY timestampMillis ASC")
    fun observeWeights(): Flow<List<BodyWeightEntity>>

    @Query("SELECT * FROM body_weights ORDER BY timestampMillis ASC")
    suspend fun getAllWeightsSync(): List<BodyWeightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(weight: BodyWeightEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeights(weights: List<BodyWeightEntity>)

    @Query("DELETE FROM body_weights WHERE id = :id")
    suspend fun deleteWeight(id: String)

    @Query("SELECT * FROM progress_photos ORDER BY timestampMillis DESC")
    fun observePhotos(): Flow<List<ProgressPhotoEntity>>

    @Query("SELECT * FROM progress_photos ORDER BY timestampMillis DESC")
    suspend fun getAllPhotosSync(): List<ProgressPhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: ProgressPhotoEntity)

    @Query("DELETE FROM progress_photos WHERE id = :id")
    suspend fun deletePhoto(id: String)
}
