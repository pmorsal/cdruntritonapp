package com.example.cdruntriton.ui.tienda


import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import com.example.cdruntriton.models.TiendaItem
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch


class TiendaViewModel(app: Application) : AndroidViewModel(app) {

    /* ───────────── Firestore ───────────── */
    private val db = FirebaseFirestore.getInstance()

    private val _loading  = MutableStateFlow(false)
    val    loading: StateFlow<Boolean>  get() = _loading

    private val _error    = MutableStateFlow<String?>(null)
    val    error:  StateFlow<String?> get() = _error

    private val _items    = MutableStateFlow<List<TiendaItem>>(emptyList())
    val    items:  StateFlow<List<TiendaItem>> get() = _items

    /* ───────────── Carrito ───────────── */
    val carrito = mutableStateListOf<TiendaItem>()
    val cantidadEnCarrito: Int
        get() = carrito.sumOf { it.cantidad }

    /* Datos del socio (rellénalos tras login) */
    var socioId:   String = ""
    var socioEmail: String = ""

    /* refId de PayPal que MainActivity usará cuando Nav aún no exista */
    var refIdPendiente: String? = null
    fun guardarRefIdPendiente(ref: String) { refIdPendiente = ref }

    init { cargarProductos() }

    /* ------------------------------------ */
    /*           Catálogo (Firestore)       */
    /* ------------------------------------ */
    private fun cargarProductos() {
        _loading.value = true
        db.collection("productos")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    _error.value = e.message
                    _loading.value = false
                    return@addSnapshotListener
                }
                _items.value = snap?.documents?.mapNotNull { d ->
                    try {
                        TiendaItem(
                            id          = d.id,
                            nombre      = d.getString("nombre") ?: "",
                            descripcion = d.getString("descripcion") ?: "",
                            precio      = d.getDouble("precio") ?: 0.0,
                            imagenUrl   = d.getString("imageUrl") ?: "",
                            cantidad    = 0,
                            tallaSeleccionada = ""
                        )
                    } catch (_: Exception) { null }
                } ?: emptyList()
                _loading.value = false
            }
    }

    fun getItemById(id: String): TiendaItem? =
        _items.value.find { it.id == id }.also {
            if (it == null) Log.e("TiendaViewModel", "Producto $id no encontrado")
        }

    /* ------------------------------------ */
    /*              Carrito                 */
    /* ------------------------------------ */
    /* ───────── subtotal reactivo ───────── */
    private val _subtotal = MutableStateFlow(0.0)
    val     subtotal : StateFlow<Double> get() = _subtotal

    /* cada vez que toques el carrito recalcula */
    private fun recalcSubtotal() {
        _subtotal.value = carrito.sumOf { it.precio * it.cantidad }
    }

    /* ------ donde se modifica el carrito ------ */
    fun agregarAlCarrito(item: TiendaItem, cant: Int, talla: String) {
        if (talla.isBlank()) { _error.value = "Selecciona una talla"; return }
        val index = carrito.indexOfFirst { it.id == item.id && it.tallaSeleccionada == talla }
        if (index != -1) {
            val actualizado = carrito[index].copy(cantidad = carrito[index].cantidad + cant)
            carrito[index] = actualizado
        } else {
            carrito += item.copy(cantidad = cant, tallaSeleccionada = talla)
        }
        recalcSubtotal()
    }
    fun eliminarProductoDelCarrito(item: TiendaItem) {
        carrito.removeIf { it.id == item.id && it.tallaSeleccionada == item.tallaSeleccionada }
        recalcSubtotal()
    }
    fun modificarCantidad(item: TiendaItem, nueva: Int) {
        if (nueva <= 0) return eliminarProductoDelCarrito(item)
        val i = carrito.indexOfFirst { it.id == item.id && it.tallaSeleccionada == item.tallaSeleccionada }
        if (i != -1) carrito[i] = carrito[i].copy(cantidad = nueva)
        recalcSubtotal()
    }

    /** 👉 RESTO AÑADIDO **/
    fun vaciarCarrito() {          // ← restaurado
        carrito.clear()
        recalcSubtotal()
    }

    // ───── Eventos de UI (Ruta A) ─────
    sealed class UiEvent {
        data class OpenApproval(val url: String, val orderId: String): UiEvent()
        data class CheckoutResult(val orderId: String, val success: Boolean, val message: String? = null): UiEvent()
    }
    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UiEvent> = _events

    private var currentOrderId: String? = null
    private var capturing = false                       // 👈 evita dobles capturas
    private val payPal = com.example.cdruntriton.services.payments.PayPalManager(getApplication())

    fun startCheckout() = viewModelScope.launch {
        try {
            // 👇 Guardas: no iniciar si no hay nada que pagar
            if (carrito.isEmpty()) {
                _error.value = "Tu carrito está vacío."
                return@launch
            }
            val total = subtotal.value
            if (total <= 0.0) {
                _error.value = "El subtotal debe ser mayor que 0."
                return@launch
            }

            // crear orden sin abrir navegador (Custom Tabs la abre la UI)
            val (approvalUrl, orderId) = payPal.crearOrdenSolo(total)
            currentOrderId = orderId
            _events.tryEmit(UiEvent.OpenApproval(approvalUrl, orderId))
        } catch (e: Exception) {
            _error.value = e.localizedMessage ?: "Error iniciando el pago."
        }
    }

    /** Llamar al volver a la app (ON_RESUME) */
    fun refreshOrderStatus() = viewModelScope.launch {
        val id = currentOrderId ?: return@launch
        if (capturing) return@launch                 // 👈 ya estamos intentando capturar
        capturing = true
        try {
            payPal.validarPago(
                orderId = id,
                socioId = socioId,
                productos = nombresProductos(),   // 👈 ver función abajo
                total = subtotal.value
            ) { res ->
                when (res) {
                    is com.example.cdruntriton.services.payments.PayPalManager.Resultado.Exito -> {
                        vaciarCarrito()
                        _events.tryEmit(UiEvent.CheckoutResult(id, true, null))
                    }
                    is com.example.cdruntriton.services.payments.PayPalManager.Resultado.Error -> {
                        _events.tryEmit(UiEvent.CheckoutResult(id, false, res.e.localizedMessage))
                    }
                    is com.example.cdruntriton.services.payments.PayPalManager.Resultado.OrdenCreada -> {
                        // no aplica en refresh (ignoramos)
                    }
                }
            }
        } catch (e: Exception) {
            _events.tryEmit(UiEvent.CheckoutResult(id, false, e.localizedMessage))
        } finally {
            capturing = false
            currentOrderId = null                    // 👈 limpiamos para no reintentar en futuros resumes
        }
    }

    // ---- Helpers ----


    /** Antes: solo nombres; mejor registrar nombre + talla + cantidad. */
    fun nombresProductos(): List<String> =
        carrito.map { "${it.nombre} (Talla: ${it.tallaSeleccionada}) x${it.cantidad}" }


}




