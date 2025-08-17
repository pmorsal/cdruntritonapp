package com.example.cdruntriton.ui.eventos


import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.cdruntriton.ui.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetodoPagoEventoScreen(
    navController: NavHostController,
    eventoId: String?,
    amount: String?,
    authVM: AuthViewModel,                          // 👈 lo recibimos
    vm: EventoPagoViewModel = viewModel(),
    eventosVM: EventosViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // 1) Leemos los datos del socio desde AuthViewModel
    val socioId        by authVM.socioId.collectAsState(initial = null)
    val nombre         by authVM.userName.collectAsState()
    val apellido       by authVM.userApellido.collectAsState()
    val email          by authVM.userEmail.collectAsState()
    val numeroSocioStr by authVM.numeroSocio.collectAsState()

    val precio = amount?.toDoubleOrNull() ?: 0.0
    var eventoNombre by remember { mutableStateOf("Evento") }

    LaunchedEffect(socioId, nombre, apellido, email, numeroSocioStr) {
        vm.setSocioData(
            id     = socioId.orEmpty(),
            email  = email,
            nombre = "$nombre $apellido".trim(),
            numero = numeroSocioStr.takeIf { it.isNotBlank() }
        )
    }

    // 2) Seteamos en el VM de pago (asignar = "setear")
    LaunchedEffect(socioId, nombre, apellido, email, numeroSocioStr) {
        vm.socioId      = socioId.orEmpty()
        vm.socioEmail   = email
        vm.socioNombre  = "$nombre $apellido".trim()
        vm.socioNumero  = numeroSocioStr.takeIf { it.isNotBlank() }
    }

    // 3) Cargamos nombre del evento y seteamos eventoId en el VM
    LaunchedEffect(eventoId) {
        if (!eventoId.isNullOrBlank()) {
            vm.eventoId = eventoId
            eventosVM.getEventoById(eventoId) { ev ->
                eventoNombre = ev.nombre
                vm.eventoNombre = ev.nombre
            }
        }
    }

    // 4) Eventos del flujo de pago (abrir PayPal / navegar al comprobante)
    LaunchedEffect(Unit) {
        vm.events.collect { e ->
            when (e) {
                is EventoPagoViewModel.UiEvent.OpenApproval -> {
                    CustomTabsIntent.Builder().setShowTitle(true).build()
                        .launchUrl(context, Uri.parse(e.url))
                }
                is EventoPagoViewModel.UiEvent.Result -> {
                    if (e.success) {
                        navController.navigate("eventoPagadoScreen/${e.orderId}") {
                            launchSingleTop = true
                        }
                    } else {
                        // TODO: Snackbar/Toast con e.message
                    }
                }
            }
        }
    }

    // 5) Capturamos al volver a la app
    DisposableEffect(Unit) {
        val obs = LifecycleEventObserver { _, ev ->
            if (ev == Lifecycle.Event.ON_RESUME) vm.refreshStatus()
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    // 6) UI
    Scaffold(topBar = { TopAppBar(title = { Text("Pagar evento") }) }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp)) {
            Text("Evento: $eventoNombre")
            Text("Importe: ${"%.2f".format(java.util.Locale.US, precio)} €")
            Spacer(Modifier.height(12.dp))
            Button(onClick = { vm.startCheckoutEvento(precio, eventoNombre) }) {
                Text("Pagar con PayPal")
            }
        }
    }
}
