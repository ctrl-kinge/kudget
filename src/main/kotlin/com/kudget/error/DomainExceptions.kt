package com.kudget.error

/**
 * Thrown by services when a request is well-formed but semantically
 * invalid (e.g. a blank name). Mapped to HTTP 400 by StatusPages, so
 * routes and services never touch HTTP status codes themselves.
 */
class ValidationException(message: String) : RuntimeException(message)
