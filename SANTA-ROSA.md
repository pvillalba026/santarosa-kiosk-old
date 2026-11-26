# Fork de FreeKiosk para las pantallas de Santa Rosa

Fork de [RushB-fr/freekiosk](https://github.com/RushB-fr/freekiosk) (MIT) para los Xiaomi TV Stick 4K 2.ª gen
(Google TV, Android 14), en lugar de Fully Kiosk. Sin Device Owner (el stick tiene cuenta de Google): se usa **Device Admin**.

## Qué ya traía FreeKiosk y qué agrega el fork

| Necesidad | Dónde |
|---|---|
| Apagar de verdad (`lockNow()`, política force-lock) | Upstream: `ScreenController.turnScreenOff` y `KioskModule.turnScreenOff` ya usan `lockNow()` con Device Admin activo. Solo hay que activarlo (ver abajo). |
| Encendido/apagado programado con alarmas exactas | Upstream: Screen Scheduler (`KioskModule.scheduleScreenWake/Sleep`, `setAlarmClock`, `ScreenSchedulerReceiver` con wake lock `ACQUIRE_CAUSES_WAKEUP`). Sin Device Admin cae en brillo 0 + capa negra; con Device Admin hace `lockNow()`. |
| Volver al frente al despertar (Google TV muestra su inicio) | **Fork**: `SantaRosaForeground.kt`, llamado en `ScreenStateReceiver` (SCREEN_ON) y `ScreenSchedulerReceiver` (alarma de encendido). |
| La página pide apagar/prender | **Fork**: `src/utils/santaRosaScreenBridge.ts` inyecta un `window.fully` mínimo (`turnScreenOff/On`, `bringToForeground`, `bind`) y `WebViewComponent.tsx` lo pasa a `KioskModule`. El reproductor (`public/player/fully.js`) funciona sin cambios. |
| Video con sonido automático | Upstream: `mediaPlaybackRequiresUserAction={false}` en el WebView. |

Todo cambio del fork lleva el comentario `Santa Rosa fork` para encontrarlo al traer versiones nuevas:
`git fetch upstream && git merge upstream/main`.

## Preparar un stick (por adb)

```
adb install -r app-release.apk
adb shell dpm set-active-admin com.freekiosk/.DeviceAdminReceiver
adb shell appops set com.freekiosk SYSTEM_ALERT_WINDOW allow
adb shell cmd appops set com.freekiosk SCHEDULE_EXACT_ALARM allow
```

En FreeKiosk: URL `https://pantallas.santarosa.lat/player/`, y en Screen Scheduler el horario de la sucursal.
