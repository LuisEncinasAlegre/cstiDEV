package com.example.csti.data

import com.google.firebase.firestore.DocumentId
import java.security.Timestamp
import java.util.Date

data class solicitud(
    @DocumentId
    val id: String? = "1",
    val aula: String? = "2",
    val descripcion_problema: String? = "3",
    val estatus: String? = "4",
    val fecha_hora_envio: Any? = null,
    val id_profesor: String? = "6",
    val id_solicitud: String? = "7",
    val usuarioAsignado: String? = "U1",
    val comentario_cancelacion: String? = "9"
)