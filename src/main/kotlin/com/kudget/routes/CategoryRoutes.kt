package com.kudget.routes

import com.kudget.model.ErrorResponse
import com.kudget.model.NewCategory
import com.kudget.service.CategoryService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

/**
 * /categories endpoints. Routes stay thin: parse the request, call the
 * service, map the result to a status. Validation failures surface as
 * exceptions handled by StatusPages.
 */
fun Route.categoryRoutes(service: CategoryService) {
    route("/categories") {
        post {
            val created = service.create(call.receive<NewCategory>())
            call.respond(HttpStatusCode.Created, created)
        }

        get {
            call.respond(service.list())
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
                call.respond(HttpStatusCode.NotFound, ErrorResponse("category $id not found"))
            }
        }
    }
}
