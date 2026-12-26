package com.motionui.playground

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.motionui.playground.state.PlaygroundViewModel
import com.motionui.playground.ui.PlaygroundRootScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: PlaygroundViewModel = viewModel()
            PlaygroundRootScreen(viewModel = vm)
        }
    }
}
