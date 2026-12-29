package com.example.domain

/**
 * Extracts clean alphanumeric gift/promo codes from raw clipboard text.
 */
object CodeExtractor {
    private val labeledRegex = Regex(
        """(?i)(?:code|gift|claim|voucher|promo)\s*[:\-=>]\s*([A-Z0-9]{6,40})"""
    )
    private val tokenRegex = Regex("""\b[A-Za-z0-9]{8,40}\b""")
    private val ignoreWords = setOf(
        "TELEGRAM", "OFFICIAL", "CHANNEL", "SUBSCRIBE", "REGISTER",
        "WITHDRAW", "PASSWORD", "DOWNLOAD", "WELCOME", "COMMUNITY",
        "HTTPS", "HTTP"
    )

    fun extract(rawText: String, filterEnabled: Boolean): List<String> {
        val cleaned = rawText.trim()
        if (cleaned.isEmpty()) return emptyList()

        if (!filterEnabled) {
            val lines = cleaned.lines().map { it.trim() }.filter { it.isNotEmpty() }
            return if (lines.size > 1) lines.distinct().take(12) else listOf(cleaned.take(64))
        }

        val labeled = labeledRegex.findAll(cleaned)
            .map { it.groupValues[1].uppercase() }
            .toList()
        if (labeled.isNotEmpty()) {
            return labeled.distinct().take(12)
        }

        val tokens = tokenRegex.findAll(cleaned)
            .map { it.value.uppercase() }
            .filter { token ->
                token !in ignoreWords && token.any { it.isDigit() }
            }
            .distinct()
            .take(12)
            .toList()

        return if (tokens.isNotEmpty()) {
            tokens
        } else {
            val fallback = cleaned.replace(Regex("""[^A-Za-z0-9]"""), "").uppercase()
            if (fallback.length in 4..40) listOf(fallback) else emptyList()
        }
    }

    fun formatAmount(input: String): String {
        val numeric = input.replace(Regex("""[^0-9.]"""), "").toDoubleOrNull() ?: return "15.00"
        val clamped = numeric.coerceIn(0.0, 999999.99)
        return String.format(java.util.Locale.US, "%.2f", clamped)
    }

    fun isSafeWebUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.isEmpty() ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true) ||
            Regex("""^[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}(/.*)?$""").matches(trimmed)
    }
}
