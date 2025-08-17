package com.example.cdruntriton.ui.about

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.cdruntriton.R
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.robotoFontFamily


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Acerca de",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = robotoFontFamily // Aplicar Roboto
                        )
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
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Imagen de fondo con efecto de sello de agua
            Image(
                painter = painterResource(id = R.drawable.podio),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.3f) // Ajusta la transparencia para el efecto de sello de agua
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Breve descripción del club
                item {
                    Text(
                        text = "Bienvenido al Club de Atletismo Runtriton.",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontFamily = robotoFontFamily // Aplicar Roboto
                        )
                    )
                }
                item {
                    Text(
                        text = "En Runtriton, no solo somos un club de atletismo, somos una familia que comparte una misma pasión: correr y superar límites. Desde las vibrantes calles de la ciudad hasta las montañas más desafiantes, cada paso es una oportunidad para crecer, inspirar y construir recuerdos juntos.\n" +
                                "\n" +
                                "Queremos que sientas que este es tu espacio, un lugar donde cada zancada cuenta y donde celebramos tanto los logros personales como los colectivos. Aquí, no importa si eres un principiante con sueños grandes o un corredor experimentado en busca de nuevos retos, siempre tendrás un lugar para brillar.\n" +
                                "\n" +
                                "Nuestra misión es fomentar un espíritu de superación, compañerismo y bienestar, ayudándote a alcanzar tus metas mientras disfrutamos del camino. En Runtriton, cada carrera es más que un desafío, es una experiencia compartida que fortalece nuestra comunidad.\n" +
                                "\n" +
                                "Únete a nosotros y descubre lo que significa ser parte de algo más grande. Porque en Runtriton, no solo corremos… creamos historias. ¡Bienvenido a tu club, bienvenido a tu familia!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black
                    )
                }

                // Redes sociales
                item {
                    Text(
                        text = "¡Conecta con nosotros en las redes sociales!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    )
                }
                item { SocialMediaIcons() }

                // Versión de la app
                item {
                    Text(
                        text = "Versión de la App",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    )
                }
                item {
                    Text(
                        text = "1.0.0", // Cambia esto según la versión actual
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun SocialMediaIcons() {
    val context = LocalContext.current

    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Botón de Facebook
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { openUrl(context, "https://www.facebook.com/c.d.runtriton.cartagena") }) {
                Image(
                    painter = painterResource(id = R.drawable.logo_face),
                    contentDescription = "Facebook",
                    modifier = Modifier.size(50.dp)
                )
            }
            Text(
                text = "Facebook",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal, fontSize = 14.sp),
                color = Color.Black
            )
        }

        // Botón de Instagram
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { openUrl(context, "https://www.instagram.com/runtricartagena/") }) {
                Image(
                    painter = painterResource(id = R.drawable.instagram_logo),
                    contentDescription = "Instagram",
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = "Instagram",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal, fontSize = 14.sp),
                color = Color.Black
            )
        }

        // Botón de la página web
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = { openUrl(context, "https://clubruntriton.wixsite.com/runtriton") }) {
                Image(
                    painter = painterResource(id = R.drawable.triton_logo2),
                    contentDescription = "Página Web",
                    modifier = Modifier.size(60.dp)
                )
            }
            Text(
                text = "Web",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal, fontSize = 14.sp),
                color = Color.Black
            )
        }
    }
}

// Función para abrir enlaces en el navegador
fun openUrl(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}



