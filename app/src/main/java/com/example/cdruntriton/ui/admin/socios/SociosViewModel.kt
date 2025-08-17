package com.example.cdruntriton.ui.admin.socios

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.cdruntriton.models.Socio
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


class SociosViewModel : ViewModel() {

    // Referencia a la base de datos
    private val db = FirebaseFirestore.getInstance()

    // States con Flow
    private val _socios = MutableStateFlow<List<Socio>>(emptyList())
    val socios: StateFlow<List<Socio>> get() = _socios

    private val _socioActual = MutableStateFlow<Socio?>(null)
    val socioActual: StateFlow<Socio?> get() = _socioActual

    private val _errorMessage = MutableStateFlow<String?>(null)

    /**
     * Cargar todos los socios
     */
    fun cargarSocios() {
        db.collection("socios")
            .get()
            .addOnSuccessListener { documents ->
                val listaSocios = documents.map { document ->
                    // Ojo: convertimos a Socio y luego le asignamos "id = doc.id"
                    document.toObject(Socio::class.java).copy(id = document.id)
                }
                _socios.value = listaSocios
            }
            .addOnFailureListener { exception ->
                Log.e("SociosViewModel", "Error al cargar socios: ${exception.message}")
                _errorMessage.value = "Error al cargar socios: ${exception.message}"
            }
    }
    /**
     * Obtener un socio por ID
     */
    fun getSocioById(socioId: String) {
        if (socioId.isBlank()) {
            _errorMessage.value = "ID de socio inválido"
            return
        }
        db.collection("socios").document(socioId)
            .get()
            .addOnSuccessListener { document ->
                val socio = document.toObject(Socio::class.java)?.copy(id = document.id)
                _socioActual.value = socio
            }
            .addOnFailureListener { exception ->
                Log.e("SociosViewModel", "Error al cargar socio: ${exception.message}")
                _errorMessage.value = "Error al cargar socio: ${exception.message}"
            }
    }

    /**
     * Editar (actualizar) campos de un socio
     */
    fun editarSocio(socioId: String, nuevosDatos: Map<String, Any>, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (socioId.isBlank()) {
            onError("El ID del socio es inválido")
            return
        }
        db.collection("socios").document(socioId)
            .update(nuevosDatos)
            .addOnSuccessListener {
                cargarSocios()
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("SociosViewModel", "Error al editar socio: ${exception.message}")
                onError("Error al editar socio: ${exception.message}")
            }
    }

    /**
     * Eliminar socio
     */
    fun eliminarSocio(socioId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (socioId.isBlank()) {
            onError("El ID del socio es inválido")
            return
        }
        db.collection("socios").document(socioId)
            .delete()
            .addOnSuccessListener {
                cargarSocios()
                onSuccess()
            }
            .addOnFailureListener { exception ->
                Log.e("SociosViewModel", "Error al eliminar socio: ${exception.message}")
                onError("Error al eliminar socio: ${exception.message}")
            }
    }

    /**
     * Agregar un nuevo socio
     */
    fun agregarSocio(
        socio: Socio,
        imageUri: Uri?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // 1) Obtener el último número de socio
        db.collection("socios")
            .orderBy("numeroSocio", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                val ultimoNumeroSocio = if (documents.isEmpty) 1000
                else {
                    documents.documents[0].getLong("numeroSocio")?.toInt() ?: 1000
                }
                val nuevoNumeroSocio = ultimoNumeroSocio + 1

                // socioConNumero con la info final
                val socioConNumero = socio.copy(
                    numeroSocio = nuevoNumeroSocio,
                    timestamp = System.currentTimeMillis(),
                    claveUnica = "" // Se genera según tu lógica
                )

                // 2) Subir foto (si la hay)
                if (imageUri != null) {
                    val storageRef = FirebaseStorage.getInstance()
                        .reference.child("socios/${socio.dni}.jpg")

                    storageRef.putFile(imageUri)
                        .addOnSuccessListener {
                            storageRef.downloadUrl.addOnSuccessListener { uri ->
                                val socioConFoto = socioConNumero.copy(photoUrl = uri.toString())
                                agregarSocioEnFirestore(socioConFoto, onSuccess, onError)
                            }.addOnFailureListener { e2 ->
                                onError("Error al obtener la URL de la foto: ${e2.message}")
                            }
                        }
                        .addOnFailureListener { e ->
                            onError("Error al subir la foto: ${e.message}")
                        }
                } else {
                    agregarSocioEnFirestore(socioConNumero, onSuccess, onError)
                }
            }
            .addOnFailureListener { e ->
                onError("Error al obtener último número de socio: ${e.message}")
            }
    }

    /**
     * Agregar socio a Firestore
     */
    private fun agregarSocioEnFirestore(
        socio: Socio,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("socios").add(socio)
            .addOnSuccessListener {
                // Recargar lista (opcional, si deseas ver reflejado el nuevo socio)
                cargarSocios()
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError("Error al agregar socio: ${e.message}")
            }
    }

    /**
     *  Actualizar el estado de la cuota
     */
    fun actualizarEstadoCuota(socioId: String, estado: String = "Pagada", fechaPago: Long = System.currentTimeMillis(), onSuccess: () -> Unit, onError: (String) -> Unit) {
        val nuevosDatos = mapOf(
            "estadoCuota" to estado,
            "fechaPagoCuota" to fechaPago
        )
        db.collection("socios").document(socioId)
            .update(nuevosDatos)
            .addOnSuccessListener {
                cargarSocios()
                onSuccess()
            }
            .addOnFailureListener { e -> onError("Error al actualizar cuota: ${e.message}") }
    }

    /**
     * Filtrar socios según el estado de la cuota
     */
    fun filtrarSociosPorEstadoCuota(estado: String): List<Socio> {
        return socios.value.filter { it.estadoCuota == estado }
    }
}

