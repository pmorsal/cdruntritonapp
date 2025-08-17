package com.example.cdruntriton.data.fedAtletismo

enum class AtletismoModalidad(val displayName: String) {
    FAMU("FAMU"),
    RFEA("RFEA"),
    RFEA_FAMU("RFEA+FAMU");
}

enum class AtletismoCategoria(val displayName: String) {
    MASTER("Máster (desde 35 años)"),
    SENIOR("Senior (nacidos en 2001 o anteriores)"),
    SUB23("Sub23 (nacidos 2002, 2003, 2004)"),
    SUB20("Sub20 (nacidos 2005 y 2006)"),
    SUB18("Sub18 (nacidos 2007 y 2008)"),
    SUB16("Sub16 (nacidos 2009 y 2010)"),
    SUB14("Sub14 (nacidos 2011 y 2012)"),
    SUB12("Sub12 (nacidos 2013 y 2014)"),
    SUB10("Sub10 (nacidos 2015 y 2016)"),
    SUB8("Sub8 (nacidos 2017 en adelante)"),
    TRAIL_RUNNING_MASTER_SENIOR_SUB23("Trail Running Master/Senior/Sub23"),
    TRAIL_RUNNING_SUB20("Trail Running Sub20 y menores");
}

object AtletismoRepository {

    fun getModalidadesAtletismo(): List<AtletismoModalidad> {
        return listOf(
            AtletismoModalidad.FAMU,
            AtletismoModalidad.RFEA,
            AtletismoModalidad.RFEA_FAMU
        )
    }

    // NUEVO: ahora también devolvemos las categorías
    fun getCategoriasAtletismo(): List<AtletismoCategoria> {
        return listOf(
            AtletismoCategoria.MASTER,
            AtletismoCategoria.SENIOR,
            AtletismoCategoria.SUB23,
            AtletismoCategoria.SUB20,
            AtletismoCategoria.SUB18,
            AtletismoCategoria.SUB16,
            AtletismoCategoria.SUB14,
            AtletismoCategoria.SUB12,
            AtletismoCategoria.SUB10,
            AtletismoCategoria.SUB8,
            AtletismoCategoria.TRAIL_RUNNING_MASTER_SENIOR_SUB23,
            AtletismoCategoria.TRAIL_RUNNING_SUB20
        )
    }
}

