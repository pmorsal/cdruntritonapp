package com.example.cdruntriton.ui.runtrientreno

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cdruntriton.ui.runtrientreno.components.TrainingForm
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.robotoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTrainingScreen(
    navController: NavHostController,
    viewModel: RuntrientrenoViewModel = viewModel()  // ViewModel para manejar el estado
) {
    var showError by remember { mutableStateOf(false) } // Estado para controlar el error
    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PrimaryColor, DarkColor)
                        )
                    )
            ) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Nuevo Entrenamiento",
                            color = Color.White,
                            fontFamily = robotoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent // Fondo transparente para ver el degradado
                    )
                )
            }
        },
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                // Formulario de creación de entrenamiento
                TrainingForm(
                    onSubmit = { titulo, fecha, hora, lugar, descripcion, duracionAviso ->
                        if (lugar.isNotEmpty()) {
                            viewModel.agregarEntreno(
                                titulo,
                                fecha,
                                hora,
                                lugar,
                                descripcion,
                                duracionAviso
                            )
                            navController.popBackStack()
                        } else {
                            showError = true // Activa el Snackbar si `lugar` está vacío
                        }
                    }
                )

                if (showError) {
                    Snackbar(
                        modifier = Modifier.padding(16.dp),
                        action = {
                            TextButton(onClick = { showError = false }) {
                                Text("Cerrar", color = Color.White)
                            }
                        }
                    ) {
                        Text("El campo 'lugar' no puede estar vacío.", color = Color.White)
                    }
                }
            }

        }
    )
}

