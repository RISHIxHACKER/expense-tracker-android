package com.rishi.expensetracker.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatterTest {

    @Test
    fun `formats zero and small rupee amounts accurately`() {
        assertEquals("₹0.00", MoneyFormatter.formatPaise(0L))
        assertEquals("₹9.05", MoneyFormatter.formatPaise(905L))
        assertEquals("₹999.99", MoneyFormatter.formatPaise(99_999L))
    }

    @Test
    fun `formats Indian digit grouping across thousands lakhs and crores`() {
        assertEquals("₹1,000.00", MoneyFormatter.formatPaise(1_000_00L))
        assertEquals("₹12,345.67", MoneyFormatter.formatPaise(12_345_67L))
        assertEquals("₹1,23,456.00", MoneyFormatter.formatPaise(1_23_456_00L))
        assertEquals("₹12,34,56,789.50", MoneyFormatter.formatPaise(12_34_56_789_50L))
    }

    @Test
    fun `formats negative values and custom currency symbols`() {
        assertEquals("-₹450.25", MoneyFormatter.formatPaise(-450_25L))
        assertEquals("$1,23,456.00", MoneyFormatter.formatPaise(1_23_456_00L, currencySymbol = "$"))
        assertEquals("₹1,23,456", MoneyFormatter.formatPaise(1_23_456_99L, showDecimals = false))
    }

    @Test
    fun `parses valid decimal input strings to exact Long paise`() {
        assertEquals(0L, MoneyFormatter.parseInputToPaise(""))
        assertEquals(0L, MoneyFormatter.parseInputToPaise("0"))
        assertEquals(1250_00L, MoneyFormatter.parseInputToPaise("1250"))
        assertEquals(1250_50L, MoneyFormatter.parseInputToPaise("1250.5"))
        assertEquals(1250_05L, MoneyFormatter.parseInputToPaise("1250.05"))
        assertEquals(MoneyFormatter.MAX_AMOUNT_PAISE, MoneyFormatter.parseInputToPaise("999999999.99"))
    }

    @Test
    fun `rejects invalid or overflowing decimal input strings`() {
        assertNull(MoneyFormatter.parseInputToPaise("12.345"))
        assertNull(MoneyFormatter.parseInputToPaise("abc"))
        assertNull(MoneyFormatter.parseInputToPaise("1000000000.00"))
    }

    @Test
    fun `formats live keypad display preserving trailing decimal`() {
        assertEquals("₹0", MoneyFormatter.formatKeypadDisplay(""))
        assertEquals("₹1,23,456", MoneyFormatter.formatKeypadDisplay("123456"))
        assertEquals("₹1,23,456.", MoneyFormatter.formatKeypadDisplay("123456."))
        assertEquals("₹1,23,456.5", MoneyFormatter.formatKeypadDisplay("123456.5"))
    }

    @Test
    fun `converts paise back to editable raw input string`() {
        assertEquals("", MoneyFormatter.paiseToRawInput(0L))
        assertEquals("500", MoneyFormatter.paiseToRawInput(500_00L))
        assertEquals("500.05", MoneyFormatter.paiseToRawInput(500_05L))
    }
}
