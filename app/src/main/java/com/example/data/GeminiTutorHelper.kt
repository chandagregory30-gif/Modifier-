package com.example.data

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

object GeminiTutorHelper {
    private const val TAG = "GeminiTutorHelper"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // Encodes a file to Base64 string
    private fun fileToBase64(file: File): String {
        val bytes = file.readBytes()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    suspend fun generateKeyPoints(pdfFile: File): String? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder!")
            return null
        }

        val base64Data = try {
            fileToBase64(pdfFile)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read PDF file for base64: ${e.message}")
            return null
        }

        val requestUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val requestJson = JSONObject().apply {
            val contentsArray = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val textPart = JSONObject().apply {
                            put("text", "You are an expert AI Study Tutor. Review the attached school curriculum PDF and extract a comprehensive, well-structured study guide including key points, core concepts, and main takeaways. Format your response beautifully using clean markdown with headers, bold text, and bullet points. Focus on making it extremely easy for a secondary school student to study.")
                        }
                        val pdfPart = JSONObject().apply {
                            val inlineDataObj = JSONObject().apply {
                                put("mimeType", "application/pdf")
                                put("data", base64Data)
                            }
                            put("inlineData", inlineDataObj)
                        }
                        put(textPart)
                        put(pdfPart)
                    }
                    put("parts", partsArray)
                }
                put(contentObj)
            }
            put("contents", contentsArray)
        }

        val body = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(requestUrl)
            .post(body)
            .build()

        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        Log.e(TAG, "Unsuccessful response from Gemini API: ${response.code} ${response.message}")
                        return@withContext null
                    }
                    val responseBodyStr = response.body?.string() ?: return@withContext null
                    val jsonResponse = JSONObject(responseBodyStr)
                    val candidates = jsonResponse.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val content = firstCandidate?.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    val firstPart = parts?.optJSONObject(0)
                    firstPart?.optString("text")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error executing Gemini API call: ${e.message}")
                null
            }
        }
    }

    suspend fun generateQuiz(pdfFile: File): String? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder!")
            return null
        }

        val base64Data = try {
            fileToBase64(pdfFile)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read PDF file for base64: ${e.message}")
            return null
        }

        val requestUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val prompt = """
            You are an expert AI Study Tutor. Analyze the attached school curriculum PDF and generate exactly 5 multiple-choice quiz questions based on its contents.
            You MUST return the output as a valid raw JSON array of objects. Do NOT wrap it in any Markdown or backticks.
            Each object in the JSON array must have EXACTLY the following fields:
            - "question": (string) the quiz question
            - "optionA": (string) option A
            - "optionB": (string) option B
            - "optionC": (string) option C
            - "optionD": (string) option D
            - "correctOption": (number) the index of the correct option: 1 for A, 2 for B, 3 for C, 4 for D
            - "explanation": (string) brief explanation of why the option is correct
        """.trimIndent()

        val requestJson = JSONObject().apply {
            val contentsArray = JSONArray().apply {
                val contentObj = JSONObject().apply {
                    val partsArray = JSONArray().apply {
                        val textPart = JSONObject().apply {
                            put("text", prompt)
                        }
                        val pdfPart = JSONObject().apply {
                            val inlineDataObj = JSONObject().apply {
                                put("mimeType", "application/pdf")
                                put("data", base64Data)
                            }
                            put("inlineData", inlineDataObj)
                        }
                        put(textPart)
                        put(pdfPart)
                    }
                    put("parts", partsArray)
                }
                put(contentObj)
            }
            put("contents", contentsArray)
            
            // Request JSON structured output from the model
            val generationConfigObj = JSONObject().apply {
                put("responseMimeType", "application/json")
            }
            put("generationConfig", generationConfigObj)
        }

        val body = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(requestUrl)
            .post(body)
            .build()

        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        Log.e(TAG, "Unsuccessful response from Gemini API for Quiz: ${response.code} ${response.message}")
                        return@withContext null
                    }
                    val responseBodyStr = response.body?.string() ?: return@withContext null
                    val jsonResponse = JSONObject(responseBodyStr)
                    val candidates = jsonResponse.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val content = firstCandidate?.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    val firstPart = parts?.optJSONObject(0)
                    firstPart?.optString("text")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error executing Gemini API Quiz call: ${e.message}")
                null
            }
        }
    }

    suspend fun chatWithTutor(pdfFile: File?, history: List<ChatMessage>, message: String): String? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder!")
            return null
        }

        val base64Data = if (pdfFile != null) {
            try { fileToBase64(pdfFile) } catch (e: Exception) { null }
        } else {
            null
        }

        val requestUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val requestJson = JSONObject().apply {
            // Setup System Instruction
            val systemInstructionObj = JSONObject().apply {
                val partsArray = JSONArray().apply {
                    val p = JSONObject().apply {
                        put("text", "You are an expert, friendly AI Study Tutor helping a student. Your goal is to guide the student clearly, explain concepts simply using examples suitable for secondary school, and encourage them. Keep your answers concise, engaging, and clear.")
                    }
                    put(p)
                }
                put("parts", partsArray)
            }
            put("systemInstruction", systemInstructionObj)

            // Setup Contents (including history and current prompt)
            val contentsArray = JSONArray().apply {
                // If there's a PDF, we include it in the FIRST turn or as the context
                var isPdfSent = false

                history.forEach { chatMsg ->
                    val turnObj = JSONObject().apply {
                        put("role", if (chatMsg.isUser) "user" else "model")
                        val partsArray = JSONArray().apply {
                            val textPart = JSONObject().apply {
                                put("text", chatMsg.text)
                            }
                            put(textPart)

                            // Send PDF context along with first user message
                            if (chatMsg.isUser && base64Data != null && !isPdfSent) {
                                val pdfPart = JSONObject().apply {
                                    val inlineDataObj = JSONObject().apply {
                                        put("mimeType", "application/pdf")
                                        put("data", base64Data)
                                    }
                                    put("inlineData", inlineDataObj)
                                }
                                put(pdfPart)
                                isPdfSent = true
                            }
                        }
                        put("parts", partsArray)
                    }
                    put(turnObj)
                }

                // Add the current user message
                val currentTurnObj = JSONObject().apply {
                    put("role", "user")
                    val partsArray = JSONArray().apply {
                        val textPart = JSONObject().apply {
                            put("text", message)
                        }
                        put(textPart)

                        // If PDF wasn't sent yet, send it now
                        if (base64Data != null && !isPdfSent) {
                            val pdfPart = JSONObject().apply {
                                val inlineDataObj = JSONObject().apply {
                                    put("mimeType", "application/pdf")
                                    put("data", base64Data)
                                }
                                put("inlineData", inlineDataObj)
                            }
                            put(pdfPart)
                        }
                    }
                    put("parts", partsArray)
                }
                put(currentTurnObj)
            }
            put("contents", contentsArray)
        }

        val body = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url(requestUrl)
            .post(body)
            .build()

        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        Log.e(TAG, "Unsuccessful response from Gemini API for chat: ${response.code} ${response.message}")
                        return@withContext null
                    }
                    val responseBodyStr = response.body?.string() ?: return@withContext null
                    val jsonResponse = JSONObject(responseBodyStr)
                    val candidates = jsonResponse.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val content = firstCandidate?.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    val firstPart = parts?.optJSONObject(0)
                    firstPart?.optString("text")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error executing Gemini API chat call: ${e.message}")
                null
            }
        }
    }
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
