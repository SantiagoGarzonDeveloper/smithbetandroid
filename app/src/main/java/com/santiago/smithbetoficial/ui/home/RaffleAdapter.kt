package com.santiago.smithbetoficial.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.santiago.smithbetoficial.data.models.Raffle
import com.santiago.smithbetoficial.databinding.ItemRaffleCardBinding
import java.text.NumberFormat
import java.util.*

class RaffleAdapter(
    private val onEventClick: (Raffle) -> Unit
) : ListAdapter<Raffle, RaffleAdapter.RaffleViewHolder>(RaffleDiffCallback()) {

    inner class RaffleViewHolder(private val binding: ItemRaffleCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(raffle: Raffle) {
            binding.raffleTitleTextView.text = raffle.titulo

            // Formatear el precio como moneda
            val format: NumberFormat = NumberFormat.getCurrencyInstance(Locale("es", "CO"))
            format.maximumFractionDigits = 0
            binding.rafflePriceTextView.text = format.format(raffle.precioBoleta)

            // Cargar la primera imagen usando Coil
            binding.raffleImageView.load(raffle.imagenes.firstOrNull()) {
                crossfade(true)
                // Opcional: añadir placeholders y errores
                // placeholder(R.drawable.placeholder_image)
            }

            binding.viewEventButton.setOnClickListener {
                onEventClick(raffle)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RaffleViewHolder {
        val binding = ItemRaffleCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RaffleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RaffleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

// DiffUtil para que el Adapter sepa qué elementos han cambiado, mejorando el rendimiento.
class RaffleDiffCallback : DiffUtil.ItemCallback<Raffle>() {
    override fun areItemsTheSame(oldItem: Raffle, newItem: Raffle): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Raffle, newItem: Raffle): Boolean {
        return oldItem == newItem
    }
}