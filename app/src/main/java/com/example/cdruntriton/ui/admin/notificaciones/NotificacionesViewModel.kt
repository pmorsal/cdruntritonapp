package com.example.cdruntriton.ui.admin.notificaciones

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.cdruntriton.models.Notification
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.util.*

class NotificacionesViewModel : ViewModel() {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()

    private val _notificaciones = MutableStateFlow<List<Notification>>(emptyList())
    val notificaciones: StateFlow<List<Notification>> = _notificaciones

    init {
        cargarNotificaciones()
    }

    /**
     * Cargar todas las notificaciones desde Firestore
     */
    private fun cargarNotificaciones() {
        db.collection("notificaciones")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("NotificacionesViewModel", "Error al obtener notificaciones: ${error.message}")
                    return@addSnapshotListener
                }

                val listaNotificaciones = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Notification::class.java)?.copy(id = doc.id)
                } ?: emptyList()

                _notificaciones.value = listaNotificaciones
            }
    }

    /**
     * Obtiene una notificación por su ID
     */
    fun obtenerNotificacionPorId(notificacionId: String, onResult: (Notification?) -> Unit) {
        db.collection("notificaciones").document(notificacionId)
            .get()
            .addOnSuccessListener { document ->
                val notificacion = if (document.exists()) {
                    document.toObject(Notification::class.java)?.copy(id = notificacionId)
                } else {
                    null
                }
                onResult(notificacion)
            }
            .addOnFailureListener {
                Log.e("NotificacionesViewModel", "Error al obtener la notificación: ${it.message}")
                onResult(null)
            }
    }



    /**
     * Envía una notificación.
     */
    fun enviarNotificacion(
        title: String,
        message: String,
        imageUrl: String?,
        attachmentUri: Uri?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val id = db.collection("notificaciones").document().id
        val createdAt = obtenerFechaActualISO()

        when {
            !imageUrl.isNullOrEmpty() -> {
                guardarNotificacion(
                    id,
                    title,
                    message,
                    createdAt,
                    imageUrl,
                    "image",
                    onSuccess,
                    onError
                )
            }

            attachmentUri != null -> {
                subirArchivoAStorage(
                    id,
                    title,
                    message,
                    createdAt,
                    attachmentUri,
                    onSuccess,
                    onError
                )
            }

            else -> {
                guardarNotificacion(id, title, message, createdAt, null, "none", onSuccess, onError)
            }
        }
    }

    /**
     * Editar una notificación existente
     */
    fun editarNotificacion(
        notificacionId: String,
        nuevaNotificacion: Notification,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("notificaciones").document(notificacionId)
            .set(nuevaNotificacion)
            .addOnSuccessListener {
                Log.d("NotificacionesViewModel", "✅ Notificación editada con éxito")
                onSuccess()
            }
            .addOnFailureListener {
                Log.e("NotificacionesViewModel", "❌ Error al editar notificación: ${it.message}")
                onError(it.message ?: "Error desconocido")
            }
    }

    /**
     * Eliminar una notificación
     */
    fun eliminarNotificacion(
        notificacionId: String,
        attachmentUrl: String?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("notificaciones").document(notificacionId)
            .delete()
            .addOnSuccessListener {
                Log.d("NotificacionesViewModel", "✅ Notificación eliminada con éxito")
                onSuccess()
            }
            .addOnFailureListener {
                Log.e("NotificacionesViewModel", "❌ Error al eliminar notificación: ${it.message}")
                onError(it.message ?: "Error desconocido")
            }
    }


    /**
     * Sube un archivo adjunto (imagen, PDF, Word, etc.) a Firebase Storage y luego guarda la notificación en Firestore.
     */
    private fun subirArchivoAStorage(
        notificationId: String,
        title: String,
        message: String,
        createdAt: String,
        attachmentUri: Uri,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val fileRef = storage.reference.child("notificaciones/$notificationId-${attachmentUri.lastPathSegment}")

        fileRef.putFile(attachmentUri)
            .addOnSuccessListener {
                fileRef.downloadUrl.addOnSuccessListener { uri ->
                    val attachmentType = obtenerTipoAdjunto(uri.toString())
                    guardarNotificacion(
                        notificationId = notificationId,
                        title = title,
                        message = message,
                        createdAt = createdAt,
                        attachmentUrl = uri.toString(),
                        attachmentType = attachmentType,
                        onSuccess = onSuccess,
                        onError = onError
                    )
                }
            }
            .addOnFailureListener {
                Log.e("NotificacionesViewModel", "❌ Error al subir archivo: ${it.message}")
                onError(it.message ?: "Error al subir archivo")
            }
    }

    /**
     * Guarda la notificación en Firestore.
     */
    private fun guardarNotificacion(
        notificationId: String,
        title: String,
        message: String,
        createdAt: String,
        attachmentUrl: String?,
        attachmentType: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val notificacion = Notification(
            id = notificationId,
            title = title,
            message = message,
            createdAt = createdAt,
            readBy = emptyList(),
            attachmentUrl = attachmentUrl,
            attachmentType = attachmentType
        )

        db.collection("notificaciones")
            .document(notificationId)
            .set(notificacion.toMap())
            .addOnSuccessListener {
                Log.d("NotificacionesViewModel", "✅ Notificación guardada en Firestore con ID: $notificationId")
                onSuccess()
            }
            .addOnFailureListener {
                Log.e("NotificacionesViewModel", "❌ Error al guardar notificación en Firestore: ${it.message}")
                onError(it.message ?: "Error al guardar notificación")
            }
    }

    /**
     * Obtiene la fecha actual en formato ISO.
     */
    private fun obtenerFechaActualISO(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    /**
     * Determina el tipo de archivo adjunto basado en su extensión.
     */
    private fun obtenerTipoAdjunto(fileName: String): String {
        return when {
            fileName.endsWith(".pdf", ignoreCase = true) -> "pdf"
            fileName.endsWith(".doc", ignoreCase = true) || fileName.endsWith(".docx", ignoreCase = true) -> "word"
            fileName.endsWith(".jpg", ignoreCase = true) ||
                    fileName.endsWith(".jpeg", ignoreCase = true) ||
                    fileName.endsWith(".png", ignoreCase = true) -> "image"
            else -> "other"
        }
    }
}
