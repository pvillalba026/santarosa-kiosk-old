// Santa Rosa fork: puente para que la página pida apagar y prender la pantalla.
//
// Imita la parte de la interfaz `window.fully` de Fully Kiosk que usa el reproductor de
// Santa Rosa (public/player/fully.js): turnScreenOff, turnScreenOn, bringToForeground y bind.
// Así el reproductor funciona sin cambios. Se inyecta antes de que cargue la página porque el
// reproductor lee `window.fully` al arrancar. Si la página ya trae su propio `window.fully`
// (Fully de verdad), no se toca.
//
// turnScreenOff llama a KioskModule.turnScreenOff, que usa DevicePolicyManager.lockNow() si
// FreeKiosk es Device Admin: el stick entra en reposo y la TV se apaga por HDMI-CEC.
export const SCREEN_BRIDGE_MESSAGE = 'FK_SCREEN';

export const SCREEN_BRIDGE_JS = `
(function() {
  // Solo la página principal: también se inyecta en los iframes.
  if (window.fully || window !== window.top) return;
  function send(op) {
    try {
      window.ReactNativeWebView.postMessage(JSON.stringify({ type: '${SCREEN_BRIDGE_MESSAGE}', op: op }));
    } catch (e) {}
  }
  window.fully = {
    freekiosk: true,
    turnScreenOff: function() { send('off'); },
    turnScreenOn: function() { send('on'); },
    bringToForeground: function() { send('front'); },
    bind: function() {}
  };
})();
true;
`;
