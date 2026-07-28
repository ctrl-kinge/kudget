package com.kudget.repository

import com.kudget.model.Transaction
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** Concurrency-safe in-memory transaction store (see the category twin). */
class InMemoryTransactionRepository : TransactionRepository {
    private val store = ConcurrentHashMap<Int, Transaction>()
    private val nextId = AtomicInteger(1)

    override fun create(amount: Double, categoryId: Int, date: String, note: String?): Transaction {
        val id = nextId.getAndIncrement()
        val transaction = Transaction(id, amount, categoryId, date, note)
        store[id] = transaction
        return transaction
    }

    override fun all(): List<Transaction> = store.values.sortedBy { it.id }

    override fun findById(id: Int): Transaction? = store[id]

    override fun delete(id: Int): Boolean = store.remove(id) != null
}
