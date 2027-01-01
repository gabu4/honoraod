package com.example.honoraod

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.honoraod.ui.screens.MainAodScreen
import com.example.honoraod.ui.theme.HonorAODTheme
import com.example.honoraod.ui.viewmodel.AodViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HonorAODTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val viewModel: AodViewModel = viewModel()
                    MainAodScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun MainAodScreenPreview() {
    HonorAODTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val viewModel: AodViewModel = viewModel()
            MainAodScreen(viewModel = viewModel)
        }
    }
}
