package com.example.cdruntriton.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.cdruntriton.R
import com.example.cdruntriton.ui.auth.AuthViewModel
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.robotoFontFamily
import kotlinx.coroutines.launch
import coil.request.ImageRequest
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import androidx.compose.runtime.mutableStateOf


@Composable
fun NavigationDrawer(
    authViewModel: AuthViewModel,
    onLogoutClick: () -> Unit,
    onItemClick: (String) -> Unit,
    drawerState: DrawerState
) {
    val userName by authViewModel.userName.collectAsState()
    val isAdmin by authViewModel.isAdmin.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val numeroSocio by authViewModel.numeroSocio.collectAsState()
    val socioId by authViewModel.socioId.collectAsState()
    val photoPath by authViewModel.photoPath.collectAsState()
    val profileImageVersion by authViewModel.profileImageVersion.collectAsState()

    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor)))
        ) {
            DrawerHeader(
                userName = userName,
                numeroSocio = numeroSocio,
                photoPath = photoPath,
                version = profileImageVersion
            )

            Spacer(modifier = Modifier.height(16.dp))

            DrawerItem(icon = R.drawable.baseline_home_24, label = "Home") {
                onItemClick("home")
            }
            DrawerItem(icon = R.drawable.baseline_person_24, label = "Perfil") {
                onItemClick("perfil")
            }
            DrawerItem(icon = R.drawable.baseline_settings_24, label = "Configuración") {
                onItemClick("configuracion")
            }
            DrawerItem(icon = R.drawable.rounded_id_card_24, label = "RuntriCarnet") {
                if (!socioId.isNullOrEmpty()) onItemClick("runtricarnet/$socioId")
                else Toast.makeText(context, "No se puede acceder al carnet. Inicie sesión.", Toast.LENGTH_SHORT).show()
            }
            DrawerItem(icon = R.drawable.logo_bn, label = "Acerca de") {
                onItemClick("acerca")
            }

            if (isAdmin) {
                DrawerItem(icon = R.drawable.baseline_app_settings_alt_24, label = "Panel de Administración") {
                    onItemClick("admin_panel")
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            DrawerItem(icon = R.drawable.baseline_exit_to_app_24, label = "Logout") {
                coroutineScope.launch {
                    drawerState.close()
                    onLogoutClick()
                }
            }
        }
    }
}

@Composable
fun DrawerHeader(
    userName: String,
    numeroSocio: String,
    photoPath: String?,
    version: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            if (photoPath.isNullOrBlank()) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                    contentDescription = "Sin imagen",
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            } else {
                val context = LocalContext.current
                val urlState = remember(photoPath, version) { mutableStateOf<String?>(null) }

                LaunchedEffect(photoPath, version) {
                    Firebase.storage.reference.child(photoPath).downloadUrl
                        .addOnSuccessListener { u -> urlState.value = "${u}?v=$version" }
                        .addOnFailureListener { urlState.value = null }
                }

                val url = urlState.value
                if (url == null) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = Color.White)
                } else {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(url)
                            .memoryCacheKey("$photoPath#$version")
                            .diskCacheKey("$photoPath#$version")
                            .build(),
                        contentDescription = "Imagen de perfil",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = userName,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontFamily = robotoFontFamily
        )
        Text(
            text = "Número de Socio: $numeroSocio",
            fontSize = 16.sp,
            color = Color.White,
            fontFamily = robotoFontFamily
        )
    }
}


@Composable
fun DrawerItem(icon: Int, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = label,
            fontSize = 18.sp,
            color = Color.White,
            fontFamily = robotoFontFamily
        )
    }
}






