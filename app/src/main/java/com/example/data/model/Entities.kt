package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "عام", // عام, عمل, شخصي, دراسة, تسوق, صحة
    val priority: Int = 1, // 0: منخفض, 1: متوسط, 2: عالي
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLog(
    @PrimaryKey
    val dateKey: String, // e.g. "2026-10-05"
    val amountMl: Int = 0,
    val targetMl: Int = 2500,
    val cupsCount: Int = 0
)

@Entity(tableName = "custom_counters")
data class CustomCounter(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val count: Int = 0,
    val target: Int = 33
)

@Entity(tableName = "daily_adhkar")
data class DhikrEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val text: String,
    val virtue: String = "",
    val targetCount: Int = 33,
    val currentCount: Int = 0,
    val category: String = "تسبيح واستغفار", // أذكار الصباح, أذكار المساء, أذكار النوم, تسبيح واستغفار
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class DhikrItem(
    val id: String,
    val text: String,
    val countTarget: Int,
    val virtue: String,
    val category: DhikrCategory
)

enum class DhikrCategory(val title: String) {
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء"),
    SLEEP("أذكار النوم"),
    GENERAL("تسبيح واستغفار")
}

/**
 * Dedicated Athkar data model representing Morning and Evening remembrances
 * with repetition goals, current completion state, and progress calculation.
 */
enum class AthkarType(val titleAr: String, val icon: String) {
    MORNING("أذكار الصباح", "🌅"),
    EVENING("أذكار المساء", "🌇")
}

data class Athkar(
    val id: String,
    val text: String,
    val virtue: String = "",
    val repeatCount: Int = 1,
    val currentCount: Int = 0,
    val type: AthkarType = AthkarType.MORNING,
    val reference: String = "",
    val isCompleted: Boolean = false
) {
    val progress: Float
        get() = if (repeatCount > 0) (currentCount.toFloat() / repeatCount.toFloat()).coerceIn(0f, 1f) else 0f

    val remainingCount: Int
        get() = (repeatCount - currentCount).coerceAtLeast(0)
}

data class TriviaQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val category: String
)

data class FactItem(
    val id: Int,
    val category: String,
    val fact: String,
    val tag: String
)

data class QuoteItem(
    val id: Int,
    val text: String,
    val author: String,
    val category: String
)

data class NewsArticle(
    val id: Int,
    val title: String,
    val summary: String,
    val source: String,
    val category: String, // عاجل, تقنية, اقتصاد, صحة, علوم, منوعات, رياضة
    val timeAgo: String,
    val isBreaking: Boolean = false,
    val readsCount: Int = 145,
    val countryCode: String = "ALL",
    val isLive: Boolean = false,
    val likesCount: Int = 24,
    val publishedTimestampMs: Long = System.currentTimeMillis(),
    val isVerifiedSource: Boolean = true,
    val sourceType: String = "وكالة أنباء رسمية", // وكالة أنباء رسمية, وكالة دولية مستقلة, اقتصاد ومالية, منظمة دولية, مرصد علمي
    val sourceIcon: String = "🏛️",
    val sourceCredibilityScore: Int = 99,
    val sourceHandle: String = "@OfficialAgency",
    val verificationDetails: String = "مصدر موثق معتمد يخضع لمعايير التحقق الصحفي والدقة",
    val tournamentTag: String? = null // دوري روشن 🇸🇦, أبطال أوروبا 🏆, الدوري الإنجليزي 🏴󠁧󠁢󠁥󠁮󠁧󠁿, الدوري الإسباني 🇪🇸, سوق الانتقالات 🔄, كأس العالم 2026 🌍, دوري أبطال آسيا 🌏
)

data class FootballMatch(
    val id: Int,
    val homeTeam: String,
    val awayTeam: String,
    val homeLogo: String = "⚽",
    val awayLogo: String = "⚽",
    val league: String, // دوري روشن السعودي 🇸🇦, دوري أبطال أوروبا 🏆, الدوري الإنجليزي الممتاز 🏴󠁧󠁢󠁥󠁮󠁧󠁿, الدوري الإسباني 🇪🇸, دوري أبطال إفريقيا 🌍
    val status: String, // مباشر 🔴, قريباً ⏱️, انتهت ✓
    val matchTime: String, // e.g. "الدقيقة 74'", "22:00", "FT (انتهت)"
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val stadium: String = "",
    val round: String = "الجولة 24",
    val channel: String = "SSC / beIN Sports",
    val isHot: Boolean = false
)

data class TrustedAgencyInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val icon: String,
    val type: String, // وكالة أنباء رسمية, شبكة دولية مستقلة, اقتصاد وأسواق, منظمة أممية, مرصد علمي
    val credibilityPercent: Int,
    val handle: String,
    val website: String,
    val description: String,
    val countryBadge: String
)

data class StoreDeal(
    val id: Int,
    val storeName: String,
    val storeCategory: String, // إلكترونيات, أزياء, سوبرماركت, سفر, جمال, مستلزمات منزلية, توصيل
    val title: String,
    val discountBadge: String, // مثلاً "خصم 50%", "كود 15%", "شحن مجاني"
    val couponCode: String? = null,
    val originalPrice: Double? = null,
    val discountedPrice: Double? = null,
    val expiryText: String = "ينتهي قريباً",
    val description: String = "",
    val countryCode: String = "ALL",
    val verifiedToday: Boolean = true,
    val usesToday: Int = 890,
    val isHot: Boolean = false
)

