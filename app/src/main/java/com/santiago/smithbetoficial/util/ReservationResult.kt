package com.santiago.smithbetoficial.util

/**
 * Representa los posibles resultados de una operación de reserva.
 * Una sealed class asegura que se manejen todos los casos posibles en un bloque 'when'.
 */
sealed class ReservationResult {
    object Success : ReservationResult()
    data class Error(val message: String) : ReservationResult()
    object Idle : ReservationResult()
}
