# Release Notes — Explora Caminando

## v1.3.0

**Novedades:**
- **Zoom inicial x2**: el mapa ahora centra la cámara con más acercamiento por defecto
  (nivel de zoom 18f → 19f en `centerCameraOnLastKnownLocation()`, en `MainActivity.kt`;
  ver el comentario junto a esa línea).
- **Nuevo feature: Puntos de Interés**. Permite marcar manualmente sobre el mapa lugares
  de interés (una tienda, un puesto, etc.) mientras se explora caminando:
  - Botón cuadrado verde con "+" a la derecha, centrado verticalmente. Gris y
    deshabilitado hasta presionar "Inicio".
  - Al presionarlo, aparece un pin fijo al centro del mapa (se posiciona arrastrando el
    mapa) y un segundo botón verde con ícono de check debajo. El botón "+" cambia a rojo
    con una "X" para poder cancelar la colocación.
  - Al confirmar (✓), se pide un nombre personalizado (opcional) y se guarda el punto de
    interés; se muestra un Toast "Ubicación añadida".
  - Tocar un punto de interés en el mapa muestra su nombre (InfoWindow nativo de
    Google Maps).
  - Al presionar "Reiniciar", la captura de pantalla incluye los puntos de interés con
    sus nombres visibles, y luego el mapa (incluidos los puntos de interés) se limpia
    junto con el resto del recorrido.
  - Arquitectura: nuevo modelo `PointOfInterest` (domain), agregado a
    `LocationTrackingRepository`/`TrackingRepositoryImpl`, y expuesto vía
    `AddPointOfInterestUseCase` + `MainViewModel.pointsOfInterest`.

## v1.2.0

**Novedades:**
- **Vista previa de imagen**: al tocar un elemento del historial, se abre `ImagePreviewActivity`
  con la captura del recorrido a pantalla completa (antes solo se veía la miniatura en la lista).
- **Inyección de dependencias con Dagger Hilt**: se reemplazó el `ServiceLocator` manual y las
  `ViewModelFactory` escritas a mano por Hilt (`@HiltAndroidApp`, `@AndroidEntryPoint`,
  `@HiltViewModel`, `@Inject`, y los módulos `DatabaseModule` / `RepositoryModule`). El
  `TrackingForegroundService` ahora recibe el repositorio de rastreo por inyección de campo.
- Corrección menor: el botón "Inicio" ahora muestra **"Caminando.."** mientras el recorrido
  está activo, en vez de seguir mostrando "Inicio" deshabilitado.

## v1.1.0
- Historial de recorridos persistido con Room (fecha, distancia y captura de cada recorrido).
- Contador de distancia en tiempo real (metros/kilómetros), visible en la parte superior del mapa.
- Rastreo en segundo plano mediante `TrackingForegroundService`, para que el trazo morado
  siga completándose aunque la app esté minimizada o la pantalla bloqueada.
- Reestructuración del proyecto siguiendo Clean Architecture (domain / data / presentation).

## v1.0.0
- Versión inicial: mapa con Google Maps, botones Inicio/Detener, trazo morado del recorrido
  y captura de pantalla al finalizar.

---

# Guía del proyecto: qué hace cada tipo de archivo

Esta sección explica, por categoría, para qué sirve cada tipo de archivo dentro del
proyecto — útil como referencia rápida al navegar el código por primera vez.

## Archivos de configuración de Gradle

| Archivo | Qué hace |
|---|---|
| `build.gradle.kts` (raíz) | Declara los plugins disponibles para todo el proyecto (Android, Kotlin, Kapt, **Hilt**) sin aplicarlos todavía (`apply false`); cada módulo decide cuáles usar. |
| `settings.gradle.kts` | Define qué módulos forman el proyecto (`:app`) y de dónde se descargan las dependencias (Google, Maven Central). |
| `gradle.properties` | Flags globales de Gradle/Kotlin (uso de AndroxX, estilo de código, etc). |
| `app/build.gradle.kts` | Configuración específica del módulo `app`: SDK mínimo/objetivo, `applicationId`, y la lista completa de dependencias (Maps, ubicación, Room, **Hilt**, Glide, coroutines). Aquí es donde se agregan nuevas librerías. |
| `app/proguard-rules.pro` | Reglas de ofuscación/minificación para builds de release (vacío por ahora, ya que `isMinifyEnabled = false`). |
| `gradle/wrapper/gradle-wrapper.properties` | Fija la versión exacta de Gradle que debe usar el proyecto, para que compile igual en cualquier máquina. |

## Manifiesto y recursos Android

| Archivo | Qué hace |
|---|---|
| `AndroidManifest.xml` | Declara la app ante el sistema Android: permisos (ubicación, foreground service, notificaciones), la `Application` (`ExploraCaminandoApp`), las `Activity` (`MainActivity`, `HistoryActivity`, `ImagePreviewActivity`) y el `Service` (`TrackingForegroundService`), y la API Key de Google Maps. |
| `res/layout/*.xml` | Diseño visual de cada pantalla (`activity_main.xml`, `activity_history.xml`, `activity_image_preview.xml`) y de cada elemento de lista (`item_route.xml`). |
| `res/values/strings.xml` | Todos los textos visibles de la app en un solo lugar (botones, títulos, mensajes), para facilitar traducciones y evitar strings "quemados" en el código. |
| `res/values/colors.xml` | Paleta de colores de la app (morado del trazo, colores de botones, fondo de overlay). |
| `res/values/themes.xml` | Tema visual general (Material Components) aplicado a todas las pantallas. |
| `res/drawable/*.xml` | Recursos vectoriales: fondo tipo "píldora" del contador de distancia, ícono de cerrar (X) de la vista previa, ícono del launcher. |
| `res/mipmap-anydpi-v26/*.xml` | Definición del ícono adaptativo de la app (el que aparece en el launcher del teléfono). |

## Capa `domain` (reglas de negocio puras, sin Android)

| Archivo/carpeta | Qué hace |
|---|---|
| `domain/model/` | Modelos de negocio en Kotlin puro: `TrackingPoint` (un punto GPS), `TrackingState` (IDLE/TRACKING/PAUSED), `SavedRoute` (un recorrido guardado), `PointOfInterest` (un lugar marcado manualmente con nombre). No dependen de `LatLng`, `Location` ni ninguna clase de Android. |
| `domain/repository/` | **Interfaces** (contratos) que dicen *qué* se puede hacer, no *cómo*: `LocationTrackingRepository` (estado del recorrido en curso) y `RouteHistoryRepository` (historial). La capa `data` las implementa. |
| `domain/usecase/` | Cada caso de uso es una clase pequeña con una sola responsabilidad (iniciar, pausar, reanudar, guardar, observar historial). Los `ViewModel` los llaman en vez de hablar directo con los repositorios. |
| `domain/util/GeoUtils.kt` | Cálculo de distancia entre dos coordenadas (fórmula de Haversine), implementado a mano para no depender de `android.location.Location`. |

## Capa `data` (implementaciones concretas)

| Archivo/carpeta | Qué hace |
|---|---|
| `data/local/db/RouteEntity.kt` | Tabla de Room: cómo se guarda un recorrido en SQLite (id, fecha, distancia, uri de la captura). |
| `data/local/db/RouteDao.kt` | Consultas SQL (vía Room) para insertar y listar recorridos, expuestas como `Flow` para observarlas en tiempo real. |
| `data/local/db/AppDatabase.kt` | Configuración de la base de datos Room (entidades, versión). |
| `data/local/mapper/RouteMapper.kt` | Convierte `RouteEntity` (formato de base de datos) a `SavedRoute` (modelo de dominio), para que el resto de la app no dependa de detalles de Room. |
| `data/location/TrackingRepositoryImpl.kt` | Implementación **en memoria** del recorrido en curso (`StateFlow`). Es un singleton de Hilt: el `TrackingForegroundService` le entrega ubicaciones nuevas y el `MainViewModel` observa esos mismos cambios, incluso si se generaron en segundo plano. |
| `data/repository/RouteHistoryRepositoryImpl.kt` | Implementación del historial, apoyada en `RouteDao` + el mapper. |

## Inyección de dependencias (`di/`) — Dagger Hilt

| Archivo | Qué hace |
|---|---|
| `ExploraCaminandoApp.kt` | `Application` anotada `@HiltAndroidApp`: punto de partida del grafo de dependencias de toda la app. |
| `di/DatabaseModule.kt` | Módulo de Hilt que sabe *construir* `AppDatabase` (vía `Room.databaseBuilder`) y exponer `RouteDao`. Usa `@Provides` porque Room no se instancia con un constructor simple. |
| `di/RepositoryModule.kt` | Módulo de Hilt que *enlaza* cada interfaz de `domain/repository` con su implementación de `data` (`@Binds`). Aquí se define el scope `@Singleton` de `TrackingRepositoryImpl`, clave para que el Service y el ViewModel compartan el mismo estado. |
| Anotaciones `@Inject` en constructores | Repositorios y casos de uso declaran sus dependencias con `@Inject constructor(...)`; Hilt genera automáticamente el código que los construye, sin necesidad de fábricas manuales. |

## Servicio en segundo plano (`service/`)

| Archivo | Qué hace |
|---|---|
| `TrackingForegroundService.kt` | `Foreground Service` (`@AndroidEntryPoint`) que mantiene su propia suscripción a `FusedLocationProviderClient`, independiente del ciclo de vida de la `Activity`. Muestra una notificación persistente mientras el rastreo está activo y entrega cada ubicación al `TrackingRepositoryImpl` inyectado. |

## Capa `presentation` (MVVM)

| Archivo | Qué hace |
|---|---|
| `presentation/main/MainActivity.kt` | Pantalla principal: mapa, permisos, dibujo del trazo y captura de pantalla. Solo UI: no contiene lógica de negocio, todo lo delega a `MainViewModel`. |
| `presentation/main/MainViewModel.kt` | `@HiltViewModel`: expone `StateFlow` (estado, puntos, distancia) que la Activity observa, y traduce clics de botones en llamadas a los casos de uso. También arranca/detiene el `TrackingForegroundService`. |
| `presentation/history/HistoryActivity.kt` | Lista de recorridos guardados; abre `ImagePreviewActivity` al tocar un elemento. |
| `presentation/history/HistoryViewModel.kt` | `@HiltViewModel`: expone el historial como `StateFlow`, alimentado por `ObserveRouteHistoryUseCase`. |
| `presentation/history/RouteAdapter.kt` | Adaptador del `RecyclerView` del historial; notifica clics hacia la Activity. |
| `presentation/history/ImagePreviewActivity.kt` | Muestra a pantalla completa la captura de un recorrido, cargada con Glide a partir de la URI recibida por Intent. |

## Utilidades compartidas

| Archivo | Qué hace |
|---|---|
| `core/Utils.kt` | Funciones de formato reutilizadas por toda la capa de presentación: `formatDistance` (metros/kilómetros) y `formatDate`. |

## Documentación

| Archivo | Qué hace |
|---|---|
| `README.md` | Instrucciones de configuración (API Key de Maps), cómo compilar y ejecutar el proyecto, y explicación de la arquitectura general. |
| `RELEASE_NOTES.md` (este archivo) | Historial de cambios por versión y guía de referencia rápida de cada tipo de archivo del proyecto. |
