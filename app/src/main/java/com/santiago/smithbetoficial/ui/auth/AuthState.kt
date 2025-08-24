package com.santiago.smithbetoficial.ui.auth

import android.net.Uri

// Sealed Class para manejar los estados de la UI de forma segura y clara
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Authenticated : AuthState()
    object UserCreated : AuthState() // Estado específico para registro exitoso
    data class Error(val message: String) : AuthState()
}