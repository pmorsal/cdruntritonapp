package com.example.cdruntriton.models

data class Evento(
    var id: String = "",
    var nombre: String = "",
    var descripcion: String = "",
    var fecha: String = "",
    var ubicacion: String = "",
    var ubicacionUrl: String = "",
    var inscripcionUrl: String = "",
    var destacado: Boolean = false,
    var likesCount: Int = 0,
    var imageUrl: String = "",
    var fechaEliminacion: Long? = null,
    var fechaCreacion: Long = System.currentTimeMillis(),

    // Campos nuevos para el pago:
    var incluyePago: Boolean = false,
    var precio: Double = 0.0,
    var pagoUrl: String = ""
)


