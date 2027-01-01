package com.gabu4.honoraod

import android.app.LocaleManager
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gabu4.honoraod.ui.screens.MainAodScreen
import com.gabu4.honoraod.ui.theme.HonorAODTheme
import com.gabu4.honoraod.ui.viewmodel.AodViewModel

class MainActivity : ComponentActivity() {
    private fun applyInitialLanguagePreference() {
        val localeManager = getSystemService(LocaleManager::class.java)
        if (localeManager.applicationLocales.isEmpty) {
            val systemLanguage = localeManager.systemLocales[0].language
            val appLanguage = if (systemLanguage.equals("hu", ignoreCase = true)) "hu" else "en"
            localeManager.applicationLocales = LocaleList.forLanguageTags(appLanguage)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInitialLanguagePreference()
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
