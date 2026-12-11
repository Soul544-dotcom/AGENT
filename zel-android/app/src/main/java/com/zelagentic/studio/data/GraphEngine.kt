package com.zelagentic.studio.data

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

object GraphEngine {
    private val client = OkHttpClient()
    private val gson = Gson()

    // 1. Normal Execution Engine (Runs the graph)
    suspend fun executePipeline(
        project: Project,
        userPrompt: String,
        onNodeUpdate: (String, String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        try {
            val seniorNode = project.nodes.find { it.isSenior } ?: return@withContext "Error: No Senior Agent found."
            val connectedToolIds = project.connections.filter { it.toNodeId == seniorNode.id }.map { it.fromNodeId }
            val tools = project.nodes.filter { it.id in connectedToolIds && it.nodeType == "TOOL" }

            val contextBuilder = StringBuilder()
            for (tool in tools) {
                onNodeUpdate(tool.id, "FETCHING")
                try {
                    val requestBuilder = Request.Builder().url(tool.toolUrl)
                    if (tool.toolHeadersJson.isNotBlank()) {
                        val headers = gson.fromJson(tool.toolHeadersJson, JsonObject::class.java)
                        headers?.entrySet()?.forEach { entry ->
                            requestBuilder.addHeader(entry.key, entry.value.asString)
                        }
                    }
                    if (tool.toolMethod == "POST") {
                        requestBuilder.post("{}".toRequestBody("application/json".toMediaType()))
                    }

                    client.newCall(requestBuilder.build()).execute().use { response ->
                        val body = response.body?.string() ?: ""
                        contextBuilder.append("\n[Data from ${tool.title}]: $body")
                        onNodeUpdate(tool.id, if (response.isSuccessful) "DONE" else "ERROR")
                    }
                } catch (e: Exception) {
                    ZelLogger.error("GraphEngine", "toolFetch", "Tool '${tool.title}' failed: ${e.message}", e)
                    contextBuilder.append("\n[Error from ${tool.title}]: ${e.message}")
                    onNodeUpdate(tool.id, "ERROR")
                }
            }

            onNodeUpdate(seniorNode.id, "THINKING")
            val finalPrompt = if (contextBuilder.isNotEmpty()) {
                "User Prompt: $userPrompt\n\nLive Tool Data:\n$contextBuilder"
            } else {
                userPrompt
            }

            val payload = JsonObject().apply {
                addProperty("model", seniorNode.model)
                add("messages", JsonArray().apply {
                    add(JsonObject().apply { addProperty("role", "system"); addProperty("content", seniorNode.systemPrompt) })
                    add(JsonObject().apply { addProperty("role", "user"); addProperty("content", finalPrompt) })
                })
            }

            val request = Request.Builder()
                .url("${seniorNode.baseUrl.trimEnd('/')}/chat/completions")
                .header("Authorization", "Bearer ${seniorNode.apiKey}")
                .header("Content-Type", "application/json")
                .post(gson.toJson(payload).toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: "{}"
                val json = gson.fromJson(body, JsonObject::class.java)
                val content = json.getAsJsonArray("choices")
                    ?.firstOrNull()?.asJsonObject
                    ?.getAsJsonObject("message")
                    ?.get("content")?.asString
                    ?: "Error parsing AI response."
                onNodeUpdate(seniorNode.id, if (response.isSuccessful) "DONE" else "ERROR")
                return@withContext content
            }
        } catch (e: Exception) {
            ZelLogger.error("GraphEngine", "pipeline", e.message ?: "", e)
            return@withContext "Pipeline Error: ${e.message}"
        }
    }

    // 2. Architect Mode (Auto-builds nodes based on user prompt)
    suspend fun autoBuildGraph(seniorNode: AgentNode, setupPrompt: String): AutoBuildResponse? = withContext(Dispatchers.IO) {
        try {
            val architectPrompt = """
                You are the Architect Agent of Zel Studio.
                User Prompt: $setupPrompt

                If you have enough info to create a Tool node, return ONLY this JSON:
                {"action": "CREATE_TOOL", "title": "Node Name", "toolUrl": "Full URL with API key", "toolMethod": "GET", "toolHeaders": "{}"}

                If you need more info (like a Base URL or missing key), return ONLY this JSON:
                {"action": "ASK_USER", "question": "Your question here"}
            """.trimIndent()

            val payload = JsonObject().apply {
                addProperty("model", seniorNode.model)
                add("response_format", JsonObject().apply { addProperty("type", "json_object") })
                add("messages", JsonArray().apply {
                    add(JsonObject().apply { addProperty("role", "system"); addProperty("content", architectPrompt) })
                })
            }

            val request = Request.Builder()
                .url("${seniorNode.baseUrl.trimEnd('/')}/chat/completions")
                .header("Authorization", "Bearer ${seniorNode.apiKey}")
                .header("Content-Type", "application/json")
                .post(gson.toJson(payload).toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: return@withContext null
                val json = gson.fromJson(body, JsonObject::class.java)
                val content = json.getAsJsonArray("choices")
                    ?.firstOrNull()?.asJsonObject
                    ?.getAsJsonObject("message")
                    ?.get("content")?.asString
                    ?: return@withContext null
                val cleanContent = content.trim().removePrefix("```json").removeSuffix("```").trim()
                return@withContext gson.fromJson(cleanContent, AutoBuildResponse::class.java)
            }
        } catch (e: Exception) {
            ZelLogger.error("GraphEngine", "autoBuild", e.message ?: "", e)
            return@withContext null
        }
    }
}
