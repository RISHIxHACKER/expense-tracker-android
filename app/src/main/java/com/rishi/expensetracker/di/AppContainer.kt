package com.rishi.expensetracker.di

import android.content.Context
import com.rishi.expensetracker.data.db.ExpenseDatabase
import com.rishi.expensetracker.data.preferences.SettingsDataStore
import com.rishi.expensetracker.data.repository.ExpenseRepository
import com.rishi.expensetracker.util.BudgetNotificationHelper

/**
 * Clean manual Dependency Injection container providing application-scoped singletons.
 */
class AppContainer(context: Context) {

    private val appContext: Context = context.applicationContext

    val database: ExpenseDatabase by lazy {
        ExpenseDatabase.getInstance(appContext)
    }

    val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore(appContext)
    }

    val budgetNotificationHelper: BudgetNotificationHelper by lazy {
        BudgetNotificationHelper(appContext)
    }

    val expenseRepository: ExpenseRepository by lazy {
        ExpenseRepository(
            database = database,
            expenseDao = database.expenseDao(),
            categoryDao = database.categoryDao(),
            settingsDataStore = settingsDataStore,
            notificationHelper = budgetNotificationHelper
        )
    }
}
