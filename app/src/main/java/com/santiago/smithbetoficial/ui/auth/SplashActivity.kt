package com.santiago.smithbetoficial.ui.auth

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.santiago.smithbetoficial.databinding.ActivitySplashBinding // Importa el nuevo binding
import com.santiago.smithbetoficial.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding // Declara el binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater) // Infla el layout
        setContentView(binding.root) // Establece la vista

        // Usamos un Handler para esperar 2 segundos (2000 milisegundos)
        Handler(Looper.getMainLooper()).postDelayed({
            // Después de la espera, comprobar si el usuario ya ha iniciado sesión
            if (Firebase.auth.currentUser != null) {
                // Si hay usuario, ir a la pantalla principal
                goToMainActivity()
            } else {
                // Si no hay usuario, ir a la pantalla de login
                goToLoginActivity()
            }
        }, 2000)
    }

    private fun goToMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish() // Finalizar esta actividad para que el usuario no pueda volver
    }

    private fun goToLoginActivity() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}