package com.example.cdruntriton.ui.navigation


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.example.cdruntriton.ui.admin.*
import com.example.cdruntriton.ui.admin.eventos.*
import com.example.cdruntriton.ui.admin.socios.AgregarSocioScreen
import com.example.cdruntriton.ui.admin.socios.EditarSocioScreen
import com.example.cdruntriton.ui.admin.socios.ListaSociosScreen
import com.example.cdruntriton.ui.admin.socios.SociosViewModel
import com.example.cdruntriton.ui.admin.tienda.*
import com.example.cdruntriton.ui.auth.*
import com.example.cdruntriton.ui.configuracion.ConfigAppScreen
import com.example.cdruntriton.ui.configuracion.ConfigViewModel
import com.example.cdruntriton.ui.eventos.*
import com.example.cdruntriton.ui.home.*
import com.example.cdruntriton.ui.perfil.ProfileScreen
import com.example.cdruntriton.ui.runtricarnet.MetodoPagoCuotaScreen
import com.example.cdruntriton.ui.runtricarnet.RuntriCarnetScreen
import com.example.cdruntriton.ui.runtrientreno.*
import com.example.cdruntriton.ui.tienda.*
import kotlinx.coroutines.launch
import com.example.cdruntriton.ui.about.AboutScreen
import com.example.cdruntriton.ui.admin.notificaciones.AgregarNotificacionScreen
import com.example.cdruntriton.ui.admin.notificaciones.EditarNotificacionScreen
import com.example.cdruntriton.ui.admin.notificaciones.ListaNotificacionesScreen
import com.example.cdruntriton.ui.admin.notificaciones.NotificacionesViewModel
import com.example.cdruntriton.ui.contact.ContactFormScreen
import com.example.cdruntriton.ui.runtricarnet.CuotaPagadaScreen
import com.example.cdruntriton.ui.runtricarnet.CuotaViewModel


@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun AppNavHost(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    adminTiendaViewModel: AdminTiendaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // ViewModels compartidos
    val eventosViewModel: EventosViewModel = viewModel()
    val tiendaViewModel: TiendaViewModel = viewModel()
    val sociosViewModel: SociosViewModel = viewModel()
    val cuotaViewModel: CuotaViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
    val runtrientrenoViewModel: RuntrientrenoViewModel = viewModel()
    val configViewModel: ConfigViewModel = viewModel()
    val notificacionesViewModel: NotificacionesViewModel = viewModel()

    // Sincronizar estado de sesión al montar
    LaunchedEffect(Unit) { authViewModel.initUserState(context) }

    // Cuando tengamos socioId, precargar su ficha
    val socioId by authViewModel.socioId.collectAsState()
    LaunchedEffect(socioId) {
        if (!socioId.isNullOrEmpty()) sociosViewModel.getSocioById(socioId!!)
    }

    // Drawer
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavigationDrawer(
                authViewModel = authViewModel,
                drawerState = drawerState,
                onLogoutClick = {
                    coroutineScope.launch {
                        drawerState.close()
                        authViewModel.logoutUser(context)
                        navController.navigate("logout") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                },
                onItemClick = { route ->
                    coroutineScope.launch {
                        drawerState.close()
                        navController.navigate(route) {
                            popUpTo("home") { inclusive = false }
                        }
                    }
                }
            )
        }
    ) {
        val startDestination = remember {
            mutableStateOf(
                if (authViewModel.isUserAuthenticated(context)) "home" else "login"
            )
        }

        NavHost(
            navController = navController,
            startDestination = startDestination.value,
            modifier = modifier
        ) {
            // 1) Autenticación
            authNavigation(
                navController = navController,
                authViewModel = authViewModel
            )

            // 2) Home / Eventos / Noticias
            homeNavigation(
                navController,
                eventosViewModel,
                tiendaViewModel,
                authViewModel,
                runtrientrenoViewModel
            )

            // 3) Admin
            adminNavigation(navController, eventosViewModel, adminTiendaViewModel, sociosViewModel)

            // 4) Tienda
            tiendaNavigation(navController, tiendaViewModel)

            // 5) Entrenamientos
            entrenamientosNavigation(navController, socioId)

            // 6) Perfil / Logout / Acerca
            perfilNavigation(navController, authViewModel)

            // 7) Runtricarnet (cuotas)
            runtricarnetNavigation(navController, sociosViewModel, cuotaViewModel)

            // 8) Configuración
            configuracionNavigation(navController, configViewModel)

            // 9) Contacto + Notificaciones
            contactNavigation(navController)   // <-- ahora está definida más abajo
            notificacionesNavigation(navController, homeViewModel, notificacionesViewModel)

            /* Pago de eventos */
            composable(
                route = "metodoPagoEvento/{eventoId}/{amount}",
                arguments = listOf(
                    navArgument("eventoId") { type = NavType.StringType },
                    navArgument("amount") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val eventoId = backStackEntry.arguments?.getString("eventoId")
                val amount = backStackEntry.arguments?.getString("amount")
                MetodoPagoEventoScreen(
                    navController = navController,
                    eventoId = eventoId,
                    amount = amount,
                    authVM = authViewModel
                )
            }

            composable(
                route = "eventoPagadoScreen/{refId}",
                arguments = listOf(navArgument("refId") { type = NavType.StringType })
            ) { backStackEntry ->
                val refId = backStackEntry.arguments?.getString("refId")
                EventoPagadoScreen(refId = refId, navController = navController)
            }

            // Alias opcional para contacto
            composable("contacta") {
                ContactFormScreen(onContactSent = { navController.popBackStack() })
            }
        }
    }
}

/* ======================= SECCIONES ======================= */

// 1) Autenticación
fun NavGraphBuilder.authNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    composable("login") {
        LoginScreen(
            navController = navController,
            authViewModel = authViewModel, // <- ahora sí lo pasamos
            onContactRedirect = { navController.navigate("contact") }
        )
    }
}



// 2) Home / Eventos / Noticias
fun NavGraphBuilder.homeNavigation(
    navController: NavHostController,
    eventosViewModel: EventosViewModel,
    tiendaViewModel: TiendaViewModel,
    authViewModel: AuthViewModel,
    runtrientrenoViewModel: RuntrientrenoViewModel
) {
    composable("home") {
        val socioId by authViewModel.socioId.collectAsState()
        if (!socioId.isNullOrEmpty()) {
            HomeScreen(
                navController = navController,
                socioId = socioId!!,
                tiendaViewModel = tiendaViewModel,
                authViewModel = authViewModel,
                runtrientrenoViewModel = runtrientrenoViewModel
            )
        } else {
            LoadingScreen()
        }
    }

    composable(
        route = "eventDetail/{eventName}",
        arguments = listOf(navArgument("eventName") { type = NavType.StringType })
    ) { backStackEntry ->
        val eventName = backStackEntry.arguments?.getString("eventName")
        val eventos by eventosViewModel.eventos.collectAsState()
        eventos.find { it.nombre == eventName }?.let { evento ->
            EventDetailScreen(
                evento = evento,
                navController = navController,
                eventosViewModel = eventosViewModel,
                authViewModel = authViewModel
            )
        } ?: Text("Error: Evento no encontrado")
    }

    composable("news") {
        val eventos by eventosViewModel.eventos.collectAsState()
        NewsScreen(navController, eventos)
    }
}

// 3) Administración
fun NavGraphBuilder.adminNavigation(
    navController: NavHostController,
    eventosViewModel: EventosViewModel,
    adminTiendaViewModel: AdminTiendaViewModel,
    sociosViewModel: SociosViewModel
) {
    composable("admin_panel") {
        AdminPanelScreen(
            navController = navController,
            onEventosClick = { navController.navigate("lista_eventos_screen") },
            onProductosClick = { navController.navigate("lista_productos_screen") },
            onSociosClick = { navController.navigate("lista_socios") }
        )
    }

    composable("lista_eventos_screen") {
        ListaEventosScreen(
            navController = navController,
            viewModel = eventosViewModel,
            onAgregarEvento = { navController.navigate("agregar_evento") },
            onEditarEvento = { eventoId -> navController.navigate("editar_evento_screen/$eventoId") }
        )
    }

    composable("agregar_evento") { NewEventForm(navController, eventosViewModel) }

    composable(
        "editar_evento_screen/{eventoId}",
        arguments = listOf(navArgument("eventoId") { type = NavType.StringType })
    ) { backStackEntry ->
        val eventoId = backStackEntry.arguments?.getString("eventoId")
        if (eventoId != null) {
            NewEventForm(
                navController = navController,
                viewModel = eventosViewModel,
                eventoId = eventoId
            )
        } else {
            Text("Error: Evento no encontrado")
        }
    }

    // Socios
    composable("lista_socios") { ListaSociosScreen(navController, sociosViewModel) }
    composable("agregar_socio") { AgregarSocioScreen(navController, sociosViewModel) }
    composable(
        "editar_socio/{socioId}",
        arguments = listOf(navArgument("socioId") { type = NavType.StringType })
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getString("socioId")
        if (id != null) {
            EditarSocioScreen(navController, sociosViewModel, id)
        } else {
            Text("Error: Socio no encontrado")
        }
    }

    // Productos
    composable("lista_productos_screen") {
        AdminTiendaScreen(navController, adminTiendaViewModel)
    }
    composable("agregar_producto") { AdminTiendaForm(navController, adminTiendaViewModel) }
    composable(
        "editar_producto_screen/{productoId}",
        arguments = listOf(navArgument("productoId") { type = NavType.StringType })
    ) { backStackEntry ->
        val productoId = backStackEntry.arguments?.getString("productoId")
        AdminTiendaForm(navController, adminTiendaViewModel, productoId)
    }
}

// 4) Tienda
@RequiresApi(Build.VERSION_CODES.Q)
fun NavGraphBuilder.tiendaNavigation(
    navController: NavHostController,
    tiendaViewModel: TiendaViewModel
) {
    composable("tienda") { TiendaScreen(tiendaViewModel, navController) }
    composable("carrito") { CarritoScreen(tiendaViewModel, navController) }
    composable(
        "tiendaDetail/{itemId}",
        arguments = listOf(navArgument("itemId") { type = NavType.StringType })
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getString("itemId") ?: ""
        TiendaDetailScreen(id, tiendaViewModel, navController)
    }
    composable("metodoPago") { MetodoPagoScreen(tiendaViewModel, navController) }
    composable(
        "pagoExitosoScreen/{refId}",
        arguments = listOf(navArgument("refId") { type = NavType.StringType })
    ) { backStackEntry ->
        val refId = backStackEntry.arguments?.getString("refId")
        PagoExitosoScreen(refId = refId, navController = navController)
    }
}

// 5) Entrenamientos
fun NavGraphBuilder.entrenamientosNavigation(
    navController: NavHostController,
    socioId: String?
) {
    composable("entrenamientos") {
        if (!socioId.isNullOrEmpty()) {
            RuntrientrenoScreen(navController, socioId)
        } else {
            Text("Error: No se encontró socioId para entrenamientos.")
        }
    }
    composable("nuevo_entrenamiento") { NewTrainingScreen(navController) }
}

// 6) Runtricarnet / Cuota
fun NavGraphBuilder.runtricarnetNavigation(
    navController: NavHostController,
    sociosViewModel: SociosViewModel,
    cuotaViewModel: CuotaViewModel
) {
    composable(
        route = "runtricarnet/{socioId}",
        arguments = listOf(navArgument("socioId") { type = NavType.StringType })
    ) { backStackEntry ->
        val socioId = backStackEntry.arguments?.getString("socioId")
        if (!socioId.isNullOrEmpty()) {
            RuntriCarnetScreen(navController, sociosViewModel, socioId)
        } else {
            Text("Error: Socio no encontrado")
        }
    }

    composable(
        route = "metodoPagoCuota/{socioId}/{amount}",
        arguments = listOf(
            navArgument("socioId") { type = NavType.StringType },
            navArgument("amount") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val socioId = backStackEntry.arguments?.getString("socioId")
        val amount = backStackEntry.arguments?.getString("amount")
        MetodoPagoCuotaScreen(
            socioId = socioId,
            amount = amount,
            navController = navController,
            cuotaVM = cuotaViewModel          // ✅ NOMBRE CORRECTO DEL PARÁMETRO
        )
    }

    composable(
        route = "cuotaPagadaScreen/{refId}",
        arguments = listOf(navArgument("refId") { type = NavType.StringType })
    ) { backStack ->
        CuotaPagadaScreen(
            refId = backStack.arguments?.getString("refId"),
            navController = navController,
            cuotaVM = cuotaViewModel
        )
    }
}

// 7) Notificaciones (usuario)
fun NavGraphBuilder.notificacionesNavigation(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    notificacionesViewModel: NotificacionesViewModel
) {
    composable("notificaciones") { NotificationsScreen(navController, homeViewModel) }
    composable("lista_notificaciones") { ListaNotificacionesScreen(navController, notificacionesViewModel) }
    composable("agregar_notificacion") {
        AgregarNotificacionScreen(
            navController,
            notificacionesViewModel
        ) {
            navController.popBackStack()
            navController.navigate("lista_notificaciones")
        }
    }
    composable(
        "editar_notificacion/{notificacionId}",
        arguments = listOf(navArgument("notificacionId") { type = NavType.StringType })
    ) { backStackEntry ->
        val notificacionId = backStackEntry.arguments?.getString("notificacionId") ?: ""
        EditarNotificacionScreen(navController, notificacionesViewModel, notificacionId)
    }
}

// 8) Configuración
fun NavGraphBuilder.configuracionNavigation(
    navController: NavHostController,
    configViewModel: ConfigViewModel
) {
    composable("configuracion") { ConfigAppScreen(navController, configViewModel) }
}

// 9) Perfil / Logout / Acerca
fun NavGraphBuilder.perfilNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel
) {
    composable("perfil") { ProfileScreen(navController, authViewModel) }
    composable("logout") {
        // Tu LogoutScreen original requiere context y authViewModel
        LogoutScreen(
            navController = navController,
            context = LocalContext.current,       // <-- agregado
            authViewModel = authViewModel         // <-- agregado
        )
    }
    composable("acerca") { AboutScreen(navController) }
}

// 10) Contacto (faltaba)
fun NavGraphBuilder.contactNavigation(navController: NavHostController) {
    composable("contact") {
        ContactFormScreen(
            onContactSent = { navController.popBackStack() }
        )
    }
}

/* -------- Pantalla de carga ------- */
@Composable
fun LoadingScreen() {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color.Red)
            Spacer(Modifier.height(16.dp))
            Text("Cargando datos del usuario...", fontSize = 16.sp, color = Color.Black)
        }
    }
}

















