package com.github.pploszczyca.expensetrackerv2.common_kotlin.currencyFormatter

import java.math.BigDecimal
import java.math.RoundingMode

class CurrencyFormatter {
    /**
     * Sanitizes raw user input into a natural decimal string with at most one `.` separator,
     * no redundant leading zeros, up to [MAX_INTEGER_DIGITS] integer digits, and up to
     * [MAX_FRACTIONAL_DIGITS] fractional digits.
     */
    fun sanitizeInput(raw: String): String {
        var seenDot = false
        val filtered = buildString(raw.length) {
            for (ch in raw) {
                val normalized = if (ch == ',') '.' else ch
                when {
                    normalized in '0'..'9' -> append(normalized)
                    normalized == '.' && !seenDot -> {
                        seenDot = true
                        append('.')
                    }
                }
            }
        }
        if (filtered.isEmpty()) return ""

        val dotIndex = filtered.indexOf('.')
        val hasDot = dotIndex >= 0
        val rawInt = if (hasDot) filtered.substring(0, dotIndex) else filtered
        val rawFrac = if (hasDot) filtered.substring(dotIndex + 1) else ""

        val normalizedInt = rawInt
            .trimStart('0')
            .ifEmpty { "0" }
            .take(MAX_INTEGER_DIGITS)

        if (!hasDot) return normalizedInt

        val normalizedFrac = rawFrac.take(MAX_FRACTIONAL_DIGITS)
        return "$normalizedInt.$normalizedFrac"
    }

    /**
     * Parses a decimal string (`.` or `,` separator) into a scale-2 [BigDecimal],
     * or returns `null` if [input] is blank or not a valid non-negative decimal.
     */
    fun parseOrNull(input: String): BigDecimal? {
        val normalized = input.trim().replace(',', '.')
        if (normalized.isEmpty() || !VALID_DECIMAL_REGEX.matches(normalized)) {
            return null
        }
        val clean = if (normalized.endsWith('.')) normalized.dropLast(1) else normalized
        return runCatching {
            BigDecimal(clean).setScale(MAX_FRACTIONAL_DIGITS, RoundingMode.HALF_UP)
        }.getOrNull()
    }

    /**
     * Formats [amount] as a scale-2 [BigDecimal], returning `0.00` for invalid or empty inputs.
     */
    fun format(amount: String): BigDecimal =
        parseOrNull(amount) ?: BigDecimal.ZERO.setScale(MAX_FRACTIONAL_DIGITS, RoundingMode.HALF_UP)

    companion object {
        const val MAX_INTEGER_DIGITS = 9
        const val MAX_FRACTIONAL_DIGITS = 2
        private val VALID_DECIMAL_REGEX = Regex("^\\d+(\\.\\d*)?$|^\\.\\d+$")
    }
}