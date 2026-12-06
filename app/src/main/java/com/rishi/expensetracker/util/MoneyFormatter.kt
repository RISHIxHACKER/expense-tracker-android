package com.rishi.expensetracker.util

import kotlin.math.abs

object MoneyFormatter {

    // Max ₹99,99,99,999.99 (prevents Long arithmetic overflow when summing many expenses)
    const val MAX_AMOUNT_PAISE: Long = 99_99_99_999_99L

    /**
     * Formats an amount stored in smallest currency units (paise/cents) using Indian digit grouping.
     * Example: 12345600L with "₹" -> "₹1,23,456.00"
     */
    fun formatPaise(
        amountPaise: Long,
        currencySymbol: String = "₹",
        showDecimals: Boolean = true
    ): String {
        val isNegative = amountPaise < 0L
        val absolutePaise = if (amountPaise == Long.MIN_VALUE) Long.MAX_VALUE else abs(amountPaise)
        val wholePart = absolutePaise / 100L
        val decimalPart = absolutePaise % 100L

        val groupedWhole = formatIndianInteger(wholePart)
        val prefix = if (isNegative) "-$currencySymbol" else currencySymbol

        return if (showDecimals) {
            val decimals = decimalPart.toString().padStart(2, '0')
            "$prefix$groupedWhole.$decimals"
        } else {
            "$prefix$groupedWhole"
        }
    }

    /**
     * Formats a compact label for chart axes (e.g. ₹1.2k, ₹4.5L, ₹250).
     */
    fun formatCompactPaise(
        amountPaise: Long,
        currencySymbol: String = "₹"
    ): String {
        val rupees = abs(amountPaise) / 100.0
        val sign = if (amountPaise < 0) "-" else ""
        return when {
            rupees >= 10_000_000.0 -> "${sign}${currencySymbol}${trimZero(rupees / 10_000_000.0)}Cr"
            rupees >= 100_000.0 -> "${sign}${currencySymbol}${trimZero(rupees / 100_000.0)}L"
            rupees >= 1_000.0 -> "${sign}${currencySymbol}${trimZero(rupees / 1_000.0)}k"
            else -> "${sign}${currencySymbol}${rupees.toLong()}"
        }
    }

    /**
     * Formats live keypad string input (e.g. "123456.5") with Indian grouping while preserving
     * trailing decimal points and partial fractional digits during editing.
     */
    fun formatKeypadDisplay(rawInput: String, currencySymbol: String = "₹"): String {
        if (rawInput.isEmpty()) return "${currencySymbol}0"
        val parts = rawInput.split(".")
        val integerRaw = parts[0].ifEmpty { "0" }
        val integerValue = integerRaw.toLongOrNull() ?: 0L
        val groupedInt = formatIndianInteger(integerValue)
        return if (parts.size > 1) {
            "$currencySymbol$groupedInt.${parts[1]}"
        } else {
            "$currencySymbol$groupedInt"
        }
    }

    /**
     * Parses a decimal string (e.g. "1250.50") strictly into Long paise without floating point inaccuracy.
     * Returns null if invalid or exceeds [MAX_AMOUNT_PAISE].
     */
    fun parseInputToPaise(rawInput: String): Long? {
        val cleaned = rawInput.trim().replace(",", "")
        if (cleaned.isEmpty() || cleaned == ".") return 0L
        if (!cleaned.matches(Regex("^\\d*(\\.\\d{0,2})?$"))) return null

        val parts = cleaned.split(".")
        val wholeStr = parts[0].ifEmpty { "0" }
        val fracStr = if (parts.size > 1) parts[1].padEnd(2, '0') else "00"

        val whole = wholeStr.toLongOrNull() ?: return null
        val frac = fracStr.toLongOrNull() ?: return null
        if (whole > MAX_AMOUNT_PAISE / 100L) return null

        val total = whole * 100L + frac
        return if (total > MAX_AMOUNT_PAISE) null else total
    }

    /**
     * Converts stored paise back into a clean editable keypad string (e.g. 125000L -> "1250", 125050L -> "1250.50").
     */
    fun paiseToRawInput(amountPaise: Long): String {
        if (amountPaise <= 0L) return ""
        val whole = amountPaise / 100L
        val frac = amountPaise % 100L
        return if (frac == 0L) {
            whole.toString()
        } else {
            "$whole.${frac.toString().padStart(2, '0')}"
        }
    }

    fun formatIndianInteger(value: Long): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits

        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val groupedRemaining = StringBuilder()

        var index = remaining.length
        while (index > 2) {
            groupedRemaining.insert(0, ",${remaining.substring(index - 2, index)}")
            index -= 2
        }
        groupedRemaining.insert(0, remaining.substring(0, index))
        return "$groupedRemaining,$lastThree"
    }

    private fun trimZero(value: Double): String {
        val rounded = ((value * 10.0).toLong()) / 10.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.1f", rounded)
        }
    }
}
