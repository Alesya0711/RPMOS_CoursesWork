package com.example.memorizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.memorizer.data.remote.userMessage
import com.example.memorizer.data.local.ConnectionState
import com.example.memorizer.data.remote.model.DeckForm
import com.example.memorizer.data.remote.model.DeckView
import com.example.memorizer.data.repository.CardRepository
import com.example.memorizer.data.repository.DeckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Состояние пользовательского интерфейса для работы с учебными колодами.
 *
 * @property myDecks список колод, созданных пользователем.
 * @property publicDecks список общедоступных колод.
 * @property currentDeck колода, открытая на экране подробностей.
 * @property isLoading признак выполнения операции загрузки.
 * @property error сообщение об ошибке, если она возникла.
 */
data class DeckUiState(
    val myDecks: List<DeckView> = emptyList(),
    val publicDecks: List<DeckView> = emptyList(),
    /** Колода, открытая на экране подробностей. */
    val currentDeck: DeckView? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel для управления учебными колодами.
 *
 * Обеспечивает загрузку, создание, изменение и удаление колод,
 * управление подписками и подготовку данных для офлайн-доступа.
 *
 * @param application экземпляр приложения для инициализации репозиториев.
 */
class DeckViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DeckRepository(application.applicationContext)
    private val cardRepository = CardRepository(application.applicationContext)

    /** Текущее состояние интерфейса, доступное для наблюдения. */
    var uiState = MutableStateFlow(DeckUiState())
        private set

    /**
     * Загружает личные и общедоступные колоды пользователя.
     *
     * После успешной загрузки при наличии подключения подготавливает
     * данные личных колод для последующего офлайн-доступа.
     */
    fun loadDecks() {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val myDecks = repository.getMyDecks()
                val publicDecks = repository.getPublicDecks()

                uiState.value = uiState.value.copy(
                    myDecks = myDecks,
                    publicDecks = publicDecks,
                    isLoading = false
                )

                if (!ConnectionState.status.value.offline) {
                    prefetchForOffline(myDecks)
                }
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить колоды")
                )
            }
        }
    }

    /**
     * Фоном подгружает карточки своих колод: так они остаются доступны без интернета.
     * Ошибки здесь не показываются, это только подготовка.
     */
    private fun prefetchForOffline(decks: List<DeckView>) {
        viewModelScope.launch {
            try {
                cardRepository.getCardTypes()
                cardRepository.getFavorites()
                decks.filter { it.cardCount > 0 }
                    .take(PREFETCH_LIMIT)
                    .forEach { cardRepository.getCards(it.id) }
            } catch (e: Exception) {
                // не удалось подготовить данные — в этом случае офлайн будет доступно меньше
            }
        }
    }

    /** Загружает одну колоду для экрана подробностей. */
    fun loadDeck(id: Long) {
        viewModelScope.launch {
            try {
                val deck = repository.getDeck(id)
                uiState.value = uiState.value.copy(currentDeck = deck)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    error = e.userMessage("Не удалось загрузить колоду")
                )
            }
        }
    }

    /**
     * Создаёт новую учебную колоду.
     *
     * @param title название колоды.
     * @param description описание колоды.
     * @param publicDeck признак общедоступности колоды.
     * @param systemDeck признак системной колоды.
     * @param onSuccess действие, выполняемое после успешного создания.
     */
    fun createDeck(
        title: String,
        description: String,
        publicDeck: Boolean,
        systemDeck: Boolean = false,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true, error = null)

            try {
                repository.createDeck(
                    DeckForm(
                        title = title,
                        description = description.ifBlank { null },
                        publicDeck = publicDeck,
                        // Флаг учитывается сервером только для администратора
                        systemDeck = systemDeck
                    )
                )
                loadDecks()
                onSuccess()
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось создать колоду")
                )
            }
        }
    }

    /**
     * Изменяет параметры существующей колоды.
     *
     * @param deck колода, данные которой необходимо изменить.
     * @param title новое название колоды.
     * @param description новое описание колоды.
     * @param publicDeck новый признак общедоступности.
     * @param systemDeck новый признак системной колоды.
     * @param onSuccess действие, выполняемое после успешного обновления.
     */
    fun updateDeck(
        deck: DeckView,
        title: String,
        description: String,
        publicDeck: Boolean,
        systemDeck: Boolean = deck.systemDeck,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            uiState.value = uiState.value.copy(isLoading = true, error = null)

            try {
                val updated = repository.updateDeck(
                    deck.id,
                    DeckForm(
                        title = title,
                        description = description.ifBlank { null },
                        publicDeck = publicDeck,
                        systemDeck = systemDeck
                    )
                )
                uiState.value = uiState.value.copy(currentDeck = updated)
                loadDecks()
                onSuccess()
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось сохранить колоду")
                )
            }
        }
    }

    /**
     * Удаляет колоду по её идентификатору.
     *
     * @param id идентификатор удаляемой колоды.
     * @param onSuccess действие, выполняемое после успешного удаления.
     */
    fun deleteDeck(id: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.deleteDeck(id)
                loadDecks()
                onSuccess()
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    error = e.userMessage("Не удалось удалить колоду")
                )
            }
        }
    }

    /**
     * Оформляет подписку пользователя на общедоступную колоду.
     *
     * @param id идентификатор колоды.
     */
    fun subscribe(id: Long) {
        viewModelScope.launch {
            try {
                repository.subscribe(id)
                refreshAfterChange(id)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    error = e.userMessage("Не удалось подписаться на колоду")
                )
            }
        }
    }

    /**
     * Отменяет подписку пользователя на колоду.
     *
     * @param id идентификатор колоды.
     */
    fun unsubscribe(id: Long) {
        viewModelScope.launch {
            try {
                repository.unsubscribe(id)
                refreshAfterChange(id)
            } catch (e: Exception) {
                uiState.value = uiState.value.copy(
                    error = e.userMessage("Не удалось отменить подписку")
                )
            }
        }
    }

    /**
     * Обновляет списки колод после изменения подписки.
     *
     * Если изменённая колода открыта на экране подробностей,
     * дополнительно загружает её актуальные данные.
     *
     * @param id идентификатор изменённой колоды.
     */
    private fun refreshAfterChange(id: Long) {
        loadDecks()
        if (uiState.value.currentDeck?.id == id) {
            loadDeck(id)
        }
    }

    /** Сбрасывает сообщение об ошибке в состоянии интерфейса. */
    fun clearError() {
        uiState.value = uiState.value.copy(error = null)
    }

    /** Внутренние константы ViewModel. */
    private companion object {
        const val PREFETCH_LIMIT = 30
    }
}