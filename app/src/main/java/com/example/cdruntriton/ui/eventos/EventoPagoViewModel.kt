package com.example.cdruntriton.ui.eventos

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cdruntriton.services.payments.PayPalManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class EventoPagoViewModel(app: Application) : AndroidViewModel(app) {

    sealed class UiEvent {
        data class OpenApproval(val url: String, val orderId: String) : UiEvent()
        data class Result(val orderId: String, val success: Boolean, val message: String? = null) : UiEvent()
    }

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UiEvent> = _events

    private val db = FirebaseFirestore.getInstance()
    private val payPal = PayPalManager(getApplication())
    private val procesadas = mutableSetOf<String>()

    // Datos del socio (setear desde la pantalla)
    var socioId: String = ""
    var socioEmail: String = ""
    var socioNombre: String? = null
    var socioNumero: String? = null

    // Datos del evento (setear desde la pantalla)
    var eventoId: String = ""
    var eventoNombre: String = ""

    var ultimoImporte = 0.0
    private var currentOrderId: String? = null

    // Persistencia por si el proceso muere en la Custom Tab
    private val prefs by lazy {
        getApplication<Application>().getSharedPreferences("payments_prefs", Context.MODE_PRIVATE)
    }

    fun setSocioData(id: String, email: String, nombre: String?, numero: String?) {
        socioId = id
        socioEmail = email
        socioNombre = nombre
        socioNumero = numero
    }

    fun setEventoData(id: String, nombre: String) {
        eventoId = id
        eventoNombre = nombre
    }

    fun startCheckoutEvento(precio: Double, eNombre: String) = viewModelScope.launch {
        if (precio <= 0.0) {
            _events.tryEmit(UiEvent.Result("", false, "Importe inválido"))
            return@launch
        }
        ultimoImporte = precio
        if (eNombre.isNotBlank()) eventoNombre = eNombre

        try {
            val (url, orderId) = payPal.crearOrdenSolo(precio)
            currentOrderId = orderId
            savePendingEvent(orderId, precio)
            _events.tryEmit(UiEvent.OpenApproval(url, orderId))
        } catch (e: Exception) {
            _events.tryEmit(UiEvent.Result("", false, e.localizedMessage))
        }
    }

    /** Llamar en ON_RESUME tras volver de PayPal */
    fun refreshStatus() = viewModelScope.launch {
        val id = currentOrderId ?: return@launch
        if (!procesadas.add(id)) return@launch
        if (socioId.isBlank()) {
            procesadas.remove(id)
            _events.tryEmit(UiEvent.Result(id, false, "Falta socioId"))
            return@launch
        }

        payPal.validarPago(
            orderId = id,
            socioId = socioId,
            productos = listOf("Inscripción: $eventoNombre"),
            total = ultimoImporte
        ) { res ->
            when (res) {
                is PayPalManager.Resultado.Exito -> viewModelScope.launch {
                    currentOrderId = null
                    try {
                        // 1) Registro del pago (idempotente con docId = orderId)
                        db.collection("pagos_evento").document(id)
                            .set(
                                mapOf(
                                    "orderId"       to id,
                                    "eventoId"      to eventoId,
                                    "eventoNombre"  to eventoNombre,
                                    "socioId"       to socioId,
                                    "socioEmail"    to socioEmail,
                                    "socioNombre"   to (socioNombre ?: ""),
                                    "socioNumero"   to (socioNumero ?: ""),
                                    "total"         to ultimoImporte,
                                    "fecha"         to Timestamp.now()
                                ),
                                SetOptions.merge()
                            ).await()

                        // 2) Aviso (la CF onAvisoEventoCreate mandará el correo)
                        db.collection("avisos_evento").document(id)
                            .set(
                                mapOf(
                                    "refId"        to id,
                                    "eventoId"     to eventoId,
                                    "eventoNombre" to eventoNombre,
                                    "socioId"      to socioId,
                                    "socioEmail"   to socioEmail,
                                    "total"        to ultimoImporte,
                                    "productos"    to listOf("Inscripción: $eventoNombre"),
                                    "fecha"        to Timestamp.now(),
                                    "estado"       to "pendiente"
                                ),
                                SetOptions.merge()
                            ).await()

                        clearPendingEvent()
                        _events.tryEmit(UiEvent.Result(id, true, null))
                    } catch (e: Exception) {
                        // Pago OK; si falla registro/aviso, dejamos reintentar
                        procesadas.remove(id)
                        _events.tryEmit(
                            UiEvent.Result(
                                id,
                                true,
                                "Pago confirmado. Registro/aviso pendiente: ${e.localizedMessage}"
                            )
                        )
                    }
                }

                is PayPalManager.Resultado.Error -> {
                    procesadas.remove(id)
                    _events.tryEmit(UiEvent.Result(id, false, res.e.message))
                }

                is PayPalManager.Resultado.OrdenCreada -> Unit
            }
        }
    }

    /* ====== Persistencia del orderId de evento ====== */
    private fun savePendingEvent(orderId: String, importe: Double) {
        prefs.edit()
            .putString("evento_order_id", orderId)
            .putString("evento_id", eventoId)
            .putString("evento_nombre", eventoNombre)
            .putString("evento_socio_id", socioId)
            .putFloat("evento_importe", importe.toFloat())
            .apply()
    }

    private fun clearPendingEvent() {
        prefs.edit()
            .remove("evento_order_id")
            .remove("evento_id")
            .remove("evento_nombre")
            .remove("evento_socio_id")
            .remove("evento_importe")
            .apply()
    }

    /** Llamar al abrir/volver a la pantalla para reanudar si el proceso murió */
    fun tryResumePendingEvent(): Boolean {
        val ord = prefs.getString("evento_order_id", null) ?: return false
        currentOrderId = ord
        eventoId      = prefs.getString("evento_id", eventoId) ?: eventoId
        eventoNombre  = prefs.getString("evento_nombre", eventoNombre) ?: eventoNombre
        socioId       = prefs.getString("evento_socio_id", socioId) ?: socioId
        ultimoImporte = prefs.getFloat("evento_importe", 0f).toDouble()
        refreshStatus()
        return true
    }
}