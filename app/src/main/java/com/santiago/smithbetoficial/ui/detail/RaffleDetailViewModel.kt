package com.santiago.smithbetoficial.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import com.santiago.smithbetoficial.data.models.Ticket
import com.santiago.smithbetoficial.data.models.UserProfile
import com.santiago.smithbetoficial.util.ReservationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date

class RaffleDetailViewModel : ViewModel() {

    private val db = Firebase.firestore
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _tickets = MutableStateFlow<Map<String, Ticket>>(emptyMap())
    val tickets: StateFlow<Map<String, Ticket>> = _tickets

    private val _reservationResult = MutableStateFlow<ReservationResult>(ReservationResult.Idle)
    val reservationResult: StateFlow<ReservationResult> = _reservationResult

    // Escucha cambios en tiempo real en las boletas, como en el código de Swift.
    fun listenForTicketChanges(raffleId: String) {
        _isLoading.value = true
        db.collection("rifas").document(raffleId).collection("boletas")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _isLoading.value = false
                    return@addSnapshotListener
                }

                val ticketsMap = mutableMapOf<String, Ticket>()
                snapshot?.documents?.forEach { doc ->
                    val ticket = doc.toObject<Ticket>()?.copy(id = doc.id)
                    if (ticket != null) {
                        ticketsMap[doc.id] = ticket
                    }
                }
                _tickets.value = ticketsMap
                _isLoading.value = false
            }
    }

    // Lógica para reservar una boleta en Firestore.
    fun reserveTicket(
        raffleId: String,
        raffleTitle: String,
        number: String,
        user: UserProfile,
        phone: String
    ) {
        viewModelScope.launch {
            try {
                val ticketRef = db.collection("rifas").document(raffleId).collection("boletas").document(number)
                val ticketData = Ticket(
                    id = number,
                    estado = "reservado",
                    usuarioId = user.uid,
                    nombreUsuario = user.username,
                    telefonoUsuario = phone,
                    fechaCompra = Date(), // Firestore lo convierte a Timestamp
                    raffleTitle = raffleTitle
                )

                ticketRef.set(ticketData).await()

                // Actualiza el número de teléfono del usuario si es diferente
                if (user.numero != phone) {
                    db.collection("user").document(user.uid).update("numero", phone).await()
                }
                _reservationResult.value = ReservationResult.Success

            } catch (e: Exception) {
                _reservationResult.value = ReservationResult.Error("Error al reservar: ${e.message}")
            }
        }
    }

    fun resetReservationResult() {
        _reservationResult.value = ReservationResult.Idle
    }
}
