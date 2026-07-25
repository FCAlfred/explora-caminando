# Explora Caminando

App Android nativa (Kotlin) para explorar tianguis, plazas y mercados a pie sin repetir
calles. Traza en morado el camino recorrido sobre Google Maps, muestra la distancia
recorrida en tiempo real, guarda cada recorrido en un historial local, **y sigue
rastreando y pintando el camino aunque la app pase a segundo plano.**

## Funcionalidad

- Mapa de Google Maps con tu ubicación en tiempo real.
- **Inicio**: comienza a pintar de morado las calles que recorres caminando.
- **Detener**: pausa el pintado (la ubicación se sigue actualizando en vivo).
  - El botón "Inicio" cambia a **Continuar** y "Detener" cambia a **Reiniciar**.
- **Continuar**: reanuda el pintado morado y los botones regresan a "Inicio" / "Detener".
- **Reiniciar**: toma una captura del mapa con el trazo, la guarda en la galería y en el
  **historial** (fecha, distancia, miniatura), limpia el mapa y reinicia la distancia a 0.
- **Distancia recorrida**: contador en la parte superior central, en metros (`320 m`) o
  kilómetros (`1.42 km`) según corresponda.
- **Historial**: botón flotante (ícono de reloj) muestra la lista de recorridos guardados.
  Al tocar un recorrido, se abre una **vista previa a pantalla completa** de su captura.
- **Puntos de Interés**: botón "+" verde a la derecha (centrado verticalmente, gris y
  deshabilitado hasta presionar "Inicio") para marcar lugares sobre el mapa mientras
  caminas. Al presionarlo aparece un pin fijo al centro del mapa (se posiciona
  arrastrando el mapa) y un botón de confirmación (✓); el "+" cambia a "X" roja para
  cancelar. Al confirmar, se pide un nombre y se guarda el punto (Toast "Ubicación
  añadida"). Tocar un punto en el mapa muestra su nombre. Al "Reiniciar", la captura
  incluye los puntos de interés con sus nombres visibles antes de limpiar el mapa.
- **Rastreo en segundo plano**: un `Foreground Service` mantiene la suscripción al GPS y
  sigue agregando puntos al trazo aunque bloquees la pantalla o cambies de app, desde que
  presionas "Inicio" hasta que presionas "Reiniciar".

## Arquitectura: Clean Architecture + MVVM

El proyecto está organizado en 3 capas con dependencias apuntando siempre "hacia adentro"
(presentation y data dependen de domain; domain no depende de nada de Android):

```
com.example.exploracaminando
│
├── domain/                        ← Capa de dominio (Kotlin puro, sin Android)
│   ├── model/                     Modelos de negocio: TrackingPoint, TrackingState, SavedRoute
│   ├── repository/                Interfaces (contratos): LocationTrackingRepository, RouteHistoryRepository
│   ├── usecase/                   Un caso de uso = una acción de negocio:
│   │                              StartTrackingUseCase, PauseTrackingUseCase, ResumeTrackingUseCase,
│   │                              SaveRouteUseCase, ObserveRouteHistoryUseCase
│   └── util/                      GeoUtils (distancia Haversine, sin depender de android.location)
│
├── data/                          ← Capa de datos (implementaciones concretas)
│   ├── local/db/                  Room: RouteEntity, RouteDao, AppDatabase
│   ├── local/mapper/               RouteEntity <-> SavedRoute (domain)
│   ├── location/                  TrackingRepositoryImpl: estado en memoria (StateFlow) del
│   │                              recorrido en curso, alimentado por el Service
│   └── repository/                RouteHistoryRepositoryImpl (implementa el contrato con Room)
│
├── service/                       TrackingForegroundService: mantiene vivo el GPS en 2do plano
│
├── di/                             Módulos de Dagger Hilt (DatabaseModule, RepositoryModule)
│
├── presentation/                  ← Capa de presentación (MVVM)
│   ├── main/                      MainActivity (View), MainViewModel, MainViewModelFactory
│   └── history/                   HistoryActivity (View), HistoryViewModel, RouteAdapter
│
└── core/                          Utils compartidos (formato de distancia y fecha)
```

**Flujo de datos (MVVM):**
`Activity` (View) → observa `StateFlow` del `ViewModel` → el `ViewModel` llama `UseCases` →
los `UseCases` llaman a los `Repository` (interfaces de `domain`) → implementados en `data`.

**Cómo se logra el rastreo en segundo plano:**
`TrackingRepositoryImpl` (capa `data`) es un **singleton en memoria** compartido por todo
el proceso de la app. El `TrackingForegroundService` tiene su propia suscripción al GPS
(`FusedLocationProviderClient`) independiente del ciclo de vida de la `Activity`, y cada
ubicación que recibe se la entrega directamente a ese repositorio. El `MainViewModel`
observa ese mismo repositorio; en cuanto el usuario vuelve a abrir la app, ve reflejado
todo lo que se acumuló mientras estaba en segundo plano, sin ninguna sincronización extra.

- El servicio se inicia (`ACTION_START`) cuando el usuario presiona **Inicio**.
- El servicio se detiene (`ACTION_STOP`) cuando el usuario presiona **Reiniciar**.
- Mientras el recorrido está en pausa ("Detener"), el servicio sigue vivo y recibiendo
  ubicaciones (para la cámara/ubicación en vivo), pero el repositorio no las agrega al
  trazo hasta que el estado vuelva a ser `TRACKING`.
- Al ser un *foreground service* con notificación persistente, **no se requiere el
  permiso `ACCESS_BACKGROUND_LOCATION`**: Android exime de esa restricción a los
  servicios en primer plano, siempre que se inicien con la app visible (que es
  justamente cuando el usuario presiona "Inicio").

### Sobre la inyección de dependencias

El proyecto usa **Dagger Hilt**:
- `ExploraCaminandoApp` (`@HiltAndroidApp`) es el punto de entrada del grafo de dependencias.
- `MainActivity`, `HistoryActivity` y `TrackingForegroundService` están anotados
  `@AndroidEntryPoint` para recibir sus dependencias automáticamente.
- `MainViewModel` y `HistoryViewModel` están anotados `@HiltViewModel`, por lo que
  `by viewModels()` obtiene la instancia correcta sin necesidad de una `Factory` manual.
- `di/DatabaseModule.kt` construye Room (`AppDatabase`, `RouteDao`).
- `di/RepositoryModule.kt` enlaza las interfaces de `domain/repository` con sus
  implementaciones de `data` (`@Binds`), y define el scope `@Singleton` de
  `TrackingRepositoryImpl` — indispensable para que el `TrackingForegroundService` y el
  `MainViewModel` compartan exactamente el mismo estado en memoria del recorrido.

## Requisitos

- Android Studio Hedgehog (2023.1.1) o más reciente.
- JDK 17 (incluido en Android Studio moderno).
- Un dispositivo o emulador con Google Play Services (para Google Maps).

## Configuración: API Key de Google Maps

1. Ve a [Google Cloud Console](https://console.cloud.google.com/) y crea (o usa) un proyecto.
2. Habilita la API **"Maps SDK for Android"**.
3. Crea una **API Key** en "Credenciales".
4. (Recomendado) Restringe la key a Android, agregando el nombre del paquete
   `com.example.exploracaminando` y la huella SHA-1 de tu certificado de firma
   (`./gradlew signingReport` te la muestra).
5. Abre `app/src/main/res/values/strings.xml` y reemplaza:
   ```xml
   <string name="google_maps_key" translatable="false">YOUR_GOOGLE_MAPS_API_KEY_HERE</string>
   ```
   con tu API key real.

## Ejecutar el proyecto

1. Abre la carpeta `ExploraCaminando` con Android Studio ("Open an existing project").
2. Espera a que Gradle sincronice (descargará Maps, ubicación, Room, Glide y coroutines).
3. Conecta un dispositivo físico (recomendado, para GPS real) o usa un emulador con
   Google Play y simula ubicaciones en movimiento (Extended Controls → Location → rutas).
4. Ejecuta la app (▶). Acepta los permisos de ubicación (y notificaciones en Android 13+)
   cuando se soliciten.
5. Para probar el segundo plano: presiona **Inicio**, camina un poco (o simula
   movimiento en el emulador), bloquea la pantalla o cambia a otra app por un rato, y
   vuelve: el trazo morado y la distancia deben reflejar lo recorrido mientras la app
   estuvo en segundo plano. Verás una notificación persistente ("Registrando tu
   recorrido...") mientras el rastreo esté activo.

## Notas y limitaciones a considerar

- Mientras el recorrido está en pausa ("Detener"), no se agregan puntos al trazo; si el
  usuario camina durante la pausa y luego presiona "Continuar", el siguiente punto se
  conecta con una línea recta desde el último punto pintado.
- La precisión de la distancia depende de la señal GPS; se aplica un filtro de 3 metros
  mínimos entre actualizaciones para reducir el "ruido" típico de caminar despacio.
- En Android 12+ existen restricciones para *iniciar* un foreground service desde segundo
  plano; no afecta a esta app porque el servicio siempre se arranca con un tap del
  usuario (app en primer plano).
- En Android 9 o inferior se solicita el permiso de almacenamiento para guardar la
  captura en la galería; en Android 10+ no es necesario (se usa `MediaStore` con
  almacenamiento por ámbitos).
- El repositorio de rastreo en memoria (`TrackingRepositoryImpl`) se reinicia si el
  proceso de la app es matado por el sistema (poco frecuente mientras el foreground
  service esté activo, ya que Android prioriza mantenerlo vivo). Para una app en
  producción de mayor escala, ese estado también podría persistirse en disco.
