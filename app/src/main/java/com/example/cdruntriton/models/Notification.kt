package com.example.cdruntriton.models

data class Notification(
    val id: String = "", // Identificador único de la notificación
    val title: String = "", // Título de la notificación
    val message: String = "", // Mensaje breve explicando el propósito
    val createdAt: String = "", // Fecha de creación en formato ISO 8601
    val readBy: List<String> = emptyList(), // IDs de los socios que han leído la notificación
    val attachmentUrl: String? = null, // URL del documento adjunto
    val attachmentType: String = "none", // Tipo de adjunto: "pdf", "image", o "none"


) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "title" to title,
            "message" to message,
            "createdAt" to createdAt,
            "readBy" to readBy,
            "attachmentUrl" to attachmentUrl,
            "attachmentType" to attachmentType,

        )
    }
}
