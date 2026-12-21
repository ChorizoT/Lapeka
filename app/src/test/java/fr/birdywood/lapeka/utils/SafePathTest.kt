package fr.birdywood.lapeka.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class SafePathTest {

    @Test
    fun sanitizeFileName_allowsNormalFileName() {
        // Valid file names should be returned unchanged (aside from trimming)
        assertEquals("app.apk", SafePath.sanitize("app.apk"))
        assertEquals("my-app_v2.1.apk", SafePath.sanitize("  my-app_v2.1.apk  "))
    }

    @Test
    fun sanitizeFileName_stripsUnixPathTraversal() {
        // Unix-style directories and "../" sequences should be stripped
        assertEquals("x", SafePath.sanitize("/../../files/x"))
        assertEquals("passwd", SafePath.sanitize("../../etc/passwd"))
        assertEquals("file.json", SafePath.sanitize("dir/sub/file.json"))
    }

    @Test
    fun sanitizeFileName_stripsWindowsPathTraversal() {
        // Windows-style backslashes and drive prefixes should be stripped
        assertEquals("config.json", SafePath.sanitize("..\\..\\secret\\config.json"))
        assertEquals("x", SafePath.sanitize("C:\\Users\\admin\\x"))
    }

    @Test
    fun sanitizeFileName_stripsNullBytes() {
        // Null bytes should be removed to prevent truncation tricks
        assertEquals("report.json.txt", SafePath.sanitize("report.json\u0000.txt"))
    }

    @Test
    fun sanitizeFileName_returnsEmptyForBlankAndDotInputs() {
        // Blank strings, trailing slashes, and dot segments should return ""
        assertEquals("", SafePath.sanitize(""))
        assertEquals("", SafePath.sanitize("   "))
        assertEquals("", SafePath.sanitize("."))
        assertEquals("", SafePath.sanitize(".."))
        assertEquals("", SafePath.sanitize("../../"))
        assertEquals("", SafePath.sanitize("///"))
        assertEquals("", SafePath.sanitize("\\\\\\"))
        assertEquals("", SafePath.sanitize("dir/.."))
        assertEquals("", SafePath.sanitize("dir/."))
    }
}