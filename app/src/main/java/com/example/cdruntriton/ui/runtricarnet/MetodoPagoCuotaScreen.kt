package com.example.cdruntriton.ui.runtricarnet

import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cdruntriton.ui.auth.AuthViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetodoPagoCuotaScreen(
    socioId: String?,                 // puede venir en la ruta
    amount: String?,                  // ej. "15.00"
    navController: NavController,
    cuotaVM: CuotaViewModel = viewModel(),
    authVM: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val importeCuota = amount?.toDoubleOrNull() ?: 0.0
    val concepto = "Cuota anual"

    // Estados del usuario autenticado
    val authSocioId   by authVM.socioId.collectAsState()
    val nombre        by authVM.userName.collectAsState()
    val apellido      by authVM.userApellido.collectAsState()
    val email         by authVM.userEmail.collectAsState()
    val numeroSocio   by authVM.numeroSocio.collectAsState()

    // ---- Helpers para limpiar placeholders ----
    fun nombreSeguro(n: String, a: String): String =
        listOf(
            n.takeUnless { it.equals("Usuario", true) }?.trim().orEmpty(),
            a.takeUnless { it.equals("Apellido", true) }?.trim().orEmpty()
        ).filter { it.isNotBlank() }.joinToString(" ")

    fun numeroSeguro(num: String?): String? =
        num?.takeUnless { it.isBlank() || it.equals("N/A", true) }

    val nombreCompleto = remember(nombre, apellido) { nombreSeguro(nombre, apellido) }
    val numeroSocioSafe = remember(numeroSocio) { numeroSeguro(numeroSocio) }

    // ---- Estado de procesamiento para bloquear UI y mostrar overlay ----
    var isProcessing by remember { mutableStateOf(false) }

    // Inyecta datos del socio al VM
    LaunchedEffect(authSocioId, socioId, nombreCompleto, numeroSocioSafe, email) {
        cuotaVM.socioId = (authSocioId ?: socioId).orEmpty()
        cuotaVM.setSocioEmail(email) // acepta null
        cuotaVM.setSocioDatos(
            nombre = nombreCompleto.ifBlank { null },
            numero = numeroSocioSafe
        )
        // Si hubo kill al salir a PayPal, intenta reanudar
        if (cuotaVM.tryResumePendingCuota()) {
            isProcessing = true
        }
    }

    // Observa eventos del VM
    LaunchedEffect(Unit) {
        cuotaVM.events.collect { e ->
            when (e) {
                is CuotaViewModel.UiEvent.OpenApproval -> {
                    // al abrir la Custom Tab, ya no hace falta mostrar overlay (la app va al background)
                    isProcessing = false
                    CustomTabsIntent.Builder()
                        .setShowTitle(true)
                        .build()
                        .launchUrl(context, Uri.parse(e.url))
                }
                is CuotaViewModel.UiEvent.Result -> {
                    isProcessing = false
                    if (e.success) {
                        navController.navigate("cuotaPagadaScreen/${e.orderId}") {
                            popUpTo("runtricarnet") { inclusive = false }
                            launchSingleTop = true
                        }
                    } else {
                        Toast.makeText(
                            context,
                            e.message ?: "Pago cancelado o fallido",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    // Al volver de la Custom Tab, intenta capturar/actualizar si hay pedido pendiente
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val hasPending = cuotaVM.getPendingOrderId() != null
                if (hasPending) {
                    isProcessing = true
                    cuotaVM.refreshStatus(importeCuota, concepto)
                } else {
                    isProcessing = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pagar cuota") }) }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {

            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Importe: ${String.format(Locale("es", "ES"), "%.2f €", importeCuota)}")
                Spacer(Modifier.height(12.dp))

                // Pagar con PayPal
                Button(
                    onClick = {
                        isProcessing = true // evita toques repetidos
                        cuotaVM.startCheckoutCuota(
                            importe = importeCuota,
                            nombre  = nombreCompleto,
                            numero  = numeroSocioSafe
                        )
                    },
                    enabled = !isProcessing && importeCuota > 0.0 && cuotaVM.socioId.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pagar con PayPal") }

                Spacer(Modifier.height(12.dp))

                // Cancelar pago
                OutlinedButton(
                    onClick = {
                        cuotaVM.cancelPendingCuota()
                        isProcessing = false
                        navController.popBackStack()
                    },
                    enabled = !isProcessing,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cancelar pago") }
            }

            // Overlay de "Procesando…"
            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        tonalElevation = 6.dp,
                        shadowElevation = 6.dp,
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 3.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text("Procesando… por favor, espera")
                        }
                    }
                }
            }
        }
    }
}
