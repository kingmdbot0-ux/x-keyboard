package com.example.data.repository

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object AiNameEditorEngine {

    val supportedProviders = listOf("Gemini", "Groq", "OpenRouter")

    /**
     * Test connection to selected AI provider using user-provided API key.
     */
    suspend fun testConnection(provider: String, apiKey: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Pair(false, "API key is empty. Please enter your API key.")
        }

        try {
            when (provider) {
                "Gemini" -> {
                    val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json")
                        doOutput = true
                        connectTimeout = 10000
                        readTimeout = 10000
                    }
                    val body = JSONObject().apply {
                        put("contents", JSONArray().apply {
                            put(JSONObject().apply {
                                put("parts", JSONArray().apply {
                                    put(JSONObject().apply { put("text", "Style this name: Alex") })
                                })
                            })
                        })
                    }
                    OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        Pair(true, "Connected to Gemini API successfully! ✨")
                    } else {
                        val errorStream = conn.errorStream?.let { BufferedReader(InputStreamReader(it)).readText() } ?: ""
                        Pair(false, "Gemini error (HTTP $code): ${parseErrorMessage(errorStream)}")
                    }
                }
                "Groq" -> {
                    val url = URL("https://api.groq.com/openai/v1/chat/completions")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer $apiKey")
                        doOutput = true
                        connectTimeout = 10000
                        readTimeout = 10000
                    }
                    val body = JSONObject().apply {
                        put("model", "llama-3.1-8b-instant")
                        put("messages", JSONArray().apply {
                            put(JSONObject().apply {
                                put("role", "user")
                                put("content", "Style this name: Alex")
                            })
                        })
                        put("max_tokens", 50)
                    }
                    OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        Pair(true, "Connected to Groq API successfully! 🚀")
                    } else {
                        val errorStream = conn.errorStream?.let { BufferedReader(InputStreamReader(it)).readText() } ?: ""
                        Pair(false, "Groq error (HTTP $code): ${parseErrorMessage(errorStream)}")
                    }
                }
                "OpenRouter" -> {
                    val url = URL("https://openrouter.ai/api/v1/chat/completions")
                    val conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Authorization", "Bearer $apiKey")
                        setRequestProperty("HTTP-Referer", "https://x-keyboard.app")
                        setRequestProperty("X-Title", "X-KEYBOARD")
                        doOutput = true
                        connectTimeout = 10000
                        readTimeout = 10000
                    }
                    val body = JSONObject().apply {
                        put("model", "meta-llama/llama-3-8b-instruct:free")
                        put("messages", JSONArray().apply {
                            put(JSONObject().apply {
                                put("role", "user")
                                put("content", "Style this name: Alex")
                            })
                        })
                        put("max_tokens", 50)
                    }
                    OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
                    val code = conn.responseCode
                    if (code in 200..299) {
                        Pair(true, "Connected to OpenRouter API successfully! 🌐")
                    } else {
                        val errorStream = conn.errorStream?.let { BufferedReader(InputStreamReader(it)).readText() } ?: ""
                        Pair(false, "OpenRouter error (HTTP $code): ${parseErrorMessage(errorStream)}")
                    }
                }
                else -> Pair(false, "Unsupported provider: $provider")
            }
        } catch (e: Exception) {
            Pair(false, "Connection failed: ${e.localizedMessage ?: "Network error"}")
        }
    }

    /**
     * Generate stylish name variations with STRICT restriction to Name Editing only.
     */
    suspend fun generateAiName(
        prompt: String,
        styleCategory: String,
        context: Context
    ): List<String> = withContext(Dispatchers.IO) {
        val prefs = KeyboardPreferences(context)

        // If offline mode or no API key, seamlessly use local NameDesignerEngine!
        if (!prefs.isOnlineMode || prefs.userApiKey.isBlank()) {
            val localDesigns = NameDesignerEngine.generateAllDesigns(prompt)
            return@withContext localDesigns.map { it.styledText }
        }

        // Detect non-name requests (strictly dedicated to name editing)
        val lower = prompt.lowercase()
        val isNonName = lower.startsWith("what is") || lower.startsWith("who is") ||
                lower.startsWith("how to") || lower.startsWith("tell me") ||
                lower.startsWith("write code") || lower.startsWith("weather")

        if (isNonName) {
            return@withContext listOf(
                "Notice: The X-KEYBOARD AI Assistant is exclusively dedicated to Name Editing & Stylization. Please enter a name or name instruction (e.g. 'Alex VIP crown', 'Hamza Islamic aesthetic', etc.)."
            )
        }

        try {
            val systemInstruction = "You are X-KEYBOARD's dedicated Name Stylizer developed by MR X. You ONLY generate stylish Unicode decorative name variations. Category: $styleCategory. Output exactly 6 stylish variations separated by newlines. No chat, no explanations."

            val results = when (prefs.aiProvider) {
                "Gemini" -> callGemini(prefs.userApiKey, systemInstruction, prompt)
                "Groq" -> callGroq(prefs.userApiKey, systemInstruction, prompt)
                "OpenRouter" -> callOpenRouter(prefs.userApiKey, systemInstruction, prompt)
                else -> emptyList()
            }

            if (results.isNotEmpty()) results else NameDesignerEngine.generateAllDesigns(prompt).map { it.styledText }
        } catch (_: Exception) {
            // Graceful fallback to offline name generator on network/service failure
            NameDesignerEngine.generateAllDesigns(prompt).map { it.styledText }
        }
    }

    private fun callGemini(apiKey: String, system: String, prompt: String): List<String> {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
            connectTimeout = 8000
            readTimeout = 8000
        }
        val body = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", "$system\n\nName to stylize: $prompt") })
                    })
                })
            })
        }
        OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
        if (conn.responseCode in 200..299) {
            val text = BufferedReader(InputStreamReader(conn.inputStream)).readText()
            val json = JSONObject(text)
            val candidates = json.optJSONArray("candidates")
            val content = candidates?.optJSONObject(0)?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val rawOutput = parts?.optJSONObject(0)?.optString("text") ?: ""
            return rawOutput.lines().filter { it.isNotBlank() }
        }
        return emptyList()
    }

    private fun callGroq(apiKey: String, system: String, prompt: String): List<String> {
        val url = URL("https://api.groq.com/openai/v1/chat/completions")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $apiKey")
            doOutput = true
            connectTimeout = 8000
            readTimeout = 8000
        }
        val body = JSONObject().apply {
            put("model", "llama-3.1-8b-instant")
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", system)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("max_tokens", 250)
        }
        OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
        if (conn.responseCode in 200..299) {
            val text = BufferedReader(InputStreamReader(conn.inputStream)).readText()
            val json = JSONObject(text)
            val choices = json.optJSONArray("choices")
            val msg = choices?.optJSONObject(0)?.optJSONObject("message")
            val rawOutput = msg?.optString("content") ?: ""
            return rawOutput.lines().filter { it.isNotBlank() }
        }
        return emptyList()
    }

    private fun callOpenRouter(apiKey: String, system: String, prompt: String): List<String> {
        val url = URL("https://openrouter.ai/api/v1/chat/completions")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $apiKey")
            setRequestProperty("HTTP-Referer", "https://x-keyboard.app")
            setRequestProperty("X-Title", "X-KEYBOARD")
            doOutput = true
            connectTimeout = 8000
            readTimeout = 8000
        }
        val body = JSONObject().apply {
            put("model", "meta-llama/llama-3-8b-instruct:free")
            put("messages", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "system")
                    put("content", system)
                })
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("max_tokens", 250)
        }
        OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
        if (conn.responseCode in 200..299) {
            val text = BufferedReader(InputStreamReader(conn.inputStream)).readText()
            val json = JSONObject(text)
            val choices = json.optJSONArray("choices")
            val msg = choices?.optJSONObject(0)?.optJSONObject("message")
            val rawOutput = msg?.optString("content") ?: ""
            return rawOutput.lines().filter { it.isNotBlank() }
        }
        return emptyList()
    }

    private fun parseErrorMessage(errorBody: String): String {
        return try {
            val json = JSONObject(errorBody)
            if (json.has("error")) {
                val err = json.get("error")
                if (err is JSONObject) err.optString("message", "Request failed") else err.toString()
            } else {
                "Request failed"
            }
        } catch (_: Exception) {
            "Request failed"
        }
    }
}
