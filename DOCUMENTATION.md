# Documentación Técnica — Limpiador Altavoz

## Índice

1. [Descripción general](#1-descripción-general)
2. [Estructura del proyecto](#2-estructura-del-proyecto)
3. [Flujo de navegación](#3-flujo-de-navegación)
4. [Componentes principales](#4-componentes-principales)
5. [Modelo de datos](#5-modelo-de-datos)
6. [Recursos de audio](#6-recursos-de-audio)
7. [Sistema de anuncios (AdMob)](#7-sistema-de-anuncios-admob)
8. [Recursos visuales y estilos](#8-recursos-visuales-y-estilos)
9. [Configuración del build](#9-configuración-del-build)
10. [Permisos](#10-permisos)
11. [Historial de cambios relevantes](#11-historial-de-cambios-relevantes)

---

## 1. Descripción general

**Limpiador Altavoz** es una aplicación Android que reproduce ondas de sonido para limpiar el altavoz del dispositivo. El usuario elige una duración (10 seg, 25 seg, 50 seg, 1 min, 3 min, 5 min) y agita el teléfono verticalmente mientras el audio se reproduce a máximo volumen.

- **Package:** `com.robotlimpiadorsonido.blogspot`
- **minSdk:** 25 (Android 7.1 Nougat)
- **targetSdk:** 35 (Android 15)
- **versionCode:** 8 | **versionName:** 1.8
- **Arquitecturas soportadas:** `armeabi-v7a`, `arm64-v8a`

---

## 2. Estructura del proyecto

```
robot_bocina2/
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/robotlimpiadorsonido/blogspot/
│       │   ├── MainActivity.kt
│       │   ├── ads/
│       │   │   └── ads.kt
│       │   ├── screens/
│       │   │   ├── LoadingScreenActivity.kt
│       │   │   ├── TutorialActivity.kt
│       │   │   ├── HomeActivity.kt
│       │   │   └── adapter/
│       │   │       └── CleaningOptionsAdapter.kt
│       │   └── utils/
│       │       └── CleaningOption.kt
│       └── res/
│           ├── drawable/          # Fondos, botones, bordes
│           ├── layout/            # XMLs de pantallas e ítems
│           ├── raw/               # Archivos de audio MP3
│           ├── values/            # Colores, strings, estilos
│           └── mipmap-*/          # Iconos de la app
├── build.gradle
├── settings.gradle
└── gradle.properties
```

---

## 3. Flujo de navegación

```
[Launcher]
    │
    ▼
MainActivity
    │  redirige inmediatamente (finish)
    ▼
LoadingScreenActivity
    │  barra de progreso 10 seg
    │  botón "Continuar" se habilita a los 7 seg
    │  al presionar → navigateToTutorial()
    ▼
TutorialActivity  (pantalla "Instrucciones")
    │  muestra GIF animado de demostración
    │  botón "Comenzar" → diálogo de confirmación → continueToNextActivity()
    ▼
HomeActivity
    │  grid 3 columnas con opciones de duración
    │  al pulsar una opción → reproduce audio + Toast
    │  botón atrás → vuelve a TutorialActivity
```

---

## 4. Componentes principales

### 4.1 MainActivity

Punto de entrada del launcher. No tiene layout propio; únicamente lanza `LoadingScreenActivity` y se destruye con `finish()`.

### 4.2 LoadingScreenActivity

**Archivo:** `screens/LoadingScreenActivity.kt`  
**Layout:** `res/layout/activity_loading_screen.xml`

Responsabilidades:
- Muestra una barra de progreso animada durante 10 segundos (`CountDownTimer` con tick cada 100 ms).
- Reproduce el audio `R.raw.splash` al completarse el timer.
- Habilita el botón "Continuar" a los 7 segundos (`enableButtonDelay = 7000L`).
- Navega a `TutorialActivity` al presionar el botón.

Variables clave:

| Variable | Tipo | Descripción |
|----------|------|-------------|
| `totalDuration` | `Long` | Duración total del timer (10 000 ms) |
| `enableButtonDelay` | `Long` | Tiempo para habilitar el botón (7 000 ms) |
| `isMinimumTimePassed` | `Boolean` | Controla si ya se habilitó el botón |
| `isFullDurationPassed` | `Boolean` | Indica si el timer completó los 10 seg |
| `mediaPlayer` | `MediaPlayer` | Reproduce `splash.mp3` al finalizar |

Ciclo de vida relevante:
- `onDestroy()` — cancela el timer y libera el `MediaPlayer`.

### 4.3 TutorialActivity

**Archivo:** `screens/TutorialActivity.kt`  
**Layout:** `res/layout/activity_tutorial.xml`

Responsabilidades:
- Muestra instrucciones de uso con un GIF animado cargado desde URL remota via **Glide**.
- El botón "Comenzar" abre un `AlertDialog` de confirmación.
- Al confirmar, navega directamente a `HomeActivity`.
- Muestra un banner de AdMob en la parte inferior.

Métodos:

| Método | Descripción |
|--------|-------------|
| `initToolbar()` | Configura toolbar con botón de retroceso |
| `initView()` | Enlaza el botón y asigna el listener |
| `initImgGif()` | Carga el GIF remoto con Glide |
| `loadBanner()` | Inicializa y carga el banner AdMob |
| `showConfirmationDialog()` | Muestra diálogo antes de continuar |
| `continueToNextActivity()` | Navega a `HomeActivity` y hace `finish()` |

### 4.4 HomeActivity

**Archivo:** `screens/HomeActivity.kt`  
**Layout:** `res/layout/activity_home.xml`

Responsabilidades:
- Muestra un `RecyclerView` en grid de 3 columnas con las 6 opciones de limpieza.
- Al pulsar una opción: detiene todos los reproductores activos e inicia el seleccionado.
- El botón atrás navega de vuelta a `TutorialActivity`.
- Muestra un banner de AdMob en la parte inferior.

Opciones de limpieza disponibles:

| Texto | Recurso de audio |
|-------|-----------------|
| 10 seg | `R.raw.diez_s` |
| 25 seg | `R.raw.veinticinco_s` |
| 50 seg | `R.raw.cincuenta_s` |
| 1 min  | `R.raw.uno_m` |
| 3 min  | `R.raw.tres_m` |
| 5 min  | `R.raw.cinco_m` |

Ciclo de vida relevante:
- `onDestroy()` — libera todos los `MediaPlayer` y destruye el banner.

### 4.5 CleaningOptionsAdapter

**Archivo:** `screens/adapter/CleaningOptionsAdapter.kt`  
**Item layout:** `res/layout/item_cleaning_option.xml`

`RecyclerView.Adapter` que gestiona la lista de opciones de limpieza.

Comportamiento visual:
- Mantiene `activeCardPosition` para resaltar la tarjeta activa.
- Tarjeta activa: fondo `activeCardBackground` (#6A1B9A) + borde `activeCardStroke` (#E040FB).
- Tarjeta inactiva: fondo `cardBackground` (#4F67B9) + borde `whiteTransparent`.
- Icono siempre en blanco mediante `setColorFilter(white, SRC_IN)`.
- Al completarse el audio (`setOnCompletionListener`), la tarjeta vuelve al estado inactivo.

---

## 5. Modelo de datos

### CleaningOption

**Archivo:** `utils/CleaningOption.kt`

```kotlin
data class CleaningOption(
    val durationText: String,   // Texto mostrado en la tarjeta (ej. "10 seg")
    val mediaPlayer: MediaPlayer // Instancia del reproductor asociado
)
```

---

## 6. Recursos de audio

Todos los archivos están en `res/raw/` en formato MP3.

| Archivo | Uso |
|---------|-----|
| `splash.mp3` | Sonido al completar la pantalla de carga |
| `diez_s.mp3` | Limpieza de 10 segundos |
| `veinticinco_s.mp3` | Limpieza de 25 segundos |
| `cincuenta_s.mp3` | Limpieza de 50 segundos |
| `uno_m.mp3` | Limpieza de 1 minuto |
| `tres_m.mp3` | Limpieza de 3 minutos |
| `cinco_m.mp3` | Limpieza de 5 minutos |

---

## 7. Sistema de anuncios (AdMob)

### Clase Ads

**Archivo:** `ads/ads.kt`

Centraliza todos los IDs de unidades publicitarias. Expone una instancia singleton via `companion object`.

```kotlin
// Para cambiar a IDs de prueba, comenta el bloque "Real" y descomenta "Test"
val banner: String      = "ca-app-pub-4336409771912215/9219264252"
val interstitial: String = "ca-app-pub-4336409771912215/3583794199"
val openApp: String     = "ca-app-pub-4336409771912215/4138844889"
```

**App ID AdMob:** `ca-app-pub-4336409771912215~5123789343` (declarado en `AndroidManifest.xml`)

### Anuncios activos por pantalla

| Pantalla | Tipo de anuncio | Estado |
|----------|----------------|--------|
| LoadingScreenActivity | Open App | ❌ Eliminado (v1.8) |
| TutorialActivity | Banner (inferior) | ✅ Activo |
| TutorialActivity | Interstitial en botón "Comenzar" | ❌ Eliminado (v1.8) |
| HomeActivity | Banner (inferior) | ✅ Activo |

### Motivo de eliminación (v1.8)

Google AdMob notificó una violación de política: **"Más anuncios o material promocional de pago que contenido del editor"**. Los anuncios Open App en la pantalla de carga y el interstitial bloqueando el botón "Comenzar" fueron identificados como los causantes. Ambos fueron removidos para cumplir con las políticas.

---

## 8. Recursos visuales y estilos

### Colores principales (`res/values/colors.xml`)

| Nombre | Hex | Uso |
|--------|-----|-----|
| `primaryBlue` | #3F51B5 | Fondo principal |
| `darkBlueGradientEnd` | #2196F3 | Gradiente de fondo |
| `cardBackground` | #4F67B9 | Tarjeta inactiva |
| `activeCardBackground` | #6A1B9A | Tarjeta activa |
| `activeCardStroke` | #E040FB | Borde tarjeta activa |
| `whiteTransparent` | #99FFFFFF | Textos secundarios / bordes |
| `disabledButtonTint` | #B0BEC5 | Botón deshabilitado |

### Drawables destacados

| Archivo | Descripción |
|---------|-------------|
| `gradient_background.xml` | Gradiente azul de fondo en HomeActivity |
| `button_rounded.xml` | Estilo de botón con esquinas redondeadas |
| `rounded_border.xml` | Borde redondeado para contenedores |
| `rounded_button_background.xml` | Fondo alternativo para botones |

### Temas (`res/values/themes.xml`)

- `Theme.Robot_bocina` — tema base de la app
- `AppTheme.NoActionBar` — usado en todas las Activities (la toolbar se gestiona manualmente)

---

## 9. Configuración del build

**Archivo:** `app/build.gradle`

```groovy
compileSdk 35
minSdk     25
targetSdk  35
versionCode 8
versionName "1.8"
```

- **ViewBinding** habilitado (`buildFeatures { viewBinding true }`).
- **minifyEnabled false** en release (sin ofuscación activa).
- **Empaquetado JNI moderno** (`useLegacyPackaging = false`).
- **ABI filters:** solo `armeabi-v7a` y `arm64-v8a` para reducir tamaño del APK.

### Dependencias

| Dependencia | Versión | Uso |
|-------------|---------|-----|
| `play-services-ads` | 23.0.0 | AdMob |
| `glide` | 4.12.0 | Carga de GIF remoto |
| `material` | 1.11.0 | MaterialCardView, temas |
| `appcompat` | 1.6.1 | AppCompatActivity, Toolbar |
| `constraintlayout` | 2.1.4 | Layouts |
| `core-ktx` | 1.7.0 | Extensiones Kotlin para Android |

---

## 10. Permisos

Declarados en `AndroidManifest.xml`:

| Permiso | Motivo |
|---------|--------|
| `INTERNET` | Cargar GIF remoto y anuncios AdMob |
| `ACCESS_NETWORK_STATE` | Verificar conectividad para anuncios |
| `com.google.android.gms.permission.AD_ID` | Identificador de publicidad para AdMob |

---

## 11. Historial de cambios relevantes

### v1.8 (versionCode 8)
- Eliminado anuncio **Open App** de `LoadingScreenActivity` por violación de política AdMob.
- Eliminado anuncio **Interstitial** del botón "Comenzar" en `TutorialActivity` por violación de política AdMob.
- El botón "Comenzar" ahora navega directamente a `HomeActivity` tras confirmar el diálogo.
- La pantalla de carga ya no bloquea al usuario con anuncios de pantalla completa.
