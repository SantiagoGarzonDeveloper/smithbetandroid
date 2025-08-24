package com.santiago.smithbetoficial.data.models

import android.os.Parcelable
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.parcelize.Parcelize
import java.util.Date

// Añade @Parcelize y la interfaz Parcelable
@Parcelize
data class Raffle(
    @DocumentId val id: String = "",
    val titulo: String = "",
    val descripcion: String = "", // Añadimos la descripción
    val imagenes: List<String> = emptyList(),
    val loteria: String = "",
    val precioBoleta: Double = 0.0,
    val cantidadCifras: Int = 0,
    val status: String = "activo",
    val fechaSorteo: Date? = null, // Cambiado de fechaJuego para coincidir con tu Swift
    @ServerTimestamp
    val fechaCreacion: Date? = null
) : Parcelable // Implementa la interfaz