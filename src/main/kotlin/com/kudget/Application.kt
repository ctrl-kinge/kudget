package com.kudget

import com.kudget.error.ValidationException
import com.kudget.model.ErrorResponse
import com.kudget.repository.InMemoryCategoryRepository
import com.kudget.repository.InMemoryTransactionRepository
import com.kudget.routes.categoryRoutes
import com.kudget.routes.transactionRoutes
import com.kudget.service.CategoryService
import com.kudget.service.TransactionService
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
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
        // Domain validation failures become 400s here, so routes and
        // services never touch HTTP status codes. Expanded in Phase 4.
        exception<ValidationException> { call, cause ->
            call.respond(
                HttpStatusCode.BadRequest,
                ErrorResponse(cause.message ?: "invalid request"),
            )
        }
    }

    // Both services share one category repository so transactions can
    // validate against the same categories the category routes create.
    val categoryRepository = InMemoryCategoryRepository()
    val transactionRepository = InMemoryTransactionRepository()
    val categoryService = CategoryService(categoryRepository)
    val transactionService = TransactionService(transactionRepository, categoryRepository)

    routing {
        get("/health") {
            call.respond(HealthStatus("ok"))
        }
        categoryRoutes(categoryService)
        transactionRoutes(transactionService)
    }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}
