package com.rishi.expensetracker.ui.screens.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rishi.expensetracker.data.preferences.ThemeMode
import com.rishi.expensetracker.data.preferences.UserSettings
import com.rishi.expensetracker.data.repository.ExpenseRepository
import com.rishi.expensetracker.domain.model.Category
import com.rishi.expensetracker.domain.model.ExpenseItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val customCategories: List<Category> = emptyList()
)

class SettingsViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.userSettings,
        repository.categories
    ) { settings, categories ->
        SettingsUiState(
            settings = settings,
            customCategories = categories.filter { !it.isDefault }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun updateMonthlyBudgetPaise(budgetPaise: Long) {
        viewModelScope.launch {
            repository.updateMonthlyBudget(budgetPaise)
        }
    }

    fun updateCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            repository.updateCurrencySymbol(symbol)
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
        }
    }

    fun updateUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateUseDynamicColor(enabled)
        }
    }

    fun addCustomCategory(name: String, iconName: String, colorHex: String) {
        viewModelScope.launch {
            repository.addCustomCategory(name, iconName, colorHex)
        }
    }

    fun deleteCustomCategory(categoryId: Long) {
        viewModelScope.launch {
            repository.deleteCustomCategory(categoryId)
        }
    }

    suspend fun getExpensesForExport(): List<ExpenseItem> =
        repository.getAllExpensesSnapshot()

    fun deleteAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAllData()
            onComplete()
        }
    }

    companion object {
        fun provideFactory(repository: ExpenseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repository) as T
                }
            }
    }
}
