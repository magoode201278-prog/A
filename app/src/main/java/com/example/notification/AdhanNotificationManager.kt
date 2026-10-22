package com.example.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.CityPrayerData
import java.util.Calendar

/**
 * Robust notification and alarm manager for Islamic Adhan and Prayer times.
 */
object AdhanNotificationManager {

    const val CHANNEL_ID_ADHAN = "munawwa_prayer_adhan_channel_v1"
    const val CHANNEL_ID_PRE_PRAYER = "munawwa_prayer_pre_alert_channel_v1"

    const val ACTION_ADHAN = "com.example.ACTION_ADHAN_ALARM"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_CITY_NAME = "extra_city_name"
    const val EXTRA_VOICE_ID = "extra_voice_id"
    const val EXTRA_IS_PRE_ALERT = "extra_is_pre_alert"

    private const val REQUEST_CODE_BASE = 1000

    /**
     * Create notification channels with high importance, lights, sound and vibration.
     */
    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .build()

            // Adhan Channel (High Importance with Sound & Vibration)
            val adhanChannel = NotificationChannel(
                CHANNEL_ID_ADHAN,
                "إشعارات وتنبيهات الأذان 🕌",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات فورية عند دخول وقت كل صلاة مع الأذان والاهتزاز"
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 800)
                setSound(soundUri, audioAttributes)
            }

            // Pre-prayer Reminder Channel
            val preChannel = NotificationChannel(
                CHANNEL_ID_PRE_PRAYER,
                "تنبيه الاستعداد للصلاة (قبل الأذان)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تذكير قبل موعد الصلاة بـ 15 دقيقة للوضوء والاستعداد"
                enableLights(true)
                enableVibration(true)
                setSound(soundUri, audioAttributes)
            }

            notificationManager.createNotificationChannel(adhanChannel)
            notificationManager.createNotificationChannel(preChannel)
        }
    }

    /**
     * Schedule exact alarms for daily prayers using AlarmManager.
     */
    fun scheduleAllPrayerAlarms(
        context: Context,
        prayerData: CityPrayerData,
        notificationStates: Map<String, Boolean>,
        isPreAlertEnabled: Boolean = true,
        voiceId: String = "makkah"
    ) {
        createNotificationChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val prayers = listOf(
            Pair("الفجر", prayerData.fajr),
            Pair("الظهر", prayerData.dhuhr),
            Pair("العصر", prayerData.asr),
            Pair("المغرب", prayerData.maghrib),
            Pair("العشاء", prayerData.isha)
        )

        val now = System.currentTimeMillis()

        prayers.forEachIndexed { index, (prayerName, rawTime) ->
            val isEnabled = notificationStates[prayerName] ?: true
            val requestCode = REQUEST_CODE_BASE + index

            if (!isEnabled) {
                // Cancel existing alarm if disabled by user
                val cancelIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                    action = ACTION_ADHAN
                }
                val pending = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    cancelIntent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                pending?.let { alarmManager.cancel(it) }
                return@forEachIndexed
            }

            // Calculate alarm time
            val prayerMillis = calculateNextOccurrence(rawTime, now)

            val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                action = ACTION_ADHAN
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_CITY_NAME, prayerData.cityNameAr)
                putExtra(EXTRA_VOICE_ID, voiceId)
                putExtra(EXTRA_IS_PRE_ALERT, false)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        prayerMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        prayerMillis,
                        pendingIntent
                    )
                }
            } catch (_: SecurityException) {
                // In case exact alarm permission is restricted on specific OEM
                alarmManager.set(AlarmManager.RTC_WAKEUP, prayerMillis, pendingIntent)
            }

            // Schedule pre-prayer alert (15 minutes before) if enabled
            if (isPreAlertEnabled) {
                val prePrayerMillis = prayerMillis - (15 * 60 * 1000L)
                if (prePrayerMillis > now) {
                    val preIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                        action = ACTION_ADHAN
                        putExtra(EXTRA_PRAYER_NAME, prayerName)
                        putExtra(EXTRA_CITY_NAME, prayerData.cityNameAr)
                        putExtra(EXTRA_VOICE_ID, voiceId)
                        putExtra(EXTRA_IS_PRE_ALERT, true)
                    }
                    val prePendingIntent = PendingIntent.getBroadcast(
                        context,
                        requestCode + 50,
                        preIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                prePrayerMillis,
                                prePendingIntent
                            )
                        } else {
                            alarmManager.set(AlarmManager.RTC_WAKEUP, prePrayerMillis, prePendingIntent)
                        }
                    } catch (_: SecurityException) {
                        alarmManager.set(AlarmManager.RTC_WAKEUP, prePrayerMillis, prePendingIntent)
                    }
                }
            }
        }
    }

    /**
     * Build and post the actual Adhan notification on screen.
     */
    fun showAdhanNotification(
        context: Context,
        prayerName: String,
        cityName: String,
        voiceId: String = "makkah",
        isPreAlert: Boolean = false
    ) {
        createNotificationChannels(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Intent to open app directly to Prayer tab
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            context,
            prayerName.hashCode(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title: String
        val text: String
        val channelId: String

        if (isPreAlert) {
            channelId = CHANNEL_ID_PRE_PRAYER
            title = "اقترب موعد صلاة $prayerName ⏳"
            text = "متبقي 15 دقيقة على موعد الأذان في $cityName • استعد للوضوء والصلاة"
        } else {
            channelId = CHANNEL_ID_ADHAN
            title = "حان الآن موعد أذان $prayerName 🕌"
            text = "الله أكبر، الله أكبر • حيّ على الصلاة، حيّ على الفلاح في $cityName"
        }

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_app_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$text\nتقبّل الله منا ومنكم صالح الأعمال."))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pendingOpen)
            .setAutoCancel(true)
            .setSound(soundUri)
            .setVibrate(longArrayOf(0, 500, 250, 500, 250, 1000))
            .addAction(R.drawable.ic_app_foreground, "فتح التطبيق 📱", pendingOpen)
            .build()

        val notificationId = if (isPreAlert) 2000 + prayerName.hashCode() else 1000 + prayerName.hashCode()
        notificationManager.notify(notificationId, notification)
    }

    /**
     * Send an instant test Adhan notification so the user can test their notifications & sound right away!
     */
    fun sendTestAdhanNotification(context: Context, prayerName: String = "الظهر", cityName: String = "مكة المكرمة") {
        showAdhanNotification(
            context = context,
            prayerName = prayerName,
            cityName = cityName,
            voiceId = "makkah",
            isPreAlert = false
        )
    }

    private fun calculateNextOccurrence(timeStr: String, nowMillis: Long): Long {
        val parts = timeStr.trim().split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 12
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }
}
