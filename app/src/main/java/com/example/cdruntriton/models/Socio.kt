package com.example.cdruntriton.models

data class Socio(
    val id: String? = null,
    val nombre: String = "",
    val apellidos: String = "",
    val dni: String = "",
    val email: String = "",
    val telefono: String = "",
    val telefonoE164: String = "",
    val photoUrl: String? = null,
    val photoPath: String? = null,
    val profileImageVersion: Long = 0,
    val numeroSocio: Int = 0,
    val fechaNacimiento: String = "",
    val isAdmin: Boolean = false,
    val timestamp: Long? = null,
    val provincia: String = "",
    val tallaCamiseta: String = "",
    val localidad: String = "",
    val cuotaAnual: Double = 0.0,
    val fechaPagoCuota: Long? = null,
    val estadoCuota: String = "Pendiente",
    val tipoFederacion: String = "",
    val modalidadFederacion: String = "",
    val categoriaFederacion: String = "",
    val numeroLicenciaFederativa: String = "",
    val claveUnica: String = "",
    val transacciones: List<String> = listOf()
)


