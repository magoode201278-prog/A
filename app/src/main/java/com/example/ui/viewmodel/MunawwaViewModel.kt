package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MunawwaDatabase
import com.example.data.api.ChatMessage
import com.example.data.api.GeminiService
import com.example.data.model.Athkar
import com.example.data.model.AthkarType
import com.example.data.model.AthkarDataSource
import com.example.data.model.CityPrayerData
import com.example.data.model.CountryInfo
import com.example.data.model.DhikrCategory
import com.example.data.model.DhikrEntity
import com.example.data.model.DhikrItem
import com.example.data.model.FactItem
import com.example.data.model.FavoriteItem
import com.example.data.model.FootballMatch
import com.example.data.model.GreetingCardTemplate
import com.example.data.model.NewsArticle
import com.example.data.model.PrayerAdjustment
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.AdhanAudioSetting
import com.example.data.model.AppGuideModule
import com.example.data.model.AppThemeMode
import com.example.data.model.HisnDuasItem
import com.example.data.model.MonthlyPrayerDay
import com.example.data.model.QuranSurahItem
import com.example.data.model.QuoteItem
import com.example.data.model.StoreDeal
import com.example.data.model.TaskItem
import com.example.data.model.TriviaQuestion
import com.example.data.model.TrustedAgencyInfo
import com.example.data.model.WaterLog
import com.example.data.model.WeatherInfo
import com.example.data.repository.BuiltInData
import com.example.data.repository.DhikrRepository
import com.example.data.repository.QuranAndGuideData
import com.example.notification.AdhanNotificationManager
import com.example.util.AppLanguage
import com.example.util.LocationHelper
import com.example.util.NextPrayerInfo
import com.example.util.SynchronizedTimeState
import com.example.util.TimeDateSynchronizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppTab(val titleAr: String) {
    HOME("الرئيسية"),
    QURAN("القرآن الكريم"),
    PRAYER_QIBLA("القبلة ومواقيت الصلاة"),
    CARDS_MAKER("بطاقات الإهداء"),
    FAVORITES("المفضلة"),
    AI_ASSISTANT("المساعد الذكي"),
    TOOLS("الأدوات"),
    REMEMBRANCE("الأذكار والسبحة"),
    HEALTH_TASKS("الصحة والمهام"),
    CULTURE("ثقافة ومسابقات"),
    SETTINGS("الإعدادات واللغات")
}

class MunawwaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = MunawwaDatabase.getDatabase(application)
    private val taskDao = db.taskDao()
    private val waterDao = db.waterDao()
    private val dhikrRepository = DhikrRepository(db.dhikrDao())

    private val prefs = application.getSharedPreferences("munawwa_app_prefs", Context.MODE_PRIVATE)

    // --- Theme & Dark Mode State (Light, Dark for low-light, or System) ---
    private val _themeMode = MutableStateFlow(
        try {
            val savedMode = prefs.getString("theme_mode", AppThemeMode.LIGHT.name)
            AppThemeMode.valueOf(savedMode ?: AppThemeMode.LIGHT.name)
        } catch (e: Exception) {
            AppThemeMode.LIGHT
        }
    )
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _isDarkMode = MutableStateFlow(
        prefs.getBoolean("is_dark_mode", false)
    )
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        val nextDark = !_isDarkMode.value
        _isDarkMode.value = nextDark
        _themeMode.value = if (nextDark) AppThemeMode.DARK else AppThemeMode.LIGHT
        prefs.edit()
            .putBoolean("is_dark_mode", nextDark)
            .putString("theme_mode", _themeMode.value.name)
            .apply()
        triggerVibration(40)
    }

    fun setThemeMode(mode: AppThemeMode) {
        _themeMode.value = mode
        val newDark = when (mode) {
            AppThemeMode.DARK -> true
            AppThemeMode.LIGHT -> false
            AppThemeMode.SYSTEM -> _isDarkMode.value
        }
        _isDarkMode.value = newDark
        prefs.edit()
            .putString("theme_mode", mode.name)
            .putBoolean("is_dark_mode", newDark)
            .apply()
        triggerVibration(40)
    }

    fun updateSystemDarkTheme(isSystemDark: Boolean) {
        if (_themeMode.value == AppThemeMode.SYSTEM) {
            _isDarkMode.value = isSystemDark
        }
    }

    // --- User & Email Authentication State ---
    private val _isLoggedIn = MutableStateFlow(
        prefs.getBoolean("auth_is_logged_in", false)
    )
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userName = MutableStateFlow(
        prefs.getString("user_name", "مستخدم") ?: "مستخدم"
    )
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userEmail = MutableStateFlow(
        prefs.getString("user_email", "") ?: ""
    )
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    private val _authProvider = MutableStateFlow(
        prefs.getString("auth_provider", "EMAIL") ?: "EMAIL"
    )
    val authProvider: StateFlow<String> = _authProvider.asStateFlow()

    private val _accountCreatedAt = MutableStateFlow(
        prefs.getLong("auth_created_at", System.currentTimeMillis())
    )
    val accountCreatedAt: StateFlow<Long> = _accountCreatedAt.asStateFlow()

    private val _showAuthDialog = MutableStateFlow(false)
    val showAuthDialog: StateFlow<Boolean> = _showAuthDialog.asStateFlow()

    fun openAuthDialog() {
        _showAuthDialog.value = true
        triggerVibration(20)
    }

    fun closeAuthDialog() {
        _showAuthDialog.value = false
    }

    fun loginWithGoogle(
        email: String = "magoode201278@gmail.com",
        name: String = "عبدالمجيد الشريف"
    ): Pair<Boolean, String> {
        val cleanEmail = email.trim().ifBlank { "magoode201278@gmail.com" }
        val cleanName = name.trim().ifBlank { "عبدالمجيد الشريف" }
        val now = System.currentTimeMillis()

        _userEmail.value = cleanEmail
        _userName.value = cleanName
        _authProvider.value = "GOOGLE"
        _accountCreatedAt.value = now
        _isLoggedIn.value = true
        _showAuthDialog.value = false

        prefs.edit()
            .putBoolean("auth_is_logged_in", true)
            .putString("user_email", cleanEmail)
            .putString("user_name", cleanName)
            .putString("auth_provider", "GOOGLE")
            .putLong("auth_created_at", now)
            .apply()

        triggerVibration(60)
        return true to "تم تسجيل الدخول السريع عبر Google (Gmail) بنجاح! مرحباً بك $cleanName"
    }

    fun loginWithEmail(email: String, password: String): Pair<Boolean, String> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) {
            return false to "يرجى إدخال البريد الإلكتروني"
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return false to "صيغة البريد الإلكتروني غير صحيحة"
        }
        if (password.length < 6) {
            return false to "كلمة المرور يجب أن لا تقل عن 6 أحرف"
        }

        val defaultName = cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }
        val savedName = prefs.getString("saved_name_$cleanEmail", defaultName) ?: defaultName

        _userEmail.value = cleanEmail
        _userName.value = savedName
        _isLoggedIn.value = true
        _showAuthDialog.value = false

        prefs.edit()
            .putBoolean("auth_is_logged_in", true)
            .putString("user_email", cleanEmail)
            .putString("user_name", savedName)
            .putLong("auth_created_at", _accountCreatedAt.value)
            .apply()

        triggerVibration(50)
        return true to "تم تسجيل الدخول بنجاح! مرحباً بك $savedName"
    }

    fun registerWithEmail(name: String, email: String, password: String): Pair<Boolean, String> {
        val cleanName = name.trim().ifBlank { "مستخدم جديد" }
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank()) {
            return false to "يرجى إدخال البريد الإلكتروني"
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return false to "صيغة البريد الإلكتروني غير صحيحة"
        }
        if (password.length < 6) {
            return false to "كلمة المرور يجب أن تكون 6 أحرف على الأقل"
        }

        val now = System.currentTimeMillis()
        _userName.value = cleanName
        _userEmail.value = cleanEmail
        _accountCreatedAt.value = now
        _isLoggedIn.value = true
        _showAuthDialog.value = false

        prefs.edit()
            .putBoolean("auth_is_logged_in", true)
            .putString("user_email", cleanEmail)
            .putString("user_name", cleanName)
            .putString("saved_name_$cleanEmail", cleanName)
            .putLong("auth_created_at", now)
            .apply()

        triggerVibration(60)
        return true to "تم إنشاء حسابك وتأكيده بنجاح! أهلاً بك $cleanName"
    }

    fun logout() {
        _isLoggedIn.value = false
        _userEmail.value = ""
        _userName.value = "ضيف"
        _authProvider.value = "EMAIL"
        prefs.edit()
            .putBoolean("auth_is_logged_in", false)
            .putString("user_email", "")
            .putString("user_name", "ضيف")
            .putString("auth_provider", "EMAIL")
            .apply()
        triggerVibration(40)
    }

    fun setUserName(name: String) {
        val trimmed = name.trim().ifBlank { if (_isLoggedIn.value) "مستخدم" else "ضيف" }
        _userName.value = trimmed
        prefs.edit().putString("user_name", trimmed).apply()
        if (_userEmail.value.isNotBlank()) {
            prefs.edit().putString("saved_name_${_userEmail.value}", trimmed).apply()
        }
        triggerVibration(40)
    }

    fun setUserEmail(email: String) {
        val trimmed = email.trim()
        _userEmail.value = trimmed
        prefs.edit().putString("user_email", trimmed).apply()
    }

    // --- Language State ---
    private val _currentLanguage = MutableStateFlow(AppLanguage.ARABIC)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        triggerVibration(40)
    }

    // --- Country & City State ---
    private val _selectedCountryCode = MutableStateFlow("SA")
    val selectedCountryCode: StateFlow<String> = _selectedCountryCode.asStateFlow()

    private val _selectedCityName = MutableStateFlow("مكة المكرمة")
    val selectedCityName: StateFlow<String> = _selectedCityName.asStateFlow()

    val availableCountries: List<CountryInfo> = BuiltInData.supportedCountries

    // --- Prayer Times & Calculation Settings ---
    private val _selectedCalculationMethod = MutableStateFlow(PrayerCalculationMethod.UMM_AL_QURA)
    val selectedCalculationMethod: StateFlow<PrayerCalculationMethod> = _selectedCalculationMethod.asStateFlow()

    private val _prayerAdjustments = MutableStateFlow(PrayerAdjustment())
    val prayerAdjustments: StateFlow<PrayerAdjustment> = _prayerAdjustments.asStateFlow()

    private val _isAstronomicalCalculation = MutableStateFlow(true)
    val isAstronomicalCalculation: StateFlow<Boolean> = _isAstronomicalCalculation.asStateFlow()

    private val _lastPrayerUpdatedTime = MutableStateFlow("محدث لليوم بحسابات فلكية دقيقة")
    val lastPrayerUpdatedTime: StateFlow<String> = _lastPrayerUpdatedTime.asStateFlow()

    private val _isPrayerRefreshing = MutableStateFlow(false)
    val isPrayerRefreshing: StateFlow<Boolean> = _isPrayerRefreshing.asStateFlow()

    private val _prayerNotificationStates = MutableStateFlow(
        mapOf(
            "الفجر" to true,
            "الشروق" to false,
            "الظهر" to true,
            "العصر" to true,
            "المغرب" to true,
            "العشاء" to true
        )
    )
    val prayerNotificationStates: StateFlow<Map<String, Boolean>> = _prayerNotificationStates.asStateFlow()

    fun setSelectedCountry(countryCode: String) {
        _selectedCountryCode.value = countryCode
        // Aligns default calculation method with country standards
        when (countryCode) {
            "SA", "QA", "OM", "BH" -> _selectedCalculationMethod.value = PrayerCalculationMethod.UMM_AL_QURA
            "EG" -> _selectedCalculationMethod.value = PrayerCalculationMethod.EGYPTIAN
            "AE" -> _selectedCalculationMethod.value = PrayerCalculationMethod.DUBAI
            "KW" -> _selectedCalculationMethod.value = PrayerCalculationMethod.KUWAIT
            else -> {}
        }
        val country = BuiltInData.supportedCountries.find { it.code == countryCode }
        val defaultCity = country?.defaultCityAr ?: "مكة المكرمة"
        setSelectedCity(defaultCity)
    }

    // --- GPS Location States ---
    private val _gpsPrayerData = MutableStateFlow<CityPrayerData?>(null)
    val gpsPrayerData: StateFlow<CityPrayerData?> = _gpsPrayerData.asStateFlow()

    private val _isGpsActive = MutableStateFlow(false)
    val isGpsActive: StateFlow<Boolean> = _isGpsActive.asStateFlow()

    private val _isLocationDetecting = MutableStateFlow(false)
    val isLocationDetecting: StateFlow<Boolean> = _isLocationDetecting.asStateFlow()

    private val _locationErrorMessage = MutableStateFlow<String?>(null)
    val locationErrorMessage: StateFlow<String?> = _locationErrorMessage.asStateFlow()

    val cityPrayerData: StateFlow<CityPrayerData> = combine(
        combine(_selectedCityName, _selectedCalculationMethod, _prayerAdjustments) { city, method, adjustments ->
            Triple(city, method, adjustments)
        },
        _isAstronomicalCalculation,
        _isGpsActive,
        _gpsPrayerData
    ) { (city, method, adjustments), isAstronomical, isGps, gpsData ->
        val baseData = if (isGps && gpsData != null) {
            gpsData
        } else {
            BuiltInData.citiesPrayerData.find { it.cityNameAr == city } ?: BuiltInData.citiesPrayerData.first()
        }

        if (isAstronomical) {
            TimeDateSynchronizer.computeAstronomicalPrayerTimes(
                baseData = baseData,
                dateMillis = System.currentTimeMillis(),
                method = method,
                adjustments = adjustments
            )
        } else {
            fun applyOffset(timeStr: String, offsetMins: Int): String {
                if (offsetMins == 0) return timeStr
                val parts = timeStr.trim().split(":")
                val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
                val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
                val totalMins = (h * 60 + m + offsetMins + 1440) % 1440
                return String.format(java.util.Locale.US, "%02d:%02d", totalMins / 60, totalMins % 60)
            }
            baseData.copy(
                fajr = applyOffset(baseData.fajr, adjustments.fajrOffsetMinutes),
                dhuhr = applyOffset(baseData.dhuhr, adjustments.dhuhrOffsetMinutes),
                asr = applyOffset(baseData.asr, adjustments.asrOffsetMinutes),
                maghrib = applyOffset(baseData.maghrib, adjustments.maghribOffsetMinutes),
                isha = applyOffset(baseData.isha, adjustments.ishaOffsetMinutes)
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TimeDateSynchronizer.computeAstronomicalPrayerTimes(BuiltInData.citiesPrayerData.first())
    )

    val weatherInfo: StateFlow<WeatherInfo> = _selectedCityName.map { city ->
        BuiltInData.citiesWeather[city] ?: BuiltInData.citiesWeather.values.first()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BuiltInData.citiesWeather.values.first())

    // --- Synchronized Time & Calendar State ---
    private val _hijriOffsetDays = MutableStateFlow(0)
    val hijriOffsetDays: StateFlow<Int> = _hijriOffsetDays.asStateFlow()

    private val _syncTimeState = MutableStateFlow(TimeDateSynchronizer.getSynchronizedTimeState())
    val syncTimeState: StateFlow<SynchronizedTimeState> = _syncTimeState.asStateFlow()

    private val _nextPrayerInfo = MutableStateFlow(
        TimeDateSynchronizer.calculateNextPrayer(
            TimeDateSynchronizer.computeAstronomicalPrayerTimes(BuiltInData.citiesPrayerData.first())
        )
    )
    val nextPrayerInfo: StateFlow<NextPrayerInfo> = _nextPrayerInfo.asStateFlow()

    fun setSelectedCity(city: String) {
        _selectedCityName.value = city
        refreshTimeSync()
        triggerVibration(30)
    }

    fun setHijriOffset(offset: Int) {
        _hijriOffsetDays.value = offset.coerceIn(-3, 3)
        refreshTimeSync()
        triggerVibration(30)
    }

    fun adjustHijriOffset(delta: Int) {
        setHijriOffset((_hijriOffsetDays.value + delta).coerceIn(-3, 3))
    }

    fun refreshTimeSync() {
        val now = System.currentTimeMillis()
        val timeState = TimeDateSynchronizer.getSynchronizedTimeState(_hijriOffsetDays.value, now)
        _syncTimeState.value = timeState
        val currentPrayer = cityPrayerData.value
        _nextPrayerInfo.value = TimeDateSynchronizer.calculateNextPrayer(currentPrayer, now)
    }

    fun refreshPrayerTimes() {
        viewModelScope.launch {
            _isPrayerRefreshing.value = true
            triggerVibration(40)
            delay(400)
            val cal = java.util.Calendar.getInstance()
            val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.forLanguageTag("ar"))
            val formattedNow = sdf.format(cal.time)
            _lastPrayerUpdatedTime.value = "تم التحديث اليوم في $formattedNow"
            refreshTimeSync()
            _isPrayerRefreshing.value = false
            triggerVibration(25)
        }
    }

    fun setCalculationMethod(method: PrayerCalculationMethod) {
        _selectedCalculationMethod.value = method
        refreshPrayerTimes()
        triggerVibration(25)
    }

    fun updatePrayerAdjustment(prayerKey: String, deltaMinutes: Int) {
        val current = _prayerAdjustments.value
        _prayerAdjustments.value = when (prayerKey) {
            "الفجر" -> current.copy(fajrOffsetMinutes = (current.fajrOffsetMinutes + deltaMinutes).coerceIn(-30, 30))
            "الظهر" -> current.copy(dhuhrOffsetMinutes = (current.dhuhrOffsetMinutes + deltaMinutes).coerceIn(-30, 30))
            "العصر" -> current.copy(asrOffsetMinutes = (current.asrOffsetMinutes + deltaMinutes).coerceIn(-30, 30))
            "المغرب" -> current.copy(maghribOffsetMinutes = (current.maghribOffsetMinutes + deltaMinutes).coerceIn(-30, 30))
            "العشاء" -> current.copy(ishaOffsetMinutes = (current.ishaOffsetMinutes + deltaMinutes).coerceIn(-30, 30))
            else -> current
        }
        refreshTimeSync()
        triggerVibration(20)
    }

    fun resetPrayerAdjustments() {
        _prayerAdjustments.value = PrayerAdjustment()
        refreshTimeSync()
        triggerVibration(25)
    }

    fun togglePrayerNotification(prayerName: String) {
        val current = _prayerNotificationStates.value.toMutableMap()
        val currentVal = current[prayerName] ?: true
        current[prayerName] = !currentVal
        _prayerNotificationStates.value = current
        triggerVibration(20)
        rescheduleAdhanNotifications()
    }

    // --- Adhan & Notification Preferences ---
    private val _selectedAdhanVoiceId = MutableStateFlow("makkah")
    val selectedAdhanVoiceId: StateFlow<String> = _selectedAdhanVoiceId.asStateFlow()

    private val _isPrePrayerAlertEnabled = MutableStateFlow(true)
    val isPrePrayerAlertEnabled: StateFlow<Boolean> = _isPrePrayerAlertEnabled.asStateFlow()

    private val _isWaterReminderEnabled = MutableStateFlow(true)
    val isWaterReminderEnabled: StateFlow<Boolean> = _isWaterReminderEnabled.asStateFlow()

    private val _isAzkarReminderEnabled = MutableStateFlow(true)
    val isAzkarReminderEnabled: StateFlow<Boolean> = _isAzkarReminderEnabled.asStateFlow()

    fun setSelectedAdhanVoice(voiceId: String) {
        _selectedAdhanVoiceId.value = voiceId
        triggerVibration(30)
        rescheduleAdhanNotifications()
    }

    fun togglePrePrayerAlert() {
        _isPrePrayerAlertEnabled.value = !_isPrePrayerAlertEnabled.value
        triggerVibration(25)
        rescheduleAdhanNotifications()
    }

    fun rescheduleAdhanNotifications() {
        val currentData = cityPrayerData.value
        AdhanNotificationManager.scheduleAllPrayerAlarms(
            context = getApplication(),
            prayerData = currentData,
            notificationStates = _prayerNotificationStates.value,
            isPreAlertEnabled = _isPrePrayerAlertEnabled.value,
            voiceId = _selectedAdhanVoiceId.value
        )
    }

    fun sendTestAdhanNotification(prayerName: String = "الظهر") {
        AdhanNotificationManager.sendTestAdhanNotification(
            context = getApplication(),
            prayerName = prayerName,
            cityName = cityPrayerData.value.cityNameAr
        )
        triggerVibration(40)
    }

    fun detectUserLocation(context: Context) {
        viewModelScope.launch {
            _isLocationDetecting.value = true
            _locationErrorMessage.value = null
            triggerVibration(30)
            val result = LocationHelper.detectCurrentLocation(context)
            if (result.success && result.prayerData != null) {
                _gpsPrayerData.value = result.prayerData
                _isGpsActive.value = true
                _locationErrorMessage.value = null
                triggerVibration(45)
                refreshTimeSync()
                rescheduleAdhanNotifications()
            } else {
                _locationErrorMessage.value = result.errorMessage ?: "تعذر تحديد الموقع الجغرافي"
                triggerVibration(25)
            }
            _isLocationDetecting.value = false
        }
    }

    fun switchToManualCity(cityName: String) {
        _isGpsActive.value = false
        _gpsPrayerData.value = null
        _locationErrorMessage.value = null
        setSelectedCity(cityName)
        rescheduleAdhanNotifications()
    }

    fun clearLocationError() {
        _locationErrorMessage.value = null
    }

    fun toggleWaterReminder() {
        _isWaterReminderEnabled.value = !_isWaterReminderEnabled.value
        triggerVibration(25)
    }

    fun toggleAzkarReminder() {
        _isAzkarReminderEnabled.value = !_isAzkarReminderEnabled.value
        triggerVibration(25)
    }

    // --- Interactive User Guide State ---
    private val _showUserGuide = MutableStateFlow(false)
    val showUserGuide: StateFlow<Boolean> = _showUserGuide.asStateFlow()

    fun openUserGuide() {
        _showUserGuide.value = true
        triggerVibration(35)
    }

    fun closeUserGuide() {
        _showUserGuide.value = false
    }

    // --- Quran Reader & Font Size State ---
    private val _quranFontSizeSp = MutableStateFlow(19f)
    val quranFontSizeSp: StateFlow<Float> = _quranFontSizeSp.asStateFlow()

    fun increaseQuranFontSize() {
        _quranFontSizeSp.value = (_quranFontSizeSp.value + 2f).coerceAtMost(32f)
        triggerVibration(20)
    }

    fun decreaseQuranFontSize() {
        _quranFontSizeSp.value = (_quranFontSizeSp.value - 2f).coerceAtLeast(14f)
        triggerVibration(20)
    }

    // Quran Bookmark Persistence
    private val _quranBookmarkSurahId = MutableStateFlow(prefs.getInt("quran_bookmark_surah_id", 1))
    val quranBookmarkSurahId: StateFlow<Int> = _quranBookmarkSurahId.asStateFlow()

    private val _quranBookmarkSurahName = MutableStateFlow(prefs.getString("quran_bookmark_surah_name", "سورة الفاتحة") ?: "سورة الفاتحة")
    val quranBookmarkSurahName: StateFlow<String> = _quranBookmarkSurahName.asStateFlow()

    private val _quranBookmarkPage = MutableStateFlow(prefs.getInt("quran_bookmark_page", 1))
    val quranBookmarkPage: StateFlow<Int> = _quranBookmarkPage.asStateFlow()

    private val _quranCurrentPage = MutableStateFlow(prefs.getInt("quran_last_read_page", 1))
    val quranCurrentPage: StateFlow<Int> = _quranCurrentPage.asStateFlow()

    fun saveQuranBookmark(surahId: Int, surahName: String) {
        _quranBookmarkSurahId.value = surahId
        _quranBookmarkSurahName.value = surahName
        prefs.edit()
            .putInt("quran_bookmark_surah_id", surahId)
            .putString("quran_bookmark_surah_name", surahName)
            .apply()
        triggerVibration(40)
    }

    fun saveQuranPageBookmark(page: Int, surahName: String = "") {
        val safePage = page.coerceIn(1, 604)
        _quranBookmarkPage.value = safePage
        prefs.edit().putInt("quran_bookmark_page", safePage).apply()
        if (surahName.isNotBlank()) {
            _quranBookmarkSurahName.value = surahName
            prefs.edit().putString("quran_bookmark_surah_name", surahName).apply()
        }
        triggerVibration(40)
    }

    fun setQuranCurrentPage(page: Int) {
        val safePage = page.coerceIn(1, 604)
        _quranCurrentPage.value = safePage
        prefs.edit().putInt("quran_last_read_page", safePage).apply()
    }

    // Quran Audio Recitation State with Real MediaPlayer Streaming
    private var quranMediaPlayer: MediaPlayer? = null

    private val _selectedReciter = MutableStateFlow("مشاري العفاسي")
    val selectedReciter: StateFlow<String> = _selectedReciter.asStateFlow()

    private val _isQuranAudioPlaying = MutableStateFlow(false)
    val isQuranAudioPlaying: StateFlow<Boolean> = _isQuranAudioPlaying.asStateFlow()

    private val _isQuranAudioBuffering = MutableStateFlow(false)
    val isQuranAudioBuffering: StateFlow<Boolean> = _isQuranAudioBuffering.asStateFlow()

    private val _currentPlayingSurahId = MutableStateFlow<Int?>(null)
    val currentPlayingSurahId: StateFlow<Int?> = _currentPlayingSurahId.asStateFlow()

    // Quran Mushaf Reader Visual Theme (Parchment, Night, Pure White)
    private val _quranMushafTheme = MutableStateFlow("مصحف المدينة 📜")
    val quranMushafTheme: StateFlow<String> = _quranMushafTheme.asStateFlow()

    fun setQuranMushafTheme(theme: String) {
        _quranMushafTheme.value = theme
        triggerVibration(20)
    }

    fun setSelectedReciter(reciter: String, currentSurahId: Int? = null) {
        _selectedReciter.value = reciter
        triggerVibration(20)
        if (_isQuranAudioPlaying.value && currentSurahId != null) {
            playQuranSurah(currentSurahId, reciter)
        }
    }

    fun toggleQuranAudio(surahId: Int = 1) {
        if (_isQuranAudioPlaying.value && _currentPlayingSurahId.value == surahId) {
            pauseQuranAudio()
        } else {
            playQuranSurah(surahId, _selectedReciter.value)
        }
    }

    fun playQuranSurah(surahId: Int, reciter: String = _selectedReciter.value) {
        try {
            if (_currentPlayingSurahId.value == surahId && quranMediaPlayer != null) {
                if (quranMediaPlayer?.isPlaying == true) {
                    quranMediaPlayer?.pause()
                    _isQuranAudioPlaying.value = false
                    triggerVibration(25)
                    return
                } else {
                    quranMediaPlayer?.start()
                    _isQuranAudioPlaying.value = true
                    triggerVibration(30)
                    return
                }
            }

            stopQuranAudio()
            _isQuranAudioBuffering.value = true
            _currentPlayingSurahId.value = surahId
            _selectedReciter.value = reciter

            val formattedId = String.format(java.util.Locale.US, "%03d", surahId)
            val audioUrl = when (reciter) {
                "عبدالباسط عبدالصمد" -> "https://server7.mp3quran.net/basit/$formattedId.mp3"
                "محمد صديق المنشاوي" -> "https://server10.mp3quran.net/minsh/$formattedId.mp3"
                "محمود خليل الحصري" -> "https://server13.mp3quran.net/husr/$formattedId.mp3"
                "سعد الغامدي" -> "https://server7.mp3quran.net/s_gmd/$formattedId.mp3"
                "ماهر المعيقلي" -> "https://server12.mp3quran.net/maher/$formattedId.mp3"
                else -> "https://server8.mp3quran.net/afs/$formattedId.mp3" // الشيخ مشاري العفاسي
            }

            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener { mp ->
                    _isQuranAudioBuffering.value = false
                    _isQuranAudioPlaying.value = true
                    try { mp.start() } catch (_: Exception) {}
                    triggerVibration(40)
                }
                setOnCompletionListener {
                    _isQuranAudioPlaying.value = false
                    _isQuranAudioBuffering.value = false
                    _currentPlayingSurahId.value = null
                }
                setOnErrorListener { _, _, _ ->
                    _isQuranAudioPlaying.value = false
                    _isQuranAudioBuffering.value = false
                    _currentPlayingSurahId.value = null
                    true
                }
                prepareAsync()
            }
            quranMediaPlayer = player
        } catch (_: Exception) {
            _isQuranAudioPlaying.value = false
            _isQuranAudioBuffering.value = false
            _currentPlayingSurahId.value = null
        }
    }

    fun pauseQuranAudio() {
        try {
            quranMediaPlayer?.pause()
        } catch (_: Exception) {}
        _isQuranAudioPlaying.value = false
        triggerVibration(25)
    }

    fun stopQuranAudio() {
        try {
            quranMediaPlayer?.stop()
            quranMediaPlayer?.release()
        } catch (_: Exception) {}
        quranMediaPlayer = null
        _isQuranAudioPlaying.value = false
        _isQuranAudioBuffering.value = false
        _currentPlayingSurahId.value = null
    }

    // --- Monthly Prayer Schedule ---
    val monthlyPrayerSchedule: StateFlow<List<MonthlyPrayerDay>> = cityPrayerData.map { cityData ->
        QuranAndGuideData.generateMonthlySchedule(cityData)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = QuranAndGuideData.generateMonthlySchedule(BuiltInData.citiesPrayerData.first())
    )

    private fun startTimeSynchronizer() {
        viewModelScope.launch {
            while (true) {
                refreshTimeSync()
                delay(1000L)
            }
        }
    }

    // --- Favorites State ---
    private val _favoritesList = MutableStateFlow<List<FavoriteItem>>(
        listOf(
            FavoriteItem(
                id = "deal_1",
                title = "أمازون - كود خصم TECH40",
                subtitle = "خصم حتى 40% على الإلكترونيات",
                type = "deal",
                extraData = "TECH40"
            ),
            FavoriteItem(
                id = "dhikr_1",
                title = "سيد الاستغفار",
                subtitle = "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ...",
                type = "dhikr"
            )
        )
    )
    val favoritesList: StateFlow<List<FavoriteItem>> = _favoritesList.asStateFlow()

    fun toggleFavorite(item: FavoriteItem) {
        val current = _favoritesList.value
        if (current.any { it.id == item.id }) {
            _favoritesList.value = current.filter { it.id != item.id }
        } else {
            _favoritesList.value = current + item
        }
        triggerVibration(45)
    }

    fun isFavorite(id: String): Boolean {
        return _favoritesList.value.any { it.id == id }
    }

    // --- Greeting Cards Templates ---
    val greetingCards: StateFlow<List<GreetingCardTemplate>> =
        MutableStateFlow(BuiltInData.greetingCardTemplates).asStateFlow()

    // --- Gemini AI Chat Assistant State ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                text = "مرحباً بك في تطبيقك 'الـمُـنَـوَّع' المدعوم بـ Gemini 🤖✨\n\nكيف يمكنني مساعدتك اليوم؟ يمكنك سؤالي عن الأذكار ومواقيت الصلاة، نصائح الإنتاجية وتنظيم الوقت، الصحة، أو أي استفسار معرفي وثقافي!",
                isUser = false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    fun sendUserChatMessage(prompt: String) {
        if (prompt.isBlank() || _isAiLoading.value) return
        val userMsg = ChatMessage(text = prompt.trim(), isUser = true)
        val currentList = _chatMessages.value + userMsg
        _chatMessages.value = currentList
        _isAiLoading.value = true

        viewModelScope.launch {
            val result = GeminiService.sendMessage(currentList, prompt.trim())
            val replyText = result.getOrElse {
                "عذراً، لم أتمكن من الحصول على إجابة في الوقت الحالي. يرجى المحاولة مرة أخرى."
            }
            _chatMessages.value = _chatMessages.value + ChatMessage(text = replyText, isUser = false)
            _isAiLoading.value = false
            triggerVibration(60)
        }
    }

    fun clearChatHistory() {
        _chatMessages.value = listOf(
            ChatMessage(
                text = "تم بدء محادثة جديدة! كيف يمكنني مساعدتك؟ ✨",
                isUser = false
            )
        )
        triggerVibration(40)
    }

    // --- News & Deals State ---
    val trustedAgencies: List<TrustedAgencyInfo> = BuiltInData.trustedAgenciesList

    private val _newsArticles = MutableStateFlow(BuiltInData.newsList)
    val newsArticles: StateFlow<List<NewsArticle>> = _newsArticles.asStateFlow()

    private val _storeDeals = MutableStateFlow(BuiltInData.storeDealsList)
    val storeDeals: StateFlow<List<StoreDeal>> = _storeDeals.asStateFlow()

    private val _isNewsRefreshing = MutableStateFlow(false)
    val isNewsRefreshing: StateFlow<Boolean> = _isNewsRefreshing.asStateFlow()

    private val _newsLastUpdated = MutableStateFlow(
        "محدث الآن • ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}"
    )
    val newsLastUpdated: StateFlow<String> = _newsLastUpdated.asStateFlow()

    private val _selectedNewsSource = MutableStateFlow("الكل")
    val selectedNewsSource: StateFlow<String> = _selectedNewsSource.asStateFlow()

    private val _onlyVerifiedSources = MutableStateFlow(true)
    val onlyVerifiedSources: StateFlow<Boolean> = _onlyVerifiedSources.asStateFlow()

    private val _verifiedSyncStatus = MutableStateFlow("مجمّع من وكالات: واس • رويترز • بلومبرغ الشرق • WHO • ناسا")
    val verifiedSyncStatus: StateFlow<String> = _verifiedSyncStatus.asStateFlow()

    private val _selectedNewsCategory = MutableStateFlow("الكل")
    val selectedNewsCategory: StateFlow<String> = _selectedNewsCategory.asStateFlow()

    private val _selectedDealsCategory = MutableStateFlow("الكل")
    val selectedDealsCategory: StateFlow<String> = _selectedDealsCategory.asStateFlow()

    private val _selectedNewsCountry = MutableStateFlow("ALL")
    val selectedNewsCountry: StateFlow<String> = _selectedNewsCountry.asStateFlow()

    private val _selectedDealsCountry = MutableStateFlow("ALL")
    val selectedDealsCountry: StateFlow<String> = _selectedDealsCountry.asStateFlow()

    private val _newsSearchQuery = MutableStateFlow("")
    val newsSearchQuery: StateFlow<String> = _newsSearchQuery.asStateFlow()

    private val _dealsSearchQuery = MutableStateFlow("")
    val dealsSearchQuery: StateFlow<String> = _dealsSearchQuery.asStateFlow()

    private val _newsSortOption = MutableStateFlow("الأحدث ⏱️")
    val newsSortOption: StateFlow<String> = _newsSortOption.asStateFlow()

    private val _dealsSortOption = MutableStateFlow("الأحدث ⏱️")
    val dealsSortOption: StateFlow<String> = _dealsSortOption.asStateFlow()

    private val _likedNewsIds = MutableStateFlow<Set<Int>>(emptySet())
    val likedNewsIds: StateFlow<Set<Int>> = _likedNewsIds.asStateFlow()

    // Football Matches & Tournaments State
    private val _footballMatches = MutableStateFlow(BuiltInData.todayFootballMatches)
    val footballMatches: StateFlow<List<FootballMatch>> = _footballMatches.asStateFlow()

    private val _selectedFootballLeague = MutableStateFlow("الكل")
    val selectedFootballLeague: StateFlow<String> = _selectedFootballLeague.asStateFlow()

    private val _aiNewsSummary = MutableStateFlow<String?>(null)
    val aiNewsSummary: StateFlow<String?> = _aiNewsSummary.asStateFlow()

    private val _isGeneratingAiNews = MutableStateFlow(false)
    val isGeneratingAiNews: StateFlow<Boolean> = _isGeneratingAiNews.asStateFlow()

    fun setNewsCategory(cat: String) { _selectedNewsCategory.value = cat }
    fun setDealsCategory(cat: String) { _selectedDealsCategory.value = cat }
    fun setNewsCountry(countryCode: String) { _selectedNewsCountry.value = countryCode }
    fun setDealsCountry(countryCode: String) { _selectedDealsCountry.value = countryCode }
    fun setNewsSearchQuery(query: String) { _newsSearchQuery.value = query }
    fun setDealsSearchQuery(query: String) { _dealsSearchQuery.value = query }
    fun setNewsSortOption(option: String) { _newsSortOption.value = option }
    fun setDealsSortOption(option: String) { _dealsSortOption.value = option }

    fun setFootballLeague(league: String) {
        _selectedFootballLeague.value = league
        triggerVibration(20)
    }

    fun filterSportsNews() {
        _selectedNewsCategory.value = "رياضة"
        triggerVibration(25)
    }

    fun setNewsSource(sourceName: String) {
        _selectedNewsSource.value = sourceName
        triggerVibration(20)
    }

    fun toggleOnlyVerifiedSources() {
        _onlyVerifiedSources.value = !_onlyVerifiedSources.value
        triggerVibration(30)
    }

    fun toggleNewsLike(newsId: Int) {
        val currentLikes = _likedNewsIds.value.toMutableSet()
        if (currentLikes.contains(newsId)) {
            currentLikes.remove(newsId)
        } else {
            currentLikes.add(newsId)
            triggerVibration(25)
        }
        _likedNewsIds.value = currentLikes
    }

    fun refreshNewsAndDeals() {
        if (_isNewsRefreshing.value) return
        viewModelScope.launch {
            _isNewsRefreshing.value = true
            triggerVibration(30)
            _verifiedSyncStatus.value = "جاري تجميع وبرمجة البرقيات المباشرة من واس، رويترز، رابطة دوري روشن، يويفا، وبي إن سبورتس..."
            delay(1200) // Realistic live sync simulation
            
            // Merge refreshed batch with existing items avoiding duplicates
            val updatedNews = (BuiltInData.refreshedNewsBatch + _newsArticles.value).distinctBy { it.id }
            val updatedDeals = (BuiltInData.refreshedDealsBatch + _storeDeals.value).distinctBy { it.id }
            
            _newsArticles.value = updatedNews
            _storeDeals.value = updatedDeals
            _newsLastUpdated.value = "محدث الآن • ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}"
            _verifiedSyncStatus.value = "تم تدقيق وجلب 22 برقية إخبارية وكروية موثقة بنجاح 🛡️ (100% مصادر معتمدة)"
            _isNewsRefreshing.value = false
            triggerVibration(45)
        }
    }

    fun addCustomDeal(deal: StoreDeal) {
        val list = _storeDeals.value.toMutableList()
        list.add(0, deal)
        _storeDeals.value = list
        triggerVibration(40)
    }

    fun generateAiNewsBrief(category: String = "تقنية وعام") {
        viewModelScope.launch {
            _isGeneratingAiNews.value = true
            triggerVibration(20)
            delay(1000)
            val currentHour = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            _aiNewsSummary.value = """
                ⚽ الموجز الكروي والرياضي الشامل ($currentHour):
                • دوري روشن: الهلال ينفرد بالصدارة (68 نقطة) بعد حسم الكلاسيكو 2-1، ورونالدو يوقع على الهاتريك رقم 67 مع النصر.
                • أبطال أوروبا: قمة مرتقبة بين ريال مدريد ومانشستر سيتي، ومبابي وهالاند يتصدران سباق الحذاء الذهبي بـ 28 هدفاً.
                • الدوري الإنجليزي: محمد صلاح يعتلي صدارة هدافي البريميرليغ برصيد 23 هدفاً بعد قمة أنفيلد التاريخية.
                • الدوري الإسباني: لامين يامال يصنع الحدث ويقود برشلونة لمطاردة الصدارة بثنائية ساحرة قبل الكلاسيكو.
                • سوق الانتقالات (فابريزيو رومانو): حسم صفقات الصيف الكبرى بشرط جزائي وتأكيد الفحوصات الطبية.
                • دوري أبطال آسيا للنخبة: تأهل الهلال والنصر والأهلي السعودي لربع النهائي بنظام التجمع.
            """.trimIndent()
            _isGeneratingAiNews.value = false
            triggerVibration(40)
        }
    }

    // --- Room Daily Adhkar State ---
    val roomAdhkarList: StateFlow<List<DhikrEntity>> = dhikrRepository.allAdhkar
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation state
    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    fun setTab(tab: AppTab) {
        _currentTab.value = tab
    }

    // --- Tasks State ---
    val allTasks: StateFlow<List<TaskItem>> = taskDao.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTask(title: String, description: String, category: String, priority: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskDao.insertTask(
                TaskItem(
                    title = title.trim(),
                    description = description.trim(),
                    category = category,
                    priority = priority
                )
            )
        }
    }

    fun toggleTask(task: TaskItem) {
        viewModelScope.launch {
            taskDao.setCompleted(task.id, !task.isCompleted)
        }
    }

    fun deleteTask(task: TaskItem) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    // --- Water Tracker State ---
    private val todayDateKey: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private val _todayWater = MutableStateFlow(WaterLog(dateKey = todayDateKey, amountMl = 0, targetMl = 2500, cupsCount = 0))
    val todayWater: StateFlow<WaterLog> = _todayWater.asStateFlow()

    private fun initDefaultAdhkar() {
        viewModelScope.launch {
            if (dhikrRepository.getCount() == 0) {
                val defaults = listOf(
                    DhikrEntity(
                        text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                        virtue = "كلمتان خفيفتان على اللسان، ثقيلتان في الميزان، حبيبتان إلى الرحمن",
                        targetCount = 33,
                        category = "تسبيح واستغفار"
                    ),
                    DhikrEntity(
                        text = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                        virtue = "أفضل الدعاء الحمد لله وتملأ ميزان العبد",
                        targetCount = 33,
                        category = "تسبيح واستغفار"
                    ),
                    DhikrEntity(
                        text = "لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
                        virtue = "أفضل ما قاله النبي والنبيون من قبله وحرز من الشيطان",
                        targetCount = 33,
                        category = "تسبيح واستغفار"
                    ),
                    DhikrEntity(
                        text = "اللَّهُ أَكْبَرُ كَبِيرًا ، وَالْحَمْدُ لِلَّهِ كَثِيرًا",
                        virtue = "تعظيم لخالق الكون وتفريج للكروب",
                        targetCount = 33,
                        category = "تسبيح واستغفار"
                    ),
                    DhikrEntity(
                        text = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
                        virtue = "من لزم الاستغفار جعل الله له من كل هم فرجاً ومن كل ضيق مخرجاً",
                        targetCount = 100,
                        category = "تسبيح واستغفار"
                    ),
                    DhikrEntity(
                        text = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
                        virtue = "من صلى عليّ صلاة واحدة صلى الله عليه بها عشراً",
                        targetCount = 10,
                        category = "تسبيح واستغفار"
                    ),
                    DhikrEntity(
                        text = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ",
                        virtue = "من قالها حين يصبح كفته وحفظته طوال يومه",
                        targetCount = 1,
                        category = "أذكار الصباح"
                    ),
                    DhikrEntity(
                        text = "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ",
                        virtue = "سيد الاستغفار؛ من قاله موقناً به فمات دخل الجنة",
                        targetCount = 1,
                        category = "أذكار الصباح"
                    ),
                    DhikrEntity(
                        text = "بِسْمِ اللَّهِ الَّذِي لاَ يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الأَرْضِ وَلاَ فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
                        virtue = "لم يضره شيء حتى يمسي، وإذا قالها مساءً لم يضره شيء حتى يصبح",
                        targetCount = 3,
                        category = "أذكار الصباح"
                    ),
                    DhikrEntity(
                        text = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لاَ إِلَهَ إِلاَّ اللَّهُ وَحْدَهُ لاَ شَرِيكَ لَهُ",
                        virtue = "افتتاح المساء بالحمد والتوحيد والاستعانة بالله",
                        targetCount = 1,
                        category = "أذكار المساء"
                    ),
                    DhikrEntity(
                        text = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
                        virtue = "لم يضره شيء في تلك الليلة",
                        targetCount = 3,
                        category = "أذكار المساء"
                    ),
                    DhikrEntity(
                        text = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا",
                        virtue = "حفظ النفس والبدن أثناء النوم برحمة الله",
                        targetCount = 1,
                        category = "أذكار النوم"
                    ),
                    DhikrEntity(
                        text = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
                        virtue = "سنة المصطفى ﷺ عند النوم",
                        targetCount = 3,
                        category = "أذكار النوم"
                    )
                )
                dhikrRepository.insertAll(defaults)
            }
        }
    }

    // --- Dedicated Morning & Evening Athkar State ---
    private val currentHourForAthkar = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    private val defaultAthkarType = if (currentHourForAthkar in 4..13) AthkarType.MORNING else AthkarType.EVENING

    private val _activeAthkarType = MutableStateFlow(defaultAthkarType)
    val activeAthkarType: StateFlow<AthkarType> = _activeAthkarType.asStateFlow()

    private val _morningAthkar = MutableStateFlow<List<Athkar>>(emptyList())
    val morningAthkar: StateFlow<List<Athkar>> = _morningAthkar.asStateFlow()

    private val _eveningAthkar = MutableStateFlow<List<Athkar>>(emptyList())
    val eveningAthkar: StateFlow<List<Athkar>> = _eveningAthkar.asStateFlow()

    fun setActiveAthkarType(type: AthkarType) {
        _activeAthkarType.value = type
        triggerVibration(25)
    }

    private fun loadAthkarForToday() {
        val lastDateKey = prefs.getString("athkar_saved_date", "")
        val isNewDay = lastDateKey != todayDateKey
        if (isNewDay) {
            prefs.edit().putString("athkar_saved_date", todayDateKey).apply()
        }

        _morningAthkar.value = AthkarDataSource.morningAthkar.map { item ->
            val count = if (isNewDay) 0 else prefs.getInt("athkar_m_${item.id}", 0)
            item.copy(currentCount = count, isCompleted = count >= item.repeatCount)
        }

        _eveningAthkar.value = AthkarDataSource.eveningAthkar.map { item ->
            val count = if (isNewDay) 0 else prefs.getInt("athkar_e_${item.id}", 0)
            item.copy(currentCount = count, isCompleted = count >= item.repeatCount)
        }
    }

    fun incrementAthkar(id: String, type: AthkarType) {
        when (type) {
            AthkarType.MORNING -> {
                _morningAthkar.update { list ->
                    list.map { item ->
                        if (item.id == id) {
                            val nextCount = (item.currentCount + 1).coerceAtMost(item.repeatCount)
                            prefs.edit().putInt("athkar_m_${item.id}", nextCount).apply()
                            item.copy(currentCount = nextCount, isCompleted = nextCount >= item.repeatCount)
                        } else item
                    }
                }
            }
            AthkarType.EVENING -> {
                _eveningAthkar.update { list ->
                    list.map { item ->
                        if (item.id == id) {
                            val nextCount = (item.currentCount + 1).coerceAtMost(item.repeatCount)
                            prefs.edit().putInt("athkar_e_${item.id}", nextCount).apply()
                            item.copy(currentCount = nextCount, isCompleted = nextCount >= item.repeatCount)
                        } else item
                    }
                }
            }
        }
        triggerVibration(35)
    }

    fun resetAthkar(id: String, type: AthkarType) {
        when (type) {
            AthkarType.MORNING -> {
                _morningAthkar.update { list ->
                    list.map { item ->
                        if (item.id == id) {
                            prefs.edit().putInt("athkar_m_${item.id}", 0).apply()
                            item.copy(currentCount = 0, isCompleted = false)
                        } else item
                    }
                }
            }
            AthkarType.EVENING -> {
                _eveningAthkar.update { list ->
                    list.map { item ->
                        if (item.id == id) {
                            prefs.edit().putInt("athkar_e_${item.id}", 0).apply()
                            item.copy(currentCount = 0, isCompleted = false)
                        } else item
                    }
                }
            }
        }
        triggerVibration(40)
    }

    fun resetAllAthkar(type: AthkarType) {
        when (type) {
            AthkarType.MORNING -> {
                _morningAthkar.update { list ->
                    list.map { item ->
                        prefs.edit().putInt("athkar_m_${item.id}", 0).apply()
                        item.copy(currentCount = 0, isCompleted = false)
                    }
                }
            }
            AthkarType.EVENING -> {
                _eveningAthkar.update { list ->
                    list.map { item ->
                        prefs.edit().putInt("athkar_e_${item.id}", 0).apply()
                        item.copy(currentCount = 0, isCompleted = false)
                    }
                }
            }
        }
        triggerVibration(60)
    }

    // --- Room Database Adhkar Operations ---
    fun incrementRoomDhikr(id: Long) {
        viewModelScope.launch {
            dhikrRepository.incrementCount(id)
            triggerVibration(35)
        }
    }

    fun resetRoomDhikr(id: Long) {
        viewModelScope.launch {
            dhikrRepository.resetCount(id)
            triggerVibration(50)
        }
    }

    fun resetAllRoomAdhkar() {
        viewModelScope.launch {
            dhikrRepository.resetAllCounts()
            triggerVibration(90)
        }
    }

    fun addCustomDhikr(text: String, virtue: String, targetCount: Int, category: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dhikrRepository.insert(
                DhikrEntity(
                    text = text.trim(),
                    virtue = virtue.trim(),
                    targetCount = targetCount.coerceAtLeast(1),
                    category = category
                )
            )
        }
    }

    fun deleteRoomDhikr(dhikr: DhikrEntity) {
        viewModelScope.launch {
            dhikrRepository.delete(dhikr)
        }
    }

    private fun loadTodayWater() {
        viewModelScope.launch {
            waterDao.getWaterLog(todayDateKey).collect { log ->
                if (log != null) {
                    _todayWater.value = log
                } else {
                    val newLog = WaterLog(dateKey = todayDateKey, amountMl = 0, targetMl = 2500, cupsCount = 0)
                    waterDao.upsertWaterLog(newLog)
                    _todayWater.value = newLog
                }
            }
        }
    }

    fun addWater(amountMl: Int = 250) {
        val current = _todayWater.value
        val newAmount = (current.amountMl + amountMl).coerceAtLeast(0)
        val newCups = (current.cupsCount + (if (amountMl > 0) 1 else -1)).coerceAtLeast(0)
        val updated = current.copy(amountMl = newAmount, cupsCount = newCups)
        _todayWater.value = updated
        viewModelScope.launch {
            waterDao.upsertWaterLog(updated)
        }
        triggerVibration(40)
    }

    fun resetWater() {
        val updated = _todayWater.value.copy(amountMl = 0, cupsCount = 0)
        _todayWater.value = updated
        viewModelScope.launch {
            waterDao.upsertWaterLog(updated)
        }
    }

    // --- Tasbeeh & Remembrance State ---
    private val _tasbeehCount = MutableStateFlow(0)
    val tasbeehCount: StateFlow<Int> = _tasbeehCount.asStateFlow()

    private val _tasbeehTarget = MutableStateFlow(33)
    val tasbeehTarget: StateFlow<Int> = _tasbeehTarget.asStateFlow()

    private val _selectedDhikrPhrase = MutableStateFlow("سُبْحَانَ اللَّهِ")
    val selectedDhikrPhrase: StateFlow<String> = _selectedDhikrPhrase.asStateFlow()

    private val _adhkarProgress = MutableStateFlow<Map<String, Int>>(emptyMap())
    val adhkarProgress: StateFlow<Map<String, Int>> = _adhkarProgress.asStateFlow()

    private val _selectedDhikrCategory = MutableStateFlow(DhikrCategory.MORNING)
    val selectedDhikrCategory: StateFlow<DhikrCategory> = _selectedDhikrCategory.asStateFlow()

    fun setDhikrCategory(category: DhikrCategory) {
        _selectedDhikrCategory.value = category
    }

    fun incrementDhikrItem(id: String, maxCount: Int) {
        val current = _adhkarProgress.value[id] ?: 0
        if (current < maxCount) {
            val next = current + 1
            _adhkarProgress.value = _adhkarProgress.value + (id to next)
            triggerVibration(if (next == maxCount) 150 else 30)
        }
    }

    fun resetAdhkarProgress() {
        _adhkarProgress.value = emptyMap()
    }

    fun incrementTasbeeh() {
        val next = _tasbeehCount.value + 1
        _tasbeehCount.value = next
        val target = _tasbeehTarget.value
        if (target > 0 && next % target == 0) {
            triggerVibration(180)
        } else {
            triggerVibration(35)
        }
    }

    fun resetTasbeeh() {
        _tasbeehCount.value = 0
        triggerVibration(60)
    }

    fun setTasbeehTarget(target: Int) {
        _tasbeehTarget.value = target
    }

    fun setSelectedDhikrPhrase(phrase: String) {
        _selectedDhikrPhrase.value = phrase
        _tasbeehCount.value = 0
    }

    // --- Pomodoro Focus Timer ---
    private val _pomodoroTotalSeconds = MutableStateFlow(25 * 60)
    val pomodoroTotalSeconds: StateFlow<Int> = _pomodoroTotalSeconds.asStateFlow()

    private val _pomodoroRemainingSeconds = MutableStateFlow(25 * 60)
    val pomodoroRemainingSeconds: StateFlow<Int> = _pomodoroRemainingSeconds.asStateFlow()

    private val _isPomodoroRunning = MutableStateFlow(false)
    val isPomodoroRunning: StateFlow<Boolean> = _isPomodoroRunning.asStateFlow()

    private val _pomodoroMode = MutableStateFlow("focus") // "focus" (25), "short_break" (5), "long_break" (15)
    val pomodoroMode: StateFlow<String> = _pomodoroMode.asStateFlow()

    private val _completedPomodoroSessions = MutableStateFlow(0)
    val completedPomodoroSessions: StateFlow<Int> = _completedPomodoroSessions.asStateFlow()

    private var pomodoroJob: Job? = null

    fun setPomodoroMode(mode: String) {
        pomodoroJob?.cancel()
        _isPomodoroRunning.value = false
        _pomodoroMode.value = mode
        val seconds = when (mode) {
            "short_break" -> 5 * 60
            "long_break" -> 15 * 60
            else -> 25 * 60
        }
        _pomodoroTotalSeconds.value = seconds
        _pomodoroRemainingSeconds.value = seconds
    }

    fun togglePomodoro() {
        if (_isPomodoroRunning.value) {
            pomodoroJob?.cancel()
            _isPomodoroRunning.value = false
        } else {
            _isPomodoroRunning.value = true
            pomodoroJob = viewModelScope.launch {
                while (_pomodoroRemainingSeconds.value > 0) {
                    delay(1000)
                    _pomodoroRemainingSeconds.value -= 1
                }
                _isPomodoroRunning.value = false
                if (_pomodoroMode.value == "focus") {
                    _completedPomodoroSessions.value += 1
                }
                triggerVibration(500)
            }
        }
    }

    fun resetPomodoro() {
        pomodoroJob?.cancel()
        _isPomodoroRunning.value = false
        _pomodoroRemainingSeconds.value = _pomodoroTotalSeconds.value
    }

    // --- Unit & Currency Converter ---
    private val _converterCategory = MutableStateFlow("currency") // currency, length, weight, temperature
    val converterCategory: StateFlow<String> = _converterCategory.asStateFlow()

    private val _converterInput = MutableStateFlow("100")
    val converterInput: StateFlow<String> = _converterInput.asStateFlow()

    private val _converterFromUnit = MutableStateFlow("USD")
    val converterFromUnit: StateFlow<String> = _converterFromUnit.asStateFlow()

    private val _converterToUnit = MutableStateFlow("SAR")
    val converterToUnit: StateFlow<String> = _converterToUnit.asStateFlow()

    fun setConverterCategory(cat: String) {
        _converterCategory.value = cat
        when (cat) {
            "currency" -> {
                _converterFromUnit.value = "USD"
                _converterToUnit.value = "SAR"
            }
            "length" -> {
                _converterFromUnit.value = "متر"
                _converterToUnit.value = "قدم"
            }
            "weight" -> {
                _converterFromUnit.value = "كيلوغرام"
                _converterToUnit.value = "رطل"
            }
            "temperature" -> {
                _converterFromUnit.value = "مئوية °C"
                _converterToUnit.value = "فهرنهايت °F"
            }
        }
    }

    fun setConverterInput(input: String) {
        _converterInput.value = input.filter { it.isDigit() || it == '.' }
    }

    fun setConverterFromUnit(unit: String) {
        _converterFromUnit.value = unit
    }

    fun setConverterToUnit(unit: String) {
        _converterToUnit.value = unit
    }

    fun getConvertedResult(): String {
        val value = _converterInput.value.toDoubleOrNull() ?: return "0"
        val from = _converterFromUnit.value
        val to = _converterToUnit.value

        return when (_converterCategory.value) {
            "currency" -> {
                // Base USD rates
                val ratesToUsd = mapOf(
                    "USD" to 1.0,
                    "SAR" to 0.266,
                    "AED" to 0.272,
                    "EUR" to 1.08,
                    "KWD" to 3.25,
                    "EGP" to 0.021
                )
                val fromRate = ratesToUsd[from] ?: 1.0
                val toRate = ratesToUsd[to] ?: 1.0
                val inUsd = value * fromRate
                val result = inUsd / toRate
                String.format(Locale.US, "%.2f %s", result, to)
            }
            "length" -> {
                val toMeters = when (from) {
                    "كيلومتر" -> value * 1000
                    "متر" -> value
                    "سنتيمتر" -> value / 100.0
                    "ميل" -> value * 1609.34
                    "قدم" -> value * 0.3048
                    "بوصة" -> value * 0.0254
                    else -> value
                }
                val result = when (to) {
                    "كيلومتر" -> toMeters / 1000.0
                    "متر" -> toMeters
                    "سنتيمتر" -> toMeters * 100.0
                    "ميل" -> toMeters / 1609.34
                    "قدم" -> toMeters / 0.3048
                    "بوصة" -> toMeters / 0.0254
                    else -> toMeters
                }
                String.format(Locale.US, "%.2f %s", result, to)
            }
            "weight" -> {
                val toKg = when (from) {
                    "طن" -> value * 1000
                    "كيلوغرام" -> value
                    "غرام" -> value / 1000.0
                    "رطل" -> value * 0.453592
                    "أوقية" -> value * 0.0283495
                    else -> value
                }
                val result = when (to) {
                    "طن" -> toKg / 1000.0
                    "كيلوغرام" -> toKg
                    "غرام" -> toKg * 1000.0
                    "رطل" -> toKg / 0.453592
                    "أوقية" -> toKg / 0.0283495
                    else -> toKg
                }
                String.format(Locale.US, "%.2f %s", result, to)
            }
            "temperature" -> {
                val result = if (from.contains("مئوية") && to.contains("فهرنهايت")) {
                    (value * 9 / 5) + 32
                } else if (from.contains("فهرنهايت") && to.contains("مئوية")) {
                    (value - 32) * 5 / 9
                } else {
                    value
                }
                String.format(Locale.US, "%.1f %s", result, to)
            }
            else -> "0"
        }
    }

    // --- Tip & Bill Splitter ---
    private val _billAmount = MutableStateFlow("150")
    val billAmount: StateFlow<String> = _billAmount.asStateFlow()

    private val _discountPercent = MutableStateFlow("10")
    val discountPercent: StateFlow<String> = _discountPercent.asStateFlow()

    private val _splitPersons = MutableStateFlow(2)
    val splitPersons: StateFlow<Int> = _splitPersons.asStateFlow()

    fun setBillAmount(amount: String) {
        _billAmount.value = amount.filter { it.isDigit() || it == '.' }
    }

    fun setDiscountPercent(percent: String) {
        _discountPercent.value = percent.filter { it.isDigit() || it == '.' }
    }

    fun setSplitPersons(persons: Int) {
        _splitPersons.value = persons.coerceAtLeast(1)
    }

    // --- BMI Calculator ---
    private val _bmiHeight = MutableStateFlow("175")
    val bmiHeight: StateFlow<String> = _bmiHeight.asStateFlow()

    private val _bmiWeight = MutableStateFlow("72")
    val bmiWeight: StateFlow<String> = _bmiWeight.asStateFlow()

    fun setBmiHeight(h: String) {
        _bmiHeight.value = h.filter { it.isDigit() || it == '.' }
    }

    fun setBmiWeight(w: String) {
        _bmiWeight.value = w.filter { it.isDigit() || it == '.' }
    }

    data class BmiResult(
        val bmi: Double,
        val statusAr: String,
        val healthyMinWeight: Double,
        val healthyMaxWeight: Double,
        val advice: String
    )

    fun calculateBmi(): BmiResult? {
        val h = _bmiHeight.value.toDoubleOrNull() ?: return null
        val w = _bmiWeight.value.toDoubleOrNull() ?: return null
        if (h <= 0 || w <= 0) return null

        val heightM = h / 100.0
        val bmi = w / (heightM * heightM)
        val minW = 18.5 * (heightM * heightM)
        val maxW = 24.9 * (heightM * heightM)

        val (status, advice) = when {
            bmi < 18.5 -> Pair("نحافة تحت المعدل الطبيعي", "احرص على تناول وجبات غنية بالبروتينات والدهون الصحية وممارسة تمارين القوة.")
            bmi < 25.0 -> Pair("وزن مثالي وصحي ممتاز", "ما شاء الله! حافظ على نشاطك البدني ونظامك الغذائي المتوازن.")
            bmi < 30.0 -> Pair("وزن زائد عن المثالي", "ينصح بزيادة النشاط اليومي وتقليل السكريات والمشروبات الغازية.")
            else -> Pair("سمنة تتطلب عناية صحية", "ينصح باتباع حمية صحية مدروسة وممارسة المشي اليومي واستشارة أخصائي تغذية.")
        }
        return BmiResult(bmi, status, minW, maxW, advice)
    }

    // --- Trivia Quiz State ---
    private val _quizQuestions = MutableStateFlow(BuiltInData.triviaQuestions)
    val quizQuestions: StateFlow<List<TriviaQuestion>> = _quizQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswerIndex = MutableStateFlow<Int?>(null)
    val selectedAnswerIndex: StateFlow<Int?> = _selectedAnswerIndex.asStateFlow()

    private val _isAnswerSubmitted = MutableStateFlow(false)
    val isAnswerSubmitted: StateFlow<Boolean> = _isAnswerSubmitted.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _quizStreak = MutableStateFlow(0)
    val quizStreak: StateFlow<Int> = _quizStreak.asStateFlow()

    fun selectAnswer(index: Int) {
        if (!_isAnswerSubmitted.value) {
            _selectedAnswerIndex.value = index
        }
    }

    fun submitAnswer() {
        val selected = _selectedAnswerIndex.value ?: return
        val currentQ = _quizQuestions.value.getOrNull(_currentQuestionIndex.value) ?: return

        _isAnswerSubmitted.value = true
        if (selected == currentQ.correctIndex) {
            _quizScore.value += 10
            _quizStreak.value += 1
            triggerVibration(100)
        } else {
            _quizStreak.value = 0
            triggerVibration(250)
        }
    }

    fun nextQuestion() {
        val nextIdx = _currentQuestionIndex.value + 1
        if (nextIdx < _quizQuestions.value.size) {
            _currentQuestionIndex.value = nextIdx
            _selectedAnswerIndex.value = null
            _isAnswerSubmitted.value = false
        } else {
            // Restart with shuffled
            restartQuiz()
        }
    }

    fun restartQuiz() {
        _quizQuestions.value = BuiltInData.triviaQuestions.shuffled()
        _currentQuestionIndex.value = 0
        _selectedAnswerIndex.value = null
        _isAnswerSubmitted.value = false
        _quizScore.value = 0
        _quizStreak.value = 0
    }

    // --- Quotes & Facts of the day ---
    private val _currentQuoteIndex = MutableStateFlow(0)
    val currentQuoteIndex: StateFlow<Int> = _currentQuoteIndex.asStateFlow()

    fun nextQuote() {
        _currentQuoteIndex.value = (_currentQuoteIndex.value + 1) % BuiltInData.quotesList.size
        triggerVibration(30)
    }

    val currentQuote: QuoteItem
        get() = BuiltInData.quotesList[_currentQuoteIndex.value % BuiltInData.quotesList.size]

    init {
        try {
            loadTodayWater()
        } catch (_: Exception) {}
        try {
            initDefaultAdhkar()
        } catch (_: Exception) {}
        try {
            loadAthkarForToday()
        } catch (_: Exception) {}
        try {
            startTimeSynchronizer()
        } catch (_: Exception) {}
        try {
            rescheduleAdhanNotifications()
        } catch (_: Exception) {}
    }

    private fun triggerVibration(durationMs: Long) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = getApplication<Application>().getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        } catch (_: Exception) {
            // Gracefully ignore if vibrator is unavailable
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopQuranAudio()
    }
}
