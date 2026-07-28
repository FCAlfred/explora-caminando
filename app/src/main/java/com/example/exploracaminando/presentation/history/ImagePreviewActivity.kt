package com.example.exploracaminando.presentation.history

import android.net.Uri
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.exploracaminando.R
import com.example.exploracaminando.databinding.ActivityImagePreviewBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ImagePreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImagePreviewBinding
    private val viewModel: ImagePreviewViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImagePreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val uriString = intent.getStringExtra(EXTRA_IMAGE_URI)
        val routeId = intent.getLongExtra(EXTRA_ROUTE_ID, -1L)

        if (uriString == null || routeId == -1L) {
            finish()
            return
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmationDialog(routeId, uriString)
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.routeDeleted.collect { finish() }
            }
        }

        Glide.with(this)
            .load(Uri.parse(uriString))
            .listener(object : RequestListener<android.graphics.drawable.Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<android.graphics.drawable.Drawable>,
                    isFirstResource: Boolean
                ): Boolean {
                    binding.progressBar.visibility = android.view.View.GONE
                    return false
                }

                override fun onResourceReady(
                    resource: android.graphics.drawable.Drawable,
                    model: Any,
                    target: Target<android.graphics.drawable.Drawable>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    binding.progressBar.visibility = android.view.View.GONE
                    return false
                }
            })
            .into(binding.ivPreview)
    }

    private fun showDeleteConfirmationDialog(routeId: Long, screenshotUri: String) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_dialog_title)
            .setMessage(R.string.delete_dialog_message)
            .setNegativeButton(R.string.delete_cancel) { dialog, _ -> dialog.dismiss() }
            .setPositiveButton(R.string.delete_confirm) { _, _ ->
                viewModel.deleteRoute(routeId, screenshotUri)
            }
            .setCancelable(true)
            .show()
    }

    companion object {
        const val EXTRA_IMAGE_URI = "extra_image_uri"
        const val EXTRA_ROUTE_ID = "extra_route_id"
    }
}
