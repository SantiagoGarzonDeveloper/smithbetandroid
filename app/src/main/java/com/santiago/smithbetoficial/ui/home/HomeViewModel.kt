package com.santiago.smithbetoficial.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.santiago.smithbetoficial.data.models.Banner
import com.santiago.smithbetoficial.data.models.Raffle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class HomeViewModel : ViewModel() {
    private val db = Firebase.firestore

    private val _raffles = MutableStateFlow<List<Raffle>>(emptyList())
    val raffles = _raffles.asStateFlow()

    private val _banners = MutableStateFlow<List<Banner>>(emptyList())
    val banners = _banners.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    val selectedStatus = MutableStateFlow("activo")

    init {
        // Cargar datos iniciales
        fetchData()
        fetchBanners()

        // Observar cambios en el filtro de estado
        viewModelScope.launch {
            selectedStatus.collect {
                fetchData()
            }
        }
    }

    fun setStatusFilter(status: String) {
        selectedStatus.value = status
    }

    private fun fetchData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val snapshot = db.collection("rifas")
                    .whereEqualTo("status", selectedStatus.value)
                    .orderBy("fechaCreacion")
                    .get()
                    .await()
                _raffles.value = snapshot.toObjects(Raffle::class.java)
            } catch (e: Exception) {
                // Manejar error
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun fetchBanners() {
        viewModelScope.launch {
            try {
                val snapshot = db.collection("home_banner_android").get().await()
                _banners.value = snapshot.toObjects(Banner::class.java)
            } catch (e: Exception) {
                // Manejar error
            }
        }
    }
}