package com.kudget.model

import kotlinx.serialization.Serializable

/** Uniform JSON error body: {"error": "..."}. */
@Serializable
data class ErrorResponse(val error: String)
