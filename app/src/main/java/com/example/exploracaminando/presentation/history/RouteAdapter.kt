package com.example.exploracaminando.presentation.history

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.exploracaminando.core.Utils
import com.example.exploracaminando.databinding.ItemRouteBinding
import com.example.exploracaminando.domain.model.SavedRoute

/**
 * Adaptador del historial. [onRouteClick] se invoca al tocar un elemento,
 * para que la Activity pueda abrir la vista previa de la captura.
 */
class RouteAdapter(
    private val onRouteClick: (SavedRoute) -> Unit
) : ListAdapter<SavedRoute, RouteAdapter.RouteViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val binding = ItemRouteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RouteViewHolder(binding, onRouteClick)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class RouteViewHolder(
        private val binding: ItemRouteBinding,
        private val onRouteClick: (SavedRoute) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(route: SavedRoute) {
            binding.tvDate.text = Utils.formatDate(route.timestampMillis)
            binding.tvDistanceItem.text = Utils.formatDistance(route.distanceMeters)
            Glide.with(binding.ivThumbnail.context)
                .load(Uri.parse(route.screenshotUri))
                .centerCrop()
                .into(binding.ivThumbnail)

            binding.root.setOnClickListener { onRouteClick(route) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<SavedRoute>() {
            override fun areItemsTheSame(oldItem: SavedRoute, newItem: SavedRoute) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: SavedRoute, newItem: SavedRoute) =
                oldItem == newItem
        }
    }
}
