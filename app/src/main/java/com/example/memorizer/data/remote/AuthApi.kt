package com.example.memorizer.data.remote

import com.example.memorizer.data.remote.model.AuthResponse
import com.example.memorizer.data.remote.model.LoginRequest
import com.example.memorizer.data.remote.model.MeResponse
import com.example.memorizer.data.remote.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * API авторизации и управления пользовательской сессией.
 */
interface AuthApi {

    /**
     * Регистрирует нового пользователя.
     *
     * @param request данные регистрации.
     * @return ответ с данными авторизации.
     */
    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    /**
     * Выполняет вход пользователя в систему.
     *
     * @param request данные для входа.
     * @return ответ с данными авторизации.
     */
    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    /**
     * Проверяет состояние текущей пользовательской сессии.
     *
     * @return ответ с информацией о текущем пользователе.
     */
    @GET("api/auth/me")
    suspend fun me(): Response<MeResponse>

    /**
     * Завершает текущую пользовательскую сессию.
     *
     * @return HTTP-ответ с результатом операции.
     */
    @POST("api/auth/logout")
    suspend fun logout(): Response<Unit>
}