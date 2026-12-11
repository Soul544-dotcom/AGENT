package com.zelagentic.studio.data

data class AgentNode(
    val id: String,
    val title: String,
    val nodeType: String, // "AGENT", "TOOL", "MCP"
    val x: Float,
    val y: Float,

    val baseUrl: String = "https://api.groq.com/openai/v1",
    val apiKey: String = "",
    val model: String = "llama-3.3-70b-versatile",
    val systemPrompt: String = "You are a helpful AI assistant.",
    val isSenior: Boolean = false,

    val toolUrl: String = "",
    val toolMethod: String = "GET",
    val toolHeadersJson: String = "{\"Authorization\": \"Bearer YOUR_KEY\"}",

    val mcpServerUrl: String = ""
)

data class Connection(val fromNodeId: String, val toNodeId: String)

data class Project(
    val id: String,
    val name: String,
    val nodes: List<AgentNode>,
    val connections: List<Connection>,
    val indexHtml: String = ""
)

data class AutoBuildResponse(
    val action: String, // "CREATE_TOOL" or "ASK_USER"
    val title: String? = null,
    val toolUrl: String? = null,
    val toolMethod: String? = null,
    val toolHeaders: String? = null,
    val question: String? = null
)
