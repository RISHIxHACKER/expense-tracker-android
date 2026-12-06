package com.rishi.expensetracker.ui.screens.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rishi.expensetracker.data.repository.ExpenseRepository
import com.rishi.expensetracker.domain.model.BudgetStatus
import com.rishi.expensetracker.domain.model.BudgetSummary
import com.rishi.expensetracker.domain.model.Category
import com.rishi.expensetracker.domain.model.ExpenseDayGroup
import com.rishi.expensetracker.domain.model.ExpenseItem
import com.rishi.expensetracker.util.BudgetCalculator
import com.rishi.expensetracker.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DateFilterPreset {
    ALL,
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    CUSTOM
}

private data class HomeFilterState(
    val searchQuery: String = "",
    val preset: DateFilterPreset = DateFilterPreset.ALL,
    val categoryId: Long? = null,
    val customStartEpochDay: Long? = null,
    val customEndEpochDay: Long? = null
)

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val budgetSummary: BudgetSummary = BudgetSummary(
        spentPaise = 0L,
        budgetPaise = 25_000_00L,
        remainingPaise = 25_000_00L,
        progress = 0f,
        usedPercent = 0,
        status = BudgetStatus.SAFE
    ),
    val currencySymbol: String = "₹",
    val searchQuery: String = "",
    val selectedPreset: DateFilterPreset = DateFilterPreset.ALL,
    val selectedCategoryId: Long? = null,
    val customStartEpochDay: Long? = null,
    val customEndEpochDay: Long? = null,
    val categories: List<Category> = emptyList(),
    val groupedExpenses: List<ExpenseDayGroup> = emptyList(),
    val hasActiveFilters: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(HomeFilterState())
    private var recentlyDeletedExpense: ExpenseItem? = null

    private val filteredExpensesFlow = filterState.flatMapLatest { filter ->
        val (startDay, endDay) = resolveDateRange(filter)
        repository.observeExpenses(
            query = filter.searchQuery,
            categoryId = filter.categoryId,
            startEpochDay = startDay,
            endEpochDay = endDay
        )
    }

    private val currentMonthSpentFlow = repository.observeMonthlyTotalSpent(
        DateUtils.currentYearMonth()
    )

    val uiState: StateFlow<HomeUiState> = combine(
        repository.userSettings,
        repository.categories,
        currentMonthSpentFlow,
        filteredExpensesFlow,
        filterState
    ) { settings, categories, monthSpent, expenses, filter ->
        val summary = BudgetCalculator.evaluateBudget(
            spentPaise = monthSpent,
            budgetPaise = settings.monthlyBudgetPaise
        )
        val grouped = expenses
            .groupBy { it.dateEpochDay }
            .entries
            .sortedByDescending { it.key }
            .map { (epochDay, dayItems) ->
                ExpenseDayGroup(
                    dateEpochDay = epochDay,
                    dayTotalPaise = dayItems.sumOf { it.amountPaise },
                    items = dayItems
                )
            }

        val activeFilters = filter.searchQuery.isNotBlank() ||
            filter.preset != DateFilterPreset.ALL ||
            filter.categoryId != null

        HomeUiState(
            isLoading = false,
            budgetSummary = summary,
            currencySymbol = settings.currencySymbol,
            searchQuery = filter.searchQuery,
            selectedPreset = filter.preset,
            selectedCategoryId = filter.categoryId,
            customStartEpochDay = filter.customStartEpochDay,
            customEndEpochDay = filter.customEndEpochDay,
            categories = categories,
            groupedExpenses = grouped,
            hasActiveFilters = activeFilters
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun onSelectPreset(preset: DateFilterPreset) {
        filterState.update {
            it.copy(
                preset = preset,
                customStartEpochDay = if (preset == DateFilterPreset.CUSTOM) it.customStartEpochDay else null,
                customEndEpochDay = if (preset == DateFilterPreset.CUSTOM) it.customEndEpochDay else null
            )
        }
    }

    fun onSelectCategoryFilter(categoryId: Long?) {
        filterState.update { it.copy(categoryId = categoryId) }
    }

    fun onSelectCustomDateRange(startEpochDay: Long, endEpochDay: Long) {
        val orderedStart = minOf(startEpochDay, endEpochDay)
        val orderedEnd = maxOf(startEpochDay, endEpochDay)
        filterState.update {
            it.copy(
                preset = DateFilterPreset.CUSTOM,
                customStartEpochDay = orderedStart,
                customEndEpochDay = orderedEnd
            )
        }
    }

    fun clearAllFilters() {
        filterState.value = HomeFilterState()
    }

    fun deleteExpense(item: ExpenseItem) {
        recentlyDeletedExpense = item
        viewModelScope.launch {
            repository.deleteExpenseById(item.id)
        }
    }

    fun undoDeleteExpense() {
        val itemToRestore = recentlyDeletedExpense ?: return
        recentlyDeletedExpense = null
        viewModelScope.launch {
            repository.restoreExpense(itemToRestore)
        }
    }

    private fun resolveDateRange(filter: HomeFilterState): Pair<Long?, Long?> {
        return when (filter.preset) {
            DateFilterPreset.ALL -> null to null
            DateFilterPreset.TODAY -> {
                val today = DateUtils.todayEpochDay()
                today to today
            }
            DateFilterPreset.THIS_WEEK -> DateUtils.currentWeekRangeEpochDays()
            DateFilterPreset.THIS_MONTH -> DateUtils.monthRangeEpochDays(DateUtils.currentYearMonth())
            DateFilterPreset.CUSTOM -> filter.customStartEpochDay to filter.customEndEpochDay
        }
    }

    companion object {
        fun provideFactory(repository: ExpenseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(repository) as T
                }
            }
    }
}
