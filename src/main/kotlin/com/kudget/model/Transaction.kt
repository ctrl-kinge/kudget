package com.kudget.model

import kotlinx.serialization.Serializable

/**
 * A recorded transaction. `date` is an ISO `YYYY-MM-DD` string on the
 * wire; the service validates it parses as a real calendar date. Whether
 * it counts as income or expense comes from its category's type.
 */
@Serializable
data class Transaction(
    val id: Int,
    val amount: Double,
    val categoryId: Int,
    val date: String,
    val note: String? = null,
)

/** Request body for recording a transaction (the server assigns the id). */
@Serializable
data class NewTransaction(
    val amount: Double,
    val categoryId: Int,
    val date: String,
    val note: String? = null,
)
