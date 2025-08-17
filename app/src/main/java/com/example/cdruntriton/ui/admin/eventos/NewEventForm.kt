package com.example.cdruntriton.ui.admin.eventos

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.cdruntriton.R
import com.example.cdruntriton.models.Evento
import com.example.cdruntriton.ui.eventos.EventosViewModel
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.utils.createImageUri


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewEventForm(
    navController: NavHostController,
    viewModel: EventosViewModel,
    eventoId: String? = null
) {
    // --------------------------------------------------------------------------------------------
    // 1. Definición de estados (campos del formulario) con valores por defecto
    // --------------------------------------------------------------------------------------------

    val context = LocalContext.current

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }          // (Obligatorio)
    var fechaEliminacion by remember { mutableStateOf("") } // (Obligatorio)
    var ubicacion by remember { mutableStateOf("") }
    var ubicacionUrl by remember { mutableStateOf("") }
    var inscripcionUrl by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageUrl by remember { mutableStateOf("") }
    var likesCount by remember { mutableIntStateOf(0) }

    // Campos relacionados con pago:
    var incluyePago by remember { mutableStateOf(false) }
    var precio by remember { mutableStateOf("") }  // Precio como String, lo convertiremos a Double

    // Otros campos extra
    var esDestacado by remember { mutableStateOf(false) }

    // --------------------------------------------------------------------------------------------
    // 2. Si tenemos un eventoId, cargamos los datos existentes (Edición)
    // --------------------------------------------------------------------------------------------
    LaunchedEffect(eventoId) {
        if (eventoId != null) {
            viewModel.getEventoById(eventoId) { evento ->
                // Rellenamos los estados con los valores del evento recuperado
                titulo = evento.nombre
                descripcion = evento.descripcion
                fecha = evento.fecha                     // Obligatorio
                fechaEliminacion = evento.fechaEliminacion?.let {
                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                    sdf.format(java.util.Date(it))
                } ?: ""                                  // Obligatorio (si estaba en null, se queda "")
                ubicacion = evento.ubicacion
                ubicacionUrl = evento.ubicacionUrl
                inscripcionUrl = evento.inscripcionUrl
                imageUrl = evento.imageUrl
                likesCount = evento.likesCount

                // Si maneja pago:
                incluyePago = evento.incluyePago
                precio = evento.precio.toString()        // Convertimos a String para mostrar en TextField

                // Destacado
                esDestacado = evento.destacado
            }
        }
    }

    // --------------------------------------------------------------------------------------------
    // 3. Launcher para seleccionar imagen (galería)
    // --------------------------------------------------------------------------------------------
    // --- Photo Picker ---
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUri = uri
        } else {
            Toast.makeText(context, "No se seleccionó ninguna imagen", Toast.LENGTH_SHORT).show()
        }
    }

    // --- Fallback GetContent ---
    val legacyPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            imageUri = uri
        } else {
            Toast.makeText(context, "No se seleccionó ninguna imagen", Toast.LENGTH_SHORT).show()
        }
    }
    // --- Cámara (FileProvider + permiso) ---
    val captureUriState = remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { ok ->
        if (ok) {
            imageUri = captureUriState.value
        } else {
            captureUriState.value = null
            Toast.makeText(context, "Captura cancelada", Toast.LENGTH_SHORT).show()
        }
    }
    var pendingCamera by remember { mutableStateOf(false) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingCamera) {
            pendingCamera = false
            val uri = createImageUri(context)
            captureUriState.value = uri
            cameraLauncher.launch(uri)
        } else if (!granted) {
            pendingCamera = false
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchGallery() {
        if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            legacyPicker.launch("image/*")
        }
    }

    fun launchCameraWithPermission() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = createImageUri(context)
            captureUriState.value = uri
            cameraLauncher.launch(uri)
        } else {
            pendingCamera = true
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // --------------------------------------------------------------------------------------------
    // 4. Estructura de la pantalla con Scaffold (TopAppBar + contenido)
    // --------------------------------------------------------------------------------------------
    Scaffold(
        topBar = {
            // Barra superior con degradado
            TopAppBar(
                title = {
                    Text(
                        text = if (eventoId == null) "Nuevo Evento" else "Editar Evento",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(
                    Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor))
                ),
                navigationIcon = {
                    // Flecha para volver atrás
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        content = { padding ->

            // Hacemos scroll en caso de formulario largo
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // --------------------------------------------------------------------------------
                // 4.1 Vista preliminar de la imagen (si existe)
                // --------------------------------------------------------------------------------
                AsyncImage(
                    model = imageUri ?: imageUrl,
                    contentDescription = "Imagen del evento",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Gray),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.placeholder),
                    error = painterResource(R.drawable.placeholder_error),
                    onError = {
                        Toast.makeText(context, "No se pudo cargar la imagen del evento", Toast.LENGTH_SHORT).show()
                    }
                )

                // --------------------------------------------------------------------------------
                // 4.2 Campos de texto principales (OPCIONALES excepto 'fecha' y 'fechaEliminacion')
                // --------------------------------------------------------------------------------
                // Título (opcional)
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título del Evento (opcional)") },
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Descripción (opcional)
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Descripción (opcional)") },
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Fecha (OBLIGATORIA)
                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it },
                    label = { Text("Fecha (dd/MM/yyyy) - Obligatoria") },
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Ubicación (opcional)
                OutlinedTextField(
                    value = ubicacion,
                    onValueChange = { ubicacion = it },
                    label = { Text("Ubicación (opcional)") },
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Enlace de Maps (opcional)
                OutlinedTextField(
                    value = ubicacionUrl,
                    onValueChange = { ubicacionUrl = it },
                    label = { Text("Enlace de Maps (opcional)") },
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Enlace de Inscripción (opcional)
                OutlinedTextField(
                    value = inscripcionUrl,
                    onValueChange = { inscripcionUrl = it },
                    label = { Text("Enlace de Inscripción (opcional)") },
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // --------------------------------------------------------------------------------
                // 4.3 Check Evento Destacado
                // --------------------------------------------------------------------------------
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = esDestacado,
                        onCheckedChange = { esDestacado = it }
                    )
                    Text("Evento Destacado (opcional)")
                }

                // --------------------------------------------------------------------------------
                // 4.4 Fecha de eliminación (OBLIGATORIA)
                // --------------------------------------------------------------------------------
                OutlinedTextField(
                    value = fechaEliminacion,
                    onValueChange = { fechaEliminacion = it },
                    label = { Text("Fecha de Eliminación (dd/MM/yyyy) - Obligatoria") },
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // --------------------------------------------------------------------------------
                // 4.5 Botón para cargar imagen desde galería
                // --------------------------------------------------------------------------------
                Button(
                    onClick = { launchGallery() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(PrimaryColor, DarkColor)),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Elegir de galería", color = Color.White) }
                }

                OutlinedButton(
                    onClick = { launchCameraWithPermission() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Hacer foto") }

                // --------------------------------------------------------------------------------
                // 4.6 Check si es de pago + precio
                // --------------------------------------------------------------------------------
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = incluyePago,
                        onCheckedChange = { incluyePago = it }
                    )
                    Text("¿Evento de pago? (si lo marcas, ingresa un precio)")
                }

                // Solo mostramos el campo precio si es de pago
                if (incluyePago) {
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio (€)") },
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // --------------------------------------------------------------------------------
                // 4.7 Botón de Guardar/Crear
                // --------------------------------------------------------------------------------
                Button(
                    onClick = {
                        // 1) Convertir fecha de eliminación a timestamp (si hay algo)
                        val fechaEliminacionTimestamp = if (fechaEliminacion.isNotBlank()) {
                            try {
                                val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                                sdf.parse(fechaEliminacion)?.time
                            } catch (e: Exception) {
                                null
                            }
                        } else null

                        // 2) Convertir precio a Double
                        val precioDouble = precio.toDoubleOrNull() ?: 0.0

                        // 3) Validar ÚNICAMENTE campos obligatorios: fecha y fechaEliminacion
                        if (fecha.isBlank() || fechaEliminacion.isBlank()) {
                            // Si alguno de los obligatorios está vacío, mostramos un error
                            println("Error: 'fecha' y 'fechaEliminacion' son obligatorios.")
                            return@Button
                        }

                        // 4) Creamos/Actualizamos el evento con todos los campos
                        if (eventoId == null) {
                            // Evento nuevo
                            viewModel.agregarEvento(
                                evento = Evento(
                                    nombre = titulo,
                                    descripcion = descripcion,
                                    fecha = fecha,  // OBLIGATORIO
                                    ubicacion = ubicacion,
                                    ubicacionUrl = ubicacionUrl,
                                    inscripcionUrl = inscripcionUrl,
                                    imageUrl = imageUrl,
                                    likesCount = likesCount,
                                    destacado = esDestacado,
                                    incluyePago = incluyePago,
                                    precio = precioDouble,
                                    // Se quita 'pagoUrl' (ya no se usa)
                                    fechaEliminacion = fechaEliminacionTimestamp  // OBLIGATORIO
                                ),
                                imageUri = imageUri,
                                onSuccess = { navController.popBackStack() },
                                onError = { error -> println("Error al crear el evento: $error") }
                            )
                        } else {
                            // Evento existente (Edición)
                            viewModel.editarEvento(
                                eventoId = eventoId,
                                nuevosDatos = Evento(
                                    id = eventoId,
                                    nombre = titulo,
                                    descripcion = descripcion,
                                    fecha = fecha, // OBLIGATORIO
                                    ubicacion = ubicacion,
                                    ubicacionUrl = ubicacionUrl,
                                    inscripcionUrl = inscripcionUrl,
                                    imageUrl = imageUrl,
                                    likesCount = likesCount,
                                    destacado = esDestacado,
                                    incluyePago = incluyePago,
                                    precio = precioDouble,
                                    // Se quita 'pagoUrl'
                                    fechaEliminacion = fechaEliminacionTimestamp,
                                    // Controla si mantienes la misma 'fechaCreacion' o la actualizas
                                    fechaCreacion = System.currentTimeMillis()
                                ),
                                imageUri = imageUri,
                                onSuccess = { navController.popBackStack() },
                                onError = { error -> println("Error al editar el evento: $error") }
                            )
                        }
                    },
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
                        Text(
                            text = if (eventoId == null) "Crear Evento" else "Guardar Cambios",
                            color = Color.White
                        )
                    }
                }
            }
        }
    )
}













