# Limpiador Altavoz

Aplicación Android que limpia el altavoz del dispositivo mediante ondas de sonido. El usuario selecciona una duración y agita el teléfono verticalmente mientras el sonido se reproduce.

## Requisitos

- Android Studio Hedgehog o superior
- Android SDK 35
- Kotlin 1.8+
- Dispositivo/emulador con API 25 (Android 7.1) o superior

## Arquitectura

```
app/src/main/java/com/robotlimpiadorsonido/blogspot/
├── MainActivity.kt                  # Entry point, redirige a LoadingScreen
├── ads/
│   └── ads.kt                       # IDs de unidades AdMob
├── screens/
│   ├── LoadingScreenActivity.kt     # Pantalla de carga (splash)
│   ├── TutorialActivity.kt          # Pantalla de instrucciones
│   ├── HomeActivity.kt              # Pantalla principal con opciones
│   └── adapter/
│       └── CleaningOptionsAdapter.kt # RecyclerView adapter para opciones
└── utils/
    └── CleaningOption.kt            # Data class del modelo
```

## Flujo de navegación

```
MainActivity → LoadingScreenActivity → TutorialActivity → HomeActivity
```

## Configuración AdMob

Los IDs de anuncios están centralizados en `ads/ads.kt`. Para cambiar entre producción y pruebas, comenta/descomenta los bloques correspondientes.

### Producción

| Tipo | ID |
|------|----|
| Banner | ca-app-pub-4336409771912215/9219264252 |
| Interstitial | ca-app-pub-4336409771912215/3583794199 |
| Open App | ca-app-pub-4336409771912215/4138844889 |

### Test

| Tipo | ID |
|------|----|
| Banner | ca-app-pub-3940256099942544/9214589741 |
| Interstitial | ca-app-pub-3940256099942544/1033173712 |
| Open App | ca-app-pub-3940256099942544/9257395921 |

## Compilar y ejecutar

```bash
./gradlew assembleRelease
```

El APK/AAB de salida se genera en `app/release/`.

## Dependencias principales

| Librería | Versión |
|----------|---------|
| play-services-ads | 23.0.0 |
| glide | 4.12.0 |
| material | 1.11.0 |
| appcompat | 1.6.1 |
| constraintlayout | 2.1.4 |

## Versión actual

`versionCode 8` — `versionName 1.8`
