package com.kudget.routes

import com.kudget.module
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TransactionRoutesTest {
    private suspend fun ApplicationTestBuilder.postJson(path: String, body: String): HttpResponse =
        client.post(path) {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(body)
        }

    /** Seeds category id 1 so transactions have something to reference. */
    private suspend fun ApplicationTestBuilder.seedCategory() =
        postJson("/categories", """{"name":"Groceries","type":"EXPENSE"}""")

    private fun txBody(amount: Double, catId: Int, date: String) =
        """{"amount":$amount,"categoryId":$catId,"date":"$date"}"""

    @Test
    fun `post creates a transaction and returns 201`() = testApplication {
        application { module() }
        seedCategory()

        val res = postJson("/transactions", txBody(42.5, 1, "2011-10-15"))

        assertEquals(HttpStatusCode.Created, res.status)
        assertTrue(res.bodyAsText().contains(""""amount":42.5"""))
    }

    @Test
    fun `post with a non-positive amount returns 400`() = testApplication {
        application { module() }
        seedCategory()

        val res = postJson("/transactions", txBody(0.0, 1, "2011-10-15"))

        assertEquals(HttpStatusCode.BadRequest, res.status)
    }

    @Test
    fun `post referencing an unknown category returns 400`() = testApplication {
        application { module() }
        // no category seeded

        val res = postJson("/transactions", txBody(10.0, 999, "2011-10-15"))

        assertEquals(HttpStatusCode.BadRequest, res.status)
    }

    @Test
    fun `get filters transactions by month`() = testApplication {
        application { module() }
        seedCategory()
        postJson("/transactions", txBody(10.0, 1, "2011-10-15"))
        postJson("/transactions", txBody(20.0, 1, "2011-11-02"))

        val res = client.get("/transactions?month=2011-10")

        assertEquals(HttpStatusCode.OK, res.status)
        val body = res.bodyAsText()
        assertTrue(body.contains("2011-10-15"))
        assertTrue(!body.contains("2011-11-02"))
    }

    @Test
    fun `get with a malformed month returns 400`() = testApplication {
        application { module() }

        val res = client.get("/transactions?month=2011-1")

        assertEquals(HttpStatusCode.BadRequest, res.status)
    }

    @Test
    fun `delete removes a transaction`() = testApplication {
        application { module() }
        seedCategory()
        postJson("/transactions", txBody(10.0, 1, "2011-10-15"))

        assertEquals(HttpStatusCode.NoContent, client.delete("/transactions/1").status)
        assertEquals(HttpStatusCode.NotFound, client.delete("/transactions/1").status)
    }
}
