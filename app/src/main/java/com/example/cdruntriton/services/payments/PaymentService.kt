package com.example.cdruntriton.services.payments


import com.example.cdruntriton.models.Transaction
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await


class PaymentService {

    private val firestore = FirebaseFirestore.getInstance()

    /**
     * Guarda una transacción en Firestore después de un pago exitoso.
     * Devuelve true si todo ok, false si algo falla.
     */
    suspend fun registrarTransaccion(transaccion: Transaction): Boolean {
        return try {
            // 1. Guarda la transacción
            val transaccionRef = firestore.collection("transacciones").document()
            val transaccionId = transaccionRef.id
            val transaccionConId = transaccion.copy(id = transaccionId)

            transaccionRef.set(transaccionConId).await()

            // 2. Agrega la referencia al socio
            firestore.collection("socios").document(transaccion.socioId)
                .update("transacciones", FieldValue.arrayUnion(transaccionId)).await()

            true
        } catch (e: Exception) {
            // Podrías loggear el error si te interesa:
            // Log.e("com.runtriton.cdruntriton.services.payments.PaymentService", "Error al registrar transacción", e)
            false
        }
    }
}
