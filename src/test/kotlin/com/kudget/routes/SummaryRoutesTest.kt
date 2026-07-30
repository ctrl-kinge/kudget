package com.kudget.routes

import com.kudget.module
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SummaryRoutesTest {
    private suspend fun ApplicationTestBuilder.post(path: String, body: String) =
        client.post(path) {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(body)
        }

    @Test
    fun `summary returns net for the month`() = testApplication {
        application { module() }
        post("/categories", """{"name":"Salary","type":"INCOME"}""")     // id 1
        post("/categories", """{"name":"Rent","type":"EXPENSE"}""")      // id 2
        post("/transactions", """{"amount":5000.0,"categoryId":1,"date":"2011-10-01"}""")
        post("/transactions", """{"amount":1500.0,"categoryId":2,"date":"2011-10-02"}""")

        val res = client.get("/summary?month=2011-10")

        assertEquals(HttpStatusCode.OK, res.status)
        val body = res.bodyAsText()
        assertTrue(body.contains(""""income":5000.0"""))
        assertTrue(body.contains(""""expense":1500.0"""))
        assertTrue(body.contains(""""net":3500.0"""))
    }

    @Test
    fun `summary without a month returns 400`() = testApplication {
        application { module() }
        assertEquals(HttpStatusCode.BadRequest, client.get("/summary").status)
    }

    @Test
    fun `summary with a malformed month returns 400`() = testApplication {
        application { module() }
        assertEquals(HttpStatusCode.BadRequest, client.get("/summary?month=nope").status)
    }
}
