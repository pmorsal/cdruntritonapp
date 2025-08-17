package com.example.cdruntriton.ui.runtricarnet

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
fun CuotaPagadaScreen(
    refId: String?,
    navController: NavController,
    cuotaVM: CuotaViewModel = viewModel()
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val db = remember { FirebaseFirestore.getInstance() }

    // Si no viene en la ruta, usa el guardado en prefs
    val effectiveRefId = remember(refId) { refId ?: cuotaVM.getPendingOrderId() }

    // Estado local (reutiliza VM si venimos "calientes")
    var socioNombre by remember { mutableStateOf(cuotaVM.socioNombre.orEmpty()) }
    var socioNumero by remember { mutableStateOf(cuotaVM.socioNumero.orEmpty()) }
    var importe     by remember { mutableDoubleStateOf(cuotaVM.ultimoImporte) }
    var loadingPago by remember { mutableStateOf(false) }

    val bmpLogo = remember { BitmapFactory.decodeResource(context.resources, R.drawable.triton_logo2) }

    // Carga robusta: ¡usa SIEMPRE effectiveRefId!
    LaunchedEffect(effectiveRefId) {
        val id = effectiveRefId ?: return@LaunchedEffect
        if (socioNombre.isNotBlank() && !socioNombre.equals("Usuario Apellido", true) &&
            socioNumero.isNotBlank() && !socioNumero.equals("N/A", true) &&
            importe > 0.0
        ) return@LaunchedEffect

        loadingPago = true
        runCatching {
            val pago = db.collection("pagos_cuota").document(id).get().await()
            if (pago.exists()) {
                // Importe
                pago.getDouble("total")?.let { importe = it }

                // Nombre (descarta placeholders)
                pago.getString("socioNombre")?.let { n ->
                    socioNombre =
                        if (n.isNotBlank() && !n.equals("Usuario Apellido", true) && !n.equals("Usuario", true))
                            n
                        else ""
                }

                // Nº socio (descarta N/A)
                pago.getString("socioNumero")?.let { ns ->
                    socioNumero = if (ns.isNotBlank() && !ns.equals("N/A", true)) ns else ""
                }

                // Si faltan, completa desde el socio
                if (socioNombre.isBlank() || socioNumero.isBlank()) {
                    val socioIdDoc = pago.getString("socioId") ?: cuotaVM.socioId
                    if (socioIdDoc.isNotBlank()) {
                        val sdoc = db.collection("socios").document(socioIdDoc).get().await()
                        if (sdoc.exists()) {
                            val nom = sdoc.getString("nombre").orEmpty().trim()
                            val ape = sdoc.getString("apellidos").orEmpty().trim()
                            val num = sdoc.getLong("numeroSocio")?.toString().orEmpty()
                            if (socioNombre.isBlank()) {
                                socioNombre = listOf(nom, ape).filter { it.isNotBlank() }.joinToString(" ")
                            }
                            if (socioNumero.isBlank() && num.isNotBlank()) socioNumero = num
                        }
                    }
                }
            }
        }
        loadingPago = false
    }

    val eur by remember(importe) {
        derivedStateOf { String.format(Locale("es", "ES"), "%.2f €", importe) }
    }

    // Fallbacks SOLO para UI
    val socioNombreUI = socioNombre.ifBlank { "—" }
    val socioNumeroUI = socioNumero.ifBlank { "—" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("¡Cuota pagada exitosamente!", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(containerColor = scheme.surfaceVariant),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = scheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(if (loadingPago) "Confirmando pago…" else "Pago confirmado",
                        style = MaterialTheme.typography.titleMedium)
                }

                Spacer(Modifier.height(8.dp))
                RowLine("Referencia", effectiveRefId.orEmpty())
                RowLine("Nombre", socioNombreUI)
                RowLine("Nº de socio", socioNumeroUI)
                RowLine("Importe", eur, bold = true)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Gracias por renovar tu membresía.\n" +
                    "En breve recibirás un correo con el comprobante y las instrucciones para el uso de tu carnet."
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val uri = ReceiptPdf.generarReciboCuota(
                    context = context,
                    refId = effectiveRefId.orEmpty(),
                    // Fallbacks SOLO para el PDF
                    socioNombre = socioNombre.ifBlank { "Socio" },
                    socioId = socioNumero.ifBlank { "N/A" },
                    importe = importe,
                    logo = bmpLogo
                )
                ReceiptPdf.abrirPdf(context, uri)
            },
            enabled = !effectiveRefId.isNullOrBlank() && importe > 0.0,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Descargar recibo (PDF)") }

        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = {
                navController.navigate("home") {
                    popUpTo("home") { inclusive = true }
                    launchSingleTop = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Volver al Home") }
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



