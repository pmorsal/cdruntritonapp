package com.example.cdruntriton.ui.perfil

import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.cdruntriton.ui.auth.AuthViewModel
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.robotoFontFamily
import com.example.cdruntriton.ui.theme.utilComponents.bitmapToUri
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage

/**
 * Pantalla de perfil que muestra la información del usuario actual y permite editarla.
 */
@Composable
fun ProfileScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current

    // Observa los datos del usuario desde el ViewModel.
    val socioId by authViewModel.socioId.collectAsState()
    val userName by authViewModel.userName.collectAsState()
    val userEmail by authViewModel.userEmail.collectAsState()
    val userApellido by authViewModel.userApellido.collectAsState()
    val userDni by authViewModel.userDni.collectAsState()
    val userTelefono by authViewModel.userPhone.collectAsState()
    val userFechaNacimiento by authViewModel.userBirthDate.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()
    val photoPath by authViewModel.photoPath.collectAsState()
    val profileImageVersion by authViewModel.profileImageVersion.collectAsState()

    var isEditing by remember { mutableStateOf(false) }

    LaunchedEffect(socioId) {
        socioId?.let {
            Log.d("ProfileScreen", "Cargando datos en ProfileScreen para socioId: $it")
            authViewModel.loadUserData(it)
        }
    }

    Scaffold(
        topBar = { ProfileTopBar(navController) },
        content = { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator()
                    }
                    isEditing -> {
                        EditProfileForm(
                            userName = userName,
                            userEmail = userEmail,
                            userApellido = userApellido,
                            userDni = userDni,
                            userTelefono = userTelefono,
                            userFechaNacimiento = userFechaNacimiento,
                            onSubmit = { newData ->
                                socioId?.let { id ->
                                    authViewModel.updateProfileData(
                                        socioId = id,
                                        newData = newData,
                                        onSuccess = {
                                            Toast.makeText(context, "Perfil actualizado", Toast.LENGTH_SHORT).show()
                                            isEditing = false
                                        },
                                        onError = { errorMessage ->
                                            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            },
                            onCancel = { isEditing = false }
                        )
                    }
                    else -> {
                        ProfileContent(
                            userName = userName,
                            userEmail = userEmail,
                            userApellido = userApellido,
                            userDni = userDni,
                            userTelefono = userTelefono,
                            userFechaNacimiento = userFechaNacimiento,
                            onEditProfile = { isEditing = true },
                            onUploadPhoto = { photoUri ->
                                socioId?.let { id ->
                                    authViewModel.uploadProfilePhoto(
                                        socioId = id,
                                        photoUri = photoUri,
                                        onSuccess = {
                                            Toast.makeText(context, "Foto actualizada", Toast.LENGTH_SHORT).show()
                                        },
                                        onError = { errorMessage ->
                                            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            },
                            paddingValues = paddingValues,
                            photoPath = photoPath,
                            profileImageVersion = profileImageVersion
                        )
                    }
                }
            }
        }
    )
}

/**
 * Barra superior personalizada para la pantalla de perfil.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileTopBar(navController: NavHostController) {
    TopAppBar(
        title = {
            Text(
                "Perfil",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontFamily = robotoFontFamily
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

/**
 * Formulario de edición para actualizar los datos del usuario.
 */
@Composable
fun EditProfileForm(
    userName: String,
    userEmail: String,
    userApellido: String,
    userDni: String,
    userTelefono: String,
    userFechaNacimiento: String,
    onSubmit: (Map<String, Any>) -> Unit,
    onCancel: () -> Unit
) {
    var newName by remember { mutableStateOf(userName) }
    var newEmail by remember { mutableStateOf(userEmail) }
    var newApellido by remember { mutableStateOf(userApellido) }
    var newDni by remember { mutableStateOf(userDni) }
    var newTelefono by remember { mutableStateOf(userTelefono) }
    var newFechaNacimiento by remember { mutableStateOf(userFechaNacimiento) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Editar Información", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text("Nombre") },
            leadingIcon = { Icon(Icons.Filled.Person, null) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = newApellido,
            onValueChange = { newApellido = it },
            label = { Text("Apellido") },
            leadingIcon = { Icon(Icons.Filled.Person, null) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = newEmail,
            onValueChange = { newEmail = it },
            label = { Text("Correo") },
            leadingIcon = { Icon(Icons.Filled.Email, null) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = newDni,
            onValueChange = { newDni = it },
            label = { Text("DNI") },
            leadingIcon = { Icon(Icons.Filled.CheckCircle, null) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = newTelefono,
            onValueChange = { newTelefono = it },
            label = { Text("Teléfono") },
            leadingIcon = { Icon(Icons.Filled.Phone, null) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = newFechaNacimiento,
            onValueChange = { newFechaNacimiento = it },
            label = { Text("Fecha de Nacimiento") },
            leadingIcon = { Icon(Icons.Filled.DateRange, null) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    onSubmit(
                        mapOf(
                            "nombre" to newName,
                            "apellidos" to newApellido,
                            "email" to newEmail,
                            "dni" to newDni,
                            "telefono" to newTelefono,
                            "fechaNacimiento" to newFechaNacimiento
                        )
                    )
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Guardar")
            }
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Close, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Cancelar")
            }
        }
    }
}

/**
 * Contenido principal de la pantalla de perfil en modo vista.
 */
@Composable
fun ProfileContent(
    userName: String,
    userEmail: String,
    userApellido: String,
    userDni: String,
    userTelefono: String,
    userFechaNacimiento: String,
    onEditProfile: () -> Unit,
    onUploadPhoto: (Uri) -> Unit,
    paddingValues: PaddingValues,
    photoPath: String?,
    profileImageVersion: Int
) {
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { onUploadPhoto(it) } }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bmp: Bitmap? ->
        bmp?.let { bitmapToUri(context, it)?.let(onUploadPhoto) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(20.dp)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProfileHeader(
            name = userName,
            surname = userApellido,
            photoPath = photoPath,
            version = profileImageVersion
        )

        Spacer(Modifier.height(16.dp))

        InfoItem(icon = Icons.Filled.Email, label = "Correo", value = userEmail)
        InfoItem(icon = Icons.Filled.AccountBox, label = "DNI", value = userDni)
        InfoItem(icon = Icons.Filled.Phone, label = "Teléfono", value = userTelefono)
        InfoItem(icon = Icons.Filled.DateRange, label = "Nacimiento", value = userFechaNacimiento)

        Spacer(Modifier.height(20.dp))

        ActionRow(
            onGallery = { galleryLauncher.launch("image/*") },
            onCamera  = { cameraLauncher.launch(null) }, // TakePicturePreview requiere null
            onEdit    = onEditProfile
        )
    }
}

@Composable
private fun ProfileHeader(
    name: String,
    surname: String,
    photoPath: String?,
    version: Int
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .border(
                    BorderStroke(
                        3.dp,
                        Brush.sweepGradient(listOf(PrimaryColor, DarkColor, PrimaryColor))
                    ),
                    CircleShape
                )
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (photoPath.isNullOrBlank()) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Sin imagen",
                    modifier = Modifier.size(64.dp),
                    tint = Color(0xFF9E9E9E)
                )
            } else {
                val context = LocalContext.current
                var url by remember(photoPath, version) { mutableStateOf<String?>(null) }

                // Obtener downloadUrl al vuelo y romper caché con la versión
                LaunchedEffect(photoPath, version) {
                    val ref = Firebase.storage.reference.child(photoPath)
                    ref.downloadUrl
                        .addOnSuccessListener { u -> url = "${u}?v=$version" }
                        .addOnFailureListener { url = null }
                }

                if (url == null) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(url)
                            .memoryCacheKey("$photoPath#$version") // cache-busting memoria
                            .diskCacheKey("$photoPath#$version")   // cache-busting disco
                            .build(),
                        contentDescription = "Foto de perfil",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = name.ifBlank { "—" },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = surname.ifBlank { "—" },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun InfoItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value.ifBlank { "—" },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun ActionRow(
    onGallery: () -> Unit,
    onCamera: () -> Unit,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircleActionButton(
            label = "Galería",
            icon = Icons.Filled.AccountBox,
            onClick = onGallery,
            modifier = Modifier.weight(1f, fill = true)
        )
        CircleActionButton(
            label = "Cámara",
            icon = Icons.Filled.Face,
            onClick = onCamera,
            modifier = Modifier.weight(1f, fill = true)
        )
        CircleActionButton(
            label = "Editar",
            icon = Icons.Filled.Edit,
            onClick = onEdit,
            modifier = Modifier.weight(1f, fill = true)
        )
    }
}

@Composable
private fun CircleActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(PrimaryColor, DarkColor))),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}










