package com.example.cdruntriton.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import java.io.IOException

// 🔥 Definir DataStore como Singleton
private val Context.dataStore by preferencesDataStore(name = "settings")

object ThemePreferences {
    private val THEME_KEY = intPreferencesKey("theme_mode")
    private val LANGUAGE_KEY = stringPreferencesKey("language")
    private val NOTIFICATIONS_KEY = booleanPreferencesKey("notifications_enabled")

    // 📌 Obtener modo de tema
    fun getThemeMode(context: Context): Flow<Int> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) }
        .map { preferences -> preferences[THEME_KEY] ?: 2 }

    suspend fun setThemeMode(context: Context, mode: Int) {
        context.dataStore.edit { it[THEME_KEY] = mode }
    }

    // 🌍 Obtener idioma
    fun getLanguage(context: Context): Flow<String> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) }
        .map { preferences -> preferences[LANGUAGE_KEY] ?: "es" } // Default Español

    suspend fun setLanguage(context: Context, language: String) {
        context.dataStore.edit { it[LANGUAGE_KEY] = language }
    }

    // 🔔 Obtener notificaciones activadas/desactivadas
    fun getNotificationsEnabled(context: Context): Flow<Boolean> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) }
        .map { preferences -> preferences[NOTIFICATIONS_KEY] ?: true } // Default Activado

    suspend fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_KEY] = enabled }
    }
}
