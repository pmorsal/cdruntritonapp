package com.example.cdruntriton.ui.admin.tienda

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.cdruntriton.models.Producto
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.utilComponents.FormTextField


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTiendaForm(
    navController: NavHostController,
    viewModel: AdminTiendaViewModel,
    productoId: String? = null
) {
    var nombreProducto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var stock by remember { mutableStateOf("") }
    var tallas by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // Estado para habilitar el scroll
    val scrollState = rememberScrollState()

    LaunchedEffect(productoId) {
        productoId?.let {
            viewModel.getProductoById(
                productoId = it,
                onSuccess = { producto ->
                    nombreProducto = producto.nombre
                    descripcion = producto.descripcion
                    precio = producto.precio.toString()
                    stock = producto.stock.toString()
                    tallas = producto.tallas.joinToString(", ")
                    imageUri = producto.imageUrl.let { url -> Uri.parse(url) }
                },
                onError = { error ->
                    println("Error al cargar producto: $error")
                }
            )
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { imageUri = it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (productoId != null) "Editar Producto" else "Nuevo Producto",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(
                    Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor))
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(scrollState),  // 🔹 Activar scroll vertical
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val commonModifier = Modifier.fillMaxWidth()

            // Campos del formulario
            FormTextField(
                label = "Nombre del Producto",
                value = nombreProducto,
                onValueChange = { nombreProducto = it },
                modifier = commonModifier
            )
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                label = "Descripción",
                value = descripcion,
                onValueChange = { descripcion = it },
                modifier = commonModifier
            )
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                label = "Precio",
                value = precio,
                onValueChange = { precio = it },
                keyboardType = KeyboardType.Number,
                modifier = commonModifier
            )
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                label = "Stock",
                value = stock,
                onValueChange = { stock = it },
                keyboardType = KeyboardType.Number,
                modifier = commonModifier
            )
            Spacer(modifier = Modifier.height(8.dp))

            FormTextField(
                label = "Tallas (separadas por coma)",
                value = tallas,
                onValueChange = { tallas = it },
                modifier = commonModifier
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Botón para seleccionar imagen
            Button(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(colors = listOf(PrimaryColor, DarkColor)),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Seleccionar Imagen", color = Color.White)
                }
            }

            // Mostrar la imagen seleccionada
            imageUri?.let {
                Image(
                    painter = rememberAsyncImagePainter(it),
                    contentDescription = "Imagen seleccionada",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón para crear o editar producto
            Button(
                onClick = {
                    isLoading = true
                    val tallasList = tallas.split(",").map { it.trim() }
                    val stockInt = stock.toIntOrNull() ?: 0
                    val precioDouble = precio.toDoubleOrNull() ?: 0.0

                    if (nombreProducto.isBlank() || descripcion.isBlank()) {
                        isLoading = false
                        println("Error: Todos los campos deben estar completos.")
                        return@Button
                    }

                    if (productoId == null) {
                        // Crear producto
                        imageUri?.let {
                            viewModel.crearProductoConImagen(
                                nombreProducto,
                                descripcion,
                                precioDouble,
                                it,
                                tallasList,
                                stockInt,
                                onSuccess = {
                                    isLoading = false
                                    navController.popBackStack()
                                },
                                onError = { error ->
                                    isLoading = false
                                    println("Error al crear producto: $error")
                                }
                            )
                        }
                    } else {
                        // Editar producto
                        val productoEditado = Producto(
                            id = productoId,
                            nombre = nombreProducto,
                            descripcion = descripcion,
                            precio = precioDouble,
                            imageUrl = imageUri?.toString() ?: "",
                            stock = stockInt,
                            tallas = tallasList
                        )

                        viewModel.editarProducto(
                            productoId = productoId,
                            nuevosDatos = productoEditado,
                            imageUri = imageUri,
                            onSuccess = {
                                isLoading = false
                                navController.popBackStack()
                            },
                            onError = { error ->
                                isLoading = false
                                println("Error al editar producto: $error")
                            }
                        )
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(colors = listOf(PrimaryColor, DarkColor)),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White)
                    } else {
                        Text(
                            text = if (productoId != null) "Guardar Cambios" else "Crear Producto",
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}


