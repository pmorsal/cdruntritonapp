package com.example.cdruntriton.data

import com.example.cdruntriton.data.fedAtletismo.AtletismoRepository
import com.example.cdruntriton.data.fedMontana.MontanaRepository
import com.example.cdruntriton.data.fedTriatlon.TriatlonRepository

object FederationRepository {

    fun getModalidades(type: FederationType): List<String> {
        return when (type) {
            FederationType.ATLETISMO -> {
                AtletismoRepository.getModalidadesAtletismo()
                    .map { it.displayName } // Devuelves strings
            }
            FederationType.MONTANA -> {
                MontanaRepository.getModalidadesMontana()
                    .map { it.displayName }
            }
            FederationType.TRIATLON -> {
                TriatlonRepository.getModalidadesTriatlon()
                    .map { it.displayName }
            }
        }
    }

    fun getCategorias(type: FederationType): List<String> {
        return when (type) {
            FederationType.ATLETISMO -> {
                AtletismoRepository.getCategoriasAtletismo()
                    .map { it.displayName }
            }
            FederationType.MONTANA -> {
                MontanaRepository.getCategoriasMontana()
                    .map { it.displayName }
            }
            FederationType.TRIATLON -> {
                TriatlonRepository.getCategoriasTriatlon()
                    .map { it.displayName }
            }
        }
    }
}


