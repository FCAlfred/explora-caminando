package com.example.exploracaminando.presentation.maps

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.exploracaminando.core.Utils
import com.example.exploracaminando.databinding.ItemSavedMapBinding
import com.example.exploracaminando.domain.model.SavedMap

class SavedMapAdapter(
    private val onClick: (SavedMap) -> Unit
) : ListAdapter<SavedMap, SavedMapAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemSavedMapBinding.inflate(LayoutInflater.from(parent.context), parent, false), onClick)

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class ViewHolder(
        private val binding: ItemSavedMapBinding,
        private val onClick: (SavedMap) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(map: SavedMap) {
            binding.tvMapName.text = map.name
            binding.tvMapDate.text = Utils.formatDate(map.timestampMillis)
            binding.tvMapDistance.text = Utils.formatDistance(map.distanceMeters)
            binding.root.setOnClickListener { onClick(map) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<SavedMap>() {
            override fun areItemsTheSame(a: SavedMap, b: SavedMap) = a.id == b.id
            override fun areContentsTheSame(a: SavedMap, b: SavedMap) = a == b
        }
    }
}
