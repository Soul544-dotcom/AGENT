package com.zelagentic.studio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Compose-only viewer for a project's generated index.html source.
 * (Hard rule 1 forbids WebView, so the HTML is shown as selectable-style monospace source.)
 */
@Composable
fun WebViewScreen(html: String, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(ZelColors.Background).padding(16.dp)) {
        Row {
            ZelButton("Back", onBack, container = ZelColors.Surface, contentColor = Color.White)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("index.html", color = ZelColors.Mint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Text(
                text = if (html.isBlank()) "(No page generated yet)" else html,
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            )
        }
    }
}
