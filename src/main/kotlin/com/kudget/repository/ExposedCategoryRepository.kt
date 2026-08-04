package com.kudget.repository

import com.kudget.db.CategoriesTable
import com.kudget.model.Category
import com.kudget.model.CategoryType
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

/** CategoryRepository backed by a real database via Exposed. */
class ExposedCategoryRepository : CategoryRepository {
    override fun create(name: String, type: CategoryType): Category = transaction {
        val id = CategoriesTable.insert {
            it[CategoriesTable.name] = name
            it[CategoriesTable.type] = type.name
        } get CategoriesTable.id
        Category(id, name, type)
    }

    override fun all(): List<Category> = transaction {
        CategoriesTable.selectAll().orderBy(CategoriesTable.id).map { it.toCategory() }
    }

    override fun findById(id: Int): Category? = transaction {
        CategoriesTable.selectAll()
            .where { CategoriesTable.id eq id }
            .firstOrNull()
            ?.toCategory()
    }

    override fun delete(id: Int): Boolean = transaction {
        CategoriesTable.deleteWhere { CategoriesTable.id eq id } > 0
    }

    private fun ResultRow.toCategory() = Category(
        id = this[CategoriesTable.id],
        name = this[CategoriesTable.name],
        type = CategoryType.valueOf(this[CategoriesTable.type]),
    )
}
