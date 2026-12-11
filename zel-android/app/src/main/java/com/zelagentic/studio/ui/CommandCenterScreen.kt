package com.zelagentic.studio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zelagentic.studio.data.LogEntry
import com.zelagentic.studio.data.ZelLogger
import com.zelagentic.studio.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CommandCenterScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val isExecuting by viewModel.isExecuting.collectAsState()
    val result by viewModel.executionResult.collectAsState()
    val logs by ZelLogger.entries.collectAsState()
    var prompt by remember { mutableStateOf("") }
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }

    Column(
        modifier = Modifier.fillMaxSize().background(ZelColors.Background).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZelButton("Back", onBack, container = ZelColors.Surface, contentColor = Color.White)
            Text("COMMAND CENTER", color = ZelColors.Mint, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Prompt for the Senior Agent") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ZelButton(
                text = if (isExecuting) "Running..." else "Run",
                onClick = { viewModel.executeGraph(prompt) },
                enabled = !isExecuting && prompt.isNotBlank()
            )
            ZelButton(
                text = "Clear Logs",
                onClick = { ZelLogger.clear() },
                container = ZelColors.Violet,
                contentColor = Color.White
            )
        }
        if (isExecuting) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = ZelColors.Mint)
        }
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            result?.let { text ->
                item {
                    ZelPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("Result", color = ZelColors.Mint, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text, color = Color.White, fontSize = 13.sp)
                    }
                }
            }
            item {
                Text("Logs (${logs.size})", color = Color.LightGray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            items(logs.reversed()) { entry: LogEntry ->
                val color = when (entry.level) {
                    "ERROR" -> ZelColors.Danger
                    "WARN" -> ZelColors.Gold
                    else -> ZelColors.Sky
                }
                Text(
                    text = "${timeFormat.format(Date(entry.timestamp))} ${entry.level} ${entry.tag}.${entry.method}: ${entry.message}",
                    color = color,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
