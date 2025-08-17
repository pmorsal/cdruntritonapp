package com.example.cdruntriton.models

import com.google.firebase.Timestamp

/**
 * Modelo de datos para representar una transacción en Firestore.
 */
data class Transaction(
    val id: String = "",
    val socioId: String = "",
    val productos: List<String> = listOf(), // <-- LISTA DE STRINGS
    val total: Double = 0.0,                // <-- MEJOR EN DOUBLE
    val metodoPago: String = "",
    val estado: String = "pendiente",
    val fecha: Timestamp = Timestamp.now()
)

