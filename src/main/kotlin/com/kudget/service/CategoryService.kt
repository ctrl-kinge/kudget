package com.kudget.service

import com.kudget.error.ValidationException
import com.kudget.model.Category
import com.kudget.model.NewCategory
import com.kudget.repository.CategoryRepository

/**
 * Category domain logic. Validates input, then delegates persistence to
 * the repository. Knows nothing about HTTP — it throws domain
 * exceptions and returns domain types.
 */
class CategoryService(private val repository: CategoryRepository) {
    fun create(new: NewCategory): Category {
        val name = new.name.trim()
        if (name.isBlank()) {
            throw ValidationException("category name must not be blank")
        }
        return repository.create(name, new.type)
    }

    fun list(): List<Category> = repository.all()

    fun delete(id: Int): Boolean = repository.delete(id)
}
