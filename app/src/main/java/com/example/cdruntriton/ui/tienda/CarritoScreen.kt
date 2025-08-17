package com.example.cdruntriton.ui.tienda

import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.cdruntriton.R
import com.example.cdruntriton.ui.theme.DarkColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.robotoFontFamily

private fun launchCustomTab(context: android.content.Context, url: String) {
    CustomTabsIntent.Builder()
        .setShowTitle(true)
        .build()
        .launchUrl(context, Uri.parse(url))
}


@Composable
fun CarritoScreen(
    viewModel: TiendaViewModel,
    navController: NavController
) {
    val subtotal by viewModel.subtotal.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Flag: sólo refrescamos al volver desde PayPal
    var pendingCapture by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // 1) Escuchar eventos del VM con repeatOnLifecycle
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { e ->
                when (e) {
                    is TiendaViewModel.UiEvent.OpenApproval -> {
                        pendingCapture = true         // al volver intentaremos capturar
                        errorMsg = null
                        launchCustomTab(context, e.url)
                    }
                    is TiendaViewModel.UiEvent.CheckoutResult -> {
                        loading = false
                        pendingCapture = false
                        if (e.success) {
                            navController.navigate("pagoExitosoScreen/${e.orderId}") {
                                popUpTo("carrito") { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            errorMsg = e.message ?: "No se pudo completar el pago."
                        }
                    }
                }
            }
        }
    }

    // 2) Al volver a la app desde Custom Tabs → capturar si quedó pendiente
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && pendingCapture) {
                loading = true
                viewModel.refreshOrderStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "Carrito",
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = robotoFontFamily),
            modifier = Modifier.padding(16.dp)
        )

        // Lista de productos
        viewModel.carrito.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = rememberAsyncImagePainter(item.imagenUrl),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.nombre, style = MaterialTheme.typography.bodyLarge)
                    Text("Talla: ${item.tallaSeleccionada}", style = MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.modificarCantidad(item, item.cantidad - 1) },
                            enabled = item.cantidad > 1
                        ) {
                            Icon(painterResource(id = R.drawable.baseline_remove_24), contentDescription = "Menos", tint = Color.Red)
                        }
                        Text(item.cantidad.toString(), style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = { viewModel.modificarCantidad(item, item.cantidad + 1) }) {
                            Icon(painterResource(id = R.drawable.baseline_add_24), contentDescription = "Más", tint = Color.Green)
                        }
                        IconButton(onClick = { viewModel.eliminarProductoDelCarrito(item) }) {
                            Icon(painterResource(id = R.drawable.baseline_delete_outline_24), contentDescription = "Eliminar", tint = Color.Gray)
                        }
                    }
                }
                Text(
                    "${item.precio * item.cantidad} €",
                    style = MaterialTheme.typography.bodyLarge.copy(fontFamily = robotoFontFamily)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "Subtotal: $subtotal €",
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = robotoFontFamily),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("tienda") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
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

        Spacer(Modifier.height(16.dp))

        // Finalizar compra
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp)
                .background(
                    Brush.verticalGradient(listOf(PrimaryColor, DarkColor)),
                    shape = MaterialTheme.shapes.small
                )
        ) {
            Button(
                onClick = { viewModel.startCheckout() },
                enabled = !loading,
                modifier = Modifier.fillMaxSize(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
            ) {
                Text(
                    if (loading) "Procesando..." else "Finalizar compra",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = robotoFontFamily
                    )
                )
            }
        }

        // Error simple (podés cambiar por Snackbar)
        if (errorMsg != null) {
            Spacer(Modifier.height(12.dp))
            Text(errorMsg!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)
        }
    }
}





