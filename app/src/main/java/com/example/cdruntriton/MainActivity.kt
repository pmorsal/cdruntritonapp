package com.example.cdruntriton

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.cdruntriton.ui.admin.socios.SociosViewModel
import com.example.cdruntriton.ui.auth.AuthViewModel
import com.example.cdruntriton.ui.configuracion.ConfigViewModel
import com.example.cdruntriton.ui.home.HomeViewModel
import com.example.cdruntriton.ui.navigation.AppNavHost
import com.example.cdruntriton.ui.theme.CDRuntritonTheme
import com.example.cdruntriton.ui.theme.ThemeMode
import com.example.cdruntriton.ui.tienda.TiendaViewModel
import com.example.cdruntriton.ui.admin.tienda.AdminTiendaViewModel

class MainActivity : ComponentActivity() {

    // ViewModels
    private val authViewModel: AuthViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels()
    private val configViewModel: ConfigViewModel by viewModels()
    private val tiendaViewModel: TiendaViewModel by viewModels()
    private val sociosViewModel: SociosViewModel by viewModels()
    private val adminTiendaViewModel: AdminTiendaViewModel by viewModels()

    // NavController (lo inicializaremos dentro de setContent)
    private lateinit var navController: NavHostController

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1) Si la app se inicia por un deep link, lo manejamos aquí
        handleDeepLinkIfNeeded(intent)

        setContent {
            navController = rememberNavController()

            val themeMode by configViewModel.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
            CDRuntritonTheme(themeMode = themeMode) {

                RequestNotificationPermission()

                // Inicializar/cargar cosas
                LaunchedEffect(Unit) {
                    val context = this@MainActivity
                    authViewModel.initUserState(context)
                    homeViewModel.iniciarCargaNotificaciones(context)
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Tu NavHost
                    AppNavHost(
                        navController = navController,
                        authViewModel = authViewModel,
                        adminTiendaViewModel = adminTiendaViewModel,  // ✅ PASARLO
                        modifier = Modifier.padding(innerPadding)
                    )

                    // Si el usuario ya está autenticado, ir a "home"
                    LaunchedEffect(Unit) {
                        if (authViewModel.isUserAuthenticated(this@MainActivity)) {
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    }
                }

                // Manejo de refIdPendiente para pagos exitosos en tienda
                LaunchedEffect(tiendaViewModel.refIdPendiente) {
                    tiendaViewModel.refIdPendiente?.let { refId ->
                        navController.navigate("pagoExitosoScreen/$refId") {
                            popUpTo("carrito") { inclusive = true }
                        }
                        tiendaViewModel.refIdPendiente = null
                    }
                }

                // 💡 (Opcional) Manejo de "eventoPagadoPendiente" si quisieras un approach idéntico al de la tienda
                // Similar a tiendaViewModel.refIdPendiente, podrías tener un eventoViewModel.refIdPendiente
                // para cuando el navController no esté listo inmediatamente.
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLinkIfNeeded(intent)
    }

    private fun handleDeepLinkIfNeeded(intent: Intent) {
        val data: Uri? = intent.data
        if (data != null) {
            val scheme = data.scheme        // "runtriton"
            val host = data.host           // e.g. "pago_exitoso", "cuota_pagada", "evento_pagado"
            val refId = data.getQueryParameter("ref_id")
            val socioId = data.getQueryParameter("socioId")
            val eventoId = data.getQueryParameter("eventoId") // 💡 para evento_pagado

            // 1) Pago de cuota
            if (scheme == "runtriton" && host == "cuota_pagada" && !refId.isNullOrEmpty() && !socioId.isNullOrEmpty()) {
                sociosViewModel.actualizarEstadoCuota(
                    socioId = socioId,
                    onSuccess = {
                        if (::navController.isInitialized) {
                            navController.navigate("cuotaPagadaScreen/$refId") {
                                popUpTo("runtricarnet") { inclusive = true }
                            }
                        } else {
                            // Si navController no está listo, maneja un approach similar al refIdPendiente
                            // sociosViewModel.cuotaPagadaPendiente = refId
                        }
                    },
                    onError = { error ->
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
                    }
                )
            }

            // 2) Pago exitoso (Tienda u otro) => "pago_exitoso"
            if (scheme == "runtriton" && host == "pago_exitoso" && !refId.isNullOrEmpty()) {
                tiendaViewModel.vaciarCarrito()
                if (::navController.isInitialized) {
                    navController.navigate("pagoExitosoScreen/$refId") {
                        popUpTo("carrito") { inclusive = true }
                    }
                } else {
                    tiendaViewModel.guardarRefIdPendiente(refId)
                }
            }

            // 3) 💡 Evento pagado => "evento_pagado"
            if (scheme == "runtriton" && host == "evento_pagado" && !refId.isNullOrEmpty()) {
                // (Opcional) Podrías usar "eventoId" si necesitas actualizar algo en Firestore
                // para marcar que el usuario pagó X evento.
                // e.g. eventosViewModel.marcarPagoEvento(eventoId)

                if (::navController.isInitialized) {
                    // Navega a la pantalla de confirmación: "eventoPagadoScreen/{refId}"
                    navController.navigate("eventoPagadoScreen/$refId") {
                        // popUpTo(...) si quieres cerrar otras pantallas
                    }
                } else {
                    // Guarda el refId en un ViewModel, igual que con la tienda
                    // e.g. eventosViewModel.refIdPendiente = refId
                }
            }
        }
    }

    @Composable
    fun RequestNotificationPermission() {
        val context = LocalContext.current
        val requestPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                println("✅ Permiso de notificaciones concedido")
            } else {
                println("❌ Permiso de notificaciones denegado")
            }
        }

        LaunchedEffect(context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}









