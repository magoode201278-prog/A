package com.example.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * Supported app languages
 */
enum class AppLanguage(
    val code: String,
    val displayNameAr: String,
    val nativeName: String,
    val flag: String,
    val isRtl: Boolean
) {
    ARABIC("ar", "العربية", "العربية", "🇸🇦", true),
    ENGLISH("en", "الإنجليزية", "English", "🇬🇧", false),
    FRENCH("fr", "الفرنسية", "Français", "🇫🇷", false),
    TURKISH("tr", "التركية", "Türkçe", "🇹🇷", false),
    URDU("ur", "الأردية", "اردو", "🇵🇰", true),
    INDONESIAN("id", "الإندونيسية", "Bahasa Indonesia", "🇮🇩", false);

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code.equals(code, ignoreCase = true) } ?: ARABIC
    }
}

/**
 * Composition local to access current AppLanguage anywhere in Compose tree
 */
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ARABIC }

/**
 * Universal translation dictionary providing instant multi-lingual localization
 */
object AppStrings {

    fun get(key: String, language: AppLanguage = AppLanguage.ARABIC): String {
        return translations[language]?.get(key)
            ?: translations[AppLanguage.ARABIC]?.get(key)
            ?: key
    }

    private val arMap = mapOf(
        // General / App info
        "app_name" to "المنوّع",
        "app_tagline" to "تطبيقك المنوّع والشامل لكل ما تحتاجه",
        "app_subtitle" to "أدواتك، روحانياتك، صحتك، وثقافتك في منصة واحدة أنيقة",
        "welcome" to "مرحباً بك في المنوّع",
        "settings" to "الإعدادات واللغة",
        "language" to "لغة التطبيق",
        "select_language" to "اختر لغة الواجهة",
        "country_and_city" to "الدولة والمدينة",
        "select_country" to "اختر الدولة",
        "select_city" to "اختر المدينة",
        "dark_mode" to "الوضع الداكن",
        "light_mode" to "الوضع الفاتح",
        "theme" to "المظهر والتصميم",

        // Navigation Tabs
        "tab_home" to "الرئيسية",
        "tab_prayer_qibla" to "المواقيت",
        "tab_account" to "الحساب",
        "tab_remembrance" to "الأذكار",
        "tab_health_tasks" to "الصحة",
        "tab_tools" to "الأدوات",
        "tab_culture" to "ثقافة",
        "tab_ai" to "المساعد الذكي",
        "tab_cards" to "الإهداءات",
        "tab_favorites" to "المفضلة",
        "tab_settings" to "الإعدادات",

        // Time, Date & Prayers
        "live_sync_active" to "تزامن لحظي نشط ⚡",
        "next_prayer" to "الصلاة القادمة",
        "prayer_fajr" to "الفجر",
        "prayer_sunrise" to "الشروق",
        "prayer_dhuhr" to "الظهر",
        "prayer_asr" to "العصر",
        "prayer_maghrib" to "المغرب",
        "prayer_isha" to "العشاء",
        "qibla_direction" to "اتجاه القبلة",
        "remaining_time" to "الوقت المتبقي",
        "now_time" to "الوقت الآن",
        "hijri_calendar" to "التقويم الهجري",
        "gregorian_calendar" to "التقويم الميلادي",
        "sync_time_date" to "الوقت والتاريخ المتزامن",
        "moon_sighting_adjust" to "معايرة الرؤية الهلالية",
        "days_offset" to "يوم",

        // Tools
        "converter" to "المحول الذكي",
        "discount_calc" to "حاسبة الخصم",
        "pomodoro" to "مؤقت بومودورو",
        "length" to "الطول",
        "weight" to "الوزن",
        "temperature" to "الحرارة",
        "digital_data" to "البيانات",
        "currency" to "العملات",
        "speed" to "السرعة",
        "time_unit" to "الوقت",

        // Quick Actions & Features
        "quick_tools" to "أدواتك السريعة",
        "water_tracker" to "متتبع شرب الماء",
        "daily_tasks" to "مهامك اليومية",
        "daily_dhikr" to "أذكار اليوم",
        "quote_of_day" to "حكمة اليوم",
        "copy" to "نسخ",
        "copied_success" to "تم النسخ بنجاح",
        "share" to "مشاركة",
        "next" to "التالي",
        "previous" to "السابق",
        "start" to "بدء",
        "pause" to "إيقاف مؤقت",
        "reset" to "إعادة تعيين",
        "save" to "حفظ",
        "cancel" to "إلغاء",
        "add" to "إضافة",
        "delete" to "حذف",
        "completed" to "مكتمل",
        "search" to "بحث",

        // Countries labels
        "saudi_arabia" to "السعودية",
        "egypt" to "مصر",
        "uae" to "الإمارات",
        "kuwait" to "الكويت",
        "jordan" to "الأردن",
        "morocco" to "المغرب",
        "algeria" to "الجزائر",
        "iraq" to "العراق",
        "qatar" to "قطر",
        "oman" to "عُمان",
        "bahrain" to "البحرين",
        "turkey" to "تركيا",
        "indonesia" to "إندونيسيا",
        "malaysia" to "ماليزيا",
        "uk" to "المملكة المتحدة",
        "france" to "فرنسا",
        "usa" to "الولايات المتحدة",
        "canada" to "كندا",
        "germany" to "ألمانيا"
    )

    private val enMap = mapOf(
        // General / App info
        "app_name" to "Al-Munawwa",
        "app_tagline" to "Your comprehensive, versatile all-in-one companion",
        "app_subtitle" to "Tools, spirituality, health, and knowledge in one elegant hub",
        "welcome" to "Welcome to Al-Munawwa",
        "settings" to "Settings & Language",
        "language" to "App Language",
        "select_language" to "Choose Interface Language",
        "country_and_city" to "Country & City",
        "select_country" to "Choose Country",
        "select_city" to "Choose City",
        "dark_mode" to "Dark Mode",
        "light_mode" to "Light Mode",
        "theme" to "Theme & Appearance",

        // Navigation Tabs
        "tab_home" to "Home",
        "tab_prayer_qibla" to "Prayer & Qibla",
        "tab_account" to "Account Login",
        "tab_remembrance" to "Tasbih",
        "tab_health_tasks" to "Health & Tasks",
        "tab_tools" to "Tools",
        "tab_culture" to "Trivia & Culture",
        "tab_ai" to "AI Assistant",
        "tab_cards" to "Greeting Cards",
        "tab_favorites" to "Favorites",
        "tab_settings" to "Settings",

        // Time, Date & Prayers
        "live_sync_active" to "Live Sync Active ⚡",
        "next_prayer" to "Next Prayer",
        "prayer_fajr" to "Fajr",
        "prayer_sunrise" to "Sunrise",
        "prayer_dhuhr" to "Dhuhr",
        "prayer_asr" to "Asr",
        "prayer_maghrib" to "Maghrib",
        "prayer_isha" to "Isha",
        "qibla_direction" to "Qibla Direction",
        "remaining_time" to "Time Remaining",
        "now_time" to "Current Time",
        "hijri_calendar" to "Hijri Calendar",
        "gregorian_calendar" to "Gregorian Calendar",
        "sync_time_date" to "Synchronized Time & Date",
        "moon_sighting_adjust" to "Hijri Moon Calibration",
        "days_offset" to "day",

        // Tools
        "converter" to "Smart Converter",
        "discount_calc" to "Discount Calculator",
        "pomodoro" to "Pomodoro Timer",
        "length" to "Length",
        "weight" to "Weight",
        "temperature" to "Temperature",
        "digital_data" to "Digital Data",
        "currency" to "Currency",
        "speed" to "Speed",
        "time_unit" to "Time",

        // Quick Actions & Features
        "quick_tools" to "Quick Tools",
        "water_tracker" to "Water Intake Tracker",
        "daily_tasks" to "Daily Tasks",
        "daily_dhikr" to "Daily Remembrances",
        "quote_of_day" to "Quote of the Day",
        "copy" to "Copy",
        "copied_success" to "Copied successfully",
        "share" to "Share",
        "next" to "Next",
        "previous" to "Previous",
        "start" to "Start",
        "pause" to "Pause",
        "reset" to "Reset",
        "save" to "Save",
        "cancel" to "Cancel",
        "add" to "Add",
        "delete" to "Delete",
        "completed" to "Completed",
        "search" to "Search",

        // Countries labels
        "saudi_arabia" to "Saudi Arabia",
        "egypt" to "Egypt",
        "uae" to "UAE",
        "kuwait" to "Kuwait",
        "jordan" to "Jordan",
        "morocco" to "Morocco",
        "algeria" to "Algeria",
        "iraq" to "Iraq",
        "qatar" to "Qatar",
        "oman" to "Oman",
        "bahrain" to "Bahrain",
        "turkey" to "Turkey",
        "indonesia" to "Indonesia",
        "malaysia" to "Malaysia",
        "uk" to "United Kingdom",
        "france" to "France",
        "usa" to "United States",
        "canada" to "Canada",
        "germany" to "Germany"
    )

    private val frMap = mapOf(
        "app_name" to "Al-Munawwa",
        "app_tagline" to "Votre compagnon tout-en-un élégant et complet",
        "app_subtitle" to "Outils, spiritualité, santé et culture dans une interface fluide",
        "welcome" to "Bienvenue sur Al-Munawwa",
        "settings" to "Paramètres & Langue",
        "language" to "Langue de l'application",
        "select_language" to "Choisir la langue",
        "country_and_city" to "Pays & Ville",
        "select_country" to "Choisir le pays",
        "select_city" to "Choisir la ville",
        "dark_mode" to "Mode sombre",
        "light_mode" to "Mode clair",
        "theme" to "Thème & Apparence",
        "tab_home" to "Accueil",
        "tab_prayer_qibla" to "Prières & Qibla",
        "tab_account" to "Compte & Connexion",
        "tab_remembrance" to "Chapelet",
        "tab_health_tasks" to "Santé & Tâches",
        "tab_tools" to "Outils",
        "tab_culture" to "Culture & Quiz",
        "tab_ai" to "Assistant IA",
        "tab_cards" to "Cartes de vœux",
        "tab_favorites" to "Favoris",
        "tab_settings" to "Paramètres",
        "live_sync_active" to "Sync en direct active ⚡",
        "next_prayer" to "Prochaine prière",
        "prayer_fajr" to "Fajr",
        "prayer_sunrise" to "Chourouk",
        "prayer_dhuhr" to "Dhuhr",
        "prayer_asr" to "Asr",
        "prayer_maghrib" to "Maghrib",
        "prayer_isha" to "Isha",
        "qibla_direction" to "Direction de la Qibla",
        "remaining_time" to "Temps restant",
        "now_time" to "Heure actuelle",
        "hijri_calendar" to "Calendrier hégirien",
        "gregorian_calendar" to "Calendrier grégorien",
        "sync_time_date" to "Heure & Date synchronisées",
        "converter" to "Convertisseur intelligent",
        "discount_calc" to "Calculateur de rabais",
        "pomodoro" to "Minuteur Pomodoro",
        "quick_tools" to "Outils rapides",
        "water_tracker" to "Suivi de l'eau",
        "daily_tasks" to "Tâches du jour",
        "daily_dhikr" to "Invocations",
        "quote_of_day" to "Pensée du jour",
        "copy" to "Copier",
        "copied_success" to "Copié avec succès",
        "saudi_arabia" to "Arabie Saoudite",
        "egypt" to "Égypte",
        "uae" to "Émirats Arabes Unis",
        "turkey" to "Turquie",
        "france" to "France"
    )

    private val trMap = mapOf(
        "app_name" to "Al-Munawwa",
        "app_tagline" to "Kapsamlı ve çok yönlü hepsi bir arada uygulamanız",
        "app_subtitle" to "Araçlar, maneviyat, sağlık ve kültür tek bir şık arayüzde",
        "welcome" to "Al-Munawwa'ya Hoş Geldiniz",
        "settings" to "Ayarlar & Dil",
        "language" to "Uygulama Dili",
        "select_language" to "Dil Seçimi",
        "country_and_city" to "Ülke ve Şehir",
        "select_country" to "Ülke Seç",
        "select_city" to "Şehir Seç",
        "dark_mode" to "Karanlık Mod",
        "light_mode" to "Aydınlık Mod",
        "theme" to "Tema ve Görünüm",
        "tab_home" to "Ana Sayfa",
        "tab_prayer_qibla" to "Namaz & Kıble",
        "tab_account" to "Hesap & Giriş",
        "tab_remembrance" to "Tesbih",
        "tab_health_tasks" to "Sağlık & Görevler",
        "tab_tools" to "Araçlar",
        "tab_culture" to "Kültür & Bilgi",
        "tab_ai" to "Yapay Zeka Asistanı",
        "tab_cards" to "Tebrik Kartları",
        "tab_favorites" to "Favoriler",
        "tab_settings" to "Ayarlar",
        "live_sync_active" to "Canlı Senkronizasyon Aktif ⚡",
        "next_prayer" to "Sıradaki Vakit",
        "prayer_fajr" to "İmsak",
        "prayer_sunrise" to "Güneş",
        "prayer_dhuhr" to "Öğle",
        "prayer_asr" to "İkindi",
        "prayer_maghrib" to "Akşam",
        "prayer_isha" to "Yatsı",
        "qibla_direction" to "Kıble Yönü",
        "remaining_time" to "Kalan Süre",
        "now_time" to "Şu Anki Saat",
        "hijri_calendar" to "Hicri Takvim",
        "gregorian_calendar" to "Miladi Takvim",
        "sync_time_date" to "Senkronize Saat ve Tarih",
        "converter" to "Akıllı Dönüştürücü",
        "discount_calc" to "İndirim Hesaplayıcı",
        "pomodoro" to "Pomodoro Zamanlayıcı",
        "quick_tools" to "Hızlı Araçlar",
        "water_tracker" to "Su Takibi",
        "daily_tasks" to "Günlük Görevler",
        "daily_dhikr" to "Zikirler",
        "quote_of_day" to "Günün Sözü",
        "copy" to "Kopyala",
        "copied_success" to "Başarıyla kopyalandı",
        "turkey" to "Türkiye",
        "saudi_arabia" to "Suudi Arabistan"
    )

    private val urMap = mapOf(
        "app_name" to "المنوّع",
        "app_tagline" to "آپ کا ہمہ جہت اور جامع روزمرہ ساتھی",
        "app_subtitle" to "روزمرہ اوزار، روحانیت، صحت اور معلومات ایک ہی خوبصورت جگہ",
        "welcome" to "المنوّع میں خوش آمدید",
        "settings" to "ترتیبات اور زبان",
        "language" to "ایپ کی زبان",
        "select_language" to "زبان منتخب کریں",
        "country_and_city" to "ملک اور شہر",
        "select_country" to "ملک کا انتخاب",
        "select_city" to "شہر کا انتخاب",
        "dark_mode" to "ڈارک موڈ",
        "light_mode" to "لائٹ موڈ",
        "theme" to "تھیم اور ظاہری شکل",
        "tab_home" to "صفحہ اول",
        "tab_prayer_qibla" to "نماز کے اوقات و قبلہ",
        "tab_account" to "اکاؤنٹ اور لاگ ان",
        "tab_remembrance" to "تسبیح اور اذکار",
        "tab_health_tasks" to "صحت اور کام",
        "tab_tools" to "اوزار",
        "tab_culture" to "ثقافت اور سوالات",
        "tab_ai" to "ذہین معاون",
        "tab_cards" to "مبارکباد کارڈز",
        "tab_favorites" to "پسندیدہ",
        "tab_settings" to "ترتیبات",
        "live_sync_active" to "لائیو مطابقت پذیری فعال ہے ⚡",
        "next_prayer" to "اگلی نماز",
        "prayer_fajr" to "فجر",
        "prayer_sunrise" to "طلوع آفتاب",
        "prayer_dhuhr" to "ظہر",
        "prayer_asr" to "عصر",
        "prayer_maghrib" to "مغرب",
        "prayer_isha" to "عشاء",
        "qibla_direction" to "قبلہ کی سمت",
        "remaining_time" to "باقی وقت",
        "now_time" to "موجودہ وقت",
        "hijri_calendar" to "ہجری کیلنڈر",
        "gregorian_calendar" to "عیسوی کیلنڈر",
        "sync_time_date" to "ہم آہنگ وقت اور تاریخ",
        "converter" to "اسمارٹ کنورٹر",
        "discount_calc" to "رعایت کیلکولیٹر",
        "pomodoro" to "پومودورو ٹائمر",
        "quick_tools" to "فوری اوزار",
        "water_tracker" to "پانی کا ٹریکر",
        "daily_tasks" to "روزانہ کے کام",
        "daily_dhikr" to "روزانہ کے اذکار",
        "quote_of_day" to "آج کا قول",
        "copy" to "کاپی",
        "copied_success" to "کامیابی سے کاپی ہوگیا",
        "saudi_arabia" to "سعودی عرب",
        "pakistan" to "پاکستان"
    )

    private val idMap = mapOf(
        "app_name" to "Al-Munawwa",
        "app_tagline" to "Sahabat serbaguna harian lengkap Anda",
        "app_subtitle" to "Alat harian, ibadah, kesehatan, dan wawasan dalam satu aplikasi indah",
        "welcome" to "Selamat Datang di Al-Munawwa",
        "settings" to "Pengaturan & Bahasa",
        "language" to "Bahasa Aplikasi",
        "select_language" to "Pilih Bahasa Antarmuka",
        "country_and_city" to "Negara & Kota",
        "select_country" to "Pilih Negara",
        "select_city" to "Pilih Kota",
        "dark_mode" to "Mode Gelap",
        "light_mode" to "Mode Terang",
        "theme" to "Tema & Tampilan",
        "tab_home" to "Beranda",
        "tab_prayer_qibla" to "Jadwal Shalat & Kiblat",
        "tab_account" to "Akun & Masuk",
        "tab_remembrance" to "Tasbih",
        "tab_health_tasks" to "Kesehatan & Tugas",
        "tab_tools" to "Alat",
        "tab_culture" to "Wawasan & Kuis",
        "tab_ai" to "Asisten AI",
        "tab_cards" to "Kartu Ucapan",
        "tab_favorites" to "Favorit",
        "tab_settings" to "Pengaturan",
        "live_sync_active" to "Sinkronisasi Langsung Aktif ⚡",
        "next_prayer" to "Shalat Berikutnya",
        "prayer_fajr" to "Subuh",
        "prayer_sunrise" to "Terbit",
        "prayer_dhuhr" to "Dzuhur",
        "prayer_asr" to "Ashar",
        "prayer_maghrib" to "Maghrib",
        "prayer_isha" to "Isya",
        "qibla_direction" to "Arah Kiblat",
        "remaining_time" to "Waktu Tersisa",
        "now_time" to "Waktu Sekarang",
        "hijri_calendar" to "Kalender Hijriah",
        "gregorian_calendar" to "Kalender Masehi",
        "sync_time_date" to "Waktu & Tanggal Tersinkronisasi",
        "converter" to "Konverter Pintar",
        "discount_calc" to "Kalkulator Diskon",
        "pomodoro" to "Timer Pomodoro",
        "quick_tools" to "Alat Cepat",
        "water_tracker" to "Pelacak Air Minum",
        "daily_tasks" to "Tugas Harian",
        "daily_dhikr" to "Dzikir Harian",
        "quote_of_day" to "Kutipan Hari Ini",
        "copy" to "Salin",
        "copied_success" to "Berhasil disalin",
        "indonesia" to "Indonesia",
        "saudi_arabia" to "Arab Saudi"
    )

    private val translations: Map<AppLanguage, Map<String, String>> = mapOf(
        AppLanguage.ARABIC to arMap,
        AppLanguage.ENGLISH to enMap,
        AppLanguage.FRENCH to frMap,
        AppLanguage.TURKISH to trMap,
        AppLanguage.URDU to urMap,
        AppLanguage.INDONESIAN to idMap
    )
}

/**
 * Convenience Compose function to look up translated string
 */
@Composable
fun appStringResource(key: String): String {
    val currentLang = LocalAppLanguage.current
    return AppStrings.get(key, currentLang)
}
