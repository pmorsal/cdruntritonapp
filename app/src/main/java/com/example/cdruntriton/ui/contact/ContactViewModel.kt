package com.example.cdruntriton.ui.contact

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel

class ContactViewModel : ViewModel() {

    /**
     * Envía un correo electrónico usando un Intent nativo (ACTION_SENDTO).
     * Si prefieres guardar la información en Firestore, aquí podrías
     * implementar esa lógica en lugar (o además) del envío de email.
     */
    fun sendContactEmail(
        context: Context,
        name: String,
        email: String,
        departmentEmail: String,
        subject: String,
        message: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:") // Sólo apps de correo
            putExtra(Intent.EXTRA_EMAIL, arrayOf(departmentEmail))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(
                Intent.EXTRA_TEXT,
                """
                    Nombre: $name
                    Correo: $email
                    
                    Mensaje:
                    $message
                """.trimIndent()
            )
        }

        try {
            context.startActivity(mailIntent)
            onSuccess()
        } catch (e: ActivityNotFoundException) {
            onError("No se encontró una aplicación de correo.")
        } catch (ex: Exception) {
            onError("Error desconocido: ${ex.message}")
        }
    }
}