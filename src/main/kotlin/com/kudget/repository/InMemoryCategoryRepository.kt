package com.kudget.repository

import com.kudget.model.Category
import com.kudget.model.CategoryType
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * In-memory category store. Concurrency-safe because Ktor serves
 * requests on many threads: a ConcurrentHashMap for the data and an
 * AtomicInteger for id generation.
 */
class InMemoryCategoryRepository : CategoryRepository {
    private val store = ConcurrentHashMap<Int, Category>()
    private val nextId = AtomicInteger(1)

    override fun create(name: String, type: CategoryType): Category {
        val id = nextId.getAndIncrement()
        val category = Category(id, name, type)
        store[id] = category
        return category
    }

    override fun all(): List<Category> = store.values.sortedBy { it.id }

    override fun findById(id: Int): Category? = store[id]

    override fun delete(id: Int): Boolean = store.remove(id) != null
}
