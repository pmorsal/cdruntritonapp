package com.example.cdruntriton.ui.tienda

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.cdruntriton.models.TiendaItem
import com.example.cdruntriton.ui.theme.robotoFontFamily

@Composable
fun TiendaCard(
    item: TiendaItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .padding(8.dp)
            .fillMaxWidth()
            .height(280.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Usar imagenUrl para cargar la imagen desde Firebase Storage
            Image(
                painter = rememberAsyncImagePainter(model = item.imagenUrl), // Usar la URL de la imagen
                contentDescription = item.nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp), // Ajusta el tamaño según lo necesario
                contentScale = ContentScale.Fit // Para ajustar la imagen sin distorsión
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.nombre,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = robotoFontFamily),
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${item.precio}€",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = robotoFontFamily),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Comprar",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = robotoFontFamily
                ),
                color = Color.Black
            )
        }
    }
}



