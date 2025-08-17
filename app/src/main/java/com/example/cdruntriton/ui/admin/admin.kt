package com.example.cdruntriton.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor

/**
 * Pantalla principal del Panel de Administración.
 * Permite a los administradores navegar hacia secciones clave como la gestión de eventos,
 * productos y socios. Utiliza Jetpack Compose para un diseño moderno.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    navController: NavHostController,
    onEventosClick: () -> Unit = {}, // Navegación a la sección de eventos
    onProductosClick: () -> Unit,
    onSociosClick: () -> Unit


) {
    // Scaffold que estructura la pantalla con una barra superior y contenido principal
    Scaffold(
        topBar = {
            // Barra superior con un título y un botón de navegación hacia atrás
            TopAppBar(
                title = {
                    Text(
                        "Panel de Administración", // Título del panel
                        style = MaterialTheme.typography.titleLarge, // Estilo del título
                        color = MaterialTheme.colorScheme.onPrimary // Color del texto adaptado al tema
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver", // Descripción para accesibilidad
                            tint = MaterialTheme.colorScheme.onPrimary // Asegura contraste en el icono
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent // Permite mostrar el degradado debajo
                ),
                modifier = Modifier.background(
                    Brush.verticalGradient(colors = listOf(PrimaryColor, DarkColor)) // Degradado desde los colores definidos
                )
            )
        }
    ) { innerPadding ->
        // Contenido principal del panel
        Column(
            modifier = Modifier
                .padding(innerPadding) // Espaciado para evitar solapamiento con la barra superior
                .fillMaxSize() // Ocupa todo el espacio disponible
                .padding(16.dp), // Margen general de la pantalla
            verticalArrangement = Arrangement.spacedBy(16.dp) // Espaciado uniforme entre los elementos
        ) {
            // Opción para agregar un nuevo evento
            AdminOptionCard(
                title = "Agregar Nuevo Evento",
                icon = Icons.Default.DateRange, // Icono representativo
                onClick = { onEventosClick() }, // Acción al hacer clic
            )
            // Opción para agregar un nuevo producto
            AdminOptionCard(
                title = "Agregar Nuevo Producto",
                icon = Icons.Default.ShoppingCart, // Icono representativo
                onClick = onProductosClick // Navega a la pantalla de tienda
            )
            // Opción para gestionar socios
            AdminOptionCard(
                title = "Gestionar Socios",
                icon = Icons.Default.Person, // Icono representativo
                onClick = { onSociosClick() } // Navega a la lista de socios
            )
            // Opción para crear una nueva notificación
            AdminOptionCard(
                title = "Agregar Nueva Notificación",
                icon = Icons.Default.Info,
                onClick = { navController.navigate("lista_notificaciones") }
            )
        }
    }
}

/**
 * Composable que define una tarjeta para una opción en el panel.
 * Las tarjetas permiten navegar hacia diferentes funcionalidades del panel.
 *
 * @param title Título de la opción.
 * @param icon Icono asociado a la opción.
 * @param onClick Acción al hacer clic en la tarjeta.
 */
@Composable
fun AdminOptionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    // Tarjeta elevada para destacar las opciones
    ElevatedCard(
        onClick = onClick, // Acción definida para la tarjeta
        modifier = Modifier
            .fillMaxWidth() // Ocupa todo el ancho disponible
            .padding(vertical = 8.dp), // Espaciado entre tarjetas
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant // Fondo adaptado al tema
        ),
        shape = MaterialTheme.shapes.medium // Bordes redondeados definidos por el tema
    ) {
        // Contenido interno de la tarjeta
        Row(
            modifier = Modifier
                .fillMaxWidth() // Alinea el contenido al ancho completo
                .padding(16.dp), // Margen interno de la tarjeta
            verticalAlignment = Alignment.CenterVertically // Centra verticalmente los elementos
        ) {
            // Icono representativo de la opción
            Icon(
                imageVector = icon,
                contentDescription = title, // Descripción para accesibilidad
                modifier = Modifier
                    .size(48.dp) // Tamaño del icono
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primaryContainer
                            )
                        ), // Degradado en el fondo del icono
                        shape = MaterialTheme.shapes.small // Bordes redondeados
                    )
                    .padding(8.dp) // Margen interno del icono
            )
            Spacer(modifier = Modifier.width(16.dp)) // Espaciado entre icono y texto
            // Título de la opción
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif // Estilo del texto
                )
            )
        }
    }
}







