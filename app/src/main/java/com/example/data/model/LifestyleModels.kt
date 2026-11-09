package com.example.data.model

data class PrayerTime(
    val nameAr: String,
    val time: String,
    val isNext: Boolean = false
)

data class CityPrayerData(
    val cityNameAr: String,
    val cityNameEn: String = cityNameAr,
    val countryAr: String,
    val countryEn: String = countryAr,
    val countryCode: String = "SA",
    val flagEmoji: String = "🇸🇦",
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val qiblaAngle: Float, // Angle in degrees relative to North
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val timeZoneOffsetHours: Double = 3.0,
    val isGpsLocation: Boolean = false
)

data class PrayerAdjustment(
    val fajrOffsetMinutes: Int = 0,
    val dhuhrOffsetMinutes: Int = 0,
    val asrOffsetMinutes: Int = 0,
    val maghribOffsetMinutes: Int = 0,
    val ishaOffsetMinutes: Int = 0
)

enum class PrayerCalculationMethod(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val fajrAngle: Double,
    val ishaFixedMinutes: Int? = null,
    val ishaAngle: Double? = null
) {
    UMM_AL_QURA("UMM_AL_QURA", "تقويم أم القرى (مكة المكرمة)", "المعتمد رسمياً في المملكة العربية السعودية والخليج العربي", 18.5, ishaFixedMinutes = 90),
    EGYPTIAN("EGYPTIAN", "الهيئة المصرية العامة للمساحة", "المعتمد رسمياً في جمهورية مصر العربية وأفريقيا", 19.5, ishaAngle = 17.5),
    MUSLIM_WORLD_LEAGUE("MWL", "رابطة العالم الإسلامي", "المعتمد في أوروبا والعديد من الدول الإسلامية", 18.0, ishaAngle = 17.0),
    DUBAI("DUBAI", "دائرة الشؤون الإسلامية بدبي", "المعتمد في دولة الإمارات العربية المتحدة", 18.2, ishaFixedMinutes = 90),
    KUWAIT("KUWAIT", "وزارة الأوقاف الكويتية", "المعتمد في دولة الكويت", 18.0, ishaAngle = 17.5),
    KARACHI("KARACHI", "جامعة العلوم الإسلامية بكراتشي", "المعتمد في باكستان والهند وبنغلاديش", 18.0, ishaAngle = 18.0)
}

data class CountryInfo(
    val code: String,
    val nameAr: String,
    val nameEn: String,
    val flag: String,
    val defaultCityAr: String
)

data class WeatherInfo(
    val cityName: String,
    val tempC: Int,
    val conditionAr: String,
    val humidityPercent: Int,
    val windSpeedKmH: Int,
    val tempMinC: Int,
    val tempMaxC: Int,
    val adviceAr: String
)

data class GreetingCardTemplate(
    val id: Int,
    val category: String, // جمعة مباركة, صباح الخير, مساء الخير, أدعية وبركة
    val title: String,
    val message: String,
    val senderDefault: String = "محبكم",
    val primaryColorHex: Long = 0xFF059669
)

data class FavoriteItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: String, // "deal", "news", "dhikr"
    val extraData: String = "",
    val savedAt: Long = System.currentTimeMillis()
)

data class QuranSurahItem(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val revelationTypeAr: String, // مكية / مدنية
    val ayahsCount: Int,
    val pageNumber: Int,
    val virtueAr: String,
    val contentAr: String,
    val bismillah: Boolean = true,
    val juzNumber: Int = 1,
    val tafseerAr: String = "",
    val hasSajdah: Boolean = false
)

data class HisnDuasItem(
    val id: String,
    val category: String,
    val title: String,
    val arabicText: String,
    val virtue: String,
    val reference: String,
    val targetCount: Int = 1
)

data class MonthlyPrayerDay(
    val dayNumber: Int,
    val dateGregorian: String,
    val dateHijri: String,
    val dayNameAr: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val isToday: Boolean = false
)

data class AppGuideModule(
    val id: String,
    val titleAr: String,
    val categoryAr: String,
    val iconEmoji: String,
    val summaryAr: String,
    val features: List<String>,
    val howToUseSteps: List<String>,
    val proTips: List<String>
)

data class AdhanAudioSetting(
    val id: String,
    val nameAr: String,
    val muadhinAr: String
)

enum class AppThemeMode(
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val iconEmoji: String
) {
    SYSTEM("تلقائي مع النظام", "System Default", "يتكيف تلقائياً مع وضع النظام بجهازك", "⚙️"),
    LIGHT("الوضع الفاتح", "Light Mode", "ألوان نهارية مشرقة وواضحة", "☀️"),
    DARK("الوضع الداكن (ليلي)", "Dark Mode", "مريح للعين في الإضاءة المنخفضة وموفر للبطارية", "🌙")
}

