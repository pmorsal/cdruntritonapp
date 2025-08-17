package com.example.cdruntriton.ui.tienda

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.cdruntriton.ui.theme.AccentColor
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.robotoFontFamily


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiendaDetailScreen(
    itemId: String,
    tiendaViewModel: TiendaViewModel,
    navController: NavController
) {
    val item = tiendaViewModel.getItemById(itemId)
    var talla by remember { mutableStateOf("") }
    var qty   by remember { mutableIntStateOf(1) }

    if (item == null) { CircularProgressIndicator(); return }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Producto") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("tienda") }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = AccentColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padd ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padd)
                .padding(16.dp)
        ) {

            /* ---------- Imagen ---------- */
            Image(
                painter = rememberAsyncImagePainter(item.imagenUrl),
                contentDescription = item.nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )

            Spacer(Modifier.height(16.dp))

            /* ---------- Nombre / Precio ---------- */
            Text(item.nombre, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text("Precio: ${item.precio} €", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            Text(item.descripcion, style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.height(16.dp))

            /* ---------- Talla ---------- */
            Text("Talla", style = MaterialTheme.typography.bodyMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("XS", "S", "M", "L", "XL").forEach { size ->
                    val selected = talla == size          // talla es la elegida

                    AssistChip(
                        onClick = { talla = size },
                        label   = { Text(size) },
                        colors  = AssistChipDefaults.assistChipColors(
                            containerColor = if (selected) PrimaryColor else Color.LightGray,
                            labelColor     = if (selected) Color.White   else Color.Black
                        )
                    )
                }
            }


            Spacer(Modifier.height(16.dp))

            /* ---------- Cantidad ---------- */
            Text("Cantidad", style = MaterialTheme.typography.bodyMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { if (qty > 1) qty-- },
                    colors  = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                    shape   = MaterialTheme.shapes.small
                ) { Text("-") }

                Text(qty.toString(), style = MaterialTheme.typography.bodyLarge)

                Button(
                    onClick = { qty++ },
                    colors  = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                    shape   = MaterialTheme.shapes.small
                ) { Text("+") }
            }

            Spacer(Modifier.height(16.dp))

            /* ---------- Añadir al carrito ---------- */
            GradientButton(
                text = "Añadir al carrito",
                onClick = {
                    tiendaViewModel.agregarAlCarrito(item, qty, talla)
                    navController.navigate("carrito")
                    // ajusta si tu ruta difiere
                }
            )

            Spacer(Modifier.height(16.dp))

            /* ---------- Continuar comprando ---------- */
            OutlinedButton(
                onClick = { navController.navigate("tienda") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    "Continuar comprando",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = robotoFontFamily
                    )
                )
            }
        }
    }
}

/* Helper composable para el botón degradado */
@Composable
private fun GradientButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(
                Brush.verticalGradient(listOf(PrimaryColor, DarkColor)),
                shape = MaterialTheme.shapes.small
            )
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxSize(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            elevation = ButtonDefaults.elevatedButtonElevation(),
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                text,
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = robotoFontFamily
                )
            )
        }
    }
}



