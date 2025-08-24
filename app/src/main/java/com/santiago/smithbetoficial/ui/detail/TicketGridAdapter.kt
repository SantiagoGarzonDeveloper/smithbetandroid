package com.santiago.smithbetoficial.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.santiago.smithbetoficial.R
import com.santiago.smithbetoficial.data.models.Ticket
import com.santiago.smithbetoficial.databinding.ItemTicketNumberBinding

class TicketGridAdapter(
    private val onTicketClick: (String, Ticket?) -> Unit
) : ListAdapter<String, TicketGridAdapter.TicketViewHolder>(TicketDiffCallback()) {

    private var ticketsMap: Map<String, Ticket> = emptyMap()
    private var currentChunk: List<String> = emptyList()

    fun setTicketsMap(newTicketsMap: Map<String, Ticket>) {
        ticketsMap = newTicketsMap
        notifyDataSetChanged()
    }

    override fun submitList(list: List<String>?) {
        currentChunk = list ?: emptyList()
        super.submitList(list)
    }

    fun filter(query: String?) {
        val filteredList = if (query.isNullOrBlank()) {
            currentChunk
        } else {
            currentChunk.filter { it.contains(query) }
        }
        super.submitList(filteredList)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TicketViewHolder {
        val binding = ItemTicketNumberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TicketViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TicketViewHolder, position: Int) {
        val number = getItem(position)
        holder.bind(number, ticketsMap[number])
    }

    inner class TicketViewHolder(private val binding: ItemTicketNumberBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(number: String, ticket: Ticket?) {
            binding.ticketNumberTextView.text = number
            val context = binding.root.context
            val isAvailable = ticket == null

            val backgroundColor = when (ticket?.estado) {
                "comprado" -> ContextCompat.getColor(context, R.color.green)
                "reservado" -> ContextCompat.getColor(context, R.color.orange_500)
                else -> ContextCompat.getColor(context, R.color.design_default_color_primary)
            }
            binding.root.setCardBackgroundColor(backgroundColor)
            binding.lockIcon.isVisible = !isAvailable
            binding.root.alpha = if (isAvailable) 1.0f else 0.7f

            binding.root.setOnClickListener {
                onTicketClick(number, ticket)
            }
        }
    }
}

class TicketDiffCallback : DiffUtil.ItemCallback<String>() {
    override fun areItemsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
    override fun areContentsTheSame(oldItem: String, newItem: String): Boolean = oldItem == newItem
}
