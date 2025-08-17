package com.example.cdruntriton.data

import android.net.Uri
import com.example.cdruntriton.models.Evento
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

class EventosRepository {

    val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Flujo en tiempo real de eventos
    private val _eventosFlow = MutableStateFlow<List<Evento>>(emptyList())
    val eventosFlow: StateFlow<List<Evento>> = _eventosFlow

    init {
        // Iniciamos un snapshot listener para la colección "eventos"
        // Se ordena primero por "destacado" y luego por "fechaCreacion" (desc)
        firestore.collection("eventos")
            .orderBy("destacado", Query.Direction.DESCENDING)
            .orderBy("fechaCreacion", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("Error al escuchar eventos: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    val lista = snapshot.documents.mapNotNull { doc ->
                        val evento = doc.toObject(Evento::class.java)
                        evento?.apply { id = doc.id }
                    }
                    println("Snapshot actualizada: ${lista.size} eventos")
                    _eventosFlow.value = lista
                } else {
                    println("Snapshot vacía")
                    _eventosFlow.value = emptyList()
                }
            }

    }

    // Crear un nuevo evento (con imagen opcional)
    suspend fun agregarEvento(evento: Evento, imageUri: Uri?): Result<Unit> {
        return try {
            val finalImageUrl = imageUri?.let { subirImagen(it) } ?: evento.imageUrl
            val nuevoEvento = evento.copy(imageUrl = finalImageUrl)

            firestore.collection("eventos")
                .add(nuevoEvento.toMap())
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getEventoById(eventoId: String): Evento? {
        return try {
            val doc = firestore.collection("eventos").document(eventoId).get().await()
            doc.toObject(Evento::class.java)?.apply { id = doc.id }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Editar un evento existente
    suspend fun editarEvento(eventoId: String, nuevosDatos: Evento, imageUri: Uri?): Result<Unit> {
        return try {
            val finalImageUrl = imageUri?.let { subirImagen(it) } ?: nuevosDatos.imageUrl
            val eventoConImagen = nuevosDatos.copy(imageUrl = finalImageUrl)

            // No modificamos fechaCreacion en edición para conservar el valor original
            val updateMap = eventoConImagen.toMap(excludeFechaCreacion = true)

            firestore.collection("eventos")
                .document(eventoId)
                .update(updateMap)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Eliminar un evento
    suspend fun eliminarEvento(eventoId: String): Result<Unit> {
        return try {
            firestore.collection("eventos")
                .document(eventoId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Subir una imagen al Storage y devolver la URL
    private suspend fun subirImagen(imageUri: Uri): String {
        val storageRef = storage.reference.child("eventos/${imageUri.lastPathSegment}")
        storageRef.putFile(imageUri).await()
        return storageRef.downloadUrl.await().toString()
    }

    // Función para forzar la recarga manual de eventos desde Firestore
    suspend fun cargarEventosManual() {
        try {
            val snapshot = firestore.collection("eventos")
                .orderBy("destacado", Query.Direction.DESCENDING)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get()
                .await()
            val lista = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Evento::class.java)?.apply { id = doc.id }
            }
            _eventosFlow.value = lista
        } catch (e: Exception) {
            println("Error al cargar eventos manualmente: ${e.message}")
        }
    }
}

// Función de extensión para convertir un Evento a Map
fun Evento.toMap(excludeFechaCreacion: Boolean = false): Map<String, Any?> {
    val data = mutableMapOf<String, Any?>(
        "nombre" to nombre,
        "descripcion" to descripcion,
        "fecha" to fecha,
        "imageUrl" to imageUrl,
        "likesCount" to likesCount,
        "ubicacion" to ubicacion,
        "ubicacionUrl" to ubicacionUrl,  // <-- AÑADIR ESTO
        "inscripcionUrl" to inscripcionUrl,
        "destacado" to destacado,
        "fechaEliminacion" to fechaEliminacion,
        "incluyePago" to incluyePago,
        "precio" to precio,
        "pagoUrl" to pagoUrl
    )
    if (!excludeFechaCreacion) {
        data["fechaCreacion"] = fechaCreacion
    }
    return data
}




