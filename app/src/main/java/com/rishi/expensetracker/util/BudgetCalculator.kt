package com.rishi.expensetracker.util

import com.rishi.expensetracker.domain.model.BudgetStatus
import com.rishi.expensetracker.domain.model.BudgetSummary
import kotlin.math.roundToInt

object BudgetCalculator {

    const val WARNING_THRESHOLD: Double = 0.80
    const val EXCEEDED_THRESHOLD: Double = 1.00

    fun calculateMonthlyTotal(amountsPaise: List<Long>): Long {
        var total = 0L
        for (amount in amountsPaise) {
            if (amount > 0L) {
                total = if (Long.MAX_VALUE - total < amount) Long.MAX_VALUE else total + amount
            }
        }
        return total
    }

    fun evaluateBudget(spentPaise: Long, budgetPaise: Long): BudgetSummary {
        val safeSpent = spentPaise.coerceAtLeast(0L)
        if (budgetPaise <= 0L) {
            return BudgetSummary(
                spentPaise = safeSpent,
                budgetPaise = 0L,
                remainingPaise = 0L,
                progress = 0f,
                usedPercent = 0,
                status = BudgetStatus.NO_BUDGET
            )
        }

        val rawRatio = safeSpent.toDouble() / budgetPaise.toDouble()
        val progress = rawRatio.toFloat().coerceIn(0f, 1f)
        val usedPercent = (rawRatio * 100.0).roundToInt().coerceAtLeast(0)
        val remaining = budgetPaise - safeSpent

        val status = when {
            safeSpent > budgetPaise || rawRatio >= EXCEEDED_THRESHOLD -> BudgetStatus.EXCEEDED
            rawRatio >= WARNING_THRESHOLD -> BudgetStatus.WARNING
            else -> BudgetStatus.SAFE
        }

        return BudgetSummary(
            spentPaise = safeSpent,
            budgetPaise = budgetPaise,
            remainingPaise = remaining,
            progress = progress,
            usedPercent = usedPercent,
            status = status
        )
    }

    fun shouldTriggerExceededNotification(
        spentPaise: Long,
        budgetPaise: Long,
        currentMonthKey: String,
        lastNotifiedMonthKey: String?
    ): Boolean {
        if (budgetPaise <= 0L) return false
        if (spentPaise < budgetPaise) return false
        return lastNotifiedMonthKey != currentMonthKey
    }
}
