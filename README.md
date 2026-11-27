# santarosa-kiosk

Kiosco Android para las pantallas de las sucursales de Santa Rosa. Corre en los **Xiaomi TV Stick 4K (2.ª gen, Google TV, Android 14)** y muestra el reproductor web `https://pantallas.santarosa.lat/player/`, que se maneja desde el panel `https://pantallas.santarosa.lat/panel/`.

Es un fork de [FreeKiosk](https://github.com/RushB-fr/freekiosk) (MIT, © 2025 Rushb; ver `LICENSE` y `UPSTREAM-README.md`). Reemplaza a Fully Kiosk: las funciones que necesitamos de Fully son pagas (PLUS) y la marca de agua sin licencia no sirve en una pantalla de sucursal.

## Qué hace

| Función | Cómo | Estado en el stick |
|---|---|---|
| Mostrar el reproductor a pantalla completa | WebView de FreeKiosk con la URL del reproductor | Probado |
| Apagar la TV de verdad | `DevicePolicyManager.lockNow()` como **Device Admin** (no Device Owner: el stick tiene cuenta de Google). El stick entra en reposo y la TV se apaga por HDMI-CEC | Probado (desde el panel y desde el horario) |
| La página pide apagar/prender | El fork inyecta un `window.fully` mínimo (`turnScreenOff`, `turnScreenOn`, `bringToForeground`, `bind`), así `public/player/fully.js` del reproductor funciona sin cambios | Probado: el panel apaga la TV |
| Volver al frente al despertar | Google TV muestra su inicio al salir del reposo; el fork relanza la app al prenderse la pantalla (al instante, a los 2 s y a los 5 s) | Probado |
| Despertar a horario | Alarma exacta (`setAlarmClock`) + wake lock con `ACQUIRE_CAUSES_WAKEUP`. Requiere el permiso `TURN_SCREEN_ON` (ver abajo) | Probado: la TV se prendió sola. Puede atrasarse unos minutos |
| Proceso vivo en segundo plano | Servicio en primer plano siempre activo: sin él Android 14 congela la app tras `lockNow()` y no se entera de que la pantalla se prendió | Probado |
| Video con sonido automático | `mediaPlaybackRequiresUserAction={false}` | Arranca, pero hoy en silencio (el reproductor cae a modo mudo). Pendiente |

### Limitación conocida

Con el stick en reposo la página está congelada: **prender desde el panel no llega** a un stick dormido. Para eso está el despertar a horario. (A Fully le pasa lo mismo.)

## Preparar un stick

1. Instalar el APK y darle los permisos por adb (depuración inalámbrica):

```
adb install -r app-release.apk
adb shell dpm set-active-admin com.freekiosk/.DeviceAdminReceiver
adb shell appops set com.freekiosk SYSTEM_ALERT_WINDOW allow
adb shell appops set com.freekiosk TURN_SCREEN_ON allow
adb shell settings put global low_power_standby_enabled 0
adb shell dumpsys deviceidle whitelist +com.freekiosk
```

- `TURN_SCREEN_ON` viene **denegado** en Android 14: sin él la alarma despierta el procesador pero la pantalla sigue apagada.
- `low_power_standby_enabled 0`: el modo de bajo consumo de Android TV bloquea las alarmas de las apps fuera de su lista blanca.

2. Abrir la app: a los permisos de cámara/micrófono responder **"Denegar y no volver a preguntar"** (si no, el diálogo reaparece en cada arranque y tapa el reproductor).
3. Configuración: URL `https://pantallas.santarosa.lat/player/`, PIN, Guardar. Para volver a la configuración: 5 veces Atrás + PIN.
4. Vincular la pantalla desde el panel con el código que muestra.
5. Horario: en **Pantalla → Programación de suspensión**, activar y cargar la regla de la sucursal.

No usar "Buscar actualizaciones" (Avanzado): baja el FreeKiosk original.

## Cambios respecto de FreeKiosk

Todos llevan el comentario `Santa Rosa fork`, para traer versiones nuevas con `git fetch upstream && git merge upstream/main`.

- `android/.../SantaRosaForeground.kt`: vuelve al frente; llamado desde `ScreenStateReceiver` (pantalla prendida) y `ScreenSchedulerReceiver` (alarma).
- `android/.../KioskWatchdogService.kt`: el servicio en primer plano corre siempre.
- `android/.../SantaRosaTestReceiver.kt`: prueba de despertar solo por adb (protegido con `DUMP`):
  `adb shell am broadcast -a com.freekiosk.SR_TEST_WAKE -n com.freekiosk/.SantaRosaTestReceiver --ei seconds 90`
- `AndroidManifest.xml`: permiso `TURN_SCREEN_ON` y el receptor de prueba.
- `src/utils/santaRosaScreenBridge.ts` + `src/components/WebViewComponent.tsx`: el puente `window.fully` y la depuración remota del WebView (`chrome://inspect` o `adb forward` a `webview_devtools_remote_*`).

El paquete sigue siendo `com.freekiosk` para no romper los sticks ya instalados.

## Compilar (Windows)

JDK 17 y Android SDK (platform 36, build-tools 36.0.0, NDK 27.1.12297006, CMake 3.22.1). En `android/`:

```
copy gradle.properties.template gradle.properties
echo sdk.dir=C:/ruta/android-sdk > local.properties
gradlew.bat assembleRelease -PreactNativeArchitectures=arm64-v8a,armeabi-v7a
```

Si Gradle falla con `Unable to establish loopback connection`, usar una carpeta temporal simple (`TMP`/`TEMP` y `-Djava.io.tmpdir`). La primera compilación tarda ~30 min; las siguientes 1–3 min. Hoy el release se firma con la clave debug: para la flota hay que crear una clave propia (`FREEKIOSK_UPLOAD_*` en `gradle.properties`).
