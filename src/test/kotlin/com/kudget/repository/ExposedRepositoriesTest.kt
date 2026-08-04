package com.kudget.repository

import com.kudget.db.CategoriesTable
import com.kudget.db.DatabaseFactory
import com.kudget.db.TransactionsTable
import com.kudget.model.CategoryType
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.transactions.transaction
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExposedRepositoriesTest {
    private val categories = ExposedCategoryRepository()
    private val transactions = ExposedTransactionRepository()

    @BeforeTest
    fun freshSchema() {
        // Shared in-memory H2 kept alive across connections; wipe rows so
        // each test starts clean.
        DatabaseFactory.init("jdbc:h2:mem:kudget;DB_CLOSE_DELAY=-1", "sa", "", "org.h2.Driver")
        transaction {
            TransactionsTable.deleteAll()
            CategoriesTable.deleteAll()
        }
    }

    @Test
    fun `category create returns a persisted row`() {
        val cat = categories.create("Groceries", CategoryType.EXPENSE)
        assertTrue(cat.id > 0)
        assertEquals(cat, categories.findById(cat.id))
    }

    @Test
    fun `category list and delete round-trip`() {
        categories.create("Salary", CategoryType.INCOME)
        val rent = categories.create("Rent", CategoryType.EXPENSE)
        assertEquals(2, categories.all().size)

        assertTrue(categories.delete(rent.id))
        assertEquals(1, categories.all().size)
        assertFalse(categories.delete(rent.id))
        assertNull(categories.findById(rent.id))
    }

    @Test
    fun `transaction create persists all fields including a null note`() {
        val cat = categories.create("Groceries", CategoryType.EXPENSE)
        val t = transactions.create(42.5, cat.id, "2011-10-15", null)
        assertTrue(t.id > 0)
        assertEquals(t, transactions.findById(t.id))
        assertEquals(null, transactions.findById(t.id)?.note)
    }

    @Test
    fun `transaction list and delete round-trip`() {
        val cat = categories.create("Groceries", CategoryType.EXPENSE)
        transactions.create(10.0, cat.id, "2011-10-15", "milk")
        val second = transactions.create(20.0, cat.id, "2011-11-02", null)
        assertEquals(2, transactions.all().size)

        assertTrue(transactions.delete(second.id))
        assertEquals(1, transactions.all().size)
        assertFalse(transactions.delete(second.id))
    }
}
