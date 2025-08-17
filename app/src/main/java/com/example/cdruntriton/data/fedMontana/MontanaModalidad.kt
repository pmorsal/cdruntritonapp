package com.example.cdruntriton.data.fedMontana

enum class MontanaModalidad(val displayName: String) {
    TARJETA_FMRM("Tarjeta FMRM"),
    TARJETA_FEDME("Tarjeta FEDME");
}

enum class MontanaCategoria(val displayName: String) {
    // Ejemplos, si manejas categorías diferentes
    INFANTIL("Infantil"),
    JUVENIL("Juvenil"),
    ADULTOS("Adultos"),
    // ...
}

object MontanaRepository {
    fun getModalidadesMontana(): List<MontanaModalidad> = listOf(
        MontanaModalidad.TARJETA_FMRM,
        MontanaModalidad.TARJETA_FEDME
    )

    fun getCategoriasMontana(): List<MontanaCategoria> = listOf(
        MontanaCategoria.INFANTIL,
        MontanaCategoria.JUVENIL,
        MontanaCategoria.ADULTOS
        // ...
    )
}