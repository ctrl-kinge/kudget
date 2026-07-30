package com.kudget.model

import kotlinx.serialization.Serializable

/** One category's total spend/income within a month. */
@Serializable
data class CategorySummary(
    val categoryId: Int,
    val categoryName: String,
    val type: CategoryType,
    val total: Double,
)

/**
 * A month's rolled-up picture: per-category totals plus the headline
 * numbers — total income, total expense, and net (income − expense).
 */
@Serializable
data class MonthSummary(
    val month: String,
    val income: Double,
    val expense: Double,
    val net: Double,
    val categories: List<CategorySummary>,
)
