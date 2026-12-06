package com.rishi.expensetracker.ui.screens.stats

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rishi.expensetracker.data.repository.ExpenseRepository
import com.rishi.expensetracker.domain.model.CategorySpending
import com.rishi.expensetracker.domain.model.DailySpending
import com.rishi.expensetracker.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.YearMonth

@Immutable
data class StatsUiState(
    val selectedMonth: YearMonth = DateUtils.currentYearMonth(),
    val canGoNextMonth: Boolean = false,
    val currencySymbol: String = "₹",
    val totalSpentPaise: Long = 0L,
    val categorySpendings: List<CategorySpending> = emptyList(),
    val topThreeCategories: List<CategorySpending> = emptyList(),
    val dailySpendings: List<DailySpending> = emptyList(),
    val selectedCategoryId: Long? = null,
    val selectedDayOfMonth: Int? = null,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val selectedMonthFlow = MutableStateFlow(DateUtils.currentYearMonth())
    private val selectedCategoryIdFlow = MutableStateFlow<Long?>(null)
    private val selectedDayOfMonthFlow = MutableStateFlow<Int?>(null)

    private val categoryTotalsFlow = selectedMonthFlow.flatMapLatest { month ->
        repository.observeCategoryTotalsForMonth(month)
    }

    private val dailyTotalsFlow = selectedMonthFlow.flatMapLatest { month ->
        repository.observeDailyTotalsForMonth(month)
    }

    val uiState: StateFlow<StatsUiState> = combine(
        selectedMonthFlow,
        repository.userSettings,
        categoryTotalsFlow,
        dailyTotalsFlow,
        combine(selectedCategoryIdFlow, selectedDayOfMonthFlow) { catId, day -> catId to day }
    ) { month, settings, categories, daily, selection ->
        val totalPaise = categories.sumOf { it.totalPaise }
        val (selectedCatId, selectedDay) = selection
        val validCatId = selectedCatId?.takeIf { id -> categories.any { it.categoryId == id } }
        val validDay = selectedDay?.takeIf { d -> daily.any { it.dayOfMonth == d } }

        StatsUiState(
            selectedMonth = month,
            canGoNextMonth = month.isBefore(DateUtils.currentYearMonth()),
            currencySymbol = settings.currencySymbol,
            totalSpentPaise = totalPaise,
            categorySpendings = categories,
            topThreeCategories = categories.take(3),
            dailySpendings = daily,
            selectedCategoryId = validCatId,
            selectedDayOfMonth = validDay,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    fun previousMonth() {
        selectedMonthFlow.update { it.minusMonths(1) }
        selectedCategoryIdFlow.value = null
        selectedDayOfMonthFlow.value = null
    }

    fun nextMonth() {
        val current = DateUtils.currentYearMonth()
        selectedMonthFlow.update { month ->
            val next = month.plusMonths(1)
            if (next.isAfter(current)) current else next
        }
        selectedCategoryIdFlow.value = null
        selectedDayOfMonthFlow.value = null
    }

    fun toggleCategorySelection(categoryId: Long) {
        selectedCategoryIdFlow.update { current ->
            if (current == categoryId) null else categoryId
        }
    }

    fun toggleDaySelection(dayOfMonth: Int) {
        selectedDayOfMonthFlow.update { current ->
            if (current == dayOfMonth) null else dayOfMonth
        }
    }

    companion object {
        fun provideFactory(repository: ExpenseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StatsViewModel(repository) as T
                }
            }
    }
}
