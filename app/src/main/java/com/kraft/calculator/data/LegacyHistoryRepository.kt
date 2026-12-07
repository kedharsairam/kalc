package com.kraft.calculator.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.kraft.calculator.domain.CalculationEntry

class HistoryRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadHistory(): List<CalculationEntry> {
        val allKeys = prefs.getString(KEYS_KEY, null) ?: return emptyList()
        val entries = mutableListOf<CalculationEntry>()
        for (key in allKeys.split(SEPARATOR)) {
            val json = prefs.getString(key, null) ?: continue
            try {
                entries.add(CalculationEntry.fromJson(json))
            } catch (_: Exception) { /* skip corrupt entries */ }
        }
        return entries
    }

    fun saveHistory(entries: List<CalculationEntry>) {
        val keys = entries.map { "entry_${it.timestamp}" }
        prefs.edit {
            prefs.getString(KEYS_KEY, null)?.split(SEPARATOR)?.forEach { remove(it) }
            keys.forEachIndexed { index, key -> putString(key, entries[index].toJson()) }
            putString(KEYS_KEY, keys.joinToString(SEPARATOR))
        }
    }

    fun clearHistory() {
        val keys = prefs.getString(KEYS_KEY, null)
        if (keys != null) {
            prefs.edit {
                keys.split(SEPARATOR).forEach { remove(it) }
                remove(KEYS_KEY)
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "calculator_history"
        private const val KEYS_KEY = "entry_keys"
        private const val SEPARATOR = ","
    }
}
