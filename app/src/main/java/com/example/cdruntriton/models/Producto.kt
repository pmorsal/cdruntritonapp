package com.example.cdruntriton.models

data class Producto(
    val id: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val imageUrl: String = "", // Aquí usamos el campo imageUrl
    val imagenRes: String = "", // Esto es para el nombre de la imagen en Firestore
    val stock: Int = 0,
    val tallas: List<String> = emptyList()
)

