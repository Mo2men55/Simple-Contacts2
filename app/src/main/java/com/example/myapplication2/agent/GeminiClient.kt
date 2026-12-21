package com.example.myapplication2.agent

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Sends the chat to Gemini and, when the model requests a tool, runs [ContactAgent].
 * No database code lives here.
 */
class GeminiClient(
    private val apiKey: String,
    private val agent: ContactAgent,
) {
    private val contents = JSONArray()

    suspend fun send(userText: String): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext "Add GEMINI_API_KEY to local.properties, then rebuild the app."
        }
        contents.put(userPart(userText))
        repeat(MAX_ROUNDS) {
            val response = post(requestBody())
            val content = response
                .optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?: return@withContext response.optString("error", response.toString())
            contents.put(content)
            val call = firstFunctionCall(content.optJSONArray("parts"))
            if (call == null) {
                return@withContext firstText(content.optJSONArray("parts"))
                    ?: "The assistant returned no text."
            }
            val result = agent.execute(call)
            contents.put(functionResponsePart(result))
        }
        "Stopped after $MAX_ROUNDS tool calls."
    }

    private fun requestBody(): JSONObject {
        val declarations = JSONArray(AgentTools.declarationsJson())
        val tools = JSONArray().put(JSONObject().put("functionDeclarations", declarations))
        return JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(
                JSONObject().put("text", SYSTEM_PROMPT)
            )))
            .put("contents", contents)
            .put("tools", tools)
    }

    private fun post(body: JSONObject): JSONObject {
        val url = URL("$ENDPOINT?key=$apiKey")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            doOutput = true
            connectTimeout = 20_000
            readTimeout = 40_000
        }
        connection.outputStream.use { it.write(body.toString().toByteArray()) }
        val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
        val text = stream.bufferedReader().use { it.readText() }
        if (connection.responseCode !in 200..299) {
            return JSONObject().put("error", "Gemini error ${connection.responseCode}: $text")
        }
        return JSONObject(text)
    }

    private fun userPart(text: String) = JSONObject()
        .put("role", "user")
        .put("parts", JSONArray().put(JSONObject().put("text", text)))

    private fun functionResponsePart(result: ToolResult) = JSONObject()
        .put("role", "user")
        .put("parts", JSONArray().put(JSONObject().put("functionResponse", JSONObject()
            .put("name", result.name)
            .put("response", JSONObject().put("result", result.output)))))

    private fun firstFunctionCall(parts: JSONArray?): ToolCall? {
        if (parts == null) return null
        for (i in 0 until parts.length()) {
            val call = parts.optJSONObject(i)?.optJSONObject("functionCall") ?: continue
            val args = call.optJSONObject("args")
            return ToolCall(call.getString("name"), args.toStringMap())
        }
        return null
    }

    private fun firstText(parts: JSONArray?): String? {
        if (parts == null) return null
        for (i in 0 until parts.length()) {
            val text = parts.optJSONObject(i)?.optString("text")?.takeIf { it.isNotBlank() }
            if (text != null) return text
        }
        return null
    }

    private fun JSONObject?.toStringMap(): Map<String, String> {
        if (this == null) return emptyMap()
        val map = linkedMapOf<String, String>()
        val keys = keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key] = when (val value = get(key)) {
                is Boolean -> value.toString()
                is Number -> {
                    val asLong = value.toLong()
                    if (value.toDouble() == asLong.toDouble()) asLong.toString() else value.toString()
                }
                else -> value.toString()
            }
        }
        return map
    }

    private companion object {
        const val ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"
        const val MAX_ROUNDS = 5
        const val SYSTEM_PROMPT =
            "You control a phone contacts app. Use the tools to search, add, update, delete, or favorite. " +
                "Search before update, delete, or favorite so you use a real id. " +
                "Tell the user exactly what the tool result said."
    }
}
