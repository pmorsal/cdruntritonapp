package com.example.cdruntriton.models


data class Entreno(
    var id: String = "", // Permite actualizaciones
    val titulo: String = "",
    val fecha: String = "",
    val hora: String = "",
    val lugar: String = "",
    val descripcion: String = "",
    val duracionAviso: Long = 0L, // Duración del aviso en milisegundos
    val participantes: Int = 0,
    val listaParticipantes: List<String> = emptyList() // IDs de socios
)
