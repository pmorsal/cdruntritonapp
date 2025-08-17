package com.example.cdruntriton.ui.eventos

import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.cdruntriton.R
import com.example.cdruntriton.models.Comentario
import com.example.cdruntriton.models.Evento
import com.example.cdruntriton.ui.auth.AuthViewModel
import com.example.cdruntriton.ui.theme.AccentColor
import com.example.cdruntriton.ui.theme.PrimaryColor
import kotlinx.coroutines.launch


@Composable
fun EventDetailScreen(
    evento: Evento,
    navController: NavHostController,
    eventosViewModel: EventosViewModel,
    authViewModel: AuthViewModel
) {
    // ------------ Estado local (likes / comentarios) ------------
    var likesCount by remember { mutableIntStateOf(evento.likesCount) }
    var isLiked by remember { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }

    // ------------ Estado sesión ------------
    val socioId     by authViewModel.socioId.collectAsState()
    val nombre      by authViewModel.userName.collectAsState()
    val apellidos   by authViewModel.userApellido.collectAsState()
    val email       by authViewModel.userEmail.collectAsState()
    val numeroSocio by authViewModel.numeroSocio.collectAsState()
    val isAdmin     by authViewModel.isAdmin.collectAsState()

    val socioNombreCompleto = remember(nombre, apellidos) { "$nombre $apellidos".trim() }

    val scope          = rememberCoroutineScope()
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // VM de pago de eventos
    val pagoVM: EventoPagoViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    // ---- 1) Pasar datos al VM al entrar ----
    LaunchedEffect(socioId, evento.id) {
        if (!socioId.isNullOrBlank()) {
            pagoVM.setSocioData(
                id     = socioId!!,
                email  = email,
                nombre = socioNombreCompleto,
                numero = numeroSocio
            )
            // Si añadiste setEventoData en el VM, úsalo; si no, setea directamente:
            // pagoVM.setEventoData(evento.id, evento.nombre)
            pagoVM.eventoId = evento.id
            pagoVM.eventoNombre = evento.nombre
        }
    }

    // ---- 2) Escuchar eventos del VM (abrir PayPal / navegar) ----
    LaunchedEffect(Unit) {
        pagoVM.events.collect { e ->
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

    // ---- 3) Al volver desde PayPal, intentar capturar ----
    DisposableEffect(Unit) {
        val obs = LifecycleEventObserver { _, ev ->
            if (ev == Lifecycle.Event.ON_RESUME) {
                // Si el SO mató la app, esto reanuda; si no hay pendiente, hacemos el flujo normal
                if (!pagoVM.tryResumePendingEvent()) {
                    pagoVM.refreshStatus()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }


    // ========================= UI =========================
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = AccentColor)
        }

        Spacer(Modifier.height(16.dp))

        AsyncImage(
            model = evento.imageUrl,
            contentDescription = "Imagen del evento",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp)),
            placeholder = painterResource(R.drawable.placeholder),
            error = painterResource(R.drawable.placeholder_error),
            onError = { /* opcional: log o snackbar */ }
        )


        Spacer(Modifier.height(16.dp))

        if (evento.nombre.isNotBlank()) {
            Text(
                text = evento.nombre,
                style = MaterialTheme.typography.headlineMedium.copy(color = AccentColor),
                modifier = Modifier.padding(16.dp)
            )
        }

        if (evento.descripcion.isNotBlank()) {
            Text(
                text = evento.descripcion,
                style = MaterialTheme.typography.bodyLarge.copy(color = AccentColor),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            IconButton(onClick = {
                isLiked = !isLiked
                likesCount += if (isLiked) 1 else -1
                scope.launch { eventosViewModel.updateLikesCount(evento.id, likesCount) }
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = "Me gusta",
                        tint = if (isLiked) Color.Red else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(likesCount.toString(), color = Color.Gray, fontSize = 14.sp)
                }
            }

            IconButton(onClick = { showComments = !showComments }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_comment),
                        contentDescription = "Comentar",
                        tint = Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Botones: Ubicación / Inscribirse / Pagar
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            if (evento.ubicacionUrl.isNotBlank()) {
                CircularButton(R.drawable.baseline_location, "Ubicación") {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(evento.ubicacionUrl)))
                }
            }
            if (evento.inscripcionUrl.isNotBlank()) {
                CircularButton(R.drawable.baseline_link, "Inscribirse") {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(evento.inscripcionUrl)))
                }
            }
            if (evento.incluyePago && evento.precio > 0.0) {
                CircularButton(R.drawable.baseline_euro, "Pagar") {
                    // Nuevo flujo: abrimos PayPal con el VM (sin navegar a WebView)
                    pagoVM.startCheckoutEvento(precio = evento.precio, eNombre = evento.nombre)
                }
            }
        }

        if (showComments) {
            Spacer(Modifier.height(16.dp))
            val comentarios by eventosViewModel.getComentariosDelEvento(evento.id)
                .collectAsState(initial = emptyList())

            Text(
                text = "Comentarios",
                style = MaterialTheme.typography.titleMedium.copy(color = AccentColor),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp)
            ) {
                items(comentarios) { comentario ->
                    val puedeBorrar = isAdmin || (comentario.autorId == socioId)
                    ComentarioItem(
                        comentario = comentario,
                        puedeBorrar = puedeBorrar,
                        onBorrar = { eventosViewModel.borrarComentario(evento.id, comentario.id) }
                    )
                    HorizontalDivider()
                }
            }

            Spacer(Modifier.height(8.dp))
            var nuevoComentario by remember { mutableStateOf("") }
            Row {
                OutlinedTextField(
                    value = nuevoComentario,
                    onValueChange = { nuevoComentario = it },
                    label = { Text("Escribe un comentario...") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    if (nuevoComentario.isNotBlank()) {
                        eventosViewModel.agregarComentario(
                            eventoId = evento.id,
                            mensaje = nuevoComentario,
                            autorId = socioId ?: "",
                            autorNombre = socioNombreCompleto
                        )
                        nuevoComentario = ""
                    }
                }) { Text("Enviar") }
            }
        }
    }
}

// ------------------------------------------------------------------------
// Botón circular para Ubicación/Inscribirse/Pagar
// ------------------------------------------------------------------------
@Composable
fun CircularButton(
    icon: Int,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .wrapContentSize()
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(28.dp)) // círculo
                .background(PrimaryColor)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = AccentColor,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

// ------------------------------------------------------------------------
// Composable: ComentarioItem
// ------------------------------------------------------------------------
@Composable
fun ComentarioItem(
    comentario: Comentario,
    puedeBorrar: Boolean,
    onBorrar: () -> Unit
) {
    Column(modifier = Modifier.padding(8.dp)) {
        Text(
            text = comentario.autorNombre ?: "Desconocido",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = AccentColor
        )
        Text(
            text = comentario.mensaje,
            style = MaterialTheme.typography.bodyMedium.copy(color = AccentColor)
        )

        if (puedeBorrar) {
            IconButton(onClick = onBorrar) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Borrar comentario",
                    tint = Color.Red
                )
            }
        }
    }
}

















