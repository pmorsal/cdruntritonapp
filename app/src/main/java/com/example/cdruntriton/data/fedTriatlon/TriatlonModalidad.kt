package com.example.cdruntriton.data.fedTriatlon

enum class TriatlonModalidad(val displayName: String) {
    NACIONAL("Nacional"),
    AUTONOMICA("Autonómica");
}

enum class TriatlonCategoria(val displayName: String) {
    // Ejemplos
    ABSOLUTO("Absoluto"),
    SUB23("Sub23"),
    // etc.
}

object TriatlonRepository {
    fun getModalidadesTriatlon(): List<TriatlonModalidad> = listOf(
        TriatlonModalidad.NACIONAL,
        TriatlonModalidad.AUTONOMICA
    )
    fun getCategoriasTriatlon(): List<TriatlonCategoria> = listOf(
        TriatlonCategoria.ABSOLUTO,
        TriatlonCategoria.SUB23
        // ...
    )
}
