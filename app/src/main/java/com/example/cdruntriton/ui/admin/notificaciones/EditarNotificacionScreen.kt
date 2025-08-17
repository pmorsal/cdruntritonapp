package com.example.cdruntriton.ui.admin.notificaciones

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.cdruntriton.models.Notification
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarNotificacionScreen(
    navController: NavHostController,
    notificacionesViewModel: NotificacionesViewModel,
    notificacionId: String
) {
    var titulo by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var attachmentUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(notificacionId) {
        notificacionesViewModel.obtenerNotificacionPorId(notificacionId) { notificacion ->
            notificacion?.let {
                titulo = it.title
                mensaje = it.message
                imageUrl = it.attachmentUrl ?: ""
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Notificación", style = MaterialTheme.typography.titleLarge, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor))),
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            // Envolver en un Box para aplicar el degradado y centrar el botón en la parte inferior
            Box(
                modifier = Modifier
                    .fillMaxSize() // Ocupa toda la pantalla
                    .padding(16.dp), // Espaciado alrededor del botón
                contentAlignment = Alignment.BottomCenter // Centra el botón en la parte inferior
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp) // Tamaño estándar del FAB
                        .background(
                            brush = Brush.horizontalGradient(colors = listOf(PrimaryColor, DarkColor)),
                            shape = CircleShape // Forma circular para el botón
                        )
                        .clickable {
                            notificacionesViewModel.editarNotificacion(
                                notificacionId,
                                Notification(
                                    id = notificacionId,
                                    title = titulo,
                                    message = mensaje,
                                    createdAt = obtenerFechaActualISO(),
                                    readBy = emptyList(),
                                    attachmentUrl = imageUrl.takeIf { it.isNotEmpty() },
                                    attachmentType = if (imageUrl.isNotEmpty()) "image" else "none"
                                ),
                                onSuccess = { navController.popBackStack() },
                                onError = { /* Manejar error */ }
                            )
                        }, // Ejecuta la acción al hacer clic
                    contentAlignment = Alignment.Center // Centra el icono dentro del botón
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Guardar", tint = Color.White)
                }
            }
        }

    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título de la Notificación") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = mensaje,
                    onValueChange = { mensaje = it },
                    label = { Text("Mensaje") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("URL de Imagen (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Imagen Adjunta",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                }
            }
        }
    }
}

