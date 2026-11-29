package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.example.ui.BodyFlowApp
import com.example.widget.BodyFlowWidgetProvider

class MainActivity : ComponentActivity() {

    private var startSessionTrigger by mutableIntStateOf(0)
    private var openMuscleMapTrigger by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyEdgeToEdgeBars(darkMode = true)
        handleLaunchIntent(intent)
        setContent {
            BodyFlowApp(
                startSessionTrigger = startSessionTrigger,
                openMuscleMapTrigger = openMuscleMapTrigger,
                onDarkModeChanged = { isDark ->
                    applyEdgeToEdgeBars(darkMode = isDark)
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        when (intent?.action) {
            BodyFlowWidgetProvider.ACTION_START_20MIN_SESSION -> {
                startSessionTrigger++
                intent.action = null
            }
            BodyFlowWidgetProvider.ACTION_OPEN_MUSCLE_MAP -> {
                openMuscleMapTrigger++
                intent.action = null
            }
        }
    }

    private fun applyEdgeToEdgeBars(darkMode: Boolean) {
        if (darkMode) {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
            )
        } else {
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            )
        }
    }
}
