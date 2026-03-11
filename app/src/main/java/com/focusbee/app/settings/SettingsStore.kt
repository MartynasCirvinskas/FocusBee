package com.focusbee.app.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "focusbee_settings")

data class TimerSettings(
    val focusMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val sessionsBeforeLongBreak: Int = 4
)

object SettingsKeys {
    val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
    val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
    val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
    val SESSIONS_BEFORE_LONG_BREAK = intPreferencesKey("sessions_before_long_break")
}

class SettingsStore(private val context: Context) {

    val settingsFlow: Flow<TimerSettings> = context.dataStore.data.map { prefs ->
        TimerSettings(
            focusMinutes = prefs[SettingsKeys.FOCUS_MINUTES] ?: 25,
            shortBreakMinutes = prefs[SettingsKeys.SHORT_BREAK_MINUTES] ?: 5,
            longBreakMinutes = prefs[SettingsKeys.LONG_BREAK_MINUTES] ?: 15,
            sessionsBeforeLongBreak = prefs[SettingsKeys.SESSIONS_BEFORE_LONG_BREAK] ?: 4
        )
    }

    suspend fun saveSettings(settings: TimerSettings) {
        context.dataStore.edit { prefs ->
            prefs[SettingsKeys.FOCUS_MINUTES] = settings.focusMinutes
            prefs[SettingsKeys.SHORT_BREAK_MINUTES] = settings.shortBreakMinutes
            prefs[SettingsKeys.LONG_BREAK_MINUTES] = settings.longBreakMinutes
            prefs[SettingsKeys.SESSIONS_BEFORE_LONG_BREAK] = settings.sessionsBeforeLongBreak
        }
    }
}
