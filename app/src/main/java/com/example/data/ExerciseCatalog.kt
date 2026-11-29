package com.example.data

object ExerciseCatalog {

    val defaultExercises: List<ExerciseEntity> = listOf(
        // ==================== PUSH (L1 - L6) ====================
        ExerciseEntity(
            id = "push_l1",
            name = "Wall Push-up",
            category = ExerciseCategory.PUSH.name,
            level = 1,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 15,
            primaryMusclesCsv = "CHEST,FRONT_DELTS",
            secondaryMusclesCsv = "TRICEPS,ABS",
            formCue = "Hands shoulder-width on wall, ribs tucked, lower chest smoothly until elbows reach 45°.",
            animationKey = "push_l1",
            isUnlocked = true,
            isActiveLevel = true
        ),
        ExerciseEntity(
            id = "push_l2",
            name = "Incline Push-up",
            category = ExerciseCategory.PUSH.name,
            level = 2,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "CHEST,TRICEPS",
            secondaryMusclesCsv = "FRONT_DELTS,ABS",
            formCue = "Hands on a sturdy low counter or step edge, body in a rigid line from heels to crown.",
            animationKey = "push_l2",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "push_l3",
            name = "Knee Push-up",
            category = ExerciseCategory.PUSH.name,
            level = 3,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "CHEST,TRICEPS",
            secondaryMusclesCsv = "FRONT_DELTS,ABS",
            formCue = "Hips extended in line with knees and shoulders; touch chest gently to floor and lock out.",
            animationKey = "push_l3",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "push_l4",
            name = "Standard Push-up",
            category = ExerciseCategory.PUSH.name,
            level = 4,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "CHEST,TRICEPS",
            secondaryMusclesCsv = "FRONT_DELTS,ABS",
            formCue = "Screw palms into floor, squeeze glutes, lower chest near floor with elbows ~45°, press full protraction.",
            animationKey = "push_l4",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "push_l5",
            name = "Diamond Push-up",
            category = ExerciseCategory.PUSH.name,
            level = 5,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 10,
            primaryMusclesCsv = "TRICEPS,CHEST",
            secondaryMusclesCsv = "FRONT_DELTS,ABS",
            formCue = "Form a tight triangle with thumbs and index fingers under sternum; keep elbows grazing ribs.",
            animationKey = "push_l5",
            isUnlocked = false
        ),
        ExerciseEntity(
            id = "push_l6",
            name = "Archer / Pseudo-Planche Push-up",
            category = ExerciseCategory.PUSH.name,
            level = 6,
            trackingType = TrackingType.UNILATERAL_REPS.name,
            masterySets = 3,
            masteryTarget = 8,
            primaryMusclesCsv = "CHEST,FRONT_DELTS,TRICEPS",
            secondaryMusclesCsv = "ABS,FOREARMS",
            formCue = "Wide stance, shift torso cleanly over one bending arm while keeping the assisting arm straight (or lean shoulders far past wrists).",
            animationKey = "push_l6",
            isUnlocked = false
        ),

        // ==================== LEGS (L1 - L6) ====================
        ExerciseEntity(
            id = "legs_l1",
            name = "Assisted Squat",
            category = ExerciseCategory.LEGS.name,
            level = 1,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 15,
            primaryMusclesCsv = "QUADS,GLUTES",
            secondaryMusclesCsv = "HAMSTRINGS,CALVES",
            formCue = "Lightly balance fingertips on a doorframe or wall, sit hips below parallel, drive through full foot.",
            animationKey = "legs_l1",
            isUnlocked = true,
            isActiveLevel = true
        ),
        ExerciseEntity(
            id = "legs_l2",
            name = "Bodyweight Squat",
            category = ExerciseCategory.LEGS.name,
            level = 2,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 15,
            primaryMusclesCsv = "QUADS,GLUTES",
            secondaryMusclesCsv = "HAMSTRINGS,ABS,CALVES",
            formCue = "Feet shoulder-width, knees track over toes, keep chest tall and heels grounded throughout.",
            animationKey = "legs_l2",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "legs_l3",
            name = "Reverse Lunge",
            category = ExerciseCategory.LEGS.name,
            level = 3,
            trackingType = TrackingType.UNILATERAL_REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "QUADS,GLUTES",
            secondaryMusclesCsv = "HAMSTRINGS,CALVES",
            formCue = "Step smoothly backward, tap back knee softly to floor, drive tall through front heel.",
            animationKey = "legs_l3",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "legs_l4",
            name = "Split Squat",
            category = ExerciseCategory.LEGS.name,
            level = 4,
            trackingType = TrackingType.UNILATERAL_REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "QUADS,GLUTES",
            secondaryMusclesCsv = "HAMSTRINGS,HIP_FLEXORS",
            formCue = "Maintain a fixed staggered stance, sink straight down with upright torso, pause briefly at bottom.",
            animationKey = "legs_l4",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "legs_l5",
            name = "Shrimp Squat",
            category = ExerciseCategory.LEGS.name,
            level = 5,
            trackingType = TrackingType.UNILATERAL_REPS.name,
            masterySets = 3,
            masteryTarget = 8,
            primaryMusclesCsv = "QUADS,GLUTES",
            secondaryMusclesCsv = "HAMSTRINGS,CALVES",
            formCue = "Hold trailing foot behind glute, hinge slightly forward, tap back knee softly to floor without slamming.",
            animationKey = "legs_l5",
            isUnlocked = false
        ),
        ExerciseEntity(
            id = "legs_l6",
            name = "Pistol Squat",
            category = ExerciseCategory.LEGS.name,
            level = 6,
            trackingType = TrackingType.UNILATERAL_REPS.name,
            masterySets = 3,
            masteryTarget = 6,
            primaryMusclesCsv = "QUADS,GLUTES",
            secondaryMusclesCsv = "HAMSTRINGS,HIP_FLEXORS,CALVES,ABS",
            formCue = "Extend free leg locked straight ahead, descend with full control to heel, stand smoothly without bounce.",
            animationKey = "legs_l6",
            isUnlocked = false
        ),

        // ==================== BACK & POSTERIOR (FLOOR) (L1 - L6) ====================
        ExerciseEntity(
            id = "back_l1",
            name = "Glute Bridge",
            category = ExerciseCategory.BACK.name,
            level = 1,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 15,
            primaryMusclesCsv = "GLUTES,HAMSTRINGS",
            secondaryMusclesCsv = "LOWER_BACK",
            formCue = "Lie supine with heels near glutes, posterior-tilt pelvis, drive hips to full extension and squeeze 1s.",
            animationKey = "back_l1",
            isUnlocked = true,
            isActiveLevel = true
        ),
        ExerciseEntity(
            id = "back_l2",
            name = "Prone Superman",
            category = ExerciseCategory.BACK.name,
            level = 2,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "LOWER_BACK,GLUTES",
            secondaryMusclesCsv = "UPPER_BACK,HAMSTRINGS",
            formCue = "Lie face down, gaze at floor, lift chest, arms, and thighs gently while keeping neck neutral.",
            animationKey = "back_l2",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "back_l3",
            name = "Reverse Snow Angels",
            category = ExerciseCategory.BACK.name,
            level = 3,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "UPPER_BACK,LATS",
            secondaryMusclesCsv = "LOWER_BACK,SIDE_DELTS",
            formCue = "Prone with forehead hovering off floor, sweep straight arms slowly from hips to overhead squeezing scapulae.",
            animationKey = "back_l3",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "back_l4",
            name = "Single-Leg Glute Bridge",
            category = ExerciseCategory.BACK.name,
            level = 4,
            trackingType = TrackingType.UNILATERAL_REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "GLUTES,HAMSTRINGS",
            secondaryMusclesCsv = "LOWER_BACK,ABS",
            formCue = "Keep pelvis strictly level while driving through one heel; avoid arching lower back.",
            animationKey = "back_l4",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "back_l5",
            name = "Floor Y-T-W Raises",
            category = ExerciseCategory.BACK.name,
            level = 5,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 10,
            primaryMusclesCsv = "UPPER_BACK,SIDE_DELTS",
            secondaryMusclesCsv = "LATS,LOWER_BACK",
            formCue = "Prone on floor, thumbs pointing skyward; raise arms into Y, then T, then W with deliberate 2s pauses.",
            animationKey = "back_l5",
            isUnlocked = false
        ),
        ExerciseEntity(
            id = "back_l6",
            name = "Prone Floor Pulls / Bridge Hold",
            category = ExerciseCategory.BACK.name,
            level = 6,
            trackingType = TrackingType.HOLD_SECONDS.name,
            masterySets = 3,
            masteryTarget = 35,
            primaryMusclesCsv = "LATS,UPPER_BACK,LOWER_BACK",
            secondaryMusclesCsv = "GLUTES,HAMSTRINGS,TRICEPS",
            formCue = "Drive elbows/palms forcefully down into the floor to pull chest through (or press into full wheel bridge with open shoulders).",
            animationKey = "back_l6",
            isUnlocked = false
        ),

        // ==================== SHOULDERS (L1 - L6) ====================
        ExerciseEntity(
            id = "shoulders_l1",
            name = "Pike Hold",
            category = ExerciseCategory.SHOULDERS.name,
            level = 1,
            trackingType = TrackingType.HOLD_SECONDS.name,
            masterySets = 3,
            masteryTarget = 40,
            primaryMusclesCsv = "FRONT_DELTS,SIDE_DELTS",
            secondaryMusclesCsv = "TRICEPS,UPPER_BACK,ABS",
            formCue = "Push floor away tall in an inverted V, stack ears between biceps, elevate shoulders actively.",
            animationKey = "shoulders_l1",
            isUnlocked = true,
            isActiveLevel = true
        ),
        ExerciseEntity(
            id = "shoulders_l2",
            name = "Pike Push-up",
            category = ExerciseCategory.SHOULDERS.name,
            level = 2,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 10,
            primaryMusclesCsv = "FRONT_DELTS,TRICEPS",
            secondaryMusclesCsv = "SIDE_DELTS,UPPER_BACK",
            formCue = "Shift head forward ahead of fingertips into a tripod bottom, then press back into high pike.",
            animationKey = "shoulders_l2",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "shoulders_l3",
            name = "Elevated Pike Push-up",
            category = ExerciseCategory.SHOULDERS.name,
            level = 3,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 10,
            primaryMusclesCsv = "FRONT_DELTS,SIDE_DELTS,TRICEPS",
            secondaryMusclesCsv = "UPPER_BACK,ABS",
            formCue = "Place feet on a stair or low ledge to stack hips directly over hands; keep elbows tracking inward.",
            animationKey = "shoulders_l3",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "shoulders_l4",
            name = "Chest-to-Wall Handstand Hold",
            category = ExerciseCategory.SHOULDERS.name,
            level = 4,
            trackingType = TrackingType.HOLD_SECONDS.name,
            masterySets = 3,
            masteryTarget = 45,
            primaryMusclesCsv = "FRONT_DELTS,SIDE_DELTS,TRICEPS",
            secondaryMusclesCsv = "UPPER_BACK,ABS,FOREARMS",
            formCue = "Walk feet up wall facing wall, ribs knitted, glutes squeezed, push tall through locked arms.",
            animationKey = "shoulders_l4",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "shoulders_l5",
            name = "Wall Handstand Shoulder Taps",
            category = ExerciseCategory.SHOULDERS.name,
            level = 5,
            trackingType = TrackingType.UNILATERAL_REPS.name,
            masterySets = 3,
            masteryTarget = 8,
            primaryMusclesCsv = "SIDE_DELTS,FRONT_DELTS,TRICEPS",
            secondaryMusclesCsv = "ABS,OBLIQUES,FOREARMS",
            formCue = "In chest-to-wall handstand, shift weight cleanly over support hand and tap opposite shoulder without sagging.",
            animationKey = "shoulders_l5",
            isUnlocked = false
        ),
        ExerciseEntity(
            id = "shoulders_l6",
            name = "Wall Handstand Push-up",
            category = ExerciseCategory.SHOULDERS.name,
            level = 6,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 6,
            primaryMusclesCsv = "FRONT_DELTS,SIDE_DELTS,TRICEPS",
            secondaryMusclesCsv = "UPPER_BACK,ABS,FOREARMS",
            formCue = "Maintain hollow body tension, lower crown gently between hands with elbows tucked ~45°, press to full lockout.",
            animationKey = "shoulders_l6",
            isUnlocked = false
        ),

        // ==================== CORE (L1 - L6) ====================
        ExerciseEntity(
            id = "core_l1",
            name = "Dead Bug",
            category = ExerciseCategory.CORE.name,
            level = 1,
            trackingType = TrackingType.UNILATERAL_REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "ABS,HIP_FLEXORS",
            secondaryMusclesCsv = "OBLIQUES",
            formCue = "Press lower back firmly into floor, extend opposite arm and leg slowly while exhaling.",
            animationKey = "core_l1",
            isUnlocked = true,
            isActiveLevel = true
        ),
        ExerciseEntity(
            id = "core_l2",
            name = "Plank Hold",
            category = ExerciseCategory.CORE.name,
            level = 2,
            trackingType = TrackingType.HOLD_SECONDS.name,
            masterySets = 3,
            masteryTarget = 45,
            primaryMusclesCsv = "ABS,OBLIQUES",
            secondaryMusclesCsv = "GLUTES,FRONT_DELTS,QUADS",
            formCue = "Forearms parallel, tuck tailbone, pull elbows isometrically toward toes for full-body tension.",
            animationKey = "core_l2",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "core_l3",
            name = "Hollow Body Hold",
            category = ExerciseCategory.CORE.name,
            level = 3,
            trackingType = TrackingType.HOLD_SECONDS.name,
            masterySets = 3,
            masteryTarget = 40,
            primaryMusclesCsv = "ABS,HIP_FLEXORS",
            secondaryMusclesCsv = "OBLIQUES,QUADS",
            formCue = "Glue lumbar spine to mat, lift shoulder blades and straight legs into a shallow banana arc.",
            animationKey = "core_l3",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "core_l4",
            name = "Lying Leg Raises",
            category = ExerciseCategory.CORE.name,
            level = 4,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "ABS,HIP_FLEXORS",
            secondaryMusclesCsv = "OBLIQUES,QUADS",
            formCue = "Legs straight together, raise to vertical and lower slowly without letting lower back arch off floor.",
            animationKey = "core_l4",
            isUnlocked = true
        ),
        ExerciseEntity(
            id = "core_l5",
            name = "V-Ups",
            category = ExerciseCategory.CORE.name,
            level = 5,
            trackingType = TrackingType.REPS.name,
            masterySets = 3,
            masteryTarget = 12,
            primaryMusclesCsv = "ABS,HIP_FLEXORS",
            secondaryMusclesCsv = "OBLIQUES,QUADS",
            formCue = "Snap straight torso and straight legs simultaneously to reach hands toward toes at peak compression.",
            animationKey = "core_l5",
            isUnlocked = false
        ),
        ExerciseEntity(
            id = "core_l6",
            name = "Floor L-Sit / Tuck Planche Hold",
            category = ExerciseCategory.CORE.name,
            level = 6,
            trackingType = TrackingType.HOLD_SECONDS.name,
            masterySets = 3,
            masteryTarget = 25,
            primaryMusclesCsv = "ABS,HIP_FLEXORS,FRONT_DELTS",
            secondaryMusclesCsv = "TRICEPS,QUADS,FOREARMS",
            formCue = "Depress shoulders forcefully pushing palms into floor, lock elbows straight, suspend hips and legs clear of mat.",
            animationKey = "core_l6",
            isUnlocked = false
        )
    )

    val defaultRoutines: List<RoutineEntity> = listOf(
        RoutineEntity(
            id = "routine_full_body",
            name = "Daily 20-Min Full Body",
            description = "Auto-adapts to your current active progression level in all 5 categories with paired supersets.",
            autoAdaptLevels = true,
            rotationGroup = null,
            rotationDay = 0,
            isStarter = true,
            sortOrder = 0
        ),
        RoutineEntity(
            id = "routine_rot_a",
            name = "Rotation A — Push & Shoulders",
            description = "Part of the Push / Legs / Core 3-day A/B/C split tuned under 20 minutes.",
            autoAdaptLevels = true,
            rotationGroup = "ABC",
            rotationDay = 0,
            isStarter = true,
            sortOrder = 1
        ),
        RoutineEntity(
            id = "routine_rot_b",
            name = "Rotation B — Legs & Posterior",
            description = "Lower-body strength and floor posterior chain work under 20 minutes.",
            autoAdaptLevels = true,
            rotationGroup = "ABC",
            rotationDay = 1,
            isStarter = true,
            sortOrder = 2
        ),
        RoutineEntity(
            id = "routine_rot_c",
            name = "Rotation C — Core & Floor Control",
            description = "Anti-extension, compression, and spinal stability session under 20 minutes.",
            autoAdaptLevels = true,
            rotationGroup = "ABC",
            rotationDay = 2,
            isStarter = true,
            sortOrder = 3
        ),
        RoutineEntity(
            id = "routine_skill_express",
            name = "20-Min Skill & Core Express",
            description = "High-precision shoulder balance, posterior control, and deep core compression.",
            autoAdaptLevels = false,
            rotationGroup = null,
            rotationDay = 0,
            isStarter = true,
            sortOrder = 4
        )
    )

    val defaultRoutineItems: List<RoutineItemEntity> = listOf(
        // 1. Daily 20-Min Full Body (~17-19 min via 2 supersets + finisher)
        RoutineItemEntity("ri_fb_1", "routine_full_body", "push_l1", ExerciseCategory.PUSH.name, 0, warmupSets = 1, workingSets = 3, targetValue = 12, restSeconds = 45, supersetGroupId = "SS1"),
        RoutineItemEntity("ri_fb_2", "routine_full_body", "legs_l1", ExerciseCategory.LEGS.name, 1, warmupSets = 0, workingSets = 3, targetValue = 12, restSeconds = 45, supersetGroupId = "SS1"),
        RoutineItemEntity("ri_fb_3", "routine_full_body", "back_l1", ExerciseCategory.BACK.name, 2, warmupSets = 0, workingSets = 3, targetValue = 12, restSeconds = 45, supersetGroupId = "SS2"),
        RoutineItemEntity("ri_fb_4", "routine_full_body", "shoulders_l1", ExerciseCategory.SHOULDERS.name, 3, warmupSets = 0, workingSets = 3, targetValue = 35, restSeconds = 45, supersetGroupId = "SS2"),
        RoutineItemEntity("ri_fb_5", "routine_full_body", "core_l1", ExerciseCategory.CORE.name, 4, warmupSets = 0, workingSets = 3, targetValue = 12, restSeconds = 35, supersetGroupId = null),

        // 2A. Push / Legs / Core Rotation — Day A (Push & Shoulders)
        RoutineItemEntity("ri_ra_1", "routine_rot_a", "push_l4", ExerciseCategory.PUSH.name, 0, warmupSets = 1, workingSets = 4, targetValue = 12, restSeconds = 50, supersetGroupId = null),
        RoutineItemEntity("ri_ra_2", "routine_rot_a", "shoulders_l2", ExerciseCategory.SHOULDERS.name, 1, warmupSets = 0, workingSets = 4, targetValue = 10, restSeconds = 50, supersetGroupId = "SS1"),
        RoutineItemEntity("ri_ra_3", "routine_rot_a", "back_l3", ExerciseCategory.BACK.name, 2, warmupSets = 0, workingSets = 3, targetValue = 12, restSeconds = 45, supersetGroupId = "SS1"),

        // 2B. Push / Legs / Core Rotation — Day B (Legs & Posterior)
        RoutineItemEntity("ri_rb_1", "routine_rot_b", "legs_l3", ExerciseCategory.LEGS.name, 0, warmupSets = 1, workingSets = 4, targetValue = 12, restSeconds = 50, supersetGroupId = null),
        RoutineItemEntity("ri_rb_2", "routine_rot_b", "back_l4", ExerciseCategory.BACK.name, 1, warmupSets = 0, workingSets = 4, targetValue = 12, restSeconds = 45, supersetGroupId = "SS1"),
        RoutineItemEntity("ri_rb_3", "routine_rot_b", "legs_l2", ExerciseCategory.LEGS.name, 2, warmupSets = 0, workingSets = 3, targetValue = 15, restSeconds = 45, supersetGroupId = "SS1"),

        // 2C. Push / Legs / Core Rotation — Day C (Core & Control)
        RoutineItemEntity("ri_rc_1", "routine_rot_c", "core_l3", ExerciseCategory.CORE.name, 0, warmupSets = 1, workingSets = 4, targetValue = 40, restSeconds = 45, supersetGroupId = "SS1"),
        RoutineItemEntity("ri_rc_2", "routine_rot_c", "back_l2", ExerciseCategory.BACK.name, 1, warmupSets = 0, workingSets = 4, targetValue = 12, restSeconds = 45, supersetGroupId = "SS1"),
        RoutineItemEntity("ri_rc_3", "routine_rot_c", "core_l4", ExerciseCategory.CORE.name, 2, warmupSets = 0, workingSets = 3, targetValue = 12, restSeconds = 40, supersetGroupId = null),

        // 3. 20-Min Skill & Core Express
        RoutineItemEntity("ri_sk_1", "routine_skill_express", "shoulders_l4", ExerciseCategory.SHOULDERS.name, 0, warmupSets = 1, workingSets = 3, targetValue = 35, restSeconds = 50, supersetGroupId = null),
        RoutineItemEntity("ri_sk_2", "routine_skill_express", "core_l3", ExerciseCategory.CORE.name, 1, warmupSets = 0, workingSets = 3, targetValue = 35, restSeconds = 40, supersetGroupId = "SS1"),
        RoutineItemEntity("ri_sk_3", "routine_skill_express", "back_l5", ExerciseCategory.BACK.name, 2, warmupSets = 0, workingSets = 3, targetValue = 10, restSeconds = 40, supersetGroupId = "SS1"),
        RoutineItemEntity("ri_sk_4", "routine_skill_express", "core_l6", ExerciseCategory.CORE.name, 3, warmupSets = 0, workingSets = 3, targetValue = 20, restSeconds = 45, supersetGroupId = null)
    )
}
