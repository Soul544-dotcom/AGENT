package com.zelagentic.studio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zelagentic.studio.data.AgentNode
import com.zelagentic.studio.viewmodel.MainViewModel
import java.util.UUID

@Composable
fun CanvasScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val project by viewModel.activeProject.collectAsState()
    val selectedNode by viewModel.selectedNode.collectAsState()
    val nodeStatuses by viewModel.nodeStatuses.collectAsState()

    // Auto-Build state
    var showSetupDialog by remember { mutableStateOf(false) }
    val setupPrompt by viewModel.setupPrompt.collectAsState()
    val setupMsg by viewModel.setupResultMessage.collectAsState()

    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var showAddMenu by remember { mutableStateOf(false) }

    val proj = project

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0A0E1A))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.5f, 2.5f)
                    offset += pan
                }
            }
    ) {
        // Draw Wires
        Canvas(modifier = Modifier.fillMaxSize()) {
            proj?.connections?.forEach { conn ->
                val from = proj.nodes.find { it.id == conn.fromNodeId }
                val to = proj.nodes.find { it.id == conn.toNodeId }
                if (from != null && to != null) {
                    val start = Offset(from.x * scale + offset.x + 140f, from.y * scale + offset.y + 40f)
                    val end = Offset(to.x * scale + offset.x, to.y * scale + offset.y + 40f)
                    val path = Path().apply {
                        moveTo(start.x, start.y)
                        val cpOffset = (start.x - end.x) / 2
                        cubicTo(start.x - cpOffset, start.y, end.x + cpOffset, end.y, end.x, end.y)
                    }
                    drawPath(path, Color(0xFF00E5A0), style = Stroke(width = 4.dp.toPx()))
                }
            }
        }

        // Draw Nodes
        proj?.nodes?.forEach { node ->
            key(node.id) {
                val status = nodeStatuses[node.id] ?: "IDLE"
                val currentScale by rememberUpdatedState(scale)
                Box(
                    modifier = Modifier
                        .offset { IntOffset((node.x * scale + offset.x).toInt(), (node.y * scale + offset.y).toInt()) }
                        .pointerInput(node.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                viewModel.updateNodePosition(node.id, dragAmount.x / currentScale, dragAmount.y / currentScale)
                            }
                        }
                        .clickable { viewModel.selectedNode.value = node }
                ) {
                    val borderColor = when {
                        node.isSenior -> Color(0xFFFFD700)
                        node.nodeType == "TOOL" -> Color(0xFF7C4DFF)
                        node.nodeType == "MCP" -> Color(0xFF00BFFF)
                        else -> Color(0xFF00E5A0)
                    }

                    Card(
                        modifier = Modifier.width(140.dp).height(80.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF121826)),
                        border = BorderStroke(2.dp, borderColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.Center) {
                            Text(node.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(node.nodeType, color = borderColor, fontSize = 10.sp)
                            if (status != "IDLE") Text(status, color = Color.Yellow, fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF121826))) {
                Text("Back", color = Color.White)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showSetupDialog = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF))) {
                    Text("Auto-Build", color = Color.White)
                }
                Button(onClick = { viewModel.executeGraph("Execute Project") }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5A0))) {
                    Text("Run Graph", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Add Node FAB
        FloatingActionButton(
            onClick = { showAddMenu = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = Color(0xFF00E5A0)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Node", tint = Color.Black)
        }

        // Add Menu Dialog
        if (showAddMenu) {
            AlertDialog(
                onDismissRequest = { showAddMenu = false },
                title = { Text("Add Node", color = Color.White) },
                text = {
                    Column {
                        Button(onClick = { viewModel.addNode(AgentNode(UUID.randomUUID().toString(), "Senior Agent", "AGENT", 100f, 100f, isSenior = true)); showAddMenu = false }, modifier = Modifier.fillMaxWidth()) { Text("Senior Agent") }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.addNode(AgentNode(UUID.randomUUID().toString(), "Worker Agent", "AGENT", 100f, 200f)); showAddMenu = false }, modifier = Modifier.fillMaxWidth()) { Text("Worker Agent") }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.addNode(AgentNode(UUID.randomUUID().toString(), "API Tool", "TOOL", 300f, 100f)); showAddMenu = false }, modifier = Modifier.fillMaxWidth()) { Text("REST API Tool") }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.addNode(AgentNode(UUID.randomUUID().toString(), "MCP Server", "MCP", 300f, 200f)); showAddMenu = false }, modifier = Modifier.fillMaxWidth()) { Text("MCP Server") }
                    }
                },
                confirmButton = {}
            )
        }

        // Auto-Build Dialog
        if (showSetupDialog) {
            AlertDialog(
                onDismissRequest = { showSetupDialog = false },
                title = { Text("Auto-Build with AI", color = Color.White) },
                text = {
                    Column {
                        Text("Tell the Senior Agent what to build. (e.g., 'Here is my Twelve Data key: xxx. Set it up.')", color = Color.LightGray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = setupPrompt,
                            onValueChange = { viewModel.setupPrompt.value = it },
                            placeholder = { Text("Enter prompt or API key...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        setupMsg?.let { msg ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(msg, color = Color(0xFF00E5A0), fontSize = 12.sp)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { viewModel.autoBuildWithAI() }) { Text("Build") }
                },
                dismissButton = {
                    Button(onClick = { showSetupDialog = false }) { Text("Close") }
                }
            )
        }

        // Show Config Sheet if a node is clicked
        selectedNode?.let { node ->
            AgentConfigSheet(node, onDismiss = { viewModel.selectedNode.value = null }, onSave = { viewModel.saveNodeConfig(it) })
        }
    }
}
