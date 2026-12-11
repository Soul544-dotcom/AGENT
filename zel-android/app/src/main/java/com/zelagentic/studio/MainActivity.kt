package com.zelagentic.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zelagentic.studio.ui.CanvasScreen
import com.zelagentic.studio.ui.ProjectListScreen
import com.zelagentic.studio.ui.ZelAlphaTheme
import com.zelagentic.studio.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ZelAlphaTheme {
                val vm: MainViewModel = viewModel()
                val activeProject by vm.activeProject.collectAsState()

                if (activeProject == null) {
                    ProjectListScreen(vm)
                } else {
                    CanvasScreen(vm, onBack = { vm.activeProject.value = null })
                }
            }
        }
    }
}
