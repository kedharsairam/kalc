package com.kraft.calculator.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/**
 * Live currency rates from the public @fawazahmed0/currency-api JSON endpoint
 * uses). Rates are relative to USD, fetched on demand and cached in memory for the session. No
 * personal data is sent; the request is a plain GET.
 */
object CurrencyRatesRepository {
    private const val ENDPOINT = "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/usd.json"
    private val json = Json { ignoreUnknownKeys = true }
    private val lock = Any()
    @Volatile private var cached: Map<String, Double>? = null
    @Volatile var lastFetchedAt: Long? = null
        private set

    suspend fun rates(endpoint: String = ENDPOINT): Map<String, Double> = withContext(Dispatchers.IO) {
        cached?.let { return@withContext it }
        val loaded = try {
            val conn = URL(endpoint).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val obj = json.parseToJsonElement(text).toString()
            // The payload is { "date": "...", "usd": { "eur": 0.9, ... } }
            val usd = Regex("\"usd\"\\s*:\\s*\\{([^}]*)\\}").find(obj)?.groupValues?.get(1).orEmpty()
            val map = Regex("\"([a-z0-9]+)\"\\s*:\\s*([0-9.eE+-]+)")
                .findAll(usd)
                .associate { it.groupValues[1] to it.groupValues[2].toDoubleOrNull() }
                .filterValues { it != null && it > 0.0 }
                .mapValues { it.value!! } + ("usd" to 1.0)
            map
        } catch (_: Exception) {
            emptyMap()
        }
        if (loaded.isNotEmpty()) {
            synchronized(lock) {
                cached = loaded
                lastFetchedAt = System.currentTimeMillis()
            }
        }
        loaded
    }

    /** Force a fresh fetch, bypassing the session cache. */
    suspend fun refresh(endpoint: String = ENDPOINT): Boolean {
        synchronized(lock) { cached = null }
        return rates(endpoint).isNotEmpty()
    }
}
