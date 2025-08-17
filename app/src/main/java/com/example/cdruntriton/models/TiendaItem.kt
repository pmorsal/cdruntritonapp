package com.example.cdruntriton.models

data class TiendaItem(
    var id: String = "",
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val imagenUrl: String = "", // URL de Firebase Storage
    val stock: Int = 0,

    // Propiedades para el carrito
    var cantidad: Int = 0,
    var tallaSeleccionada: String = ""
)