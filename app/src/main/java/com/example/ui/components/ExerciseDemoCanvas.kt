package com.example.ui.components

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalBodyFlowColors

private data class Vec2(val x: Float, val y: Float)

private fun lerpVec(a: Vec2, b: Vec2, t: Float): Vec2 =
    Vec2(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

private data class BodyPose(
    val head: Vec2,
    val shoulder: Vec2,
    val elbow: Vec2,
    val hand: Vec2,
    val hip: Vec2,
    val knee: Vec2,
    val foot: Vec2,
    // Secondary limbs for unilateral / alternating exercises
    val elbow2: Vec2? = null,
    val hand2: Vec2? = null,
    val knee2: Vec2? = null,
    val foot2: Vec2? = null
)

private enum class EnvProp { FLOOR_ONLY, RIGHT_WALL, LOW_STEP }

private data class ExerciseAnimSpec(
    val start: BodyPose,
    val end: BodyPose,
    val prop: EnvProp = EnvProp.FLOOR_ONLY,
    val highlightUpper: Boolean = false,
    val highlightLower: Boolean = false,
    val highlightCore: Boolean = false,
    val cycleMs: Int = 1800
)

private fun lerpPose(a: BodyPose, b: BodyPose, t: Float): BodyPose = BodyPose(
    head = lerpVec(a.head, b.head, t),
    shoulder = lerpVec(a.shoulder, b.shoulder, t),
    elbow = lerpVec(a.elbow, b.elbow, t),
    hand = lerpVec(a.hand, b.hand, t),
    hip = lerpVec(a.hip, b.hip, t),
    knee = lerpVec(a.knee, b.knee, t),
    foot = lerpVec(a.foot, b.foot, t),
    elbow2 = if (a.elbow2 != null && b.elbow2 != null) lerpVec(a.elbow2, b.elbow2, t) else null,
    hand2 = if (a.hand2 != null && b.hand2 != null) lerpVec(a.hand2, b.hand2, t) else null,
    knee2 = if (a.knee2 != null && b.knee2 != null) lerpVec(a.knee2, b.knee2, t) else null,
    foot2 = if (a.foot2 != null && b.foot2 != null) lerpVec(a.foot2, b.foot2, t) else null
)

private fun specForKey(key: String): ExerciseAnimSpec = when (key) {
    // PUSH L1-L6
    "push_l1" -> ExerciseAnimSpec(
        prop = EnvProp.RIGHT_WALL, highlightUpper = true,
        start = BodyPose(Vec2(0.47f, 0.25f), Vec2(0.50f, 0.36f), Vec2(0.65f, 0.38f), Vec2(0.80f, 0.38f), Vec2(0.42f, 0.57f), Vec2(0.36f, 0.72f), Vec2(0.31f, 0.86f)),
        end = BodyPose(Vec2(0.66f, 0.30f), Vec2(0.68f, 0.40f), Vec2(0.61f, 0.46f), Vec2(0.80f, 0.38f), Vec2(0.51f, 0.59f), Vec2(0.41f, 0.73f), Vec2(0.31f, 0.86f))
    )
    "push_l2" -> ExerciseAnimSpec(
        prop = EnvProp.LOW_STEP, highlightUpper = true,
        start = BodyPose(Vec2(0.66f, 0.36f), Vec2(0.63f, 0.44f), Vec2(0.68f, 0.56f), Vec2(0.74f, 0.66f), Vec2(0.44f, 0.62f), Vec2(0.30f, 0.74f), Vec2(0.18f, 0.86f)),
        end = BodyPose(Vec2(0.73f, 0.49f), Vec2(0.69f, 0.56f), Vec2(0.61f, 0.58f), Vec2(0.74f, 0.66f), Vec2(0.48f, 0.69f), Vec2(0.33f, 0.78f), Vec2(0.18f, 0.86f))
    )
    "push_l3" -> ExerciseAnimSpec(
        highlightUpper = true,
        start = BodyPose(Vec2(0.74f, 0.52f), Vec2(0.67f, 0.58f), Vec2(0.69f, 0.72f), Vec2(0.70f, 0.86f), Vec2(0.45f, 0.69f), Vec2(0.27f, 0.86f), Vec2(0.17f, 0.78f)),
        end = BodyPose(Vec2(0.77f, 0.72f), Vec2(0.70f, 0.76f), Vec2(0.60f, 0.73f), Vec2(0.70f, 0.86f), Vec2(0.48f, 0.80f), Vec2(0.27f, 0.86f), Vec2(0.17f, 0.78f))
    )
    "push_l4" -> ExerciseAnimSpec(
        highlightUpper = true, highlightCore = true,
        start = BodyPose(Vec2(0.80f, 0.53f), Vec2(0.72f, 0.58f), Vec2(0.72f, 0.72f), Vec2(0.72f, 0.86f), Vec2(0.46f, 0.68f), Vec2(0.30f, 0.77f), Vec2(0.15f, 0.86f)),
        end = BodyPose(Vec2(0.83f, 0.74f), Vec2(0.74f, 0.78f), Vec2(0.63f, 0.74f), Vec2(0.72f, 0.86f), Vec2(0.47f, 0.81f), Vec2(0.31f, 0.83f), Vec2(0.15f, 0.86f))
    )
    "push_l5" -> ExerciseAnimSpec(
        highlightUpper = true,
        start = BodyPose(Vec2(0.78f, 0.51f), Vec2(0.70f, 0.56f), Vec2(0.69f, 0.71f), Vec2(0.68f, 0.86f), Vec2(0.45f, 0.67f), Vec2(0.30f, 0.76f), Vec2(0.15f, 0.86f)),
        end = BodyPose(Vec2(0.80f, 0.73f), Vec2(0.71f, 0.77f), Vec2(0.58f, 0.72f), Vec2(0.68f, 0.86f), Vec2(0.46f, 0.80f), Vec2(0.30f, 0.83f), Vec2(0.15f, 0.86f))
    )
    "push_l6" -> ExerciseAnimSpec(
        highlightUpper = true, highlightCore = true,
        start = BodyPose(Vec2(0.78f, 0.50f), Vec2(0.70f, 0.56f), Vec2(0.66f, 0.71f), Vec2(0.64f, 0.86f), Vec2(0.44f, 0.67f), Vec2(0.29f, 0.76f), Vec2(0.14f, 0.86f), elbow2 = Vec2(0.76f, 0.71f), hand2 = Vec2(0.82f, 0.86f)),
        end = BodyPose(Vec2(0.84f, 0.70f), Vec2(0.76f, 0.76f), Vec2(0.61f, 0.73f), Vec2(0.64f, 0.86f), Vec2(0.49f, 0.80f), Vec2(0.32f, 0.83f), Vec2(0.14f, 0.86f), elbow2 = Vec2(0.82f, 0.81f), hand2 = Vec2(0.88f, 0.86f))
    )

    // LEGS L1-L6
    "legs_l1" -> ExerciseAnimSpec(
        prop = EnvProp.RIGHT_WALL, highlightLower = true,
        start = BodyPose(Vec2(0.46f, 0.20f), Vec2(0.46f, 0.30f), Vec2(0.62f, 0.34f), Vec2(0.80f, 0.34f), Vec2(0.46f, 0.52f), Vec2(0.48f, 0.69f), Vec2(0.46f, 0.86f)),
        end = BodyPose(Vec2(0.44f, 0.44f), Vec2(0.44f, 0.54f), Vec2(0.62f, 0.46f), Vec2(0.80f, 0.38f), Vec2(0.36f, 0.74f), Vec2(0.55f, 0.68f), Vec2(0.46f, 0.86f))
    )
    "legs_l2" -> ExerciseAnimSpec(
        highlightLower = true,
        start = BodyPose(Vec2(0.48f, 0.19f), Vec2(0.48f, 0.29f), Vec2(0.46f, 0.44f), Vec2(0.52f, 0.52f), Vec2(0.48f, 0.52f), Vec2(0.49f, 0.69f), Vec2(0.48f, 0.86f)),
        end = BodyPose(Vec2(0.50f, 0.45f), Vec2(0.47f, 0.54f), Vec2(0.60f, 0.52f), Vec2(0.73f, 0.50f), Vec2(0.36f, 0.74f), Vec2(0.57f, 0.68f), Vec2(0.48f, 0.86f))
    )
    "legs_l3" -> ExerciseAnimSpec(
        highlightLower = true,
        start = BodyPose(Vec2(0.52f, 0.19f), Vec2(0.52f, 0.29f), Vec2(0.50f, 0.43f), Vec2(0.54f, 0.51f), Vec2(0.52f, 0.52f), Vec2(0.54f, 0.69f), Vec2(0.53f, 0.86f), knee2 = Vec2(0.48f, 0.69f), foot2 = Vec2(0.46f, 0.86f)),
        end = BodyPose(Vec2(0.50f, 0.35f), Vec2(0.50f, 0.45f), Vec2(0.48f, 0.57f), Vec2(0.55f, 0.62f), Vec2(0.48f, 0.66f), Vec2(0.65f, 0.67f), Vec2(0.65f, 0.86f), knee2 = Vec2(0.36f, 0.84f), foot2 = Vec2(0.24f, 0.85f))
    )
    "legs_l4" -> ExerciseAnimSpec(
        highlightLower = true,
        start = BodyPose(Vec2(0.50f, 0.21f), Vec2(0.50f, 0.31f), Vec2(0.48f, 0.44f), Vec2(0.53f, 0.52f), Vec2(0.49f, 0.53f), Vec2(0.61f, 0.69f), Vec2(0.66f, 0.86f), knee2 = Vec2(0.37f, 0.70f), foot2 = Vec2(0.28f, 0.86f)),
        end = BodyPose(Vec2(0.50f, 0.37f), Vec2(0.50f, 0.46f), Vec2(0.48f, 0.58f), Vec2(0.55f, 0.63f), Vec2(0.48f, 0.68f), Vec2(0.66f, 0.67f), Vec2(0.66f, 0.86f), knee2 = Vec2(0.37f, 0.84f), foot2 = Vec2(0.26f, 0.85f))
    )
    "legs_l5" -> ExerciseAnimSpec(
        highlightLower = true,
        start = BodyPose(Vec2(0.50f, 0.20f), Vec2(0.50f, 0.30f), Vec2(0.42f, 0.46f), Vec2(0.36f, 0.60f), Vec2(0.49f, 0.52f), Vec2(0.52f, 0.69f), Vec2(0.52f, 0.86f), knee2 = Vec2(0.44f, 0.68f), foot2 = Vec2(0.35f, 0.61f)),
        end = BodyPose(Vec2(0.56f, 0.46f), Vec2(0.51f, 0.55f), Vec2(0.42f, 0.64f), Vec2(0.32f, 0.68f), Vec2(0.40f, 0.72f), Vec2(0.60f, 0.68f), Vec2(0.52f, 0.86f), knee2 = Vec2(0.40f, 0.85f), foot2 = Vec2(0.31f, 0.70f))
    )
    "legs_l6" -> ExerciseAnimSpec(
        highlightLower = true, highlightCore = true,
        start = BodyPose(Vec2(0.46f, 0.20f), Vec2(0.46f, 0.30f), Vec2(0.58f, 0.33f), Vec2(0.70f, 0.33f), Vec2(0.46f, 0.52f), Vec2(0.48f, 0.69f), Vec2(0.47f, 0.86f), knee2 = Vec2(0.62f, 0.56f), foot2 = Vec2(0.76f, 0.60f)),
        end = BodyPose(Vec2(0.48f, 0.47f), Vec2(0.44f, 0.57f), Vec2(0.60f, 0.55f), Vec2(0.75f, 0.55f), Vec2(0.35f, 0.77f), Vec2(0.54f, 0.68f), Vec2(0.47f, 0.86f), knee2 = Vec2(0.59f, 0.78f), foot2 = Vec2(0.80f, 0.77f))
    )

    // BACK & POSTERIOR (FLOOR) L1-L6
    "back_l1" -> ExerciseAnimSpec(
        highlightLower = true, highlightCore = true,
        start = BodyPose(Vec2(0.20f, 0.80f), Vec2(0.31f, 0.83f), Vec2(0.42f, 0.85f), Vec2(0.54f, 0.86f), Vec2(0.52f, 0.84f), Vec2(0.66f, 0.64f), Vec2(0.76f, 0.86f)),
        end = BodyPose(Vec2(0.20f, 0.80f), Vec2(0.31f, 0.82f), Vec2(0.42f, 0.85f), Vec2(0.54f, 0.86f), Vec2(0.52f, 0.63f), Vec2(0.68f, 0.60f), Vec2(0.76f, 0.86f))
    )
    "back_l2" -> ExerciseAnimSpec(
        highlightUpper = true, highlightCore = true,
        start = BodyPose(Vec2(0.72f, 0.80f), Vec2(0.64f, 0.83f), Vec2(0.78f, 0.84f), Vec2(0.88f, 0.85f), Vec2(0.44f, 0.84f), Vec2(0.28f, 0.85f), Vec2(0.14f, 0.86f)),
        end = BodyPose(Vec2(0.74f, 0.66f), Vec2(0.64f, 0.74f), Vec2(0.78f, 0.67f), Vec2(0.88f, 0.61f), Vec2(0.45f, 0.84f), Vec2(0.28f, 0.76f), Vec2(0.13f, 0.67f))
    )
    "back_l3" -> ExerciseAnimSpec(
        highlightUpper = true,
        start = BodyPose(Vec2(0.72f, 0.75f), Vec2(0.63f, 0.79f), Vec2(0.52f, 0.76f), Vec2(0.42f, 0.75f), Vec2(0.44f, 0.84f), Vec2(0.28f, 0.85f), Vec2(0.14f, 0.86f)),
        end = BodyPose(Vec2(0.73f, 0.72f), Vec2(0.63f, 0.78f), Vec2(0.76f, 0.72f), Vec2(0.88f, 0.68f), Vec2(0.44f, 0.84f), Vec2(0.28f, 0.85f), Vec2(0.14f, 0.86f))
    )
    "back_l4" -> ExerciseAnimSpec(
        highlightLower = true,
        start = BodyPose(Vec2(0.20f, 0.80f), Vec2(0.30f, 0.83f), Vec2(0.40f, 0.85f), Vec2(0.50f, 0.86f), Vec2(0.50f, 0.84f), Vec2(0.65f, 0.65f), Vec2(0.74f, 0.86f), knee2 = Vec2(0.64f, 0.70f), foot2 = Vec2(0.78f, 0.56f)),
        end = BodyPose(Vec2(0.20f, 0.80f), Vec2(0.30f, 0.82f), Vec2(0.40f, 0.85f), Vec2(0.50f, 0.86f), Vec2(0.50f, 0.62f), Vec2(0.67f, 0.60f), Vec2(0.74f, 0.86f), knee2 = Vec2(0.67f, 0.52f), foot2 = Vec2(0.84f, 0.42f))
    )
    "back_l5" -> ExerciseAnimSpec(
        highlightUpper = true,
        start = BodyPose(Vec2(0.72f, 0.76f), Vec2(0.62f, 0.80f), Vec2(0.57f, 0.74f), Vec2(0.64f, 0.70f), Vec2(0.43f, 0.84f), Vec2(0.28f, 0.85f), Vec2(0.14f, 0.86f)),
        end = BodyPose(Vec2(0.73f, 0.70f), Vec2(0.62f, 0.76f), Vec2(0.76f, 0.66f), Vec2(0.88f, 0.58f), Vec2(0.43f, 0.84f), Vec2(0.28f, 0.85f), Vec2(0.14f, 0.86f))
    )
    "back_l6" -> ExerciseAnimSpec(
        highlightUpper = true, highlightCore = true, highlightLower = true, cycleMs = 2400,
        start = BodyPose(Vec2(0.32f, 0.58f), Vec2(0.34f, 0.50f), Vec2(0.26f, 0.67f), Vec2(0.24f, 0.86f), Vec2(0.52f, 0.42f), Vec2(0.69f, 0.55f), Vec2(0.76f, 0.86f)),
        end = BodyPose(Vec2(0.32f, 0.54f), Vec2(0.35f, 0.45f), Vec2(0.27f, 0.65f), Vec2(0.24f, 0.86f), Vec2(0.52f, 0.37f), Vec2(0.69f, 0.53f), Vec2(0.76f, 0.86f))
    )

    // SHOULDERS L1-L6
    "shoulders_l1" -> ExerciseAnimSpec(
        highlightUpper = true, cycleMs = 2200,
        start = BodyPose(Vec2(0.66f, 0.58f), Vec2(0.63f, 0.54f), Vec2(0.69f, 0.70f), Vec2(0.75f, 0.86f), Vec2(0.48f, 0.34f), Vec2(0.36f, 0.60f), Vec2(0.24f, 0.86f)),
        end = BodyPose(Vec2(0.67f, 0.55f), Vec2(0.64f, 0.50f), Vec2(0.70f, 0.68f), Vec2(0.75f, 0.86f), Vec2(0.48f, 0.30f), Vec2(0.36f, 0.58f), Vec2(0.24f, 0.86f))
    )
    "shoulders_l2" -> ExerciseAnimSpec(
        highlightUpper = true,
        start = BodyPose(Vec2(0.66f, 0.57f), Vec2(0.63f, 0.53f), Vec2(0.69f, 0.70f), Vec2(0.75f, 0.86f), Vec2(0.47f, 0.33f), Vec2(0.36f, 0.60f), Vec2(0.24f, 0.86f)),
        end = BodyPose(Vec2(0.82f, 0.78f), Vec2(0.74f, 0.71f), Vec2(0.64f, 0.74f), Vec2(0.75f, 0.86f), Vec2(0.51f, 0.44f), Vec2(0.38f, 0.64f), Vec2(0.24f, 0.86f))
    )
    "shoulders_l3" -> ExerciseAnimSpec(
        prop = EnvProp.LOW_STEP, highlightUpper = true,
        start = BodyPose(Vec2(0.42f, 0.57f), Vec2(0.43f, 0.51f), Vec2(0.39f, 0.69f), Vec2(0.37f, 0.86f), Vec2(0.46f, 0.28f), Vec2(0.60f, 0.47f), Vec2(0.74f, 0.66f)),
        end = BodyPose(Vec2(0.33f, 0.79f), Vec2(0.39f, 0.69f), Vec2(0.49f, 0.73f), Vec2(0.37f, 0.86f), Vec2(0.48f, 0.40f), Vec2(0.62f, 0.53f), Vec2(0.74f, 0.66f))
    )
    "shoulders_l4" -> ExerciseAnimSpec(
        prop = EnvProp.RIGHT_WALL, highlightUpper = true, highlightCore = true, cycleMs = 2200,
        start = BodyPose(Vec2(0.68f, 0.71f), Vec2(0.70f, 0.64f), Vec2(0.70f, 0.75f), Vec2(0.70f, 0.86f), Vec2(0.74f, 0.42f), Vec2(0.77f, 0.27f), Vec2(0.80f, 0.14f)),
        end = BodyPose(Vec2(0.68f, 0.69f), Vec2(0.70f, 0.62f), Vec2(0.70f, 0.74f), Vec2(0.70f, 0.86f), Vec2(0.73f, 0.40f), Vec2(0.77f, 0.26f), Vec2(0.80f, 0.13f))
    )
    "shoulders_l5" -> ExerciseAnimSpec(
        prop = EnvProp.RIGHT_WALL, highlightUpper = true, highlightCore = true,
        start = BodyPose(Vec2(0.68f, 0.71f), Vec2(0.70f, 0.63f), Vec2(0.70f, 0.75f), Vec2(0.70f, 0.86f), Vec2(0.74f, 0.42f), Vec2(0.77f, 0.27f), Vec2(0.80f, 0.14f), elbow2 = Vec2(0.66f, 0.75f), hand2 = Vec2(0.66f, 0.86f)),
        end = BodyPose(Vec2(0.68f, 0.71f), Vec2(0.70f, 0.63f), Vec2(0.70f, 0.75f), Vec2(0.70f, 0.86f), Vec2(0.73f, 0.42f), Vec2(0.77f, 0.27f), Vec2(0.80f, 0.14f), elbow2 = Vec2(0.57f, 0.69f), hand2 = Vec2(0.68f, 0.63f))
    )
    "shoulders_l6" -> ExerciseAnimSpec(
        prop = EnvProp.RIGHT_WALL, highlightUpper = true,
        start = BodyPose(Vec2(0.68f, 0.70f), Vec2(0.70f, 0.62f), Vec2(0.70f, 0.74f), Vec2(0.70f, 0.86f), Vec2(0.74f, 0.40f), Vec2(0.77f, 0.25f), Vec2(0.80f, 0.12f)),
        end = BodyPose(Vec2(0.68f, 0.81f), Vec2(0.70f, 0.74f), Vec2(0.59f, 0.78f), Vec2(0.70f, 0.86f), Vec2(0.74f, 0.52f), Vec2(0.77f, 0.37f), Vec2(0.80f, 0.24f))
    )

    // CORE L1-L6
    "core_l1" -> ExerciseAnimSpec(
        highlightCore = true,
        start = BodyPose(Vec2(0.22f, 0.80f), Vec2(0.32f, 0.83f), Vec2(0.32f, 0.66f), Vec2(0.33f, 0.50f), Vec2(0.54f, 0.84f), Vec2(0.56f, 0.65f), Vec2(0.72f, 0.65f), elbow2 = Vec2(0.35f, 0.68f), hand2 = Vec2(0.36f, 0.53f), knee2 = Vec2(0.58f, 0.67f), foot2 = Vec2(0.74f, 0.67f)),
        end = BodyPose(Vec2(0.22f, 0.80f), Vec2(0.32f, 0.83f), Vec2(0.22f, 0.76f), Vec2(0.11f, 0.76f), Vec2(0.54f, 0.84f), Vec2(0.72f, 0.80f), Vec2(0.88f, 0.79f), elbow2 = Vec2(0.34f, 0.67f), hand2 = Vec2(0.35f, 0.52f), knee2 = Vec2(0.56f, 0.65f), foot2 = Vec2(0.72f, 0.65f))
    )
    "core_l2" -> ExerciseAnimSpec(
        highlightCore = true, cycleMs = 2400,
        start = BodyPose(Vec2(0.80f, 0.63f), Vec2(0.72f, 0.67f), Vec2(0.72f, 0.85f), Vec2(0.83f, 0.85f), Vec2(0.46f, 0.72f), Vec2(0.30f, 0.79f), Vec2(0.14f, 0.86f)),
        end = BodyPose(Vec2(0.80f, 0.61f), Vec2(0.72f, 0.65f), Vec2(0.72f, 0.85f), Vec2(0.83f, 0.85f), Vec2(0.46f, 0.70f), Vec2(0.30f, 0.78f), Vec2(0.14f, 0.86f))
    )
    "core_l3" -> ExerciseAnimSpec(
        highlightCore = true, cycleMs = 2400,
        start = BodyPose(Vec2(0.25f, 0.71f), Vec2(0.34f, 0.78f), Vec2(0.22f, 0.69f), Vec2(0.11f, 0.62f), Vec2(0.52f, 0.84f), Vec2(0.70f, 0.78f), Vec2(0.87f, 0.70f)),
        end = BodyPose(Vec2(0.26f, 0.68f), Vec2(0.35f, 0.76f), Vec2(0.23f, 0.66f), Vec2(0.12f, 0.59f), Vec2(0.52f, 0.84f), Vec2(0.70f, 0.76f), Vec2(0.87f, 0.67f))
    )
    "core_l4" -> ExerciseAnimSpec(
        highlightCore = true,
        start = BodyPose(Vec2(0.20f, 0.80f), Vec2(0.31f, 0.83f), Vec2(0.40f, 0.85f), Vec2(0.50f, 0.86f), Vec2(0.52f, 0.84f), Vec2(0.70f, 0.81f), Vec2(0.88f, 0.78f)),
        end = BodyPose(Vec2(0.20f, 0.80f), Vec2(0.31f, 0.83f), Vec2(0.40f, 0.85f), Vec2(0.50f, 0.86f), Vec2(0.52f, 0.84f), Vec2(0.53f, 0.62f), Vec2(0.54f, 0.40f))
    )
    "core_l5" -> ExerciseAnimSpec(
        highlightCore = true,
        start = BodyPose(Vec2(0.24f, 0.76f), Vec2(0.34f, 0.82f), Vec2(0.22f, 0.76f), Vec2(0.10f, 0.74f), Vec2(0.52f, 0.84f), Vec2(0.70f, 0.82f), Vec2(0.88f, 0.79f)),
        end = BodyPose(Vec2(0.40f, 0.47f), Vec2(0.45f, 0.57f), Vec2(0.54f, 0.47f), Vec2(0.62f, 0.38f), Vec2(0.52f, 0.83f), Vec2(0.58f, 0.62f), Vec2(0.63f, 0.41f))
    )
    "core_l6" -> ExerciseAnimSpec(
        highlightCore = true, highlightUpper = true, cycleMs = 2200,
        start = BodyPose(Vec2(0.41f, 0.36f), Vec2(0.42f, 0.46f), Vec2(0.46f, 0.66f), Vec2(0.48f, 0.86f), Vec2(0.46f, 0.72f), Vec2(0.66f, 0.72f), Vec2(0.84f, 0.72f)),
        end = BodyPose(Vec2(0.41f, 0.34f), Vec2(0.42f, 0.44f), Vec2(0.46f, 0.65f), Vec2(0.48f, 0.86f), Vec2(0.46f, 0.69f), Vec2(0.66f, 0.69f), Vec2(0.84f, 0.69f))
    )

    // Generic custom bodyweight animation
    else -> ExerciseAnimSpec(
        highlightCore = true, highlightUpper = true,
        start = BodyPose(Vec2(0.50f, 0.22f), Vec2(0.50f, 0.32f), Vec2(0.38f, 0.42f), Vec2(0.32f, 0.52f), Vec2(0.50f, 0.54f), Vec2(0.48f, 0.70f), Vec2(0.46f, 0.86f), elbow2 = Vec2(0.62f, 0.42f), hand2 = Vec2(0.68f, 0.52f), knee2 = Vec2(0.52f, 0.70f), foot2 = Vec2(0.54f, 0.86f)),
        end = BodyPose(Vec2(0.50f, 0.30f), Vec2(0.50f, 0.40f), Vec2(0.36f, 0.30f), Vec2(0.28f, 0.20f), Vec2(0.50f, 0.60f), Vec2(0.42f, 0.73f), Vec2(0.38f, 0.86f), elbow2 = Vec2(0.64f, 0.30f), hand2 = Vec2(0.72f, 0.20f), knee2 = Vec2(0.58f, 0.73f), foot2 = Vec2(0.62f, 0.86f))
    )
}

@Composable
fun ExerciseDemoCanvas(
    animationKey: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val spec = specForKey(animationKey)
    val transition = rememberInfiniteTransition(label = "exercise_$animationKey")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = spec.cycleMs, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pose_phase"
    )

    val ext = LocalBodyFlowColors.current
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val inkColor = MaterialTheme.colorScheme.onSurface
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val lime = ext.accentLime
    val cyan = ext.holdCyan
    val borderColor = ext.hairlineBorder

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .background(surfaceColor)
            .border(1.dp, borderColor, RoundedCornerShape(if (compact) 12.dp else 16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun pt(v: Vec2) = Offset(v.x * w, v.y * h)

            val strokeW = if (compact) (w * 0.048f).coerceIn(3f, 6f) else (w * 0.032f).coerceIn(5f, 9f)
            val secondaryStrokeW = strokeW * 0.78f

            // Subtle architectural baseline grid
            val floorY = 0.88f * h
            drawLine(
                color = mutedColor,
                start = Offset(w * 0.08f, floorY),
                end = Offset(w * 0.92f, floorY),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )

            // Wall or low step prop when relevant
            when (spec.prop) {
                EnvProp.RIGHT_WALL -> {
                    val wallX = 0.82f * w
                    drawLine(
                        color = mutedColor.copy(alpha = 0.7f),
                        start = Offset(wallX, h * 0.08f),
                        end = Offset(wallX, floorY),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
                EnvProp.LOW_STEP -> {
                    val stepY = 0.68f * h
                    drawLine(
                        color = mutedColor.copy(alpha = 0.75f),
                        start = Offset(w * 0.68f, stepY),
                        end = Offset(w * 0.90f, stepY),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = mutedColor.copy(alpha = 0.55f),
                        start = Offset(w * 0.68f, stepY),
                        end = Offset(w * 0.68f, floorY),
                        strokeWidth = 2.5f
                    )
                }
                EnvProp.FLOOR_ONLY -> Unit
            }

            // Ghost start-position silhouette for movement clarity
            val startP = spec.start
            drawLine(
                color = mutedColor.copy(alpha = 0.25f),
                start = pt(startP.shoulder),
                end = pt(startP.hip),
                strokeWidth = strokeW * 0.65f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )

            val p = lerpPose(spec.start, spec.end, phase)

            val upperColor = if (spec.highlightUpper) lime else inkColor
            val coreColor = if (spec.highlightCore) cyan else inkColor
            val lowerColor = if (spec.highlightLower) lime else inkColor
            val backLimbColor = inkColor.copy(alpha = 0.45f)

            // Secondary / far limbs drawn behind
            if (p.knee2 != null && p.foot2 != null) {
                drawLine(backLimbColor, pt(p.hip), pt(p.knee2), secondaryStrokeW, StrokeCap.Round)
                drawLine(backLimbColor, pt(p.knee2), pt(p.foot2), secondaryStrokeW, StrokeCap.Round)
            }
            if (p.elbow2 != null && p.hand2 != null) {
                drawLine(backLimbColor, pt(p.shoulder), pt(p.elbow2), secondaryStrokeW, StrokeCap.Round)
                drawLine(backLimbColor, pt(p.elbow2), pt(p.hand2), secondaryStrokeW, StrokeCap.Round)
            }

            // Primary leg
            drawLine(lowerColor, pt(p.hip), pt(p.knee), strokeW, StrokeCap.Round)
            drawLine(lowerColor, pt(p.knee), pt(p.foot), strokeW, StrokeCap.Round)

            // Torso / Core
            drawLine(coreColor, pt(p.shoulder), pt(p.hip), strokeW * 1.15f, StrokeCap.Round)

            // Primary arm
            drawLine(upperColor, pt(p.shoulder), pt(p.elbow), strokeW, StrokeCap.Round)
            drawLine(upperColor, pt(p.elbow), pt(p.hand), strokeW, StrokeCap.Round)

            // Head
            val headR = if (compact) (w * 0.068f).coerceIn(4.5f, 8f) else (w * 0.052f).coerceIn(8f, 13f)
            drawCircle(color = inkColor, radius = headR, center = pt(p.head))

            // Joint accent dots
            val jointR = strokeW * 0.55f
            listOf(p.shoulder, p.elbow, p.hip, p.knee).forEach { j ->
                drawCircle(color = surfaceColor, radius = jointR * 1.15f, center = pt(j))
                drawCircle(color = lime, radius = jointR * 0.72f, center = pt(j))
            }
        }
    }
}
