package com.kudget.routes

import com.kudget.module
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CategoryRoutesTest {
    private fun jsonBody(name: String, type: String) =
        """{"name":"$name","type":"$type"}"""

    @Test
    fun `post creates a category and returns 201`() = testApplication {
        application { module() }

        val res = client.post("/categories") {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(jsonBody("Groceries", "EXPENSE"))
        }

        assertEquals(HttpStatusCode.Created, res.status)
        assertTrue(res.bodyAsText().contains(""""name":"Groceries""""))
    }

    @Test
    fun `post with a blank name returns 400`() = testApplication {
        application { module() }

        val res = client.post("/categories") {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(jsonBody("   ", "EXPENSE"))
        }

        assertEquals(HttpStatusCode.BadRequest, res.status)
    }

    @Test
    fun `get lists created categories`() = testApplication {
        application { module() }

        client.post("/categories") {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(jsonBody("Rent", "EXPENSE"))
        }
        client.post("/categories") {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(jsonBody("Salary", "INCOME"))
        }

        val res = client.get("/categories")
        assertEquals(HttpStatusCode.OK, res.status)
        val body = res.bodyAsText()
        assertTrue(body.contains("Rent"))
        assertTrue(body.contains("Salary"))
    }

    @Test
    fun `delete removes a category then it is gone`() = testApplication {
        application { module() }

        val created = client.post("/categories") {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(jsonBody("Rent", "EXPENSE"))
        }
        // first (and only) category gets id 1
        val del = client.delete("/categories/1")
        assertEquals(HttpStatusCode.NoContent, del.status)

        assertTrue(created.status == HttpStatusCode.Created)
        assertTrue(!client.get("/categories").bodyAsText().contains("Rent"))
    }

    @Test
    fun `delete of an unknown id returns 404`() = testApplication {
        application { module() }

        val res = client.delete("/categories/999")
        assertEquals(HttpStatusCode.NotFound, res.status)
    }

    @Test
    fun `delete with a non-integer id returns 400`() = testApplication {
        application { module() }

        val res = client.delete("/categories/abc")
        assertEquals(HttpStatusCode.BadRequest, res.status)
    }
}
