package com.kudget.service

import com.kudget.error.ValidationException
import com.kudget.model.NewTransaction
import com.kudget.model.Transaction
import com.kudget.repository.CategoryRepository
import com.kudget.repository.TransactionRepository
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Transaction domain logic. Validates amount, date, and the referenced
 * category (hence the dependency on CategoryRepository), and owns the
 * month-filtering rule for listing.
 */
class TransactionService(
    private val transactions: TransactionRepository,
    private val categories: CategoryRepository,
) {
    fun create(new: NewTransaction): Transaction {
        if (new.amount <= 0.0) {
            throw ValidationException("amount must be positive")
        }
        val date = parseDate(new.date)
        if (categories.findById(new.categoryId) == null) {
            throw ValidationException("category ${new.categoryId} does not exist")
        }
        val note = new.note?.trim()?.ifBlank { null }
        return transactions.create(new.amount, new.categoryId, date.toString(), note)
    }

    fun list(month: String?): List<Transaction> {
        if (month == null) {
            return transactions.all()
        }
        if (!MONTH_REGEX.matches(month)) {
            throw ValidationException("month must be in YYYY-MM format")
        }
        return transactions.all().filter { it.date.startsWith(month) }
    }

    fun delete(id: Int): Boolean = transactions.delete(id)

    private fun parseDate(value: String): LocalDate =
        try {
            LocalDate.parse(value)
        } catch (_: DateTimeParseException) {
            throw ValidationException("date must be a valid YYYY-MM-DD")
        }

    private companion object {
        val MONTH_REGEX = Regex("""\d{4}-\d{2}""")
    }
}
