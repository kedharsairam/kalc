package com.kraft.calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.updateDataStore: DataStore<Preferences> by preferencesDataStore(name = "kalc_update")

private val TAG = stringPreferencesKey("tag")
private val APK_URL = stringPreferencesKey("apk_url")
private val NOTES = stringPreferencesKey("notes")
private val ETAG = stringPreferencesKey("etag")
private val CHECKSUM = stringPreferencesKey("checksum")

data class UpdateCache(
    val tag: String = "",
    val apkUrl: String = "",
    val notes: String = "",
    val etag: String = "",
    val checksum: String = "",
)

interface UpdateCacheStore {
    suspend fun read(): UpdateCache
    suspend fun write(cache: UpdateCache)
}

class DataStoreUpdateCacheStore(private val context: Context) : UpdateCacheStore {
    override suspend fun read(): UpdateCache {
        val p = context.updateDataStore.data.first()
        return UpdateCache(
            p[TAG].orEmpty(), p[APK_URL].orEmpty(), p[NOTES].orEmpty(),
            p[ETAG].orEmpty(), p[CHECKSUM].orEmpty(),
        )
    }

    override suspend fun write(cache: UpdateCache) {
        context.updateDataStore.edit { p ->
            p[TAG] = cache.tag
            p[APK_URL] = cache.apkUrl
            p[NOTES] = cache.notes
            p[ETAG] = cache.etag
            p[CHECKSUM] = cache.checksum
        }
    }
}
