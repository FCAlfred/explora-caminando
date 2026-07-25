package com.example.exploracaminando.presentation.history

import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.exploracaminando.databinding.ActivityImagePreviewBinding

/**
 * Vista previa a pantalla completa de la captura de un recorrido guardado.
 * Se abre al tocar un elemento de la lista en HistoryActivity.
 *
 * No requiere inyección de dependencias (no consume ningún repositorio ni
 * caso de uso): solo recibe la URI de la imagen por Intent y la muestra.
 */
class ImagePreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImagePreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImagePreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val uriString = intent.getStringExtra(EXTRA_IMAGE_URI)
        if (uriString == null) {
            finish()
            return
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

    companion object {
        const val EXTRA_IMAGE_URI = "extra_image_uri"
    }
}
