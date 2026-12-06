package com.rishi.expensetracker.data.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExpenseDaoTest {

    private lateinit var database: ExpenseDatabase
    private lateinit var categoryDao: CategoryDao
    private lateinit var expenseDao: ExpenseDao

    private var foodCategoryId: Long = 0L
    private var travelCategoryId: Long = 0L

    @Before
    fun setup() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ExpenseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        categoryDao = database.categoryDao()
        expenseDao = database.expenseDao()

        categoryDao.insertAll(DefaultCategories.items)
        val categories = categoryDao.getAllCategories().first()
        foodCategoryId = categories.first { it.name == "Food" }.id
        travelCategoryId = categories.first { it.name == "Travel" }.id
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `seeds all eight default categories`() = runTest {
        val categories = categoryDao.getAllCategories().first()
        assertEquals(8, categories.size)
        assertTrue(categories.all { it.isDefault })
    }

    @Test
    fun `inserts queries by month and aggregates category and daily totals`() = runTest {
        val dec1 = LocalDate.of(2026, 12, 1).toEpochDay()
        val dec5 = LocalDate.of(2026, 12, 5).toEpochDay()
        val nov20 = LocalDate.of(2026, 11, 20).toEpochDay()

        expenseDao.insertExpense(
            ExpenseEntity(amountPaise = 250_00L, categoryId = foodCategoryId, dateEpochDay = dec1, note = "Masala dosa")
        )
        expenseDao.insertExpense(
            ExpenseEntity(amountPaise = 150_00L, categoryId = foodCategoryId, dateEpochDay = dec5, note = "Filter coffee")
        )
        expenseDao.insertExpense(
            ExpenseEntity(amountPaise = 600_00L, categoryId = travelCategoryId, dateEpochDay = dec5, note = "Airport cab")
        )
        expenseDao.insertExpense(
            ExpenseEntity(amountPaise = 900_00L, categoryId = travelCategoryId, dateEpochDay = nov20, note = "Train ticket")
        )

        val decStart = LocalDate.of(2026, 12, 1).toEpochDay()
        val decEnd = LocalDate.of(2026, 12, 31).toEpochDay()

        val decExpenses = expenseDao.getExpensesByMonth(decStart, decEnd).first()
        assertEquals(3, decExpenses.size)

        val categoryTotals = expenseDao.getTotalsPerCategoryForMonth(decStart, decEnd).first()
        assertEquals(2, categoryTotals.size)
        assertEquals("Travel", categoryTotals[0].categoryName)
        assertEquals(600_00L, categoryTotals[0].totalPaise)
        assertEquals("Food", categoryTotals[1].categoryName)
        assertEquals(400_00L, categoryTotals[1].totalPaise)

        val dailyTotals = expenseDao.getTotalsPerDayForMonth(decStart, decEnd).first()
        assertEquals(2, dailyTotals.size)
        assertEquals(250_00L, dailyTotals.first { it.dateEpochDay == dec1 }.totalPaise)
        assertEquals(750_00L, dailyTotals.first { it.dateEpochDay == dec5 }.totalPaise)
    }

    @Test
    fun `searches expenses by note category name category id and date range`() = runTest {
        val dec2 = LocalDate.of(2026, 12, 2).toEpochDay()
        val dec10 = LocalDate.of(2026, 12, 10).toEpochDay()

        expenseDao.insertExpense(
            ExpenseEntity(amountPaise = 320_00L, categoryId = foodCategoryId, dateEpochDay = dec2, note = "Lunch biryani")
        )
        expenseDao.insertExpense(
            ExpenseEntity(amountPaise = 480_00L, categoryId = travelCategoryId, dateEpochDay = dec10, note = "Metro pass")
        )

        val byNote = expenseDao.searchExpenses("biryani", null, null, null).first()
        assertEquals(1, byNote.size)
        assertEquals("Lunch biryani", byNote[0].note)

        val byCategoryName = expenseDao.searchExpenses("travel", null, null, null).first()
        assertEquals(1, byCategoryName.size)
        assertEquals("Metro pass", byCategoryName[0].note)

        val byDateRange = expenseDao.searchExpenses("", null, dec10, dec10).first()
        assertEquals(1, byDateRange.size)
        assertEquals(480_00L, byDateRange[0].amountPaise)
    }
}
