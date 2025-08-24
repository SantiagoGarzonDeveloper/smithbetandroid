package com.santiago.smithbetoficial.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.santiago.smithbetoficial.R
import com.santiago.smithbetoficial.databinding.FragmentProfileBinding
import com.santiago.smithbetoficial.ui.auth.AuthViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels()
    private val profileViewModel: ProfileViewModel by viewModels()

    private lateinit var purchasedAdapter: TicketAdapter
    private lateinit var reservedAdapter: TicketAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupAdaptersAndRecyclerViews()
        setupClickListeners()
        observeViewModels()
    }

    private fun setupAdaptersAndRecyclerViews() {
        purchasedAdapter = TicketAdapter { ticket ->
            Toast.makeText(requireContext(), "Boleta comprada: ${ticket.id}", Toast.LENGTH_SHORT).show()
        }
        binding.purchasedTicketsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = purchasedAdapter
        }

        reservedAdapter = TicketAdapter { ticket ->
            Toast.makeText(requireContext(), "Boleta reservada: ${ticket.id}", Toast.LENGTH_SHORT).show()
        }
        binding.reservedTicketsRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reservedAdapter
        }
    }

    private fun setupClickListeners() {
        binding.signOutButton.setOnClickListener {
            authViewModel.signOut()
        }

        binding.purchasedHeader.setOnClickListener {
            toggleListVisibility(binding.purchasedTicketsRecyclerView, binding.purchasedHeader, R.drawable.baseline_keyboard_arrow_up_24, R.drawable.baseline_keyboard_arrow_down_24)
        }
        binding.reservedHeader.setOnClickListener {
            toggleListVisibility(binding.reservedTicketsRecyclerView, binding.reservedHeader, R.drawable.baseline_keyboard_arrow_up_24, R.drawable.baseline_keyboard_arrow_down_24)
        }
    }

    private fun observeViewModels() {
        viewLifecycleOwner.lifecycleScope.launch {
            authViewModel.currentUser.collectLatest { user ->
                if (user != null) {
                    binding.usernameTextView.text = user.username.takeIf { it.isNotBlank() } ?: "Sin nombre"
                    binding.emailTextView.text = user.correo

                    // SOLUCIÓN: Cargar la foto del perfil con Coil
                    binding.profileImageView.load(user.userprofile) {
                        crossfade(true)
                        placeholder(R.drawable.ic_person) // Imagen mientras carga
                        error(R.drawable.ic_person) // Imagen si hay error
                    }

                    if (profileViewModel.purchasedTickets.value.isEmpty() && profileViewModel.reservedTickets.value.isEmpty()) {
                        profileViewModel.fetchMyTickets(user.uid)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            profileViewModel.purchasedTickets.collectLatest { tickets ->
                binding.purchasedHeader.text = "Mis Boletas Compradas (${tickets.size})"
                purchasedAdapter.submitList(tickets)
                binding.emptyPurchasedTextView.isVisible = tickets.isEmpty()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            profileViewModel.reservedTickets.collectLatest { tickets ->
                binding.reservedHeader.text = "Mis Boletas Reservadas (${tickets.size})"
                reservedAdapter.submitList(tickets)
                binding.emptyReservedTextView.isVisible = tickets.isEmpty()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            profileViewModel.isLoading.collectLatest { isLoading ->
                binding.progressBar.isVisible = isLoading
            }
        }
    }

    private fun toggleListVisibility(recyclerView: View, header: android.widget.TextView, iconLess: Int, iconMore: Int) {
        if (recyclerView.isVisible) {
            recyclerView.isVisible = false
            header.setCompoundDrawablesWithIntrinsicBounds(0, 0, iconMore, 0)
        } else {
            recyclerView.isVisible = true
            header.setCompoundDrawablesWithIntrinsicBounds(0, 0, iconLess, 0)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
