package com.example.domain

import com.example.data.AppPreferences
import com.example.data.BodyWeightEntity
import com.example.data.CsvImportSummary
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.FormQuality
import com.example.data.RoutineEntity
import com.example.data.RoutineItemEntity
import com.example.data.TrackingType
import com.example.data.WorkoutSessionEntity
import com.example.data.WorkoutSetEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class FullBackupPayload(
    val exercises: List<ExerciseEntity>,
    val routines: List<RoutineEntity>,
    val routineItems: List<RoutineItemEntity>,
    val sessions: List<WorkoutSessionEntity>,
    val sets: List<WorkoutSetEntity>,
    val bodyWeights: List<BodyWeightEntity>,
    val preferences: AppPreferences?
)

data class ParsedCsvResult(
    val summary: CsvImportSummary,
    val newCustomExercises: List<ExerciseEntity>,
    val sessions: List<WorkoutSessionEntity>,
    val sets: List<WorkoutSetEntity>
)

object DataPortability {

    fun exportFullJson(
        exercises: List<ExerciseEntity>,
        routines: List<RoutineEntity>,
        routineItems: List<RoutineItemEntity>,
        sessions: List<WorkoutSessionEntity>,
        sets: List<WorkoutSetEntity>,
        bodyWeights: List<BodyWeightEntity>,
        preferences: AppPreferences
    ): String {
        val root = JSONObject()
        root.put("app", "BodyFlow")
        root.put("schemaVersion", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val prefObj = JSONObject().apply {
            put("darkMode", preferences.darkMode)
            put("languageCode", preferences.languageCode)
            put("moduleBodyWeight", preferences.moduleBodyWeight)
            put("moduleProgressPhotos", preferences.moduleProgressPhotos)
            put("moduleMuscleMap", preferences.moduleMuscleMap)
            put("moduleFormQuality", preferences.moduleFormQuality)
            put("moduleDeloads", preferences.moduleDeloads)
            put("keepScreenOn", preferences.keepScreenOn)
            put("defaultRestSeconds", preferences.defaultRestSeconds)
            put("restAudioBeep", preferences.restAudioBeep)
            put("restScreenFlash", preferences.restScreenFlash)
            put("deloadWeekActive", preferences.deloadWeekActive)
            put("weightUnitKg", preferences.weightUnitKg)
            if (preferences.goalWeightKg != null) put("goalWeightKg", preferences.goalWeightKg)
            put("activeRoutineId", preferences.activeRoutineId)
            put("rotationDayIndex", preferences.rotationDayIndex)
        }
        root.put("preferences", prefObj)

        val exArr = JSONArray()
        exercises.forEach { e ->
            exArr.put(JSONObject().apply {
                put("id", e.id)
                put("name", e.name)
                put("category", e.category)
                put("level", e.level)
                put("trackingType", e.trackingType)
                put("masterySets", e.masterySets)
                put("masteryTarget", e.masteryTarget)
                put("primaryMusclesCsv", e.primaryMusclesCsv)
                put("secondaryMusclesCsv", e.secondaryMusclesCsv)
                put("formCue", e.formCue)
                put("animationKey", e.animationKey)
                put("isCustom", e.isCustom)
                put("isUnlocked", e.isUnlocked)
                put("isMastered", e.isMastered)
                put("isActiveLevel", e.isActiveLevel)
            })
        }
        root.put("exercises", exArr)

        val rArr = JSONArray()
        routines.forEach { r ->
            rArr.put(JSONObject().apply {
                put("id", r.id)
                put("name", r.name)
                put("description", r.description)
                put("autoAdaptLevels", r.autoAdaptLevels)
                put("rotationGroup", r.rotationGroup ?: JSONObject.NULL)
                put("rotationDay", r.rotationDay)
                put("isStarter", r.isStarter)
                put("sortOrder", r.sortOrder)
            })
        }
        root.put("routines", rArr)

        val riArr = JSONArray()
        routineItems.forEach { ri ->
            riArr.put(JSONObject().apply {
                put("id", ri.id)
                put("routineId", ri.routineId)
                put("exerciseId", ri.exerciseId)
                put("categoryFallback", ri.categoryFallback)
                put("orderIndex", ri.orderIndex)
                put("warmupSets", ri.warmupSets)
                put("workingSets", ri.workingSets)
                put("targetValue", ri.targetValue)
                put("restSeconds", ri.restSeconds)
                put("supersetGroupId", ri.supersetGroupId ?: JSONObject.NULL)
            })
        }
        root.put("routineItems", riArr)

        val sArr = JSONArray()
        sessions.forEach { s ->
            sArr.put(JSONObject().apply {
                put("id", s.id)
                put("routineId", s.routineId)
                put("routineName", s.routineName)
                put("startedAtMillis", s.startedAtMillis)
                put("finishedAtMillis", s.finishedAtMillis)
                put("durationSeconds", s.durationSeconds)
                put("isDeload", s.isDeload)
                put("notes", s.notes)
            })
        }
        root.put("sessions", sArr)

        val setArr = JSONArray()
        sets.forEach { st ->
            setArr.put(JSONObject().apply {
                put("id", st.id)
                put("sessionId", st.sessionId)
                put("exerciseId", st.exerciseId)
                put("exerciseName", st.exerciseName)
                put("category", st.category)
                put("level", st.level)
                put("trackingType", st.trackingType)
                put("setIndex", st.setIndex)
                put("isWarmup", st.isWarmup)
                put("repsLeft", st.repsLeft)
                put("repsRight", st.repsRight)
                put("holdSeconds", st.holdSeconds)
                put("formQuality", st.formQuality)
                put("isPr", st.isPr)
            })
        }
        root.put("sets", setArr)

        val bwArr = JSONArray()
        bodyWeights.forEach { bw ->
            bwArr.put(JSONObject().apply {
                put("id", bw.id)
                put("timestampMillis", bw.timestampMillis)
                put("weightKg", bw.weightKg)
                put("note", bw.note)
            })
        }
        root.put("bodyWeights", bwArr)

        return root.toString(2)
    }

    fun parseFullJson(rawJson: String): FullBackupPayload {
        val root = JSONObject(rawJson)

        val exercises = mutableListOf<ExerciseEntity>()
        root.optJSONArray("exercises")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                exercises.add(
                    ExerciseEntity(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        category = o.optString("category", ExerciseCategory.CUSTOM.name),
                        level = o.optInt("level", 0),
                        trackingType = o.optString("trackingType", TrackingType.REPS.name),
                        masterySets = o.optInt("masterySets", 3),
                        masteryTarget = o.optInt("masteryTarget", 10),
                        primaryMusclesCsv = o.optString("primaryMusclesCsv", "ABS"),
                        secondaryMusclesCsv = o.optString("secondaryMusclesCsv", ""),
                        formCue = o.optString("formCue", ""),
                        animationKey = o.optString("animationKey", "custom"),
                        isCustom = o.optBoolean("isCustom", false),
                        isUnlocked = o.optBoolean("isUnlocked", true),
                        isMastered = o.optBoolean("isMastered", false),
                        isActiveLevel = o.optBoolean("isActiveLevel", false)
                    )
                )
            }
        }

        val routines = mutableListOf<RoutineEntity>()
        root.optJSONArray("routines")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                routines.add(
                    RoutineEntity(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        description = o.optString("description", ""),
                        autoAdaptLevels = o.optBoolean("autoAdaptLevels", false),
                        rotationGroup = if (o.isNull("rotationGroup")) null else o.optString("rotationGroup"),
                        rotationDay = o.optInt("rotationDay", 0),
                        isStarter = o.optBoolean("isStarter", false),
                        sortOrder = o.optInt("sortOrder", i)
                    )
                )
            }
        }

        val routineItems = mutableListOf<RoutineItemEntity>()
        root.optJSONArray("routineItems")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                routineItems.add(
                    RoutineItemEntity(
                        id = o.getString("id"),
                        routineId = o.getString("routineId"),
                        exerciseId = o.getString("exerciseId"),
                        categoryFallback = o.optString("categoryFallback", ExerciseCategory.PUSH.name),
                        orderIndex = o.optInt("orderIndex", i),
                        warmupSets = o.optInt("warmupSets", 0),
                        workingSets = o.optInt("workingSets", 3),
                        targetValue = o.optInt("targetValue", 10),
                        restSeconds = o.optInt("restSeconds", 45),
                        supersetGroupId = if (o.isNull("supersetGroupId")) null else o.optString("supersetGroupId")
                    )
                )
            }
        }

        val sessions = mutableListOf<WorkoutSessionEntity>()
        root.optJSONArray("sessions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                sessions.add(
                    WorkoutSessionEntity(
                        id = o.getString("id"),
                        routineId = o.optString("routineId", ""),
                        routineName = o.optString("routineName", "Workout"),
                        startedAtMillis = o.optLong("startedAtMillis", System.currentTimeMillis()),
                        finishedAtMillis = o.optLong("finishedAtMillis", System.currentTimeMillis()),
                        durationSeconds = o.optInt("durationSeconds", 1200),
                        isDeload = o.optBoolean("isDeload", false),
                        notes = o.optString("notes", "")
                    )
                )
            }
        }

        val sets = mutableListOf<WorkoutSetEntity>()
        root.optJSONArray("sets")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                sets.add(
                    WorkoutSetEntity(
                        id = o.getString("id"),
                        sessionId = o.getString("sessionId"),
                        exerciseId = o.getString("exerciseId"),
                        exerciseName = o.optString("exerciseName", ""),
                        category = o.optString("category", ExerciseCategory.CUSTOM.name),
                        level = o.optInt("level", 0),
                        trackingType = o.optString("trackingType", TrackingType.REPS.name),
                        setIndex = o.optInt("setIndex", 0),
                        isWarmup = o.optBoolean("isWarmup", false),
                        repsLeft = o.optInt("repsLeft", 0),
                        repsRight = o.optInt("repsRight", 0),
                        holdSeconds = o.optInt("holdSeconds", 0),
                        formQuality = o.optString("formQuality", FormQuality.CLEAN.name),
                        isPr = o.optBoolean("isPr", false)
                    )
                )
            }
        }

        val bodyWeights = mutableListOf<BodyWeightEntity>()
        root.optJSONArray("bodyWeights")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                bodyWeights.add(
                    BodyWeightEntity(
                        id = o.getString("id"),
                        timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
                        weightKg = o.optDouble("weightKg", 70.0),
                        note = o.optString("note", "")
                    )
                )
            }
        }

        val prefs = root.optJSONObject("preferences")?.let { p ->
            AppPreferences(
                darkMode = p.optBoolean("darkMode", true),
                languageCode = p.optString("languageCode", "en"),
                moduleBodyWeight = p.optBoolean("moduleBodyWeight", true),
                moduleProgressPhotos = p.optBoolean("moduleProgressPhotos", true),
                moduleMuscleMap = p.optBoolean("moduleMuscleMap", true),
                moduleFormQuality = p.optBoolean("moduleFormQuality", true),
                moduleDeloads = p.optBoolean("moduleDeloads", true),
                keepScreenOn = p.optBoolean("keepScreenOn", true),
                defaultRestSeconds = p.optInt("defaultRestSeconds", 45),
                restAudioBeep = p.optBoolean("restAudioBeep", true),
                restScreenFlash = p.optBoolean("restScreenFlash", true),
                deloadWeekActive = p.optBoolean("deloadWeekActive", false),
                weightUnitKg = p.optBoolean("weightUnitKg", true),
                goalWeightKg = if (p.has("goalWeightKg") && !p.isNull("goalWeightKg")) p.optDouble("goalWeightKg") else null,
                activeRoutineId = p.optString("activeRoutineId", "routine_full_body"),
                rotationDayIndex = p.optInt("rotationDayIndex", 0)
            )
        }

        return FullBackupPayload(exercises, routines, routineItems, sessions, sets, bodyWeights, prefs)
    }

    fun exportWorkoutsCsv(
        sessions: List<WorkoutSessionEntity>,
        sets: List<WorkoutSetEntity>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Workout Name,Duration (s),Deload,Exercise Name,Category,Level,Set Index,Warmup,Reps Left,Reps Right,Hold Seconds,Form Quality,PR")
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val sessionsById = sessions.associateBy { it.id }

        for (st in sets) {
            val session = sessionsById[st.sessionId] ?: continue
            val dateStr = fmt.format(Date(session.startedAtMillis))
            sb.appendLine(
                listOf(
                    csvEscape(dateStr),
                    csvEscape(session.routineName),
                    session.durationSeconds.toString(),
                    session.isDeload.toString(),
                    csvEscape(st.exerciseName),
                    csvEscape(st.category),
                    st.level.toString(),
                    (st.setIndex + 1).toString(),
                    st.isWarmup.toString(),
                    st.repsLeft.toString(),
                    st.repsRight.toString(),
                    st.holdSeconds.toString(),
                    csvEscape(st.formQuality),
                    st.isPr.toString()
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    /**
     * Parses CSV workout exports from Strong, Hevy, FitNotes, or BodyFlow CSV format.
     */
    fun importExternalCsv(
        rawCsv: String,
        existingExercises: List<ExerciseEntity>
    ): ParsedCsvResult {
        val lines = rawCsv.lines().filter { it.isNotBlank() }
        if (lines.size < 2) {
            return ParsedCsvResult(CsvImportSummary("Unknown", 0, 0, 0), emptyList(), emptyList(), emptyList())
        }

        val delimiter = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
        val headers = parseCsvLine(lines.first(), delimiter).map { it.trim().lowercase(Locale.US) }

        val format = when {
            headers.any { it.contains("exercise_title") || it.contains("start_time") } -> "Hevy"
            headers.any { it == "workout name" || it == "set order" } -> "Strong"
            headers.any { it == "exercise" } && headers.any { it == "category" } -> "FitNotes"
            headers.any { it == "reps left" && it == "hold seconds" } -> "BodyFlow"
            else -> "Generic CSV"
        }

        fun col(vararg names: String): Int = headers.indexOfFirst { h -> names.any { h == it || h.contains(it) } }

        val dateIdx = col("date", "start_time", "start time")
        val workoutIdx = col("workout name", "title", "routine")
        val exerciseIdx = col("exercise name", "exercise_title", "exercise")
        val categoryIdx = col("category")
        val repsIdx = col("reps left", "reps")
        val repsRightIdx = col("reps right")
        val secondsIdx = col("hold seconds", "duration_seconds", "seconds", "time")
        val setOrderIdx = col("set order", "set_index", "set index", "set_type")

        val catalogByNormalized = existingExercises.associateBy { normalizeName(it.name) }.toMutableMap()
        val createdCustom = mutableListOf<ExerciseEntity>()

        data class RowRecord(
            val dateMillis: Long,
            val workoutName: String,
            val exercise: ExerciseEntity,
            val repsL: Int,
            val repsR: Int,
            val holdSec: Int,
            val isWarmup: Boolean
        )

        val rows = mutableListOf<RowRecord>()

        for (i in 1 until lines.size) {
            val cols = parseCsvLine(lines[i], delimiter)
            if (cols.isEmpty()) continue
            val rawExName = cols.getOrNull(exerciseIdx)?.trim().orEmpty()
            if (rawExName.isBlank()) continue

            val rawDate = cols.getOrNull(dateIdx)?.trim().orEmpty()
            val millis = parseFlexibleDate(rawDate)
            val workoutName = cols.getOrNull(workoutIdx)?.trim().takeUnless { it.isNullOrBlank() } ?: "$format Import"
            val repsL = cols.getOrNull(repsIdx)?.trim()?.toDoubleOrNull()?.toInt() ?: 0
            val repsR = cols.getOrNull(repsRightIdx)?.trim()?.toDoubleOrNull()?.toInt() ?: repsL
            val holdSec = parseDurationSeconds(cols.getOrNull(secondsIdx)?.trim().orEmpty())
            val setMeta = cols.getOrNull(setOrderIdx)?.trim()?.lowercase(Locale.US).orEmpty()
            val isWarmup = setMeta == "w" || setMeta.contains("warm")

            if (repsL <= 0 && holdSec <= 0) continue

            val matched = matchOrCreateBodyweightExercise(
                rawName = rawExName,
                rawCategory = cols.getOrNull(categoryIdx)?.trim().orEmpty(),
                isHold = holdSec > 0 && repsL == 0,
                catalogByNormalized = catalogByNormalized,
                createdCustom = createdCustom
            )

            rows.add(RowRecord(millis, workoutName, matched, repsL, repsR, holdSec, isWarmup))
        }

        // Group rows by (day + workoutName) into sessions
        val grouped = rows.groupBy { "${TrainingCalculators.dayKey(it.dateMillis)}|${it.workoutName}" }
        val sessions = mutableListOf<WorkoutSessionEntity>()
        val sets = mutableListOf<WorkoutSetEntity>()

        for ((_, groupRows) in grouped) {
            val first = groupRows.first()
            val sessionId = "imp_${UUID.randomUUID().toString().take(8)}"
            val estDuration = (groupRows.size * 70).coerceIn(300, 3600)
            sessions.add(
                WorkoutSessionEntity(
                    id = sessionId,
                    routineId = "imported",
                    routineName = first.workoutName,
                    startedAtMillis = first.dateMillis,
                    finishedAtMillis = first.dateMillis + estDuration * 1000L,
                    durationSeconds = estDuration,
                    isDeload = false,
                    notes = "Imported from $format"
                )
            )
            groupRows.forEachIndexed { idx, r ->
                sets.add(
                    WorkoutSetEntity(
                        id = "impset_${UUID.randomUUID().toString().take(10)}",
                        sessionId = sessionId,
                        exerciseId = r.exercise.id,
                        exerciseName = r.exercise.name,
                        category = r.exercise.category,
                        level = r.exercise.level,
                        trackingType = r.exercise.trackingType,
                        setIndex = idx,
                        isWarmup = r.isWarmup,
                        repsLeft = r.repsL,
                        repsRight = r.repsR,
                        holdSeconds = r.holdSec,
                        formQuality = FormQuality.CLEAN.name,
                        isPr = false
                    )
                )
            }
        }

        return ParsedCsvResult(
            summary = CsvImportSummary(
                detectedFormat = format,
                sessionsImported = sessions.size,
                setsImported = sets.size,
                customExercisesCreated = createdCustom.size
            ),
            newCustomExercises = createdCustom,
            sessions = sessions,
            sets = sets
        )
    }

    private fun matchOrCreateBodyweightExercise(
        rawName: String,
        rawCategory: String,
        isHold: Boolean,
        catalogByNormalized: MutableMap<String, ExerciseEntity>,
        createdCustom: MutableList<ExerciseEntity>
    ): ExerciseEntity {
        val norm = normalizeName(rawName)
        catalogByNormalized[norm]?.let { return it }

        // Fuzzy alias mapping to built-in 30 progressions
        val aliasId = when {
            norm.contains("wallpushup") -> "push_l1"
            norm.contains("inclinepushup") -> "push_l2"
            norm.contains("kneepushup") -> "push_l3"
            norm.contains("diamondpushup") -> "push_l5"
            norm.contains("archerpushup") || norm.contains("pseudoplanche") -> "push_l6"
            norm.contains("pushup") -> "push_l4"
            norm.contains("pistolsquat") -> "legs_l6"
            norm.contains("shrimpsquat") -> "legs_l5"
            norm.contains("splitsquat") -> "legs_l4"
            norm.contains("reverselunge") || norm.contains("lunge") -> "legs_l3"
            norm.contains("assistedsquat") -> "legs_l1"
            norm.contains("squat") -> "legs_l2"
            norm.contains("singlelegglutebridge") -> "back_l4"
            norm.contains("glutebridge") || norm.contains("hipbridge") -> "back_l1"
            norm.contains("superman") -> "back_l2"
            norm.contains("snowangel") -> "back_l3"
            norm.contains("ytw") -> "back_l5"
            norm.contains("bridgehold") || norm.contains("floorpull") -> "back_l6"
            norm.contains("handstandpushup") || norm.contains("hspu") -> "shoulders_l6"
            norm.contains("shouldertap") -> "shoulders_l5"
            norm.contains("handstand") -> "shoulders_l4"
            norm.contains("elevatedpike") -> "shoulders_l3"
            norm.contains("pikepushup") -> "shoulders_l2"
            norm.contains("pikehold") -> "shoulders_l1"
            norm.contains("deadbug") -> "core_l1"
            norm.contains("plank") -> "core_l2"
            norm.contains("hollow") -> "core_l3"
            norm.contains("legraise") -> "core_l4"
            norm.contains("vup") -> "core_l5"
            norm.contains("lsit") || norm.contains("tuckplanche") -> "core_l6"
            else -> null
        }

        if (aliasId != null) {
            catalogByNormalized.values.firstOrNull { it.id == aliasId }?.let { return it }
        }

        val inferredCat = when {
            rawCategory.contains("chest", true) || rawCategory.contains("push", true) -> ExerciseCategory.PUSH
            rawCategory.contains("leg", true) || rawCategory.contains("quad", true) -> ExerciseCategory.LEGS
            rawCategory.contains("back", true) || rawCategory.contains("glute", true) -> ExerciseCategory.BACK
            rawCategory.contains("shoulder", true) -> ExerciseCategory.SHOULDERS
            rawCategory.contains("abs", true) || rawCategory.contains("core", true) -> ExerciseCategory.CORE
            else -> ExerciseCategory.CUSTOM
        }

        val custom = ExerciseEntity(
            id = "custom_imp_${UUID.randomUUID().toString().take(8)}",
            name = rawName,
            category = inferredCat.name,
            level = 0,
            trackingType = if (isHold) TrackingType.HOLD_SECONDS.name else TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = if (isHold) 30 else 12,
            primaryMusclesCsv = when (inferredCat) {
                ExerciseCategory.PUSH -> "CHEST,TRICEPS"
                ExerciseCategory.LEGS -> "QUADS,GLUTES"
                ExerciseCategory.BACK -> "UPPER_BACK,GLUTES"
                ExerciseCategory.SHOULDERS -> "FRONT_DELTS,SIDE_DELTS"
                else -> "ABS,OBLIQUES"
            },
            secondaryMusclesCsv = "",
            formCue = "Imported bodyweight movement. Maintain controlled tempo and full range of motion.",
            animationKey = "custom",
            isCustom = true,
            isUnlocked = true
        )
        catalogByNormalized[norm] = custom
        createdCustom.add(custom)
        return custom
    }

    private fun normalizeName(name: String): String =
        name.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")

    private fun parseDurationSeconds(raw: String): Int {
        if (raw.isBlank()) return 0
        raw.toDoubleOrNull()?.let { return it.toInt() }
        val parts = raw.split(":").mapNotNull { it.trim().toIntOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> 0
        }
    }

    private fun parseFlexibleDate(raw: String): Long {
        if (raw.isBlank()) return System.currentTimeMillis()
        val patterns = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd",
            "d MMM yyyy, HH:mm",
            "MMM d, yyyy, HH:mm",
            "MM/dd/yyyy HH:mm",
            "MM/dd/yyyy"
        )
        for (p in patterns) {
            runCatching {
                val fmt = SimpleDateFormat(p, Locale.US)
                fmt.isLenient = true
                fmt.parse(raw)?.time
            }.getOrNull()?.let { return it }
        }
        return System.currentTimeMillis()
    }

    private fun parseCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        cur.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                ch == delimiter && !inQuotes -> {
                    result.add(cur.toString())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
            i++
        }
        result.add(cur.toString())
        return result
    }

    private fun csvEscape(value: String): String {
        return if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else value
    }
}
