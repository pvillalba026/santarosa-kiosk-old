package com.freekiosk

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log

/**
 * Santa Rosa fork: vuelve a traer FreeKiosk al frente cuando el equipo se despierta.
 *
 * En Google TV, al salir del reposo aparece la pantalla de inicio del sistema y FreeKiosk
 * queda atrás; Google TV no deja reemplazar el inicio. Se lanza MainActivity enseguida y de
 * nuevo unos segundos después, porque el inicio de Google TV suele dibujarse un poco tarde.
 *
 * Arrancar una actividad desde segundo plano en Android 10+ necesita el permiso
 * "mostrar sobre otras apps" (SYSTEM_ALERT_WINDOW); en el stick se da por adb:
 *   adb shell appops set com.freekiosk SYSTEM_ALERT_WINDOW allow
 */
object SantaRosaForeground {
    private const val TAG = "SantaRosaForeground"
    private val DELAYS_MS = longArrayOf(0L, 2_000L, 5_000L)

    fun bringToFront(context: Context, reason: String) {
        val appCtx = context.applicationContext
        val handler = Handler(Looper.getMainLooper())
        for (delay in DELAYS_MS) {
            handler.postDelayed({
                try {
                    appCtx.startActivity(
                        Intent(appCtx, MainActivity::class.java).addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                        )
                    )
                    Log.d(TAG, "MainActivity al frente ($reason, +${delay}ms)")
                } catch (e: Exception) {
                    Log.w(TAG, "No se pudo traer al frente ($reason): ${e.message}")
                }
            }, delay)
        }
    }
}
