package com.kudget.service

import com.kudget.error.ValidationException
import com.kudget.model.CategorySummary
import com.kudget.model.CategoryType
import com.kudget.model.MonthSummary
import com.kudget.repository.CategoryRepository

/**
 * Rolls a month's transactions up into per-category totals and the
 * headline income/expense/net figures. Reuses TransactionService.list
 * for month filtering (and its validation), and CategoryRepository for
 * each category's name and type.
 */
class SummaryService(
    private val transactions: TransactionService,
    private val categories: CategoryRepository,
) {
    fun summary(month: String?): MonthSummary {
        if (month == null) {
            throw ValidationException("month is required")
        }
        // list() validates the YYYY-MM format and filters to the month.
        val lines = transactions.list(month)
            .groupBy { it.categoryId }
            .mapNotNull { (categoryId, group) ->
                val category = categories.findById(categoryId) ?: return@mapNotNull null
                CategorySummary(
                    categoryId = categoryId,
                    categoryName = category.name,
                    type = category.type,
                    total = group.sumOf { it.amount },
                )
            }
            .sortedBy { it.categoryId }

        val income = lines.filter { it.type == CategoryType.INCOME }.sumOf { it.total }
        val expense = lines.filter { it.type == CategoryType.EXPENSE }.sumOf { it.total }

        return MonthSummary(
            month = month,
            income = income,
            expense = expense,
            net = income - expense,
            categories = lines,
        )
    }
}
