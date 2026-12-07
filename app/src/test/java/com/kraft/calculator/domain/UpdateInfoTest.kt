package com.kraft.calculator.domain

import org.junit.Assert.*
import org.junit.Test

class UpdateInfoTest {
    @Test fun versionsCompareNumerically() {
        assertTrue(compareVersions("2.5.0", "2.4.0") > 0)
        assertTrue(compareVersions("2.10.0", "2.9.9") > 0)
        assertTrue(compareVersions("3.0", "2.9.9") > 0)
        assertEquals(0, compareVersions("v2.5.0", "2.5.0"))
    }

    @Test fun prereleaseRanksBelowPlainRelease() {
        assertTrue(compareVersions("2.5.0-rc1", "2.5.0") < 0)
        assertTrue(compareVersions("2.5.1", "2.5.0-rc1") > 0)
    }

    @Test fun checksumIsReadFromSumsFile() {
        val sums = "abc123  Kalc-2.5.0.apk\ndef456  SHA256SUMS.txt"
        assertEquals("abc123", parseChecksum(sums, "Kalc-2.5.0.apk"))
        assertEquals("", parseChecksum(sums, "missing.apk"))
    }
}
