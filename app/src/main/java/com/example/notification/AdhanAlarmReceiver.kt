package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver triggered by AlarmManager when an Adhan or Pre-prayer time arrives.
 */
class AdhanAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(AdhanNotificationManager.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val cityName = intent.getStringExtra(AdhanNotificationManager.EXTRA_CITY_NAME) ?: "مدينتك"
        val voiceId = intent.getStringExtra(AdhanNotificationManager.EXTRA_VOICE_ID) ?: "makkah"
        val isPreAlert = intent.getBooleanExtra(AdhanNotificationManager.EXTRA_IS_PRE_ALERT, false)

        AdhanNotificationManager.showAdhanNotification(
            context = context,
            prayerName = prayerName,
            cityName = cityName,
            voiceId = voiceId,
            isPreAlert = isPreAlert
        )
    }
}
