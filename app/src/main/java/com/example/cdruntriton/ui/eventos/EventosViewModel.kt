package com.example.cdruntriton.ui.eventos

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cdruntriton.data.EventosRepository
import com.example.cdruntriton.models.Comentario
import com.example.cdruntriton.models.Evento
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import com.google.firebase.firestore.Query

class EventosViewModel(
    private val repository: EventosRepository = EventosRepository()
) : ViewModel() {

    // Exponemos la lista de eventos como StateFlow
    val eventos: StateFlow<List<Evento>> = repository.eventosFlow

    fun getEventoById(eventoId: String, onSuccess: (Evento) -> Unit) {
        viewModelScope.launch {
            val evento = repository.getEventoById(eventoId)
            if (evento != null) {
                onSuccess(evento)
            } else {
                println("No se encontró evento con ID: $eventoId")
            }
        }
    }


    // Crear un nuevo evento
    fun agregarEvento(evento: Evento, imageUri: Uri?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.agregarEvento(evento, imageUri)
            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Error desconocido al crear evento")
            }
        }
    }

    // Editar un evento existente
    fun editarEvento(eventoId: String, nuevosDatos: Evento, imageUri: Uri?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.editarEvento(eventoId, nuevosDatos, imageUri)
            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Error desconocido al editar evento")
            }
        }
    }

    // Eliminar un evento
    fun eliminarEvento(eventoId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.eliminarEvento(eventoId)
            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Error desconocido al eliminar evento")
            }
        }
    }

    // Actualizar los "Me gusta" (ejemplo)
    fun updateLikesCount(eventId: String, newLikesCount: Int) {
        viewModelScope.launch {
            try {
                repository.firestore.collection("eventos")
                    .document(eventId)
                    .update("likesCount", newLikesCount)
                    .await()
                println("Me gusta actualizados correctamente")
            } catch (e: Exception) {
                println("Error al actualizar los 'Me gusta': $e")
            }
        }
    }
    fun recargarEventos() {
        viewModelScope.launch {
            repository.cargarEventosManual()
        }
    }

    // ----------------------------------------------------------------------------------------
    // Funciones para comentarios
    // ----------------------------------------------------------------------------------------

    // 1. Obtener comentarios en tiempo real para un evento
    fun getComentariosDelEvento(eventoId: String): Flow<List<Comentario>> = callbackFlow {
        val ref = repository.firestore.collection("eventos")
            .document(eventoId)
            .collection("comentarios")
            .orderBy("timestamp", Query.Direction.ASCENDING)

        val listener = ref.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val lista = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Comentario::class.java)?.apply { id = doc.id }
                }
                trySend(lista).isSuccess
            }
        }
        awaitClose { listener.remove() }
    }

    // 2. Agregar un comentario
    fun agregarComentario(eventoId: String, mensaje: String, autorId: String, autorNombre: String?) {
        viewModelScope.launch {
            val data = mapOf(
                "autorId" to autorId,
                "autorNombre" to autorNombre,
                "mensaje" to mensaje,
                "timestamp" to System.currentTimeMillis()
            )
            try {
                repository.firestore.collection("eventos")
                    .document(eventoId)
                    .collection("comentarios")
                    .add(data)
                    .await()
            } catch (e: Exception) {
                println("Error al agregar comentario: ${e.message}")
            }
        }
    }

    // 3. Borrar un comentario (solo admin o autor)
    fun borrarComentario(eventoId: String, comentarioId: String) {
        viewModelScope.launch {
            try {
                repository.firestore.collection("eventos")
                    .document(eventoId)
                    .collection("comentarios")
                    .document(comentarioId)
                    .delete()
                    .await()
            } catch (e: Exception) {
                println("Error al borrar comentario: ${e.message}")
            }
        }
    }
}






