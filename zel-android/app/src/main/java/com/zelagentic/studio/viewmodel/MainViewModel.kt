package com.zelagentic.studio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zelagentic.studio.data.AgentNode
import com.zelagentic.studio.data.Connection
import com.zelagentic.studio.data.GraphEngine
import com.zelagentic.studio.data.Project
import com.zelagentic.studio.data.ProjectStore
import com.zelagentic.studio.data.ZelLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ProjectStore(app)

    val projects = MutableStateFlow<List<Project>>(emptyList())
    val activeProject = MutableStateFlow<Project?>(null)
    val selectedNode = MutableStateFlow<AgentNode?>(null)

    val isExecuting = MutableStateFlow(false)
    val executionResult = MutableStateFlow<String?>(null)
    val nodeStatuses = MutableStateFlow<Map<String, String>>(emptyMap())

    // Auto-Build State
    val setupPrompt = MutableStateFlow("")
    val setupResultMessage = MutableStateFlow<String?>(null)

    init { loadProjects() }

    fun loadProjects() { projects.value = store.loadProjects() }

    fun createProject(name: String) {
        val newProj = Project(java.util.UUID.randomUUID().toString(), name, emptyList(), emptyList())
        store.saveProject(newProj)
        loadProjects()
        activeProject.value = newProj
    }

    fun openProject(project: Project) { activeProject.value = project }

    fun addNode(node: AgentNode) {
        val proj = activeProject.value ?: return
        val updated = proj.copy(nodes = proj.nodes + node)
        store.saveProject(updated)
        activeProject.value = updated
    }

    fun updateNodePosition(nodeId: String, dx: Float, dy: Float) {
        val proj = activeProject.value ?: return
        val updatedNodes = proj.nodes.map { if (it.id == nodeId) it.copy(x = it.x + dx, y = it.y + dy) else it }
        activeProject.value = proj.copy(nodes = updatedNodes)
    }

    fun saveNodeConfig(node: AgentNode) {
        val proj = activeProject.value ?: return
        val updatedNodes = proj.nodes.map { if (it.id == node.id) node else it }
        val updated = proj.copy(nodes = updatedNodes)
        store.saveProject(updated)
        activeProject.value = updated
        selectedNode.value = null
    }

    fun executeGraph(prompt: String) {
        val proj = activeProject.value ?: return
        viewModelScope.launch {
            isExecuting.value = true
            executionResult.value = null
            try {
                val result = GraphEngine.executePipeline(proj, prompt) { nodeId, status ->
                    nodeStatuses.value = nodeStatuses.value + (nodeId to status)
                }
                executionResult.value = result
            } catch (e: Exception) {
                ZelLogger.error("MainViewModel", "executeGraph", e.message ?: "", e)
                executionResult.value = "Error: ${e.message}"
            } finally {
                isExecuting.value = false
                nodeStatuses.value = emptyMap()
            }
        }
    }

    fun autoBuildWithAI() {
        val proj = activeProject.value ?: return
        val senior = proj.nodes.find { it.isSenior } ?: run {
            setupResultMessage.value = "❌ Add a Senior Agent first."
            return
        }
        val prompt = setupPrompt.value
        if (prompt.isBlank()) return

        viewModelScope.launch {
            isExecuting.value = true
            setupResultMessage.value = "AI is thinking..."

            val response = GraphEngine.autoBuildGraph(senior, prompt)

            if (response != null) {
                val toolUrl = response.toolUrl
                if (response.action == "CREATE_TOOL" && toolUrl != null) {
                    val newNode = AgentNode(
                        id = java.util.UUID.randomUUID().toString(),
                        title = response.title ?: "AI Tool",
                        nodeType = "TOOL",
                        x = senior.x + 250f,
                        y = senior.y + 50f,
                        toolUrl = toolUrl,
                        toolMethod = response.toolMethod ?: "GET",
                        toolHeadersJson = response.toolHeaders ?: "{}"
                    )
                    // Re-read the active project so position drags made while the AI was thinking are kept.
                    val current = activeProject.value ?: proj
                    val updatedNodes = current.nodes + newNode
                    val newConnection = Connection(newNode.id, senior.id)
                    val updatedProj = current.copy(nodes = updatedNodes, connections = current.connections + newConnection)

                    store.saveProject(updatedProj)
                    activeProject.value = updatedProj
                    setupResultMessage.value = "✅ Node '${newNode.title}' created and connected!"
                    setupPrompt.value = ""
                } else if (response.action == "ASK_USER") {
                    setupResultMessage.value = "🤖 AI asks: ${response.question}"
                } else {
                    setupResultMessage.value = "❌ AI returned an unusable response."
                }
            } else {
                setupResultMessage.value = "❌ Error communicating with AI."
            }
            isExecuting.value = false
        }
    }
}
