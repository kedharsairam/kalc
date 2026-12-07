package com.kraft.calculator

import android.os.Bundle
import android.os.Build
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import com.kraft.calculator.presentation.CalculatorViewModel
import com.kraft.calculator.presentation.CalculatorScreen
import com.kraft.calculator.data.AppSettings
import com.kraft.calculator.ui.theme.fromTheme
import com.kraft.calculator.ui.theme.KraftTheme
import com.kraft.calculator.ui.theme.KraftThemeColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        val viewModel = ViewModelProvider(this)[CalculatorViewModel::class.java]
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        splashScreen.setKeepOnScreenCondition { !viewModel.ready.value }
        setContent {
            val settings by viewModel.settings.collectAsState(initial = AppSettings())
            val context = LocalContext.current
            val systemDark = isSystemInDarkTheme()
            val themed = KraftThemeColors.light.fromTheme(settings.theme, systemDark)
            val colors = when {
                settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    val scheme = if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                    val accent = scheme.primary
                    themed.copy(
                        accentOrange = accent,
                        accentEquals = accent,
                        accentBlue = accent,
                        onAccent = scheme.onPrimary,
                    )
                }
                else -> themed
            }
            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }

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
                    CalculatorScreen(viewModel = viewModel)
                }
            }
        }
    }
}
