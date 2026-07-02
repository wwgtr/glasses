package com.example

import java.net.HttpURLConnection
import java.net.URL
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import android.util.Base64
import org.json.JSONObject
import org.json.JSONArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.io.OutputStreamWriter
import java.io.BufferedReader
import java.io.InputStreamReader
import android.util.Log

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast

object AppConfig {
    // Left as minimal placeholder
}

object AiExplainer {

    private fun getAiPreferences(context: Context): Map<String, String> {
        val prefs = context.getSharedPreferences("ai_settings_prefs", Context.MODE_PRIVATE)
        return mapOf(
            "model" to (prefs.getString("ai_model", "gemini-1.5-flash") ?: "gemini-1.5-flash"),
            "verbosity" to (prefs.getString("ai_verbosity", "medium") ?: "medium"),
            "vocab_level" to (prefs.getString("ai_vocab_level", "fluent") ?: "fluent"),
            "tone" to (prefs.getString("ai_explain_tone", "عام") ?: "عام")
        )
    }

    private suspend fun callChatGPTApi(context: Context, userPrompt: String): String = withContext(Dispatchers.IO) {
        try {
            Log.d("AiExplainer", "Initiating ChatGPT API call...")
            
            // Step 1: Prep call to get Conduit Token
            val urlPrep = URL("https://android.chat.openai.com/backend-api/f/conversation/prepare")
            val connPrep = urlPrep.openConnection() as HttpURLConnection
            connPrep.requestMethod = "POST"
            connPrep.connectTimeout = 30000
            connPrep.readTimeout = 30000
            connPrep.doOutput = true
            
            val defaultCookie = "__cflb=04dTod5Jcx9DYJeMeKbyj32ve2B3i9pLVRxJxEAaKD; _cfuvid=PXu6q36jhfgxnsdFkDmqwLzCfHOSgG588liApL0856A-1777834828.2542033-1.0.1.1-JFC10kaoqt9_IXzxrixI6zZuAm.TzRPF14QfJiD43MQ; oai-ll=; oai-sc=0gAAAAABp959mEmk6Qr5JsnqYMpWx1-15EJhCVV2EV6SQpet7Z7SjNuAT0x2cVScJu_g_TE9_NXidYfi68DtZfl4ImOQIRkr8PF-R-v9PUl7IPGtYiF1rwqdVm0NjapKV1lROdrmNGkiuNgcVMGYXMrP45hfmmQKiCQ5MBQLjfI7XI2tKSLvHT3WkjFEnmDZIRtVz85lyV9pxK181GJRARSxM53m06IfD3jEDjVbSR5QDQbL6Nxl4l7c; __cf_bm=y_lpbP3zviZYHSAd8nCLtIlm2JBCYWvEwOz8xvvwFow-1777835878.3854406-1.0.1.1-Muu0UxZKqufJhSVDELNGz2fO12Xcqc.oJ3hINoXkGIc2tGinJqVnmBTM7EAKDRfqdl1WdKtZ06fuCJ3y5DddxeMPVlBNX_r7daQReYa59qkFBwXOF3p4W3lwU.tdPN9A"
            
            val aiPrefs = context.getSharedPreferences("ai_settings_prefs", Context.MODE_PRIVATE)
            val savedCookie = aiPrefs.getString("chatgpt_cookie", defaultCookie) ?: defaultCookie
            
            val commonHeaders = mapOf(
                "User-Agent" to "ChatGPT/1.2027.000 (Android 15; RMX3834; build 2700000)",
                "Accept" to "application/json",
                "Content-Type" to "application/json",
                "oai-package-name" to "com.Modderme",
                "oai-client-type" to "android",
                "oai-device-id" to "84329164059103383964",
                "accept-language" to "en-US,en;q=0.9,ar-EG;q=0.8,ar;q=0.7",
                "x-device-tier" to "lower_mid",
                "chatgpt-account-id" to "84329164059103383964",
                "chatgpt-residency-region" to "no_constraint",
                "Cookie" to savedCookie
            )
            
            for ((key, value) in commonHeaders) {
                connPrep.setRequestProperty(key, value)
            }
            
            val payloadPrep = JSONObject().apply {
                put("action", "next")
                put("messages", JSONArray())
                put("model", "auto")
                put("history_and_training_disabled", false)
                put("fork_from_shared_post", false)
                put("enable_message_followups", false)
                put("force_use_sse", false)
                put("force_use_search", null)
                put("force_paragen", false)
                put("supports_buffering", false)
                put("timezone", "Africa/Cairo")
                put("timezone_offset_min", -180)
                put("system_hints", JSONArray())
                put("is_onboarding_conversation", false)
            }
            
            OutputStreamWriter(connPrep.outputStream, "UTF-8").use { writer ->
                writer.write(payloadPrep.toString())
            }
            
            val codePrep = connPrep.responseCode
            if (codePrep != HttpURLConnection.HTTP_OK) {
                val errText = connPrep.errorStream?.bufferedReader(Charsets.UTF_8)?.readText() ?: ""
                Log.e("AiExplainer", "ChatGPT preparation failed: status $codePrep, response: $errText")
                throw Exception("فشل جلب توكن التحقق من ChatGPT (رمز: $codePrep)")
            }
            
            val respPrepText = connPrep.inputStream.bufferedReader(Charsets.UTF_8).readText()
            val jsonPrep = JSONObject(respPrepText)
            val conduitToken = jsonPrep.optString("conduit_token", "")
            if (conduitToken.isEmpty()) {
                throw Exception("لم يتم توفير توكن conduit_token من خادم OpenAI.")
            }
            
            Log.d("AiExplainer", "Conduit token retrieved successfully.")
            
            // Step 2: Main Call with Conduit Token
            val urlMsg = URL("https://android.chat.openai.com/backend-api/f/conversation")
            val connMsg = urlMsg.openConnection() as HttpURLConnection
            connMsg.requestMethod = "POST"
            connMsg.connectTimeout = 30000
            connMsg.readTimeout = 45000
            connMsg.doOutput = true
            
            // Apply headers
            for ((key, value) in commonHeaders) {
                connMsg.setRequestProperty(key, value)
            }
            connMsg.setRequestProperty("Conduit-Token", conduitToken)
            
            val sessionId = java.util.UUID.randomUUID().toString()
            val traceId = java.util.UUID.randomUUID().toString()
            connMsg.setRequestProperty("x-oai-convo-session-id", sessionId)
            connMsg.setRequestProperty("x-oai-turn-trace-id", traceId)
            connMsg.setRequestProperty("x-openai-target-path", "/backend-api/f/conversation")
            
            val messageId = java.util.UUID.randomUUID().toString()
            val parentId = java.util.UUID.randomUUID().toString()
            
            // Construct message payload
            val payloadMsg = JSONObject().apply {
                put("action", "next")
                
                val messagesArray = JSONArray()
                val msgItem = JSONObject().apply {
                    put("id", messageId)
                    put("author", JSONObject().put("role", "user"))
                    
                    val contentObj = JSONObject().apply {
                        put("content_type", "text")
                        put("parts", JSONArray().put(userPrompt))
                    }
                    put("content", contentObj)
                    put("status", "finished_successfully")
                }
                messagesArray.put(msgItem)
                put("messages", messagesArray)
                
                put("model", "auto")
                put("parent_message_id", parentId)
                put("stream", true)
                put("timezone", "Africa/Cairo")
                put("timezone_offset_min", -180)
            }
            
            OutputStreamWriter(connMsg.outputStream, "UTF-8").use { writer ->
                writer.write(payloadMsg.toString())
            }
            
            val codeMsg = connMsg.responseCode
            if (codeMsg != HttpURLConnection.HTTP_OK) {
                val errText = connMsg.errorStream?.bufferedReader(Charsets.UTF_8)?.readText() ?: ""
                Log.e("AiExplainer", "ChatGPT conversation failed: status $codeMsg, response: $errText")
                throw Exception("فشل الاتصال بمحادثة ChatGPT (رمز: $codeMsg). قد يكون الكوكي المعين قد انتهى.")
            }
            
            // Read SSE stream
            val reader = BufferedReader(InputStreamReader(connMsg.inputStream, "UTF-8"))
            var line: String?
            var fullResponse = ""
            
            while (reader.readLine().also { line = it } != null) {
                val trimmed = line?.trim() ?: continue
                if (trimmed.startsWith("data: ")) {
                    val data = trimmed.substring(6)
                    if (data == "[DONE]") {
                        break
                    }
                    try {
                        val event = JSONObject(data)
                        val message = event.optJSONObject("message")
                        if (message != null) {
                            val content = message.optJSONObject("content")
                            if (content != null) {
                                val parts = content.optJSONArray("parts")
                                if (parts != null && parts.length() > 0) {
                                    val textPart = parts.optString(0, "")
                                    if (textPart.isNotEmpty()) {
                                        fullResponse = textPart
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        // Ignore malformed json stream items
                    }
                }
            }
            reader.close()
            
            if (fullResponse.isEmpty()) {
                throw Exception("وردت استجابة فارغة من ChatGPT.")
            }
            
            return@withContext fullResponse.trim()
        } catch (e: Exception) {
            Log.e("AiExplainer", "Error in callChatGPTApi: ${e.message}", e)
            throw e
        }
    }

    private suspend fun callOriginalGeminiApi(context: Context, userPrompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "عذراً، لم يتم ضبط مفتاح Gemini API Key في لوحة التحكم (Secrets panel). الرجاء إضافته لتفعيل كافة ميزات الذكاء الاصطناعي بنجاح."
        }

        val prefs = getAiPreferences(context)
        val selectedModel = prefs["model"] ?: "gemini-1.5-flash"
        
        val urlString = "https://generativelanguage.googleapis.com/v1beta/models/$selectedModel:generateContent?key=$apiKey"
        Log.d("AiExplainer", "Calling model: $selectedModel")

        try {
            val url = URL(urlString)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            conn.connectTimeout = 30000
            conn.readTimeout = 30000
            conn.doOutput = true

            // Build request json payload safely with JSONObject
            val requestJson = JSONObject()
            
            // Contents array
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", userPrompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            requestJson.put("contents", contentsArray)

            // Optional system instruction
            if (!systemInstruction.isNullOrEmpty()) {
                val sysInstrObj = JSONObject()
                val sysPartsArray = JSONArray()
                val sysPartObj = JSONObject()
                sysPartObj.put("text", systemInstruction)
                sysPartsArray.put(sysPartObj)
                sysInstrObj.put("parts", sysPartsArray)
                requestJson.put("systemInstruction", sysInstrObj)
            }

            // Write output stream
            OutputStreamWriter(conn.outputStream, "UTF-8").use { writer ->
                writer.write(requestJson.toString())
            }

            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_OK) {
                val stream = conn.inputStream
                val responseText = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                
                val responseJson = JSONObject(responseText)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val textResult = parts.getJSONObject(0).optString("text", "")
                            if (textResult.isNotEmpty()) {
                                var cleaned = textResult.trim()
                                // Clean up any markdown think tags if reasoning model is used
                                if (cleaned.contains("</think>")) {
                                    cleaned = cleaned.substringAfter("</think>").trim()
                                }
                                if (cleaned.startsWith("\"") && cleaned.endsWith("\"") && cleaned.length > 2) {
                                    cleaned = cleaned.substring(1, cleaned.length - 1).trim()
                                }
                                return@withContext cleaned
                            }
                        }
                    }
                }
                return@withContext "عذراً، لم نتمكن من الحصول على استجابة مفيدة من الذكاء الاصطناعي."
            } else {
                val errStream = conn.errorStream
                val errText = if (errStream != null) {
                    errStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } else ""
                Log.e("AiExplainer", "Error code $code: $errText")
                ErrorLogger.logError(context, "AI_EXPLAINER_HTTP_ERROR", "Response code: $code, message: $errText")
                return@withContext "فشل استدعاء الذكاء الاصطناعي (رمز الخطأ: $code). يرجى التأكد من صلاحية ومطابقة رمز API Key."
            }
        } catch (e: Exception) {
            Log.e("AiExplainer", "Connection error: ${e.message}", e)
            ErrorLogger.logError(context, "AI_EXPLAINER_CONNECTION_ERROR", e.message ?: "")
            return@withContext "حدث خطأ أثناء الاتصال بالخادم: ${e.localizedMessage}"
        }
    }

    private suspend fun callGeminiApi(context: Context, userPrompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val aiPrefs = context.getSharedPreferences("ai_settings_prefs", Context.MODE_PRIVATE)
        val aiEngine = aiPrefs.getString("ai_engine", "gpt") ?: "gpt"
        
        if (aiEngine == "gpt") {
            try {
                return@withContext callChatGPTApi(context, userPrompt)
            } catch (e: Exception) {
                Log.e("AiExplainer", "ChatGPT API failed, falling back to original Gemini API. Error: ${e.message}")
            }
        }
        
        return@withContext callOriginalGeminiApi(context, userPrompt, systemInstruction)
    }

    suspend fun explainItem(context: Context, type: String, textToExplain: String, tone: String = "عام"): String = withContext(Dispatchers.IO) {
        try {
            val prefs = getAiPreferences(context)
            val verbosity = prefs["verbosity"] ?: "medium"
            val vocab = prefs["vocab_level"] ?: "fluent"

            val lengthRule = when(verbosity) {
                "short" -> "اجعل الشرح والبيان شديد الإيجاز والاختصار في بضع أسطر قليلة ومركزة ومباشرة."
                "long" -> "قدم شرحاً مستفيضاً ومفصلاً ومسهباً يتعمق في المعاني اللغوية والبلاغية والدروس التربوية بوضوح تام وتعمق فكري رفيع."
                else -> "قدم شرحاً متزناً متوسط الطول يغطي المعاني والعبر والدروس الشريفة بوضوح."
            }

            val vocabRule = when(vocab) {
                "simple" -> "صغ الشرح بلسان عربي مبسط، واضح، ميسر وسهل العبارة يناسب كافة الشريحة العامة والمبتدئين."
                "heritage" -> "استخدم أسلوباً تراثياً لغوياً رصيناً وبليغاً جداً يستعين بالبيان والألفاظ العربية القديمة البارعة ليناسب المتخصصين والباحثين في بلاغة ونهج البلاغة."
                else -> "صغ الشرح بأسلوب لغوي فصيح، بليغ، وراقٍ يستشعر جماليات البيان العربي الكلاسيكي."
            }

            // Tone description mapped dynamically
            val toneDescription = when (tone) {
                "حزين" -> "بأسلوب وجداني حزين ومؤثر، يستشعر العبرة والشجن والمظلومية مستوحىً من تضحيات أئمة أهل البيت ع."
                "كآبة" -> "بأسلوب رثائي حزين، يتأمل مأساة ومظلومية أهل البيت عليهم السلام والدمعة الحرّى."
                "فرح" -> "بأسلوب مبهج ومستبشر يبعث على التفاؤل والسرور وعظمة الولاية ونور الهداية لدى آل البيت ع."
                "حياة" -> "بأسلوب واقعي يمس قضايا الحياة اليومية والسلوك والتعامل مع الآخرين والعيش المشترك بسلام ونزاهة."
                "درس" -> "بأسلوب وعظي بليغ يستنبط الدروس البالغة، العظات، والوصايا الثمينة للعمل بها."
                "ثقافة" -> "بأسلوب ثقافي أدبي وبلاغي رصين، يوضح جماليات الفصاحة والبيان وفنون البلاغة العلوية."
                "حب" -> "بأسلوب يفيض بالمحبة والمودة والولاء والوفاق الإيماني الصادق لآل البيت ع وشيعتهم ومحبيهم."
                "تعلم" -> "بأسلوب تعليمي تربوي منهجي يسهل الفهم والتفكر واستخلاص المعارف والعلوم الدينية والعقلية."
                "تحفيز" -> "بأسلوب حماسي يشحذ الهمم ويرغّب في معالي الأمور والفضائل والسير على خطى أمير المؤمنين ع."
                "ديني" -> "بأسلوب عقدي وإيماني يعزز التربية الإسلامية السليمة بنور أهل البيت عليهم السلام."
                "فقهي" -> "بأسلوب علمي فقهي دقيق يبيّن العبر ومستلزمات التقوى والسلوك الشرعي المتزن."
                "اكاديمي" -> "بأسلوب أكاديمي تحليلي وموضوعي رصين يتناول الأبعاد التاريخية واللغوية والاجتماعية بحصافة دقيقة."
                else -> "بأسلوب لغوي رصين وبليغ وراقٍ يعمق الارتباط الروحي بأمير المؤمنين ع وأهل البيت ع."
            }

            val userPromptPrefix = when (type) {
                "poem" -> "أنت ناقد أدبي وشاعر بليغ، تبيّن وتحلّل الأبيات الشعرية التالية $toneDescription."
                "bio" -> "أنت مؤرخ ديني وخبير بسير أهل البيت عليهم السلام، تشرح وتبسط لمحة السيرة التالية $toneDescription."
                "sanctuary_event" -> "أنت مرشد ولائي وثقافي، تشرح وتبيّن مغزى وأهمية الحدث التاريخي/الديني التالي في تراث العترة الطاهرة $toneDescription."
                else -> "أنت مفسر بليغ ومفكر إسلامي متزن، تشرح الحكمة والقول المأثور التالي $toneDescription."
            }

            val systemConstraint = "\nقواعد هامة وحاسمة لا تنازل عنها:\n" +
                    "1. اكتب التفسير والبيان والشرح فقط ككتلة نصية ميسرة وجميلة، مفسرة للمضمون والكلمات الصعبة بسلاسة تامة، وبطابع شيعي معتدل وأصيل ومحبب ومناسب لكل العقول ومفهوم لكل الأعمار دون أي مبالغة أو غلو.\n" +
                    "2. $lengthRule\n" +
                    "3. $vocabRule\n" +
                    "4. يجب أن يكون التفسير والبيان خالياً تماماً وبصورة قطعية من أي مصطلحات باللغة الإنجليزية أو الأجنبية، ولا تذكر أي كلمات أو تعابير لاتينية على الإطلاق.\n" +
                    "5. يجب صياغة التفسير بطريقة سهلة مبسطة ومناسبة لجميع العقول والأعمار لشرح المعاني النبيلة لأهل البيت عليهم السلام بطريقة رصينة ومفهومة.\n" +
                    "6. لا تكتب أي نصوص جانبية أو هوامش أو نصائح الذكاء الاصطناعي على الإطلاق، ابدأ بالتفسير والشرح جلياً مباشرة."

            val userPrompt = "$userPromptPrefix\nالمضمون:\n\"$textToExplain\"\n$systemConstraint"
            return@withContext callGeminiApi(context, userPrompt)
        } catch (e: Exception) {
            Log.e("AiExplainer", "Error in explainItem: ${e.message}", e)
            return@withContext "تعذر الحصول على الشرح بسبب خطأ غير متوقع: ${e.localizedMessage}"
        }
    }

    suspend fun generateAiPoem(context: Context, title: String, category: String): String = withContext(Dispatchers.IO) {
        try {
            val toneLabel = when (category) {
                "حزن" -> "الحزن والشجن والمظلومية ومآسي آل البيت والدمعة الوجدانية الحارقة"
                "فرح" -> "الفرح والسرور والأمل وأعياد ومسرات شيعة أهل البيت"
                "مولد" -> "المولد والولادة الطاهرة والتبشير بنور الإمامة المباركة والشموع الكربلائية والولائية"
                "رثاء" -> "الرثاء الشجي والأبين، والمديح، وتأبين شهادة ووقفات أئمة أهل البيت ع والمودة الصادقة"
                else -> "الولاية الإيمانية والتقى"
            }
            
            val userPrompt = "أنت شاعر شيعي بليغ مجيد، مستلهم من ديوان أمير المؤمنين عليه السلام وعيون الشعر الولائي الحسيني والشعائر الطاهرة. " +
                    "المطلوب منك تأليف أبيات وقصيدة شيعية بليغة وجديدة تحت عنوان: \"$title\".\n" +
                    "القسم والنوع الشعري المطلوب هو: \"$category\" (والذي يتميز بـ: $toneLabel).\n" +
                    "توجيهات فنية بليغة وصارمة:\n" +
                    "1. صغ القصيدة بنظام الصدر والعجز (أو نظام الأبيات الزوجية المتدافعة البليغة المنسابة) بحيث تتكون القصيدة من 6 إلى 8 أبيات بليغة متقنة القافية والوزن.\n" +
                    "2. يجب أن تذكر الأبيات معاني الولاء العقدي لآل البيت عليهم السلام، ومحبة أمير المؤمنين ع، وترسخ العقيدة الشيعية الطاهرة الرفيعة.\n" +
                    "3. اضبط الكلمات بالحركات والتشكيل.\n" +
                    "4. اكتب فقط أبيات القصيدة مباشرة، لا تكتب مقدمة ولا خاتمة ولا تعليقات جانبية ولا 'أتمنى أن تعجبكم' ولا تهنئات، ابدأ القصيدة بعنوانها ثم الأبيات مباشرة بأسلوب رصين.\n" +
                    "5. ضع سطراً أو فاصلاً رمزياً واضحاً بين عجز وصدر كل بيت (مثلاً باستخدام رمز '❊' أو مسافات واضحة) لتسهيل تقسيم الأسطر بصدر وعجز.\n" +
                    "اكتب القصيدة المباركة مباشرة الحين:"
            
            return@withContext callGeminiApi(context, userPrompt)
        } catch (e: Exception) {
            Log.e("AiExplainer", "Error in generateAiPoem: ${e.message}", e)
            return@withContext "تعذر توليد القصيدة بسبب خطأ غير متوقع: ${e.localizedMessage}"
        }
    }

    suspend fun classifyAndAnalyzeQuote(context: Context, textToClassify: String): String = withContext(Dispatchers.IO) {
        try {
            val userPrompt = "أنت ناقد أدبي وخبير رائد في بلاغة أهل البيت عليهم السلام وديوان أمير المؤمنين علي بن أبي طالب (؏). " +
                    "المطلوب منك هو تصنيف وتحليل النص التالي بعناية فائقة وبلاغة لغوية مميزة:\n" +
                    " النص المطلوب تحليله: \"$textToClassify\"\n\n" +
                    "توجيهات هامة وصارمة:\n" +
                    "1. قم بتصنيف النص إلى موضوع ملائم (مثال: الشجاعة، الزهد، الصبر، العدالة، الحكمة الوعظية، التوحيد، إلخ).\n" +
                    "2. حدد نوع النص الأدبي ومطابقته (مثال: أبيات شعرية، حكمة بليغة، وصية أخلاقية، قول مأثور، كلام في التربية والسياسة، إلخ).\n" +
                    "3. اكتب تحليلاً أدبياً وبلاغياً وافياً ونقداً بليغاً للنص يشرح جمالياته، وتدبُّراً يحث القارئ على العمل بمضمونه وربطه بمكارم علم أمير المؤمنين (؏).\n" +
                    "4. صغ النتيجة وبثها بلغة عربية فصيحة، رصينة، مشرقة وراقية جداً.\n" +
                    "5. التزم بالتنسيق التالي بدقة شديدة بالسطور الأولى:\n" +
                    "التصنيف: [اسم الموضوع هنا في كلمة أو كلمتين]\n" +
                    "النوع: [النوع الأدبي هنا]\n" +
                    "التحليل والتدبر:\n" +
                    "[اكتب هنا التحليل الأدبي والبلاغي المفصل في فقرة أو فقرتين بليغتين جداً مع التشكيل لبعض الكلمات الهامة]\n" +
                    "ابدأ التحليل والبث مباشرة:"
            
            return@withContext callGeminiApi(context, userPrompt)
        } catch (e: Exception) {
            Log.e("AiExplainer", "Error in classifyAndAnalyzeQuote: ${e.message}", e)
            return@withContext "التصنيف: غير محدد\nالنوع: غير محدد\nالتحليل والتدبر:\nحدث خطأ أثناء التحليل: ${e.localizedMessage}"
        }
    }

    suspend fun generateAiQuote(context: Context, theme: String): String = withContext(Dispatchers.IO) {
        try {
            val userPrompt = "أنت بليغ ومفكر إسلامي متأثر ومستلهم تماماً بنور وبلاغة الإمام علي بن أبي طالب عليه السلام وحكم نهج البلاغة وعيون أخلاقيات أهل البيت عليهم السلام.\n" +
                    "المطلوب: صغ وألّف حكمة جديدة مباركة ورصينة بليغة على غرار كلمات وبلاغة أمير المؤمنين ع، تدور حول موضوع وعنوان: \"$theme\".\n" +
                    "شروط وقواعد صارمة للبيان:\n" +
                    "1. اكتب الحكمة مباشرة، بليغة مكثفة الألفاظ، قوية المبنى وعميقة الدلالة والمعنى.\n" +
                    "2. اضبط الحكمة بالتشكيل والحركات.\n" +
                    "3. لا تذكر أي هوامش، ولا مقدمات ولا اعتذاريات، لا تكتب 'تفضل هذه حكمة'، ولا تعليقات أجنبية إطلاقاً.\n" +
                    "الحكمة المباركة البليغة:"
            
            return@withContext callGeminiApi(context, userPrompt)
        } catch (e: Exception) {
            Log.e("AiExplainer", "Error in generateAiQuote: ${e.message}", e)
            return@withContext "تعذر توليد الحكمة المباركة بسبب خطأ غير متوقع: ${e.localizedMessage}"
        }
    }

    suspend fun generateAiQuoteFromBio(context: Context, bioText: String): String = withContext(Dispatchers.IO) {
        try {
            val userPrompt = "أنت عالم ومقتبس بليغ جداً ومدرك تماماً لسيرة وحياة وحكم وتراث أمير المؤمنين الإمام علي بن أبي طالب (عليه السلام).\n" +
                    "بناءً على تفاصيل السيرة وحياته المباركة التالية:\n$bioText\n" +
                    "قم بقراءة هذه الأحداث واستلهام وتوليد قول أو حكمة بليغة فصيحة جداً من كلام الإمام علي (عليه السلام) يصف فيها عمق الحياة، الصبر في الشدائد، أو التضحية والعدالة، أو نصرة الحق، بأسلوبه البليغ الرصين المسجوع المشهور.\n\n" +
                    "شروط صارمة جداً:\n" +
                    "1. يمنع منعاً باتاً كتابة أي كلام جانبي، أو مقدمات (مثل: تفضل، إليك، إلخ)، أو تفسيرات، أو جمل تحذيرية، أو نصائح الذكاء الاصطناعي على الإطلاق!\n" +
                    "2. أخرج القول المبارك أو الحكمة مباشرة ومشكولة تماماً بالحركات.\n" +
                    "3. تأكد أن النص لا يزيد عن جملتين بليغتين وتكتبه فخماً كصياغة أمير المؤمنين (؏).\n\n" +
                    "القول أو الاقتباس المباشر:"
            
            return@withContext callGeminiApi(context, userPrompt)
        } catch (e: Exception) {
            Log.e("AiExplainer", "Error in generateAiQuoteFromBio: ${e.message}", e)
            return@withContext "التَّقْوَى عِصْمَةٌ لَكَ فِي حَيَاتِكَ، وَزَادٌ يُبَلِّغُكَ رِضْوَانَ رَبِّكَ."
        }
    }
}

@Composable
fun AiBioQuoteDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    bioEventsText: String,
    goldColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    cardColor: Color,
    selectedFontFamily: FontFamily
) {
    if (!isOpen) return
    var generatedQuote by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(isOpen) {
        if (isOpen) {
            isLoading = true
            generatedQuote = AiExplainer.generateAiQuoteFromBio(context, bioEventsText)
            isLoading = false
        }
    }

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
                .border(2.dp, goldColor.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "اقتباس ولائي ❖",
                            fontFamily = selectedFontFamily,
                            color = goldColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "من حياة أمير المؤمنين (؏)",
                        fontFamily = selectedFontFamily,
                        color = goldColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                HorizontalDivider(color = goldColor.copy(alpha = 0.15f))

                if (isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(36.dp),
                            color = goldColor,
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = "جاري استقراء أحداث السيرة وتوليد قول بليغ...",
                            fontFamily = selectedFontFamily,
                            fontSize = 12.sp,
                            color = secondaryTextColor,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Spiritual frame for the generated quote
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(goldColor.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                                .border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = generatedQuote,
                                fontFamily = selectedFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor,
                                lineHeight = 26.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    val clip = android.content.ClipData.newPlainText("imam_ali_biography_quote", generatedQuote)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "تم نسخ الاقتباس المبارك!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = goldColor, contentColor = Color.Black),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("نسخ الاقتباس", fontFamily = selectedFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    val sendIntent: Intent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, generatedQuote)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, null)
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier.weight(1f),
                                border = BorderStroke(1.dp, goldColor),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = goldColor),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("مشاركة", fontFamily = selectedFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = goldColor.copy(alpha = 0.12f), contentColor = goldColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("إغلاق", fontFamily = selectedFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiExplanationDialog(
    isOpen: Boolean,
    textToExplain: String,
    explanationType: String,
    goldColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    cardColor: Color,
    backgroundColor: Color,
    selectedFontFamily: FontFamily,
    onDismiss: () -> Unit
) {
    if (!isOpen || textToExplain.isEmpty()) return

    val context = LocalContext.current
    var explanationResult by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var selectedTone by remember { mutableStateOf("عام") }

    val tonesList = remember {
        listOf(
            "عام" to "عام ",
            "ديني" to "ديني ",
            "فقهي" to "فقهي ",
            "درس" to "درس ",
            "حياة" to "حياة ",
            "تعلم" to "تعلم ",
            "حب" to "حب ",
            "تحفيز" to "تحفيز ",
            "ثقافة" to "ثقافة ",
            "اكاديمي" to "أكاديمي ",
            "حزين" to "حزين ",
            "كآبة" to "كآبة ",
            "فرح" to "فرح "
        )
    }

    LaunchedEffect(textToExplain, selectedTone) {
        isLoading = true
        val prefix = when(explanationType) {
            "quote" -> "quote"
            "poem" -> "poem"
            "bio" -> "bio"
            "sanctuary_event" -> "sanctuary_event"
            else -> "quote"
        }
        val result = AiExplainer.explainItem(context, prefix, textToExplain, selectedTone)
        explanationResult = result
        isLoading = false
    }

    val typeLabel = when (explanationType) {
        "quote" -> "تفسير الحكمة الشريفة"
        "poem" -> "بلاغة وتفسير الأبيات"
        "bio" -> "تدارس السيرة العطرة"
        "sanctuary_event" -> "تبيان معالم الحدث اليومي"
        else -> "البيان والتفصيل بالذكاء الاصطناعي"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .padding(vertical = 24.dp)
                .border(1.dp, goldColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Crest / Title row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "الذكاء الاصطناعي ❖",
                            fontFamily = selectedFontFamily,
                            color = goldColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = typeLabel,
                        fontFamily = selectedFontFamily,
                        color = goldColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                HorizontalDivider(color = goldColor.copy(alpha = 0.15f))

                // Column for Shia Tone Selection Chips
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "اختر طابع وبيان التفسير العلوي الشريف:",
                        fontFamily = selectedFontFamily,
                        color = goldColor.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        textAlign = TextAlign.Right
                    )
                    
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(tonesList) { (toneId, toneLabel) ->
                            val isSelected = selectedTone == toneId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) goldColor else goldColor.copy(alpha = 0.08f))
                                    .border(
                                        1.dp,
                                        if (isSelected) goldColor else goldColor.copy(alpha = 0.15f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (!isLoading && selectedTone != toneId) {
                                            selectedTone = toneId
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = toneLabel,
                                    fontFamily = selectedFontFamily,
                                    color = if (isSelected) Color.Black else textColor.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = goldColor.copy(alpha = 0.1f))

                // Scrollable content area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Original Text in quotes
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(textColor.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
                            .border(1.dp, textColor.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "المتن:\n$textToExplain",
                            fontFamily = selectedFontFamily,
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (isLoading) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = goldColor,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "يجري التدبر وتبيان المعاني العميقة من الأثر الشريف...",
                                fontFamily = selectedFontFamily,
                                color = secondaryTextColor,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        // Explanation body
                        Text(
                            text = explanationResult,
                            fontFamily = selectedFontFamily,
                            color = textColor,
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        )
                    }
                }

                HorizontalDivider(color = goldColor.copy(alpha = 0.1f))

                // Bottom actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Close button
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = goldColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "تم وفهمت",
                            fontFamily = selectedFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontSize = 13.sp
                        )
                    }

                    if (!isLoading) {
                        // Copy button
                        IconButton(
                            onClick = {
                                try {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    val clip = android.content.ClipData.newPlainText(
                                        "explanation",
                                        "شرح وتفسير:\n$textToExplain\n\nالتفسير والبيان:\n$explanationResult"
                                    )
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "تم نسخ التفسير والبيان بنجاح!", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "فشل النسخ", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                .size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Copy result",
                                tint = goldColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiQuoteGenDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onSuccess: (String) -> Unit,
    goldColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    cardColor: Color,
    selectedFontFamily: FontFamily
) {
    if (!isOpen) return
    var quoteTitle by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
                .border(1.dp, goldColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "توليد ولائي ❖",
                            fontFamily = selectedFontFamily,
                            color = goldColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "إنشاء حكمة بالذكاء الاصطناعي",
                        fontFamily = selectedFontFamily,
                        color = goldColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                HorizontalDivider(color = goldColor.copy(alpha = 0.15f))

                if (isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = goldColor, modifier = Modifier.size(36.dp))
                        Text(
                            text = "يجري الآن استخلاص حكم وأقوال الولاية العلوية وتأليف حكمة مخصصة تحت عنوانك...",
                            fontFamily = selectedFontFamily,
                            color = secondaryTextColor,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "أدخل عنوان أو موضوع الحكمة والموعظة المطلوبة:",
                            fontFamily = selectedFontFamily,
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )

                        TextField(
                            value = quoteTitle,
                            onValueChange = { quoteTitle = it },
                            placeholder = {
                                Text(
                                    "مثال: شجاعة المؤمن، الصبر عند البلاء، بر الوالدين...",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 11.sp,
                                    color = secondaryTextColor.copy(alpha = 0.6f)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = textColor.copy(alpha = 0.05f),
                                unfocusedContainerColor = textColor.copy(alpha = 0.05f),
                                focusedIndicatorColor = goldColor,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, goldColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                            singleLine = true
                        )

                        if (errorMessage.isNotEmpty()) {
                            Text(
                                text = errorMessage,
                                fontFamily = selectedFontFamily,
                                color = Color(0xFFEA4335),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = textColor.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "إلغاء",
                                fontFamily = selectedFontFamily,
                                color = textColor,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                if (quoteTitle.isBlank()) {
                                    errorMessage = "يرجى كتابة عنوان أو موضوع للحكمة أولاً."
                                    return@Button
                                }
                                val badWords = listOf(
                                    "كس", "كسك", "كسمك", "كسي", "كسها", "كوس", "كوسي", 
                                    "عير", "عيره", "عيرة", "زب", "زبة", "زبه", "زبي", 
                                    "شرموط", "شرموطة", "شراميط", "منيوج", "منيوك", "منيوكه", 
                                    "منيوكة", "منيك", "زبوبه", "زبر", "طيز", "اطياز", "طيزي", 
                                    "طيزك", "طيزهم", "طيازتهم"
                                )
                                val inputNormalized = quoteTitle.trim().lowercase()
                                val hasForbidden = badWords.any { badWord ->
                                    inputNormalized.contains(badWord) || 
                                    inputNormalized.split(Regex("\\s+")).any { word -> word == badWord }
                                }
                                if (hasForbidden) {
                                    errorMessage = "يرجى استخدام عبارات ملائمة ومحترمة تليق بمقام درر وحكم أمير المؤمنين (؏)."
                                    return@Button
                                }
                                errorMessage = ""
                                isLoading = true
                                coroutineScope.launch {
                                    val result = AiExplainer.generateAiQuote(context, quoteTitle)
                                    isLoading = false
                                    if (result.contains("عذراً") || result.contains("حدث خطأ")) {
                                        errorMessage = result
                                    } else {
                                        onSuccess(result)
                                        Toast.makeText(context, "تم توليد الحكمة وحفظها بنجاح!", Toast.LENGTH_LONG).show()
                                        onDismiss()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = goldColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "توليد الحكمة",
                                fontFamily = selectedFontFamily,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiPoemGenDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onSuccess: (Poem) -> Unit,
    goldColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    cardColor: Color,
    selectedFontFamily: FontFamily
) {
    if (!isOpen) return
    var poemTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("حزن") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val categories = remember {
        listOf(
            "حزن" to "حزن ",
            "فرح" to "فرح ",
            "مولد" to "مولد ",
            "رثاء" to "رثاء "
        )
    }

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
                .border(1.dp, goldColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "توليد ولائي ❖",
                            fontFamily = selectedFontFamily,
                            color = goldColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "إنشاء قصيدة بالذكاء الاصطناعي",
                        fontFamily = selectedFontFamily,
                        color = goldColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                HorizontalDivider(color = goldColor.copy(alpha = 0.15f))

                if (isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = goldColor, modifier = Modifier.size(36.dp))
                        Text(
                            text = "يجري الآن تواصل مع الإلهام الشعري الشيعي البليغ وصياغة قصيدة ديوانية بديعة...",
                            fontFamily = selectedFontFamily,
                            color = secondaryTextColor,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "عنوان أو موضوع القصيدة المطلوبة:",
                            fontFamily = selectedFontFamily,
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )

                        TextField(
                            value = poemTitle,
                            onValueChange = { poemTitle = it },
                            placeholder = {
                                Text(
                                    "مثال: في رثاء كربلاء، محبة علي، مدح الولاية...",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 11.sp,
                                    color = secondaryTextColor.copy(alpha = 0.6f)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = textColor.copy(alpha = 0.05f),
                                unfocusedContainerColor = textColor.copy(alpha = 0.05f),
                                focusedIndicatorColor = goldColor,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, goldColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
                            singleLine = true
                        )

                        Text(
                            text = "اختر القسم والمناسبة الولائية للشعر:",
                            fontFamily = selectedFontFamily,
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { (catId, catLabel) ->
                                val isChosen = selectedCategory == catId
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isChosen) goldColor else goldColor.copy(alpha = 0.08f))
                                        .border(
                                            1.dp,
                                            if (isChosen) goldColor else goldColor.copy(alpha = 0.15f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { selectedCategory = catId }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = catLabel,
                                        fontFamily = selectedFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isChosen) Color.Black else textColor
                                    )
                                }
                            }
                        }

                        if (errorMessage.isNotEmpty()) {
                            Text(
                                text = errorMessage,
                                fontFamily = selectedFontFamily,
                                color = Color(0xFFEA4335),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = textColor.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "إلغاء",
                                fontFamily = selectedFontFamily,
                                color = textColor,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                if (poemTitle.isBlank()) {
                                    errorMessage = "يرجى كتابة عنوان أو موضوع للقصيدة أولاً."
                                    return@Button
                                }
                                errorMessage = ""
                                isLoading = true
                                coroutineScope.launch {
                                    val result = AiExplainer.generateAiPoem(context, poemTitle, selectedCategory)
                                    isLoading = false
                                    if (result.contains("عذراً") || result.contains("حدث خطأ")) {
                                        errorMessage = result
                                    } else {
                                        val lines = result.split("\n")
                                            .map { it.trim() }
                                            .filter { it.isNotBlank() }
                                            .filter { !it.contains("قصيدة") && !it.contains(poemTitle) }
                                            
                                        if (lines.isEmpty()) {
                                            errorMessage = "فشل تنسيق الأبيات، يرجى إعادة المحاولة."
                                        } else {
                                            val createdPoem = Poem(poemTitle, lines)
                                            onSuccess(createdPoem)
                                            Toast.makeText(context, "تم توليد القصيدة وحفظها بنجاح!", Toast.LENGTH_LONG).show()
                                            onDismiss()
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = goldColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "توليد القصيدة",
                                fontFamily = selectedFontFamily,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiClassificationDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onAddQuote: (String) -> Unit,
    onAddPoem: (Poem) -> Unit,
    goldColor: Color,
    textColor: Color,
    secondaryTextColor: Color,
    cardColor: Color,
    selectedFontFamily: FontFamily
) {
    if (!isOpen) return
    var rawText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var classificationResult by remember { mutableStateOf<String?>(null) }
    
    // Extracted clean variables from result
    var categoryLabel by remember { mutableStateOf("") }
    var typeLabel by remember { mutableStateOf("") }
    var analysisText by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .border(1.dp, goldColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = cardColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "تصنيف وتحليل ❖",
                            fontFamily = selectedFontFamily,
                            color = goldColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "تصنيف النصوص بالذكاء الاصطناعي",
                        fontFamily = selectedFontFamily,
                        color = goldColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                HorizontalDivider(color = goldColor.copy(alpha = 0.15f))

                if (isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = goldColor, modifier = Modifier.size(36.dp))
                        Text(
                            text = "يجري الآن الفحص البلاغي والتحليل الأدبي للنص ومطابقته بالمخطوطات والمأثورات المباركة...",
                            fontFamily = selectedFontFamily,
                            color = secondaryTextColor,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "أدخل النص المراد تصنيفه وبلاغته (حكمة، قول، أو شعر):",
                            fontFamily = selectedFontFamily,
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )

                        TextField(
                            value = rawText,
                            onValueChange = { rawText = it },
                            placeholder = {
                                Text(
                                    "اكتب أو الصق النص هنا ليقوم الذكاء الاصطناعي بتحليله وتصنيفه...",
                                    fontFamily = selectedFontFamily,
                                    fontSize = 11.sp,
                                    color = secondaryTextColor.copy(alpha = 0.6f)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = textColor.copy(alpha = 0.05f),
                                unfocusedContainerColor = textColor.copy(alpha = 0.05f),
                                focusedIndicatorColor = goldColor,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = textColor,
                                unfocusedTextColor = textColor
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(115.dp)
                                .border(1.dp, goldColor.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        )

                        if (errorMessage.isNotEmpty()) {
                            Text(
                                text = errorMessage,
                                fontFamily = selectedFontFamily,
                                color = Color(0xFFEA4335),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onDismiss() },
                            colors = ButtonDefaults.buttonColors(containerColor = textColor.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "إغلاق",
                                fontFamily = selectedFontFamily,
                                color = textColor,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = {
                                val trimmed = rawText.trim()
                                if (trimmed.isEmpty()) {
                                    errorMessage = "يرجى كتابة أو لصق النص المراد تصنيفه أولاً."
                                    return@Button
                                }
                                val badWords = listOf(
                                    "كس", "كسك", "كسمك", "كسي", "كسها", "كوس", "كوسي", 
                                    "عير", "عيره", "عيرة", "زب", "زبة", "زبه", "زبي", 
                                    "شرموط", "شرموطة", "شراميط", "منيوج", "منيوك", "منيوكه", 
                                    "منيوكة", "منيك", "زبوبه", "زبر", "طيز", "اطياز", "طيزي", 
                                    "طيزك", "طيزهم", "طيازتهم"
                                )
                                val inputNormalized = trimmed.lowercase()
                                val hasForbidden = badWords.any { badWord ->
                                    inputNormalized.contains(badWord) || 
                                    inputNormalized.split(Regex("\\s+")).any { word -> word == badWord }
                                }
                                if (hasForbidden) {
                                    errorMessage = "يرجى استخدام عبارات ملائمة ومحترمة تليق بحضرة أمير المؤمنين (؏)."
                                    return@Button
                                }
                                errorMessage = ""
                                isLoading = true
                                coroutineScope.launch {
                                    val result = AiExplainer.classifyAndAnalyzeQuote(context, trimmed)
                                    isLoading = false
                                    if (result.contains("عذراً") || result.contains("حدث خطأ")) {
                                        errorMessage = result
                                    } else {
                                        classificationResult = result
                                        
                                        // Simple and elegant parser for structural key values:
                                        var parsedCategory = "عام"
                                        var parsedType = "قول بليغ"
                                        var parsedAnalysis = result
                                        
                                        val lines = result.split("\n")
                                        for (line in lines) {
                                            if (line.startsWith("التصنيف:") || line.startsWith("تصنيف:")) {
                                                parsedCategory = line.substringAfter(":").trim()
                                            } else if (line.startsWith("النوع:") || line.startsWith("نوع النص:")) {
                                                parsedType = line.substringAfter(":").trim()
                                            } else if (line.startsWith("التحليل والتدبر:") || line.startsWith("التحليل:")) {
                                                // Take all lines below this as the analysis
                                                val index = lines.indexOf(line)
                                                if (index != -1 && index + 1 < lines.size) {
                                                    parsedAnalysis = lines.subList(index + 1, lines.size).joinToString("\n").trim()
                                                }
                                            }
                                        }
                                        
                                        categoryLabel = parsedCategory
                                        typeLabel = parsedType
                                        analysisText = parsedAnalysis
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = goldColor),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "حلل وصنّف",
                                fontFamily = selectedFontFamily,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // AI Results Display Panel (Beautiful styled card)
                if (classificationResult != null && !isLoading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(goldColor.copy(alpha = 0.05f))
                            .border(1.dp, goldColor.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "❖ نتيجة الفحص والتصنيف الذكي ❖",
                            fontFamily = selectedFontFamily,
                            color = goldColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Category Tag
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("التصنيف المقترح", fontFamily = selectedFontFamily, color = secondaryTextColor, fontSize = 9.sp)
                                    Text(categoryLabel, fontFamily = selectedFontFamily, color = goldColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Type Tag
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(goldColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("النوع الأدبي", fontFamily = selectedFontFamily, color = secondaryTextColor, fontSize = 9.sp)
                                    Text(typeLabel, fontFamily = selectedFontFamily, color = goldColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Detailed analysis block
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "التحليل البلاغي والتدبر الأثري:",
                                fontFamily = selectedFontFamily,
                                color = goldColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Right
                            )
                            Text(
                                text = analysisText,
                                fontFamily = selectedFontFamily,
                                color = textColor.copy(alpha = 0.9f),
                                fontSize = 11.5.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Right
                            )
                        }

                        HorizontalDivider(color = goldColor.copy(alpha = 0.12f))

                        // Import Action Button!
                        Button(
                            onClick = {
                                val cleanVal = rawText.trim()
                                if (typeLabel.contains("شعر") || typeLabel.contains("قصيدة") || cleanVal.contains("\n")) {
                                    // Add as Poem
                                    val linesOfPoem = cleanVal.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                                    val newPoem = Poem(title = categoryLabel, lines = linesOfPoem)
                                    onAddPoem(newPoem)
                                    Toast.makeText(context, "تم حفظ النص كأبيات شعرية بنجاح!", Toast.LENGTH_SHORT).show()
                                } else {
                                    // Add as Quote
                                    onAddQuote(cleanVal)
                                    Toast.makeText(context, "تم حفظ النص كحكمة مأثورة بنجاح!", Toast.LENGTH_SHORT).show()
                                }
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF30D158)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = " إضافة النص وحفظه بمجلّدي الخاص",
                                fontFamily = selectedFontFamily,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}