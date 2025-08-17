package com.example.cdruntriton.ui.runtrientreno

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cdruntriton.models.Entreno
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RuntrientrenoViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()

    // Lista de entrenos
    private val _entrenosList = MutableStateFlow<List<Entreno>>(emptyList())
    val entrenosList: StateFlow<List<Entreno>> = _entrenosList

    init {
        cargarEntrenosDesdeFirestore()
    }

    // Función para agregar un nuevo entreno a Firestore
    fun agregarEntreno(
        titulo: String,
        fecha: String,
        hora: String,
        lugar: String,
        descripcion: String,
        duracionAviso: Long
    ) {
        val nuevoEntreno = Entreno(
            titulo = titulo,
            fecha = fecha,
            hora = hora,
            lugar = lugar,
            descripcion = descripcion,
            duracionAviso = duracionAviso
        )

        viewModelScope.launch {
            try {
                val docRef = firestore.collection("entrenos").add(nuevoEntreno).await()
                nuevoEntreno.id = docRef.id
                firestore.collection("entrenos").document(docRef.id).update("id", docRef.id).await()
                cargarEntrenosDesdeFirestore() // Recargar la lista tras agregar un entreno
                println("Entrenamiento guardado con ID: ${docRef.id}")
            } catch (e: Exception) {
                println("Error al guardar el entrenamiento: ${e.message}")
            }
        }
    }

    // Función para cargar entrenos desde Firestore
    private fun cargarEntrenosDesdeFirestore() {
        viewModelScope.launch {
            try {
                val snapshot = firestore.collection("entrenos").get().await()
                val entrenos = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Entreno::class.java)?.copy(id = doc.id)
                }
                _entrenosList.value = entrenos
                println("Entrenamientos cargados: ${entrenos.size}")
            } catch (e: Exception) {
                println("Error al cargar entrenamientos: ${e.message}")
            }
        }
    }

    // Función para alternar la participación de un socio en un entreno
    fun toggleParticipation(entrenoId: String, socioId: String) {
        val entrenoRef = firestore.collection("entrenos").document(entrenoId)

        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(entrenoRef)
            val listaParticipantes = snapshot.get("listaParticipantes") as? List<String> ?: emptyList()

            if (listaParticipantes.contains(socioId)) {
                transaction.update(entrenoRef, "listaParticipantes", FieldValue.arrayRemove(socioId))
                transaction.update(entrenoRef, "participantes", FieldValue.increment(-1))
            } else {
                transaction.update(entrenoRef, "listaParticipantes", FieldValue.arrayUnion(socioId))
                transaction.update(entrenoRef, "participantes", FieldValue.increment(1))
            }
        }.addOnSuccessListener {
            actualizarEntrenoLocal(entrenoId, socioId)
            println("Participación actualizada correctamente para el entreno $entrenoId.")
        }.addOnFailureListener { e ->
            println("Error al actualizar la participación: ${e.message}")
        }
    }

    // Actualizar localmente la lista de participantes
    private fun actualizarEntrenoLocal(entrenoId: String, socioId: String) {
        _entrenosList.value = _entrenosList.value.map { entreno ->
            if (entreno.id == entrenoId) {
                val isParticipating = entreno.listaParticipantes.contains(socioId)
                entreno.copy(
                    listaParticipantes = if (isParticipating) {
                        entreno.listaParticipantes - socioId // Remover socio
                    } else {
                        entreno.listaParticipantes + socioId // Agregar socio
                    },
                    participantes = entreno.participantes + if (isParticipating) -1 else 1 // Actualizar contador
                )
            } else entreno
        }
    }
}





