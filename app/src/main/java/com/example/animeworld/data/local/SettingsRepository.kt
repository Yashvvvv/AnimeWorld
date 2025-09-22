package com.example.animeworld.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    companion object {
        private val SHOW_IMAGES = booleanPreferencesKey("show_images")
        private val THEME_STYLE = stringPreferencesKey("theme_style") // System, Dynamic, Sakura, Midnight, Neon
    }

    val showImagesFlow: Flow<Boolean> = context.dataStore.data.map { prefs: Preferences ->
        prefs[SHOW_IMAGES] ?: true
    }

    val themeStyleFlow: Flow<String> = context.dataStore.data.map { prefs: Preferences ->
        prefs[THEME_STYLE] ?: "System"
    }

    suspend fun setShowImages(show: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[SHOW_IMAGES] = show
        }
    }

    suspend fun setThemeStyle(style: String) {
        context.dataStore.edit { prefs ->
            prefs[THEME_STYLE] = style
        }
    }
}
