package com.kraft.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kraft.calculator.presentation.CalculatorViewModel
import com.kraft.calculator.presentation.CalculatorScreen
import com.kraft.calculator.ui.theme.KraftTheme
import com.kraft.calculator.ui.theme.KraftThemeColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Appearance always follows the system. Persisted AppTheme values are
            // left untouched for data compatibility, but no in-app picker sets them.
            val systemDark = isSystemInDarkTheme()
            val colors = if (systemDark) KraftThemeColors.dark else KraftThemeColors.light

            LaunchedEffect(systemDark) {
                WindowCompat.getInsetsController(window, window.decorView)?.apply {
                    isAppearanceLightStatusBars = !systemDark
                    isAppearanceLightNavigationBars = !systemDark
                }
            }

            KraftTheme(colors = colors) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = colors.background,
                ) {
                    val viewModel: CalculatorViewModel = viewModel()
                    CalculatorScreen(viewModel = viewModel)
                }
            }
        }
    }
}
