package com.kudget.repository

import com.kudget.model.Transaction

/**
 * Storage boundary for transactions. Kept intentionally dumb — month
 * filtering lives in the service, not here, so this stays a plain CRUD
 * surface that a real database can implement identically (Phase 5).
 */
interface TransactionRepository {
    fun create(amount: Double, categoryId: Int, date: String, note: String?): Transaction

    fun all(): List<Transaction>

    fun findById(id: Int): Transaction?

    fun delete(id: Int): Boolean
}
