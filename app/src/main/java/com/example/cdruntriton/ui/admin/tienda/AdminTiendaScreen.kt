package com.example.cdruntriton.ui.admin.tienda

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.cdruntriton.models.Producto
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTiendaScreen(
    navController: NavHostController,
    viewModel: AdminTiendaViewModel

) {
    // Obtenemos los productos desde Firestore
    val productos by viewModel.productos.collectAsState(initial = emptyList())
    val snackbarMessage by viewModel.snackbarMessage.collectAsState(initial = null)
    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // ✅ Asegurar que los productos siempre se cargan
    LaunchedEffect(Unit) {
        viewModel.cargarProductos()
    }

    // Mostrar mensaje en el Snackbar
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.resetSnackbarMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lista de Productos", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor)))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("agregar_producto") {
                        popUpTo("admin_panel") { inclusive = false } // ✅ Evita acumulación de pantallas
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Producto")
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (productos.isEmpty()) {
                // Mostrar mensaje si no hay productos
                Text(
                    text = "No hay productos disponibles.",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray
                )
            } else {
                // Lista de productos
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(25.dp),
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    items(productos) { producto ->
                        AdminTiendaCard(
                            producto = producto,
                            onClick = { navController.navigate("editar_producto_screen/${producto.id}") },
                            onEdit = { navController.navigate("editar_producto_screen/${producto.id}") },
                            onDelete = { productoAEliminar = producto }
                        )
                    }
                }
            }

            // Diálogo de confirmación para eliminar el producto
            productoAEliminar?.let { producto ->
                AlertDialog(
                    onDismissRequest = { productoAEliminar = null },
                    title = { Text("Confirmar Eliminación") },
                    text = { Text("¿Estás seguro de que quieres eliminar el producto \"${producto.nombre}\"?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                isLoading = true
                                viewModel.eliminarProducto(
                                    productoId = producto.id,
                                    onSuccess = {
                                        isLoading = false
                                        productoAEliminar = null
                                    },
                                    onError = {
                                        isLoading = false
                                        productoAEliminar = null
                                    }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Eliminar", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { productoAEliminar = null }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}




