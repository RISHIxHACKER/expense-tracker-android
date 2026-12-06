package com.rishi.expensetracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "expense_tracker_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val MONTHLY_BUDGET_PAISE = longPreferencesKey("monthly_budget_paise")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val BUDGET_NOTIFIED_MONTH = stringPreferencesKey("budget_notified_month")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            val themeMode = runCatching { ThemeMode.valueOf(themeName) }
                .getOrDefault(ThemeMode.SYSTEM)

            UserSettings(
                monthlyBudgetPaise = prefs[Keys.MONTHLY_BUDGET_PAISE] ?: 25_000_00L,
                currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "₹",
                themeMode = themeMode,
                useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
                budgetNotifiedMonth = prefs[Keys.BUDGET_NOTIFIED_MONTH]
            )
        }

    suspend fun getCurrentSettings(): UserSettings = settingsFlow.first()

    suspend fun setMonthlyBudgetPaise(budgetPaise: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MONTHLY_BUDGET_PAISE] = budgetPaise.coerceAtLeast(0L)
        }
    }

    suspend fun setCurrencySymbol(symbol: String) {
        val trimmed = symbol.trim().ifEmpty { "₹" }
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_SYMBOL] = trimmed
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun markBudgetNotifiedForMonth(monthKey: String) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.BUDGET_NOTIFIED_MONTH] = monthKey
        }
    }

    suspend fun clearBudgetNotificationFlag() {
        context.settingsDataStore.edit { prefs ->
            prefs.remove(Keys.BUDGET_NOTIFIED_MONTH)
        }
    }
}
