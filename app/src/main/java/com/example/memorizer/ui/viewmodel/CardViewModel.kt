package com.example.memorizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.memorizer.data.remote.userMessage
import com.example.memorizer.data.remote.model.CardForm
import com.example.memorizer.data.remote.model.CardTypeView
import com.example.memorizer.data.remote.model.CardView
import com.example.memorizer.data.repository.CardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Состояние пользовательского интерфейса управления карточками.
 *
 * @property cards список карточек выбранной колоды.
 * @property cardTypes список доступных типов карточек.
 * @property favorites список избранных карточек пользователя.
 * @property isLoading признак выполнения загрузки данных.
 * @property error сообщение об ошибке.
 */
data class CardUiState(
    val cards: List<CardView> = emptyList(),
    val cardTypes: List<CardTypeView> = emptyList(),
    val favorites: List<CardView> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel для управления карточками и избранным.
 *
 * Обеспечивает загрузку, создание, редактирование и удаление карточек,
 * а также управление избранными карточками пользователя.
 *
 * @param application контекст приложения.
 */
class CardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CardRepository(application.applicationContext)

    /** Текущее состояние пользовательского интерфейса карточек. */
    val uiState = MutableStateFlow(CardUiState())

    /**
     * Загружает карточки выбранной колоды и доступные типы карточек.
     *
     * @param deckId идентификатор колоды.
     */
    fun loadCards(deckId: Long) {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val cards = repository.getCards(deckId)
                val types = repository.getCardTypes()

                uiState.value = uiState.value.copy(
                    cards = cards,
                    cardTypes = types,
                    isLoading = false
                )
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить карточки")
                )
            }
        }
    }

    /**
     * Создаёт карточку. Ошибку сервера (например, «Укажите эталонный ответ») можно показать
     * прямо в диалоге через onError; без onError она выводится на экране колоды.
     *
     * @param deckId идентификатор колоды, в которую добавляется карточка.
     * @param form данные создаваемой карточки.
     * @param onError callback для передачи сообщения об ошибке.
     * @param onSuccess callback, вызываемый после успешного создания карточки.
     */
    fun createCard(
        deckId: Long,
        form: CardForm,
        onError: ((String) -> Unit)? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.createCard(deckId, form)
                loadCards(deckId)
                onSuccess()
            } catch (e: Exception) {
                reportError(e.userMessage("Не удалось создать карточку"), onError)
            }
        }
    }

    /**
     * Обновляет данные существующей карточки.
     *
     * После успешного изменения повторно загружает карточки колоды.
     *
     * @param deckId идентификатор колоды.
     * @param cardId идентификатор редактируемой карточки.
     * @param form новые данные карточки.
     * @param onError callback для передачи сообщения об ошибке.
     * @param onSuccess callback, вызываемый после успешного обновления.
     */
    fun updateCard(
        deckId: Long,
        cardId: Long,
        form: CardForm,
        onError: ((String) -> Unit)? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                repository.updateCard(cardId, form)
                loadCards(deckId)
                onSuccess()
            } catch (e: Exception) {
                reportError(e.userMessage("Не удалось обновить карточку"), onError)
            }
        }
    }

    /** Загружает данные карточки для формы редактирования. */
    /**
     * Загружает данные карточки и передаёт их в callback для заполнения формы редактирования.
     *
     * @param cardId идентификатор карточки.
     * @param onLoaded callback, получающий данные карточки в виде CardForm.
     */
    fun loadCardForEdit(cardId: Long, onLoaded: (CardForm) -> Unit) {
        viewModelScope.launch {
            try {
                onLoaded(repository.getCard(cardId))
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    error = e.userMessage("Не удалось загрузить карточку")
                )
            }
        }
    }

    /**
     * Передаёт сообщение об ошибке в callback или сохраняет его в состоянии интерфейса.
     *
     * @param message текст ошибки.
     * @param onError callback для обработки ошибки; если null, сообщение сохраняется в uiState.
     */
    private fun reportError(message: String, onError: ((String) -> Unit)?) {
        if (onError != null) {
            onError(message)
        } else {
            uiState.value = uiState.value.copy(error = message)
        }
    }

    /** Избранные карточки пользователя из всех колод. */
    /**
     * Загружает список избранных карточек пользователя.
     */
    fun loadFavorites() {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true, error = null)

            try {
                uiState.value = uiState.value.copy(
                    favorites = repository.getFavorites(),
                    isLoading = false
                )
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить избранное")
                )
            }
        }
    }

    /** Убирает карточку из избранного на экране избранного. */
    /**
     * Удаляет карточку из избранного и обновляет список избранных карточек.
     *
     * @param cardId идентификатор карточки.
     */
    fun removeFromFavorites(cardId: Long) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(cardId)
                loadFavorites()
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    error = e.userMessage("Не удалось изменить избранное")
                )
            }
        }
    }

    /**
     * Удаляет карточку из колоды и обновляет список карточек.
     *
     * @param deckId идентификатор колоды.
     * @param cardId идентификатор удаляемой карточки.
     */
    fun deleteCard(deckId: Long, cardId: Long) {
        viewModelScope.launch {
            try {
                repository.deleteCard(cardId)
                loadCards(deckId)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    error = e.userMessage("Не удалось удалить карточку")
                )
            }
        }
    }

    /**
     * Изменяет состояние избранного для карточки.
     *
     * После выполнения операции повторно загружает карточки колоды.
     *
     * @param deckId идентификатор колоды.
     * @param cardId идентификатор карточки.
     */
    fun toggleFavorite(deckId: Long, cardId: Long) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(cardId)
                loadCards(deckId)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    error = e.userMessage("Не удалось изменить избранное")
                )
            }
        }
    }

    /**
     * Очищает сообщение об ошибке в состоянии интерфейса.
     */
    fun clearError() {
        uiState.value = uiState.value.copy(error = null)
    }
}