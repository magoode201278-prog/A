package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.repository.BuiltInData

/**
 * Reschedules prayer time notifications after device reboots or app updates.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val prefs = context.getSharedPreferences("munawwa_app_prefs", Context.MODE_PRIVATE)
            val cityName = prefs.getString("selected_city_name", "مكة المكرمة") ?: "مكة المكرمة"
            val baseData = BuiltInData.citiesPrayerData.find { it.cityNameAr == cityName }
                ?: BuiltInData.citiesPrayerData.first()

            val defaultNotificationStates = mapOf(
                "الفجر" to true,
                "الظهر" to true,
                "العصر" to true,
                "المغرب" to true,
                "العشاء" to true
            )

            AdhanNotificationManager.scheduleAllPrayerAlarms(
                context = context,
                prayerData = baseData,
                notificationStates = defaultNotificationStates,
                isPreAlertEnabled = prefs.getBoolean("is_pre_prayer_alert", true),
                voiceId = prefs.getString("adhan_voice_id", "makkah") ?: "makkah"
            )
        }
    }
}
