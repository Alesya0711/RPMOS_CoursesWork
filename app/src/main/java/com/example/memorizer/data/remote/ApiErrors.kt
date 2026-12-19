package com.example.memorizer.data.remote

import com.google.gson.JsonParser
import retrofit2.Response
import java.io.IOException

/**
 * Извлекает понятное пользователю сообщение из ответа сервера.
 * Сервер возвращает JSON с полями message и field.
 *
 * @param default сообщение об ошибке по умолчанию.
 * @return текст ошибки для отображения пользователю.
 */
fun <T> Response<T>.errorMessage(default: String): String {
    val raw = try {
        errorBody()?.string()
    } catch (e: Exception) {
        null
    }

    val fallback = when (code()) {
        401 -> "Сессия истекла, войдите снова"
        403 -> "Недостаточно прав для этого действия"
        else -> default
    }

    if (raw.isNullOrBlank()) {
        return fallback
    }

    return try {
        JsonParser.parseString(raw).asJsonObject
            .get("message")
            ?.asString
            ?.takeIf { it.isNotBlank() }
            ?: fallback
    } catch (e: Exception) {
        fallback
    }
}

/**
 * Формирует понятное пользователю сообщение на основе исключения.
 * Ошибки подключения заменяются соответствующим текстом.
 *
 * @param default сообщение по умолчанию.
 * @return текст ошибки для отображения пользователю.
 */
fun Throwable.userMessage(default: String): String =
    if (this is IOException) "Нет подключения к серверу" else (message ?: default)