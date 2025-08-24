package com.santiago.smithbetoficial.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.santiago.smithbetoficial.R
import com.santiago.smithbetoficial.data.models.Ticket
import com.santiago.smithbetoficial.databinding.ItemTicketRowBinding
import java.text.SimpleDateFormat
import java.util.*

class TicketAdapter(
    private val onTicketClick: (Ticket) -> Unit
) : ListAdapter<Ticket, TicketAdapter.TicketViewHolder>(TicketDiffCallback()) {

    inner class TicketViewHolder(private val binding: ItemTicketRowBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(ticket: Ticket) {
            val sdf = SimpleDateFormat("dd 'de' MMMM, yyyy", Locale("es", "ES"))
            val formattedDate = sdf.format(ticket.fechaCompra)

            binding.raffleTitleTextView.text = ticket.raffleTitle
            // SOLUCIÓN: Mostramos el número de la boleta.
            binding.ticketNumberTextView.text = "Boleta #${ticket.id}"
            binding.purchaseDateTextView.text = "Fecha: $formattedDate"

            // Lógica de colores según el estado
            val colorRes = when (ticket.estado) {
                "comprado" -> R.color.green
                "reservado" -> R.color.orange_500
                else -> android.R.color.darker_gray
            }
            binding.ticketNumberTextView.setTextColor(ContextCompat.getColor(itemView.context, colorRes))

            itemView.setOnClickListener {
                onTicketClick(ticket)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val binding = ItemTicketRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TicketViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class TicketDiffCallback : DiffUtil.ItemCallback<Ticket>() {
    override fun areItemsTheSame(oldItem: Ticket, newItem: Ticket): Boolean {
        return oldItem.id == newItem.id && oldItem.raffleTitle == newItem.raffleTitle
    }
    override fun areContentsTheSame(oldItem: Ticket, newItem: Ticket): Boolean {
        return oldItem == newItem
    }
}
