package com.kraft.calculator.data

import com.kraft.calculator.BuildConfig
import com.kraft.calculator.domain.AppUpdateInfo
import com.kraft.calculator.domain.UpdateCheckResult
import com.kraft.calculator.domain.compareVersions
import com.kraft.calculator.domain.parseChecksum
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

@Serializable
private data class GithubAsset(
    @SerialName("name") val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
)

@Serializable
private data class GithubRelease(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("body") val body: String = "",
    @SerialName("assets") val assets: List<GithubAsset> = emptyList(),
)

/** Manual check against the public Releases API. No token, no background polling. */
class UpdateRepository(private val cache: UpdateCacheStore) {
    private val json = Json { ignoreUnknownKeys = true }
    private val endpoint = "https://api.github.com/repos/kedharsairam/kalc/releases/latest"

    suspend fun latestRelease(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cached = cache.read()
        try {
            val conn = URL(endpoint).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("User-Agent", "Kalc")
            if (!cached.etag.isBlank()) conn.setRequestProperty("If-None-Match", cached.etag)
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            val code = conn.responseCode
            if (code == 304 && cached.tag.isNotBlank()) {
                conn.disconnect()
                return@withContext evaluate(cached)
            }
            if (code == 403 || code == 429) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.RATE_LIMITED)
            }
            if (code !in 200..299) {
                conn.disconnect()
                return@withContext UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.SERVER)
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val etag = conn.getHeaderField("ETag").orEmpty()
            conn.disconnect()
            val release = try {
                json.decodeFromString<GithubRelease>(body)
            } catch (_: Exception) {
                return@withContext UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.MALFORMED)
            }
            val tag = release.tagName.trim()
            if (tag.isEmpty()) {
                return@withContext UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.MALFORMED)
            }
            val expected = "Kalc-${tag.removePrefix("v").removePrefix("V")}.apk"
            val candidates = release.assets.filter {
                (it.name.equals(expected, ignoreCase = true) || it.name.equals("app-release.apk", ignoreCase = true)) &&
                    it.browserDownloadUrl.startsWith("https://github.com/")
            }
            val apk = candidates.firstOrNull { it.name.equals(expected, ignoreCase = true) }
                ?: candidates.firstOrNull()
                ?: return@withContext UpdateCheckResult.NoAsset
            val checksum = release.assets.firstOrNull {
                it.name.equals("SHA256SUMS.txt", ignoreCase = true)
            }?.let { sums ->
                runCatching {
                    parseChecksum(
                        URL(sums.browserDownloadUrl).openStream().bufferedReader().use { it.readText() },
                        apk.name,
                    )
                }.getOrDefault("")
            }.orEmpty()
            val info = AppUpdateInfo(tag, tag.removePrefix("v").removePrefix("V"),
                apk.browserDownloadUrl, release.body, checksum)
            cache.write(UpdateCache(tag, info.apkUrl, info.notes, etag, checksum))
            evaluate(info)
        } catch (_: UnknownHostException) {
            UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.OFFLINE)
        } catch (_: SocketTimeoutException) {
            UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.OFFLINE)
        } catch (_: IOException) {
            UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.OFFLINE)
        } catch (_: Exception) {
            UpdateCheckResult.Failure(UpdateCheckResult.Failure.Kind.MALFORMED)
        }
    }

    private fun evaluate(cached: UpdateCache): UpdateCheckResult = evaluate(
        AppUpdateInfo(cached.tag, cached.tag.removePrefix("v").removePrefix("V"),
            cached.apkUrl, cached.notes, cached.checksum),
    )

    private fun evaluate(info: AppUpdateInfo): UpdateCheckResult =
        if (compareVersions(info.tag, BuildConfig.VERSION_NAME) > 0) {
            UpdateCheckResult.Available(info)
        } else UpdateCheckResult.NoUpdate
}
