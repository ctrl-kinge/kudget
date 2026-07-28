package com.kudget.service

import com.kudget.error.ValidationException
import com.kudget.model.CategoryType
import com.kudget.model.NewTransaction
import com.kudget.repository.InMemoryCategoryRepository
import com.kudget.repository.InMemoryTransactionRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TransactionServiceTest {
    private val categories = InMemoryCategoryRepository()
    private val service = TransactionService(InMemoryTransactionRepository(), categories)
    private val categoryId = categories.create("Groceries", CategoryType.EXPENSE).id

    private fun tx(
        amount: Double = 42.5,
        catId: Int = categoryId,
        date: String = "2011-10-15",
        note: String? = "milk",
    ) = NewTransaction(amount, catId, date, note)

    @Test
    fun `create stores a valid transaction`() {
        val t = service.create(tx())
        assertTrue(t.id > 0)
        assertEquals(42.5, t.amount)
        assertEquals(categoryId, t.categoryId)
        assertEquals("2011-10-15", t.date)
        assertEquals("milk", t.note)
    }

    @Test
    fun `create blanks an empty note to null`() {
        val t = service.create(tx(note = "   "))
        assertEquals(null, t.note)
    }

    @Test
    fun `create rejects a non-positive amount`() {
        assertFailsWith<ValidationException> { service.create(tx(amount = 0.0)) }
        assertFailsWith<ValidationException> { service.create(tx(amount = -5.0)) }
    }

    @Test
    fun `create rejects an unknown category`() {
        assertFailsWith<ValidationException> { service.create(tx(catId = 999)) }
    }

    @Test
    fun `create rejects a malformed date`() {
        assertFailsWith<ValidationException> { service.create(tx(date = "not-a-date")) }
        assertFailsWith<ValidationException> { service.create(tx(date = "2011-13-40")) }
    }

    @Test
    fun `list without a month returns everything`() {
        service.create(tx(date = "2011-10-15"))
        service.create(tx(date = "2011-11-02"))
        assertEquals(2, service.list(null).size)
    }

    @Test
    fun `list filters by month`() {
        service.create(tx(date = "2011-10-15"))
        service.create(tx(date = "2011-10-31"))
        service.create(tx(date = "2011-11-02"))
        val october = service.list("2011-10")
        assertEquals(2, october.size)
        assertTrue(october.all { it.date.startsWith("2011-10") })
    }

    @Test
    fun `list rejects a malformed month`() {
        assertFailsWith<ValidationException> { service.list("2011-1") }
        assertFailsWith<ValidationException> { service.list("October") }
    }

    @Test
    fun `delete removes an existing transaction`() {
        val t = service.create(tx())
        assertTrue(service.delete(t.id))
        assertEquals(0, service.list(null).size)
    }

    @Test
    fun `delete reports failure for an unknown id`() {
        assertFalse(service.delete(999))
    }
}
