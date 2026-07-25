package com.example.exploracaminando.service;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import com.example.exploracaminando.R;
import com.example.exploracaminando.data.location.TrackingRepositoryImpl;
import com.example.exploracaminando.domain.model.TrackingPoint;
import com.example.exploracaminando.presentation.main.MainActivity;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import dagger.hilt.android.AndroidEntryPoint;
import javax.inject.Inject;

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
@dagger.hilt.android.AndroidEntryPoint()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0006\b\u0007\u0018\u0000 \u001d2\u00020\u0001:\u0001\u001dB\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\r\u001a\u00020\u000eH\u0002J\b\u0010\u000f\u001a\u00020\u0010H\u0002J\u0014\u0010\u0011\u001a\u0004\u0018\u00010\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J\b\u0010\u0015\u001a\u00020\u0010H\u0016J\b\u0010\u0016\u001a\u00020\u0010H\u0016J\"\u0010\u0017\u001a\u00020\u00182\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0019\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0018H\u0016J\b\u0010\u001b\u001a\u00020\u0010H\u0002J\b\u0010\u001c\u001a\u00020\u0010H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001e\u0010\u0007\u001a\u00020\b8\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\t\u0010\n\"\u0004\b\u000b\u0010\f\u00a8\u0006\u001e"}, d2 = {"Lcom/example/exploracaminando/service/TrackingForegroundService;", "Landroid/app/Service;", "()V", "fusedLocationClient", "Lcom/google/android/gms/location/FusedLocationProviderClient;", "locationCallback", "Lcom/google/android/gms/location/LocationCallback;", "repository", "Lcom/example/exploracaminando/data/location/TrackingRepositoryImpl;", "getRepository", "()Lcom/example/exploracaminando/data/location/TrackingRepositoryImpl;", "setRepository", "(Lcom/example/exploracaminando/data/location/TrackingRepositoryImpl;)V", "buildNotification", "Landroid/app/Notification;", "createNotificationChannel", "", "onBind", "Landroid/os/IBinder;", "intent", "Landroid/content/Intent;", "onCreate", "onDestroy", "onStartCommand", "", "flags", "startId", "startLocationUpdates", "stopLocationUpdates", "Companion", "app_debug"})
public final class TrackingForegroundService extends android.app.Service {
    @javax.inject.Inject()
    public com.example.exploracaminando.data.location.TrackingRepositoryImpl repository;
    private com.google.android.gms.location.FusedLocationProviderClient fusedLocationClient;
    @org.jetbrains.annotations.Nullable()
    private com.google.android.gms.location.LocationCallback locationCallback;
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACTION_START = "com.example.exploracaminando.action.START_TRACKING";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACTION_STOP = "com.example.exploracaminando.action.STOP_TRACKING";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String CHANNEL_ID = "tracking_channel";
    private static final int NOTIFICATION_ID = 1001;
    @org.jetbrains.annotations.NotNull()
    public static final com.example.exploracaminando.service.TrackingForegroundService.Companion Companion = null;
    
    public TrackingForegroundService() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.exploracaminando.data.location.TrackingRepositoryImpl getRepository() {
        return null;
    }
    
    public final void setRepository(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.data.location.TrackingRepositoryImpl p0) {
    }
    
    @java.lang.Override()
    public void onCreate() {
    }
    
    @java.lang.Override()
    public int onStartCommand(@org.jetbrains.annotations.Nullable()
    android.content.Intent intent, int flags, int startId) {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public android.os.IBinder onBind(@org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
        return null;
    }
    
    @java.lang.Override()
    public void onDestroy() {
    }
    
    private final void startLocationUpdates() {
    }
    
    private final void stopLocationUpdates() {
    }
    
    private final android.app.Notification buildNotification() {
        return null;
    }
    
    private final void createNotificationChannel() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\t"}, d2 = {"Lcom/example/exploracaminando/service/TrackingForegroundService$Companion;", "", "()V", "ACTION_START", "", "ACTION_STOP", "CHANNEL_ID", "NOTIFICATION_ID", "", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}