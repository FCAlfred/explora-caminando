package com.example.exploracaminando.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.example.exploracaminando.R
import com.example.exploracaminando.data.location.TrackingRepositoryImpl
import com.example.exploracaminando.domain.model.TrackingPoint
import com.example.exploracaminando.presentation.main.MainActivity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Servicio en primer plano encargado de mantener la suscripción al GPS viva
 * mientras dura un recorrido (desde "Inicio" hasta "Reiniciar"), incluso si
 * la app pasa a segundo plano o la pantalla se apaga.
 *
 * Al ser un foreground service con notificación persistente, Android no
 * necesita el permiso ACCESS_BACKGROUND_LOCATION para seguir entregando
 * actualizaciones: basta con el permiso de ubicación normal (fina/aproximada)
 * ya otorgado, siempre que el servicio se inicie mientras la app está en
 * primer plano (que es justo cuando el usuario presiona "Inicio").
 *
 * @AndroidEntryPoint habilita la inyección de campo (los Services no
 * soportan @Inject en el constructor, ya que Android los instancia por
 * reflexión). [repository] se inyecta como el tipo concreto
 * TrackingRepositoryImpl -porque necesitamos su método onLocationUpdate(),
 * que no forma parte de la interfaz de dominio- pero al estar marcado
 * @Singleton en el módulo de Hilt, es la MISMA instancia que observa el
 * MainViewModel a través de LocationTrackingRepository.
 */
@AndroidEntryPoint
class TrackingForegroundService : Service() {

    @Inject
    lateinit var repository: TrackingRepositoryImpl

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startForeground(NOTIFICATION_ID, buildNotification())
                startLocationUpdates()
            }
            ACTION_STOP -> {
                stopLocationUpdates()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopLocationUpdates()
        super.onDestroy()
    }

    // ---------------------------------------------------------------
    // Ubicación
    // ---------------------------------------------------------------

    private fun startLocationUpdates() {
        val hasPermission = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            stopSelf()
            return
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
            .setMinUpdateIntervalMillis(2000L)
            .setMinUpdateDistanceMeters(3f) // filtra ruido de GPS mientras se camina
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                repository.onLocationUpdate(
                    TrackingPoint(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        timestampMillis = System.currentTimeMillis()
                    )
                )
            }
        }
        locationCallback = callback
        fusedLocationClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
    }

    private fun stopLocationUpdates() {
        locationCallback?.let { fusedLocationClient.removeLocationUpdates(it) }
        locationCallback = null
    }

    // ---------------------------------------------------------------
    // Notificación (obligatoria para un foreground service)
    // ---------------------------------------------------------------

    private fun buildNotification(): Notification {
        val contentIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_tracking_text))
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .setContentIntent(contentIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_START = "com.example.exploracaminando.action.START_TRACKING"
        const val ACTION_STOP = "com.example.exploracaminando.action.STOP_TRACKING"
        private const val CHANNEL_ID = "tracking_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
