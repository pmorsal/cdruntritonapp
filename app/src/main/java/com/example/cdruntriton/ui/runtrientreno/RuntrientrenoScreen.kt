package com.example.cdruntriton.ui.runtrientreno

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cdruntriton.ui.runtrientreno.components.TrainingCard
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.robotoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuntrientrenoScreen(
    navController: NavHostController,
    socioId: String
) {
    val viewModel: RuntrientrenoViewModel = viewModel()
    val entrenos by viewModel.entrenosList.collectAsState() // Observa los entrenos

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
                            text = "RuntriEntrenos",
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
                        containerColor = Color.Transparent
                    )
                )
            }
        },

        floatingActionButton = {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PrimaryColor, DarkColor)
                        ),
                        shape = MaterialTheme.shapes.small
                    )
            ) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate("nuevo_entrenamiento")
                    },
                    containerColor = Color.Transparent, // Fondo transparente para mostrar el degradado
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(Icons.Filled.Add,
                        contentDescription = "Crear Entrenamiento",
                        tint = Color.White)
                }
            }
        },

        content = { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(entrenos) { entreno ->
                    TrainingCard(
                        entreno = entreno,
                        socioId = socioId,
                        onToggleParticipation = {
                            viewModel.toggleParticipation(entreno.id, socioId)
                        },

                        truncateDescription = false
                    )
                }
            }
        }
    )
}






