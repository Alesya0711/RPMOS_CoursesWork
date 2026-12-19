package com.example.memorizer.data.remote

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

/**
 * Хранилище cookie пользовательской сессии.
 * Сохраняет и восстанавливает JSESSIONID для запросов к серверу.
 */
class SessionCookieJar(context: Context) : CookieJar {

    private val preferences = context.applicationContext
        .getSharedPreferences("auth_session", Context.MODE_PRIVATE)

    /**
     * Сохраняет идентификатор сессии и адрес сервера из ответа.
     *
     * @param url адрес сервера.
     * @param cookies список полученных cookie.
     */
    override fun saveFromResponse(
        url: HttpUrl,
        cookies: List<Cookie>
    ) {
        val sessionCookie = cookies.firstOrNull {
            it.name == "JSESSIONID"
        }

        if (sessionCookie != null) {
            preferences.edit()
                .putString("session_id", sessionCookie.value)
                .putString("session_host", url.host)
                .apply()
        }
    }

    /** Удаляет сохранённую сессию. */
    fun clear() {
        preferences.edit().clear().apply()
    }

    /**
     * Восстанавливает cookie для отправки HTTP-запроса.
     *
     * @param url адрес запрашиваемого сервера.
     * @return список cookie для запроса.
     */
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val sessionId = preferences.getString("session_id", null)
        val savedHost = preferences.getString("session_host", null)

        if (sessionId == null || savedHost != url.host) {
            return emptyList()
        }

        return listOf(
            Cookie.Builder()
                .name("JSESSIONID")
                .value(sessionId)
                .hostOnlyDomain(url.host)
                .path("/")
                .build()
        )
    }
}