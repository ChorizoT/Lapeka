package fr.birdywood.lapeka

import fr.birdywood.lapeka.utils.ReportSanitizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ReportSanitizerTest {

    @Test
    fun sanitizeManifestUrlForReport_stripsCredentialsQueryAndFragment() {
        val raw = "https://admin:s3cr3t@private.example.com:8443/v2/manifest.json?token=tok_123&api_key=xyz#frag"
        val sanitized = ReportSanitizer.sanitizeManifestUrlForReport(raw)

        assertEquals("https://private.example.com:8443/v2/manifest.json", sanitized)
        assertFalse(sanitized.contains("admin"))
        assertFalse(sanitized.contains("s3cr3t"))
        assertFalse(sanitized.contains("tok_123"))
        assertFalse(sanitized.contains("api_key"))
        assertFalse(sanitized.contains("frag"))
    }

    @Test
    fun sanitizeManifestUrlForReport_dropsDefaultPort() {
        val raw = "https://lapeka.labs.birdywood.fr:443/data?secret=abc"
        assertEquals(
            "https://lapeka.labs.birdywood.fr/data",
            ReportSanitizer.sanitizeManifestUrlForReport(raw)
        )
    }

    @Test
    fun sourceId_isStableAndDoesNotLeakSecret() {
        val raw = "https://user:pass@internal.local/manifest?token=supersecret"
        val id1 = ReportSanitizer.sourceId(raw)
        val id2 = ReportSanitizer.sourceId(raw)

        assertEquals(id1, id2)
        assertEquals(16, id1.length)
        assertFalse(id1.contains("internal"))
        assertFalse(id1.contains("supersecret"))
    }
}