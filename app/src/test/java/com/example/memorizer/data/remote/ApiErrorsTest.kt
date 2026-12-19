package com.example.memorizer.data.remote

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class ApiErrorsTest {

    private fun error(code: Int, body: String): Response<Any> =
        Response.error(code, body.toResponseBody("application/json".toMediaType()))

    @Test
    fun usesMessageFromServerJson() {
        val response = error(400, """{"message":"Эта почта уже используется","field":"email"}""")

        assertEquals("Эта почта уже используется", response.errorMessage("Ошибка"))
    }

    @Test
    fun serverMessageWinsOverSessionTextOn401() {
        // Неверный пароль тоже приходит как 401, но с понятным сообщением
        val response = error(401, """{"message":"Неверный логин или пароль"}""")

        assertEquals("Неверный логин или пароль", response.errorMessage("Ошибка авторизации"))
    }

    @Test
    fun emptyBodyOn401MeansExpiredSession() {
        val response = error(401, "")

        assertEquals("Сессия истекла, войдите снова", response.errorMessage("Ошибка"))
    }

    @Test
    fun emptyBodyFallsBackToDefault() {
        assertEquals("Не удалось загрузить", error(500, "").errorMessage("Не удалось загрузить"))
    }

    @Test
    fun htmlBodyFallsBackToDefault() {
        val response = error(500, "<html><body>Error</body></html>")

        assertEquals("Не удалось загрузить", response.errorMessage("Не удалось загрузить"))
    }

    @Test
    fun jsonWithoutMessageFallsBackToDefault() {
        val response = error(400, """{"error":"Bad Request"}""")

        assertEquals("Ошибка", response.errorMessage("Ошибка"))
    }

    @Test
    fun blankMessageFallsBackToDefault() {
        val response = error(400, """{"message":"  "}""")

        assertEquals("Ошибка", response.errorMessage("Ошибка"))
    }
}
