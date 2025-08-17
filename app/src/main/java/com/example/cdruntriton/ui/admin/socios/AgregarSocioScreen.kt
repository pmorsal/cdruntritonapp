package com.example.cdruntriton.ui.admin.socios

import android.content.Context
import android.net.Uri
import android.view.inputmethod.InputMethodManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.cdruntriton.data.FederationRepository
import com.example.cdruntriton.data.FederationType
import com.example.cdruntriton.models.Socio
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.utilComponents.GradientSwitch
import kotlinx.coroutines.launch
import com.example.cdruntriton.ui.theme.utilComponents.DatePickerField


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarSocioScreen(
    navController: NavHostController,
    viewModel: SociosViewModel
) {
    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var fechaNacimiento by remember { mutableStateOf("") }
    var isAdmin by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // PRIMER DROPDOWN: Selecciona la Federación
    val federationTypes = FederationType.entries
    var typeSeleccionado by remember { mutableStateOf<FederationType?>(null) }
    var typeDropdownExpanded by remember { mutableStateOf(false) }

    // SEGUNDO DROPDOWN: Modalidad
    var listaModalidades by remember { mutableStateOf(listOf<String>()) }
    var modalidadSeleccionada by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    // TERCER DROPDOWN: Categoría
    var listaCategorias by remember { mutableStateOf(listOf<String>()) }
    var categoriaSeleccionada by remember { mutableStateOf("") }
    var dropdownExpandedCategoria by remember { mutableStateOf(false) }

    // Al cambiar typeSeleccionado, recargamos listas
    LaunchedEffect(typeSeleccionado) {
        typeSeleccionado?.let { t ->
            listaModalidades = FederationRepository.getModalidades(t)
            listaCategorias = FederationRepository.getCategorias(t)
            modalidadSeleccionada = ""
            categoriaSeleccionada = ""
        }
    }

    var licencia by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()


    // Inicializar DatePickerDialog
    val context = LocalContext.current
    context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    // Activity launcher para seleccionar una imagen
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Agregar Socio",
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
            Box(
                modifier = Modifier
                    .fillMaxSize(), // El Box ocupa todo el espacio disponible
                contentAlignment = Alignment.BottomCenter // Centra el FAB en la parte inferior
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp) // Tamaño del FAB
                        .padding(bottom = 16.dp) // Ajusta el espacio inferior para evitar superposición
                        .background(
                            brush = Brush.horizontalGradient(colors = listOf(PrimaryColor, DarkColor)),
                            shape = CircleShape // Mantiene la forma circular
                        )
                        .clickable {
                            val nuevoSocio = Socio(
                                nombre = nombre,
                                apellidos = apellidos,
                                dni = dni,
                                email = email,
                                telefono = telefono,
                                fechaNacimiento = fechaNacimiento,
                                isAdmin = isAdmin
                            )
                            isLoading = true
                            viewModel.agregarSocio(
                                socio = nuevoSocio,
                                imageUri = selectedImageUri,
                                onSuccess = {
                                    isLoading = false
                                    navController.popBackStack()
                                },
                                onError = { error ->
                                    isLoading = false
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(error)
                                    }
                                }
                            )
                        }, // Acción al hacer clic
                    contentAlignment = Alignment.Center // Centra el ícono dentro del FAB
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Guardar",
                        tint = Color.White // Color del ícono para contraste
                    )
                }
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize() // Ocupa el esoacio disponible
                    .padding(padding), // Respeta el padding del Scaffold
                contentAlignment = Alignment.Center // Centra el contenido dentro del Box
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp), // Tamaño amigable del indicador
                    strokeWidth = 4.dp // Opcional: Ajusta el grosor de la línea
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Sección para mostrar y seleccionar la foto
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedImageUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(selectedImageUri),
                            contentDescription = "Imagen seleccionada",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color.Gray, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(Color.Gray),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Foto", color = Color.White)
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth() // Ocupa todo el ancho disponible
                        .padding(vertical = 16.dp), // Espaciado vertical
                    contentAlignment = Alignment.Center // Centra el contenido dentro del Box
                ) {
                    Box(
                        modifier = Modifier
                            .width(200.dp) // Tamaño recomendado para accesibilidad
                            .height(48.dp) // Altura estándar de botones accesibles
                            .background(
                                brush = Brush.horizontalGradient(colors = listOf(Color.Red, Color.Black)),
                                shape = MaterialTheme.shapes.medium // Forma del botón
                            )
                            .clickable { launcher.launch("image/*") }, // Acción del botón
                        contentAlignment = Alignment.Center // Centra el texto dentro del botón
                    ) {
                        Text(
                            text = "Seleccionar Foto",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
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
                // Utiliza el DatePickerField
                DatePickerField(
                    selectedDate = fechaNacimiento,
                    onDateSelected = { selectedDate ->
                        fechaNacimiento = selectedDate
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )

                // 1) Dropdown para FederationType
                Text("Tipo de Federación")
                Box {
                    OutlinedTextField(
                        shape = RoundedCornerShape(13.dp),
                        value = typeSeleccionado?.displayName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Selecciona tipo de federación") },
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

                // 2) Dropdown para Modalidad (basado en typeSeleccionado)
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
                            .clickable { dropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        listaModalidades.forEach { modalidadString ->
                            DropdownMenuItem(
                                text = { Text(modalidadString) },
                                onClick = {
                                    modalidadSeleccionada = modalidadString
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // 3) Dropdown para Categoría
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
                            .clickable { dropdownExpandedCategoria = true }
                    )
                    DropdownMenu(
                        expanded = dropdownExpandedCategoria,
                        onDismissRequest = { dropdownExpandedCategoria = false }
                    ) {
                        listaCategorias.forEach { categoriaString ->
                            DropdownMenuItem(
                                text = { Text(categoriaString) },
                                onClick = {
                                    categoriaSeleccionada = categoriaString
                                    dropdownExpandedCategoria = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    shape = RoundedCornerShape(13.dp),
                    value = licencia,
                    onValueChange = { licencia = it },
                    label = { Text("Número de Licencia") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Switch Admin con degradado
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp), // Espaciado vertical
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Es Administrador",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    GradientSwitch(
                        checked = isAdmin,
                        onCheckedChange = { isAdmin = it }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}