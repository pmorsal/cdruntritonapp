package com.example.cdruntriton.ui.eventos

import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cdruntriton.R
import com.example.cdruntriton.ui.common.ReceiptPdf
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.Locale

@Composable
fun EventoPagadoScreen(
    refId: String?,
    navController: NavController,
    vm: EventoPagoViewModel = viewModel()
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }

    // Estado mostrado en pantalla (con fallback a Firestore si hace falta)
    var eventoNombre by remember { mutableStateOf(vm.eventoNombre.ifBlank { "" }) }
    var socioNombre  by remember { mutableStateOf(vm.socioNombre.orEmpty()) }
    var socioNumero  by remember { mutableStateOf(vm.socioNumero.orEmpty()) }
    var importe      by remember { mutableDoubleStateOf(vm.ultimoImporte) }

    val eur = remember(importe) { String.format(Locale("es","ES"), "%.2f €", importe) }
    val logoBmp = BitmapFactory.decodeResource(context.resources, R.drawable.triton_logo2)

    // Si venimos “en frío” (solo con refId) completa datos desde pagos_evento/{refId}
    LaunchedEffect(refId) {
        if (!refId.isNullOrBlank() && (importe <= 0.0 || eventoNombre.isBlank())) {
            try {
                val snap = db.collection("pagos_evento").document(refId).get().await()
                if (snap.exists()) {
                    eventoNombre = snap.getString("eventoNombre") ?: eventoNombre
                    socioNombre  = snap.getString("socioNombre")  ?: socioNombre
                    socioNumero  = snap.getString("socioNumero")  ?: socioNumero
                    importe      = snap.getDouble("total") ?: importe
                }
            } catch (_: Exception) { /* no-op */ }
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("¡Pago del evento exitoso!", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                RowLine("Referencia", refId.orEmpty())
                RowLine("Evento", eventoNombre.ifBlank { "Evento" })
                RowLine("Socio", socioNombre.ifBlank { "Socio" })
                RowLine("Nº de socio", socioNumero.ifBlank { "—" })
                RowLine("Importe", eur, bold = true)
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                try {
                    val uri: Uri = ReceiptPdf.generarTicketEvento(
                        context = context,
                        refId = refId.orEmpty(),
                        eventoNombre = eventoNombre.ifBlank { "Evento" },
                        socioNombre = socioNombre.ifBlank { "Socio" },
                        socioNumero = socioNumero.ifBlank { null },
                        importe = if (vm.ultimoImporte > 0) vm.ultimoImporte else importe,
                        logo = logoBmp
                    )
                    ReceiptPdf.abrirPdf(context, uri)
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "No se pudo generar el ticket: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Descargar / Ver ticket (PDF)") }

        Spacer(Modifier.height(16.dp))
        Text("En breve recibirás un correo con la confirmación.")

        Spacer(Modifier.height(24.dp))
        TextButton(
            onClick = {
                navController.navigate("home") {
                    popUpTo("home") { inclusive = true }
                    launchSingleTop = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Volver al inicio") }
    }
}

@Composable
private fun RowLine(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    }
}
