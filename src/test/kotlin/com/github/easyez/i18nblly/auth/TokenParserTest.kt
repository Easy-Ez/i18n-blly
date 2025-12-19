package com.github.easyez.i18nblly.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TokenParserTest {

    @Test
    fun `test extract token from json body`() {
        val body = """{"token":"eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJiUVJJakd5QjZMX1dJODd1ZW81dGhKdUdGNXZoZGdNc3NFZDNiLXd6WjY4In0.payload.signature"}"""
        val token = LoginService.extractToken(null, body)
        assertEquals("eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJiUVJJakd5QjZMX1dJODd1ZW81dGhKdUdGNXZoZGdNc3NFZDNiLXd6WjY4In0.payload.signature", token)
    }

    @Test
    fun `test extract token from query parameters`() {
        val query = "token=abc-123&other=val"
        val token = LoginService.extractToken(query, null)
        assertEquals("abc-123", token)
    }

    @Test
    fun `test extract token from query parameters with access_token`() {
        val query = "access_token=def-456"
        val token = LoginService.extractToken(query, "")
        assertEquals("def-456", token)
    }

    @Test
    fun `test returns null when no token found`() {
        val query = "other=val"
        val body = """{"foo":"bar"}"""
        val token = LoginService.extractToken(query, body)
        assertNull(token)
    }
}
