package com.example.cdruntriton.ui.runtricarnet

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import androidx.compose.ui.res.painterResource
import com.example.cdruntriton.R
import com.example.cdruntriton.ui.admin.socios.SociosViewModel
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuntriCarnetScreen(navController: NavHostController, viewModel: SociosViewModel, socioId: String) {
    val socio by viewModel.socioActual.collectAsState()


    // Cargar datos del socio
    LaunchedEffect(socioId) {
        viewModel.getSocioById(socioId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mi Carnet",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(
                    Brush.verticalGradient(
                        colors = listOf(PrimaryColor, DarkColor)
                    )
                )
            )
        }
    ) { paddingValues ->
        socio?.let { socioData ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color.White),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor)),
                            shape = MaterialTheme.shapes.medium
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Foto de perfil y datos básicos
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Foto (izquierda)
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(Color.Gray)
                            ) {
                                val sep = if (socioData.photoUrl?.contains("?") == true) "&" else "?"
                                val bust = if (socioData.profileImageVersion > 0)
                                    "${sep}v=${socioData.profileImageVersion}" else ""

                                var failed by remember { mutableStateOf(false) }

                                if (!socioData.photoUrl.isNullOrEmpty() && !failed) {
                                    AsyncImage(
                                        model = socioData.photoUrl + bust,
                                        contentDescription = "Foto de perfil",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        placeholder = painterResource(R.drawable.placeholder),
                                        error = painterResource(R.drawable.placeholder_error),
                                        onError = { failed = true }
                                    )
                                } else {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.Person,
                                        contentDescription = "Sin foto",
                                        modifier = Modifier.fillMaxSize(),
                                        tint = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Texto + botón (derecha)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "RUNTRICARNET",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Text(
                                    "${socioData.nombre} ${socioData.apellidos}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.Black
                                )
                                Text(
                                    "Número de Socio: ${socioData.numeroSocio}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.DarkGray
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                if (socioData.estadoCuota.equals("Pagada", ignoreCase = true)) {
                                    AssistChip(
                                        onClick = { /* sin acción */ },
                                        label = { Text("Pagada") },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = Color(0xFF2E7D32),
                                            labelColor = Color.White
                                        )
                                    )
                                } else {
                                    Button(
                                        onClick = {
                                            navController.navigate("metodoPagoCuota/${socioData.id}/15.00")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                    ) {
                                        Text("Pagar Cuota")
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Información de federación
                        Column {
                            Text(
                                "Tipo de Federación: ${socioData.tipoFederacion}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                "Modalidad: ${socioData.modalidadFederacion}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                "Categoría: ${socioData.categoriaFederacion}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Generación de Código QR
                        val qrData = """
                            Nombre: ${socioData.nombre} ${socioData.apellidos}
                            Número de Socio: ${socioData.numeroSocio}
                            Estado de Cuota: ${socioData.estadoCuota}
                            Fecha de Nacimiento: ${socioData.fechaNacimiento}
                            Tipo de Federación: ${socioData.tipoFederacion}
                            Modalidad: ${socioData.modalidadFederacion}
                            Categoría: ${socioData.categoriaFederacion}
                        """.trimIndent()

                        val qrBitmap = generateQRCode(qrData)
                        qrBitmap?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "Código QR",
                                modifier = Modifier
                                    .size(150.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            }
        }
    }
}


fun generateQRCode(content: String): Bitmap? {
    val size = 512
    val hints = hashMapOf(EncodeHintType.MARGIN to 1)
    val bits = try {
        MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(
                x,
                y,
                if (bits[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
            )
        }
    }
    return bitmap
}




