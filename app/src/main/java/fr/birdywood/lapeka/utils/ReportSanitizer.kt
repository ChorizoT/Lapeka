package fr.birdywood.lapeka.utils

import android.net.Uri
import java.net.URI
import java.security.MessageDigest

object ReportSanitizer {

    /**
     * Strict sanitizer for external report payloads and logs.
     * Drops userinfo (user:pass@), query parameters, and #fragments.
     * Returns only scheme://host[:port]/path (or "[invalid-url]").
     */
    fun sanitizeManifestUrlForReport(rawUrl: String): String {
        return try {
            val trimmed = rawUrl.trim()
            if (trimmed.isEmpty()) return "[empty]"

            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase() ?: return "[invalid-url]"
            val host = uri.host?.lowercase() ?: return "[invalid-url]"

            val defaultPort = when (scheme) {
                "http" -> 80
                "https" -> 443
                else -> -1
            }
            val portPart = if (uri.port != -1 && uri.port != defaultPort) ":${uri.port}" else ""
            val path = uri.rawPath?.takeIf { it.isNotEmpty() } ?: ""

            "$scheme://$host$portPart$path"
        } catch (_: Exception) {
            "[invalid-url]"
        }
    }

    /**
     * Stable, non-reversible source identifier for correlation without
     * disclosing private hostnames, paths, or tokens.
     */
    fun sourceId(rawUrl: String): String {
        val canonical = rawUrl.trim()
        if (canonical.isEmpty()) return "unknown"
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(canonical.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(16)
    }
}