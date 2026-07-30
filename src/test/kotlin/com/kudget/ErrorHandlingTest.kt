package com.kudget

import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class ErrorHandlingTest {
    @Test
    fun `malformed json body returns 400 not 500`() = testApplication {
        application { module() }

        val res = client.post("/categories") {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody("{ this is not json ")
        }

        assertEquals(HttpStatusCode.BadRequest, res.status)
    }

    @Test
    fun `body missing a required field returns 400`() = testApplication {
        application { module() }

        val res = client.post("/categories") {
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody("""{"name":"Groceries"}""") // no "type"
        }

        assertEquals(HttpStatusCode.BadRequest, res.status)
    }
}
