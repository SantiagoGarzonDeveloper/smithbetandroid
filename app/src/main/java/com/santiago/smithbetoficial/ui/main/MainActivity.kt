package com.santiago.smithbetoficial.ui.main


import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.santiago.smithbetoficial.R
import com.santiago.smithbetoficial.databinding.ActivityMainBinding
import com.santiago.smithbetoficial.ui.auth.AuthState
import com.santiago.smithbetoficial.ui.auth.AuthViewModel
import com.santiago.smithbetoficial.ui.auth.LoginActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        observeUserSession()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavView.setupWithNavController(navController)
    }

    // En MainActivity.kt

    private fun observeUserSession() {
        lifecycleScope.launch {
            // Este bloque observa el perfil para mostrar/ocultar la pestaña de admin
            authViewModel.currentUser.collect { userProfile ->
                binding.bottomNavView.menu.findItem(R.id.navigation_admin).isVisible = userProfile?.isAdmin() == true
            }
        }

        lifecycleScope.launch {
            // ESTE ES EL BLOQUE CORREGIDO:
            // Observa el estado de autenticación para saber cuándo cerrar sesión
            authViewModel.authState.collect { state ->
                // Si el estado es Idle y no hay usuario, es porque se cerró sesión
                if (state is AuthState.Idle && authViewModel.currentUser.value == null) {
                    val intent = Intent(this@MainActivity, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
            }
        }
    }
}