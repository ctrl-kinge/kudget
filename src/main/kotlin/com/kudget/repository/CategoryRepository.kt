package com.kudget.repository

import com.kudget.model.Category
import com.kudget.model.CategoryType

/**
 * Storage boundary for categories. Services depend on this interface,
 * not on any database, so they can be tested against an in-memory
 * implementation and the backing store can be swapped later (Phase 5).
 */
interface CategoryRepository {
    fun create(name: String, type: CategoryType): Category

    fun all(): List<Category>

    fun findById(id: Int): Category?

    fun delete(id: Int): Boolean
}
