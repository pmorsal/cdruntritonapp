package com.example.cdruntriton.ui.admin.socios

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.cdruntriton.data.FederationRepository
import com.example.cdruntriton.data.FederationType
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.DarkPrimaryColor
import com.example.cdruntriton.ui.theme.PrimaryColor



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarSocioScreen(
    navController: NavController,
    viewModel: SociosViewModel,
    socioId: String
) {
    // El socio que traes de Firestore u otra fuente
    val socio by viewModel.socioActual.collectAsState()

    // Campos básicos
    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var fechaNacimiento by remember { mutableStateOf("") }

    // Estado de la cuota
    var expandedEstadoCuota by remember { mutableStateOf(false) }
    var estadoCuotaSeleccionado by remember { mutableStateOf(socio?.estadoCuota ?: "Pendiente") }
    var fechaPagoCuotaManual by remember { mutableStateOf("") }

    // NUEVOS CAMPOS
    // 1) Selección de federación (Atletismo, Montaña, Triatlón)
    val federationTypes = FederationType.entries
    var typeSeleccionado by remember { mutableStateOf<FederationType?>(null) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    // 2) Modalidad y Categoría
    var listaModalidades by remember { mutableStateOf(listOf<String>()) }
    var modalidadSeleccionada by remember { mutableStateOf("") }
    var modalidadDropdownExpanded by remember { mutableStateOf(false) }

    var listaCategorias by remember { mutableStateOf(listOf<String>()) }
    var categoriaSeleccionada by remember { mutableStateOf("") }
    var categoriaDropdownExpanded by remember { mutableStateOf(false) }


    // 3) Número de licencia
    var numeroLicencia by remember { mutableStateOf("") }



    // Cargar el socio al entrar en pantalla
    LaunchedEffect(socioId) {
        if (socioId.isNotBlank()) {
            viewModel.getSocioById(socioId)
        }
    }

    // Cuando `socio` cambie, rellenamos los estados
    LaunchedEffect(socio) {
        socio?.let {
            nombre = it.nombre
            apellidos = it.apellidos
            dni = it.dni
            email = it.email
            telefono = it.telefono
            fechaNacimiento = it.fechaNacimiento
            estadoCuotaSeleccionado = it.estadoCuota
            fechaPagoCuotaManual = it.fechaPagoCuota?.toString() ?: ""
            typeSeleccionado = FederationType.entries.find { ft ->
                ft.displayName == it.tipoFederacion
            }
            modalidadSeleccionada = it.modalidadFederacion
            categoriaSeleccionada = it.categoriaFederacion
            numeroLicencia = it.numeroLicenciaFederativa
        }
    }

    // Cuando cambie el tipoFederacion, recarga listas de modalidades y categorías
    LaunchedEffect(typeSeleccionado) {
        typeSeleccionado?.let { t ->
            listaModalidades = FederationRepository.getModalidades(t)
            listaCategorias = FederationRepository.getCategorias(t)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Editar Socio",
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
        },
        content = { paddingValues ->
            // Envolvemos el contenido en un Column con verticalScroll
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),  // <-- Scroll vertical
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ================== CAMPOS DE TEXTO BÁSICOS ==================
                OutlinedTextField(
                    shape = RoundedCornerShape(13.dp),
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = RoundedCornerShape(13.dp),
                    value = apellidos,
                    onValueChange = { apellidos = it },
                    label = { Text("Apellidos") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = RoundedCornerShape(13.dp),
                    value = dni,
                    onValueChange = { dni = it },
                    label = { Text("DNI") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = RoundedCornerShape(13.dp),
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = RoundedCornerShape(13.dp),
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    shape = RoundedCornerShape(13.dp),
                    value = fechaNacimiento,
                    onValueChange = { fechaNacimiento = it },
                    label = { Text("Fecha de Nacimiento") },
                    modifier = Modifier.fillMaxWidth()
                )



                // ========== TIPO DE FEDERACIÓN ==========
                Text("Tipo de Federación")
                Box {
                    OutlinedTextField(
                        shape = RoundedCornerShape(13.dp),
                        value = typeSeleccionado?.displayName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Selecciona tipo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { typeDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = typeDropdownExpanded,
                        onDismissRequest = { typeDropdownExpanded = false }
                    ) {
                        federationTypes.forEach { ft ->
                            DropdownMenuItem(
                                text = { Text(ft.displayName) },
                                onClick = {
                                    typeSeleccionado = ft
                                    typeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // ========== MODALIDAD ==========
                Text("Modalidad")
                Box {
                    OutlinedTextField(
                        shape = RoundedCornerShape(13.dp),
                        value = modalidadSeleccionada,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Selecciona modalidad") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { modalidadDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = modalidadDropdownExpanded,
                        onDismissRequest = { modalidadDropdownExpanded = false }
                    ) {
                        listaModalidades.forEach { modalidad ->
                            DropdownMenuItem(
                                text = { Text(modalidad) },
                                onClick = {
                                    modalidadSeleccionada = modalidad
                                    modalidadDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // ========== CATEGORÍA ==========
                Text("Categoría")
                Box {
                    OutlinedTextField(
                        shape = RoundedCornerShape(13.dp),
                        value = categoriaSeleccionada,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Selecciona categoría") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { categoriaDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = categoriaDropdownExpanded,
                        onDismissRequest = { categoriaDropdownExpanded = false }
                    ) {
                        listaCategorias.forEach { categoria ->
                            DropdownMenuItem(
                                text = { Text(categoria) },
                                onClick = {
                                    categoriaSeleccionada = categoria
                                    categoriaDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Estado de cuota
                Text("Estado de Cuota")
                Box {
                    OutlinedTextField(
                        shape = RoundedCornerShape(13.dp),
                        value = estadoCuotaSeleccionado,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Selecciona estado") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedEstadoCuota = true },
                        trailingIcon = {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Desplegar opciones")
                        }
                    )
                    DropdownMenu(
                        expanded = expandedEstadoCuota,
                        onDismissRequest = { expandedEstadoCuota = false }
                    ) {
                        listOf("Pagada", "Pendiente").forEach { estado ->
                            DropdownMenuItem(
                                text = { Text(estado) },
                                onClick = {
                                    estadoCuotaSeleccionado = estado
                                    expandedEstadoCuota = false
                                }
                            )
                        }
                    }
                }

                // ========== NÚMERO DE LICENCIA ==========
                OutlinedTextField(
                    shape = RoundedCornerShape(13.dp),
                    value = numeroLicencia,
                    onValueChange = { numeroLicencia = it },
                    label = { Text("Número de Licencia") },
                    modifier = Modifier.fillMaxWidth()
                )

                // ========== BOTÓN GUARDAR ==========
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(DarkPrimaryColor, Color.Black)
                            ),
                            shape = MaterialTheme.shapes.medium
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            // Incluimos todos los datos, incluyendo los relacionados con la cuota
                            val nuevosDatos = mapOf(
                                "nombre" to (nombre.ifBlank { "" } as Any),
                                "apellidos" to (apellidos.ifBlank { "" } as Any),
                                "dni" to (dni.ifBlank { "" } as Any),
                                "email" to (email.ifBlank { "" } as Any),
                                "telefono" to (telefono.ifBlank { "" } as Any),
                                "fechaNacimiento" to (fechaNacimiento.ifBlank { "" } as Any),
                                "tipoFederacion" to (typeSeleccionado?.displayName ?: "" as Any),
                                "modalidadFederacion" to (modalidadSeleccionada.ifBlank { "" } as Any),
                                "categoriaFederacion" to (categoriaSeleccionada.ifBlank { "" } as Any),
                                "numeroLicenciaFederativa" to (numeroLicencia.ifBlank { "" } as Any),
                                "estadoCuota" to (estadoCuotaSeleccionado.ifBlank { "" } as Any),
                                "fechaPagoCuota" to (fechaPagoCuotaManual.toLongOrNull() ?: 0L as Any) // Aseguramos compatibilidad
                            )
                            // Llamamos al ViewModel para actualizar los datos
                            viewModel.editarSocio(
                                socioId = socioId,
                                nuevosDatos = nuevosDatos,
                                onSuccess = { navController.popBackStack() },
                                onError = { Log.e("EditarSocioScreen", "Error al editar socio: $it") }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        elevation = ButtonDefaults.buttonElevation(0.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text("Guardar", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    )
}
