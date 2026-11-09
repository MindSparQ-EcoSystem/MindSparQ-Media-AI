/*
 * Copyright 2026 MindSparQ Education and Technology
 * MindSparQ Media AI - Gemini AI Engine Provider
 */

package com.prime.media.aistudio

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

private const val TAG = "GeminiAIProvider"

class GeminiAIProvider(
    private var apiKeyProvider: () -> String = { "" },
    private var modelId: String = "gemini-2.5-flash"
) : AIProvider {

    override val id: String = "provider_google_gemini"
    override val displayName: String = "Google Gemini AI"

    override val isConfigured: Boolean
        get() = apiKeyProvider().isNotBlank()

    override suspend fun validateApiKey(key: String): Result<Boolean> = withContext(Dispatchers.IO) {
        val cleanKey = key.trim()
        if (cleanKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("API Key cannot be blank."))
        }
        if (cleanKey.length < 20) {
            return@withContext Result.failure(IllegalArgumentException("Invalid key format: API key is too short."))
        }
        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models?key=$cleanKey"
            val url = URL(endpoint)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                Result.success(true)
            } else {
                val errorStream = connection.errorStream ?: connection.inputStream
                val errorText = errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $responseCode"
                val userMsg = try {
                    val json = JSONObject(errorText)
                    json.optJSONObject("error")?.optString("message") ?: errorText
                } catch (e: Exception) {
                    errorText
                }
                Result.failure(RuntimeException(userMsg))
            }
        } catch (e: java.net.UnknownHostException) {
            Result.failure(RuntimeException("Unable to reach Google Gemini API. Please check your internet connection."))
        } catch (e: java.net.SocketTimeoutException) {
            Result.failure(RuntimeException("Connection timed out while verifying API key."))
        } catch (e: Exception) {
            Result.failure(RuntimeException(e.message ?: "Failed to validate API key with Gemini service."))
        }
    }

    override suspend fun generateText(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        val key = apiKeyProvider()
        if (key.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Gemini API key is not configured in Settings."))
        }

        try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$key"
            val url = URL(endpoint)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 20_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }

            val requestBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            OutputStreamWriter(connection.outputStream).use { it.write(requestBody.toString()) }

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                val errorStream = connection.errorStream
                val errorText = errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $responseCode"
                Log.e(TAG, "Gemini API Error: $errorText")
                return@withContext Result.failure(RuntimeException("Gemini API Error ($responseCode): $errorText"))
            }

            val responseText = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(responseText)
            val text = json.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                ?: "No response generated."

            Result.success(text)
        } catch (e: Exception) {
            Log.e(TAG, "Exception contacting Gemini API", e)
            Result.failure(e)
        }
    }

    override suspend fun summarizeMedia(
        title: String,
        durationMs: Long,
        contextNotes: String
    ): Result<SummarizeResult> {
        val durationMin = durationMs / 60_000
        val prompt = """
            You are MindSparQ Media AI, an expert educational & media summarizer.
            Analyze the following media track:
            Title: "$title"
            Duration: ~$durationMin minutes
            Context / Transcript notes: "$contextNotes"

            Please provide:
            1. A clear, concise executive summary (2-3 sentences).
            2. 4-5 bullet key points.
            3. Estimated key section markers (timestamps).
        """.trimIndent()

        val textResult = generateText(prompt)
        return textResult.map { rawText ->
            val points = rawText.lines()
                .filter { it.trim().startsWith("-") || it.trim().startsWith("*") || it.trim().matches(Regex("^\\d+\\..*")) }
                .map { it.replace(Regex("^[-*\\d.]+\\s*"), "").trim() }

            SummarizeResult(
                title = title,
                summary = rawText,
                keyPoints = points.take(5),
                timestamps = listOf(
                    "00:00" to "Introduction & Main Theme",
                    "${durationMin / 3}:00" to "Core Discussion & Concepts",
                    "${(durationMin * 2) / 3}:00" to "Deep Dive & Examples",
                    "${durationMin - 1}:00" to "Summary & Conclusions"
                )
            )
        }
    }

    override suspend fun generateSmartPlaylist(
        moodPrompt: String,
        availableTracks: List<String>
    ): Result<List<String>> {
        val tracksList = availableTracks.take(50).joinToString("\n") { "- $it" }
        val prompt = """
            You are MindSparQ Media AI smart playlist curator.
            User wants a playlist for mood/activity: "$moodPrompt"
            Here are the available user tracks:
            $tracksList

            Select the top matching track titles from the list that best fit this mood.
            Output ONLY the selected track titles, one per line, with no extra text or numbering.
        """.trimIndent()

        val textResult = generateText(prompt)
        return textResult.map { rawText ->
            rawText.lines()
                .map { it.trim().removePrefix("-").trim() }
                .filter { it.isNotBlank() }
        }
    }

    override fun parseVoiceCommand(command: String): VoiceCommandAction {
        return DeterministicVoiceParser.parse(command)
    }
}
