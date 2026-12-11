package com.zelagentic.studio.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Standard stub: real GitHub export is not implemented yet.
object GitHubExporter {
    suspend fun exportProject(pat: String, repoName: String, project: Project): Boolean = withContext(Dispatchers.IO) {
        ZelLogger.info("GitHubExporter", "exportProject", "Stub export of '${project.name}' to $repoName")
        true
    }
}
