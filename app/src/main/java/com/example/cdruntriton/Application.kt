package com.example.cdruntriton

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import dagger.hilt.android.HiltAndroidApp

// La anotación @HiltAndroidApp habilita Dagger Hilt para inyección de dependencias en la app.
// Esto permite que Hilt inyecte dependencias donde se requiera, como en los ViewModels.

@HiltAndroidApp
class MyApplication : Application() {
    // Esta clase extiende Application y actúa como el punto de inicialización global de la app.
    // Se utiliza para configurar dependencias y servicios que deben inicializarse al iniciar la app.

    override fun onCreate() {
        super.onCreate()

        // Inicializa Firebase en toda la aplicación.

        FirebaseApp.initializeApp(this)

        // Habilita el registro de depuración para Firestore
        // Útil para ver las operaciones en la consola durante el desarrollo.
        FirebaseFirestore.setLoggingEnabled(true)

        // Configura Firestore. Aquí puedes ajustar la persistencia offline.
        // Por defecto, la persistencia está activada y Firestore maneja el tamaño máximo internamente.
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)  // Cambia a false si deseas desactivar el caching offline
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings
    }
}
