package com.kraft.calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.appStateDataStore: DataStore<Preferences> by preferencesDataStore(name = "kalc_app_state")

/** The small slice of UI state that survives leaving a screen or killing the app. */
data class PersistedAppState(
    val expression: String = "",
    val result: String = "0",
    val mode: String = "BASIC",
    val angleMode: String = "DEGREE",
    val converterCategory: String = "LENGTH",
    val converterInput: String = "1",
    val converterFrom: Int = 0,
    val converterTo: Int = 1,
)

class AppStateRepository(private val context: Context) {

    private object Keys {
        val EXPRESSION = stringPreferencesKey("expression")
        val RESULT = stringPreferencesKey("result")
        val MODE = stringPreferencesKey("mode")
        val ANGLE = stringPreferencesKey("angle_mode")
        val CONVERTER_CATEGORY = stringPreferencesKey("converter_category")
        val CONVERTER_INPUT = stringPreferencesKey("converter_input")
        val CONVERTER_FROM = intPreferencesKey("converter_from")
        val CONVERTER_TO = intPreferencesKey("converter_to")
    }

    val state: Flow<PersistedAppState> = context.appStateDataStore.data.map { prefs ->
        PersistedAppState(
            expression = prefs[Keys.EXPRESSION] ?: "",
            result = prefs[Keys.RESULT] ?: "0",
            mode = prefs[Keys.MODE] ?: "BASIC",
            angleMode = prefs[Keys.ANGLE] ?: "DEGREE",
            converterCategory = prefs[Keys.CONVERTER_CATEGORY] ?: "LENGTH",
            converterInput = prefs[Keys.CONVERTER_INPUT] ?: "1",
            converterFrom = prefs[Keys.CONVERTER_FROM] ?: 0,
            converterTo = prefs[Keys.CONVERTER_TO] ?: 1,
        )
    }

    suspend fun save(state: PersistedAppState) {
        context.appStateDataStore.edit { prefs ->
            prefs[Keys.EXPRESSION] = state.expression
            prefs[Keys.RESULT] = state.result
            prefs[Keys.MODE] = state.mode
            prefs[Keys.ANGLE] = state.angleMode
            prefs[Keys.CONVERTER_CATEGORY] = state.converterCategory
            prefs[Keys.CONVERTER_INPUT] = state.converterInput
            prefs[Keys.CONVERTER_FROM] = state.converterFrom
            prefs[Keys.CONVERTER_TO] = state.converterTo
        }
    }
}
