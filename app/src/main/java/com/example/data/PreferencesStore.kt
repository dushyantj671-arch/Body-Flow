package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bodyFlowDataStore by preferencesDataStore(name = "bodyflow_preferences")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language_code")
        val MOD_BODY_WEIGHT = booleanPreferencesKey("mod_body_weight")
        val MOD_PROGRESS_PHOTOS = booleanPreferencesKey("mod_progress_photos")
        val MOD_MUSCLE_MAP = booleanPreferencesKey("mod_muscle_map")
        val MOD_FORM_QUALITY = booleanPreferencesKey("mod_form_quality")
        val MOD_DELOADS = booleanPreferencesKey("mod_deloads")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val DEFAULT_REST = intPreferencesKey("default_rest_seconds")
        val REST_AUDIO = booleanPreferencesKey("rest_audio_beep")
        val REST_FLASH = booleanPreferencesKey("rest_screen_flash")
        val DELOAD_ACTIVE = booleanPreferencesKey("deload_week_active")
        val WEIGHT_UNIT_KG = booleanPreferencesKey("weight_unit_kg")
        val GOAL_WEIGHT_KG = doublePreferencesKey("goal_weight_kg")
        val ACTIVE_ROUTINE_ID = stringPreferencesKey("active_routine_id")
        val ROTATION_DAY = intPreferencesKey("rotation_day_index")
    }

    val preferencesFlow: Flow<AppPreferences> = context.bodyFlowDataStore.data.map { p ->
        AppPreferences(
            darkMode = p[Keys.DARK_MODE] ?: true,
            languageCode = p[Keys.LANGUAGE] ?: "en",
            moduleBodyWeight = p[Keys.MOD_BODY_WEIGHT] ?: true,
            moduleProgressPhotos = p[Keys.MOD_PROGRESS_PHOTOS] ?: true,
            moduleMuscleMap = p[Keys.MOD_MUSCLE_MAP] ?: true,
            moduleFormQuality = p[Keys.MOD_FORM_QUALITY] ?: true,
            moduleDeloads = p[Keys.MOD_DELOADS] ?: true,
            keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
            defaultRestSeconds = p[Keys.DEFAULT_REST] ?: 45,
            restAudioBeep = p[Keys.REST_AUDIO] ?: true,
            restScreenFlash = p[Keys.REST_FLASH] ?: true,
            deloadWeekActive = p[Keys.DELOAD_ACTIVE] ?: false,
            weightUnitKg = p[Keys.WEIGHT_UNIT_KG] ?: true,
            goalWeightKg = p[Keys.GOAL_WEIGHT_KG],
            activeRoutineId = p[Keys.ACTIVE_ROUTINE_ID] ?: "routine_full_body",
            rotationDayIndex = p[Keys.ROTATION_DAY] ?: 0
        )
    }

    suspend fun update(transform: (AppPreferences) -> AppPreferences) {
        context.bodyFlowDataStore.edit { p ->
            val current = AppPreferences(
                darkMode = p[Keys.DARK_MODE] ?: true,
                languageCode = p[Keys.LANGUAGE] ?: "en",
                moduleBodyWeight = p[Keys.MOD_BODY_WEIGHT] ?: true,
                moduleProgressPhotos = p[Keys.MOD_PROGRESS_PHOTOS] ?: true,
                moduleMuscleMap = p[Keys.MOD_MUSCLE_MAP] ?: true,
                moduleFormQuality = p[Keys.MOD_FORM_QUALITY] ?: true,
                moduleDeloads = p[Keys.MOD_DELOADS] ?: true,
                keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
                defaultRestSeconds = p[Keys.DEFAULT_REST] ?: 45,
                restAudioBeep = p[Keys.REST_AUDIO] ?: true,
                restScreenFlash = p[Keys.REST_FLASH] ?: true,
                deloadWeekActive = p[Keys.DELOAD_ACTIVE] ?: false,
                weightUnitKg = p[Keys.WEIGHT_UNIT_KG] ?: true,
                goalWeightKg = p[Keys.GOAL_WEIGHT_KG],
                activeRoutineId = p[Keys.ACTIVE_ROUTINE_ID] ?: "routine_full_body",
                rotationDayIndex = p[Keys.ROTATION_DAY] ?: 0
            )
            val updated = transform(current)
            p[Keys.DARK_MODE] = updated.darkMode
            p[Keys.LANGUAGE] = updated.languageCode
            p[Keys.MOD_BODY_WEIGHT] = updated.moduleBodyWeight
            p[Keys.MOD_PROGRESS_PHOTOS] = updated.moduleProgressPhotos
            p[Keys.MOD_MUSCLE_MAP] = updated.moduleMuscleMap
            p[Keys.MOD_FORM_QUALITY] = updated.moduleFormQuality
            p[Keys.MOD_DELOADS] = updated.moduleDeloads
            p[Keys.KEEP_SCREEN_ON] = updated.keepScreenOn
            p[Keys.DEFAULT_REST] = updated.defaultRestSeconds
            p[Keys.REST_AUDIO] = updated.restAudioBeep
            p[Keys.REST_FLASH] = updated.restScreenFlash
            p[Keys.DELOAD_ACTIVE] = updated.deloadWeekActive
            p[Keys.WEIGHT_UNIT_KG] = updated.weightUnitKg
            if (updated.goalWeightKg != null) {
                p[Keys.GOAL_WEIGHT_KG] = updated.goalWeightKg
            } else {
                p.remove(Keys.GOAL_WEIGHT_KG)
            }
            p[Keys.ACTIVE_ROUTINE_ID] = updated.activeRoutineId
            p[Keys.ROTATION_DAY] = updated.rotationDayIndex
        }
    }
}
