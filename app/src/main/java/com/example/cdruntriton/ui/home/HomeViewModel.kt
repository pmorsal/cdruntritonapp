package com.example.cdruntriton.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.cdruntriton.models.Notification
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.cdruntriton.R
import android.Manifest



class HomeViewModel : ViewModel() {

    // LiveData para manejar la lista de federaciones
    private val _federationsList = MutableLiveData<List<String>>(emptyList())


    // LiveData para manejar el estado de carga
    private val _isLoading = MutableLiveData(true)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> get() = _notifications

    private val db = FirebaseFirestore.getInstance()


    init {
        // Cargar los datos cuando el ViewModel es creado
        viewModelScope.launch {
            loadFederations()
        }
    }

    // Llamar a esta función desde el Activity o Fragment que tenga acceso a `context`
    fun iniciarCargaNotificaciones(context: Context) {
        cargarNotificaciones(context)
    }


    private fun enviarNotificacionLocal(context: Context, title: String, message: String) {
        val channelId = "notificaciones_cdruntriton"

        // Verificar si el usuario ha otorgado permisos antes de enviar la notificación
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            println("🚫 Permiso de notificaciones denegado, no se enviará la notificación.")
            return
        }

        // Crear canal de notificación (Android 8+)
        val name = "Notificaciones del Club"
        val descriptionText = "Recibe actualizaciones y avisos importantes."
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(channelId, name, importance).apply {
            description = descriptionText
        }

        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)

        // Crear la notificación
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.baseline_notification_add_24)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            notify(System.currentTimeMillis().toInt(), builder.build()) // ID único basado en tiempo
        }
    }


    private fun cargarNotificaciones(context: Context) {
        db.collection("notificaciones")
            .orderBy("createdAt")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("❌ Error obteniendo notificaciones: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val listaNotificaciones = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Notification::class.java)
                    }

                    // Comparar si hay una nueva notificación
                    val nuevaNotificacion = listaNotificaciones.lastOrNull()
                    if (_notifications.value.isNotEmpty() && nuevaNotificacion?.id != _notifications.value.last().id) {
                        enviarNotificacionLocal(
                            context,
                            nuevaNotificacion?.title ?: "Nueva Notificación",
                            nuevaNotificacion?.message ?: ""
                        )
                    }

                    _notifications.value = listaNotificaciones.reversed()
                }
            }
    }

    // Función para simular la carga de datos de federaciones
    private suspend fun loadFederations() {
        // Simular tiempo de carga con delay
        delay(2000)  // Simula un tiempo de espera de 2 segundos
        _federationsList.value = listOf("RFAE", "FEDME", "FETRI")  // Asignar una lista de federaciones
        _isLoading.value = false  // Indicar que los datos han sido cargados
    }


}

