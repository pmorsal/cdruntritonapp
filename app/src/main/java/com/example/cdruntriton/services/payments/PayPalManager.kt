package com.example.cdruntriton.services.payments

import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.Locale
import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore


class PayPalManager(ctx: Context) {

    // 1. Contexto de aplicación siempre
    private val context = ctx.applicationContext
    private val client        = OkHttpClient()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    /* 1. Crear orden */
    suspend fun iniciarPago(
        total: Double,
        socioId: String,
        productos: List<String>,
        callback: (Resultado) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            val (approvalUrl, orderId) = crearOrden(total)

            withContext(Dispatchers.Main) {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(approvalUrl))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                callback(Resultado.OrdenCreada(orderId))
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) { callback(Resultado.Error(e)) }
        }
    }

    /* 2. Validar / capturar orden */
    suspend fun validarPago(
        orderId: String,
        socioId: String,
        productos: List<String>,
        total: Double,
        callback: (Resultado) -> Unit
    ) = withContext(Dispatchers.IO) {
        try {
            val capturada = capturarOrden(orderId)
            if (!capturada) {
                callback(Resultado.Error(IllegalStateException("No se pudo capturar la orden")))
                return@withContext
            }

            // Fire-and-forget: intentá registrar, pero no bloquees la UX si falla
            registrarTransaccionAsync(
                orderId = orderId,
                socioId = socioId,
                productos = productos,
                total = total
            )

            // Captura OK → éxito (la app navega a PagoExitoso)
            callback(Resultado.Exito(orderId))

        } catch (e: Exception) {
            callback(Resultado.Error(e))
        }
    }



    // NUEVO: crear orden sin abrir navegador
    suspend fun crearOrdenSolo(total: Double): Pair<String, String> =
        withContext(Dispatchers.IO) { crearOrden(total) }



    /* Helpers HTTP */
    private fun crearOrden(total: Double): Pair<String, String> {
        val requestBody = JSONObject()
            .put("amount", String.format(Locale.US, "%.2f", total)) // ⇐ punto decimal garantizado
            .put("currency", "EUR")
            .toString()
            .toRequestBody(jsonMediaType)

        val req = Request.Builder()
            .url(PAYPAL_ORDER_ENDPOINT)
            .post(requestBody)
            .build()

        client.newCall(req).execute().use { res ->
            check(res.isSuccessful) { "HTTP ${res.code}" }
            val bodyStr = res.body?.string() ?: throw Exception("Respuesta vacía de PayPal")
            val jsonRsp = JSONObject(bodyStr)
            return jsonRsp.getString("approval_url") to jsonRsp.getString("order_id")
        }
    }

    private fun capturarOrden(orderId: String): Boolean {
        val req = Request.Builder()
            .url("$PAYPAL_CAPTURE_ENDPOINT?order_id=$orderId")
            .get()
            .build()

        client.newCall(req).execute().use { res ->
            check(res.isSuccessful) { "HTTP ${res.code}" }
            val bodyStr = res.body?.string() ?: throw Exception("Respuesta vacía de PayPal")
            val jsonRsp = JSONObject(bodyStr)
            return jsonRsp.optString("status") == "COMPLETED"
        }
    }

    private fun registrarTransaccionAsync(
        orderId: String,
        socioId: String,
        productos: List<String>,
        total: Double
    ) {
        val data = hashMapOf(
            "socioId" to socioId,
            "productos" to productos,
            "total" to total,
            "metodoPago" to "PayPal",
            "estado" to "completado",
            "fecha" to Timestamp.now(),
            "orderId" to orderId // usamos "orderId" en lugar de "referencia"
        )
        FirebaseFirestore.getInstance()
            .collection("transacciones")
            .add(data)
            .addOnFailureListener { e -> Log.e("PayPal", "Error registrando transacción", e) }
    }


    /* Resultados */
    sealed interface Resultado {
        data class OrdenCreada(val orderId: String) : Resultado
        data class Exito(val orderId: String)      : Resultado   // ← era object
        data class Error(val e: Exception)         : Resultado
    }

    companion object {
        private const val PAYPAL_ORDER_ENDPOINT =
            "https://createpaypalorder-wsqn2rbc6q-uc.a.run.app"
        private const val PAYPAL_CAPTURE_ENDPOINT =
            "https://capturepaypalorder-wsqn2rbc6q-uc.a.run.app"
    }
}
