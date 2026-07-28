package com.example.exploracaminando.presentation.maps

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.exploracaminando.databinding.ActivityMapHistoryBinding
import com.example.exploracaminando.domain.model.SavedMap
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MapHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapHistoryBinding
    private val viewModel: MapHistoryViewModel by viewModels()
    private lateinit var adapter: SavedMapAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        adapter = SavedMapAdapter { map -> openDetail(map) }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.maps.collect { maps ->
                    adapter.submitList(maps)
                    binding.tvEmpty.visibility = if (maps.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun openDetail(map: SavedMap) {
        startActivity(
            Intent(this, SavedMapDetailActivity::class.java)
                .putExtra(SavedMapDetailActivity.EXTRA_MAP_ID, map.id)
        )
    }
}
