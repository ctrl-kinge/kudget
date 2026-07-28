package com.kudget.model

import kotlinx.serialization.Serializable

/** Whether a category records money coming in or going out. */
enum class CategoryType {
    INCOME,
    EXPENSE,
}

/** A stored category. */
@Serializable
data class Category(
    val id: Int,
    val name: String,
    val type: CategoryType,
)

/** Request body for creating a category (the server assigns the id). */
@Serializable
data class NewCategory(
    val name: String,
    val type: CategoryType,
)
