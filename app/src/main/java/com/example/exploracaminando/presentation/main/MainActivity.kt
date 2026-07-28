package com.example.exploracaminando.presentation.main

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.exploracaminando.R
import com.example.exploracaminando.core.Utils
import com.example.exploracaminando.databinding.ActivityMainBinding
import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.TrackingPoint
import com.example.exploracaminando.domain.model.TrackingState
import com.example.exploracaminando.presentation.history.HistoryActivity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.OutputStream

/**
 * Capa de presentación (View en MVVM). No contiene lógica de negocio:
 * solo dibuja lo que el ViewModel expone y traduce clics de botones en
 * llamadas al ViewModel. La única lógica "propia" de la Activity es la
 * que requiere obligatoriamente el framework de Android (GoogleMap,
 * permisos en tiempo de ejecución, captura de pantalla del mapa, diálogo
 * para nombrar un punto de interés).
 *
 * @AndroidEntryPoint permite que Hilt provea el MainViewModel vía
 * `by viewModels()`, sin necesidad de una Factory manual.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var googleMap: GoogleMap? = null
    private var polyline: Polyline? = null
    private var hasCenteredCamera = false

    /** Reflejo local del último estado conocido, para decidir qué hacer al pulsar "Detener". */
    private var uiState: TrackingState = TrackingState.IDLE

    /** true mientras el usuario está posicionando el pin de un nuevo punto de interés. */
    private var isPlacingPoi = false

    /** Marcadores de puntos de interés actualmente dibujados en el mapa, por id. */
    private val poiMarkers = mutableMapOf<String, Marker>()

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
            val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) {
                onLocationPermissionGranted()
            } else {
                Toast.makeText(this, R.string.permission_required, Toast.LENGTH_LONG).show()
            }
        }

    companion object {
        const val EXTRA_SAVED_MAP_ID = "extra_saved_map_id"

        /** Margen (en píxeles) que deja la cámara alrededor del recorrido al encuadrarlo. */
        private const val BOUNDS_PADDING_PX = 150
        /**
         * Tiempo mínimo (ms) entre el movimiento de cámara y map.snapshot().
         * El hilo GL del Maps SDK sube las texturas de los bitmaps personalizados
         * de forma asíncrona; sin esta espera, snapshot() puede capturar un frame
         * donde algunos marcadores aún no han sido renderizados.
         */
        private const val SNAPSHOT_RENDER_DELAY_MS = 200L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        setupButtons()
        observeViewModel()

        val savedMapId = intent.getLongExtra(EXTRA_SAVED_MAP_ID, -1L)
        if (savedMapId != -1L) viewModel.preloadMap(savedMapId)
    }

    // FLAG_ACTIVITY_CLEAR_TOP | SINGLE_TOP reuses this instance and delivers
    // the new intent here instead of calling onCreate again.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val savedMapId = intent.getLongExtra(EXTRA_SAVED_MAP_ID, -1L)
        if (savedMapId != -1L) viewModel.preloadMap(savedMapId)
    }

    // ---------------------------------------------------------------
    // Mapa y permisos
    // ---------------------------------------------------------------

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isMyLocationButtonEnabled = true

        // El SDK de Google Maps no expone un long-click para marcadores
        // (solo click y drag), así que el borrado de un punto de interés se
        // dispara al tocar su marcador.
        map.setOnMarkerClickListener { marker ->
            val poiId = poiMarkers.entries.find { it.value == marker }?.key
            if (poiId != null) showDeletePoiDialog(poiId)
            true
        }

        if (hasLocationPermission()) {
            onLocationPermissionGranted()
        } else {
            val permissions = mutableListOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            requestPermissionLauncher.launch(permissions.toTypedArray())
        }
    }

    private fun onLocationPermissionGranted() {
        googleMap?.isMyLocationEnabled = true
        centerCameraOnLastKnownLocation()
    }

    private fun centerCameraOnLastKnownLocation() {
        if (!hasLocationPermission() || hasCenteredCamera) return
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                googleMap?.moveCamera(
                    // Esta es la línea que controla el zoom inicial del mapa.
                    // En Google Maps cada nivel de zoom duplica el acercamiento respecto
                    // al anterior (es una escala logarítmica), así que subir de 18f a 19f
                    // equivale a un "zoom x2" real sobre el nivel anterior.
                    CameraUpdateFactory.newLatLngZoom(LatLng(location.latitude, location.longitude), 16f)
                )
                hasCenteredCamera = true
            }
        }
    }

    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // ---------------------------------------------------------------
    // Observación del ViewModel (StateFlow -> UI)
    // ---------------------------------------------------------------

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        uiState = state
                        updateButtonsForState(state)
                        updatePoiAddButtonForState(state)
                    }
                }
                launch {
                    viewModel.points.collect { points -> drawPolyline(points) }
                }
                launch {
                    viewModel.distanceMeters.collect { meters ->
                        binding.tvDistance.text = Utils.formatDistance(meters)
                    }
                }
                launch {
                    viewModel.pointsOfInterest.collect { pois -> syncPoiMarkers(pois) }
                }
            }
        }
    }

    private fun drawPolyline(points: List<TrackingPoint>) {
        val latLngs = points.map { LatLng(it.latitude, it.longitude) }
        if (polyline == null && latLngs.isNotEmpty()) {
            polyline = googleMap?.addPolyline(
                PolylineOptions()
                    .color(ContextCompat.getColor(this, R.color.trail_blue))
                    .width(14f)
            )
        }
        polyline?.points = latLngs
        if (latLngs.isEmpty()) {
            polyline?.remove()
            polyline = null
        }
    }

    // ---------------------------------------------------------------
    // Botones de control (Inicio/Continuar y Detener/Reiniciar)
    // ---------------------------------------------------------------

    private fun setupButtons() {
        binding.btnStart.setOnClickListener { viewModel.onStartClicked() }

        binding.btnStop.setOnClickListener {
            when (uiState) {
                TrackingState.TRACKING -> viewModel.onPauseClicked()
                TrackingState.PAUSED -> showSaveMapDialog()
                TrackingState.IDLE -> Unit
            }
        }

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        binding.btnMapHistory.setOnClickListener {
            startActivity(Intent(this, com.example.exploracaminando.presentation.maps.MapHistoryActivity::class.java))
        }

        binding.btnAddPoi.setOnClickListener { onAddPoiClicked() }
        binding.btnConfirmPoi.setOnClickListener { onConfirmPoiClicked() }
    }

    private fun updateButtonsForState(state: TrackingState) {
        when (state) {
            TrackingState.IDLE -> {
                binding.btnStart.text = getString(R.string.btn_inicio)
                binding.btnStart.isEnabled = true
                binding.btnStop.text = getString(R.string.btn_detener)
                binding.btnStop.isEnabled = false
                binding.btnStop.backgroundTintList =
                    ContextCompat.getColorStateList(this, R.color.poi_gray)
            }
            TrackingState.TRACKING -> {
                binding.btnStart.text = getString(R.string.btn_caminando)
                binding.btnStart.isEnabled = false
                binding.btnStop.text = getString(R.string.btn_detener)
                binding.btnStop.isEnabled = true
                binding.btnStop.backgroundTintList =
                    ContextCompat.getColorStateList(this, R.color.stop_red)
            }
            TrackingState.PAUSED -> {
                binding.btnStart.text = getString(R.string.btn_continuar)
                binding.btnStart.isEnabled = true
                binding.btnStop.text = getString(R.string.btn_reiniciar)
                binding.btnStop.isEnabled = true
                binding.btnStop.backgroundTintList =
                    ContextCompat.getColorStateList(this, R.color.stop_red)
            }
        }
    }

    // ---------------------------------------------------------------
    // Puntos de Interés
    // ---------------------------------------------------------------

    /**
     * El botón "+" solo se habilita una vez que el usuario presionó "Inicio"
     * (estado distinto de IDLE). Si el recorrido vuelve a IDLE (p. ej. tras
     * "Reiniciar") se cancela cualquier colocación de pin en curso.
     */
    private fun updatePoiAddButtonForState(state: TrackingState) {
        if (state == TrackingState.IDLE) {
            if (isPlacingPoi) exitPlacementMode()
            binding.btnAddPoi.isEnabled = false
            binding.btnAddPoi.backgroundTintList =
                ContextCompat.getColorStateList(this, R.color.poi_gray)
            binding.btnAddPoi.setImageResource(R.drawable.ic_plus)
        } else {
            binding.btnAddPoi.isEnabled = true
            if (!isPlacingPoi) {
                binding.btnAddPoi.backgroundTintList =
                    ContextCompat.getColorStateList(this, R.color.poi_green)
                binding.btnAddPoi.setImageResource(R.drawable.ic_plus)
            }
        }
    }

    /** Clic en el botón "+": entra en modo colocación, o lo cancela si ya estaba activo (ahora es "X"). */
    private fun onAddPoiClicked() {
        if (uiState == TrackingState.IDLE) return

        if (isPlacingPoi) {
            exitPlacementMode()
        } else {
            enterPlacementMode()
        }
    }

    private fun enterPlacementMode() {
        isPlacingPoi = true
        binding.ivPinOverlay.visibility = View.VISIBLE
        binding.btnConfirmPoi.visibility = View.VISIBLE
        // El botón "+" pasa a rojo con ícono de "X" para poder cancelar la acción.
        binding.btnAddPoi.backgroundTintList = ContextCompat.getColorStateList(this, R.color.stop_red)
        binding.btnAddPoi.setImageResource(R.drawable.ic_close)
    }

    private fun exitPlacementMode() {
        isPlacingPoi = false
        binding.ivPinOverlay.visibility = View.GONE
        binding.btnConfirmPoi.visibility = View.GONE
        val isSessionActive = uiState != TrackingState.IDLE
        binding.btnAddPoi.backgroundTintList = ContextCompat.getColorStateList(
            this, if (isSessionActive) R.color.poi_green else R.color.poi_gray
        )
        binding.btnAddPoi.setImageResource(R.drawable.ic_plus)
    }

    /** Clic en el botón ✓: pide el nombre del lugar y guarda el punto de interés en el centro del mapa. */
    private fun onConfirmPoiClicked() {
        val map = googleMap ?: return
        val target = map.cameraPosition.target
        showNamePoiDialog(target)
    }

    private fun showNamePoiDialog(location: LatLng) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            hint = getString(R.string.poi_dialog_hint)
            setPadding(48, 32, 48, 16)
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.poi_dialog_title)
            .setView(input)
            .setPositiveButton(R.string.poi_save) { dialog, _ ->
                val name = input.text.toString().trim().ifEmpty {
                    getString(R.string.poi_dialog_default_name)
                }
                viewModel.onAddPointOfInterest(name, location.latitude, location.longitude)
                Toast.makeText(this, R.string.poi_added, Toast.LENGTH_SHORT).show()
                exitPlacementMode()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.poi_cancel) { dialog, _ -> dialog.dismiss() }
            .setCancelable(true)
            .show()
    }

    /** Agrega/quita marcadores del mapa para que reflejen exactamente la lista actual de POIs. */
    private fun syncPoiMarkers(pois: List<PointOfInterest>) {
        val map = googleMap ?: return
        val currentIds = pois.map { it.id }.toSet()

        // Quita del mapa los marcadores de POIs que ya no existen (p. ej. tras "Reiniciar").
        val iterator = poiMarkers.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key !in currentIds) {
                entry.value.remove()
                iterator.remove()
            }
        }

        // El nombre va "horneado" en el bitmap del ícono para que todos los marcadores
        // muestren su etiqueta simultáneamente (sin depender de InfoWindow).
        pois.forEach { poi ->
            if (!poiMarkers.containsKey(poi.id)) {
                val marker = map.addMarker(
                    MarkerOptions()
                        .position(LatLng(poi.latitude, poi.longitude))
                        .title(poi.name)
                        .icon(createLabeledMarkerBitmap(poi.name))
                        .anchor(0.5f, 1.0f)
                )
                if (marker != null) {
                    poiMarkers[poi.id] = marker
                }
            }
        }
    }

    // ---------------------------------------------------------------
    // "Reiniciar": captura de mapa (única tarea que debe vivir en la View)
    // ---------------------------------------------------------------

    /**
     * Muestra el diálogo para nombrar el mapa antes de guardarlo, con el mismo
     * estilo de AlertDialog.Builder que el diálogo de puntos de interés.
     */
    private fun showSaveMapDialog() {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            hint = getString(R.string.save_map_dialog_hint)
            setText(viewModel.loadedMapName ?: getString(R.string.save_map_dialog_default))
            setPadding(48, 32, 48, 16)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.save_map_dialog_title)
            .setView(input)
            .setNegativeButton(R.string.poi_cancel) { d, _ -> d.dismiss() }
            .setPositiveButton(R.string.save_map_dialog_confirm) { _, _ ->
                val name = input.text.toString().trim().ifEmpty {
                    getString(R.string.save_map_dialog_default)
                }
                captureSnapshotAndFinish(name)
            }
            .setCancelable(true)
            .show()
    }

    private fun showDeletePoiDialog(poiId: String) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_poi_title)
            .setMessage(R.string.delete_poi_message)
            .setNegativeButton(R.string.poi_cancel) { d, _ -> d.dismiss() }
            .setPositiveButton(R.string.delete_confirm) { _, _ ->
                viewModel.onRemovePointOfInterest(poiId)
            }
            .setCancelable(true)
            .show()
    }

    private fun captureSnapshotAndFinish(mapName: String) {
        val map = googleMap ?: return

        // Antes de capturar, ajusta la cámara para que se vea el recorrido
        // completo (todo el trazo morado) y todos los puntos de interés.
        val bounds = buildRouteBounds()
        if (bounds != null) {
            // newLatLngBounds mueve la cámara, pero el mapa necesita un instante
            // para redibujar el nuevo encuadre. Por eso no se llama a snapshot()
            // inmediatamente: se espera a que la cámara quede "idle" (detenida)
            // y recién ahí se toma la captura.
            map.setOnCameraIdleListener {
                map.setOnCameraIdleListener(null) // evita que se dispare más de una vez
                takeSnapshotAndSave(mapName)
            }
            map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, BOUNDS_PADDING_PX))
        } else {
            // No hay suficientes puntos para calcular un encuadre (por ejemplo,
            // el usuario no llegó a caminar ni a colocar puntos de interés):
            // se captura la vista actual, igual que antes.
            takeSnapshotAndSave(mapName)
        }
    }

    /**
     * Calcula los límites geográficos (LatLngBounds) que abarcan TODO el trazo
     * del recorrido (los puntos de la polyline) y TODOS los puntos de interés
     * colocados, para poder encuadrarlos por completo en la cámara.
     * Devuelve null si no hay al menos 2 puntos (nada que encuadrar).
     */
    private fun buildRouteBounds(): LatLngBounds? {
        val routePoints = polyline?.points ?: emptyList()
        val poiPositions = poiMarkers.values.map { it.position }
        val allPoints = routePoints + poiPositions

        if (allPoints.size < 2) return null

        val builder = LatLngBounds.Builder()
        allPoints.forEach { builder.include(it) }
        return builder.build()
    }

    private fun takeSnapshotAndSave(mapName: String) {
        val map = googleMap ?: return
        // Espera a que el hilo GL termine de renderizar los bitmaps de los marcadores
        // en el nuevo viewport antes de capturar. Sin este delay, snapshot() puede
        // capturar un frame donde las texturas de los marcadores aún no están en la GPU.
        binding.root.postDelayed({
            map.snapshot { bitmap ->
                if (bitmap != null) {
                    val uri = saveBitmapToGallery(bitmap)
                    if (uri != null) {
                        viewModel.finishRoute(uri.toString(), mapName)
                        Toast.makeText(this, R.string.route_saved, Toast.LENGTH_SHORT).show()
                        return@snapshot
                    }
                }
                Toast.makeText(this, R.string.route_save_error, Toast.LENGTH_SHORT).show()
            }
        }, SNAPSHOT_RENDER_DELAY_MS)
    }


    /**
     * Crea un BitmapDescriptor con el nombre del POI "horneado" en el ícono.
     * El resultado es una etiqueta blanca con borde verde y una punta hacia abajo
     * que actúa como pin; todos los marcadores pueden mostrarse simultáneamente
     * porque no dependen del InfoWindow (que es singleton en Google Maps).
     */
    private fun createLabeledMarkerBitmap(name: String): BitmapDescriptor {
        val density = resources.displayMetrics.density
        val label = if (name.length > 22) "${name.take(20)}…" else name

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#212121")
            textSize = 12f * density
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        val textBounds = Rect()
        textPaint.getTextBounds(label, 0, label.length, textBounds)

        val padH = 10f * density
        val padV = 6f * density
        val labelW = textBounds.width() + padH * 2f
        val labelH = textBounds.height() + padV * 2f
        val cornerRadius = labelH / 2f
        val tipH = 8f * density
        val tipW = 10f * density

        val bitmapW = (labelW + 2f).toInt()
        val bitmapH = (labelH + tipH + 2f).toInt()
        val bitmap = Bitmap.createBitmap(bitmapW, bitmapH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = bitmapW / 2f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F57F17")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f * density
        }
        val tipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F57F17")
        }

        val labelRect = RectF(cx - labelW / 2f, 1f, cx + labelW / 2f, 1f + labelH)
        canvas.drawRoundRect(labelRect, cornerRadius, cornerRadius, bgPaint)
        canvas.drawRoundRect(labelRect, cornerRadius, cornerRadius, borderPaint)

        // Punta tipo teardrop que actúa de pin
        val tipPath = Path().apply {
            moveTo(cx - tipW / 2f, labelRect.bottom)
            lineTo(cx + tipW / 2f, labelRect.bottom)
            lineTo(cx, labelRect.bottom + tipH)
            close()
        }
        canvas.drawPath(tipPath, tipPaint)

        canvas.drawText(label, cx, labelRect.top + padV + textBounds.height(), textPaint)

        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    private fun saveBitmapToGallery(bitmap: Bitmap): Uri? {
        val filename = "recorrido_${System.currentTimeMillis()}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ExploraCaminando")
            }
        }

        val resolver = contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null

        var outputStream: OutputStream? = null
        return try {
            outputStream = resolver.openOutputStream(uri)
            outputStream?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            uri
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            outputStream?.close()
        }
    }
}
