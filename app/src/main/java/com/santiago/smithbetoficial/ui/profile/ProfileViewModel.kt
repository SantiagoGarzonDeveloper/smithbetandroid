package com.santiago.smithbetoficial.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.santiago.smithbetoficial.data.models.Ticket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ProfileViewModel : ViewModel() {
    private val db = Firebase.firestore

    private val _purchasedTickets = MutableStateFlow<List<Ticket>>(emptyList())
    val purchasedTickets = _purchasedTickets.asStateFlow()

    private val _reservedTickets = MutableStateFlow<List<Ticket>>(emptyList())
    val reservedTickets = _reservedTickets.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun fetchMyTickets(uid: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = db.collectionGroup("boletas")
                    .whereEqualTo("usuarioId", uid)
                    .get()
                    .await()

                // ======================= INICIO DE LA CORRECCIÓN =======================
                // ANTES (Leía el 'id' de adentro del documento):
                // val allTickets = snapshot.toObjects(Ticket::class.java)

                // AHORA (Leemos el ID del documento y lo asignamos al campo 'id'):
                // Usamos mapNotNull para recorrer cada documento, convertirlo a un objeto Ticket,
                // y al mismo tiempo filtrar cualquier posible nulo si la conversión falla.
                val allTickets = snapshot.documents.mapNotNull { doc ->
                    // 1. Convertimos los datos internos del documento a un objeto Ticket.
                    // 2. Usamos el método .copy() para crear una nueva instancia del Ticket,
                    //    pero sobrescribiendo su campo 'id' con el ID real del documento (doc.id).
                    doc.toObject(Ticket::class.java)?.copy(id = doc.id)
                }
                // ======================== FIN DE LA CORRECCIÓN =========================

                _purchasedTickets.value = allTickets.filter { it.estado == "comprado" }
                _reservedTickets.value = allTickets.filter { it.estado == "reservado" }

            } catch (e: Exception) {
                println("Error fetching tickets: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}
