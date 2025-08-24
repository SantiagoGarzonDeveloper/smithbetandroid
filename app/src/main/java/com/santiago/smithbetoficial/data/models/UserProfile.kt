package com.santiago.smithbetoficial.data.models

// com.yourcompany.smithbet.data.models

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class UserProfile(
    val uid: String = "",
    val username: String = "",
    val correo: String = "",
    var userprofile: String = "",
    val numero: String = "",
    val roll: String = "user", // Rol por defecto
    @ServerTimestamp
    val createdAt: Date? = null
) {
    fun isAdmin(): Boolean = roll == "admin"
}