package com.example.cdruntriton.ui.admin.notificaciones

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.cdruntriton.models.Notification
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaNotificacionesScreen(
    navController: NavHostController,
    notificacionesViewModel: NotificacionesViewModel
) {
    val notificaciones by notificacionesViewModel.notificaciones.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var notificacionAEliminar by remember { mutableStateOf<Notification?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administrar Notificaciones", style = MaterialTheme.typography.titleLarge, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor))),
                navigationIcon = {
                    IconButton(onClick = {navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },

        floatingActionButton = {
            // Envolver en un Box para aplicar el degradado y centrar el botón en la parte inferior
            Box(
                modifier = Modifier
                    .fillMaxSize() // Esto asegura que el Box ocupe toda la pantalla
                    .padding(16.dp), // Espaciado alrededor del botón
                contentAlignment = Alignment.BottomCenter // Asegura que el botón se quede en la parte inferior centrado
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp) // Tamaño estándar del FAB
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    PrimaryColor,
                                    DarkColor
                                )
                            ),
                            shape = CircleShape // Forma circular para el botón
                        )
                        .clickable { navController.navigate("agregar_notificacion") }, // Acción cuando se hace clic
                    contentAlignment = Alignment.Center // Centra el icono dentro del botón
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Agregar Notificación",
                        tint = Color.White
                    )
                }
            }
        },

    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(notificaciones) { notificacion ->
                    NotificacionAdminCard(
                        notificacion,
                        navController,
                        onDelete = {
                            notificacionAEliminar = notificacion
                            showDialog = true
                        }
                    )
                }
            }
        }
    }

    // 🔹 Diálogo de confirmación de eliminación
    if (showDialog) {
        ConfirmDeleteDialog(
            onConfirm = {
                notificacionAEliminar?.id?.let { id ->
                    notificacionesViewModel.eliminarNotificacion(
                        notificacionId = id,
                        attachmentUrl = notificacionAEliminar?.attachmentUrl,
                        onSuccess = {
                            showDialog = false
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Notificación eliminada correctamente")
                            }
                        },
                        onError = { error ->
                            showDialog = false
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Error al eliminar notificación: $error")
                            }
                        }
                    )
                }
            },
            onDismiss = { showDialog = false }
        )
    }
}

// ✅ `ConfirmDeleteDialog` AHORA ESTÁ FUERA Y DISPONIBLE PARA `ListaNotificacionesScreen`
@Composable
fun ConfirmDeleteDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Confirmar Eliminación") },
        text = { Text("¿Estás seguro de que deseas eliminar esta notificación? Esta acción no se puede deshacer.") },
        confirmButton = {
            TextButton(onClick = { onConfirm() }) {
                Text("Eliminar", color = Color.Red)
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Cancelar")
            }
        }
    )
}

// ✅ Tarjeta de Notificación en `ListaNotificacionesScreen`
@Composable
fun NotificacionAdminCard(
    notificacion: Notification,
    navController: NavHostController,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = notificacion.title, style = MaterialTheme.typography.titleMedium)
            Text(text = notificacion.message, style = MaterialTheme.typography.bodyMedium)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = { navController.navigate("editar_notificacion/${notificacion.id}") }) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar")
                }
                IconButton(onClick = onDelete) { // ✅ Se activa el diálogo al presionar eliminar
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color.Red)
                }
            }
        }
    }
}
