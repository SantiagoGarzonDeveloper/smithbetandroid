package com.santiago.smithbetoficial.ui.auth

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import coil.load
import com.santiago.smithbetoficial.R
import com.santiago.smithbetoficial.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels()
    private var imageUri: Uri? = null

    // MEJORA: Usamos el nuevo Photo Picker, más moderno y recomendado.
    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        // La lógica interna no cambia, sigue funcionando igual.
        uri?.let {
            imageUri = it
            binding.profileImageView.load(it) {
                crossfade(true)
                placeholder(R.drawable.ic_camera)
                error(R.drawable.ic_camera_error)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeRegistrationState()
    }

    private fun setupClickListeners() {
        binding.profileImageView.setOnClickListener {
            // MEJORA: Lanzamos el Photo Picker pidiendo solo imágenes.
            selectImageLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.registerButton.setOnClickListener {
            handleRegistration()
        }

        binding.backToLoginTextView.setOnClickListener {
            finish()
        }
    }

    private fun handleRegistration() {
        val fullName = binding.fullNameEditText.text.toString().trim()
        val email = binding.emailEditText.text.toString().trim()
        val phone = binding.phoneEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()
        val imageToRegister = imageUri

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }
        if (password.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }
        if (imageToRegister == null) {
            Toast.makeText(this, "Por favor, selecciona una foto de perfil", Toast.LENGTH_SHORT).show()
            return
        }

        authViewModel.createUser(email, password, fullName, phone, imageToRegister)
    }

    private fun observeRegistrationState() {
        lifecycleScope.launch {
            authViewModel.authState.collect { state ->
                binding.progressBar.isVisible = state is AuthState.Loading
                binding.registerButton.isEnabled = state !is AuthState.Loading

                when (state) {
                    is AuthState.UserCreated -> {
                        Toast.makeText(this@RegisterActivity, "¡Registro exitoso! Por favor, inicia sesión.", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    is AuthState.Error -> {
                        Toast.makeText(this@RegisterActivity, "Error en el registro: ${state.message}", Toast.LENGTH_LONG).show()
                    }
                    else -> Unit
                }
            }
        }
    }
}
