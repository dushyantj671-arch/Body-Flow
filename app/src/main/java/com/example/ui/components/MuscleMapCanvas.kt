package com.example.ui.components

import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.Region
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import com.example.data.MuscleGroup
import com.example.data.MuscleMapMode
import com.example.data.MuscleStats
import com.example.ui.theme.LocalBodyFlowColors
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Anatomical SVG viewBox dimensions: 240 x 440 (center axis X = 120).
 */
private const val SVG_VIEWBOX_W = 240f
private const val SVG_VIEWBOX_H = 440f

private data class SvgMusclePathSpec(
    val muscle: MuscleGroup,
    val svgPathData: String
)

private data class TransformedMuscleRegion(
    val muscle: MuscleGroup,
    val composePath: Path,
    val hitRegion: Region
)

// Full anatomical silhouette SVG path (Front & Back share outer athletic human contour)
private const val BODY_SILHOUETTE_SVG =
    // Head + jaw + neck + shoulders + arms + torso + legs + feet
    "M 120 12 " +
        "C 134 12 143 22 142 36 " +
        "C 141 48 134 57 128 60 " +
        "L 129 73 " +
        "C 144 76 164 82 178 92 " +
        "C 191 101 196 116 198 134 " +
        "L 204 176 " +
        "C 208 196 213 218 218 242 " +
        "C 220 250 218 260 212 263 " +
        "C 206 264 202 256 200 246 " +
        "L 190 198 " +
        "L 179 156 " +
        "L 172 132 " +
        "L 167 166 " +
        "C 164 184 160 200 162 216 " +
        "C 166 232 170 252 168 278 " +
        "C 166 302 161 324 157 340 " +
        "C 160 358 160 384 152 408 " +
        "L 158 424 " +
        "C 160 430 154 433 144 433 " +
        "C 135 433 131 428 132 421 " +
        "L 134 405 " +
        "C 129 384 127 360 128 340 " +
        "L 124 268 " +
        "C 123 256 121 250 120 250 " +
        "C 119 250 117 256 116 268 " +
        "L 112 340 " +
        "C 113 360 111 384 106 405 " +
        "L 108 421 " +
        "C 109 428 105 433 96 433 " +
        "C 86 433 80 430 82 424 " +
        "L 88 408 " +
        "C 80 384 80 358 83 340 " +
        "C 79 324 74 302 72 278 " +
        "C 70 252 74 232 78 216 " +
        "C 80 200 76 184 73 166 " +
        "L 68 132 " +
        "L 61 156 " +
        "L 50 198 " +
        "L 40 246 " +
        "C 38 256 34 264 28 263 " +
        "C 22 260 20 250 22 242 " +
        "C 27 218 32 196 36 176 " +
        "L 42 134 " +
        "C 44 116 49 101 62 92 " +
        "C 76 82 96 76 111 73 " +
        "L 112 60 " +
        "C 106 57 99 48 98 36 " +
        "C 97 22 106 12 120 12 Z"

// ==================== FRONT VIEW ANATOMICAL SVG MUSCLE PATHS ====================
private val frontSvgMuscleSpecs = listOf(
    // Chest (Pectoralis Major L & R)
    SvgMusclePathSpec(
        MuscleGroup.CHEST,
        "M 76 96 C 88 90 106 91 117 98 L 117 132 C 103 137 83 135 74 124 C 70 115 71 103 76 96 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.CHEST,
        "M 164 96 C 152 90 134 91 123 98 L 123 132 C 137 137 157 135 166 124 C 170 115 169 103 164 96 Z"
    ),
    // Front Delts (Anterior Deltoid L & R)
    SvgMusclePathSpec(
        MuscleGroup.FRONT_DELTS,
        "M 58 96 C 67 88 78 88 83 94 C 75 103 72 114 73 125 C 65 123 58 116 55 108 C 54 103 55 99 58 96 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.FRONT_DELTS,
        "M 182 96 C 173 88 162 88 157 94 C 165 103 168 114 167 125 C 175 123 182 116 185 108 C 186 103 185 99 182 96 Z"
    ),
    // Side Delts (Lateral Deltoid Cap L & R)
    SvgMusclePathSpec(
        MuscleGroup.SIDE_DELTS,
        "M 46 112 C 48 100 54 95 60 95 C 55 105 56 117 62 127 C 54 132 47 130 44 123 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.SIDE_DELTS,
        "M 194 112 C 192 100 186 95 180 95 C 185 105 184 117 178 127 C 186 132 193 130 196 123 Z"
    ),
    // Upper Arms / Triceps-Biceps front sweep (L & R)
    SvgMusclePathSpec(
        MuscleGroup.TRICEPS,
        "M 44 130 C 51 128 60 130 65 136 L 59 178 C 52 182 43 180 39 173 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.TRICEPS,
        "M 196 130 C 189 128 180 130 175 136 L 181 178 C 188 182 197 180 201 173 Z"
    ),
    // Forearms (L & R)
    SvgMusclePathSpec(
        MuscleGroup.FOREARMS,
        "M 38 183 C 45 181 53 183 56 189 L 44 238 C 38 240 31 238 28 232 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.FOREARMS,
        "M 202 183 C 195 181 187 183 184 189 L 196 238 C 202 240 209 238 212 232 Z"
    ),
    // Abs (Rectus Abdominis 6-pack sculpted columns)
    SvgMusclePathSpec(
        MuscleGroup.ABS,
        "M 101 140 L 118 140 L 118 160 L 100 160 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.ABS,
        "M 122 140 L 139 140 L 140 160 L 122 160 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.ABS,
        "M 101 164 L 118 164 L 118 186 L 102 186 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.ABS,
        "M 122 164 L 139 164 L 138 186 L 122 186 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.ABS,
        "M 103 190 L 118 190 L 118 220 C 111 220 105 212 103 190 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.ABS,
        "M 122 190 L 137 190 C 135 212 129 220 122 220 Z"
    ),
    // Obliques (External Obliques / Serratus L & R)
    SvgMusclePathSpec(
        MuscleGroup.OBLIQUES,
        "M 76 135 C 84 139 92 141 97 142 L 99 196 C 90 198 83 194 79 184 C 75 168 74 150 76 135 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.OBLIQUES,
        "M 164 135 C 156 139 148 141 143 142 L 141 196 C 150 198 157 194 161 184 C 165 168 166 150 164 135 Z"
    ),
    // Hip Flexors (V-taper Iliopsoas / TFL L & R)
    SvgMusclePathSpec(
        MuscleGroup.HIP_FLEXORS,
        "M 80 202 C 89 205 97 208 106 220 L 101 236 C 89 233 80 225 77 215 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.HIP_FLEXORS,
        "M 160 202 C 151 205 143 208 134 220 L 139 236 C 151 233 160 225 163 215 Z"
    ),
    // Quadriceps (Sculpted Teardrop Quads L & R)
    SvgMusclePathSpec(
        MuscleGroup.QUADS,
        "M 77 238 C 88 238 104 242 115 256 L 112 326 C 103 331 92 328 84 318 C 76 296 73 266 77 238 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.QUADS,
        "M 163 238 C 152 238 136 242 125 256 L 128 326 C 137 331 148 328 156 318 C 164 296 167 266 163 238 Z"
    ),
    // Calves / Tibialis front lower leg (L & R)
    SvgMusclePathSpec(
        MuscleGroup.CALVES,
        "M 85 346 C 95 344 105 346 111 354 C 112 374 108 394 102 406 C 95 408 89 404 86 394 C 82 376 82 358 85 346 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.CALVES,
        "M 155 346 C 145 344 135 346 129 354 C 128 374 132 394 138 406 C 145 408 151 404 154 394 C 158 376 158 358 155 346 Z"
    )
)

// ==================== BACK VIEW ANATOMICAL SVG MUSCLE PATHS ====================
private val backSvgMuscleSpecs = listOf(
    // Upper Back / Trapezius Diamond + Rhomboids
    SvgMusclePathSpec(
        MuscleGroup.UPPER_BACK,
        "M 111 74 L 129 74 C 143 81 157 88 164 96 C 156 114 140 132 120 148 C 100 132 84 114 76 96 C 83 88 97 81 111 74 Z"
    ),
    // Rear & Side Delts (L & R)
    SvgMusclePathSpec(
        MuscleGroup.SIDE_DELTS,
        "M 46 112 C 49 97 62 88 76 93 C 73 106 70 118 65 128 C 56 130 47 125 46 112 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.SIDE_DELTS,
        "M 194 112 C 191 97 178 88 164 93 C 167 106 170 118 175 128 C 184 130 193 125 194 112 Z"
    ),
    // Lats (Latissimus Dorsi Wing V-Taper L & R)
    SvgMusclePathSpec(
        MuscleGroup.LATS,
        "M 73 116 C 85 124 98 138 114 152 L 106 190 C 93 186 81 174 75 156 C 72 142 71 128 73 116 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.LATS,
        "M 167 116 C 155 124 142 138 126 152 L 134 190 C 147 186 159 174 165 156 C 168 142 169 128 167 116 Z"
    ),
    // Lower Back (Lumbar Erector Spinae L & R)
    SvgMusclePathSpec(
        MuscleGroup.LOWER_BACK,
        "M 103 160 L 118 156 L 118 212 L 96 208 C 96 192 98 174 103 160 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.LOWER_BACK,
        "M 137 160 L 122 156 L 122 212 L 144 208 C 144 192 142 174 137 160 Z"
    ),
    // Triceps (Posterior Horseshoe L & R)
    SvgMusclePathSpec(
        MuscleGroup.TRICEPS,
        "M 45 128 C 53 126 62 129 66 136 L 60 180 C 52 184 43 181 39 173 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.TRICEPS,
        "M 195 128 C 187 126 178 129 174 136 L 180 180 C 188 184 197 181 201 173 Z"
    ),
    // Forearms (Posterior Extensors L & R)
    SvgMusclePathSpec(
        MuscleGroup.FOREARMS,
        "M 38 183 C 45 181 53 183 56 189 L 44 238 C 38 240 31 238 28 232 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.FOREARMS,
        "M 202 183 C 195 181 187 183 184 189 L 196 238 C 202 240 209 238 212 232 Z"
    ),
    // Glutes (Gluteus Maximus L & R)
    SvgMusclePathSpec(
        MuscleGroup.GLUTES,
        "M 80 214 C 94 210 109 212 118 220 L 118 260 C 103 266 84 262 76 248 C 74 235 75 223 80 214 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.GLUTES,
        "M 160 214 C 146 210 131 212 122 220 L 122 260 C 137 266 156 262 164 248 C 166 235 165 223 160 214 Z"
    ),
    // Hamstrings (Posterior Thighs L & R)
    SvgMusclePathSpec(
        MuscleGroup.HAMSTRINGS,
        "M 77 262 C 89 266 105 266 116 262 L 112 332 C 102 336 90 333 83 324 C 77 304 75 282 77 262 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.HAMSTRINGS,
        "M 163 262 C 151 266 135 266 124 262 L 128 332 C 138 336 150 333 157 324 C 163 304 165 282 163 262 Z"
    ),
    // Calves (Gastrocnemius Diamond Heads L & R)
    SvgMusclePathSpec(
        MuscleGroup.CALVES,
        "M 84 344 C 95 340 106 342 112 350 C 115 368 110 388 102 406 C 94 406 88 400 84 388 C 80 370 80 354 84 344 Z"
    ),
    SvgMusclePathSpec(
        MuscleGroup.CALVES,
        "M 156 344 C 145 340 134 342 128 350 C 125 368 130 388 138 406 C 146 406 152 400 156 388 C 160 370 160 354 156 344 Z"
    )
)

private fun parseSvgToAndroidPath(svgData: String): android.graphics.Path {
    return PathParser().parsePathString(svgData).toPath().asAndroidPath()
}

private fun computeSvgMatrix(canvasW: Float, canvasH: Float): Matrix {
    val padding = 6f
    val availW = (canvasW - padding * 2f).coerceAtLeast(1f)
    val availH = (canvasH - padding * 2f).coerceAtLeast(1f)
    val scale = min(availW / SVG_VIEWBOX_W, availH / SVG_VIEWBOX_H)
    val dx = (canvasW - SVG_VIEWBOX_W * scale) / 2f
    val dy = (canvasH - SVG_VIEWBOX_H * scale) / 2f
    return Matrix().apply {
        postScale(scale, scale)
        postTranslate(dx, dy)
    }
}

/**
 * Custom Jetpack Compose Canvas composable that renders a detailed anatomical Human Body SVG
 * (Front and Back views) with Room-database-driven animated coloring for Volume, Recovery,
 * and Untrained states plus exact SVG-polygon tap hit-testing.
 */
@Composable
fun MuscleMapCanvas(
    isBackView: Boolean,
    mode: MuscleMapMode,
    stats: Map<MuscleGroup, MuscleStats>,
    selectedMuscle: MuscleGroup?,
    onSelectMuscle: (MuscleGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBodyFlowColors.current
    val silhouetteFill = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
    val silhouetteStroke = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
    val muscleEdgeStroke = MaterialTheme.colorScheme.background.copy(alpha = 0.65f)
    val selectedOutline = MaterialTheme.colorScheme.onBackground

    // Parse raw SVG vector paths once
    val rawSilhouettePath = remember { parseSvgToAndroidPath(BODY_SILHOUETTE_SVG) }
    val rawMuscleSpecs = remember(isBackView) {
        val specs = if (isBackView) backSvgMuscleSpecs else frontSvgMuscleSpecs
        specs.map { it.muscle to parseSvgToAndroidPath(it.svgPathData) }
    }

    // Track current Canvas pixel dimensions to transform SVG paths & build exact hit Regions
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val transformedSilhouette = remember(canvasSize, rawSilhouettePath) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@remember null
        val matrix = computeSvgMatrix(canvasSize.width.toFloat(), canvasSize.height.toFloat())
        android.graphics.Path(rawSilhouettePath).apply { transform(matrix) }.asComposePath()
    }

    val transformedRegions = remember(canvasSize, rawMuscleSpecs) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@remember emptyList()
        val matrix = computeSvgMatrix(canvasSize.width.toFloat(), canvasSize.height.toFloat())
        val clipBounds = Region(0, 0, canvasSize.width, canvasSize.height)
        rawMuscleSpecs.map { (muscle, basePath) ->
            val scaled = android.graphics.Path(basePath).apply { transform(matrix) }
            val bounds = RectF()
            scaled.computeBounds(bounds, true)
            val region = Region().apply {
                setPath(
                    scaled,
                    Region(
                        bounds.left.roundToInt().coerceAtLeast(0),
                        bounds.top.roundToInt().coerceAtLeast(0),
                        bounds.right.roundToInt().coerceAtMost(canvasSize.width),
                        bounds.bottom.roundToInt().coerceAtMost(canvasSize.height)
                    )
                )
                op(clipBounds, Region.Op.INTERSECT)
            }
            TransformedMuscleRegion(
                muscle = muscle,
                composePath = scaled.asComposePath(),
                hitRegion = region
            )
        }
    }

    // Smoothly animate each muscle group's fill color when switching modes or Room DB updates
    val animatedColors: Map<MuscleGroup, Color> = MuscleGroup.entries.associateWith { muscle ->
        val targetColor = resolveMuscleStateColor(
            mode = mode,
            stats = stats[muscle],
            muscleBase = ext.muscleBase,
            accentLime = ext.accentLime,
            recoveryGreen = ext.recoveryGreen,
            recoveryAmber = ext.recoveryAmber,
            alertCoral = ext.alertCoral
        )
        val animated by animateColorAsState(
            targetValue = targetColor,
            animationSpec = tween(durationMillis = 320),
            label = "muscle_color_${muscle.name}"
        )
        animated
    }

    Box(
        modifier = modifier
            .semantics {
                contentDescription = if (isBackView) {
                    "Anatomical back muscle map in ${mode.name.lowercase()} mode"
                } else {
                    "Anatomical front muscle map in ${mode.name.lowercase()} mode"
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(transformedRegions) {
                    detectTapGestures { tap ->
                        val tx = tap.x.roundToInt()
                        val ty = tap.y.roundToInt()
                        val hit = transformedRegions.firstOrNull { region ->
                            region.hitRegion.contains(tx, ty)
                        }
                        if (hit != null) {
                            onSelectMuscle(hit.muscle)
                        }
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            val scale = min((w - 12f) / SVG_VIEWBOX_W, (h - 12f) / SVG_VIEWBOX_H)
            val dx = (w - SVG_VIEWBOX_W * scale) / 2f
            val dy = (h - SVG_VIEWBOX_H * scale) / 2f

            // 1. Draw full human anatomical SVG silhouette + contour
            transformedSilhouette?.let { bodyPath ->
                drawPath(path = bodyPath, color = silhouetteFill)
                drawPath(
                    path = bodyPath,
                    color = silhouetteStroke,
                    style = Stroke(width = 1.6f * scale.coerceIn(0.6f, 1.5f), join = StrokeJoin.Round)
                )
            }

            // 2. Subtle anatomical reference lines (center spine / sternum / knee creases)
            val centerX = dx + 120f * scale
            if (isBackView) {
                drawLine(
                    color = silhouetteStroke.copy(alpha = 0.25f),
                    start = Offset(centerX, dy + 78f * scale),
                    end = Offset(centerX, dy + 220f * scale),
                    strokeWidth = 1.2f * scale,
                    cap = StrokeCap.Round
                )
            } else {
                // Collarbone contour
                drawLine(
                    color = silhouetteStroke.copy(alpha = 0.30f),
                    start = Offset(dx + 86f * scale, dy + 86f * scale),
                    end = Offset(dx + 154f * scale, dy + 86f * scale),
                    strokeWidth = 1.3f * scale,
                    cap = StrokeCap.Round
                )
            }

            // 3. Draw every SVG anatomical muscle group with state-based color from Room DB
            transformedRegions.forEach { region ->
                val fill = animatedColors[region.muscle] ?: ext.muscleBase
                val ms = stats[region.muscle]
                val isHighVolume = mode == MuscleMapMode.VOLUME && (ms?.setsLast7Days ?: 0f) >= 9f

                drawPath(path = region.composePath, color = fill)
                drawPath(
                    path = region.composePath,
                    color = if (isHighVolume) ext.accentLime else muscleEdgeStroke,
                    style = Stroke(
                        width = if (isHighVolume) 1.5f * scale else 1.1f * scale,
                        join = StrokeJoin.Round
                    )
                )
            }

            // 4. Draw crisp selection highlight on top so selected muscle stands out clearly
            if (selectedMuscle != null) {
                transformedRegions
                    .filter { it.muscle == selectedMuscle }
                    .forEach { region ->
                        drawPath(
                            path = region.composePath,
                            color = selectedOutline,
                            style = Stroke(
                                width = 2.6f * scale.coerceIn(0.8f, 1.8f),
                                join = StrokeJoin.Round,
                                cap = StrokeCap.Round
                            )
                        )
                    }
            }
        }
    }
}

/**
 * Resolves exact state-based color from Room-backed MuscleStats for Volume, Recovery, and Untrained modes.
 */
private fun resolveMuscleStateColor(
    mode: MuscleMapMode,
    stats: MuscleStats?,
    muscleBase: Color,
    accentLime: Color,
    recoveryGreen: Color,
    recoveryAmber: Color,
    alertCoral: Color
): Color {
    return when (mode) {
        MuscleMapMode.VOLUME -> {
            val sets = stats?.setsLast7Days ?: 0f
            when {
                sets <= 0.1f -> muscleBase
                sets < 3f -> lerp(muscleBase, accentLime, 0.38f)
                sets < 6f -> lerp(muscleBase, accentLime, 0.65f)
                sets < 9f -> lerp(muscleBase, accentLime, 0.86f)
                else -> accentLime
            }
        }
        MuscleMapMode.RECOVERY -> {
            val hours = stats?.hoursSinceTrained
            if (hours == null) {
                // Fresh / never fatigued recently: subtle ready green tint
                lerp(muscleBase, recoveryGreen, 0.42f)
            } else {
                val pct = (stats.recoveryPercent).coerceIn(0, 100) / 100f
                when {
                    pct < 0.45f -> {
                        val t = (pct / 0.45f).coerceIn(0f, 1f)
                        lerp(alertCoral, recoveryAmber, t * 0.55f)
                    }
                    pct < 0.80f -> {
                        val t = ((pct - 0.45f) / 0.35f).coerceIn(0f, 1f)
                        lerp(recoveryAmber, accentLime, t * 0.75f)
                    }
                    else -> {
                        val t = ((pct - 0.80f) / 0.20f).coerceIn(0f, 1f)
                        lerp(accentLime, recoveryGreen, t)
                    }
                }
            }
        }
        MuscleMapMode.UNTRAINED -> {
            if (stats == null || stats.isUntrained14Days) {
                alertCoral.copy(alpha = 0.88f)
            } else {
                muscleBase.copy(alpha = 0.72f)
            }
        }
    }
}

fun muscleDisplayName(muscle: MuscleGroup): String = when (muscle) {
    MuscleGroup.CHEST -> "Chest"
    MuscleGroup.FRONT_DELTS -> "Front Delts"
    MuscleGroup.SIDE_DELTS -> "Side / Rear Delts"
    MuscleGroup.TRICEPS -> "Triceps"
    MuscleGroup.UPPER_BACK -> "Upper Back & Traps"
    MuscleGroup.LATS -> "Lats"
    MuscleGroup.LOWER_BACK -> "Lower Back"
    MuscleGroup.GLUTES -> "Glutes"
    MuscleGroup.QUADS -> "Quadriceps"
    MuscleGroup.HAMSTRINGS -> "Hamstrings"
    MuscleGroup.CALVES -> "Calves"
    MuscleGroup.ABS -> "Abs"
    MuscleGroup.OBLIQUES -> "Obliques"
    MuscleGroup.HIP_FLEXORS -> "Hip Flexors"
    MuscleGroup.FOREARMS -> "Forearms"
}
