package com.motionui.playground

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motionui.playground.state.PlaygroundViewModel
import com.motionui.playground.ui.PlaygroundScreen
import com.motionui.playground.ui.theme.MotionStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            val vm: PlaygroundViewModel = viewModel()
            val state = vm.uiState
            MotionStudioTheme(
                palette = state.paletteId,
                isDark = state.isDarkMode
            ) {
                PlaygroundScreen(viewModel = vm)
            }
        }
    }
}
