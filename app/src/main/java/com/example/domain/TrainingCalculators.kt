package com.example.domain

import com.example.data.BodyWeightEntity
import com.example.data.DurationEstimate
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.LevelUpCandidate
import com.example.data.MuscleGroup
import com.example.data.MuscleStats
import com.example.data.RoutineItemEntity
import com.example.data.TrackingType
import com.example.data.WorkoutSessionEntity
import com.example.data.WorkoutSetEntity
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

object TrainingCalculators {

    const val TWENTY_MINUTES_SECONDS = 20 * 60

    /**
     * Resolves an item's effective exercise (if autoAdaptLevels is enabled on the routine,
     * uses the active level exercise for that category).
     */
    fun resolveExercise(
        item: RoutineItemEntity,
        autoAdaptLevels: Boolean,
        exercisesById: Map<String, ExerciseEntity>,
        activeByCategory: Map<ExerciseCategory, ExerciseEntity>
    ): ExerciseEntity? {
        if (autoAdaptLevels) {
            val cat = runCatching { ExerciseCategory.valueOf(item.categoryFallback) }.getOrNull()
            if (cat != null && activeByCategory.containsKey(cat)) {
                return activeByCategory[cat]
            }
        }
        return exercisesById[item.exerciseId]
    }

    /**
     * Applies ~35% reduction during Planned Deload Week (keeps at least 1 set & sensible reps/hold).
     */
    fun deloadSets(sets: Int, isDeload: Boolean): Int =
        if (!isDeload) sets else max(1, (sets * 0.65f).roundToInt())

    fun deloadTarget(target: Int, isDeload: Boolean): Int =
        if (!isDeload) target else max(3, (target * 0.65f).roundToInt())

    /**
     * Live Duration Estimator accounting for warm-up sets, working sets, unilateral time,
     * isometric holds, superset shared rest, and planned deload weeks.
     */
    fun estimateRoutineDuration(
        items: List<RoutineItemEntity>,
        autoAdaptLevels: Boolean,
        isDeload: Boolean,
        exercisesById: Map<String, ExerciseEntity>,
        activeByCategory: Map<ExerciseCategory, ExerciseEntity>
    ): DurationEstimate {
        if (items.isEmpty()) {
            return DurationEstimate(0, 0, 0, false)
        }
        var workSec = 0
        var restSec = 0
        val processedSupersets = mutableSetOf<String>()

        items.forEachIndexed { idx, item ->
            val ex = resolveExercise(item, autoAdaptLevels, exercisesById, activeByCategory)
            val tracking = ex?.trackingTypeEnum() ?: TrackingType.REPS
            val wSets = if (isDeload) max(0, item.warmupSets) else item.warmupSets
            val workSets = deloadSets(item.workingSets, isDeload)
            val target = deloadTarget(
                if (autoAdaptLevels && ex != null) ex.masteryTarget else item.targetValue,
                isDeload
            )

            val perSetWork = when (tracking) {
                TrackingType.REPS -> max(15, (target * 2.8f).roundToInt())
                TrackingType.UNILATERAL_REPS -> max(24, (target * 2 * 2.4f).roundToInt())
                TrackingType.HOLD_SECONDS -> max(15, target + 5)
            }
            val warmupWork = (perSetWork * 0.6f).roundToInt()

            workSec += wSets * warmupWork + workSets * perSetWork

            // Rest calculation: if part of a superset, only count shared rest once per round
            val ssGroup = item.supersetGroupId
            if (ssGroup != null) {
                if (processedSupersets.add(ssGroup)) {
                    val groupItems = items.filter { it.supersetGroupId == ssGroup }
                    val maxRounds = groupItems.maxOfOrNull { deloadSets(it.workingSets, isDeload) } ?: workSets
                    val sharedRest = groupItems.maxOfOrNull { it.restSeconds } ?: item.restSeconds
                    val totalWarmups = groupItems.sumOf { it.warmupSets }
                    restSec += totalWarmups * 25 + max(0, maxRounds - 1) * sharedRest + 15 * groupItems.size
                }
            } else {
                restSec += wSets * 25 + max(0, workSets - 1) * item.restSeconds
            }

            // Transition between exercise blocks
            if (idx < items.lastIndex) {
                val nextGroup = items[idx + 1].supersetGroupId
                val sameSuperset = ssGroup != null && ssGroup == nextGroup
                restSec += if (sameSuperset) 10 else 25
            }
        }

        val total = workSec + restSec
        return DurationEstimate(
            totalSeconds = total,
            workingSeconds = workSec,
            restSeconds = restSec,
            isOverTwentyMinutes = total > TWENTY_MINUTES_SECONDS
        )
    }

    /**
     * Computes Muscle Map Volume (7 days), Recovery (0..100%), and Untrained (14 days).
     */
    fun computeMuscleStats(
        sessions: List<WorkoutSessionEntity>,
        sets: List<WorkoutSetEntity>,
        exercisesById: Map<String, ExerciseEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Map<MuscleGroup, MuscleStats> {
        val sessionTimeById = sessions.associate { it.id to it.finishedAtMillis }
        val sevenDaysAgo = nowMillis - TimeUnit.DAYS.toMillis(7)
        val fourteenDaysAgo = nowMillis - TimeUnit.DAYS.toMillis(14)

        val volume7d = mutableMapOf<MuscleGroup, Float>()
        val lastTrainedMillis = mutableMapOf<MuscleGroup, Long>()
        val trainedIn14d = mutableSetOf<MuscleGroup>()

        for (set in sets) {
            if (set.isWarmup) continue
            val ts = sessionTimeById[set.sessionId] ?: continue
            val ex = exercisesById[set.exerciseId]
            val primary = ex?.primaryMuscles() ?: fallbackMusclesForCategory(set.category)
            val secondary = ex?.secondaryMuscles() ?: emptyList()

            for (m in primary) {
                if (ts >= sevenDaysAgo) volume7d[m] = (volume7d[m] ?: 0f) + 1f
                if (ts >= fourteenDaysAgo) trainedIn14d.add(m)
                val prev = lastTrainedMillis[m]
                if (prev == null || ts > prev) lastTrainedMillis[m] = ts
            }
            for (m in secondary) {
                if (ts >= sevenDaysAgo) volume7d[m] = (volume7d[m] ?: 0f) + 0.5f
                if (ts >= fourteenDaysAgo) trainedIn14d.add(m)
                val prev = lastTrainedMillis[m]
                if (prev == null || ts > prev) lastTrainedMillis[m] = ts
            }
        }

        return MuscleGroup.entries.associateWith { muscle ->
            val lastTs = lastTrainedMillis[muscle]
            val hoursSince = if (lastTs != null) {
                max(0, TimeUnit.MILLISECONDS.toHours(nowMillis - lastTs).toInt())
            } else null

            val recoveryPct = if (hoursSince == null) {
                100
            } else {
                val ratio = hoursSince.toFloat() / muscle.recoveryHours.toFloat()
                (ratio.coerceIn(0f, 1f) * 100f).roundToInt()
            }

            MuscleStats(
                muscle = muscle,
                setsLast7Days = volume7d[muscle] ?: 0f,
                recoveryPercent = recoveryPct,
                hoursSinceTrained = hoursSince,
                isUntrained14Days = !trainedIn14d.contains(muscle)
            )
        }
    }

    /**
     * Computes overall body muscle recovery percentage (0..100%) from per-muscle stats.
     * Prioritizes recently trained muscles when present so active fatigue is reflected accurately.
     */
    fun computeOverallRecoveryPercent(stats: Map<MuscleGroup, MuscleStats>): Int {
        if (stats.isEmpty()) return 100
        val recentlyTrained = stats.values.filter { it.hoursSinceTrained != null && it.hoursSinceTrained < 96 }
        val pool = if (recentlyTrained.isNotEmpty()) recentlyTrained else stats.values.toList()
        return pool.map { it.recoveryPercent }.average().roundToInt().coerceIn(0, 100)
    }

    private fun fallbackMusclesForCategory(categoryName: String): List<MuscleGroup> {
        return when (runCatching { ExerciseCategory.valueOf(categoryName) }.getOrNull()) {
            ExerciseCategory.PUSH -> listOf(MuscleGroup.CHEST, MuscleGroup.TRICEPS)
            ExerciseCategory.LEGS -> listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES)
            ExerciseCategory.BACK -> listOf(MuscleGroup.UPPER_BACK, MuscleGroup.GLUTES)
            ExerciseCategory.SHOULDERS -> listOf(MuscleGroup.FRONT_DELTS, MuscleGroup.SIDE_DELTS)
            ExerciseCategory.CORE -> listOf(MuscleGroup.ABS, MuscleGroup.OBLIQUES)
            else -> listOf(MuscleGroup.ABS)
        }
    }

    /**
     * Computes consecutive daily streak (today or yesterday counts to keep streak alive).
     */
    fun computeDailyStreak(
        sessions: List<WorkoutSessionEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Int {
        if (sessions.isEmpty()) return 0
        val trainedDayKeys = sessions.map { dayKey(it.startedAtMillis) }.toSet()
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        var currentKey = dayKey(cal.timeInMillis)
        if (!trainedDayKeys.contains(currentKey)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            currentKey = dayKey(cal.timeInMillis)
            if (!trainedDayKeys.contains(currentKey)) return 0
        }
        var streak = 0
        while (trainedDayKeys.contains(currentKey)) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
            currentKey = dayKey(cal.timeInMillis)
        }
        return streak
    }

    fun dayKey(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Returns map of dayOffset (0 = today, 1 = yesterday ... up to days-1) -> session count.
     */
    fun computeActivityHeatmap(
        sessions: List<WorkoutSessionEntity>,
        days: Int = 84,
        nowMillis: Long = System.currentTimeMillis()
    ): List<Pair<Int, Int>> {
        val countsByDayKey = sessions.groupingBy { dayKey(it.startedAtMillis) }.eachCount()
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val result = mutableListOf<Pair<Int, Int>>()
        for (i in 0 until days) {
            val k = dayKey(cal.timeInMillis)
            result.add(i to (countsByDayKey[k] ?: 0))
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return result.reversed()
    }

    /**
     * Computes best all-time score per exercise (reps, min(L,R) reps, or hold seconds).
     */
    fun computePersonalRecords(sets: List<WorkoutSetEntity>): Map<String, Int> {
        val best = mutableMapOf<String, Int>()
        for (s in sets) {
            if (s.isWarmup) continue
            val score = scoreForSet(s)
            if (score > (best[s.exerciseId] ?: 0)) {
                best[s.exerciseId] = score
            }
        }
        return best
    }

    fun scoreForSet(set: WorkoutSetEntity): Int {
        return when (runCatching { TrackingType.valueOf(set.trackingType) }.getOrDefault(TrackingType.REPS)) {
            TrackingType.HOLD_SECONDS -> set.holdSeconds
            TrackingType.UNILATERAL_REPS -> minOf(set.repsLeft, set.repsRight)
            TrackingType.REPS -> set.repsLeft
        }
    }

    /**
     * Evaluates completed sets from a workout to find exercises that just met their Mastery Target.
     */
    fun detectMasteryLevelUps(
        completedSets: List<WorkoutSetEntity>,
        allExercises: List<ExerciseEntity>
    ): List<LevelUpCandidate> {
        val byId = allExercises.associateBy { it.id }
        val grouped = completedSets.filter { !it.isWarmup }.groupBy { it.exerciseId }
        val candidates = mutableListOf<LevelUpCandidate>()

        for ((exId, exSets) in grouped) {
            val ex = byId[exId] ?: continue
            if (ex.isCustom || ex.isMastered) continue
            val qualifyingCount = exSets.count { set ->
                scoreForSet(set) >= ex.masteryTarget
            }
            if (qualifyingCount >= ex.masterySets) {
                val nextEx = allExercises.firstOrNull {
                    !it.isCustom && it.category == ex.category && it.level == ex.level + 1
                }
                if (nextEx != null) {
                    candidates.add(LevelUpCandidate(ex, nextEx))
                }
            }
        }
        return candidates
    }

    /**
     * Computes weekly body-weight rate of change in kg/week over recent entries.
     */
    fun computeWeeklyWeightRateKg(weights: List<BodyWeightEntity>): Double? {
        if (weights.size < 2) return null
        val sorted = weights.sortedBy { it.timestampMillis }
        val last = sorted.last()
        val windowStart = last.timestampMillis - TimeUnit.DAYS.toMillis(28)
        val recent = sorted.filter { it.timestampMillis >= windowStart }
        val pts = if (recent.size >= 2) recent else sorted.takeLast(2)
        val first = pts.first()
        val daysSpan = (last.timestampMillis - first.timestampMillis).toDouble() / TimeUnit.DAYS.toMillis(1).toDouble()
        if (daysSpan < 0.5) return null
        return ((last.weightKg - first.weightKg) / daysSpan) * 7.0
    }

    fun formatDurationMMSS(totalSeconds: Int): String {
        val safe = max(0, totalSeconds)
        val mins = safe / 60
        val secs = safe % 60
        return "%02d:%02d".format(mins, secs)
    }

    data class BodyFlowScore(
        val totalScore: Int,
        val intensityScore: Int,
        val balanceScore: Int,
        val timeFitScore: Int,
        val categoryCoverage: Map<ExerciseCategory, Float>,
        val tierLabel: String,
        val balanceTip: String
    )

    /**
     * Calculates the total 'BodyFlow' Score (0..100) of a routine session from:
     * - Intensity (50%): progression levels (L1-L6), working sets, rep/hold density, unilateral & superset factor
     * - Muscle Group Balance (40%): coverage and symmetry across Push, Legs, Back & Floor, Shoulders, Core + anterior/posterior muscles
     * - 20-Minute Session Fit (10%): rewards hitting the 12-20 min calisthenics sweet spot without spilling over
     */
    fun calculateBodyFlowScore(
        items: List<RoutineItemEntity>,
        autoAdaptLevels: Boolean,
        isDeload: Boolean,
        exercisesById: Map<String, ExerciseEntity>,
        activeByCategory: Map<ExerciseCategory, ExerciseEntity>
    ): BodyFlowScore {
        val emptyCov = ExerciseCategory.coreCategories.associateWith { 0f }
        if (items.isEmpty()) {
            return BodyFlowScore(
                totalScore = 0,
                intensityScore = 0,
                balanceScore = 0,
                timeFitScore = 0,
                categoryCoverage = emptyCov,
                tierLabel = "Empty Plan",
                balanceTip = "Drag bodyweight exercises into the drop zone to build your BodyFlow score."
            )
        }

        val duration = estimateRoutineDuration(
            items = items,
            autoAdaptLevels = autoAdaptLevels,
            isDeload = isDeload,
            exercisesById = exercisesById,
            activeByCategory = activeByCategory
        )

        var rawIntensity = 0f
        val categoryLoad = ExerciseCategory.coreCategories.associateWith { 0f }.toMutableMap()
        val muscleLoad = mutableMapOf<MuscleGroup, Float>()

        items.forEach { item ->
            val ex = resolveExercise(item, autoAdaptLevels, exercisesById, activeByCategory)
            val sets = deloadSets(item.workingSets, isDeload).toFloat()
            val baseTarget = if (autoAdaptLevels && ex != null) ex.masteryTarget else item.targetValue
            val target = deloadTarget(baseTarget, isDeload).toFloat()
            val masteryRef = (ex?.masteryTarget ?: 12).coerceAtLeast(1).toFloat()
            val effortRatio = (target / masteryRef).coerceIn(0.45f, 1.45f)

            val levelFactor = when (ex?.level ?: 3) {
                1 -> 1.00f
                2 -> 1.22f
                3 -> 1.45f
                4 -> 1.72f
                5 -> 2.02f
                6 -> 2.35f
                else -> 1.50f
            }
            val unilateralBonus = if (ex?.trackingTypeEnum() == TrackingType.UNILATERAL_REPS) 1.15f else 1.0f
            val supersetBonus = if (item.supersetGroupId != null) 1.12f else 1.0f
            val restDensityBonus = when {
                item.restSeconds <= 35 -> 1.10f
                item.restSeconds <= 50 -> 1.02f
                else -> 0.95f
            }

            rawIntensity += sets * effortRatio * levelFactor * unilateralBonus * supersetBonus * restDensityBonus

            val cat = ex?.categoryEnum()?.takeIf { it != ExerciseCategory.CUSTOM }
                ?: runCatching { ExerciseCategory.valueOf(item.categoryFallback) }.getOrNull()
                    ?.takeIf { it != ExerciseCategory.CUSTOM }
            if (cat != null) {
                categoryLoad[cat] = (categoryLoad[cat] ?: 0f) + sets
            }

            ex?.primaryMuscles()?.forEach { m ->
                muscleLoad[m] = (muscleLoad[m] ?: 0f) + sets
            }
            ex?.secondaryMuscles()?.forEach { m ->
                muscleLoad[m] = (muscleLoad[m] ?: 0f) + sets * 0.5f
            }
        }

        // Intensity score calibrated so a solid 20-min bodyweight session scores 75..98
        val intensityScore = ((rawIntensity / 24f) * 100f).roundToInt().coerceIn(8, 100)

        // Category coverage & symmetry
        val totalCatSets = categoryLoad.values.sum().coerceAtLeast(1f)
        val coveredCategories = categoryLoad.values.count { it > 0.1f }
        val coverageRatio = coveredCategories / 5f

        // Compute normalized evenness across covered + total categories
        val idealShare = 1f / 5f
        val deviationSum = categoryLoad.values.sumOf { ((it / totalCatSets) - idealShare).let { d -> kotlin.math.abs(d).toDouble() } }.toFloat()
        val symmetryRatio = (1f - (deviationSum / 1.6f)).coerceIn(0f, 1f)

        // Anterior vs posterior muscle bonus
        val pushLoad = (muscleLoad[MuscleGroup.CHEST] ?: 0f) + (muscleLoad[MuscleGroup.FRONT_DELTS] ?: 0f)
        val pullBackLoad = (muscleLoad[MuscleGroup.UPPER_BACK] ?: 0f) + (muscleLoad[MuscleGroup.LATS] ?: 0f) + (muscleLoad[MuscleGroup.GLUTES] ?: 0f)
        val postBalanceBonus = if (pushLoad > 0f && pullBackLoad > 0f) {
            (minOf(pushLoad, pullBackLoad) / maxOf(pushLoad, pullBackLoad)).coerceIn(0f, 1f) * 14f
        } else 0f

        val balanceScore = ((coverageRatio * 52f) + (symmetryRatio * 34f) + postBalanceBonus)
            .roundToInt()
            .coerceIn(10, 100)

        // 20-Minute Session Fit score
        val secs = duration.totalSeconds
        val timeFitScore = when {
            secs in 720..1200 -> 100
            secs in 420 until 720 -> (65 + ((secs - 420) / 300f) * 35f).roundToInt()
            secs < 420 -> ((secs / 420f) * 65f).roundToInt().coerceAtLeast(15)
            else -> (100 - ((secs - 1200) / 30f) * 5f).roundToInt().coerceIn(35, 95)
        }

        val totalScore = (intensityScore * 0.50f + balanceScore * 0.40f + timeFitScore * 0.10f)
            .roundToInt()
            .coerceIn(0, 100)

        val maxCat = categoryLoad.values.maxOrNull()?.coerceAtLeast(1f) ?: 1f
        val normalizedCoverage = categoryLoad.mapValues { (_, v) ->
            if (v <= 0f) 0f else (v / maxCat).coerceIn(0.2f, 1f)
        }

        val tierLabel = when {
            totalScore >= 86 -> "Peak BodyFlow"
            totalScore >= 72 -> "Balanced Flow"
            totalScore >= 55 -> "Focused Burn"
            totalScore >= 35 -> "Skill Builder"
            else -> "Light Flow"
        }

        val missingCategories = ExerciseCategory.coreCategories.filter { (categoryLoad[it] ?: 0f) <= 0.1f }
        val balanceTip = when {
            duration.isOverTwentyMinutes -> "Over 20:00 — pair two exercises into a Superset or trim a set to boost Flow."
            missingCategories.isEmpty() && balanceScore >= 85 -> "All 5 zero-equipment pillars balanced — prime 20-minute session!"
            missingCategories.contains(ExerciseCategory.BACK) && (categoryLoad[ExerciseCategory.PUSH] ?: 0f) > 0f ->
                "Add a Back & Floor move to balance your Push volume and boost Muscle Balance."
            missingCategories.contains(ExerciseCategory.LEGS) ->
                "Drop in a Legs progression for lower-body balance and higher BodyFlow."
            missingCategories.contains(ExerciseCategory.CORE) ->
                "Add a Core hold or dynamic move to lock in full-body stability."
            missingCategories.contains(ExerciseCategory.SHOULDERS) ->
                "Include a Shoulders progression for overhead control and higher balance."
            missingCategories.contains(ExerciseCategory.PUSH) ->
                "Add a Push progression to round out upper-body strength."
            intensityScore < 65 ->
                "Raise a progression level or pair a Superset to increase session intensity."
            else -> "Strong balance and intensity — drag to reorder your ideal flow."
        }

        return BodyFlowScore(
            totalScore = totalScore,
            intensityScore = intensityScore,
            balanceScore = balanceScore,
            timeFitScore = timeFitScore,
            categoryCoverage = normalizedCoverage,
            tierLabel = tierLabel,
            balanceTip = balanceTip
        )
    }
}
