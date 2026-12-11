package com.zelagentic.studio.data

import android.content.Context
import com.google.gson.Gson
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class ProjectStore(private val context: Context) {
    private val gson = Gson()
    private val rootDir = File(context.filesDir, "projects")

    private fun ensureDir() {
        if (!rootDir.exists()) {
            rootDir.mkdirs()
        }
    }

    fun loadProjects(): List<Project> = runBlocking(Dispatchers.IO) {
        try {
            ensureDir()
            val files = rootDir.listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: emptyArray()
            val result = mutableListOf<Project>()
            for (file in files) {
                try {
                    val project = gson.fromJson(file.readText(), Project::class.java)
                    if (project != null) result.add(project)
                } catch (e: Exception) {
                    ZelLogger.error("ProjectStore", "loadProjects", "Failed to read ${file.name}: ${e.message}", e)
                }
            }
            result.sortedBy { it.name.lowercase() }
        } catch (e: Exception) {
            ZelLogger.error("ProjectStore", "loadProjects", e.message ?: "", e)
            emptyList()
        }
    }

    fun saveProject(project: Project) {
        runBlocking(Dispatchers.IO) {
            try {
                ensureDir()
                File(rootDir, "${project.id}.json").writeText(gson.toJson(project))
            } catch (e: Exception) {
                ZelLogger.error("ProjectStore", "saveProject", e.message ?: "", e)
            }
        }
    }

    fun deleteProject(id: String) {
        runBlocking(Dispatchers.IO) {
            try {
                ensureDir()
                File(rootDir, "$id.json").delete()
            } catch (e: Exception) {
                ZelLogger.error("ProjectStore", "deleteProject", e.message ?: "", e)
            }
        }
    }
}
