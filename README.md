# Proyecto Integrador — App de Reportes Geolocalizados

Aplicación móvil Android en **Kotlin + Jetpack Compose** para la gestión de reportes geolocalizados con evidencia fotográfica. Integra consumo de **API REST** (Ktor Client + MockAPI), captura con **CameraX** y obtención de ubicación vía **Fused Location Provider** de Google Play Services.

---

## Tabla de contenido

1. [Stack](#stack)
2. [Arquitectura](#arquitectura)
3. [Estructura del proyecto](#estructura-del-proyecto)
4. [Cómo correr el proyecto](#cómo-correr-el-proyecto)
5. [Configuración de MockAPI](#configuración-de-mockapi)
6. [Mapeo a la rúbrica](#mapeo-a-la-rúbrica)
7. [Permisos solicitados](#permisos-solicitados)
8. [Limitaciones conocidas](#limitaciones-conocidas)

---

## Stack

| Capa | Tecnología |
|---|---|
| Lenguaje | Kotlin 2.2.10 |
| UI | Jetpack Compose (BOM 2026.02.01) + Material 3 |
| Navegación | androidx.navigation:navigation-compose 2.9.5 |
| Arquitectura | MVVM con `ViewModel` + `StateFlow` |
| Asincronía | Kotlin Coroutines |
| Cliente HTTP | Ktor Client 3.2.3 (engine OkHttp) |
| Serialización | kotlinx.serialization 1.9.0 |
| Persistencia local | Jetpack DataStore Preferences 1.1.7 |
| Cámara | CameraX 1.5.0 (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`) |
| Ubicación | play-services-location 21.3.0 + kotlinx-coroutines-play-services |
| Carga de imágenes | Coil 2.7.0 |
| DI | Manual via `Application` + `AppContainer` |
| Mín. SDK | 30 (Android 11) |
| Compile/Target SDK | 36 |

---

## Arquitectura

Arquitectura en capas siguiendo el patrón **MVVM** y los principios de separación de responsabilidades descritos en el documento del proyecto.

```
┌─────────────────────────────────────────────────────────────────┐
│  Capa de Presentación (UI)  —  Jetpack Compose                   │
│  ui/auth, ui/reports, ui/camera, ui/components, ui/nav           │
└─────────────────────────────┬───────────────────────────────────┘
                              │ observa StateFlow
┌─────────────────────────────▼───────────────────────────────────┐
│  Capa de Lógica (ViewModel)  —  LoginVM, RegisterVM,             │
│  ReportListVM, ReportDetailVM, CreateReportVM                    │
└─────────────────────────────┬───────────────────────────────────┘
                              │ llama métodos suspend
┌─────────────────────────────▼───────────────────────────────────┐
│  Capa de Datos (Repository)  —  AuthRepository,                  │
│  ReportRepository, LocationProvider                              │
└─────────────────────────────┬───────────────────────────────────┘
                              │ DTO ↔ dominio
┌─────────────────────────────▼───────────────────────────────────┐
│  Capa de Red (API)  —  Ktor Client → ReportApi                   │
└─────────────────────────────┬───────────────────────────────────┘
                              │ HTTP / JSON
┌─────────────────────────────▼───────────────────────────────────┐
│  Backend  —  MockAPI.io                                          │
└──────────────────────────────────────────────────────────────────┘
```

**Flujo de datos:** `UI → ViewModel → Repository → API → Base de datos (MockAPI)`.

La inyección de dependencias se hace de forma **manual** a través de un `AppContainer` instanciado en la clase `ProyectoIntegradorApp : Application`. Cada `ViewModel` obtiene sus dependencias mediante un `viewModelFactory` que lee el container desde `CreationExtras`.

---

## Estructura del proyecto

```
app/src/main/java/com/example/proyectointegrador/
├── ProyectoIntegradorApp.kt          # Application + AppContainer
├── MainActivity.kt                   # NavHost host + selección de start destination
├── di/AppContainer.kt                # Singletons (repos, http client, location)
├── core/
│   ├── Routes.kt                     # Constantes de rutas de navegación
│   ├── UiState.kt                    # sealed Loading / Success / Error
│   └── ViewModelExt.kt               # helper para obtener AppContainer en VMs
├── domain/model/                     # Modelos de dominio (Reporte, User, LatLng)
├── data/
│   ├── auth/                         # DataStore + AuthRepository (SHA-256)
│   ├── remote/                       # Ktor client, ReportApi, DTOs
│   ├── repository/                   # ReportRepository (mapeo DTO ↔ dominio)
│   └── location/LocationProvider.kt  # Wrapper FusedLocationProviderClient
└── ui/
    ├── theme/                        # Material 3 theme
    ├── components/                   # PrimaryButton, ReportCard, ErrorBanner
    ├── nav/AppNavHost.kt             # Grafo de navegación
    ├── auth/                         # LoginScreen + RegisterScreen + VMs
    ├── reports/
    │   ├── list/                     # Listado de reportes
    │   ├── detail/                   # Detalle de un reporte
    │   └── create/                   # Formulario de creación
    └── camera/CameraScreen.kt        # Captura con CameraX
```

---

## Cómo correr el proyecto

### Requisitos previos

- Android Studio (Hedgehog o superior)
- Android SDK 36 instalado
- JDK 11+
- Emulador o dispositivo con **Google Play Services** (necesario para `FusedLocationProviderClient`) y Android 11+ (API 30)

### Pasos

1. **Clonar el repositorio:**
   ```bash
   git clone <URL_DEL_REPO>
   cd ProyectoIntegrador
   ```

2. **Configurar la API:** crear un recurso en MockAPI (ver siguiente sección) y agregar la URL base a `local.properties` en la raíz del proyecto:
   ```properties
   MOCKAPI_BASE_URL=https://<id>.mockapi.io/api/v1/
   ```
   `local.properties` está incluido en `.gitignore`, por lo que la URL no se publica en el repositorio.

3. **Abrir en Android Studio** y dejar que Gradle sincronice las dependencias.

4. **Ejecutar** en un emulador con Google Play Services o en un dispositivo físico.

   - En el emulador, antes de probar la obtención de ubicación, abre `Extended Controls → Location` y fija una coordenada.

---

## Configuración de MockAPI

1. Crear una cuenta gratuita en https://mockapi.io (puedes usar GitHub o Google).
2. Crear un **New Project** (por ejemplo, `proyecto-integrador`).
3. Dentro del proyecto, hacer clic en **New Resource** y nombrarlo `reportes` (todo en minúsculas — debe coincidir con el endpoint que consume la app).
4. Definir los siguientes campos en el esquema (además del `id` automático):

   | Campo | Tipo |
   |---|---|
   | `titulo` | String |
   | `descripcion` | String |
   | `latitud` | Number |
   | `longitud` | Number |
   | `fotoUrl` | String |
   | `fecha` | String |

5. Crear el recurso. MockAPI mostrará la URL base del proyecto, por ejemplo `https://66abcd1234.mockapi.io/api/v1/`.
6. Probar en el navegador: `https://<id>.mockapi.io/api/v1/reportes` debe devolver `[]`.
7. Pegar la URL en `local.properties` como `MOCKAPI_BASE_URL=...` (incluir el slash final).

La URL se inyecta en tiempo de compilación a través de `BuildConfig.MOCKAPI_BASE_URL`, definido en `app/build.gradle.kts`.

---

## Mapeo a la rúbrica

| Criterio | Peso | Implementación |
|---|---|---|
| Conexión con API | 20% | [data/remote/](app/src/main/java/com/example/proyectointegrador/data/remote/) — `KtorClientFactory`, `ReportApi`, `ReporteDto`. POST/GET reales contra MockAPI. |
| Uso de cámara | 15% | [ui/camera/CameraScreen.kt](app/src/main/java/com/example/proyectointegrador/ui/camera/CameraScreen.kt) — CameraX `PreviewView` + `ImageCapture` con FileProvider configurado. |
| Uso de GPS | 15% | [data/location/LocationProvider.kt](app/src/main/java/com/example/proyectointegrador/data/location/LocationProvider.kt) — `FusedLocationProviderClient.getCurrentLocation` con `Priority.PRIORITY_HIGH_ACCURACY`. |
| Interfaz de usuario | 10% | [ui/](app/src/main/java/com/example/proyectointegrador/ui/) — Material 3, TopAppBars, estados Loading/Empty/Error en cada pantalla. |
| Arquitectura y organización | 15% | Separación estricta de capas (`data/` ↔ `domain/` ↔ `ui/`), DI manual via `AppContainer`, cada pantalla tiene su ViewModel pareado. |
| Funcionalidad general | 15% | Flujo completo: registro/login → listar → crear con foto+GPS → ver detalle → cerrar sesión. |

---

## Permisos solicitados

| Permiso | Por qué |
|---|---|
| `INTERNET` | Llamar a MockAPI mediante Ktor. |
| `CAMERA` | Capturar la evidencia fotográfica con CameraX. |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Obtener la ubicación GPS del reporte. |

Los permisos en tiempo de ejecución se solicitan mediante `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission())` directamente en las pantallas que los necesitan (CameraScreen, CreateReportScreen).

---

## Limitaciones conocidas

- **Persistencia de la foto:** MockAPI almacena únicamente JSON, no archivos binarios. La foto capturada se guarda en el almacenamiento privado de la app (`context.filesDir/reports/`) y en MockAPI se envía únicamente el path absoluto en el campo `fotoUrl`. Esto significa que **la foto solo es visible en el dispositivo que la capturó**. Se evaluaron alternativas (base64 supera el límite práctico de MockAPI; almacenamiento externo introduce complejidad innecesaria) y se eligió esta solución como la más simple y robusta para el alcance del proyecto.
- **Autenticación:** está **simulada localmente** con DataStore (un solo usuario por dispositivo, contraseña hasheada con SHA-256). No hay backend de autenticación real. Esto es suficiente para cumplir el requisito funcional de "registro y autenticación de usuarios" planteado en el documento, sin desviar el foco del proyecto.
- **Rate limit de MockAPI:** la cuenta gratuita tiene un límite aproximado de 200 requests/día. El `ReportRepository` no cachea agresivamente: cada `pull-to-refresh` y cada creación dispara una llamada de red.
