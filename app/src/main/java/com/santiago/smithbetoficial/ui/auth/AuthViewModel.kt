package com.santiago.smithbetoficial.ui.auth

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.santiago.smithbetoficial.data.models.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth
    private val firestore = Firebase.firestore
    private val storage = Firebase.storage

    // StateFlow para comunicar el estado de la autenticación a la UI
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // StateFlow para el perfil del usuario actual, accesible en toda la app
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    init {
        // Al iniciar, comprobar si ya hay una sesión activa
        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            _authState.value = AuthState.Authenticated
            fetchUser(firebaseUser.uid)
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                fetchUser(auth.currentUser!!.uid)
                _authState.value = AuthState.Authenticated
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error desconocido al iniciar sesión")
            }
        }
    }

    fun createUser(email: String, password: String, fullName: String, phoneNumber: String, profileImageUri: Uri) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // 1. Crear usuario en Firebase Auth
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val user = authResult.user!!

                // 2. Subir la imagen de perfil a Firebase Storage
                val imageUrl = uploadProfileImage(profileImageUri, user.uid)

                // 3. Guardar la información completa del usuario en Firestore
                val userProfile = UserProfile(
                    uid = user.uid,
                    username = fullName,
                    correo = email,
                    userprofile = imageUrl,
                    numero = phoneNumber,
                    roll = "user" // Rol por defecto
                )
                saveUserData(user.uid, userProfile)
                _authState.value = AuthState.UserCreated

            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Error desconocido durante el registro")
            }
        }
    }

    private suspend fun uploadProfileImage(imageUri: Uri, uid: String): String {
        val storageRef = storage.reference.child("profile_images/$uid.jpg")
        storageRef.putFile(imageUri).await()
        return storageRef.downloadUrl.await().toString()
    }

    private suspend fun saveUserData(uid: String, userProfile: UserProfile) {
        firestore.collection("user").document(uid).set(userProfile).await()
    }

    fun fetchUser(uid: String) {
        viewModelScope.launch {
            try {
                val snapshot = firestore.collection("user").document(uid).get().await()
                _currentUser.value = snapshot.toObject(UserProfile::class.java)
            } catch (e: Exception) {
                // Manejar error si no se encuentra el usuario
                _currentUser.value = null
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _authState.value = AuthState.Idle
        _currentUser.value = null
    }
}