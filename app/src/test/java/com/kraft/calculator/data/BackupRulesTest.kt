package com.kraft.calculator.data

import org.junit.Assert.assertTrue
import org.junit.Test

/** The rules must cover the artifacts DataStore and Room actually write. */
class BackupRulesTest {
    private fun containsAll(text: String) {
        listOf(
            "kalc_history.db", "kalc_history.db-wal", "kalc_history.db-shm",
            "kalc_settings.preferences_pb", "kalc_app_state.preferences_pb"
        ).forEach { assertTrue("missing $it", text.contains(it)) }
    }

    @Test fun fullBackupRulesExcludeEveryArtifact() {
        containsAll(java.io.File("src/main/res/xml/backup_rules.xml").readText())
    }

    @Test fun dataExtractionRulesExcludeEveryArtifactInBothSections() {
        val text = java.io.File("src/main/res/xml/data_extraction_rules.xml").readText()
        val cloud = text.substringAfter("<cloud-backup>").substringBefore("</cloud-backup>")
        val device = text.substringAfter("<device-transfer>").substringBefore("</device-transfer>")
        containsAll(cloud); containsAll(device)
    }
}
