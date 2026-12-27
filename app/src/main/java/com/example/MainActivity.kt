package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.ThemeMode
import com.example.ui.navigation.StoicAppShell
import com.example.ui.theme.StoicTheme
import com.example.ui.viewmodel.StoicViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        val appContainer = (application as StoicApplication).container

        setContent {
            val viewModel: StoicViewModel = viewModel(
                factory = StoicViewModel.factory(appContainer)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (uiState.settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            StoicTheme(darkTheme = darkTheme) {
                StoicAppShell(
                    viewModel = viewModel,
                    uiState = uiState
                )
            }
        }
    }
}
