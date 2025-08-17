package com.example.cdruntriton.ui.runtrientreno.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cdruntriton.R
import com.example.cdruntriton.models.Entreno
import com.example.cdruntriton.ui.theme.robotoFontFamily


@Composable
fun TrainingCard(
    entreno: Entreno,
    socioId: String,
    onToggleParticipation: () -> Unit,
    truncateDescription: Boolean = false, // Controla si la descripción se trunca
    cardHeight: Dp = 300.dp, // Altura predeterminada de la tarjeta
    cardWidth: Dp = 400.dp,  // Ancho predeterminado de la tarjeta
    modifier: Modifier = Modifier
) {
    val isParticipating = entreno.listaParticipantes.contains(socioId)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp), // Padding uniforme en todos los lados
        contentAlignment = Alignment.Center // Centrar la tarjeta horizontalmente
    ) {
        Card(
            modifier = Modifier
                .width(cardWidth)  // Usar el ancho dinámico
                .height(cardHeight) // Usar la altura dinámica
                .padding(8.dp), // Padding dentro del contenedor
            elevation = CardDefaults.cardElevation(12.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Imagen de fondo con efecto de sello de agua
                Image(
                    painter = painterResource(id = R.drawable.triton_logo2),
                    contentDescription = "Sello de agua",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.2f
                )

                // Contenido superpuesto
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = entreno.titulo,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 20.sp,
                                color = Color.Black,
                                fontFamily = robotoFontFamily
                            )
                        )

                        Text(
                            text = "Fecha: ${entreno.fecha}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 16.sp,
                                color = Color.Black,
                                fontFamily = robotoFontFamily
                            )
                        )

                        Text(
                            text = "Lugar: ${entreno.lugar}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 16.sp,
                                color = Color.Black,
                                fontFamily = robotoFontFamily
                            )
                        )

                        // Descripción controlada
                        Text(
                            text = if (truncateDescription && entreno.descripcion.length > 50)
                                "${entreno.descripcion.take(50)}..." else entreno.descripcion,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 14.sp,
                                color = Color.Gray,
                                fontFamily = robotoFontFamily
                            )
                        )
                    }

                    // Contador de participantes
                    ParticipantsCounter(participants = entreno.listaParticipantes)

                    // Botón de participación
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = onToggleParticipation,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.shadow(18.dp, shape = RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = if (isParticipating) "Cancelar participación" else "Me apunto",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = robotoFontFamily
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}











