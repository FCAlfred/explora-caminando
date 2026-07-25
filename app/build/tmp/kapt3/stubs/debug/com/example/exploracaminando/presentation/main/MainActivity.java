package com.example.exploracaminando.presentation.main;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Lifecycle;
import com.example.exploracaminando.R;
import com.example.exploracaminando.core.Utils;
import com.example.exploracaminando.databinding.ActivityMainBinding;
import com.example.exploracaminando.domain.model.PointOfInterest;
import com.example.exploracaminando.domain.model.TrackingPoint;
import com.example.exploracaminando.domain.model.TrackingState;
import com.example.exploracaminando.presentation.history.HistoryActivity;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import dagger.hilt.android.AndroidEntryPoint;
import java.io.OutputStream;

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
@dagger.hilt.android.AndroidEntryPoint()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0090\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0011\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0007\u0018\u00002\u00020\u00012\u00020\u0002B\u0005\u00a2\u0006\u0002\u0010\u0003J\b\u0010\u001e\u001a\u00020\u001fH\u0002J\b\u0010 \u001a\u00020\u001fH\u0002J\u0016\u0010!\u001a\u00020\u001f2\f\u0010\"\u001a\b\u0012\u0004\u0012\u00020$0#H\u0002J\b\u0010%\u001a\u00020\u001fH\u0002J\b\u0010&\u001a\u00020\u001fH\u0002J\b\u0010\'\u001a\u00020\u000bH\u0002J\b\u0010(\u001a\u00020\u001fH\u0002J\b\u0010)\u001a\u00020\u001fH\u0002J\b\u0010*\u001a\u00020\u001fH\u0002J\u0012\u0010+\u001a\u00020\u001f2\b\u0010,\u001a\u0004\u0018\u00010-H\u0014J\b\u0010.\u001a\u00020\u001fH\u0002J\u0010\u0010/\u001a\u00020\u001f2\u0006\u00100\u001a\u00020\tH\u0016J\u0012\u00101\u001a\u0004\u0018\u0001022\u0006\u00103\u001a\u000204H\u0002J\b\u00105\u001a\u00020\u001fH\u0002J\u0010\u00106\u001a\u00020\u001f2\u0006\u00107\u001a\u000208H\u0002J\u0016\u00109\u001a\u00020\u001f2\f\u0010:\u001a\b\u0012\u0004\u0012\u00020;0#H\u0002J\u0010\u0010<\u001a\u00020\u001f2\u0006\u0010=\u001a\u00020\u0017H\u0002J\u0010\u0010>\u001a\u00020\u001f2\u0006\u0010=\u001a\u00020\u0017H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082.\u00a2\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u000bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u00100\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0013\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\u00150\u0014X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0018\u001a\u00020\u00198BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u001c\u0010\u001d\u001a\u0004\b\u001a\u0010\u001b\u00a8\u0006?"}, d2 = {"Lcom/example/exploracaminando/presentation/main/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "Lcom/google/android/gms/maps/OnMapReadyCallback;", "()V", "binding", "Lcom/example/exploracaminando/databinding/ActivityMainBinding;", "fusedLocationClient", "Lcom/google/android/gms/location/FusedLocationProviderClient;", "googleMap", "Lcom/google/android/gms/maps/GoogleMap;", "hasCenteredCamera", "", "isPlacingPoi", "poiMarkers", "", "", "Lcom/google/android/gms/maps/model/Marker;", "polyline", "Lcom/google/android/gms/maps/model/Polyline;", "requestPermissionLauncher", "Landroidx/activity/result/ActivityResultLauncher;", "", "uiState", "Lcom/example/exploracaminando/domain/model/TrackingState;", "viewModel", "Lcom/example/exploracaminando/presentation/main/MainViewModel;", "getViewModel", "()Lcom/example/exploracaminando/presentation/main/MainViewModel;", "viewModel$delegate", "Lkotlin/Lazy;", "captureSnapshotAndFinish", "", "centerCameraOnLastKnownLocation", "drawPolyline", "points", "", "Lcom/example/exploracaminando/domain/model/TrackingPoint;", "enterPlacementMode", "exitPlacementMode", "hasLocationPermission", "observeViewModel", "onAddPoiClicked", "onConfirmPoiClicked", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onLocationPermissionGranted", "onMapReady", "map", "saveBitmapToGallery", "Landroid/net/Uri;", "bitmap", "Landroid/graphics/Bitmap;", "setupButtons", "showNamePoiDialog", "location", "Lcom/google/android/gms/maps/model/LatLng;", "syncPoiMarkers", "pois", "Lcom/example/exploracaminando/domain/model/PointOfInterest;", "updateButtonsForState", "state", "updatePoiAddButtonForState", "app_debug"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity implements com.google.android.gms.maps.OnMapReadyCallback {
    private com.example.exploracaminando.databinding.ActivityMainBinding binding;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy viewModel$delegate = null;
    private com.google.android.gms.location.FusedLocationProviderClient fusedLocationClient;
    @org.jetbrains.annotations.Nullable()
    private com.google.android.gms.maps.GoogleMap googleMap;
    @org.jetbrains.annotations.Nullable()
    private com.google.android.gms.maps.model.Polyline polyline;
    private boolean hasCenteredCamera = false;
    
    /**
     * Reflejo local del último estado conocido, para decidir qué hacer al pulsar "Detener".
     */
    @org.jetbrains.annotations.NotNull()
    private com.example.exploracaminando.domain.model.TrackingState uiState = com.example.exploracaminando.domain.model.TrackingState.IDLE;
    
    /**
     * true mientras el usuario está posicionando el pin de un nuevo punto de interés.
     */
    private boolean isPlacingPoi = false;
    
    /**
     * Marcadores de puntos de interés actualmente dibujados en el mapa, por id.
     */
    @org.jetbrains.annotations.NotNull()
    private final java.util.Map<java.lang.String, com.google.android.gms.maps.model.Marker> poiMarkers = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.activity.result.ActivityResultLauncher<java.lang.String[]> requestPermissionLauncher = null;
    
    public MainActivity() {
        super();
    }
    
    private final com.example.exploracaminando.presentation.main.MainViewModel getViewModel() {
        return null;
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    @java.lang.Override()
    public void onMapReady(@org.jetbrains.annotations.NotNull()
    com.google.android.gms.maps.GoogleMap map) {
    }
    
    private final void onLocationPermissionGranted() {
    }
    
    private final void centerCameraOnLastKnownLocation() {
    }
    
    private final boolean hasLocationPermission() {
        return false;
    }
    
    private final void observeViewModel() {
    }
    
    private final void drawPolyline(java.util.List<com.example.exploracaminando.domain.model.TrackingPoint> points) {
    }
    
    private final void setupButtons() {
    }
    
    private final void updateButtonsForState(com.example.exploracaminando.domain.model.TrackingState state) {
    }
    
    /**
     * El botón "+" solo se habilita una vez que el usuario presionó "Inicio"
     * (estado distinto de IDLE). Si el recorrido vuelve a IDLE (p. ej. tras
     * "Reiniciar") se cancela cualquier colocación de pin en curso.
     */
    private final void updatePoiAddButtonForState(com.example.exploracaminando.domain.model.TrackingState state) {
    }
    
    /**
     * Clic en el botón "+": entra en modo colocación, o lo cancela si ya estaba activo (ahora es "X").
     */
    private final void onAddPoiClicked() {
    }
    
    private final void enterPlacementMode() {
    }
    
    private final void exitPlacementMode() {
    }
    
    /**
     * Clic en el botón ✓: pide el nombre del lugar y guarda el punto de interés en el centro del mapa.
     */
    private final void onConfirmPoiClicked() {
    }
    
    private final void showNamePoiDialog(com.google.android.gms.maps.model.LatLng location) {
    }
    
    /**
     * Agrega/quita marcadores del mapa para que reflejen exactamente la lista actual de POIs.
     */
    private final void syncPoiMarkers(java.util.List<com.example.exploracaminando.domain.model.PointOfInterest> pois) {
    }
    
    private final void captureSnapshotAndFinish() {
    }
    
    private final android.net.Uri saveBitmapToGallery(android.graphics.Bitmap bitmap) {
        return null;
    }
}