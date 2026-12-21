package fr.birdywood.lapeka.utils

object SafePath {

    /**
     * Returns only the safe file name from a raw input string.
     * Strips null bytes and path separators (/ and \), and returns "" for ".", "..", or blank values.
     */
    fun sanitize(userInput: String): String {
        // Remove null bytes and trim surrounding whitespace
        val cleanInput = userInput.replace("\u0000", "").trim()
        if (cleanInput.isEmpty()) return ""

        // Keep only the final segment after Unix or Windows separators
        val fileName = cleanInput
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .trim()

        // Return empty string for invalid or relative directory references
        if (fileName.isEmpty() || fileName == "." || fileName == "..") {
            return ""
        }

        return fileName
    }
}