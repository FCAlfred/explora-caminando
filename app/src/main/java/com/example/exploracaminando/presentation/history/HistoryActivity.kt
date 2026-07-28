package com.example.exploracaminando.presentation.history

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.exploracaminando.databinding.ActivityHistoryBinding
import com.example.exploracaminando.domain.model.SavedRoute
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Solo UI (View en MVVM): observa HistoryViewModel y delega la navegación.
 * @AndroidEntryPoint permite que Hilt provea el HistoryViewModel vía
 * `by viewModels()`, sin necesidad de una Factory manual.
 */
@AndroidEntryPoint
class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val viewModel: HistoryViewModel by viewModels()
    private lateinit var adapter: RouteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        adapter = RouteAdapter { route -> openPreview(route) }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.routes.collect { routes ->
                    adapter.submitList(routes)
                    binding.tvEmpty.visibility = if (routes.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun openPreview(route: SavedRoute) {
        val intent = Intent(this, ImagePreviewActivity::class.java)
            .putExtra(ImagePreviewActivity.EXTRA_IMAGE_URI, route.screenshotUri)
            .putExtra(ImagePreviewActivity.EXTRA_ROUTE_ID, route.id)
        startActivity(intent)
    }
}
