package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.AiModelRate
import com.example.data.model.AppLocale
import com.example.data.model.BrandConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AiCompletionResult(
    val reply: String,
    val inputTokens: Int,
    val outputTokens: Int
)

class AiServiceClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun complete(
        model: AiModelRate,
        systemPrompt: String,
        history: List<Pair<String, String>>,
        userMessage: String,
        locale: AppLocale
    ): AiCompletionResult = withContext(Dispatchers.IO) {
        val approxInputTokens = ((systemPrompt.length + history.sumOf { it.second.length } + userMessage.length) / 4).coerceAtLeast(32)

        val liveReply = when (model.provider) {
            "openai" -> callOpenAiIfConfigured(model.modelId, systemPrompt, history, userMessage)
            "anthropic" -> callAnthropicIfConfigured(model.modelId, systemPrompt, history, userMessage)
            "google" -> callGoogleIfConfigured(model.modelId, systemPrompt, history, userMessage)
            else -> null
        }

        if (liveReply != null) {
            return@withContext liveReply
        }

        // Structured local agency advisor fallback when API keys are not set in Secrets/BuildConfig
        val fallbackReply = buildLocalAgencyResponse(userMessage, locale, model.displayName)
        val approxOutputTokens = (fallbackReply.length / 4).coerceAtLeast(48)
        AiCompletionResult(
            reply = fallbackReply,
            inputTokens = approxInputTokens,
            outputTokens = approxOutputTokens
        )
    }

    private fun callOpenAiIfConfigured(
        modelId: String,
        systemPrompt: String,
        history: List<Pair<String, String>>,
        userMessage: String
    ): AiCompletionResult? {
        val apiKey = BuildConfig.OPENAI_API_KEY
        if (apiKey.isBlank()) return null

        return runCatching {
            val msgs = JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", systemPrompt))
                history.takeLast(6).forEach { (role, content) ->
                    put(JSONObject().put("role", role).put("content", content))
                }
                put(JSONObject().put("role", "user").put("content", userMessage))
            }
            val body = JSONObject()
                .put("model", modelId)
                .put("messages", msgs)
                .toString()
                .toRequestBody(jsonMediaType)

            val req = Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .header("Authorization", "Bearer $apiKey")
                .post(body)
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string().orEmpty())
                val text = json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                val usage = json.optJSONObject("usage")
                AiCompletionResult(
                    reply = text.trim(),
                    inputTokens = usage?.optInt("prompt_tokens", 120) ?: 120,
                    outputTokens = usage?.optInt("completion_tokens", 180) ?: 180
                )
            }
        }.getOrNull()
    }

    private fun callAnthropicIfConfigured(
        modelId: String,
        systemPrompt: String,
        history: List<Pair<String, String>>,
        userMessage: String
    ): AiCompletionResult? {
        val apiKey = BuildConfig.ANTHROPIC_API_KEY
        if (apiKey.isBlank()) return null

        return runCatching {
            val msgs = JSONArray().apply {
                history.takeLast(6).forEach { (role, content) ->
                    put(JSONObject().put("role", role).put("content", content))
                }
                put(JSONObject().put("role", "user").put("content", userMessage))
            }
            val body = JSONObject()
                .put("model", modelId)
                .put("max_tokens", 1024)
                .put("system", systemPrompt)
                .put("messages", msgs)
                .toString()
                .toRequestBody(jsonMediaType)

            val req = Request.Builder()
                .url("https://api.anthropic.com/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .post(body)
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string().orEmpty())
                val text = json.getJSONArray("content").getJSONObject(0).getString("text")
                val usage = json.optJSONObject("usage")
                AiCompletionResult(
                    reply = text.trim(),
                    inputTokens = usage?.optInt("input_tokens", 120) ?: 120,
                    outputTokens = usage?.optInt("output_tokens", 180) ?: 180
                )
            }
        }.getOrNull()
    }

    private fun callGoogleIfConfigured(
        modelId: String,
        systemPrompt: String,
        history: List<Pair<String, String>>,
        userMessage: String
    ): AiCompletionResult? {
        val apiKey = BuildConfig.GOOGLE_AI_API_KEY
        if (apiKey.isBlank()) return null

        return runCatching {
            val contents = JSONArray().apply {
                history.takeLast(6).forEach { (role, content) ->
                    val mappedRole = if (role == "assistant") "model" else "user"
                    put(JSONObject().put("role", mappedRole).put("parts", JSONArray().put(JSONObject().put("text", content))))
                }
                put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", "$systemPrompt\n\n$userMessage"))))
            }
            val body = JSONObject().put("contents", contents).toString().toRequestBody(jsonMediaType)
            val req = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey")
                .post(body)
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string().orEmpty())
                val text = json.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                val usage = json.optJSONObject("usageMetadata")
                AiCompletionResult(
                    reply = text.trim(),
                    inputTokens = usage?.optInt("promptTokenCount", 120) ?: 120,
                    outputTokens = usage?.optInt("candidatesTokenCount", 180) ?: 180
                )
            }
        }.getOrNull()
    }

    private fun buildLocalAgencyResponse(
        userMessage: String,
        locale: AppLocale,
        modelName: String
    ): String {
        val q = userMessage.lowercase()
        val isBn = locale == AppLocale.BN || userMessage.any { it in '\u0980'..'\u09FF' }

        if (q.contains("headline:") || q.contains("ad copywriter") || q.contains("বিজ্ঞাপনের কপিরাইটার")) {
            return if (isBn) {
                "HEADLINE: আজই অর্ডার করুন — বিশেষ ছাড়!\nBODY: মানসম্মত পণ্য এখন আপনার দোরগোড়ায়। সীমিত সময়ের অফার পেতে এখনই WhatsApp-এ মেসেজ দিন।"
            } else {
                "HEADLINE: Limited Offer — Order Today!\nBODY: Trusted quality delivered fast across Bangladesh. Message us on WhatsApp now to claim your founding offer."
            }
        }

        if (q.contains("html") || q.contains("code") || q.contains("css") || q.contains("javascript")) {
            return if (isBn) {
                "আপনার পেজের জন্য আপডেটেড HTML কোড:\n```html\n<!DOCTYPE html>\n<html lang=\"bn\">\n<head>\n  <meta charset=\"UTF-8\">\n  <title>UnReal Systems Page</title>\n  <style>body{font-family:sans-serif;background:#0D0D1A;color:#fff;padding:24px} .btn{background:#7C3AED;color:#fff;padding:12px 20px;border:none;border-radius:10px;font-weight:bold}</style>\n</head>\n<body>\n  <h1>স্বাগতম!</h1>\n  <p>আপনার ব্যবসার জন্য দ্রুত ল্যান্ডিং পেজ তৈরি।</p>\n  <button class=\"btn\">এখনই শুরু করুন</button>\n</body>\n</html>\n```"
            } else {
                "Here is an updated landing snippet:\n```html\n<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n  <meta charset=\"UTF-8\">\n  <title>UnReal Systems Landing</title>\n  <style>body{font-family:sans-serif;background:#0D0D1A;color:#fff;padding:24px} .btn{background:#00C875;color:#0D0D1A;padding:12px 20px;border:none;border-radius:10px;font-weight:bold}</style>\n</head>\n<body>\n  <h1>Launch Your System</h1>\n  <p>Capture leads and follow up automatically.</p>\n  <button class=\"btn\">Get Started</button>\n</body>\n</html>\n```"
            }
        }

        return if (isBn) {
            when {
                q.contains("বিক্রয়") || q.contains("sales") ->
                    "বিক্রয় বাড়াতে এই ৩টি কাজ আজই শুরু করুন:\n1. গত ৭ দিনের ইনবক্স লিডগুলোকে WhatsApp-এ ফলো-আপ করুন।\n2. একটি স্পষ্ট অফার ও দাম সহ Facebook বিজ্ঞাপন চালান।\n3. অটোমেটিক রিপ্লাই চালু রাখুন যাতে কোনো কাস্টমার অপেক্ষা না করে।\n\n(নোট: লাইভ $modelName কলের জন্য Secrets প্যানেলে API key যোগ করুন।)"
                q.contains("স্ক্রিপ্ট") || q.contains("whatsapp") || q.contains("মেসেজ") ->
                    "WhatsApp ফলো-আপ স্ক্রিপ্ট:\n\"আসসালামু আলাইকুম [নাম], আমাদের সার্ভিসে আগ্রহ দেখানোর জন্য ধন্যবাদ! আপনার ব্যবসার জন্য কোন প্যাকেজটি সবচেয়ে ভালো হবে তা জানাতে আমি কি ২ মিনিট কথা বলতে পারি?\""
                else ->
                    "${BrandConfig.SUPPORT_AGENT_NAME} ($modelName):\nআপনার প্রশ্নটি পেয়েছি। আপনার অ্যাকাউন্টে ওয়ালেট, বিজ্ঞাপন, CRM ও সার্ভিস প্যাক সবকিছু প্রস্তুত আছে। (লাইভ ক্লাউড মডেল উত্তরের জন্য Secrets প্যানেলে প্রোভাইডার API key সেট করুন।)"
            }
        } else {
            when {
                q.contains("sales") || q.contains("increase") ->
                    "Three practical moves to lift sales this week:\n1. Follow up with every unread conversation in Inbox within 15 minutes.\n2. Launch a WhatsApp-objective Facebook Ad starting at ৳1,000 total budget.\n3. Bundle a clear starter offer with fast bKash/Nagad confirmation.\n\n(Note: Configure your provider API key in Secrets for live $modelName completions.)"
                q.contains("script") || q.contains("whatsapp") || q.contains("message") ->
                    "Ready-to-use WhatsApp opener:\n\"Hi [Name], thanks for reaching out! Tell me a bit about your business goal today so I can recommend the fastest setup option.\""
                q.contains("pricing") ->
                    "Anchor your pricing around value delivered: pair a one-time setup sprint (৳9,000–৳18,000) with a predictable monthly retainer, and keep a low-friction starter pack for first-time clients."
                else ->
                    "${BrandConfig.SUPPORT_AGENT_NAME} ($modelName):\nHere is an execution-ready next step: keep your lead response time under 15 minutes in Inbox, monitor your setup fee & spend in Wallet, and tag warm prospects in Contacts. (Add provider API keys in Secrets for live cloud model responses.)"
            }
        }
    }
}
