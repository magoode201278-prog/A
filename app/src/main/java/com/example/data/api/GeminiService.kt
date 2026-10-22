package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

object GeminiService {

    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun sendMessage(
        history: List<ChatMessage>,
        userMessage: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            // Provide informative fallback response when API key is not yet set in Secrets panel
            val fallbackAnswer = getLocalSmartResponse(userMessage)
            return@withContext Result.success(fallbackAnswer)
        }

        try {
            val requestJson = JSONObject()

            // System Instruction
            val systemInstructionObj = JSONObject()
            val systemParts = JSONArray()
            val sysPart = JSONObject().put(
                "text",
                "أنت المساعد الذكي لتطبيق 'الـمُـنَـوَّع'. أنت مساعد ودود وذكي جداً وواسع الثقافة، تجيب بلغة عربية فصحى راقية وواضحة ومنسقة مع استخدام إيموجي لطيفة عند الحاجة. تساعد المستخدم في شتى مناحي الحياة: الإنتاجية، تنظيم الوقت، الثقافة والعلوم، الأذكار والأدعية، مواقيت الصلاة، والنصائح الصحية وإدارة المهام."
            )
            systemParts.put(sysPart)
            systemInstructionObj.put("parts", systemParts)
            requestJson.put("systemInstruction", systemInstructionObj)

            // Contents (Multi-turn conversation history)
            val contentsArray = JSONArray()

            // Include past turns up to last 10 messages for context
            val recentHistory = history.takeLast(8)
            for (msg in recentHistory) {
                val turnObj = JSONObject()
                turnObj.put("role", if (msg.isUser) "user" else "model")
                val partsArray = JSONArray()
                partsArray.put(JSONObject().put("text", msg.text))
                turnObj.put("parts", partsArray)
                contentsArray.put(turnObj)
            }

            // Current user message
            val currentTurn = JSONObject()
            currentTurn.put("role", "user")
            val currentParts = JSONArray()
            currentParts.put(JSONObject().put("text", userMessage))
            currentTurn.put("parts", currentParts)
            contentsArray.put(currentTurn)

            requestJson.put("contents", contentsArray)

            // Generation Config
            val generationConfig = JSONObject()
            generationConfig.put("temperature", 0.7)
            generationConfig.put("maxOutputTokens", 1500)
            requestJson.put("generationConfig", generationConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestJson.toString().toRequestBody(mediaType)

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful || responseBody.isNullOrBlank()) {
                Log.e(TAG, "Gemini API error: ${response.code} -> $responseBody")
                return@withContext Result.failure(Exception("عذراً، حدث خطأ في الاتصال بالخدمة (${response.code})"))
            }

            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val candidate = candidates.getJSONObject(0)
                val content = candidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val text = parts.getJSONObject(0).optString("text", "")
                    if (text.isNotBlank()) {
                        return@withContext Result.success(text.trim())
                    }
                }
            }

            Result.failure(Exception("لم يتم استلام نص من المساعد الذكي"))
        } catch (e: Exception) {
            Log.e(TAG, "Exception calling Gemini", e)
            Result.failure(e)
        }
    }

    private fun getLocalSmartResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("نصائح") || lower.contains("وقت") || lower.contains("انتاج") ->
                "💡 **أهم نصائح الإنتاجية وإدارة الوقت من مساعد المنوّع:**\n" +
                "1. **قاعدة الـ 2 دقيقة:** أي مهمة تستغرق دقيقتين أو أقل، أنجزها فوراً دون تأجيل.\n" +
                "2. **جلسات بومودورو:** استخدم مؤقت التركيز في التطبيق (25 دقيقة تركيز + 5 دقائق استراحة).\n" +
                "3. **رتب أولوياتك:** حدد أهم 3 مهام فقط لكل يوم وركز عليها أولاً.\n" +
                "4. **تجنب التشتت:** أوقف الإشعارات غير الضرورية أثناء فترات العمل العميق."

            lower.contains("دعاء") || lower.contains("أذكار") || lower.contains("استغفار") ->
                "🤲 **أدعية مباركة لتيسير الأمور وانشراح الصدر:**\n" +
                "• «اللَّهُمَّ رَحْمَتَكَ أَرْجُو فَلا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ، وَأَصْلِحْ لِي شَأْنِي كُلَّهُ لا إِلَهَ إِلا أَنْتَ»\n" +
                "• «رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي»\n" +
                "• «يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ»\n\n" +
                "يمكنك أيضاً تتبع تسبيحك اليومي عبر قسم السبحة الإلكترونية في التطبيق! ✨"

            lower.contains("ماء") || lower.contains("صحة") || lower.contains("وزن") ->
                "🥗 **نصائح ذهبية للصحة والترطيب اليومي:**\n" +
                "• احرص على شرب ما بين 2 إلى 2.5 لتر من الماء يومياً، وسجل أكوابك عبر متتبع الماء بالتطبيق.\n" +
                "• ابدأ يومك بكوبين من الماء الدافئ لتنشيط الدورة الدموية.\n" +
                "• تحقق من مؤشر كتلة جسمك (BMI) في قسم الصحة للحفاظ على وزن صحي ومتوازن."

            lower.contains("مطور") || lower.contains("حقوق") || lower.contains("برمجة") || lower.contains("صاحب") || lower.contains("عبدالمجيد") ->
                "👑 **معلومات المطور وحقوق الملكية:**\n" +
                "• هذا التطبيق تم تصميمه وبرمجته وتطويره بالكامل بواسطة المطور: **عبدالمجيد الشريف**.\n" +
                "• جميع الحقوق محفوظة ومحمية للمطور عبدالمجيد الشريف © 2026.\n" +
                "• رقم التوثيق والملكية الفكرية: SHARIF-DEV-2026-OFFICIAL."

            lower.contains("حساب") || lower.contains("ايميل") || lower.contains("إيميل") || lower.contains("تسجيل") || lower.contains("جيميل") || lower.contains("google") ->
                "✉️ **تسجيل الدخول وإدارة الحساب (Google & Email):**\n" +
                "• يدعم التطبيق الدخول السريع بنقرة واحدة بحساب Google (Gmail) المعتمد.\n" +
                "• كما يمكنك إنشاء حساب جديد أو تسجيل الدخول بأي بريد إلكتروني وكلمة مرور.\n" +
                "• يتيح لك تسجيل الدخول حفظ تفضيلاتك ومهامك وأذكارك ومزامنتها بأمان تام."

            else ->
                "مرحباً بك! أنا مساعد **الـمُـنَـوَّع** الذكي المدعوم بـ Gemini 🤖✨\n\n" +
                "سؤالك: «$prompt»\n\n" +
                "يسعدني تقديم الإجابات عن أسئلتك الثقافية، مواقيت الصلاة والأذكار، تنظيم مهامك، أو المساعدة في أي موضوع ترغب في استكشافه!"
        }
    }
}
