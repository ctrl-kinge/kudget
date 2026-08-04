package com.kudget.db

import org.jetbrains.exposed.sql.Table

/** Category rows. `type` stores the CategoryType enum name as text. */
object CategoriesTable : Table("categories") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 255)
    val type = varchar("type", 16)
    override val primaryKey = PrimaryKey(id)
}

/** Transaction rows. `date` is an ISO YYYY-MM-DD string, matching the model. */
object TransactionsTable : Table("transactions") {
    val id = integer("id").autoIncrement()
    val amount = double("amount")
    val categoryId = integer("category_id")
    val date = varchar("date", 10)
    val note = varchar("note", 500).nullable()
    override val primaryKey = PrimaryKey(id)
}
