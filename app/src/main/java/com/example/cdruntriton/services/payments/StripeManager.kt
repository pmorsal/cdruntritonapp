package com.example.cdruntriton.services.payments

import androidx.activity.ComponentActivity
import android.util.Log
import android.widget.Toast
import com.stripe.android.Stripe
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import kotlinx.coroutines.*

class StripeManager(private val activity: ComponentActivity) {  // <-- Ahora recibe ComponentActivity
    private val stripe: Stripe = Stripe(activity, "tu_clave_publica_de_stripe")
    private val paymentSheet = PaymentSheet(activity, ::onPaymentSheetResult)

    private var onSuccessCallback: (() -> Unit)? = null
    private var onFailureCallback: ((Exception) -> Unit)? = null

    /**
     * Inicia el pago con Stripe.
     */
    fun iniciarPago(
        totalCompra: Double,
        socioId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        onSuccessCallback = onSuccess
        onFailureCallback = onFailure

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val clientSecret = obtenerPaymentIntentDesdeBackend(totalCompra)
                withContext(Dispatchers.Main) {
                    paymentSheet.presentWithPaymentIntent(clientSecret)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onFailure(e)
                    Toast.makeText(activity, "Error en el pago: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * Maneja el resultado del pago con Stripe.
     */
    private fun onPaymentSheetResult(result: PaymentSheetResult) {
        when (result) {
            is PaymentSheetResult.Completed -> {
                Log.d("StripeManager", "Pago exitoso")
                onSuccessCallback?.invoke()
            }
            is PaymentSheetResult.Canceled -> {
                Log.w("StripeManager", "Pago cancelado por el usuario")
                Toast.makeText(activity, "Pago cancelado", Toast.LENGTH_SHORT).show()
            }
            is PaymentSheetResult.Failed -> {
                Log.e("StripeManager", "Error en el pago: ${result.error.message}")
                Toast.makeText(activity, "Error en el pago: ${result.error.message}", Toast.LENGTH_SHORT).show()
                onFailureCallback?.invoke(result.error as Exception)
            }
        }
    }

    /**
     * Obtiene un PaymentIntent desde el backend de Stripe.
     */
    private fun obtenerPaymentIntentDesdeBackend(total: Double): String {
        val url = java.net.URL("https://tu-servidor.com/api/create-payment-intent")
        val connection = url.openConnection() as java.net.HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")

        val body = org.json.JSONObject().apply {
            put("amount", (total * 100).toInt()) // Stripe maneja los valores en centavos
            put("currency", "eur")
        }

        connection.outputStream.use { it.write(body.toString().toByteArray()) }
        connection.outputStream.flush()

        val response = connection.inputStream.bufferedReader().use { it.readText() }
        return org.json.JSONObject(response).getString("clientSecret")
    }
}


