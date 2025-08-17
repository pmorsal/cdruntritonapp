package com.example.cdruntriton.models

data class Comentario(
    var id: String = "",
    var autorId: String = "",
    var autorNombre: String? = null,
    var mensaje: String = "",
    var timestamp: Long = System.currentTimeMillis()
)
