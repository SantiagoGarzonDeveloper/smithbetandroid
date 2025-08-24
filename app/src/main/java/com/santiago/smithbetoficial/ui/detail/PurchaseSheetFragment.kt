package com.santiago.smithbetoficial.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.santiago.smithbetoficial.data.models.Raffle
import com.santiago.smithbetoficial.databinding.FragmentPurchaseSheetBinding
import com.santiago.smithbetoficial.ui.auth.AuthViewModel

class PurchaseSheetFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentPurchaseSheetBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RaffleDetailViewModel by viewModels({requireParentFragment()})
    private val authViewModel: AuthViewModel by activityViewModels()

    private lateinit var raffle: Raffle
    private lateinit var ticketNumber: String

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPurchaseSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        raffle = arguments?.getParcelable("raffle")!!
        ticketNumber = arguments?.getString("ticketNumber")!!

        val user = authViewModel.currentUser.value

        binding.ticketNumberText.text = "Número: $ticketNumber"
        binding.phoneEditText.setText(user?.numero ?: "")

        binding.confirmButton.setOnClickListener {
            val phone = binding.phoneEditText.text.toString()
            if (phone.isNotBlank() && user != null) {
                viewModel.reserveTicket(raffle.id, raffle.titulo, ticketNumber, user, phone)
                dismiss() // Cerrar el diálogo
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(raffle: Raffle, ticketNumber: String) = PurchaseSheetFragment().apply {
            arguments = Bundle().apply {
                putParcelable("raffle", raffle)
                putString("ticketNumber", ticketNumber)
            }
        }
    }
}
