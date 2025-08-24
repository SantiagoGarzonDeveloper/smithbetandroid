package com.santiago.smithbetoficial.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.santiago.smithbetoficial.R
import com.santiago.smithbetoficial.databinding.FragmentHomeBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    // Declarar los adapters
    private lateinit var raffleAdapter: RaffleAdapter
    private lateinit var bannerAdapter: BannerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar los adapters y asignarlos a los ViewPagers
        setupAdapters()
        setupListeners()
        observeViewModel()
    }

    private fun setupAdapters() {
        // Adapter para las rifas
        raffleAdapter = RaffleAdapter { raffle ->
            // ¡ACCIÓN REALIZADA AQUÍ!
            // Creamos la acción de navegación y le pasamos el objeto 'raffle'
            val action = HomeFragmentDirections.actionNavigationHomeToRaffleDetailFragment(raffle)
            findNavController().navigate(action)
        }
        binding.rafflesViewPager.adapter = raffleAdapter


        // Adapter para los banners
        bannerAdapter = BannerAdapter()
        binding.bannersViewPager.adapter = bannerAdapter
    }

    private fun setupListeners() {
        // Listener para el grupo de botones de filtro
        binding.statusToggleGroup.addOnButtonCheckedListener { group, checkedId, isChecked ->
            if (isChecked) {
                val status = when (checkedId) {
                    R.id.buttonActive -> "activo"
                    R.id.buttonFinished -> "finalizado"
                    R.id.buttonSuspended -> "suspendido"
                    else -> "activo"
                }
                viewModel.setStatusFilter(status)
            }
        }
        // Marcar el botón "activo" por defecto
        binding.statusToggleGroup.check(R.id.buttonActive)
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            // Colectar la lista de rifas y enviarla al adapter
            viewModel.raffles.collectLatest { raffleList ->
                raffleAdapter.submitList(raffleList)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Colectar la lista de banners y enviarla al adapter
            viewModel.banners.collectLatest { bannerList ->
                bannerAdapter.submitList(bannerList)
                // Ocultar la sección de novedades si no hay banners
                binding.newsHeader.isVisible = bannerList.isNotEmpty()
                binding.bannersViewPager.isVisible = bannerList.isNotEmpty()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Observar el estado de carga para mostrar/ocultar la ProgressBar
            viewModel.isLoading.collectLatest { isLoading ->
                binding.progressBar.isVisible = isLoading
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Limpiar la referencia al binding para evitar memory leaks
        _binding = null
    }
}