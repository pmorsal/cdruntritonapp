package com.example.cdruntriton.ui.configuracion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.ThemeMode
import com.example.cdruntriton.ui.theme.robotoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigAppScreen(navController: NavHostController, viewModel: ConfigViewModel = viewModel()) {
    val themeMode by viewModel.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
    val language by viewModel.language.collectAsState(initial = "Español")
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState(initial = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Configuración",
                        color = Color.White,
                        fontFamily = robotoFontFamily
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(
                    Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor))
                )
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Preferencias", style = MaterialTheme.typography.titleLarge)

            ThemeSelector(themeMode) { newTheme ->
                viewModel.setThemeMode(newTheme)
            }

            LanguageSelector(language) { newLanguage ->
                viewModel.setLanguage(newLanguage)
            }

            NotificationToggle(notificationsEnabled) { isEnabled ->
                viewModel.setNotificationsEnabled(isEnabled)
            }
        }
    }
}
@Composable
fun ThemeSelector(currentTheme: ThemeMode, onThemeChange: (ThemeMode) -> Unit) {
    Column {
        Text("Tema de la aplicación")

        var selectedOption by remember { mutableStateOf(currentTheme) }

        SingleChoiceSegmentedButtonRow {
            listOf("Claro", "Oscuro", "Automático").forEachIndexed { index, text ->
                SegmentedButton(
                    selected = selectedOption == when (index) {
                        0 -> ThemeMode.LIGHT
                        1 -> ThemeMode.DARK
                        else -> ThemeMode.SYSTEM
                    },
                    onClick = {
                        selectedOption = when (index) {
                            0 -> ThemeMode.LIGHT
                            1 -> ThemeMode.DARK
                            else -> ThemeMode.SYSTEM
                        }
                        onThemeChange(selectedOption)
                    },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text)
                }
            }
        }
    }
}


@Composable
fun LanguageSelector(currentLanguage: String, onLanguageChange: (String) -> Unit) {
    val languages = listOf("Español", "Inglés")
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text("Idioma de la aplicación")
        Button(onClick = { expanded = true }) {
            Text(currentLanguage)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            languages.forEach { language ->
                DropdownMenuItem(text = { Text(language) }, onClick = {
                    expanded = false
                    onLanguageChange(language)
                })
            }
        }
    }
}

@Composable
fun NotificationToggle(enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Notificaciones")
        Switch(checked = enabled, onCheckedChange = { onToggle(it) })
    }
}