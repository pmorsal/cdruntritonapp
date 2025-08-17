package com.example.cdruntriton.ui.admin.eventos


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.cdruntriton.models.Evento
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.example.cdruntriton.ui.eventos.EventosViewModel
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaEventosScreen(
    navController: NavHostController,
    viewModel: EventosViewModel,
    onAgregarEvento: () -> Unit,
    onEditarEvento: (String) -> Unit
) {
    val eventos by viewModel.eventos.collectAsState()
    var eventoAEliminar by remember { mutableStateOf<Evento?>(null) } // Para el diálogo de confirmación


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Lista de Eventos",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(
                    Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor))
                ),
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
                    .fillMaxSize() // Esto asegura que el Box ocupe toda la pantalla
                    .padding(16.dp), // Espaciado alrededor del botón
                contentAlignment = Alignment.BottomCenter // Asegura que el botón se quede en la parte inferior centrado
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp) // Tamaño estándar del FAB
                        .background(
                            brush = Brush.horizontalGradient(colors = listOf(PrimaryColor, DarkColor)),
                            shape = CircleShape // Forma circular para el botón
                        )
                        .clickable { onAgregarEvento() }, // Acción cuando se hace clic
                    contentAlignment = Alignment.Center // Centra el icono dentro del botón
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Evento", tint = Color.White)
                }
            }
        },


        content = { padding ->
            LazyColumn(
                contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                items(eventos) { evento ->
                    AdminEventCard(
                        evento = evento,
                        onClick = { onEditarEvento(evento.id) },
                        onEdit = { onEditarEvento(evento.id) },
                        onDelete = { eventoAEliminar = evento }
                    )
                }
            }

            // Diálogo de confirmación para eliminar
            eventoAEliminar?.let { evento ->
                AlertDialog(
                    onDismissRequest = { eventoAEliminar = null },
                    title = { Text("Confirmar Eliminación") },
                    text = { Text("¿Estás seguro de que quieres eliminar el evento \"${evento.nombre}\"?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.eliminarEvento(
                                    eventoId = evento.id,
                                    onSuccess = {
                                        println("Evento eliminado correctamente")
                                        eventoAEliminar = null
                                    },
                                    onError = { error ->
                                        println("Error al eliminar: $error")
                                        eventoAEliminar = null
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red
                            )
                        ) {
                            Text("Eliminar", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { eventoAEliminar = null }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    )
}













