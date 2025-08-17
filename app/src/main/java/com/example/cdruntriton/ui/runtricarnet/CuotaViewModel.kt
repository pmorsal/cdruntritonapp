package com.example.cdruntriton.ui.runtricarnet

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cdruntriton.services.payments.PayPalManager
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class CuotaViewModel(app: Application) : AndroidViewModel(app) {

    /* ───────────────────────────  UI EVENTS  ─────────────────────────── */
    sealed class UiEvent {
        data class OpenApproval(val url: String, val orderId: String) : UiEvent()
        data class Result(val orderId: String, val success: Boolean, val message: String? = null) : UiEvent()
    }
    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UiEvent> = _events

    /* ───────────────────────────  DEPS / STATE  ─────────────────────────── */
    private companion object Keys {
        const val PREFS_NAME          = "payments_prefs"
        const val K_ORDER_ID          = "cuota_order_id"
        const val K_SOCIO_ID          = "cuota_socio_id"
        const val K_CONCEPTO          = "cuota_concepto"
        const val K_IMPORTE           = "cuota_importe"
        const val K_SOCIO_NOMBRE      = "cuota_socio_nombre"
        const val K_SOCIO_NUMERO      = "cuota_socio_numero"

        const val CONCEPTO_CUOTA      = "Cuota anual"
        const val TAG                 = "CuotaVM"
    }

    private val prefs by lazy {
        getApplication<Application>().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val payPal by lazy { PayPalManager(getApplication()) }

    // evita reprocesar el mismo orderId en refreshStatus
    private val procesadas = mutableSetOf<String>()

    private var currentOrderId: String? = null

    /* ───────────────────────────  CONTEXTO SOCIO / CUOTA  ─────────────────────────── */
    // lo setea la pantalla (obligatorio)
    var socioId: String = ""

    // opcionales (para PDF/email y para almacenar en pagos_cuota)
    private var socioEmail: String = ""
    var socioNumero: String? = null
        private set
    var socioNombre: String? = null
        private set

    var ultimoImporte: Double = 0.0
        private set

    fun setSocioEmail(email: String?) { socioEmail = email.orEmpty() }
    fun setSocioDatos(nombre: String?, numero: String?) {
        socioNombre = nombre?.trim().takeUnless { it.isNullOrBlank() }
        socioNumero = numero?.trim().takeUnless { it.isNullOrBlank() }
    }

    /* ───────────────────────────  1) CREAR ORDEN (abre Custom Tab)  ─────────────────────────── */
    fun startCheckoutCuota(importe: Double, nombre: String, numero: String? = null) = viewModelScope.launch {
        if (socioId.isBlank()) {
            _events.tryEmit(UiEvent.Result("", false, "Falta socioId"))
            return@launch
        }
        if (importe <= 0.0) {
            _events.tryEmit(UiEvent.Result("", false, "Importe inválido"))
            return@launch
        }

        ultimoImporte = importe
        setSocioDatos(nombre, numero)

        try {
            val (approvalUrl, orderId) = payPal.crearOrdenSolo(importe)
            currentOrderId = orderId
            savePendingCuota(orderId, importe)
            _events.tryEmit(UiEvent.OpenApproval(approvalUrl, orderId))
        } catch (e: Exception) {
            Log.e(TAG, "Error creando orden", e)
            _events.tryEmit(UiEvent.Result("", false, e.localizedMessage))
        }
    }

    /* ───────────────────────────  2) PERSISTIR / REANUDAR PAGO  ─────────────────────────── */
    private fun savePendingCuota(orderId: String, importe: Double) {
        prefs.edit()
            .putString(K_ORDER_ID, orderId)
            .putString(K_SOCIO_ID, socioId)
            .putString(K_CONCEPTO, CONCEPTO_CUOTA)
            .putFloat(K_IMPORTE, importe.toFloat())
            .putString(K_SOCIO_NOMBRE, socioNombre)
            .putString(K_SOCIO_NUMERO, socioNumero)
            .apply()
    }

    private fun clearPendingCuota() {
        prefs.edit()
            .remove(K_ORDER_ID)
            .remove(K_SOCIO_ID)
            .remove(K_CONCEPTO)
            .remove(K_IMPORTE)
            .remove(K_SOCIO_NOMBRE)
            .remove(K_SOCIO_NUMERO)
            .apply()
    }

    /** Devuelve el orderId pendiente, si lo hay (útil como red de seguridad en la UI). */
    fun getPendingOrderId(): String? = prefs.getString(K_ORDER_ID, null)

    /** Llamar al entrar en la pantalla (por si el proceso murió y volvemos “en frío”). */
    fun tryResumePendingCuota(): Boolean {
        val pending = prefs.getString(K_ORDER_ID, null) ?: return false
        currentOrderId = pending
        socioId        = prefs.getString(K_SOCIO_ID, null) ?: socioId
        val concepto   = prefs.getString(K_CONCEPTO, null) ?: CONCEPTO_CUOTA
        val importe    = prefs.getFloat(K_IMPORTE, 0f).toDouble()
        ultimoImporte  = importe
        socioNombre    = prefs.getString(K_SOCIO_NOMBRE, socioNombre)
        socioNumero    = prefs.getString(K_SOCIO_NUMERO, socioNumero)
        refreshStatus(importe, concepto)
        return true
    }

    fun cancelPendingCuota() = clearPendingCuota()

    /* ───────────────────────────  3) CAPTURAR / REGISTRAR (llamar en ON_RESUME)  ─────────────────────────── */
    fun refreshStatus(importe: Double, concepto: String) = viewModelScope.launch {
        val id = currentOrderId ?: return@launch
        if (!procesadas.add(id)) return@launch
        if (socioId.isBlank()) {
            Log.w(TAG, "refreshStatus sin socioId; abortando")
            procesadas.remove(id) // permitir reintento cuando tengamos socioId
            return@launch
        }

        payPal.validarPago(
            orderId = id,
            socioId = socioId,
            productos = listOf(concepto),
            total = importe
        ) { res ->
            when (res) {
                is PayPalManager.Resultado.Exito -> {
                    currentOrderId = null
                    clearPendingCuota()

                    // Post-captura: marca estado y registra documentos
                    try {
                        // 1) marcar socio como pagado (merge)
                        db.collection("socios").document(socioId).set(
                            mapOf(
                                "estadoCuota"   to "Pagada",
                                "cuotaPagadaEn" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        )

                        // 2) registro de pago (idempotente)
                        db.collection("pagos_cuota").document(id).set(
                            mapOf(
                                "orderId"     to id,
                                "socioId"     to socioId,
                                "socioEmail"  to socioEmail,
                                "socioNombre" to (socioNombre ?: ""),
                                "socioNumero" to (socioNumero ?: ""),
                                "total"       to importe,
                                "concepto"    to concepto,
                                "fecha"       to Timestamp.now()
                            ),
                            SetOptions.merge()
                        )

                        // 3) aviso para correo de tesorería (Cloud Function lo procesa)
                        db.collection("avisos_cuota").document(id).set(
                            mapOf(
                                "refId"      to id,
                                "socioId"    to socioId,
                                "socioEmail" to socioEmail,
                                "total"      to importe,
                                "productos"  to listOf(concepto),
                                "fecha"      to Timestamp.now(),
                                "estado"     to "pendiente"
                            ),
                            SetOptions.merge()
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error escribiendo Firestore post-captura", e)
                    }

                    _events.tryEmit(UiEvent.Result(id, true, null))
                }

                is PayPalManager.Resultado.Error -> {
                    // liberar candado para reintentar en el próximo ON_RESUME
                    procesadas.remove(id)
                    _events.tryEmit(UiEvent.Result(id, false, res.e.message))
                }

                is PayPalManager.Resultado.OrdenCreada -> Unit
            }
        }
    }
}
