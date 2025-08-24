package com.santiago.smithbetoficial.ui.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.santiago.smithbetoficial.R
import com.santiago.smithbetoficial.databinding.ItemCarouselImageBinding

class ImageCarouselAdapter(private val imageUrls: List<String>) :
    RecyclerView.Adapter<ImageCarouselAdapter.ImageViewHolder>() {

    /**
     * ViewHolder que contiene la vista de una sola imagen del carrusel.
     */
    inner class ImageViewHolder(private val binding: ItemCarouselImageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(imageUrl: String) {
            // Usamos la biblioteca Glide para cargar eficientemente la imagen desde la URL
            Glide.with(binding.root.context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_placeholder) // Opcional: una imagen mientras carga
                .error(R.drawable.ic_errror)       // Opcional: una imagen si ocurre un error
                .into(binding.carouselImageView)
        }
    }

    /**
     * Crea un nuevo ViewHolder cada vez que el RecyclerView lo necesita.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val binding = ItemCarouselImageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ImageViewHolder(binding)
    }

    /**
     * Vincula los datos (la URL de la imagen) con la vista en una posición específica.
     */
    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(imageUrls[position])
    }

    /**
     * Devuelve la cantidad total de imágenes que se mostrarán en el carrusel.
     */
    override fun getItemCount(): Int = imageUrls.size

}
