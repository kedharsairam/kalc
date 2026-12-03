package com.kraft.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kraft.calculator.data.AppSettings
import com.kraft.calculator.data.SettingsRepository
import com.kraft.calculator.presentation.CalculatorScreen
import com.kraft.calculator.ui.theme.KraftTheme
import com.kraft.calculator.ui.theme.KraftThemeColors
import com.kraft.calculator.ui.theme.ThemeColors
import com.kraft.calculator.ui.theme.fromTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settingsRepository = SettingsRepository(this)
        setContent {
            val settings by settingsRepository.settings.collectAsState(initial = AppSettings())
            val systemDark = isSystemInDarkTheme()
            val colors: ThemeColors = KraftThemeColors.light.fromTheme(settings.theme, systemDark)
            val darkChrome = colors == KraftThemeColors.dark || colors == KraftThemeColors.amoledGrey

            LaunchedEffect(darkChrome) {
                WindowCompat.getInsetsController(window, window.decorView)?.apply {
                    isAppearanceLightStatusBars = !darkChrome
                    isAppearanceLightNavigationBars = !darkChrome
                }
            }

            KraftTheme(colors = colors) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val viewModel: com.kraft.calculator.presentation.CalculatorViewModel = viewModel()
                    CalculatorScreen(viewModel = viewModel)
                }
            }
        }
    }
}
