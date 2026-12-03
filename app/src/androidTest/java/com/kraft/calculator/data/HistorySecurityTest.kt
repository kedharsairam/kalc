package com.kraft.calculator.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class HistorySecurityTest {
    @Test fun cryptoUsesKeystoreIvAndRoundTrips() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val crypto = HistoryCrypto(ctx)
        val first = crypto.encrypt("secret expression")
        val second = crypto.encrypt("secret expression")
        assertFalse(first.startsWith("plain:"))
        assertNotEquals(first, second)
        assertEquals("secret expression", crypto.decrypt(first))
    }

    @Test fun savedHistoryContainsNoPlaintext() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val repo = RoomHistoryRepository(ctx)
        repo.clearAll()
        repo.saveEntry("98765+43210", "141975", 10)
        val dir = File(ctx.applicationContext.dataDir, "databases")
        val files = dir.listFiles().orEmpty()
        assertTrue("database files exist", files.isNotEmpty())
        files.forEach { file ->
            val bytes = file.readBytes()
            assertFalse("plaintext in ${file.name}",
                String(bytes, Charsets.ISO_8859_1).contains("98765+43210"))
        }
        repo.clearAll()
    }
}
