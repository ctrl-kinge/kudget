package com.kudget.service

import com.kudget.error.ValidationException
import com.kudget.model.CategoryType
import com.kudget.model.NewTransaction
import com.kudget.repository.InMemoryCategoryRepository
import com.kudget.repository.InMemoryTransactionRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SummaryServiceTest {
    private val categories = InMemoryCategoryRepository()
    private val transactions = TransactionService(InMemoryTransactionRepository(), categories)
    private val service = SummaryService(transactions, categories)

    private val salary = categories.create("Salary", CategoryType.INCOME).id
    private val groceries = categories.create("Groceries", CategoryType.EXPENSE).id
    private val rent = categories.create("Rent", CategoryType.EXPENSE).id

    private fun record(amount: Double, categoryId: Int, date: String) {
        transactions.create(NewTransaction(amount, categoryId, date, null))
    }

    @Test
    fun `sums per category and computes net`() {
        record(5000.0, salary, "2011-10-05")
        record(300.0, groceries, "2011-10-10")
        record(120.0, groceries, "2011-10-20")
        record(1500.0, rent, "2011-10-01")

        val summary = service.summary("2011-10")

        assertEquals(5000.0, summary.income)
        assertEquals(1920.0, summary.expense)
        assertEquals(3080.0, summary.net)

        val groceriesLine = summary.categories.single { it.categoryId == groceries }
        assertEquals(420.0, groceriesLine.total)
        assertEquals("Groceries", groceriesLine.categoryName)
        assertEquals(CategoryType.EXPENSE, groceriesLine.type)
    }

    @Test
    fun `only includes the requested month`() {
        record(100.0, groceries, "2011-10-15")
        record(999.0, groceries, "2011-11-15")

        val summary = service.summary("2011-10")

        assertEquals(100.0, summary.expense)
        assertTrue(summary.categories.all { it.categoryId == groceries })
    }

    @Test
    fun `empty month yields zeros and no category lines`() {
        val summary = service.summary("2011-10")
        assertEquals(0.0, summary.income)
        assertEquals(0.0, summary.expense)
        assertEquals(0.0, summary.net)
        assertTrue(summary.categories.isEmpty())
    }

    @Test
    fun `month is required`() {
        assertFailsWith<ValidationException> { service.summary(null) }
    }

    @Test
    fun `malformed month is rejected`() {
        assertFailsWith<ValidationException> { service.summary("2011-1") }
    }
}
