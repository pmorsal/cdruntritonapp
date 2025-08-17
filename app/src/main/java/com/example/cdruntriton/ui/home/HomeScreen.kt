package com.example.cdruntriton.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.cdruntriton.R
import com.example.cdruntriton.ui.eventos.EventCard
import com.example.cdruntriton.ui.navigation.BottomNavigationBar
import com.example.cdruntriton.ui.runtrientreno.components.TrainingCard
import com.example.cdruntriton.ui.tienda.TiendaCard
import com.example.cdruntriton.ui.tienda.TiendaViewModel
import com.example.cdruntriton.ui.theme.PrimaryColor
import com.example.cdruntriton.ui.theme.DarkColor
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.example.cdruntriton.models.Entreno
import com.example.cdruntriton.models.Evento
import com.example.cdruntriton.models.Federation
import com.example.cdruntriton.models.TiendaItem
import com.example.cdruntriton.ui.auth.AuthViewModel
import com.example.cdruntriton.ui.eventos.EventosViewModel
import com.example.cdruntriton.ui.navigation.NavigationDrawer
import com.example.cdruntriton.ui.runtrientreno.RuntrientrenoViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    socioId: String,
    tiendaViewModel: TiendaViewModel,
    authViewModel: AuthViewModel,
    runtrientrenoViewModel: RuntrientrenoViewModel
) {
    // Obtén el EventosViewModel (asegúrate de usar el mismo que administra los eventos)
    val eventosViewModel: EventosViewModel = viewModel()
    val eventos by eventosViewModel.eventos.collectAsState()

    val isLoading by tiendaViewModel.loading.collectAsState()
    val tiendaItems by tiendaViewModel.items.collectAsState(initial = emptyList())
    val entrenos by runtrientrenoViewModel.entrenosList.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    // Forzamos la recarga desde Firestore al iniciar la pantalla
    LaunchedEffect(key1 = socioId) {
        if (socioId.isNotEmpty()) {
            eventosViewModel.recargarEventos()
        }
    }


    // Si socioId es null, mostramos un indicador de carga
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            NavigationDrawer(
                authViewModel = authViewModel, // Usamos authViewModel correctamente
                onLogoutClick = { navController.navigate("logout") },
                onItemClick = { route -> navController.navigate(route) },
                drawerState = drawerState
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Runtriton", style = MaterialTheme.typography.titleLarge, color = Color.White) },
                    modifier = Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(PrimaryColor, DarkColor)
                        )
                    ),
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            bottomBar = {
                BottomNavigationBar(
                    navController = navController,
                    tiendaViewModel = tiendaViewModel,
                    onMenuClick = {
                        coroutineScope.launch { drawerState.open() } // Abre el NavigationDrawer al hacer clic en el botón de menú
                    }
                )
            }
        ) { innerPadding ->
            // Indicador de carga mientras se cargan los datos
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {

                Text(text = "Eventos cargados: ${eventos.size}")
                // Contenido principal cuando ya se han cargado los datos
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // Sección de eventos
                    EventSection(navController, eventos) {
                        navController.navigate("news")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sección de entrenamientos
                    TrainingSection(
                        entrenos = entrenos, // Pasa la lista actualizada aquí
                        socioId = socioId,
                        onMoreClick = { navController.navigate("entrenamientos") },
                        screenWidth = screenWidth // Pasa screenWidth aquí
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sección de tienda
                    TiendaSection(
                        items = tiendaItems.take(4),
                        onMoreClick = { navController.navigate("tienda") },
                        onItemClick = { item -> navController.navigate("tiendaDetail/${item.id}") }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Sección de federaciones
                    FederationsSection()

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sección de patrocinadores
                    SponsorsSection()
                }
            }
        }
    }
}


@Composable
fun EventSection(
    navController: NavHostController,
    eventos: List<Evento>,
    onMoreClick: () -> Unit
) {
    Column(modifier = Modifier.padding(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Últimos eventos",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(14.dp)
            )
            TextButton(onClick = onMoreClick) {
                Text(text = "Más eventos >>", color = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            eventos.take(4).forEach { evento ->
                EventCard(
                    evento = evento,
                    modifier = Modifier.width(350.dp),
                    onClick = { navController.navigate("eventDetail/${evento.nombre}") }
                )
            }
        }
    }
}

@Composable
fun TrainingSection(
    entrenos: List<Entreno>,
    socioId: String,
    onMoreClick: () -> Unit,
    screenWidth: Dp // Acepta screenWidth como argumento

) {
    val viewModel: RuntrientrenoViewModel = viewModel()

    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Runtrientrenos",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 8.dp)
            )
            TextButton(onClick = onMoreClick) {
                Text(text = "Más entrenamientos >>", color = MaterialTheme.colorScheme.primary)
            }
        }

        if (entrenos.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(entrenos.take(4)) { entreno -> // Mostramos los primeros 4 entrenamientos
                    TrainingCard(
                        entreno = entreno,
                        socioId = socioId,
                        onToggleParticipation = {
                            viewModel.toggleParticipation(entreno.id, socioId)
                        },
                        truncateDescription = true,
                        modifier = Modifier
                            .width((screenWidth * 0.8f).coerceAtLeast(200.dp)) // Tamaño dinámico basado en la pantalla
                            .wrapContentHeight()
                    )
                }
            }
        } else {
            Text(
                text = "No hay entrenamientos disponibles",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground.copy(
                        alpha = 0.6f
                    )
                ),
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}


@Composable
fun TiendaSection(
    items: List<TiendaItem>,
    onMoreClick: () -> Unit,
    onItemClick: (TiendaItem) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tienda",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(14.dp)
            )
            TextButton(onClick = onMoreClick) {
                Text(
                    text = "Ver más >>",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items.take(4).forEach { item ->
                TiendaCard(
                    item = item,
                    modifier = Modifier.width(250.dp),
                    onClick = { onItemClick(item) }
                )
            }
        }
    }
}

    @Composable
    fun FederationsSection() {
        val context = LocalContext.current // Contexto actual para las URLs
        val federations = listOf(
            Federation("RFEA", R.mipmap.ic_rfea_foreground, "https://atletismorfea.es/"),
            Federation("FAMU", R.mipmap.ic_famu_foreground, "https://www.famu.es/"),
            Federation("FEDME", R.mipmap.ic_fedme_foreground, "https://fedme.es/"),
            Federation("FMRM", R.mipmap.ic_fmrm_foreground, "https://www.fmrm.es"),
            Federation("FETRI", R.mipmap.ic_fetri_foreground, "https://triatlon.org"),
            Federation("FTRM", R.mipmap.ic_ftrm_foreground, "https://trimurcia.es")
        )

        Text(
            text = "Federaciones",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(14.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp), // Espacio entre tarjetas
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(federations) { federation ->
                FederationCard(
                    federation = federation,
                    context = context // Pasar contexto local a cada tarjeta
                )
            }
        }
    }



    // Aquí define SponsorsSection de manera independiente
    @Composable
    fun SponsorsSection() {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Asegúrate de que los archivos ic_cabezo_ventura.png y ic_uned.png están en res/drawable
                Image(
                    painter = painterResource(id = R.drawable.ic_uned),
                    contentDescription = "Patrocinador 2",
                    modifier = Modifier.size(64.dp)
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_cabezo_ventura),
                    contentDescription = "Patrocinador 1",
                    modifier = Modifier.size(64.dp)
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_uned),
                    contentDescription = "Patrocinador 2",
                    modifier = Modifier.size(64.dp)
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_cabezo_ventura),
                    contentDescription = "Patrocinador 1",
                    modifier = Modifier.size(64.dp)
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_uned),
                    contentDescription = "Patrocinador 2",
                    modifier = Modifier.size(64.dp)
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_cabezo_ventura),
                    contentDescription = "Patrocinador 1",
                    modifier = Modifier.size(64.dp)
                )
            }
        }
    }











