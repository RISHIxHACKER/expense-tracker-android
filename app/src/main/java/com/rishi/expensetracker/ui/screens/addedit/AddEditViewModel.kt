package com.rishi.expensetracker.ui.screens.addedit

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rishi.expensetracker.data.repository.ExpenseRepository
import com.rishi.expensetracker.domain.model.Category
import com.rishi.expensetracker.util.DateUtils
import com.rishi.expensetracker.util.MoneyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class AddEditUiState(
    val expenseId: Long? = null,
    val isEditMode: Boolean = false,
    val rawAmountInput: String = "",
    val amountError: Boolean = false,
    val selectedCategoryId: Long? = null,
    val categories: List<Category> = emptyList(),
    val dateEpochDay: Long = DateUtils.todayEpochDay(),
    val note: String = "",
    val currencySymbol: String = "₹",
    val isSaving: Boolean = false,
    val savedSuccess: Boolean = false,
    val deletedSuccess: Boolean = false,
    val showCustomCategoryDialog: Boolean = false
)

class AddEditViewModel(
    private val repository: ExpenseRepository,
    private val editExpenseId: Long?
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AddEditUiState(
            expenseId = editExpenseId,
            isEditMode = editExpenseId != null
        )
    )
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private var originalCreatedAt: Long? = null

    init {
        observeSettingsAndCategories()
        if (editExpenseId != null) {
            loadExistingExpense(editExpenseId)
        }
    }

    private fun observeSettingsAndCategories() {
        viewModelScope.launch {
            repository.userSettings.collect { settings ->
                _uiState.update { it.copy(currencySymbol = settings.currencySymbol) }
            }
        }
        viewModelScope.launch {
            repository.categories.collect { cats ->
                _uiState.update { current ->
                    val fallbackSelection = current.selectedCategoryId
                        ?: cats.firstOrNull()?.id
                    current.copy(
                        categories = cats,
                        selectedCategoryId = fallbackSelection
                    )
                }
            }
        }
    }

    private fun loadExistingExpense(id: Long) {
        viewModelScope.launch {
            val existing = repository.getExpenseById(id) ?: return@launch
            originalCreatedAt = existing.createdAt
            _uiState.update {
                it.copy(
                    expenseId = existing.id,
                    isEditMode = true,
                    rawAmountInput = MoneyFormatter.paiseToRawInput(existing.amountPaise),
                    selectedCategoryId = existing.categoryId,
                    dateEpochDay = existing.dateEpochDay,
                    note = existing.note,
                    amountError = false
                )
            }
        }
    }

    fun onDigitPress(digit: Char) {
        if (!digit.isDigit()) return
        _uiState.update { state ->
            val current = state.rawAmountInput
            val candidate = when {
                current == "0" -> digit.toString()
                current.contains(".") -> {
                    val decimals = current.substringAfter(".")
                    if (decimals.length >= 2) return@update state
                    current + digit
                }
                else -> current + digit
            }
            if (MoneyFormatter.parseInputToPaise(candidate) == null) {
                state
            } else {
                state.copy(rawAmountInput = candidate, amountError = false)
            }
        }
    }

    fun onDecimalPress() {
        _uiState.update { state ->
            val current = state.rawAmountInput
            if (current.contains(".")) return@update state
            val candidate = if (current.isEmpty()) "0." else "$current."
            state.copy(rawAmountInput = candidate, amountError = false)
        }
    }

    fun onBackspacePress() {
        _uiState.update { state ->
            if (state.rawAmountInput.isEmpty()) return@update state
            state.copy(
                rawAmountInput = state.rawAmountInput.dropLast(1),
                amountError = false
            )
        }
    }

    fun onClearAmount() {
        _uiState.update { it.copy(rawAmountInput = "", amountError = false) }
    }

    fun onCategorySelected(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun onDateSelected(epochDay: Long) {
        _uiState.update { it.copy(dateEpochDay = epochDay) }
    }

    fun onNoteChanged(note: String) {
        if (note.length <= 140) {
            _uiState.update { it.copy(note = note) }
        }
    }

    fun openCustomCategoryDialog() {
        _uiState.update { it.copy(showCustomCategoryDialog = true) }
    }

    fun dismissCustomCategoryDialog() {
        _uiState.update { it.copy(showCustomCategoryDialog = false) }
    }

    fun createCustomCategory(name: String, iconName: String, colorHex: String) {
        viewModelScope.launch {
            val newId = repository.addCustomCategory(name, iconName, colorHex)
            _uiState.update {
                it.copy(
                    selectedCategoryId = newId,
                    showCustomCategoryDialog = false
                )
            }
        }
    }

    fun saveExpense() {
        val state = _uiState.value
        if (state.isSaving || state.savedSuccess) return

        val paise = MoneyFormatter.parseInputToPaise(state.rawAmountInput) ?: 0L
        val categoryId = state.selectedCategoryId ?: state.categories.firstOrNull()?.id

        if (paise <= 0L || categoryId == null) {
            _uiState.update { it.copy(amountError = true) }
            return
        }

        _uiState.update { it.copy(isSaving = true, amountError = false) }
        viewModelScope.launch {
            repository.saveExpense(
                id = state.expenseId,
                amountPaise = paise,
                categoryId = categoryId,
                dateEpochDay = state.dateEpochDay,
                note = state.note,
                createdAt = originalCreatedAt ?: System.currentTimeMillis()
            )
            _uiState.update { it.copy(isSaving = false, savedSuccess = true) }
        }
    }

    fun deleteCurrentExpense() {
        val id = _uiState.value.expenseId ?: return
        viewModelScope.launch {
            repository.deleteExpenseById(id)
            _uiState.update { it.copy(deletedSuccess = true) }
        }
    }

    companion object {
        fun provideFactory(
            repository: ExpenseRepository,
            editExpenseId: Long?
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AddEditViewModel(repository, editExpenseId) as T
            }
        }
    }
}
