package com.rishi.expensetracker

import android.app.Application
import com.rishi.expensetracker.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ExpenseTrackerApp : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.budgetNotificationHelper.createNotificationChannel()
        applicationScope.launch {
            container.expenseRepository.ensureDefaultCategoriesSeeded()
        }
    }
}
