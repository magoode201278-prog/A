package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.example.data.model.CityPrayerData
import com.example.data.repository.BuiltInData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class DetectedLocationResult(
    val success: Boolean,
    val prayerData: CityPrayerData?,
    val errorMessage: String? = null
)

/**
 * Helper to fetch device coordinates via LocationManager, reverse-geocode location,
 * calculate Qibla direction, and construct CityPrayerData for astronomical calculation.
 */
object LocationHelper {

    // Coordinates of Holy Kaaba in Makkah Al-Mukarramah
    const val KAABA_LATITUDE = 21.4225
    const val KAABA_LONGITUDE = 39.8262

    /**
     * Compute exact Qibla direction in degrees relative to true North (0-360)
     * using the Great Circle spherical trigonometry formula.
     */
    fun calculateQiblaAngle(latitude: Double, longitude: Double): Float {
        val latRad = Math.toRadians(latitude)
        val lngRad = Math.toRadians(longitude)
        val kaabaLatRad = Math.toRadians(KAABA_LATITUDE)
        val kaabaLngRad = Math.toRadians(KAABA_LONGITUDE)

        val deltaLng = kaabaLngRad - lngRad

        val y = sin(deltaLng)
        val x = cos(latRad) * tan(kaabaLatRad) - sin(latRad) * cos(deltaLng)

        var qiblaDegrees = Math.toDegrees(atan2(y, x))
        qiblaDegrees = (qiblaDegrees + 360.0) % 360.0
        return qiblaDegrees.toFloat()
    }

    /**
     * Approximate distance to Makkah in kilometers.
     */
    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Int {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LATITUDE - latitude)
        val dLng = Math.toRadians(KAABA_LONGITUDE - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LATITUDE)) *
                sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return (earthRadiusKm * c).toInt()
    }

    /**
     * Fetch user's current GPS/Network location and reverse-geocode to CityPrayerData.
     */
    @SuppressLint("MissingPermission")
    suspend fun detectCurrentLocation(context: Context): DetectedLocationResult = withContext(Dispatchers.IO) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext DetectedLocationResult(
                success = false,
                prayerData = null,
                errorMessage = "خدمة تحديد الموقع غير متوفرة على هذا الجهاز"
            )

        var bestLocation: Location? = null

        // Check GPS Provider
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                bestLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            }
        } catch (_: SecurityException) {
            return@withContext DetectedLocationResult(
                success = false,
                prayerData = null,
                errorMessage = "يرجى منح إذن الوصول إلى الموقع الجغرافي لحساب المواقيت بدقة"
            )
        }

        // Check Network Provider if GPS is null
        if (bestLocation == null) {
            try {
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    bestLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                }
            } catch (_: Throwable) {
                // Ignore and proceed
            }
        }

        // Check Passive Provider as final fallback
        if (bestLocation == null) {
            try {
                bestLocation = locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            } catch (_: Throwable) {
                // Ignore
            }
        }

        val location = bestLocation
        if (location == null) {
            // If GPS is disabled or no fix, find closest city from database as graceful fallback
            return@withContext DetectedLocationResult(
                success = false,
                prayerData = null,
                errorMessage = "تعذر الحصول على إحداثيات GPS الحالية. تأكد من تفعيل خدمة الموقع."
            )
        }

        val lat = location.latitude
        val lng = location.longitude
        val qibla = calculateQiblaAngle(lat, lng)

        // TimeZone Offset
        val tz = TimeZone.getDefault()
        val tzOffsetHours = tz.getOffset(System.currentTimeMillis()) / 3600000.0

        // Reverse Geocoding
        var detectedCityName = "موقعي الحالي"
        var detectedCountryName = "موقع GPS"
        var countryCode = "GPS"
        var flagEmoji = "📍"

        try {
            if (Geocoder.isPresent()) {
                val geocoder = Geocoder(context, Locale.forLanguageTag("ar"))
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                val address = addresses?.firstOrNull()
                if (address != null) {
                    val locality = address.locality ?: address.subAdminArea ?: address.adminArea
                    if (!locality.isNullOrBlank()) {
                        detectedCityName = locality
                    }
                    val country = address.countryName
                    if (!country.isNullOrBlank()) {
                        detectedCountryName = country
                    }
                    val code = address.countryCode
                    if (!code.isNullOrBlank()) {
                        countryCode = code
                        flagEmoji = getFlagEmojiForCountry(code)
                    }
                }
            }
        } catch (_: Throwable) {
            // Geocoder failed or offline; check if close to any known city
            val closestCity = findClosestKnownCity(lat, lng)
            if (closestCity != null) {
                detectedCityName = closestCity.cityNameAr
                detectedCountryName = closestCity.countryAr
                countryCode = closestCity.countryCode
                flagEmoji = closestCity.flagEmoji
            }
        }

        // Temporary base times to be recalculated astronomically
        val baseData = CityPrayerData(
            cityNameAr = detectedCityName,
            cityNameEn = "Current Location",
            countryAr = detectedCountryName,
            countryEn = "GPS Location",
            countryCode = countryCode,
            flagEmoji = flagEmoji,
            fajr = "05:00",
            sunrise = "06:15",
            dhuhr = "12:15",
            asr = "15:30",
            maghrib = "18:00",
            isha = "19:30",
            qiblaAngle = qibla,
            latitude = lat,
            longitude = lng,
            timeZoneOffsetHours = tzOffsetHours,
            isGpsLocation = true
        )

        return@withContext DetectedLocationResult(
            success = true,
            prayerData = baseData
        )
    }

    private fun findClosestKnownCity(lat: Double, lng: Double): CityPrayerData? {
        var minDistance = Double.MAX_VALUE
        var closest: CityPrayerData? = null

        BuiltInData.citiesPrayerData.forEach { city ->
            val dLat = Math.toRadians(city.latitude - lat)
            val dLng = Math.toRadians(city.longitude - lng)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                    cos(Math.toRadians(lat)) * cos(Math.toRadians(city.latitude)) *
                    sin(dLng / 2) * sin(dLng / 2)
            val dist = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
            if (dist < minDistance) {
                minDistance = dist
                closest = city
            }
        }
        return closest
    }

    private fun getFlagEmojiForCountry(code: String): String {
        if (code.length != 2) return "📍"
        val firstChar = Character.codePointAt(code.uppercase(), 0) - 0x41 + 0x1F1E6
        val secondChar = Character.codePointAt(code.uppercase(), 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(firstChar)) + String(Character.toChars(secondChar))
    }
}
