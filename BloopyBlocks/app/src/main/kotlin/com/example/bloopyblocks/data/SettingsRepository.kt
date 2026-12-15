package com.example.bloopyblocks.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// the notebook on the phone where the settings are saved, it stays even when the app closes
private val Context.settingsDataStore by preferencesDataStore(name = "settings")

// reads and saves all the Settings choices
class SettingsRepository(private val context: Context) {

    //  the names of the things we write in the notebook
    private val soundKey = booleanPreferencesKey("sound_on")
    private val vibrationKey = booleanPreferencesKey("vibration_on")
    private val languageKey = stringPreferencesKey("language")
    private val bigTextKey = booleanPreferencesKey("big_text")
    private val themeKey = stringPreferencesKey("theme")

    // reads Sound, it's on if nothing was saved yet
    val isSoundOn: Flow<Boolean> = context.settingsDataStore.data.map { saved ->
        saved[soundKey] ?: true
    }

    // reads Vibration, it's on if nothing was saved yet
    val isVibrationOn: Flow<Boolean> = context.settingsDataStore.data.map { saved ->
        saved[vibrationKey] ?: true
    }

    // reads the language, English if nothing was picked yet
    val language: Flow<String> = context.settingsDataStore.data.map { saved ->
        saved[languageKey] ?: "en"
    }

    // reads Big text, it's off if nothing was saved yet
    val isBigText: Flow<Boolean> = context.settingsDataStore.data.map { saved ->
        saved[bigTextKey] ?: false
    }

    // the theme stays on light for now until every screen supports dark mode
    // when it's ready, change it back to: saved[themeKey] ?: "system"
    val theme: Flow<String> = context.settingsDataStore.data.map { "light" }
    // saves Sound when the kid flips the switch
    suspend fun setSoundOn(isOn: Boolean) {
        context.settingsDataStore.edit { saved -> saved[soundKey] = isOn }
    }

    // saves Vibration when the kid flips the switch
    suspend fun setVibrationOn(isOn: Boolean) {
        context.settingsDataStore.edit { saved -> saved[vibrationKey] = isOn }
    }

    // saves the language when the kid picks one
    suspend fun setLanguage(code: String) {
        context.settingsDataStore.edit { saved -> saved[languageKey] = code }
    }

    // saves Big text when the kid flips the switch
    suspend fun setBigText(isOn: Boolean) {
        context.settingsDataStore.edit { saved -> saved[bigTextKey] = isOn }
    }

    // saves the theme when the kid picks one
    suspend fun setTheme(mode: String) {
        context.settingsDataStore.edit { saved -> saved[themeKey] = mode }
    }
}