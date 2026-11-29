package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BodyWeightEntity
import com.example.data.ProgressPhotoEntity
import com.example.ui.theme.LocalBodyFlowColors
import com.example.ui.theme.MonoMetricSmall
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun BodyWeightTrendChart(
    entries: List<BodyWeightEntity>,
    goalWeightKg: Double?,
    unitKg: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = LocalBodyFlowColors.current
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val lime = ext.accentLime
    val cyan = ext.holdCyan
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest

    val displayValues = entries.map { if (unitKg) it.weightKg else it.weightKg * 2.20462 }
    val displayGoal = goalWeightKg?.let { if (unitKg) it else it * 2.20462 }
    val allVals = displayValues + listOfNotNull(displayGoal)
    val minVal = ((allVals.minOrNull() ?: 60.0) - 2.0).coerceAtLeast(20.0)
    val maxVal = (allVals.maxOrNull() ?: 80.0) + 2.0
    val span = (maxVal - minVal).coerceAtLeast(1.0)
    val unitStr = if (unitKg) "kg" else "lb"

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "%.1f %s".format(maxVal, unitStr),
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (displayGoal != null) {
                Text(
                    text = "Goal: %.1f %s".format(displayGoal, unitStr),
                    style = MonoMetricSmall,
                    color = cyan
                )
            }
            Text(
                text = "%.1f %s".format(minVal, unitStr),
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(surfaceColor)
                .padding(12.dp)
        ) {
            val w = size.width
            val h = size.height

            // Horizontal reference lines
            for (i in 0..3) {
                val y = h * i / 3f
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }

            // Goal dashed line
            if (displayGoal != null) {
                val gy = h - (((displayGoal - minVal) / span).toFloat() * h)
                drawLine(
                    color = cyan,
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 2.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                )
            }

            if (displayValues.isEmpty()) return@Canvas

            val points = displayValues.mapIndexed { idx, v ->
                val x = if (displayValues.size == 1) w / 2f else (idx.toFloat() / (displayValues.size - 1)) * w
                val y = h - (((v - minVal) / span).toFloat() * h)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val areaPath = Path().apply {
                    moveTo(points.first().x, h)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, h)
                    close()
                }
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(listOf(lime.copy(alpha = 0.28f), lime.copy(alpha = 0.0f)))
                )

                val linePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = linePath,
                    color = lime,
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
            }

            points.forEach { pt ->
                drawCircle(color = surfaceColor, radius = 6.5f, center = pt)
                drawCircle(color = lime, radius = 4.5f, center = pt)
            }
        }
    }
}

@Composable
fun ActivityHeatmapGrid(
    dayCounts: List<Pair<Int, Int>>,
    modifier: Modifier = Modifier
) {
    val ext = LocalBodyFlowColors.current
    val weeks = remember(dayCounts) { dayCounts.chunked(7) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        weeks.forEach { week ->
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { (_, count) ->
                    val cellColor = when {
                        count <= 0 -> ext.muscleBase.copy(alpha = 0.55f)
                        count == 1 -> ext.accentLime.copy(alpha = 0.65f)
                        else -> ext.accentLime
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(cellColor)
                    )
                }
            }
        }
    }
}

@Composable
fun BeforeAfterPhotoSlider(
    beforePhoto: ProgressPhotoEntity,
    afterPhoto: ProgressPhotoEntity,
    modifier: Modifier = Modifier
) {
    var fraction by remember(beforePhoto.id, afterPhoto.id) { mutableFloatStateOf(0.5f) }
    var containerWidthPx by remember { mutableFloatStateOf(1f) }
    val density = LocalDensity.current
    val ext = LocalBodyFlowColors.current
    val dateFmt = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, ext.hairlineBorder, RoundedCornerShape(16.dp))
            .onSizeChanged { containerWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    fraction = (fraction + dragAmount / containerWidthPx).coerceIn(0.06f, 0.94f)
                }
            }
    ) {
        // After image (full background)
        AsyncImage(
            model = File(afterPhoto.filePath),
            contentDescription = "After progress photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Before image (clipped left fraction)
        val clipWidthDp = with(density) { (containerWidthPx * fraction).toDp() }
        Box(
            modifier = Modifier
                .width(clipWidthDp)
                .fillMaxHeight()
                .clipToBounds()
        ) {
            AsyncImage(
                model = File(beforePhoto.filePath),
                contentDescription = "Before progress photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(with(density) { containerWidthPx.toDp() })
                    .fillMaxHeight()
            )
        }

        // Vertical slider divider
        val handleX = (containerWidthPx * fraction).roundToInt()
        Box(
            modifier = Modifier
                .offset { IntOffset(handleX - 1, 0) }
                .width(2.dp)
                .fillMaxHeight()
                .background(ext.accentLime)
        )

        // Draggable handle pill
        Surface(
            shape = CircleShape,
            color = ext.accentLime,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(handleX - with(density) { 18.dp.roundToPx() }, 0) }
                .size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = "Drag to compare Before and After",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Date pills
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Text(
                text = "BEFORE • ${dateFmt.format(Date(beforePhoto.timestampMillis))}",
                style = MonoMetricSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Text(
                text = "AFTER • ${dateFmt.format(Date(afterPhoto.timestampMillis))}",
                style = MonoMetricSmall,
                color = ext.accentLime,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
