package com.example.cdruntriton.ui.tienda

import android.content.Intent
import android.net.Uri
import android.util.Log
import android.webkit.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.cdruntriton.services.payments.PayPalManager
import kotlinx.coroutines.launch

@Composable
fun MetodoPagoScreen(
    viewModel: TiendaViewModel,
    navController: NavController
) {
    val ctx   = LocalContext.current
    val scope = rememberCoroutineScope()

    val total     by viewModel.subtotal.collectAsState()     // ⇐ Double “vivo”
    val productos = remember { viewModel.nombresProductos() }
    val socioId   = remember { viewModel.socioId }

    var uiState by remember { mutableStateOf<UiState>(UiState.Launching) }
    val payPal   = remember { PayPalManager(ctx) }

    LaunchedEffect(Unit) {
        scope.launch {
            payPal.iniciarPago(
                total     = total,
                socioId   = socioId,
                productos = productos
            ) { res ->
                uiState = when (res) {
                    is PayPalManager.Resultado.OrdenCreada ->
                        UiState.EsperandoAprobacion(res.orderId)
                    is PayPalManager.Resultado.Error ->
                        UiState.Error(res.e.message ?: "Error desconocido")
                    else -> UiState.Launching
                }
            }
        }
    }

    /* ─────────────  UI muy sencilla ───────────── */
    when (uiState) {
        UiState.Launching,
        is UiState.EsperandoAprobacion -> Loader("Redirigiendo a PayPal…")
        is UiState.Error -> ErrorBox((uiState as UiState.Error).msg) { navController.popBackStack() }
    }
}

/* ---------- helpers de UI ---------- */
@Composable
private fun Loader(msg: String) {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(msg)
        }
    }
}

@Composable
private fun ErrorBox(msg: String, onOk: () -> Unit) {
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Algo salió mal:\n$msg")
            Spacer(Modifier.height(16.dp))
            Button(onClick = onOk) { Text("Volver") }
        }
    }
}

/* ---------- Estados internos ---------- */
private sealed interface UiState {
    data object Launching : UiState
    data class EsperandoAprobacion(val orderId: String) : UiState
    data class Error(val msg: String) : UiState
}

