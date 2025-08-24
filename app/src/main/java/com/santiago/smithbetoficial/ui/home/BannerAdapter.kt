package com.santiago.smithbetoficial.ui.home

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.santiago.smithbetoficial.data.models.Banner
import com.santiago.smithbetoficial.databinding.ItemBannerCardBinding

class BannerAdapter : ListAdapter<Banner, BannerAdapter.BannerViewHolder>(BannerDiffCallback()) {

    inner class BannerViewHolder(private val binding: ItemBannerCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(banner: Banner) {
            binding.bannerImageView.load(banner.imagen) {
                crossfade(true)
            }

            // ======================= INICIO DE LA CORRECCIÓN =======================

            // 1. Verificamos que el enlace no sea nulo ni vacío.
            val link = banner.linkevento
            if (!link.isNullOrEmpty()) {
                itemView.setOnClickListener {
                    try {
                        // 2. Preparamos el Intent para abrir el enlace.
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                        itemView.context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        // 3. CAPTURA DE ERROR: Si no hay navegador o el link es inválido.
                        Toast.makeText(itemView.context, "No se pudo abrir el enlace.", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                // 4. LIMPIEZA: Si no hay enlace, nos aseguramos de que la vista no sea clickeable.
                // Esto es crucial para evitar errores en vistas recicladas.
                itemView.isClickable = false
                itemView.setOnClickListener(null)
            }
            // ======================== FIN DE LA CORRECCIÓN =========================
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BannerViewHolder {
        val binding = ItemBannerCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BannerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class BannerDiffCallback : DiffUtil.ItemCallback<Banner>() {
    override fun areItemsTheSame(oldItem: Banner, newItem: Banner): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Banner, newItem: Banner): Boolean {
        return oldItem == newItem
    }
}
