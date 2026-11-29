package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.domain.TrainingCalculators
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Compact Android Home Screen Widget for BodyFlow.
 * Reads directly from the local Room database to display:
 * - Current consecutive daily streak
 * - Overall muscle recovery % (with color-coded indicator and progress bar)
 * - One-tap "Start 20-Min Session" button launching directly into an active workout.
 */
class BodyFlowWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val snapshot = loadWidgetSnapshot(appContext)
                for (widgetId in appWidgetIds) {
                    val views = buildRemoteViews(appContext, snapshot)
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, BodyFlowWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                onUpdate(context, appWidgetManager, ids)
            }
        }
    }

    companion object {
        const val ACTION_START_20MIN_SESSION = "com.example.action.START_20MIN_SESSION"
        const val ACTION_OPEN_MUSCLE_MAP = "com.example.action.OPEN_MUSCLE_MAP"
        const val ACTION_REFRESH_WIDGET = "com.example.action.REFRESH_BODYFLOW_WIDGET"

        private data class WidgetSnapshot(
            val streakDays: Int,
            val recoveryPercent: Int
        )

        private suspend fun loadWidgetSnapshot(context: Context): WidgetSnapshot {
            val db = AppDatabase.getInstance(context)
            val sessions = db.workoutDao().getAllSessionsSync()
            val sets = db.workoutDao().getAllSetsSync()
            val exercises = db.exerciseDao().getAllSync()
            val exById = exercises.associateBy { it.id }

            val streak = TrainingCalculators.computeDailyStreak(sessions)
            val muscleStats = TrainingCalculators.computeMuscleStats(
                sessions = sessions,
                sets = sets,
                exercisesById = exById
            )
            val overallRecovery = TrainingCalculators.computeOverallRecoveryPercent(muscleStats)
            return WidgetSnapshot(
                streakDays = streak,
                recoveryPercent = overallRecovery
            )
        }

        private fun buildRemoteViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_bodyflow)

            // Streak display
            views.setTextViewText(R.id.widget_streak_value, "${snapshot.streakDays}d")

            // Muscle recovery % display + dynamic color state
            val recoveryColor = when {
                snapshot.recoveryPercent >= 85 -> Color.parseColor("#22C55E")
                snapshot.recoveryPercent >= 55 -> Color.parseColor("#F59E0B")
                else -> Color.parseColor("#FF5A36")
            }
            val recoverySub = when {
                snapshot.recoveryPercent >= 85 -> "Ready to Train"
                snapshot.recoveryPercent >= 55 -> "Recovering"
                else -> "Rest Needed"
            }
            views.setTextViewText(R.id.widget_recovery_value, "${snapshot.recoveryPercent}%")
            views.setTextColor(R.id.widget_recovery_value, recoveryColor)
            views.setTextViewText(R.id.widget_recovery_sublabel, recoverySub)
            views.setProgressBar(R.id.widget_recovery_bar, 100, snapshot.recoveryPercent, false)

            // Tap root / streak -> open app Home
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPending = PendingIntent.getActivity(
                context,
                1001,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openAppPending)
            views.setOnClickPendingIntent(R.id.widget_streak_tile, openAppPending)

            // Tap recovery tile -> jump straight to Muscle Map in Progress tab
            val openMapIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_OPEN_MUSCLE_MAP
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openMapPending = PendingIntent.getActivity(
                context,
                1002,
                openMapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_recovery_tile, openMapPending)

            // One-tap Start 20-Min Session button
            val startSessionIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_START_20MIN_SESSION
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val startSessionPending = PendingIntent.getActivity(
                context,
                1003,
                startSessionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_start_button, startSessionPending)

            return views
        }

        /**
         * Triggers a fresh Room-backed update for all placed BodyFlow Home Screen Widgets.
         */
        fun requestWidgetUpdate(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, BodyFlowWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return

            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                val snapshot = loadWidgetSnapshot(appContext)
                for (id in ids) {
                    val views = buildRemoteViews(appContext, snapshot)
                    manager.updateAppWidget(id, views)
                }
            }
        }

        /**
         * Requests the Android launcher to pin the BodyFlow Home Screen Widget (API 26+).
         * Returns true if the pin request dialog was launched.
         */
        fun requestPinWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            val appWidgetManager = AppWidgetManager.getInstance(context)
            if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, BodyFlowWidgetProvider::class.java)
            return appWidgetManager.requestPinAppWidget(provider, null, null)
        }
    }
}
