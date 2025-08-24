package com.santiago.smithbetoficial.data.models

import com.google.firebase.Timestamp
import java.util.Date

// Usamos valores por defecto para que Firestore pueda deserializar objetos
// aunque falte algún campo en la base de datos.
data class Ticket(
    val id: String = "", // El número de la boleta
    val estado: String = "disponible",
    val usuarioId: String = "",
    val nombreUsuario: String = "",
    val telefonoUsuario: String = "",
    val fechaCompra: Date = Date(), // Firestore lo manejará como Timestamp
    val raffleTitle: String = ""
)
