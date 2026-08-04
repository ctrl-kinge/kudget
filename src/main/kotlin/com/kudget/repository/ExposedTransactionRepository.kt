package com.kudget.repository

import com.kudget.db.TransactionsTable
import com.kudget.model.Transaction
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

/** TransactionRepository backed by a real database via Exposed. */
class ExposedTransactionRepository : TransactionRepository {
    override fun create(amount: Double, categoryId: Int, date: String, note: String?): Transaction =
        transaction {
            val id = TransactionsTable.insert {
                it[TransactionsTable.amount] = amount
                it[TransactionsTable.categoryId] = categoryId
                it[TransactionsTable.date] = date
                it[TransactionsTable.note] = note
            } get TransactionsTable.id
            Transaction(id, amount, categoryId, date, note)
        }

    override fun all(): List<Transaction> = transaction {
        TransactionsTable.selectAll().orderBy(TransactionsTable.id).map { it.toTransaction() }
    }

    override fun findById(id: Int): Transaction? = transaction {
        TransactionsTable.selectAll()
            .where { TransactionsTable.id eq id }
            .firstOrNull()
            ?.toTransaction()
    }

    override fun delete(id: Int): Boolean = transaction {
        TransactionsTable.deleteWhere { TransactionsTable.id eq id } > 0
    }

    private fun ResultRow.toTransaction() = Transaction(
        id = this[TransactionsTable.id],
        amount = this[TransactionsTable.amount],
        categoryId = this[TransactionsTable.categoryId],
        date = this[TransactionsTable.date],
        note = this[TransactionsTable.note],
    )
}
