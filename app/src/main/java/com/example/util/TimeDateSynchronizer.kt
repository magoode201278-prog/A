package com.example.util

import android.os.Build
import com.example.data.model.CityPrayerData
import com.example.data.model.PrayerAdjustment
import com.example.data.model.PrayerCalculationMethod
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Data model holding live synchronized date, time, and calendar information.
 */
data class SynchronizedTimeState(
    val timestampMillis: Long = System.currentTimeMillis(),
    val timeFormatted12: String = "12:00:00 ص",
    val timeFormatted24: String = "00:00:00",
    val timeShort12: String = "12:00 ص",
    val secondsFormatted: String = "00",
    val dayOfWeekAr: String = "الأحد",
    val gregorianDay: Int = 1,
    val gregorianMonthNameAr: String = "يناير",
    val gregorianYear: Int = 2026,
    val gregorianFormatted: String = "الأحد، 1 يناير 2026",
    val hijriDay: Int = 1,
    val hijriMonthNameAr: String = "محرم",
    val hijriYear: Int = 1448,
    val hijriFormatted: String = "1 محرم 1448 هـ",
    val hijriOffsetDays: Int = 0,
    val timeZoneDisplayName: String = "توقيت مكة المكرمة",
    val isLiveSynced: Boolean = true
)

/**
 * Detailed information for the upcoming prayer with live ticking countdown.
 */
data class NextPrayerInfo(
    val nextPrayerName: String = "الفجر",
    val nextPrayerTime: String = "05:00",
    val nextPrayerTimeFormatted12: String = "05:00 ص",
    val currentPrayerName: String = "العشاء",
    val remainingMillis: Long = 0L,
    val remainingHours: Long = 0L,
    val remainingMinutes: Long = 0L,
    val remainingSeconds: Long = 0L,
    val countdownFormatted: String = "00:00:00",
    val countdownLabelAr: String = "متبقي 00:00:00",
    val progressFraction: Float = 0f
)

/**
 * Utility to calculate synchronized time, Gregorian/Hijri calendars, and prayer countdowns.
 */
object TimeDateSynchronizer {

    private val HIJRI_MONTHS = listOf(
        "مُحَرَّم",
        "صَفَر",
        "رَبِيع الأَوَّل",
        "رَبِيع الآخِر",
        "جُمَادَى الأُولَى",
        "جُمَادَى الآخِرَة",
        "رَجَب",
        "شَعْبَان",
        "رَمَضَان",
        "شَوَّال",
        "ذُو القَعْدَة",
        "ذُو الحِجَّة"
    )

    private val GREGORIAN_MONTHS = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val DAYS_OF_WEEK_AR = listOf(
        "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"
    )

    /**
     * Build the live synchronized time & calendar state.
     */
    fun getSynchronizedTimeState(
        hijriOffsetDays: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): SynchronizedTimeState {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = nowMillis

        val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
        val hour12 = calendar.get(Calendar.HOUR)
        val displayHour12 = if (hour12 == 0) 12 else hour12
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)
        val isPm = calendar.get(Calendar.AM_PM) == Calendar.PM
        val amPmAr = if (isPm) "م" else "ص"

        val time12 = String.format(Locale.US, "%02d:%02d:%02d %s", displayHour12, minute, second, amPmAr)
        val time24 = String.format(Locale.US, "%02d:%02d:%02d", hour24, minute, second)
        val timeShort12 = String.format(Locale.US, "%02d:%02d %s", displayHour12, minute, amPmAr)
        val secondsStr = String.format(Locale.US, "%02d", second)

        // Day of week
        val dayOfWeekIdx = calendar.get(Calendar.DAY_OF_WEEK) - 1 // Calendar.SUNDAY = 1
        val dayOfWeekAr = DAYS_OF_WEEK_AR.getOrElse(dayOfWeekIdx) { "اليوم" }

        // Gregorian
        val gYear = calendar.get(Calendar.YEAR)
        val gMonthIdx = calendar.get(Calendar.MONTH) // 0-based
        val gDay = calendar.get(Calendar.DAY_OF_MONTH)
        val gMonthNameAr = GREGORIAN_MONTHS.getOrElse(gMonthIdx) { "" }
        val gregorianFormatted = "$dayOfWeekAr، $gDay $gMonthNameAr $gYear"

        // Hijri
        val (hYear, hMonth, hDay) = calculateHijriDate(calendar, hijriOffsetDays)
        val hMonthNameAr = HIJRI_MONTHS.getOrElse(hMonth - 1) { "هجري" }
        val hijriFormatted = "$hDay $hMonthNameAr $hYear هـ"

        // TimeZone
        val timeZone = TimeZone.getDefault()
        val tzDisplay = if (timeZone.id.contains("Riyadh") || timeZone.id.contains("Mecca")) {
            "توقيت مكة المكرمة"
        } else {
            timeZone.getDisplayName(timeZone.inDaylightTime(Date(nowMillis)), TimeZone.SHORT, Locale.forLanguageTag("ar"))
                ?: timeZone.id
        }

        return SynchronizedTimeState(
            timestampMillis = nowMillis,
            timeFormatted12 = time12,
            timeFormatted24 = time24,
            timeShort12 = timeShort12,
            secondsFormatted = secondsStr,
            dayOfWeekAr = dayOfWeekAr,
            gregorianDay = gDay,
            gregorianMonthNameAr = gMonthNameAr,
            gregorianYear = gYear,
            gregorianFormatted = gregorianFormatted,
            hijriDay = hDay,
            hijriMonthNameAr = hMonthNameAr,
            hijriYear = hYear,
            hijriFormatted = hijriFormatted,
            hijriOffsetDays = hijriOffsetDays,
            timeZoneDisplayName = tzDisplay,
            isLiveSynced = true
        )
    }

    /**
     * Compute Hijri date with offset, prioritizing Android ICU IslamicCalendar,
     * with an exact astronomical algorithmic fallback.
     */
    private fun calculateHijriDate(calendar: Calendar, offsetDays: Int): Triple<Int, Int, Int> {
        val calWithOffset = calendar.clone() as Calendar
        if (offsetDays != 0) {
            calWithOffset.add(Calendar.DAY_OF_MONTH, offsetDays)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                val icuCal = android.icu.util.IslamicCalendar()
                icuCal.time = calWithOffset.time
                val year = icuCal.get(android.icu.util.Calendar.YEAR)
                val month = icuCal.get(android.icu.util.Calendar.MONTH) + 1 // 1-based
                val day = icuCal.get(android.icu.util.Calendar.DAY_OF_MONTH)
                if (year in 1400..1550 && month in 1..12 && day in 1..30) {
                    return Triple(year, month, day)
                }
            } catch (_: Throwable) {
                // Ignore and use algorithmic fallback below
            }
        }

        // Algorithmic conversion (Kuwaiti algorithm)
        return algorithmicGregorianToHijri(
            calWithOffset.get(Calendar.YEAR),
            calWithOffset.get(Calendar.MONTH) + 1,
            calWithOffset.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun algorithmicGregorianToHijri(year: Int, month: Int, day: Int): Triple<Int, Int, Int> {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + (a / 4)
        val jd = (365.25 * (y + 4716)).toLong() + (30.6001 * (m + 1)).toLong() + day + b - 1524

        val epoch = 1948440L
        val l = jd - epoch + 10632
        val n = (l - 1) / 10631
        var l2 = l - 10631 * n + 354
        val j = (((10985 - l2) / 5316) * ((50 * l2) / 17719) + (l2 / 5670) * ((43 * l2) / 15238)).toInt()
        l2 = l2 - (((30 - j) / 15) * ((17719 * j) / 50) + (j / 16) * ((15238 * j) / 43)) + 29
        val hMonth = ((24 * l2) / 709).toInt()
        val hDay = (l2 - (709 * hMonth) / 24).toInt()
        val hYear = (30 * n + j - 30).toInt()

        val safeMonth = hMonth.coerceIn(1, 12)
        val safeDay = hDay.coerceIn(1, 30)
        return Triple(hYear, safeMonth, safeDay)
    }

    /**
     * Dynamically calculates accurate daily prayer times using solar astronomical algorithms
     * for any date, latitude, longitude, and calculation method.
     */
    fun computeAstronomicalPrayerTimes(
        baseData: CityPrayerData,
        dateMillis: Long = System.currentTimeMillis(),
        method: PrayerCalculationMethod = PrayerCalculationMethod.UMM_AL_QURA,
        adjustments: PrayerAdjustment = PrayerAdjustment()
    ): CityPrayerData {
        val cal = Calendar.getInstance()
        cal.timeInMillis = dateMillis

        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val latRad = Math.toRadians(baseData.latitude)
        val lng = baseData.longitude
        val tz = baseData.timeZoneOffsetHours

        // Solar astronomical calculations
        val gamma = 2.0 * Math.PI / 365.25 * (dayOfYear - 1)

        val declination = 0.006918 - 0.399912 * Math.cos(gamma) + 0.070257 * Math.sin(gamma) -
                0.006758 * Math.cos(2 * gamma) + 0.000907 * Math.sin(2 * gamma) -
                0.002697 * Math.cos(3 * gamma) + 0.00148 * Math.sin(3 * gamma)

        val eqTime = 229.18 * (0.000075 + 0.001868 * Math.cos(gamma) - 0.032077 * Math.sin(gamma) -
                0.014615 * Math.cos(2 * gamma) - 0.040849 * Math.sin(2 * gamma))

        val noon = 12.0 + tz - (lng / 15.0) - (eqTime / 60.0)

        fun hourAngle(angleDeg: Double): Double? {
            val angleRad = Math.toRadians(angleDeg)
            val cosHA = (Math.sin(-angleRad) - Math.sin(latRad) * Math.sin(declination)) /
                    (Math.cos(latRad) * Math.cos(declination))
            return if (cosHA in -1.0..1.0) Math.toDegrees(Math.acos(cosHA)) / 15.0 else null
        }

        val sunHA = hourAngle(0.833) ?: 6.0
        val sunriseHours = noon - sunHA
        val sunsetHours = noon + sunHA

        val fajrHA = hourAngle(method.fajrAngle) ?: (sunHA + 1.5)
        val fajrHours = noon - fajrHA

        val diffLatDec = Math.abs(latRad - declination)
        val asrAngleRad = Math.atan(1.0 + Math.tan(diffLatDec))
        val asrAltDeg = Math.toDegrees(Math.PI / 2.0 - asrAngleRad)
        val asrHA = hourAngle(-asrAltDeg) ?: (sunHA * 0.6)
        val asrHours = noon + asrHA

        val maghribHours = sunsetHours + (3.0 / 60.0) // 3 minutes buffer

        val ishaHours = if (method.ishaFixedMinutes != null) {
            maghribHours + (method.ishaFixedMinutes.toDouble() / 60.0)
        } else {
            val ishaHA = hourAngle(method.ishaAngle ?: 17.5) ?: (sunHA + 1.5)
            noon + ishaHA
        }

        fun formatHours(hours: Double, offsetMins: Int): String {
            val totalMins = (hours * 60.0).roundToInt() + offsetMins
            val positiveMins = ((totalMins % 1440) + 1440) % 1440
            val h = positiveMins / 60
            val m = positiveMins % 60
            return String.format(Locale.US, "%02d:%02d", h, m)
        }

        return baseData.copy(
            fajr = formatHours(fajrHours, adjustments.fajrOffsetMinutes),
            sunrise = formatHours(sunriseHours, 0),
            dhuhr = formatHours(noon, adjustments.dhuhrOffsetMinutes),
            asr = formatHours(asrHours, adjustments.asrOffsetMinutes),
            maghrib = formatHours(maghribHours, adjustments.maghribOffsetMinutes),
            isha = formatHours(ishaHours, adjustments.ishaOffsetMinutes)
        )
    }

    /**
     * Compute the next upcoming prayer and live ticking countdown based on city prayer times.
     */
    fun calculateNextPrayer(
        prayerData: CityPrayerData,
        nowMillis: Long = System.currentTimeMillis()
    ): NextPrayerInfo {
        val todayCalendar = Calendar.getInstance()
        todayCalendar.timeInMillis = nowMillis

        fun parseTimeToMillis(timeStr: String, dayOffset: Int = 0): Long {
            val parts = timeStr.trim().split(":")
            val hour = parts.getOrNull(0)?.toIntOrNull() ?: 12
            val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val cal = todayCalendar.clone() as Calendar
            if (dayOffset != 0) {
                cal.add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, minute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        fun format12(timeStr: String): String {
            val parts = timeStr.trim().split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
            val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val isPm = h >= 12
            val displayH = if (h % 12 == 0) 12 else h % 12
            val suffix = if (isPm) "م" else "ص"
            return String.format(Locale.US, "%02d:%02d %s", displayH, m, suffix)
        }

        data class PrayerPoint(val name: String, val rawTime: String, val timestamp: Long)

        val fajrToday = parseTimeToMillis(prayerData.fajr, 0)
        val sunriseToday = parseTimeToMillis(prayerData.sunrise, 0)
        val dhuhrToday = parseTimeToMillis(prayerData.dhuhr, 0)
        val asrToday = parseTimeToMillis(prayerData.asr, 0)
        val maghribToday = parseTimeToMillis(prayerData.maghrib, 0)
        val ishaToday = parseTimeToMillis(prayerData.isha, 0)
        val fajrTomorrow = parseTimeToMillis(prayerData.fajr, 1)
        val ishaYesterday = parseTimeToMillis(prayerData.isha, -1)

        val schedule = listOf(
            PrayerPoint("الفجر", prayerData.fajr, fajrToday),
            PrayerPoint("الشروق", prayerData.sunrise, sunriseToday),
            PrayerPoint("الظهر", prayerData.dhuhr, dhuhrToday),
            PrayerPoint("العصر", prayerData.asr, asrToday),
            PrayerPoint("المغرب", prayerData.maghrib, maghribToday),
            PrayerPoint("العشاء", prayerData.isha, ishaToday)
        )

        var nextPoint: PrayerPoint? = null
        var prevPoint: PrayerPoint? = null

        for (i in schedule.indices) {
            if (schedule[i].timestamp > nowMillis) {
                nextPoint = schedule[i]
                prevPoint = if (i > 0) schedule[i - 1] else PrayerPoint("العشاء", prayerData.isha, ishaYesterday)
                break
            }
        }

        if (nextPoint == null) {
            // After Isha -> Next is tomorrow's Fajr
            nextPoint = PrayerPoint("الفجر", prayerData.fajr, fajrTomorrow)
            prevPoint = schedule.last()
        }

        val remainingMillis = (nextPoint.timestamp - nowMillis).coerceAtLeast(0L)
        val remainingHours = remainingMillis / (1000 * 60 * 60)
        val remainingMinutes = (remainingMillis / (1000 * 60)) % 60
        val remainingSeconds = (remainingMillis / 1000) % 60

        val countdownFormatted = String.format(
            Locale.US,
            "%02d:%02d:%02d",
            remainingHours,
            remainingMinutes,
            remainingSeconds
        )

        val countdownLabel = if (remainingHours > 0) {
            "متبقي $remainingHours س و $remainingMinutes د و $remainingSeconds ث"
        } else {
            "متبقي $remainingMinutes د و $remainingSeconds ث"
        }

        val totalInterval = (nextPoint.timestamp - (prevPoint?.timestamp ?: nowMillis)).coerceAtLeast(1L)
        val elapsed = (nowMillis - (prevPoint?.timestamp ?: nowMillis)).coerceAtLeast(0L)
        val progress = (elapsed.toFloat() / totalInterval.toFloat()).coerceIn(0f, 1f)

        return NextPrayerInfo(
            nextPrayerName = nextPoint.name,
            nextPrayerTime = nextPoint.rawTime,
            nextPrayerTimeFormatted12 = format12(nextPoint.rawTime),
            currentPrayerName = prevPoint?.name ?: "الصلاة",
            remainingMillis = remainingMillis,
            remainingHours = remainingHours,
            remainingMinutes = remainingMinutes,
            remainingSeconds = remainingSeconds,
            countdownFormatted = countdownFormatted,
            countdownLabelAr = countdownLabel,
            progressFraction = progress
        )
    }
}
