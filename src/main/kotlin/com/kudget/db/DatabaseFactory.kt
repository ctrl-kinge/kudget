package com.kudget.db

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

/**
 * Connects Exposed to a database and ensures the schema exists. Called
 * once at startup when a DB is configured (see Application.module); the
 * repositories then run their queries against the connected database.
 */
object DatabaseFactory {
    fun init(url: String, user: String, password: String, driver: String) {
        Database.connect(url = url, driver = driver, user = user, password = password)
        transaction {
            SchemaUtils.create(CategoriesTable, TransactionsTable)
        }
    }
}
