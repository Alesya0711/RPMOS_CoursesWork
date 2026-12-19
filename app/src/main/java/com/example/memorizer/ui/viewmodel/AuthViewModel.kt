package com.example.memorizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.memorizer.data.remote.RetrofitClient
import com.example.memorizer.data.repository.AuthRepository
import com.example.memorizer.data.local.ResponseCache
import com.example.memorizer.reminder.ReminderScheduler
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Состояние пользовательского интерфейса авторизации.
 *
 * @property isLoading признак выполнения запроса авторизации или регистрации.
 * @property message сообщение для отображения пользователю.
 * @property loginSuccess признак успешной авторизации.
 * @property registrationSuccess признак успешной регистрации.
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val loginSuccess: Boolean = false,
    val registrationSuccess: Boolean = false
)

/**
 * ViewModel для управления авторизацией, регистрацией и пользовательской сессией.
 *
 * Обеспечивает взаимодействие с репозиторием авторизации, хранит состояние
 * пользователя и определяет начальный экран приложения.
 *
 * @param application контекст приложения.
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(
        RetrofitClient.createAuthApi(application)
    )

    /** Текущее состояние операций авторизации и регистрации. */
    var state by mutableStateOf(AuthUiState())
        private set

    /** Стартовый экран: null, пока проверяется сессия, затем "home" или "login". */
    var startDestination by mutableStateOf<String?>(null)
        private set

    /** Роль текущего пользователя: администратор видит панель управления. */
    var isAdmin by mutableStateOf(false)
        private set

    /** Имя пользователя, выполнившего вход. */
    var currentUsername by mutableStateOf("")
        private set

    /**
     * Проверяет наличие действующей пользовательской сессии при создании ViewModel.
     *
     * По результатам проверки определяет роль пользователя и начальный экран приложения.
     */
    init {
        viewModelScope.launch {
            val me = repository.fetchMe()
            isAdmin = me?.admin == true
            currentUsername = me?.username.orEmpty()
            startDestination = if (me != null) "home" else "login"
        }
    }

    /**
     * Выполняет выход из учётной записи.
     *
     * Завершает пользовательскую сессию, отменяет напоминания, очищает локальный кэш
     * и сбрасывает состояние авторизации.
     *
     * @param onDone callback, вызываемый после завершения выхода.
     */
    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            RetrofitClient.clearSession(getApplication<Application>())
            // После выхода напоминать не нужно; при следующем входе задача поставится снова
            ReminderScheduler.cancel(getApplication<Application>())
            ResponseCache.get(getApplication<Application>()).clear()
            state = AuthUiState()
            isAdmin = false
            currentUsername = ""
            onDone()
        }
    }

    /**
     * Выполняет авторизацию пользователя.
     *
     * Во время запроса блокирует повторный запуск операции. При успешном входе
     * очищает кэш предыдущего пользователя и получает сведения о текущем аккаунте.
     *
     * @param username логин пользователя.
     * @param password пароль пользователя.
     */
    fun login(username: String, password: String) {
        if (state.isLoading) return

        state = AuthUiState(isLoading = true)

        viewModelScope.launch {
            val result = repository.login(username, password)

            // Копии данных принадлежат прежнему пользователю, поэтому при новом входе их удаляем
            if (result.isSuccess) {
                ResponseCache.get(getApplication<Application>()).clear()

                val me = repository.fetchMe()
                isAdmin = me?.admin == true
                currentUsername = me?.username ?: username
            }

            state = result.fold(
                onSuccess = {
                    AuthUiState(
                        loginSuccess = true,
                        message = it.message
                    )
                },
                onFailure = {
                    AuthUiState(message = it.message ?: "Ошибка авторизации")
                }
            )
        }
    }

    /**
     * Регистрирует нового пользователя.
     *
     * Во время выполнения запроса обновляет состояние интерфейса и сохраняет
     * результат операции в виде сообщения об успехе или ошибке.
     *
     * @param username логин нового пользователя.
     * @param email адрес электронной почты.
     * @param password пароль пользователя.
     * @param confirmPassword подтверждение пароля.
     */
    fun register(
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        if (state.isLoading) return

        state = AuthUiState(isLoading = true)

        viewModelScope.launch {
            val result = repository.register(
                username,
                email,
                password,
                confirmPassword
            )

            state = result.fold(
                onSuccess = {
                    AuthUiState(
                        registrationSuccess = true,
                        message = it.message
                    )
                },
                onFailure = {
                    AuthUiState(message = it.message ?: "Ошибка регистрации")
                }
            )
        }
    }

    /**
     * Сбрасывает состояние авторизации и регистрации.
     *
     * Используется, например, при закрытии диалогов или переходе между экранами.
     */
    fun clearState() {
        state = AuthUiState()
    }
}