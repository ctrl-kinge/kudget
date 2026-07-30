package com.kudget

import com.kudget.error.ValidationException
import com.kudget.model.ErrorResponse
import com.kudget.repository.InMemoryCategoryRepository
import com.kudget.repository.InMemoryTransactionRepository
import com.kudget.routes.categoryRoutes
import com.kudget.routes.summaryRoutes
import com.kudget.routes.transactionRoutes
import com.kudget.service.CategoryService
import com.kudget.service.SummaryService
import com.kudget.service.TransactionService
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

@Serializable
data class HealthStatus(val status: String)

/** Ktor application module — wiring lives here so tests can load it directly. */
fun Application.module() {
    install(ContentNegotiation) {
        json()
    }
    install(StatusPages) {
        // Domain validation failures → 400, so routes and services never
        // touch HTTP status codes.
        exception<ValidationException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse(cause.message ?: "invalid request"),
            )
        }
        // Malformed or incomplete request bodies (Ktor's receive<T>()
        // failing to deserialize) → 400, not a leaked 500.
        exception<BadRequestException> { call, _ ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse("malformed or invalid request body"),
            )
        }
        // Anything unexpected → a clean 500 with no internal detail.
        exception<Throwable> { call, _ ->
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("internal server error"),
            )
        }
    }

    // Both services share one category repository so transactions can
    // validate against the same categories the category routes create.
    val categoryRepository = InMemoryCategoryRepository()
    val transactionRepository = InMemoryTransactionRepository()
    val categoryService = CategoryService(categoryRepository)
    val transactionService = TransactionService(transactionRepository, categoryRepository)
    val summaryService = SummaryService(transactionService, categoryRepository)

    routing {
        get("/health") {
            call.respond(HealthStatus("ok"))
        }
        categoryRoutes(categoryService)
        transactionRoutes(transactionService)
        summaryRoutes(summaryService)
    }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}
