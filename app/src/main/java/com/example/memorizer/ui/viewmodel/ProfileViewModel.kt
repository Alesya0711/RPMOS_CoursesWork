package com.example.memorizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.memorizer.data.remote.userMessage
import com.example.memorizer.data.remote.model.ProfileForm
import com.example.memorizer.data.remote.model.ProfileView
import com.example.memorizer.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Состояние пользовательского интерфейса для просмотра и редактирования профиля.
 *
 * @property profile данные профиля пользователя.
 * @property form текущие настройки профиля.
 * @property isLoading признак загрузки данных.
 * @property isSaving признак сохранения настроек.
 * @property error сообщение об ошибке.
 * @property message информационное сообщение для пользователя.
 */
data class ProfileUiState(
    val profile: ProfileView? = null,
    val form: ProfileForm? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

/**
 * ViewModel для управления профилем и настройками пользователя.
 *
 * Обеспечивает загрузку профиля, проверку и сохранение настроек,
 * а также сброс состояния при выходе из аккаунта.
 *
 * @param application экземпляр приложения для инициализации репозитория.
 */
class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProfileRepository(application.applicationContext)

    /** Внутреннее изменяемое состояние экрана профиля. */
    private val _uiState = MutableStateFlow(ProfileUiState())

    /** Состояние экрана профиля, доступное для наблюдения. */
    val uiState: StateFlow<ProfileUiState> = _uiState

    /** Загружает профиль и настройки. */
    fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val profile = repository.getProfile()
                val form = repository.getSettings()

                _uiState.value = _uiState.value.copy(
                    profile = profile,
                    // Сервер может вернуть время с секундами (09:00:00), оставляем HH:mm
                    form = form.copy(reminderTime = form.reminderTime?.take(5)),
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить профиль")
                )
            }
        }
    }

    /** Проверяет поля на устройстве и отправляет настройки на сервер. */
    fun save(email: String, dailyNewCards: String, remindersEnabled: Boolean, reminderTime: String) {
        val problem = ProfileValidation.validate(email, dailyNewCards, remindersEnabled, reminderTime)
        val cards = dailyNewCards.trim().toIntOrNull()

        if (problem != null || cards == null) {
            _uiState.value = _uiState.value.copy(error = problem, message = null)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null, message = null)

            try {
                val profile = repository.updateSettings(
                    ProfileForm(
                        email = email.trim(),
                        dailyNewCards = cards,
                        remindersEnabled = remindersEnabled,
                        reminderTime = reminderTime.trim().ifBlank { null }
                    )
                )

                // Перечитываем настройки: сервер мог подставить время по умолчанию
                val form = repository.getSettings()

                _uiState.value = _uiState.value.copy(
                    profile = profile,
                    form = form.copy(reminderTime = form.reminderTime?.take(5)),
                    isSaving = false,
                    message = "Настройки сохранены"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = e.userMessage("Не удалось сохранить настройки")
                )
            }
        }
    }

    /** Сбрасывает сообщения об ошибке и успешном выполнении операций. */
    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, message = null)
    }

    /** Сбрасывает данные при выходе из аккаунта. */
    fun reset() {
        _uiState.value = ProfileUiState()
    }
}