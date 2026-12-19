package com.example.memorizer.data.repository

import com.example.memorizer.data.remote.AuthApi
import com.example.memorizer.data.remote.errorMessage
import com.example.memorizer.data.remote.model.AuthResponse
import com.example.memorizer.data.remote.model.LoginRequest
import com.example.memorizer.data.remote.model.MeResponse
import com.example.memorizer.data.remote.model.RegisterRequest

/**
 * Репозиторий для авторизации и управления пользовательской сессией.
 */
class AuthRepository(
    private val authApi: AuthApi
) {

    /**
     * Выполняет вход пользователя в систему.
     *
     * @param username имя пользователя.
     * @param password пароль.
     * @return результат авторизации.
     */
    suspend fun login(
        username: String,
        password: String
    ): Result<AuthResponse> {
        return try {
            val response = authApi.login(
                LoginRequest(username, password)
            )

            if (response.isSuccessful) {
                Result.success(
                    response.body()
                        ?: AuthResponse("Авторизация прошла успешно")
                )
            } else {
                val message = response.errorMessage("Ошибка авторизации")

                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Не удалось подключиться к серверу: ${e.message}")
            )
        }
    }

    /**
     * Регистрирует нового пользователя.
     *
     * @param username имя пользователя.
     * @param email адрес электронной почты.
     * @param password пароль.
     * @param confirmPassword подтверждение пароля.
     * @return результат регистрации.
     */
    suspend fun register(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Result<AuthResponse> {
        return try {
            val response = authApi.register(
                RegisterRequest(
                    username = username,
                    email = email,
                    password = password,
                    confirmPassword = confirmPassword
                )
            )

            if (response.isSuccessful) {
                Result.success(
                    response.body()
                        ?: AuthResponse("Регистрация прошла успешно")
                )
            } else {
                val message = response.errorMessage("Ошибка регистрации")

                Result.failure(Exception(message))
            }
        } catch (e: Exception) {
            Result.failure(
                Exception("Не удалось подключиться к серверу: ${e.message}")
            )
        }
    }

    /** Текущий пользователь, если сессия жива (и его роль), иначе null. */
    suspend fun fetchMe(): MeResponse? {
        return try {
            val response = authApi.me()
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            null
        }
    }

    /** Жива ли сессия с прошлого запуска. true — можно сразу открывать главный экран. */
    suspend fun hasActiveSession(): Boolean {
        return try {
            authApi.me().isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    /** Завершает сессию на сервере; ошибки сети не мешают выйти локально. */
    suspend fun logout() {
        try {
            authApi.logout()
        } catch (e: Exception) {
            // сервер недоступен — сессия всё равно будет забыта на устройстве
        }
    }
}