package com.kudget.routes

import com.kudget.model.ErrorResponse
import com.kudget.model.NewTransaction
import com.kudget.service.TransactionService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

/** /transactions endpoints — thin, delegating to TransactionService. */
fun Route.transactionRoutes(service: TransactionService) {
    route("/transactions") {
        post {
            val created = service.create(call.receive<NewTransaction>())
            call.respond(HttpStatusCode.Created, created)
        }

        get {
            val month = call.request.queryParameters["month"]
            call.respond(service.list(month))
        }

        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@delete call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("id must be an integer"),
                )
            if (service.delete(id)) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respond(HttpStatusCode.NotFound, ErrorResponse("transaction $id not found"))
            }
        }
    }
}
