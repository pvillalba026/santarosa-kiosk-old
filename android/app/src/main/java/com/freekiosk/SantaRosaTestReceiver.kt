package com.freekiosk

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Santa Rosa fork: prueba de despertar por alarma, solo desde adb (protegido con DUMP).
 *
 *   adb shell am broadcast -a com.freekiosk.SR_TEST_WAKE -n com.freekiosk/.SantaRosaTestReceiver --ei seconds 90
 *
 * Programa la alarma de encendido de FreeKiosk (setAlarmClock -> ScreenSchedulerReceiver) dentro
 * de `seconds` y apaga ya con lockNow(). Si la TV se prende sola, el despertar funciona.
 */
class SantaRosaTestReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val seconds = intent.getIntExtra("seconds", 90)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val wake = PendingIntent.getBroadcast(
            context, 7301,
            Intent(context, ScreenSchedulerReceiver::class.java).setAction(ScreenSchedulerReceiver.ACTION_SCREEN_WAKE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val show = PendingIntent.getActivity(context, 7302, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val at = System.currentTimeMillis() + seconds * 1000L
        am.setAlarmClock(AlarmManager.AlarmClockInfo(at, show), wake)
        Log.i("SantaRosaTest", "Alarma de despertar en ${seconds}s (canScheduleExact=${am.canScheduleExactAlarms()})")
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (dpm.isAdminActive(ComponentName(context, DeviceAdminReceiver::class.java))) {
            ScreenStateReceiver.markDeliberateScreenOff(context)
            dpm.lockNow()
            Log.i("SantaRosaTest", "lockNow()")
        }
    }
}
