package com.kraft.calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "kalc_settings")

enum class AppTheme { SYSTEM, LIGHT, DARK, AMOLED }

data class AppSettings(
    val vibrationEnabled: Boolean = true,
    val theme: AppTheme = AppTheme.SYSTEM,
    val decimalPrecision: Int = 10,
    val historySize: Int = 50,
    val defaultMode: String = "BASIC",
    val defaultAngle: String = "DEGREE",
    val digitGrouping: Boolean = true,
    val decimalSeparator: String = ".",
    val groupingSeparator: String = ",",
    val middleZero: Boolean = true,
    val acButton: Boolean = true,
    val outputFormat: String = "NORMAL",
    val startingScreen: String = "CALCULATOR",
    val keepScreenOn: Boolean = false,
    val fractionalOutput: Boolean = false,
    val unitSorting: String = "DEFAULT",
    val favoritesOnly: Boolean = false,
    val hiddenCategories: String = "",
    val favoriteUnits: String = "",
    val dynamicColor: Boolean = false,
    val partialHistoryView: Boolean = false,
    val steppedHistoryView: Boolean = false,
    val historyViewButton: Boolean = true,
    val currencyApiUrl: String = "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json",
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val THEME = stringPreferencesKey("app_theme")
        val PRECISION = intPreferencesKey("decimal_precision")
        val HISTORY_SIZE = intPreferencesKey("history_size")
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
        val DEFAULT_ANGLE = stringPreferencesKey("default_angle")
        val DIGIT_GROUPING = booleanPreferencesKey("digit_grouping")
        val CURRENCY_API_URL = stringPreferencesKey("currency_api_url")
        val PARTIAL_HISTORY = booleanPreferencesKey("partial_history")
        val STEPPED_HISTORY = booleanPreferencesKey("stepped_history")
        val HISTORY_BUTTON = booleanPreferencesKey("history_button")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val HIDDEN_CATEGORIES = stringPreferencesKey("hidden_categories")
        val FAVORITE_UNITS = stringPreferencesKey("favorite_units")
        val UNIT_SORTING = stringPreferencesKey("unit_sorting")
        val FAVORITES_ONLY = booleanPreferencesKey("favorites_only")
        val FRACTIONAL_OUTPUT = booleanPreferencesKey("fractional_output")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val STARTING_SCREEN = stringPreferencesKey("starting_screen")
        val OUTPUT_FORMAT = stringPreferencesKey("output_format")
        val AC_BUTTON = booleanPreferencesKey("ac_button")
        val MIDDLE_ZERO = booleanPreferencesKey("middle_zero")
        val GROUPING_SEPARATOR = stringPreferencesKey("grouping_separator")
        val DECIMAL_SEPARATOR = stringPreferencesKey("decimal_separator")

    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            theme = try {
                AppTheme.valueOf(prefs[Keys.THEME] ?: AppTheme.SYSTEM.name)
            } catch (_: Exception) {
                AppTheme.SYSTEM
            },
            decimalPrecision = (prefs[Keys.PRECISION] ?: 10).coerceIn(2, 15),
            historySize = (prefs[Keys.HISTORY_SIZE] ?: 50).coerceIn(0, 500),
            defaultMode = prefs[Keys.DEFAULT_MODE] ?: "BASIC",
            defaultAngle = prefs[Keys.DEFAULT_ANGLE] ?: "DEGREE",
            digitGrouping = prefs[Keys.DIGIT_GROUPING] ?: true,
            decimalSeparator = prefs[Keys.DECIMAL_SEPARATOR] ?: ".",
            groupingSeparator = prefs[Keys.GROUPING_SEPARATOR] ?: ",",
            middleZero = prefs[Keys.MIDDLE_ZERO] ?: true,
            acButton = prefs[Keys.AC_BUTTON] ?: true,
            outputFormat = prefs[Keys.OUTPUT_FORMAT] ?: "NORMAL",
            startingScreen = prefs[Keys.STARTING_SCREEN] ?: "CALCULATOR",
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            fractionalOutput = prefs[Keys.FRACTIONAL_OUTPUT] ?: false,
            unitSorting = prefs[Keys.UNIT_SORTING] ?: "DEFAULT",
            favoritesOnly = prefs[Keys.FAVORITES_ONLY] ?: false,
            hiddenCategories = prefs[Keys.HIDDEN_CATEGORIES] ?: "",
            favoriteUnits = prefs[Keys.FAVORITE_UNITS] ?: "",
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            partialHistoryView = prefs[Keys.PARTIAL_HISTORY] ?: false,
            steppedHistoryView = prefs[Keys.STEPPED_HISTORY] ?: false,
            historyViewButton = prefs[Keys.HISTORY_BUTTON] ?: true,
            currencyApiUrl = prefs[Keys.CURRENCY_API_URL] ?: "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json",
        )
    }

    suspend fun setVibration(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.VIBRATION] = enabled }
    }

    suspend fun setTheme(theme: AppTheme) {
        context.settingsDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setPrecision(precision: Int) {
        context.settingsDataStore.edit { it[Keys.PRECISION] = precision.coerceIn(2, 15) }
    }

    suspend fun setDefaultMode(mode: String) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_MODE] = mode }
    }

    suspend fun setDefaultAngle(angle: String) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_ANGLE] = angle }
    }

    suspend fun setDecimalSeparator(value: String) {
        context.settingsDataStore.edit { it[Keys.DECIMAL_SEPARATOR] = value }
    }

    suspend fun setGroupingSeparator(value: String) {
        context.settingsDataStore.edit { it[Keys.GROUPING_SEPARATOR] = value }
    }

    suspend fun setMiddleZero(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.MIDDLE_ZERO] = value }
    }

    suspend fun setAcButton(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.AC_BUTTON] = value }
    }

    suspend fun setOutputFormat(value: String) {
        context.settingsDataStore.edit { it[Keys.OUTPUT_FORMAT] = value }
    }

    suspend fun setStartingScreen(value: String) {
        context.settingsDataStore.edit { it[Keys.STARTING_SCREEN] = value }
    }

    suspend fun setKeepScreenOn(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.KEEP_SCREEN_ON] = value }
    }

    suspend fun setFractionalOutput(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.FRACTIONAL_OUTPUT] = value }
    }

    suspend fun setUnitSorting(value: String) {
        context.settingsDataStore.edit { it[Keys.UNIT_SORTING] = value }
    }

    suspend fun setFavoritesOnly(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.FAVORITES_ONLY] = value }
    }

    suspend fun setHiddenCategories(value: String) {
        context.settingsDataStore.edit { it[Keys.HIDDEN_CATEGORIES] = value }
    }

    suspend fun setFavoriteUnits(value: String) {
        context.settingsDataStore.edit { it[Keys.FAVORITE_UNITS] = value }
    }

    suspend fun setDynamicColor(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.DYNAMIC_COLOR] = value }
    }

    suspend fun setPartialHistoryView(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.PARTIAL_HISTORY] = value }
    }

    suspend fun setSteppedHistoryView(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.STEPPED_HISTORY] = value }
    }

    suspend fun setHistoryViewButton(value: Boolean) {
        context.settingsDataStore.edit { it[Keys.HISTORY_BUTTON] = value }
    }

    suspend fun setCurrencyApiUrl(value: String) {
        context.settingsDataStore.edit { it[Keys.CURRENCY_API_URL] = value }
    }

    suspend fun setDigitGrouping(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DIGIT_GROUPING] = enabled }
    }

    suspend fun reset() {
        context.settingsDataStore.edit { it.clear() }
    }

    suspend fun setHistorySize(size: Int) {
        context.settingsDataStore.edit { it[Keys.HISTORY_SIZE] = size.coerceIn(0, 500) }
    }
}
