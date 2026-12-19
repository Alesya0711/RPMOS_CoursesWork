package com.example.memorizer.data.repository

import com.example.memorizer.data.remote.AuthApi
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AuthRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: AuthRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()

        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)

        repository = AuthRepository(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun json(code: Int, body: String = "") {
        server.enqueue(
            MockResponse()
                .setResponseCode(code)
                .setHeader("Content-Type", "application/json")
                .setBody(body)
        )
    }

    @Test
    fun login_success_returnsServerResponse() = runBlocking {
        json(200, """{"message":"Вход выполнен","username":"anna","userId":5}""")

        val result = repository.login("anna", "secret123")

        assertTrue(result.isSuccess)
        assertEquals("anna", result.getOrNull()!!.username)
        assertEquals("/api/auth/login", server.takeRequest().path)
    }

    @Test
    fun login_wrongPassword_showsServerMessage() = runBlocking {
        json(401, """{"message":"Неверный логин или пароль"}""")

        val result = repository.login("anna", "wrong")

        assertTrue(result.isFailure)
        assertEquals("Неверный логин или пароль", result.exceptionOrNull()!!.message)
    }

    @Test
    fun login_blockedUser_showsServerMessage() = runBlocking {
        json(403, """{"message":"Учётная запись заблокирована"}""")

        val result = repository.login("anna", "secret123")

        assertEquals("Учётная запись заблокирована", result.exceptionOrNull()!!.message)
    }

    @Test
    fun login_serverDown_reportsConnectionProblem() = runBlocking {
        server.shutdown()

        val result = repository.login("anna", "secret123")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()!!.message!!.startsWith("Не удалось подключиться к серверу"))
    }

    @Test
    fun register_validationError_showsFirstMessage() = runBlocking {
        json(400, """{"message":"Пароли не совпадают","field":"confirmPassword"}""")

        val result = repository.register("anna", "anna@example.com", "secret123", "other")

        assertEquals("Пароли не совпадают", result.exceptionOrNull()!!.message)
    }

    @Test
    fun hasActiveSession_trueOn200() = runBlocking {
        json(200, """{"username":"anna","admin":false}""")

        assertTrue(repository.hasActiveSession())
    }

    @Test
    fun hasActiveSession_falseOn401() = runBlocking {
        json(401, """{"message":"Требуется вход в систему"}""")

        assertFalse(repository.hasActiveSession())
    }

    @Test
    fun hasActiveSession_falseWhenServerUnavailable() = runBlocking {
        server.shutdown()

        assertFalse(repository.hasActiveSession())
    }

    @Test
    fun logout_doesNotThrowWhenServerUnavailable() = runBlocking {
        server.shutdown()

        repository.logout()
    }

    @Test
    fun fetchMe_returnsRoleOfCurrentUser() = runBlocking {
        json(200, """{"username":"admin","admin":true}""")

        val me = repository.fetchMe()

        assertEquals("admin", me!!.username)
        assertTrue(me.admin)
    }

    @Test
    fun fetchMe_isNullWithoutSession() = runBlocking {
        json(401, """{"message":"Требуется вход в систему"}""")

        assertEquals(null, repository.fetchMe())
    }

    @Test
    fun fetchMe_isNullWhenServerUnavailable() = runBlocking {
        server.shutdown()

        assertEquals(null, repository.fetchMe())
    }
}
