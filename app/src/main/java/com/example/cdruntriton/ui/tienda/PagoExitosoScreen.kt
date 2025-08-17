package com.example.cdruntriton.ui.tienda

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.cdruntriton.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun PagoExitosoScreen(
    refId: String?,
    navController: NavController
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current

    var loadingTx by remember { mutableStateOf(true) }
    var generating by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }

    var socioId by remember { mutableStateOf<String?>(null) }
    var socioEmail by remember { mutableStateOf<String?>(null) }
    var total by remember { mutableDoubleStateOf(0.0) }
    var productos by remember { mutableStateOf<List<String>>(emptyList()) }

    // Carga de la transacción
    LaunchedEffect(refId) {
        val id = refId ?: return@LaunchedEffect
        try {
            val snap = FirebaseFirestore.getInstance()
                .collection("transacciones")
                .whereEqualTo("orderId", id)
                .limit(1)
                .get()
                .await()
            if (!snap.isEmpty) {
                val d = snap.documents.first()
                socioId = d.getString("socioId")
                socioEmail = d.getString("socioEmail")
                total = d.getDouble("total") ?: 0.0
                productos = (d.get("productos") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
            }
        } catch (e: Exception) {
            scope.launch { snackbar.showSnackbar("No se pudo cargar el pedido: ${e.message}") }
        } finally {
            loadingTx = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Pago exitoso") })
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        if (loadingTx) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Header “success”
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    "¡Pago registrado correctamente!",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            // Resumen
            ElevatedCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Referencia:", fontWeight = FontWeight.Medium)
                        Text(refId.orEmpty())
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(refId.orEmpty()))
                            scope.launch { snackbar.showSnackbar("Referencia copiada") }
                        }) {
                            Icon(
                                painter = painterResource(R.drawable.baseline_content_copy_24),
                                contentDescription = "Copiar"
                            )
                        }
                    }

                    HorizontalDivider()

                    Text("Resumen de compra", style = MaterialTheme.typography.titleMedium)

                    if (productos.isEmpty()) {
                        Text("• (sin productos)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        productos.forEach { Text("• $it") }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "%,.2f €".format(Locale.US, total),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Acciones
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            generating = true
                            val uri = generarTicketPDF(
                                context = context,
                                orderId = refId.orEmpty(),
                                socioId = socioId,
                                socioEmail = socioEmail,
                                total = total,
                                productos = productos
                            )
                            generating = false
                            if (uri != null) abrirPdf(context, uri)
                            else snackbar.showSnackbar("No se pudo generar el PDF")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !generating,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_picture_as_pdf_24),
                        contentDescription = "PDF"
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (generating) "Generando…" else "Descargar ticket (PDF)")
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            sending = true
                            val ok = registrarAvisoVestuario(
                                refId = refId.orEmpty(),
                                socioId = socioId,
                                socioEmail = socioEmail,
                                total = total,
                                productos = productos
                            )
                            sending = false
                            snackbar.showSnackbar(if (ok) "Aviso enviado a Vestuario" else "No se pudo registrar el aviso")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !sending
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (sending) "Enviando aviso…" else "Avisar a Vestuario")
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Te llegará un correo con la confirmación. Guarda el ticket para recoger el pedido.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Volver al Home")
            }
        }
    }
}

/* ---------- Helpers ---------- */

private suspend fun registrarAvisoVestuario(
    refId: String,
    socioId: String?,
    socioEmail: String?,
    total: Double,
    productos: List<String>
): Boolean = try {
    val data = hashMapOf(
        "refId" to refId,
        "socioId" to (socioId ?: ""),
        "socioEmail" to (socioEmail ?: ""),
        "total" to total,
        "productos" to productos,
        "fecha" to Timestamp.now(),
        "estado" to "pendiente"
    )
    FirebaseFirestore.getInstance().collection("avisos_vestuario").add(data).await()
    true
} catch (_: Exception) { false }

private fun abrirPdf(context: android.content.Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Abrir PDF"))
}

@RequiresApi(Build.VERSION_CODES.Q)
private fun generarTicketPDF(
    context: android.content.Context,
    orderId: String,
    socioId: String?,
    socioEmail: String?,
    total: Double,
    productos: List<String>
): Uri? = try {
    val pdf = android.graphics.pdf.PdfDocument()
    val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdf.startPage(pageInfo)
    val c = page.canvas

    val title = android.graphics.Paint().apply { textSize = 20f; isFakeBoldText = true }
    val h2    = android.graphics.Paint().apply { textSize = 16f; isFakeBoldText = true }
    val body  = android.graphics.Paint().apply { textSize = 12f }
    val bold  = android.graphics.Paint().apply { textSize = 12f; isFakeBoldText = true }

    var y = 40f

    // Logo
    runCatching {
        val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.triton_logo2)
        bmp?.let {
            val targetH = 48
            val ratio = it.width.toFloat() / it.height
            val w = (targetH * ratio).toInt()
            val scaled = Bitmap.createScaledBitmap(it, w, targetH, true)
            c.drawBitmap(scaled, 40f, y - 24f, null)
        }
    }

    // QR con la referencia
    runCatching {
        val size = 120
        val bits = QRCodeWriter().encode(orderId, BarcodeFormat.QR_CODE, size, size)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (x in 0 until size) for (y2 in 0 until size) {
            bmp.setPixel(x, y2, if (bits[x, y2]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
        c.drawBitmap(bmp, pageInfo.pageWidth - size - 40f, 20f, null)
    }

    c.drawText("Comprobante de compra", 40f, y + 40f, title); y += 66f
    c.drawText("Referencia de pago: $orderId", 40f, y, body); y += 18f
    val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
    c.drawText("Fecha: $fecha", 40f, y, body); y += 16f
    socioId?.takeIf { it.isNotBlank() }?.let { c.drawText("Socio: $it", 40f, y, body); y += 16f }
    socioEmail?.takeIf { it.isNotBlank() }?.let { c.drawText("Email: $it", 40f, y, body); y += 20f }

    c.drawText("Productos:", 40f, y, h2); y += 18f
    if (productos.isEmpty()) {
        c.drawText("• (no informado)", 50f, y, body); y += 16f
    } else {
        productos.forEach { p ->
            val maxChars = 80
            p.chunked(maxChars).forEachIndexed { i, line ->
                val prefix = if (i == 0) "• " else "  "
                c.drawText(prefix + line, 50f, y, body); y += 16f
            }
        }
    }
    y += 6f
    c.drawText("Total:", 40f, y, bold)
    c.drawText("%,.2f €".format(Locale.US, total), 90f, y, body); y += 22f

    // Pie
    y = maxOf(y + 20f, pageInfo.pageHeight - 140f)
    c.drawText("VESTUARIO C.D. RUNTRITON", 40f, y, h2); y += 18f
    c.drawText("K’laito Boutique – C/ Ingeniero de La Cierva (San Ginés).", 40f, y, body); y += 16f
    c.drawText("Horario: L–S 10:00–14:00 (tardes cerrado).", 40f, y, body); y += 16f
    c.drawText("Consultas tallas: 968 50 82 61", 40f, y, body); y += 16f
    c.drawText("WhatsApp: 661 943 824 – Email: vestuario.runtriton@gmail.com", 40f, y, body)

    pdf.finishPage(page)

    // Guardar en Descargas
    val name = "Ticket_$orderId.pdf"
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, name)
        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
        put(MediaStore.Downloads.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
    resolver.openOutputStream(uri!!)?.use { os -> pdf.writeTo(os) }
    values.clear(); values.put(MediaStore.Downloads.IS_PENDING, 0)
    resolver.update(uri, values, null, null)
    pdf.close()
    uri
} catch (e: Exception) {
    e.printStackTrace()
    null
}

/** await helper sin dependencias externas */
private suspend fun <T> com.google.android.gms.tasks.Task<T>.await(): T =
    kotlinx.coroutines.suspendCancellableCoroutine { cont ->
        addOnSuccessListener { cont.resume(it) { cause, _, _ -> } }
        addOnFailureListener { e -> cont.resumeWith(Result.failure(e)) }
    }

