package com.rishi.expensetracker.util

import com.rishi.expensetracker.domain.model.BudgetStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BudgetCalculatorTest {

    @Test
    fun `calculates monthly total safely on empty normal and large lists`() {
        assertEquals(0L, BudgetCalculator.calculateMonthlyTotal(emptyList()))
        assertEquals(
            1_50_000_75L,
            BudgetCalculator.calculateMonthlyTotal(listOf(50_000_25L, 1_00_000_50L))
        )
        assertEquals(
            Long.MAX_VALUE,
            BudgetCalculator.calculateMonthlyTotal(listOf(Long.MAX_VALUE - 10L, 100L))
        )
    }

    @Test
    fun `evaluates NO_BUDGET when monthly budget is zero or negative`() {
        val summary = BudgetCalculator.evaluateBudget(spentPaise = 500_00L, budgetPaise = 0L)
        assertEquals(BudgetStatus.NO_BUDGET, summary.status)
        assertEquals(0f, summary.progress, 0.001f)
        assertEquals(0, summary.usedPercent)
    }

    @Test
    fun `evaluates SAFE below 80 percent budget usage`() {
        val summary = BudgetCalculator.evaluateBudget(spentPaise = 7_900_00L, budgetPaise = 10_000_00L)
        assertEquals(BudgetStatus.SAFE, summary.status)
        assertEquals(2_100_00L, summary.remainingPaise)
        assertEquals(79, summary.usedPercent)
        assertEquals(0.79f, summary.progress, 0.001f)
    }

    @Test
    fun `evaluates WARNING at exactly 80 percent and up to 99 percent`() {
        val at80 = BudgetCalculator.evaluateBudget(spentPaise = 8_000_00L, budgetPaise = 10_000_00L)
        assertEquals(BudgetStatus.WARNING, at80.status)
        assertEquals(80, at80.usedPercent)

        val at99 = BudgetCalculator.evaluateBudget(spentPaise = 9_900_00L, budgetPaise = 10_000_00L)
        assertEquals(BudgetStatus.WARNING, at99.status)
        assertEquals(100_00L, at99.remainingPaise)
    }

    @Test
    fun `evaluates EXCEEDED when budget is reached or crossed`() {
        val at100 = BudgetCalculator.evaluateBudget(spentPaise = 10_000_00L, budgetPaise = 10_000_00L)
        assertEquals(BudgetStatus.EXCEEDED, at100.status)
        assertEquals(0L, at100.remainingPaise)
        assertEquals(1f, at100.progress, 0.001f)

        val over = BudgetCalculator.evaluateBudget(spentPaise = 12_500_00L, budgetPaise = 10_000_00L)
        assertEquals(BudgetStatus.EXCEEDED, over.status)
        assertEquals(-2_500_00L, over.remainingPaise)
        assertEquals(125, over.usedPercent)
        assertEquals(1f, over.progress, 0.001f)
    }

    @Test
    fun `triggers budget crossed notification strictly once per calendar month`() {
        assertFalse(
            BudgetCalculator.shouldTriggerExceededNotification(
                spentPaise = 9_999_99L,
                budgetPaise = 10_000_00L,
                currentMonthKey = "2026-12",
                lastNotifiedMonthKey = null
            )
        )
        assertTrue(
            BudgetCalculator.shouldTriggerExceededNotification(
                spentPaise = 10_000_00L,
                budgetPaise = 10_000_00L,
                currentMonthKey = "2026-12",
                lastNotifiedMonthKey = null
            )
        )
        assertFalse(
            BudgetCalculator.shouldTriggerExceededNotification(
                spentPaise = 15_000_00L,
                budgetPaise = 10_000_00L,
                currentMonthKey = "2026-12",
                lastNotifiedMonthKey = "2026-12"
            )
        )
        assertTrue(
            BudgetCalculator.shouldTriggerExceededNotification(
                spentPaise = 11_000_00L,
                budgetPaise = 10_000_00L,
                currentMonthKey = "2027-01",
                lastNotifiedMonthKey = "2026-12"
            )
        )
    }
}
