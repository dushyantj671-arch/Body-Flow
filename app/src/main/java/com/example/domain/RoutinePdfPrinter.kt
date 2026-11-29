package com.example.domain

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.data.ExerciseCategory
import com.example.data.ExerciseEntity
import com.example.data.RoutineEntity
import com.example.data.RoutineItemEntity
import com.example.data.TrackingType
import java.io.FileOutputStream

object RoutinePdfPrinter {

    fun printRoutine(
        context: Context,
        routine: RoutineEntity,
        items: List<RoutineItemEntity>,
        exercisesById: Map<String, ExerciseEntity>,
        activeByCategory: Map<ExerciseCategory, ExerciseEntity>,
        isDeload: Boolean
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "BodyFlow - ${routine.name}"
        val adapter = RoutinePrintAdapter(
            routine = routine,
            items = items,
            exercisesById = exercisesById,
            activeByCategory = activeByCategory,
            isDeload = isDeload
        )
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    private class RoutinePrintAdapter(
        private val routine: RoutineEntity,
        private val items: List<RoutineItemEntity>,
        private val exercisesById: Map<String, ExerciseEntity>,
        private val activeByCategory: Map<ExerciseCategory, ExerciseEntity>,
        private val isDeload: Boolean
    ) : PrintDocumentAdapter() {

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("bodyflow_${routine.id}.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 72dpi
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0B0D10")
                textSize = 22f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 11f
            }
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4D7C0F")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val headerBgPaint = Paint().apply {
                color = Color.parseColor("#0B0D10")
                style = Paint.Style.FILL
            }
            val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyRegular = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 9.5f
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 1f
            }

            var y = 48f
            canvas.drawText("BODYFLOW  •  ZERO-EQUIPMENT CALISTHENICS", 36f, y, badgePaint)
            y += 26f
            canvas.drawText(routine.name, 36f, y, titlePaint)
            y += 18f

            val est = TrainingCalculators.estimateRoutineDuration(
                items, routine.autoAdaptLevels, isDeload, exercisesById, activeByCategory
            )
            val metaLine = buildString {
                append("Estimated Duration: ${TrainingCalculators.formatDurationMMSS(est.totalSeconds)}")
                if (routine.autoAdaptLevels) append("  |  Auto-Adapted Levels")
                if (isDeload) append("  |  DELOAD WEEK (-35%)")
            }
            canvas.drawText(metaLine, 36f, y, subtitlePaint)
            y += 24f

            // Table header bar
            canvas.drawRect(36f, y, 559f, y + 24f, headerBgPaint)
            canvas.drawText("#", 44f, y + 16f, headerTextPaint)
            canvas.drawText("EXERCISE", 70f, y + 16f, headerTextPaint)
            canvas.drawText("LVL", 275f, y + 16f, headerTextPaint)
            canvas.drawText("SETS × TARGET", 320f, y + 16f, headerTextPaint)
            canvas.drawText("REST", 445f, y + 16f, headerTextPaint)
            canvas.drawText("LOG", 500f, y + 16f, headerTextPaint)
            y += 38f

            items.forEachIndexed { idx, item ->
                if (y > 780f) return@forEachIndexed
                val ex = TrainingCalculators.resolveExercise(item, routine.autoAdaptLevels, exercisesById, activeByCategory)
                val sets = TrainingCalculators.deloadSets(item.workingSets, isDeload)
                val target = TrainingCalculators.deloadTarget(
                    if (routine.autoAdaptLevels && ex != null) ex.masteryTarget else item.targetValue,
                    isDeload
                )
                val unit = when (ex?.trackingTypeEnum()) {
                    TrackingType.HOLD_SECONDS -> "s hold"
                    TrackingType.UNILATERAL_REPS -> "/side"
                    else -> " reps"
                }
                val prefix = if (item.supersetGroupId != null) "[${item.supersetGroupId}] " else ""
                val warmupNote = if (item.warmupSets > 0) " (+${item.warmupSets}W)" else ""

                canvas.drawText("${idx + 1}", 44f, y, bodyBold)
                canvas.drawText((prefix + (ex?.name ?: item.exerciseId)).take(30), 70f, y, bodyBold)
                canvas.drawText(if ((ex?.level ?: 0) > 0) "L${ex?.level}" else "Custom", 275f, y, bodyRegular)
                canvas.drawText("${sets} × ${target}${unit}${warmupNote}", 320f, y, bodyBold)
                canvas.drawText("${item.restSeconds}s", 445f, y, bodyRegular)
                canvas.drawText("☐ ☐ ☐", 498f, y, bodyRegular)

                y += 14f
                val cue = (ex?.formCue ?: "").take(88)
                canvas.drawText("Cue: $cue", 70f, y, bodyRegular)
                y += 12f
                canvas.drawLine(36f, y, 559f, y, linePaint)
                y += 18f
            }

            canvas.drawText("Printed offline from BodyFlow • No equipment required", 36f, 816f, subtitlePaint)
            pdf.finishPage(page)

            try {
                FileOutputStream(destination.fileDescriptor).use { out ->
                    pdf.writeTo(out)
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            } finally {
                pdf.close()
            }
        }
    }
}
