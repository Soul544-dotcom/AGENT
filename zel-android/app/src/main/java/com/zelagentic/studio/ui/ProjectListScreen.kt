package com.zelagentic.studio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zelagentic.studio.viewmodel.MainViewModel

@Composable
fun ProjectListScreen(viewModel: MainViewModel) {
    val projects by viewModel.projects.collectAsState()
    var showCreate by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(ZelColors.Background)) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 48.dp)) {
            Text("ZEL AGENTIC STUDIO", color = ZelColors.Mint, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text("Build AI agent graphs visually", color = Color.LightGray, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(24.dp))

            if (projects.isEmpty()) {
                Text("No projects yet. Tap + to create your first one.", color = Color.Gray, fontSize = 14.sp)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(projects, key = { it.id }) { project ->
                        ZelPanel(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { viewModel.openProject(project) }
                        ) {
                            Text(project.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "${project.nodes.size} nodes · ${project.connections.size} connections",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreate = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = ZelColors.Mint
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Project", tint = Color.Black)
        }

        if (showCreate) {
            AlertDialog(
                onDismissRequest = { showCreate = false },
                title = { Text("New Project", color = Color.White) },
                text = {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Project name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    ZelButton(text = "Create", onClick = {
                        val finalName = name.trim().ifEmpty { "Untitled Project" }
                        viewModel.createProject(finalName)
                        name = ""
                        showCreate = false
                    })
                },
                dismissButton = {
                    ZelButton(
                        text = "Cancel",
                        onClick = { showCreate = false },
                        container = ZelColors.Surface,
                        contentColor = Color.White
                    )
                }
            )
        }
    }
}
