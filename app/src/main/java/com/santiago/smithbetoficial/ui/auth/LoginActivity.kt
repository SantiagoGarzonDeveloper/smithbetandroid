package com.santiago.smithbetoficial.ui.auth


import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.santiago.smithbetoficial.databinding.ActivityLoginBinding
import com.santiago.smithbetoficial.ui.main.MainActivity

import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    // 1. Declarar el binding y el ViewModel
    private lateinit var binding: ActivityLoginBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 2. Inflar el layout usando View Binding
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 3. Configurar los listeners para los botones
        setupClickListeners()

        // 4. Observar los cambios de estado desde el ViewModel
        observeAuthState()
    }

    private fun setupClickListeners() {
        // Listener para el botón de Iniciar Sesión
        binding.loginButton.setOnClickListener {
            handleLogin()
        }

        // Listener para el texto de Registro
        binding.registerTextView.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun handleLogin() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        // Llamar a la función del ViewModel para iniciar sesión
        authViewModel.signIn(email, password)
    }

    private fun observeAuthState() {
        lifecycleScope.launch {
            authViewModel.authState.collect { state ->
                // Gestionar la visibilidad de la barra de progreso
                binding.progressBar.isVisible = state is AuthState.Loading
                binding.loginButton.isEnabled = state !is AuthState.Loading

                when (state) {
                    is AuthState.Authenticated -> {
                        // Si la autenticación es exitosa, ir a la pantalla principal
                        Toast.makeText(this@LoginActivity, "¡Bienvenido!", Toast.LENGTH_SHORT).show()
                        goToMainActivity()
                    }
                    is AuthState.Error -> {
                        // Mostrar un mensaje de error si algo falla
                        Toast.makeText(this@LoginActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                    else -> {
                        // Estados Idle, Unauthenticated, etc. No hacer nada aquí.
                    }
                }
            }
        }
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            // Limpiar el stack de actividades para que el usuario no pueda volver al login con el botón de "atrás"
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish() // Finalizar esta actividad
    }
}