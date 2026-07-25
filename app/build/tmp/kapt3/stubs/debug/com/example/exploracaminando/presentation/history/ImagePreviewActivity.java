package com.example.exploracaminando.presentation.history;

import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.exploracaminando.databinding.ActivityImagePreviewBinding;

/**
 * Vista previa a pantalla completa de la captura de un recorrido guardado.
 * Se abre al tocar un elemento de la lista en HistoryActivity.
 *
 * No requiere inyección de dependencias (no consume ningún repositorio ni
 * caso de uso): solo recibe la URI de la imagen por Intent y la muestra.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u0000 \t2\u00020\u0001:\u0001\tB\u0005\u00a2\u0006\u0002\u0010\u0002J\u0012\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0014R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006\n"}, d2 = {"Lcom/example/exploracaminando/presentation/history/ImagePreviewActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/example/exploracaminando/databinding/ActivityImagePreviewBinding;", "onCreate", "", "savedInstanceState", "Landroid/os/Bundle;", "Companion", "app_debug"})
public final class ImagePreviewActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.example.exploracaminando.databinding.ActivityImagePreviewBinding binding;
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String EXTRA_IMAGE_URI = "extra_image_uri";
    @org.jetbrains.annotations.NotNull()
    public static final com.example.exploracaminando.presentation.history.ImagePreviewActivity.Companion Companion = null;
    
    public ImagePreviewActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0005"}, d2 = {"Lcom/example/exploracaminando/presentation/history/ImagePreviewActivity$Companion;", "", "()V", "EXTRA_IMAGE_URI", "", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}