package com.example.cdruntriton.ui.admin.socios

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.cdruntriton.models.Socio
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaSociosScreen(
    navController: NavHostController,
    viewModel: SociosViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    val socios by viewModel.socios.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var socioAEliminar by remember { mutableStateOf<Socio?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.cargarSocios()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Lista de Socios",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                        },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(
                    Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor))
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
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
                            brush = Brush.horizontalGradient(colors = listOf(PrimaryColor, DarkColor)),
                            shape = CircleShape // Forma circular para el botón
                        )
                        .clickable { navController.navigate("agregar_socio") }, // Acción cuando se hace clic
                    contentAlignment = Alignment.Center // Centra el icono dentro del botón
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Socio", tint = Color.White)
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar por nombre o DNI") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filteredSocios = socios.filter {
                    it.nombre.contains(searchQuery, ignoreCase = true) ||
                            it.dni.contains(searchQuery, ignoreCase = true)
                }
                items(filteredSocios) { socio ->
                    SocioCard(
                        socio = socio,
                        onEdit = { id -> navController.navigate("editar_socio/$id") },
                        onDelete = {
                            socioAEliminar = socio
                            showDialog = true
                        }
                    )
                }
            }


            // Diálogo de confirmación de eliminación
            if (showDialog) {
                ConfirmDeleteDialog(
                    onConfirm = {
                        socioAEliminar?.id?.let { id ->
                            viewModel.eliminarSocio(
                                socioId = id,
                                onSuccess = {
                                    showDialog = false
                                    viewModel.cargarSocios()
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Socio eliminado correctamente")
                                    }
                                },
                                onError = { error ->
                                    showDialog = false
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Error al eliminar socio: $error")
                                    }
                                }
                            )
                        } ?: Log.e("ListaSociosScreen", "El socio a eliminar no tiene un ID válido")

                    },
                    onDismiss = { showDialog = false }
                )
            }
        }
    }
}

@Composable
fun SocioCard(
    socio: Socio,
    onEdit: (String) -> Unit, // Acepta el ID como parámetro
    onDelete: (String) -> Unit // Acepta el ID como parámetro
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Imagen del socio
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (!socio.photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = socio.photoUrl,
                        contentDescription = "Foto de ${socio.nombre}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Sin foto",
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información del socio
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${socio.nombre} ${socio.apellidos}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "DNI: ${socio.dni}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Email: ${socio.email}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Botones de editar y eliminar
            Row {
                IconButton(onClick = {
                    socio.id?.let { onEdit(it) } ?: Log.e("SocioCard", "El socio no tiene un ID válido")
                }) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar Socio")
                }
                IconButton(onClick = {
                    socio.id?.let { onDelete(it) } ?: Log.e("SocioCard", "El socio no tiene un ID válido")
                }) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar Socio")
                }
            }
        }
    }
}


@Composable
fun ConfirmDeleteDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Confirmar Eliminación") },
        text = { Text("¿Estás seguro de que deseas eliminar este socio? Esta acción no se puede deshacer.") },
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

