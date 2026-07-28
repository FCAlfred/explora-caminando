package com.example.exploracaminando.presentation.maps

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.exploracaminando.R
import com.example.exploracaminando.core.Utils
import com.example.exploracaminando.databinding.ActivitySavedMapDetailBinding
import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.SavedMap
import com.example.exploracaminando.presentation.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import androidx.core.net.toUri

@AndroidEntryPoint
class SavedMapDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySavedMapDetailBinding
    private val viewModel: SavedMapDetailViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedMapDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val mapId = intent.getLongExtra(EXTRA_MAP_ID, -1L)
        if (mapId == -1L) { finish(); return }

        viewModel.loadMap(mapId)

        binding.btnDeleteMap.setOnClickListener { showDeleteDialog(mapId) }

        binding.btnLoadMap.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_SAVED_MAP_ID, mapId)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.map.collect { it?.let { map -> bindMap(map) } } }
                launch { viewModel.deleted.collect { finish() } }
            }
        }
    }

    private fun bindMap(map: SavedMap) {
        binding.tvDetailName.text = map.name
        binding.tvDetailDate.text = Utils.formatDate(map.timestampMillis)
        binding.tvDetailDistance.text = Utils.formatDistance(map.distanceMeters)
        if (map.pointsOfInterest.isEmpty()) {
            binding.tvPoisList.text = getString(R.string.map_detail_no_pois)
            binding.tvPoisList.movementMethod = null
        } else {
            binding.tvPoisList.text = buildPoisSpannable(map.pointsOfInterest)
            binding.tvPoisList.movementMethod = LinkMovementMethod.getInstance()
        }
    }

    private fun buildPoisSpannable(pois: List<PointOfInterest>): SpannableStringBuilder {
        val sb = SpannableStringBuilder()
        val linkLabel = getString(R.string.poi_how_to_get_there)
        pois.forEachIndexed { index, poi ->
            sb.append("• ${poi.name}  ")
            val linkStart = sb.length
            sb.append(linkLabel)
            sb.setSpan(
                object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        val uri =
                            "geo:${poi.latitude},${poi.longitude}?q=${poi.latitude},${poi.longitude}(${
                                Uri.encode(poi.name)
                            })".toUri()
                        val mapsIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                            setPackage("com.google.android.apps.maps")
                        }
                        if (mapsIntent.resolveActivity(packageManager) != null) {
                            startActivity(mapsIntent)
                        } else {
                            val browserUri =
                                "https://maps.google.com/maps?q=${poi.latitude},${poi.longitude}".toUri()
                            startActivity(Intent(Intent.ACTION_VIEW, browserUri))
                        }
                    }
                },
                linkStart, sb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            if (index < pois.size - 1) sb.append("\n")
        }
        return sb
    }

    private fun showDeleteDialog(mapId: Long) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_map_dialog_title)
            .setMessage(R.string.delete_map_dialog_message)
            .setNegativeButton(R.string.delete_cancel) { d, _ -> d.dismiss() }
            .setPositiveButton(R.string.delete_confirm) { _, _ -> viewModel.deleteMap(mapId) }
            .setCancelable(true)
            .show()
    }

    companion object {
        const val EXTRA_MAP_ID = "extra_map_id"
    }
}
