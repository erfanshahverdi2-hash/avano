package com.avano.ai

import com.avano.data.settings.AppPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Thin wrapper around an OpenAI-compatible API for optional online content generation.
 * All methods fail soft (return null) so the offline experience never breaks.
 */
class AiClient(private val prefs: AppPrefs) {

    @Volatile private var cached: Pair<String, AiApi>? = null

    private fun api(baseUrl: String): AiApi {
        cached?.let { if (it.first == baseUrl) return it.second }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()
        val retrofit = Retrofit.Builder()
            .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create(AiApi::class.java).also { cached = baseUrl to it }
    }

    /** Returns generated text, or null if disabled / no key / network failure. */
    suspend fun generate(systemPrompt: String, userPrompt: String): String? =
        withContext(Dispatchers.IO) {
            val settings = prefs.aiSettings()
            if (!settings.enabled || settings.apiKey.isBlank()) return@withContext null
            try {
                val resp = api(settings.baseUrl).complete(
                    auth = "Bearer ${settings.apiKey}",
                    body = ChatRequest(
                        model = settings.model,
                        messages = listOf(
                            ChatMessage("system", systemPrompt),
                            ChatMessage("user", userPrompt)
                        )
                    )
                )
                resp.choices.firstOrNull()?.message?.content?.trim()
            } catch (e: Exception) {
                null
            }
        }

    suspend fun generateLesson(moduleTitle: String, topic: String, levelLabel: String): String? =
        generate(
            systemPrompt = "تو یک مربی حرفه‌ای فن بیان، گویندگی، دوبلاژ و آموزش موسیقی هستی. " +
                "فارسی روان و آموزشی بنویس. خروجی فقط متن درس، در ۲ تا ۴ پاراگراف.",
            userPrompt = "یک درس دربارهٔ «$topic» برای ماژول «$moduleTitle» در سطح «$levelLabel» بنویس."
        )

    suspend fun generateDiet(profileSummary: String): String? =
        generate(
            systemPrompt = "تو یک دستیار سلامت عمومی هستی، نه پزشک. برنامهٔ غذایی متعادل و " +
                "غیرپزشکی بده و در انتها یادآوری کن که این توصیهٔ پزشکی نیست. فارسی بنویس.",
            userPrompt = "برای این فرد یک برنامهٔ غذایی روزانه پیشنهاد بده:\n$profileSummary"
        )

    /**
     * AI admin: generate a full lesson package (body + quiz + exercises) as strict JSON.
     * Returns null if disabled / no key / network failure / unparseable.
     */
    suspend fun generateLessonPackage(moduleTitle: String, topic: String, levelLabel: String): GenLesson? {
        val prompt = "یک بستهٔ آموزشی کامل برای ماژول «$moduleTitle»، موضوع «$topic»، " +
            "سطح «$levelLabel» بساز.\n" +
            "فقط و فقط یک شیء JSON معتبر (بدون هر متن اضافه) با این ساختار برگردان:\n" +
            "{\n  \"title\": string,\n  \"body\": string,\n" +
            "  \"questions\": [ { \"prompt\": string, \"options\": [string,string,string,string], \"correctIndex\": number } ],\n" +
            "  \"exercises\": [ { \"title\": string, \"instructions\": string, " +
            "\"type\": one of [\"pitch\",\"listening\",\"note_reading\",\"recording\",\"dubbing\",\"tongue_twister\",\"breath\",\"rhythm\",\"reading\"], " +
            "\"passage\": string|null, \"targetNote\": string|null } ]\n}\n" +
            "body در ۲ تا ۴ پاراگراف فارسی آموزشی؛ ۲ تا ۳ سؤال چهارگزینه‌ای؛ ۱ تا ۲ تمرین. targetNote فقط برای type=pitch از نت‌های C4,D4,E4,F4,G4,A4,B4,C5."
        val raw = generate(
            systemPrompt = "تو یک طراح محتوای آموزشی فن بیان، گویندگی، دوبلاژ و موسیقی هستی. " +
                "فارسی روان می‌نویسی و خروجی‌ات همیشه JSON معتبر است.",
            userPrompt = prompt
        ) ?: return null
        return LessonJson.parse(raw)
    }
}
