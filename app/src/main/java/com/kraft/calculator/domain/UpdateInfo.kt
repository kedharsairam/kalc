package com.kraft.calculator.domain

/** Details of a newer GitHub release. */
data class AppUpdateInfo(
    val tag: String,
    val version: String,
    val apkUrl: String,
    val notes: String,
    val checksum: String = "",
)

/**
 * Numeric comparison of dotted versions. A prerelease ranks below the plain release with
 * the same numbers. Returns a positive value when [a] is newer than [b].
 */
fun compareVersions(a: String, b: String): Int {
    fun parse(v: String): Pair<List<Int>, String?> {
        val s = v.trim().removePrefix("v").removePrefix("V").substringBefore("+")
        val parts = s.split("-", limit = 2)
        val nums = parts[0].split(".").map { it.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 0 }
        return nums to parts.getOrNull(1)?.takeIf { it.isNotBlank() }
    }
    val (pa, preA) = parse(a)
    val (pb, preB) = parse(b)
    for (i in 0 until maxOf(pa.size, pb.size)) {
        val va = if (i < pa.size) pa[i] else 0
        val vb = if (i < pb.size) pb[i] else 0
        if (va != vb) return va - vb
    }
    return when {
        preA == null && preB == null -> 0
        preA == null -> 1
        preB == null -> -1
        else -> preA.compareTo(preB)
    }
}

/** Hash for [apkName] from a SHA256SUMS.txt body. */
fun parseChecksum(sums: String, apkName: String): String = sums.lineSequence()
    .firstOrNull { it.contains(apkName, ignoreCase = true) }
    ?.substringBefore(" ")
    ?.trim()
    .orEmpty()

/** Distinct outcomes, so "no newer release" and "broken release" never read the same. */
sealed interface UpdateCheckResult {
    data object NoUpdate : UpdateCheckResult
    data object NoAsset : UpdateCheckResult
    data class Available(val info: AppUpdateInfo) : UpdateCheckResult
    data class Failure(val kind: Kind) : UpdateCheckResult {
        enum class Kind { OFFLINE, RATE_LIMITED, SERVER, MALFORMED }
    }
}
