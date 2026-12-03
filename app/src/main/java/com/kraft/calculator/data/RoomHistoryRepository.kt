package com.kraft.calculator.data

import android.content.Context
import com.kraft.calculator.domain.CalculationEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Room-backed history with encrypted fields, a size cap, and one-time legacy migration. */
class RoomHistoryRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db = HistoryDatabase.get(appContext)
    private val dao = db.historyDao()
    private val legacy = HistoryRepository(appContext)
    private val crypto by lazy { HistoryCrypto(appContext) }
    private val migrationMutex = Mutex()

    @Volatile
    private var migrated = false

    fun observe(limit: Int): Flow<List<CalculationEntry>> = dao.observe(limit).map { entities ->
        entities.map { it.toEntry() }
    }

    suspend fun loadHistory(limit: Int = 100): List<CalculationEntry> {
        migrateIfNeeded(limit)
        return dao.getRecent(limit).map { it.toEntry() }
    }

    suspend fun saveEntry(expression: String, result: String, maxSize: Int = 100) {
        // 0 is a real setting: keep no history at all, and write nothing new.
        if (maxSize <= 0) {
            dao.clearAll()
            return
        }
        migrateIfNeeded(maxSize)
        dao.insert(
            HistoryEntity(
                expression = crypto.encrypt(expression),
                result = crypto.encrypt(result),
            )
        )
        dao.trimTo(maxSize)
    }

    suspend fun deleteByExpression(expression: String, timestamp: Long) {
        val match = dao.getRecent(500).firstOrNull {
            it.toEntry().expression == expression && it.timestamp == timestamp
        }
        match?.let { dao.deleteById(it.id) }
    }

    suspend fun clearAll() = dao.clearAll()

    private fun HistoryEntity.toEntry() = CalculationEntry(
        crypto.decrypt(expression),
        crypto.decrypt(result),
        timestamp,
    )

    private suspend fun migrateIfNeeded(limit: Int) {
        if (migrated) return
        migrationMutex.withLock {
            if (migrated) return
            if (dao.count() == 0) {
                val entries = legacy.loadHistory()
                val toKeep = if (limit > 0) entries.take(limit) else entries
                toKeep.forEach { entry ->
                    dao.insert(
                        HistoryEntity(
                            expression = crypto.encrypt(entry.expression),
                            result = crypto.encrypt(entry.result),
                            timestamp = entry.timestamp,
                        )
                    )
                }
                if (toKeep.isNotEmpty()) legacy.clearHistory()
            }
            reencryptLegacyRows()
            migrated = true
        }
    }

    /** Older rows may carry a `plain:` marker. Rewrite them once, fail closed on crypto errors. */
    private suspend fun reencryptLegacyRows() {
        dao.getRecent(500).forEach { entity ->
            val expression = if (crypto.isLegacyPlaintext(entity.expression))
                crypto.encrypt(crypto.decrypt(entity.expression)) else entity.expression
            val result = if (crypto.isLegacyPlaintext(entity.result))
                crypto.encrypt(crypto.decrypt(entity.result)) else entity.result
            if (expression != entity.expression || result != entity.result) {
                dao.update(entity.copy(expression = expression, result = result))
            }
        }
    }
}
