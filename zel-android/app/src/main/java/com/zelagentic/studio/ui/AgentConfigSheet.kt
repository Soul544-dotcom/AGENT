package com.zelagentic.studio.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zelagentic.studio.data.AgentNode

@Composable
fun AgentConfigSheet(node: AgentNode, onDismiss: () -> Unit, onSave: (AgentNode) -> Unit) {
    var title by remember(node.id) { mutableStateOf(node.title) }
    var baseUrl by remember(node.id) { mutableStateOf(node.baseUrl) }
    var apiKey by remember(node.id) { mutableStateOf(node.apiKey) }
    var model by remember(node.id) { mutableStateOf(node.model) }
    var systemPrompt by remember(node.id) { mutableStateOf(node.systemPrompt) }
    var isSenior by remember(node.id) { mutableStateOf(node.isSenior) }
    var toolUrl by remember(node.id) { mutableStateOf(node.toolUrl) }
    var toolMethod by remember(node.id) { mutableStateOf(node.toolMethod) }
    var toolHeaders by remember(node.id) { mutableStateOf(node.toolHeadersJson) }
    var mcpUrl by remember(node.id) { mutableStateOf(node.mcpServerUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure ${node.nodeType}", color = Color.White) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Node Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))

                when (node.nodeType) {
                    "AGENT" -> {
                        OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Base URL") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, label = { Text("API Key") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = systemPrompt, onValueChange = { systemPrompt = it }, label = { Text("System Prompt") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isSenior, onCheckedChange = { isSenior = it })
                            Text("Make Senior Agent", color = Color.White)
                        }
                    }
                    "TOOL" -> {
                        OutlinedTextField(value = toolUrl, onValueChange = { toolUrl = it }, label = { Text("API Endpoint URL") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = toolMethod, onValueChange = { toolMethod = it }, label = { Text("Method (GET/POST)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(value = toolHeaders, onValueChange = { toolHeaders = it }, label = { Text("Headers (JSON)") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    }
                    "MCP" -> {
                        OutlinedTextField(value = mcpUrl, onValueChange = { mcpUrl = it }, label = { Text("MCP Server URL (SSE)") }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    node.copy(
                        title = title, baseUrl = baseUrl, apiKey = apiKey, model = model, systemPrompt = systemPrompt, isSenior = isSenior,
                        toolUrl = toolUrl, toolMethod = toolMethod, toolHeadersJson = toolHeaders, mcpServerUrl = mcpUrl
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}
