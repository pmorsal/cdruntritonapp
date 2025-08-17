package com.example.cdruntriton.ui.configuracion

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cdruntriton.ui.theme.ThemeMode
import com.example.cdruntriton.ui.theme.ThemePreferences
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ConfigViewModel(application: Application) : AndroidViewModel(application) {

    private val context = getApplication<Application>().applicationContext

    // 🎨 Tema
    val themeMode: Flow<ThemeMode> = ThemePreferences.getThemeMode(context).map { mode ->
        when (mode) {
            0 -> ThemeMode.LIGHT
            1 -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }

    fun setThemeMode(theme: ThemeMode) {
        viewModelScope.launch {
            ThemePreferences.setThemeMode(
                context,
                when (theme) {
                    ThemeMode.LIGHT -> 0
                    ThemeMode.DARK -> 1
                    ThemeMode.SYSTEM -> 2
                }
            )
        }
    }

    // 🌍 Idioma
    val language: Flow<String> = ThemePreferences.getLanguage(context)

    fun setLanguage(language: String) {
        viewModelScope.launch {
            ThemePreferences.setLanguage(context, language)
        }
    }

    // 🔔 Notificaciones
    val notificationsEnabled: Flow<Boolean> = ThemePreferences.getNotificationsEnabled(context)

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            ThemePreferences.setNotificationsEnabled(context, enabled)
        }
    }
}
