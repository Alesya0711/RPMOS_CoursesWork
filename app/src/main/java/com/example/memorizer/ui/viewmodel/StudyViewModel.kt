package com.example.memorizer.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.memorizer.data.remote.userMessage
import com.example.memorizer.data.remote.model.AnswerResult
import com.example.memorizer.data.remote.model.SessionSummary
import com.example.memorizer.data.remote.model.StudyAnswerRequest
import com.example.memorizer.data.remote.model.StudyCard
import com.example.memorizer.data.remote.model.StudyOverview
import com.example.memorizer.data.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Состояние пользовательского интерфейса во время учебного занятия.
 *
 * @property overview общая информация о доступных занятиях.
 * @property currentCard текущая карточка для изучения.
 * @property answerResult результат проверки отправленного ответа.
 * @property summary итоговая информация о завершённом занятии.
 * @property isLoading признак выполнения операции загрузки.
 * @property error сообщение об ошибке.
 */
data class StudyUiState(
    val overview: StudyOverview? = null,
    val currentCard: StudyCard? = null,
    val answerResult: AnswerResult? = null,
    val summary: SessionSummary? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel для управления процессом изучения карточек.
 *
 * Обеспечивает получение информации о занятиях, запуск обучения,
 * отправку ответов, переход между карточками и завершение занятия.
 *
 * @param application экземпляр приложения для инициализации репозитория.
 */
class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudyRepository(application.applicationContext)

    /** Внутреннее изменяемое состояние учебного экрана. */
    private val _uiState = MutableStateFlow(StudyUiState())

    /** Состояние учебного экрана, доступное для наблюдения. */
    val uiState: StateFlow<StudyUiState> = _uiState

    /**
     * Загружает общую информацию о доступных учебных занятиях.
     */
    fun loadOverview() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val overview = repository.getOverview()

                _uiState.value = _uiState.value.copy(
                    overview = overview,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить данные")
                )
            }
        }
    }


    /**
     * Начинает учебное занятие и загружает первую карточку.
     *
     * @param deckId идентификатор колоды для изучения или null для общего режима.
     */
    fun startStudy(deckId: Long? = null) {
        viewModelScope.launch {
            _uiState.value = StudyUiState(isLoading = true)

            try {
                val card = repository.startStudy(deckId)

                _uiState.value = _uiState.value.copy(
                    currentCard = card,
                    isLoading = false,
                    error = if (card == null) "В этой колоде пока нет карточек для изучения" else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось начать обучение")
                )
            }
        }
    }


    /**
     * Отправляет ответ пользователя на текущую карточку.
     *
     * @param cardId идентификатор карточки.
     * @param grade оценка ответа пользователя или null.
     * @param input введённый пользователем текст ответа или null.
     */
    fun submitAnswer(
        cardId: Long,
        grade: String? = null,
        input: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val result = repository.submitAnswer(
                    StudyAnswerRequest(
                        cardId = cardId,
                        grade = grade,
                        input = input
                    )
                )

                _uiState.value = _uiState.value.copy(
                    answerResult = result,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось отправить ответ")
                )
            }
        }
    }


    /**
     * Загружает следующую карточку учебного занятия.
     *
     * Если карточек больше нет, завершает занятие и получает его итоговую сводку.
     */
    fun loadNextCard() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                answerResult = null
            )

            try {
                val card = repository.getCurrentCard()

                if (card == null) {
                    val summary = repository.finishStudy()

                    _uiState.value = _uiState.value.copy(
                        currentCard = null,
                        summary = summary,
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        currentCard = card,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось загрузить следующую карточку")
                )
            }
        }
    }


    /**
     * Завершает текущее учебное занятие и получает его итоговую сводку.
     */
    fun finishStudy() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val summary = repository.finishStudy()

                _uiState.value = _uiState.value.copy(
                    currentCard = null,
                    answerResult = null,
                    summary = summary,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.userMessage("Не удалось завершить занятие")
                )
            }
        }
    }

    /** Сбрасывает сообщение об ошибке в состоянии интерфейса. */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}