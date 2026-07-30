package com.kudget.routes

import com.kudget.service.SummaryService
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

/** GET /summary?month=YYYY-MM — the month's rolled-up totals. */
fun Route.summaryRoutes(service: SummaryService) {
    get("/summary") {
        val month = call.request.queryParameters["month"]
        call.respond(service.summary(month))
    }
}
