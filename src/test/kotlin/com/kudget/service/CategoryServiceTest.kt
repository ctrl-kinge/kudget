package com.kudget.service

import com.kudget.error.ValidationException
import com.kudget.model.CategoryType
import com.kudget.model.NewCategory
import com.kudget.repository.InMemoryCategoryRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CategoryServiceTest {
    private fun service() = CategoryService(InMemoryCategoryRepository())

    @Test
    fun `create assigns an id and stores the fields`() {
        val cat = service().create(NewCategory("Groceries", CategoryType.EXPENSE))
        assertTrue(cat.id > 0)
        assertEquals("Groceries", cat.name)
        assertEquals(CategoryType.EXPENSE, cat.type)
    }

    @Test
    fun `create trims surrounding whitespace in the name`() {
        val cat = service().create(NewCategory("  Salary  ", CategoryType.INCOME))
        assertEquals("Salary", cat.name)
    }

    @Test
    fun `create rejects a blank name`() {
        assertFailsWith<ValidationException> {
            service().create(NewCategory("   ", CategoryType.EXPENSE))
        }
    }

    @Test
    fun `list returns created categories`() {
        val svc = service()
        svc.create(NewCategory("Rent", CategoryType.EXPENSE))
        svc.create(NewCategory("Salary", CategoryType.INCOME))
        assertEquals(2, svc.list().size)
    }

    @Test
    fun `delete removes an existing category and reports success`() {
        val svc = service()
        val cat = svc.create(NewCategory("Rent", CategoryType.EXPENSE))
        assertTrue(svc.delete(cat.id))
        assertEquals(0, svc.list().size)
    }

    @Test
    fun `delete reports failure for an unknown id`() {
        assertFalse(service().delete(999))
    }
}
