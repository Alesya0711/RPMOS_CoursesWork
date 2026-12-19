package com.example.memorizer.data.remote.model

/**
 * Данные для входа пользователя в приложение.
 *
 * @property username имя пользователя
 * @property password пароль пользователя
 */
data class LoginRequest(
    val username: String,
    val password: String
)

/**
 * Данные для регистрации нового пользователя.
 *
 * @property username имя пользователя
 * @property email адрес электронной почты
 * @property password пароль
 * @property confirmPassword подтверждение пароля
 */
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)

/**
 * Ответ сервера на запрос авторизации или регистрации.
 *
 * @property message сообщение о результате операции
 * @property username имя пользователя
 * @property userId идентификатор пользователя
 */
data class AuthResponse(
    val message: String,
    val username: String? = null,
    val userId: Long? = null
)

/**
 * Информация о текущем авторизованном пользователе.
 *
 * @property username имя пользователя
 * @property admin признак наличия прав администратора
 */
data class MeResponse(
    val username: String,
    val admin: Boolean = false
)