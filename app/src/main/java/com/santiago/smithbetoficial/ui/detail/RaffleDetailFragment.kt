package com.santiago.smithbetoficial.ui.detail

import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.santiago.smithbetoficial.R
import com.santiago.smithbetoficial.data.models.Raffle
import com.santiago.smithbetoficial.databinding.FragmentRaffleDetailBinding
import com.santiago.smithbetoficial.ui.auth.AuthViewModel
import com.santiago.smithbetoficial.util.ReservationResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.pow

class RaffleDetailFragment : Fragment() {

    private var _binding: FragmentRaffleDetailBinding? = null
    private val binding get() = _binding!!

    private val args: RaffleDetailFragmentArgs by navArgs()
    private val viewModel: RaffleDetailViewModel by viewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    private lateinit var ticketAdapter: TicketGridAdapter
    private var countDownTimer: CountDownTimer? = null
    private var searchJob: Job? = null

    private val allNumbers = mutableListOf<String>()
    private val CHUNK_SIZE = 500

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRaffleDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val raffle = args.raffle

        setupRecyclerView()
        setupUI(raffle)
        setupSearch()

        viewModel.listenForTicketChanges(raffle.id)
        observeViewModel()
    }

    private fun setupUI(raffle: Raffle) {
        binding.backButton.setOnClickListener { findNavController().popBackStack() }

        binding.raffleTitleTextView.text = raffle.titulo
        binding.descriptionTextView.text = raffle.descripcion

        val dateFormat = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("es", "ES"))
        val formattedDate = raffle.fechaSorteo?.let { dateFormat.format(it) } ?: "Fecha no definida"
        binding.lotteryInfoTextView.text = "Juega el $formattedDate con la ${raffle.loteria}"

        val currencyFormat = NumberFormat.getCurrencyInstance(Locale("es", "CO"))
        currencyFormat.maximumFractionDigits = 0
        binding.priceInfoTextView.text = "Valor: ${currencyFormat.format(raffle.precioBoleta)}"

        if (!raffle.imagenes.isNullOrEmpty()) {
            val imageAdapter = ImageCarouselAdapter(raffle.imagenes)
            binding.bannerCarousel.adapter = imageAdapter
        } else {
            binding.bannerCarousel.isVisible = false
        }

        if (raffle.fechaSorteo != null) {
            setupCountdownTimer(raffle.fechaSorteo)
        } else {
            binding.countdownTextView.text = "Fecha del sorteo no definida"
        }

        val totalTickets = 10.0.pow(raffle.cantidadCifras).toInt()
        if (totalTickets > CHUNK_SIZE) {
            if (allNumbers.isEmpty()) {
                (0 until totalTickets).mapTo(allNumbers) { it.toString().padStart(raffle.cantidadCifras, '0') }
            }
            setupPagination(totalTickets)
        } else {
            binding.paginationLayout.isVisible = false
            val smallList = (0 until totalTickets).map { it.toString().padStart(raffle.cantidadCifras, '0') }
            ticketAdapter.submitList(smallList)
        }
    }

    private fun setupPagination(totalTickets: Int) {
        binding.paginationLayout.isVisible = true
        val numChunks = (totalTickets + CHUNK_SIZE - 1) / CHUNK_SIZE
        val groups = (0 until numChunks).map {
            val start = it * CHUNK_SIZE
            val end = (start + CHUNK_SIZE - 1).coerceAtMost(totalTickets - 1)
            "$start - $end"
        }

        val adapter = ArrayAdapter(requireContext(), R.layout.simple_spinner_item_custom, groups)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.ticketGroupSpinner.adapter = adapter

        binding.ticketGroupSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                loadTicketChunk(position)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadTicketChunk(position: Int) {
        binding.searchEditText.text.clear()
        val start = position * CHUNK_SIZE
        val end = (start + CHUNK_SIZE).coerceAtMost(allNumbers.size)
        val chunk = allNumbers.subList(start, end)
        ticketAdapter.submitList(chunk)
    }

    private fun setupRecyclerView() {
        ticketAdapter = TicketGridAdapter { number, ticket ->
            val currentUser = authViewModel.currentUser.value
            if (currentUser == null) {
                Toast.makeText(requireContext(), "Inicia sesión para reservar", Toast.LENGTH_SHORT).show()
                return@TicketGridAdapter
            }
            if (ticket == null) {
                PurchaseSheetFragment.newInstance(args.raffle, number).show(childFragmentManager, "PurchaseSheetFragment")
            } else {
                Toast.makeText(requireContext(), "Boleta #$number ocupada por ${ticket.nombreUsuario}", Toast.LENGTH_SHORT).show()
            }
        }
        binding.ticketsRecyclerView.adapter = ticketAdapter
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(300L)
                    ticketAdapter.filter(s.toString())
                }
            }
        })
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collectLatest { isLoading ->
                binding.progressBar.isVisible = isLoading
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.tickets.collectLatest { ticketsMap ->
                if(::ticketAdapter.isInitialized) {
                    ticketAdapter.setTicketsMap(ticketsMap)
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.reservationResult.collectLatest { result ->
                when (result) {
                    is ReservationResult.Success -> {
                        Toast.makeText(requireContext(), "¡Boleta reservada con éxito!", Toast.LENGTH_LONG).show()
                        viewModel.resetReservationResult()
                    }
                    is ReservationResult.Error -> {
                        Toast.makeText(requireContext(), "Error: ${result.message}", Toast.LENGTH_LONG).show()
                        viewModel.resetReservationResult()
                    }
                    ReservationResult.Idle -> { /* No hacer nada */ }
                }
            }
        }
    }

    private fun setupCountdownTimer(targetDate: Date) {
        countDownTimer?.cancel()
        val currentTime = System.currentTimeMillis()
        val targetTime = targetDate.time
        val millisInFuture = targetTime - currentTime

        if (millisInFuture <= 0) {
            binding.countdownTextView.text = "¡Sorteo Finalizado!"
            return
        }

        countDownTimer = object : CountDownTimer(millisInFuture, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val days = TimeUnit.MILLISECONDS.toDays(millisUntilFinished)
                val hours = TimeUnit.MILLISECONDS.toHours(millisUntilFinished) % 24
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
                binding.countdownTextView.text = String.format("%dD : %02dH : %02dM : %02dS", days, hours, minutes, seconds)
            }
            override fun onFinish() {
                binding.countdownTextView.text = "¡Sorteo Finalizado!"
            }
        }.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        searchJob?.cancel()
        _binding = null
    }
}
